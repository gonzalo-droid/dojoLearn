package com.gondroid.dojolearn.feature.forum.domain.usecase

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.forum.domain.model.ConversationMessage
import com.gondroid.dojolearn.feature.forum.domain.repository.ForumRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMessagesUseCase @Inject constructor(
    private val repository: ForumRepository,
) {
    operator fun invoke(conversationUuid: String): Flow<ApiResult<List<ConversationMessage>>> =
        repository.getMessages(conversationUuid)
}
