package com.gondroid.dojolearn.feature.auth.data.api

import com.gondroid.dojolearn.core.network.model.BaseResponse
import com.gondroid.dojolearn.feature.auth.data.api.request.FacebookLoginRequest
import com.gondroid.dojolearn.feature.auth.data.api.request.ForgotPasswordRequest
import com.gondroid.dojolearn.feature.auth.data.api.request.GoogleLoginRequest
import com.gondroid.dojolearn.feature.auth.data.api.request.LoginRequest
import com.gondroid.dojolearn.feature.auth.data.dto.AuthTokenResponse
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/login")
    suspend fun loginWithEmail(@Body request: LoginRequest): Response<BaseResponse<AuthTokenResponse>>

    @POST("auth/login-google")
    suspend fun loginWithGoogle(@Body request: GoogleLoginRequest): Response<BaseResponse<AuthTokenResponse>>

    @POST("auth/login-facebook")
    suspend fun loginWithFacebook(@Body request: FacebookLoginRequest): Response<BaseResponse<AuthTokenResponse>>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<BaseResponse<JsonElement?>>
}
