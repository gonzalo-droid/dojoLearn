package com.gondroid.dojolearn.feature.certificate.data.api

import com.gondroid.dojolearn.core.network.model.BaseResponse
import com.gondroid.dojolearn.feature.certificate.data.dto.CertificateEligibilityResponse
import com.gondroid.dojolearn.feature.certificate.data.dto.CertificateFileResponse
import com.gondroid.dojolearn.feature.certificate.data.dto.DownloadUrlResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CertificateApi {

    @POST("check-available-files/{subscriptionId}")
    suspend fun checkEligibility(
        @Path("subscriptionId") subscriptionId: Int,
    ): Response<BaseResponse<CertificateEligibilityResponse>>

    @POST("my-certificates/{subscriptionId}")
    suspend fun generateCertificate(
        @Path("subscriptionId") subscriptionId: Int,
    ): Response<BaseResponse<CertificateFileResponse>>

    @GET("download-file/{hash}/hash")
    suspend fun getDownloadUrl(
        @Path("hash") hash: String,
    ): Response<BaseResponse<DownloadUrlResponse>>
}
