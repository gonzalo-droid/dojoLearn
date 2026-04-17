package com.gondroid.dojolearn.feature.quiz.data.dto

import com.gondroid.dojolearn.feature.quiz.domain.model.AnswerResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AnswerResultResponse(
    @SerialName("question_id") val questionId: Int,
    @SerialName("question_text") val questionText: String,
    @SerialName("selected_option_id") val selectedOptionId: Int,
    @SerialName("correct_option_id") val correctOptionId: Int,
    @SerialName("is_correct") val isCorrect: Boolean,
) {
    fun toDomain(): AnswerResult = AnswerResult(
        questionId = questionId,
        questionText = questionText,
        selectedOptionId = selectedOptionId,
        correctOptionId = correctOptionId,
        isCorrect = isCorrect,
    )
}
