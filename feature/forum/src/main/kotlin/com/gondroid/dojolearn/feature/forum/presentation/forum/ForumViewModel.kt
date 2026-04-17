package com.gondroid.dojolearn.feature.forum.presentation.forum

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.forum.domain.usecase.GetConversationsUseCase
import com.gondroid.dojolearn.feature.forum.domain.usecase.GetMessagesUseCase
import com.gondroid.dojolearn.feature.forum.domain.usecase.GetSupportConversationsUseCase
import com.gondroid.dojolearn.feature.forum.domain.usecase.SendMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForumViewModel @Inject constructor(
    private val getConversationsUseCase: GetConversationsUseCase,
    private val getSupportConversationsUseCase: GetSupportConversationsUseCase,
    private val getMessagesUseCase: GetMessagesUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
) : ViewModel() {

    private val _listState = MutableStateFlow(ConversationListUiState())
    val listState = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(ConversationDetailUiState())
    val detailState = _detailState.asStateFlow()

    fun loadConversations(courseId: Int) {
        viewModelScope.launch {
            getConversationsUseCase(courseId).collect { result ->
                when (result) {
                    is ApiResult.Loading -> _listState.update { it.copy(isLoading = true, error = null) }
                    is ApiResult.Success -> _listState.update { it.copy(isLoading = false, courseConversations = result.data) }
                    is ApiResult.Error -> _listState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
        viewModelScope.launch {
            getSupportConversationsUseCase().collect { result ->
                when (result) {
                    is ApiResult.Loading -> Unit
                    is ApiResult.Success -> _listState.update { it.copy(supportConversations = result.data) }
                    is ApiResult.Error -> _listState.update { it.copy(error = result.message) }
                }
            }
        }
    }

    fun loadMessages(conversationUuid: String) {
        _detailState.update { it.copy(conversationUuid = conversationUuid) }
        viewModelScope.launch {
            getMessagesUseCase(conversationUuid).collect { result ->
                when (result) {
                    is ApiResult.Loading -> _detailState.update { it.copy(isLoading = true, error = null) }
                    is ApiResult.Success -> _detailState.update { it.copy(isLoading = false, messages = result.data) }
                    is ApiResult.Error -> _detailState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    fun onReplyTextChange(text: String) {
        _detailState.update { it.copy(replyText = text) }
    }

    fun sendMessage() {
        val state = _detailState.value
        val uuid = state.conversationUuid.ifBlank { return }
        val content = state.replyText.trim()
        if (content.isEmpty()) return

        viewModelScope.launch {
            _detailState.update { it.copy(isSending = true, sendError = null) }
            val result = sendMessageUseCase(uuid, content)
            result.fold(
                onSuccess = {
                    _detailState.update { it.copy(isSending = false, replyText = "") }
                    loadMessages(uuid)
                },
                onFailure = { throwable ->
                    _detailState.update {
                        it.copy(isSending = false, sendError = throwable.message ?: "Error al enviar mensaje")
                    }
                },
            )
        }
    }

    fun selectTab(tab: Int) {
        _listState.update { it.copy(selectedTab = tab) }
    }
}
