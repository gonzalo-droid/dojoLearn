package com.gondroid.dojolearn.feature.auth.domain.repository

import com.gondroid.dojolearn.feature.auth.domain.model.AuthToken
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun loginWithEmail(email: String, password: String): Result<AuthToken>
    suspend fun loginWithGoogle(idToken: String): Result<AuthToken>
    suspend fun loginWithFacebook(accessToken: String): Result<AuthToken>
    suspend fun loginMock(): Result<AuthToken>
    suspend fun forgotPassword(email: String): Result<Unit>
    suspend fun logout(): Result<Unit>
    fun isLoggedIn(): Flow<Boolean>
}
