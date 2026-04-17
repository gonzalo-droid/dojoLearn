package com.gondroid.dojolearn.feature.quiz.domain.usecase

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.quiz.domain.model.Quiz
import com.gondroid.dojolearn.feature.quiz.domain.repository.QuizRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetQuizzesUseCase @Inject constructor(
    private val repository: QuizRepository,
) {
    operator fun invoke(courseId: Int): Flow<ApiResult<List<Quiz>>> =
        repository.getQuizzes(courseId)
}
