package com.gondroid.dojolearn.feature.course.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SubscriptionDetailResponse(
    @SerialName("id") val id: Int,
    @SerialName("course_id") val courseId: Int,
    @SerialName("status") val status: String,
    @SerialName("course") val course: CourseDetailResponse? = null,
)
