package com.gondroid.dojolearn.feature.dashboard.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CourseImageResponse(
    @SerialName("url") val url: String,
    @SerialName("thumbnail") val thumbnail: String? = null,
)
