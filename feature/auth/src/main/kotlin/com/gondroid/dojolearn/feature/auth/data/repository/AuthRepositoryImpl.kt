package com.gondroid.dojolearn.feature.auth.data.repository

import com.gondroid.dojolearn.core.datastore.TokenManager
import com.gondroid.dojolearn.core.network.model.BaseResponse
import com.gondroid.dojolearn.feature.auth.data.api.AuthApi
import com.gondroid.dojolearn.feature.auth.data.api.request.FacebookLoginRequest
import com.gondroid.dojolearn.feature.auth.data.api.request.ForgotPasswordRequest
import com.gondroid.dojolearn.feature.auth.data.api.request.GoogleLoginRequest
import com.gondroid.dojolearn.feature.auth.data.api.request.LoginRequest
import com.gondroid.dojolearn.feature.auth.data.dto.AuthTokenResponse
import com.gondroid.dojolearn.feature.auth.domain.model.AuthToken
import com.gondroid.dojolearn.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val tokenManager: TokenManager,
) : AuthRepository {

    override suspend fun loginWithEmail(email: String, password: String): Result<AuthToken> =
        performLogin { api.loginWithEmail(LoginRequest(email, password)) }

    override suspend fun loginWithGoogle(idToken: String): Result<AuthToken> =
        performLogin { api.loginWithGoogle(GoogleLoginRequest(idToken)) }

    override suspend fun loginWithFacebook(accessToken: String): Result<AuthToken> =
        performLogin { api.loginWithFacebook(FacebookLoginRequest(accessToken)) }

    override suspend fun loginMock(): Result<AuthToken> =
        performLogin { api.loginWithEmail(LoginRequest("mock@test.com", "mock")) }

    override suspend fun forgotPassword(email: String): Result<Unit> = runCatching {
        val response = api.forgotPassword(ForgotPasswordRequest(email))
        val body = response.body()
        if (!response.isSuccessful || body?.success != true) {
            error(body?.message ?: "Error al enviar correo de recuperación")
        }
    }

    override suspend fun logout(): Result<Unit> = runCatching {
        tokenManager.clearToken()
    }

    override fun isLoggedIn(): Flow<Boolean> = tokenManager.isLoggedIn

    private suspend fun performLogin(
        call: suspend () -> Response<BaseResponse<AuthTokenResponse>>,
    ): Result<AuthToken> = runCatching {
        val response = call()
        val body = response.body()
        val tokenResponse = body?.data
            ?: error(body?.message ?: "Respuesta inválida del servidor")
        if (!response.isSuccessful || body.success != true) {
            error(body.message ?: "Error de autenticación")
        }
        val domain = tokenResponse.toDomain()
        tokenManager.saveToken(domain.accessToken, domain.expiredAt)
        domain
    }
}
