package com.gondroid.dojolearn.feature.auth.domain.usecase

import com.gondroid.dojolearn.feature.auth.domain.model.AuthToken
import com.gondroid.dojolearn.feature.auth.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class LoginWithEmailUseCaseTest {

    private val repository = mockk<AuthRepository>()
    private lateinit var useCase: LoginWithEmailUseCase

    @BeforeEach
    fun setUp() {
        useCase = LoginWithEmailUseCase(repository)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `invoke delegates to repository loginWithEmail`() = runTest {
        val token = AuthToken(accessToken = "abc", expiredAt = "2026-12-31")
        coEvery { repository.loginWithEmail("user@test.com", "pass123") } returns Result.success(token)

        val result = useCase("user@test.com", "pass123")

        assertTrue(result.isSuccess)
        assertEquals(token, result.getOrNull())
        coVerify(exactly = 1) { repository.loginWithEmail("user@test.com", "pass123") }
    }

    @Test
    fun `invoke returns failure when repository fails`() = runTest {
        coEvery { repository.loginWithEmail(any(), any()) } returns Result.failure(Exception("Network error"))

        val result = useCase("user@test.com", "pass123")

        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }
}
