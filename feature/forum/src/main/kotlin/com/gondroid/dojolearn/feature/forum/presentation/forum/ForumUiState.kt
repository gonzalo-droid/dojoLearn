package com.gondroid.dojolearn.feature.forum.presentation.forum

import com.gondroid.dojolearn.feature.forum.domain.model.Conversation
import com.gondroid.dojolearn.feature.forum.domain.model.ConversationMessage

data class ConversationListUiState(
    val courseConversations: List<Conversation> = emptyList(),
    val supportConversations: List<Conversation> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedTab: Int = 0,
)

data class ConversationDetailUiState(
    val conversationUuid: String = "",
    val conversation: Conversation? = null,
    val messages: List<ConversationMessage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val replyText: String = "",
    val isSending: Boolean = false,
    val sendError: String? = null,
)
