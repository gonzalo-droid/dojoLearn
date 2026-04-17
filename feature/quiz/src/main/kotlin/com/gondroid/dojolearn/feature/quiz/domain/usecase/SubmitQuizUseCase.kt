package com.gondroid.dojolearn.feature.quiz.domain.usecase

import com.gondroid.dojolearn.feature.quiz.domain.model.QuizResult
import com.gondroid.dojolearn.feature.quiz.domain.repository.QuizRepository
import javax.inject.Inject

class SubmitQuizUseCase @Inject constructor(
    private val repository: QuizRepository,
) {
    suspend operator fun invoke(quizId: Int, answers: Map<Int, Int>): Result<QuizResult> =
        repository.submitQuiz(quizId, answers)
}
