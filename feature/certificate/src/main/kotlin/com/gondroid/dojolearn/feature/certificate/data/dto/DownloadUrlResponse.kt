package com.gondroid.dojolearn.feature.certificate.data.dto

import com.gondroid.dojolearn.feature.certificate.domain.model.DownloadUrl
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DownloadUrlResponse(
    @SerialName("file_url") val fileUrl: String,
    @SerialName("filename") val filename: String,
) {
    fun toDomain() = DownloadUrl(
        fileUrl = fileUrl,
        fileName = filename,
    )
}
