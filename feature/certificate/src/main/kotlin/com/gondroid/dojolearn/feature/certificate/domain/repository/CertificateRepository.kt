package com.gondroid.dojolearn.feature.certificate.domain.repository

import com.gondroid.dojolearn.feature.certificate.domain.model.CertificateEligibility
import com.gondroid.dojolearn.feature.certificate.domain.model.CertificateFile
import com.gondroid.dojolearn.feature.certificate.domain.model.DownloadUrl

interface CertificateRepository {
    suspend fun checkEligibility(subscriptionId: Int): Result<CertificateEligibility>
    suspend fun generateCertificate(subscriptionId: Int): Result<CertificateFile>
    suspend fun getDownloadUrl(hash: String): Result<DownloadUrl>
}
