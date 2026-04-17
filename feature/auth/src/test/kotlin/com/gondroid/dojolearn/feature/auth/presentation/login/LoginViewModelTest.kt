package com.gondroid.dojolearn.feature.auth.presentation.login

import app.cash.turbine.test
import com.gondroid.dojolearn.feature.auth.domain.model.AuthToken
import com.gondroid.dojolearn.feature.auth.domain.usecase.LoginMockUseCase
import com.gondroid.dojolearn.feature.auth.domain.usecase.LoginWithEmailUseCase
import com.gondroid.dojolearn.feature.auth.domain.usecase.LoginWithFacebookUseCase
import com.gondroid.dojolearn.feature.auth.domain.usecase.LoginWithGoogleUseCase
import io.mockk.coEvery
import io.mockk.mockkStatic
import io.mockk.mockk
import io.mockk.every
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val loginWithEmailUseCase = mockk<LoginWithEmailUseCase>()
    private val loginWithGoogleUseCase = mockk<LoginWithGoogleUseCase>()
    private val loginWithFacebookUseCase = mockk<LoginWithFacebookUseCase>()
    private val loginMockUseCase = mockk<LoginMockUseCase>()

    private lateinit var viewModel: LoginViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = LoginViewModel(
            loginWithEmailUseCase = loginWithEmailUseCase,
            loginWithGoogleUseCase = loginWithGoogleUseCase,
            loginWithFacebookUseCase = loginWithFacebookUseCase,
            loginMockUseCase = loginMockUseCase,
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `onEmailChanged updates email and clears errors`() {
        viewModel.onEmailChanged("test@example.com")
        val state = viewModel.uiState.value
        assertEquals("test@example.com", state.email)
        assertNull(state.emailError)
        assertNull(state.generalError)
    }

    @Test
    fun `onPasswordChanged updates password and clears errors`() {
        viewModel.onPasswordChanged("password123")
        val state = viewModel.uiState.value
        assertEquals("password123", state.password)
        assertNull(state.passwordError)
    }

    @Test
    fun `loginWithEmail with invalid email sets emailError`() {
        mockkStatic(android.util.Patterns::class)
        val mockMatcher = mockk<java.util.regex.Matcher>()
        every { android.util.Patterns.EMAIL_ADDRESS.matcher(any()) } returns mockMatcher
        every { mockMatcher.matches() } returns false

        viewModel.onEmailChanged("notanemail")
        viewModel.loginWithEmail()

        assertEquals("Email no válido", viewModel.uiState.value.emailError)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `loginWithEmail with short password sets passwordError`() {
        mockkStatic(android.util.Patterns::class)
        val mockMatcher = mockk<java.util.regex.Matcher>()
        every { android.util.Patterns.EMAIL_ADDRESS.matcher(any()) } returns mockMatcher
        every { mockMatcher.matches() } returns true

        viewModel.onEmailChanged("valid@email.com")
        viewModel.onPasswordChanged("abc")
        viewModel.loginWithEmail()

        assertEquals("Mínimo 6 caracteres", viewModel.uiState.value.passwordError)
    }

    @Test
    fun `loginMock on success sets isLoggedIn true`() = runTest {
        val token = AuthToken(accessToken = "tok123", expiredAt = "2026-12-31")
        coEvery { loginMockUseCase() } returns Result.success(token)

        viewModel.uiState.test {
            awaitItem() // initial state
            viewModel.loginMock()
            val successState = awaitItem()
            assertTrue(successState.isLoggedIn)
            assertFalse(successState.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loginMock on failure sets generalError`() = runTest {
        coEvery { loginMockUseCase() } returns Result.failure(Exception("Credenciales incorrectas"))

        viewModel.loginMock()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoggedIn)
        assertFalse(state.isLoading)
        assertEquals("Credenciales incorrectas", state.generalError)
    }

    @Test
    fun `initial state is default LoginUiState`() {
        val state = viewModel.uiState.value
        assertEquals("", state.email)
        assertEquals("", state.password)
        assertNull(state.emailError)
        assertNull(state.passwordError)
        assertNull(state.generalError)
        assertFalse(state.isLoading)
        assertFalse(state.isLoggedIn)
    }
}
