package com.gondroid.dojolearn.feature.quiz.domain.usecase

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.quiz.domain.model.QuizDetail
import com.gondroid.dojolearn.feature.quiz.domain.repository.QuizRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetQuizDetailUseCase @Inject constructor(
    private val repository: QuizRepository,
) {
    operator fun invoke(quizId: Int): Flow<ApiResult<QuizDetail>> =
        repository.getQuizDetail(quizId)
}
