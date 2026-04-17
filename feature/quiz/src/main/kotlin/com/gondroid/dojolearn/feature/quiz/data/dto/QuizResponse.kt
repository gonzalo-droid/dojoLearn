package com.gondroid.dojolearn.feature.quiz.data.dto

import com.gondroid.dojolearn.feature.quiz.domain.model.Quiz
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QuizResponse(
    @SerialName("id") val id: Int,
    @SerialName("course_id") val courseId: Int,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("questions_count") val questionsCount: Int,
    @SerialName("duration_seconds") val durationSeconds: Int,
    @SerialName("status") val status: String,
    @SerialName("previous_score") val previousScore: Float?,
) {
    fun toDomain(): Quiz = Quiz(
        id = id,
        courseId = courseId,
        title = title,
        description = description,
        questionsCount = questionsCount,
        durationSeconds = durationSeconds,
        status = status,
        previousScore = previousScore,
    )
}
