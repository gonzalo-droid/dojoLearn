package com.gondroid.dojolearn.feature.certificate.data.dto

import com.gondroid.dojolearn.feature.certificate.domain.model.CertificateEligibility
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CertificateEligibilityResponse(
    @SerialName("certificate") val certificate: Boolean,
    @SerialName("record") val record: Boolean,
) {
    fun toDomain() = CertificateEligibility(
        hasCertificate = certificate,
        hasRecord = record,
    )
}
