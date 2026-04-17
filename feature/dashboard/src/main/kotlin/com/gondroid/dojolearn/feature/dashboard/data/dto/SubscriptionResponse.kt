package com.gondroid.dojolearn.feature.dashboard.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.dashboard.domain.model.Subscription

@Serializable
data class SubscriptionResponse(
    @SerialName("id") val id: Int,
    @SerialName("course_id") val courseId: Int,
    @SerialName("status") val status: String,
    @SerialName("is_finished") val isFinished: Boolean,
    @SerialName("has_certificate") val hasCertificate: Boolean,
    @SerialName("course") val course: CourseResponse? = null,
    @SerialName("learning_package") val learningPackage: LearningPackageResponse? = null,
) {
    fun toDomain() = Subscription(
        id = id,
        courseId = courseId,
        status = status,
        isFinished = isFinished,
        hasCertificate = hasCertificate,
        course = course?.toDomain(),
        learningPackage = learningPackage?.toDomain(),
    )
}
