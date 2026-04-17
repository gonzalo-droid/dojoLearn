package com.gondroid.dojolearn.feature.dashboard.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.dashboard.domain.model.LearningPackage

@Serializable
data class LearningPackageResponse(
    @SerialName("id") val id: Int,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("items") val items: List<PackageItemResponse> = emptyList(),
) {
    fun toDomain() = LearningPackage(
        id = id,
        title = title,
        description = description ?: "",
        imageUrl = imageUrl ?: "",
        items = items.map { it.toDomain() },
    )
}
