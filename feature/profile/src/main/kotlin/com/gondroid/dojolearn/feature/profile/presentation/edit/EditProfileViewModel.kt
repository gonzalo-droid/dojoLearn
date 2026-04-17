package com.gondroid.dojolearn.feature.profile.presentation.edit

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.profile.domain.model.ProfileUpdateRequest
import com.gondroid.dojolearn.feature.profile.domain.usecase.GetProfileUseCase
import com.gondroid.dojolearn.feature.profile.domain.usecase.UpdateProfileUseCase
import com.gondroid.dojolearn.feature.profile.domain.usecase.UploadAvatarUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditProfileUiState(
    val firstName: String = "",
    val lastName: String = "",
    val secondLastName: String = "",
    val phone: String = "",
    val phoneCode: String = "+51",
    val documentType: String = "",
    val documentNumber: String = "",
    val gender: String = "",
    val dateOfBirth: String = "",
    val address: String = "",
    val country: String = "",
    val selectedAvatarUri: Uri? = null,
    val firstNameError: String? = null,
    val lastNameError: String? = null,
    val phoneError: String? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val uploadAvatarUseCase: UploadAvatarUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        getProfileUseCase().onEach { result ->
            if (result is ApiResult.Success) {
                val p = result.data
                _uiState.update {
                    it.copy(
                        firstName = p.firstName,
                        lastName = p.lastName,
                        secondLastName = p.secondLastName,
                        phone = p.phone,
                        phoneCode = p.phoneCode,
                        documentType = p.documentType,
                        documentNumber = p.documentNumber,
                        gender = p.gender,
                        dateOfBirth = p.dateOfBirth,
                        address = p.address,
                        country = p.country,
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun onFirstNameChange(v: String) = _uiState.update { it.copy(firstName = v, firstNameError = null) }
    fun onLastNameChange(v: String) = _uiState.update { it.copy(lastName = v, lastNameError = null) }
    fun onSecondLastNameChange(v: String) = _uiState.update { it.copy(secondLastName = v) }
    fun onPhoneChange(v: String) = _uiState.update { it.copy(phone = v, phoneError = null) }
    fun onPhoneCodeChange(v: String) = _uiState.update { it.copy(phoneCode = v) }
    fun onDocumentTypeChange(v: String) = _uiState.update { it.copy(documentType = v) }
    fun onDocumentNumberChange(v: String) = _uiState.update { it.copy(documentNumber = v) }
    fun onGenderChange(v: String) = _uiState.update { it.copy(gender = v) }
    fun onDateOfBirthChange(v: String) = _uiState.update { it.copy(dateOfBirth = v) }
    fun onAddressChange(v: String) = _uiState.update { it.copy(address = v) }
    fun onCountryChange(v: String) = _uiState.update { it.copy(country = v) }
    fun onAvatarSelected(uri: Uri?) = _uiState.update { it.copy(selectedAvatarUri = uri) }

    fun save() {
        val state = _uiState.value
        var hasError = false
        if (state.firstName.isBlank()) {
            _uiState.update { it.copy(firstNameError = "Requerido") }
            hasError = true
        }
        if (state.lastName.isBlank()) {
            _uiState.update { it.copy(lastNameError = "Requerido") }
            hasError = true
        }
        if (state.phone.isBlank()) {
            _uiState.update { it.copy(phoneError = "Requerido") }
            hasError = true
        }
        if (hasError) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            state.selectedAvatarUri?.let { uri ->
                uploadAvatarUseCase(uri)
            }

            updateProfileUseCase(
                ProfileUpdateRequest(
                    firstName = state.firstName,
                    lastName = state.lastName,
                    secondLastName = state.secondLastName,
                    phone = state.phone,
                    phoneCode = state.phoneCode,
                    documentType = state.documentType,
                    documentNumber = state.documentNumber,
                    gender = state.gender,
                    dateOfBirth = state.dateOfBirth,
                    address = state.address,
                    country = state.country,
                )
            ).onSuccess {
                _uiState.update { it.copy(isLoading = false, isSaved = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Error al guardar") }
            }
        }
    }
}
