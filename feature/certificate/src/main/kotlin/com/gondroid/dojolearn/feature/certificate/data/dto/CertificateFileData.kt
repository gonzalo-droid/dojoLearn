package com.gondroid.dojolearn.feature.certificate.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CertificateFileData(
    @SerialName("filename") val filename: String,
    @SerialName("size") val size: String,
    @SerialName("mime_type") val mimeType: String,
)
