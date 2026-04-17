package com.gondroid.dojolearn.feature.quiz.data.dto

import com.gondroid.dojolearn.feature.quiz.domain.model.QuizDetail
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QuizDetailResponse(
    @SerialName("id") val id: Int,
    @SerialName("course_id") val courseId: Int,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("duration_seconds") val durationSeconds: Int,
    @SerialName("questions") val questions: List<QuestionResponse>,
) {
    fun toDomain(): QuizDetail = QuizDetail(
        id = id,
        courseId = courseId,
        title = title,
        description = description,
        durationSeconds = durationSeconds,
        questions = questions.map { it.toDomain() },
    )
}
