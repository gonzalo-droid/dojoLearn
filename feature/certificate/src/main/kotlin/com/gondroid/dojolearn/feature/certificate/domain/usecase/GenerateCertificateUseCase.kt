package com.gondroid.dojolearn.feature.certificate.domain.usecase

import com.gondroid.dojolearn.feature.certificate.domain.model.CertificateFile
import com.gondroid.dojolearn.feature.certificate.domain.repository.CertificateRepository
import javax.inject.Inject

class GenerateCertificateUseCase @Inject constructor(
    private val repository: CertificateRepository,
) {
    suspend operator fun invoke(subscriptionId: Int): Result<CertificateFile> =
        repository.generateCertificate(subscriptionId)
}
