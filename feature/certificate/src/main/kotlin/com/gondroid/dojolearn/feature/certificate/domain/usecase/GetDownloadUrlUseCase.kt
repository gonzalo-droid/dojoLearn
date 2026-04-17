package com.gondroid.dojolearn.feature.certificate.domain.usecase

import com.gondroid.dojolearn.feature.certificate.domain.model.DownloadUrl
import com.gondroid.dojolearn.feature.certificate.domain.repository.CertificateRepository
import javax.inject.Inject

class GetDownloadUrlUseCase @Inject constructor(
    private val repository: CertificateRepository,
) {
    suspend operator fun invoke(hash: String): Result<DownloadUrl> =
        repository.getDownloadUrl(hash)
}
