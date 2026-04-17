package com.gondroid.dojolearn.feature.course.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CourseFileDataResponse(
    @SerialName("filename") val filename: String? = null,
    @SerialName("size") val size: Long? = null,
    @SerialName("mime_type") val mimeType: String? = null,
)
