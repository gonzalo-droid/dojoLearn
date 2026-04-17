package com.gondroid.dojolearn.feature.course.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.gondroid.dojolearn.feature.course.domain.model.CourseFile

@Serializable
data class CourseFileResponse(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("hash") val hash: String? = null,
    @SerialName("data") val fileData: CourseFileDataResponse? = null,
) {
    fun toDomain() = CourseFile(
        id = id,
        name = name,
        hash = hash ?: "",
        fileName = fileData?.filename ?: name,
        mimeType = fileData?.mimeType ?: "application/octet-stream",
        sizeBytes = fileData?.size ?: 0L,
    )
}
