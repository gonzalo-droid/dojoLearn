package com.gondroid.dojolearn.feature.quiz.domain.repository

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.quiz.domain.model.Quiz
import com.gondroid.dojolearn.feature.quiz.domain.model.QuizDetail
import com.gondroid.dojolearn.feature.quiz.domain.model.QuizResult
import kotlinx.coroutines.flow.Flow

interface QuizRepository {
    fun getQuizzes(courseId: Int): Flow<ApiResult<List<Quiz>>>
    fun getQuizDetail(quizId: Int): Flow<ApiResult<QuizDetail>>
    suspend fun submitQuiz(quizId: Int, answers: Map<Int, Int>): Result<QuizResult>
}
