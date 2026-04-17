package com.gondroid.dojolearn.feature.certificate.domain.usecase

import com.gondroid.dojolearn.feature.certificate.domain.model.CertificateEligibility
import com.gondroid.dojolearn.feature.certificate.domain.repository.CertificateRepository
import javax.inject.Inject

class CheckCertificateEligibilityUseCase @Inject constructor(
    private val repository: CertificateRepository,
) {
    suspend operator fun invoke(subscriptionId: Int): Result<CertificateEligibility> =
        repository.checkEligibility(subscriptionId)
}
