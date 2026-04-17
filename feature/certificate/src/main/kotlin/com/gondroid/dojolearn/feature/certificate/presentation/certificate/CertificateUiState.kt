package com.gondroid.dojolearn.feature.certificate.presentation.certificate

import com.gondroid.dojolearn.feature.certificate.domain.model.CertificateFile
import com.gondroid.dojolearn.feature.certificate.domain.model.DownloadUrl

data class CertificateUiState(
    val isCheckingEligibility: Boolean = false,
    val isEligible: Boolean = false,
    val isGenerating: Boolean = false,
    val certificate: CertificateFile? = null,
    val downloadUrl: DownloadUrl? = null,
    val isFetchingDownloadUrl: Boolean = false,
    val error: String? = null,
)
