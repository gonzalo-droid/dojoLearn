package com.gondroid.dojolearn.feature.profile.data.api

import com.gondroid.dojolearn.core.network.model.BaseResponse
import com.gondroid.dojolearn.feature.profile.data.dto.PaymentResponse
import com.gondroid.dojolearn.feature.profile.data.dto.ProfileUpdateRequestDto
import com.gondroid.dojolearn.feature.profile.data.dto.UserProfileResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface ProfileApi {
    @GET("self")
    suspend fun getProfile(): Response<BaseResponse<UserProfileResponse>>

    @POST("self-update")
    suspend fun updateProfile(
        @Body request: ProfileUpdateRequestDto,
    ): Response<BaseResponse<UserProfileResponse>>

    @Multipart
    @POST("self-update")
    suspend fun uploadAvatar(
        @Part avatar: MultipartBody.Part,
    ): Response<BaseResponse<UserProfileResponse>>

    @GET("payments")
    suspend fun getPayments(
        @Query("page") page: Int = 1,
    ): Response<BaseResponse<List<PaymentResponse>>>
}
