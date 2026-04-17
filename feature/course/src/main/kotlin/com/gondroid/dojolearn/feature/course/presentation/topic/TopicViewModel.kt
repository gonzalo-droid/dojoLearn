package com.gondroid.dojolearn.feature.course.presentation.topic

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.course.domain.model.Topic
import com.gondroid.dojolearn.feature.course.domain.usecase.GetTopicsUseCase
import com.gondroid.dojolearn.feature.course.domain.usecase.MarkTopicCompleteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TopicUiState(
    val currentTopic: Topic? = null,
    val siblings: List<Topic> = emptyList(),
    val currentIndex: Int = 0,
    val isCompleted: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class TopicViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTopicsUseCase: GetTopicsUseCase,
    private val markTopicCompleteUseCase: MarkTopicCompleteUseCase,
) : ViewModel() {

    private val topicId: Int = checkNotNull(savedStateHandle["topicId"])
    private val courseId: Int = checkNotNull(savedStateHandle["courseId"])
    private val minSessionSeconds: Int = 30

    private val _uiState = MutableStateFlow(TopicUiState())
    val uiState: StateFlow<TopicUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var elapsedSeconds: Int = 0

    init {
        loadTopics()
    }

    private fun loadTopics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = getTopicsUseCase(courseId).first { it !is ApiResult.Loading }
            when (result) {
                is ApiResult.Success -> {
                    val allTopics = result.data
                    val currentTopic = findTopicById(allTopics, topicId)
                    val siblings = findSiblings(allTopics, currentTopic)
                    val index = siblings.indexOfFirst { it.id == topicId }.coerceAtLeast(0)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentTopic = currentTopic,
                            siblings = siblings,
                            currentIndex = index,
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                is ApiResult.Loading -> Unit
            }
        }
    }

    fun navigateToPrevious() {
        val state = _uiState.value
        if (state.currentIndex > 0) {
            navigateToIndex(state.currentIndex - 1)
        }
    }

    fun navigateToNext() {
        val state = _uiState.value
        if (state.currentIndex < state.siblings.lastIndex) {
            navigateToIndex(state.currentIndex + 1)
        }
    }

    private fun navigateToIndex(index: Int) {
        val topic = _uiState.value.siblings.getOrNull(index) ?: return
        _uiState.update { it.copy(currentTopic = topic, currentIndex = index, isCompleted = false) }
        resetTimer()
    }

    fun markCompleted() {
        val topic = _uiState.value.currentTopic ?: return
        viewModelScope.launch {
            markTopicCompleteUseCase(topic.courseId)
            _uiState.update { it.copy(isCompleted = true) }
        }
    }

    fun onTopicVisible() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                elapsedSeconds++
                if (elapsedSeconds >= minSessionSeconds && !_uiState.value.isCompleted) {
                    markCompleted()
                    break
                }
            }
        }
    }

    fun onTopicHidden() {
        timerJob?.cancel()
    }

    private fun resetTimer() {
        timerJob?.cancel()
        elapsedSeconds = 0
    }

    private fun findTopicById(topics: List<Topic>, id: Int): Topic? {
        for (topic in topics) {
            if (topic.id == id) return topic
            val found = findTopicById(topic.children, id)
            if (found != null) return found
        }
        return null
    }

    private fun findSiblings(allTopics: List<Topic>, target: Topic?): List<Topic> {
        if (target == null) return emptyList()
        if (target.parentId == null) return allTopics.filter { it.parentId == null }
        for (module in allTopics) {
            if (module.children.any { it.id == target.id }) {
                return module.children
            }
        }
        return emptyList()
    }
}
