package com.gondroid.dojolearn.feature.forum.domain.usecase

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.forum.domain.model.Conversation
import com.gondroid.dojolearn.feature.forum.domain.repository.ForumRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSupportConversationsUseCase @Inject constructor(
    private val repository: ForumRepository,
) {
    operator fun invoke(): Flow<ApiResult<List<Conversation>>> =
        repository.getSupportConversations()
}
