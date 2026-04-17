package com.gondroid.dojolearn.feature.forum.domain.repository

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.forum.domain.model.Conversation
import com.gondroid.dojolearn.feature.forum.domain.model.ConversationMessage
import kotlinx.coroutines.flow.Flow

interface ForumRepository {
    fun getConversations(courseId: Int): Flow<ApiResult<List<Conversation>>>
    fun getSupportConversations(): Flow<ApiResult<List<Conversation>>>
    fun getMessages(conversationUuid: String): Flow<ApiResult<List<ConversationMessage>>>
    suspend fun sendMessage(conversationUuid: String, content: String): Result<Unit>
}
