package com.gondroid.dojolearn.feature.certificate.data.dto

import com.gondroid.dojolearn.feature.certificate.domain.model.CertificateFile
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CertificateFileResponse(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("hash") val hash: String,
    @SerialName("course_id") val courseId: Int,
    @SerialName("number") val number: String,
    @SerialName("year") val year: Int,
    @SerialName("data") val data: CertificateFileData,
) {
    fun toDomain() = CertificateFile(
        id = id,
        name = name,
        hash = hash,
        courseId = courseId,
        number = number,
        year = year,
        fileName = data.filename,
    )
}
