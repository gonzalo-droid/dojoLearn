package com.gondroid.dojolearn.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.dojolearn.feature.auth.domain.model.AuthToken
import com.gondroid.dojolearn.feature.auth.domain.usecase.LoginMockUseCase
import com.gondroid.dojolearn.feature.auth.domain.usecase.LoginWithEmailUseCase
import com.gondroid.dojolearn.feature.auth.domain.usecase.LoginWithFacebookUseCase
import com.gondroid.dojolearn.feature.auth.domain.usecase.LoginWithGoogleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginWithEmailUseCase: LoginWithEmailUseCase,
    private val loginWithGoogleUseCase: LoginWithGoogleUseCase,
    private val loginWithFacebookUseCase: LoginWithFacebookUseCase,
    private val loginMockUseCase: LoginMockUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, generalError = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, generalError = null) }
    }

    fun loginWithEmail() {
        val state = _uiState.value
        if (!state.email.isValidEmail()) {
            _uiState.update { it.copy(emailError = "Email no válido") }
            return
        }
        if (state.password.length < 6) {
            _uiState.update { it.copy(passwordError = "Mínimo 6 caracteres") }
            return
        }
        executeLogin { loginWithEmailUseCase(state.email, state.password) }
    }

    fun loginWithGoogle() {
        executeLogin { loginWithGoogleUseCase("mock_google_id_token") }
    }

    fun loginWithFacebook() {
        executeLogin { loginWithFacebookUseCase("mock_facebook_access_token") }
    }

    fun loginMock() {
        executeLogin { loginMockUseCase() }
    }

    private fun executeLogin(action: suspend () -> Result<AuthToken>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            action()
                .onSuccess { _uiState.update { it.copy(isLoading = false, isLoggedIn = true) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, generalError = e.message ?: "Error desconocido") }
                }
        }
    }

    private fun String.isValidEmail(): Boolean =
        android.util.Patterns.EMAIL_ADDRESS.matcher(this).matches()
}
