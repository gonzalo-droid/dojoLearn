package com.gondroid.dojolearn.feature.forum.domain.usecase

import com.gondroid.dojolearn.feature.forum.domain.repository.ForumRepository
import javax.inject.Inject

class SendMessageUseCase @Inject constructor(
    private val repository: ForumRepository,
) {
    suspend operator fun invoke(conversationUuid: String, content: String): Result<Unit> =
        repository.sendMessage(conversationUuid, content)
}
