package com.gondroid.dojolearn.feature.dashboard.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CourseCategoryResponse(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
)
