package com.gondroid.dojolearn.feature.course.data.api

import com.gondroid.dojolearn.core.network.model.BaseResponse
import com.gondroid.dojolearn.feature.course.data.dto.CourseFileResponse
import com.gondroid.dojolearn.feature.course.data.dto.SubscriptionDetailResponse
import com.gondroid.dojolearn.feature.course.data.dto.TopicResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CourseApi {
    @GET("subscriptions/{id}")
    suspend fun getSubscriptionDetail(
        @Path("id") subscriptionId: Int,
    ): Response<BaseResponse<SubscriptionDetailResponse>>

    @GET("topics_preview/{courseId}")
    suspend fun getTopicsPreview(
        @Path("courseId") courseId: Int,
    ): Response<BaseResponse<List<TopicResponse>>>

    @GET("my-files/{subscriptionId}")
    suspend fun getCourseFiles(
        @Path("subscriptionId") subscriptionId: Int,
    ): Response<BaseResponse<List<CourseFileResponse>>>

    @POST("courses-advances")
    suspend fun markProgress(
        @Body body: Map<String, List<Int>>,
    ): Response<BaseResponse<kotlinx.serialization.json.JsonElement?>>
}
