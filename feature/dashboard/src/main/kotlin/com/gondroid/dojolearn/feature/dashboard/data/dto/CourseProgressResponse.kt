package com.gondroid.dojolearn.feature.dashboard.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.dashboard.domain.model.CourseProgress

@Serializable
data class CourseProgressResponse(
    @SerialName("course_id") val courseId: Int,
    @SerialName("percentage") val percentage: String,
) {
    fun toDomain() = CourseProgress(
        courseId = courseId,
        percentage = percentage.toFloatOrNull() ?: 0f,
    )
}
