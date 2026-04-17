package com.gondroid.dojolearn.feature.forum.domain.usecase

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.forum.domain.model.Conversation
import com.gondroid.dojolearn.feature.forum.domain.repository.ForumRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetConversationsUseCase @Inject constructor(
    private val repository: ForumRepository,
) {
    operator fun invoke(courseId: Int): Flow<ApiResult<List<Conversation>>> =
        repository.getConversations(courseId)
}
