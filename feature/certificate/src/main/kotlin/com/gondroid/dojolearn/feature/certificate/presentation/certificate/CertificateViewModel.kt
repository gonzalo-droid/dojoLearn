package com.gondroid.dojolearn.feature.certificate.presentation.certificate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.dojolearn.feature.certificate.domain.usecase.CheckCertificateEligibilityUseCase
import com.gondroid.dojolearn.feature.certificate.domain.usecase.GenerateCertificateUseCase
import com.gondroid.dojolearn.feature.certificate.domain.usecase.GetDownloadUrlUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CertificateViewModel @Inject constructor(
    private val checkCertificateEligibilityUseCase: CheckCertificateEligibilityUseCase,
    private val generateCertificateUseCase: GenerateCertificateUseCase,
    private val getDownloadUrlUseCase: GetDownloadUrlUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CertificateUiState())
    val uiState = _uiState.asStateFlow()

    fun checkEligibility(subscriptionId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingEligibility = true, error = null) }
            checkCertificateEligibilityUseCase(subscriptionId)
                .onSuccess { eligibility ->
                    _uiState.update {
                        it.copy(
                            isCheckingEligibility = false,
                            isEligible = eligibility.hasRecord,
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isCheckingEligibility = false,
                            error = throwable.message ?: "Error al verificar elegibilidad",
                        )
                    }
                }
        }
    }

    fun generateCertificate(subscriptionId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, error = null) }
            generateCertificateUseCase(subscriptionId)
                .onSuccess { certificate ->
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            certificate = certificate,
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            error = throwable.message ?: "Error al generar certificado",
                        )
                    }
                }
        }
    }

    fun fetchDownloadUrl(hash: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingDownloadUrl = true, error = null) }
            getDownloadUrlUseCase(hash)
                .onSuccess { downloadUrl ->
                    _uiState.update {
                        it.copy(
                            isFetchingDownloadUrl = false,
                            downloadUrl = downloadUrl,
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isFetchingDownloadUrl = false,
                            error = throwable.message ?: "Error al obtener URL de descarga",
                        )
                    }
                }
        }
    }
}
