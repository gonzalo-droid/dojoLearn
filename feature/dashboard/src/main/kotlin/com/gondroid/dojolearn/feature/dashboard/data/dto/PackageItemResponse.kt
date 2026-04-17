package com.gondroid.dojolearn.feature.dashboard.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.dashboard.domain.model.PackageItem

@Serializable
data class PackageItemResponse(
    @SerialName("course_id") val courseId: Int,
    @SerialName("title") val title: String,
    @SerialName("order") val order: Int,
) {
    fun toDomain() = PackageItem(courseId = courseId, title = title, order = order)
}
