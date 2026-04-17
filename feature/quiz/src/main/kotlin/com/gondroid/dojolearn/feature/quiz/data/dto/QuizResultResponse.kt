package com.gondroid.dojolearn.feature.quiz.data.dto

import com.gondroid.dojolearn.feature.quiz.domain.model.QuizResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QuizResultResponse(
    @SerialName("quiz_id") val quizId: Int,
    @SerialName("score") val score: Float,
    @SerialName("total_questions") val totalQuestions: Int,
    @SerialName("correct_answers") val correctAnswers: Int,
    @SerialName("answers") val answers: List<AnswerResultResponse>,
) {
    fun toDomain(): QuizResult = QuizResult(
        quizId = quizId,
        score = score,
        totalQuestions = totalQuestions,
        correctAnswers = correctAnswers,
        answers = answers.map { it.toDomain() },
    )
}
