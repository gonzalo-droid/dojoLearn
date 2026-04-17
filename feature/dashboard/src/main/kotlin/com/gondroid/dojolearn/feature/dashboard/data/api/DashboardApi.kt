package com.gondroid.dojolearn.feature.dashboard.data.api

import com.gondroid.dojolearn.core.network.model.BaseResponse
import com.gondroid.dojolearn.feature.dashboard.data.dto.CourseProgressResponse
import com.gondroid.dojolearn.feature.dashboard.data.dto.SubscriptionResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface DashboardApi {
    @GET("subscriptions")
    suspend fun getSubscriptions(
        @Query("is_finished") isFinished: Int? = null,
        @Query("classification") classification: String? = null,
        @Query("not_in_learning_package") notInLearningPackage: Int? = null,
        @Query("page") page: Int = 1,
    ): Response<BaseResponse<List<SubscriptionResponse>>>

    @POST("courses-advances")
    suspend fun getCoursesProgress(
        @Body body: Map<String, List<Int>>,
    ): Response<BaseResponse<List<CourseProgressResponse>>>
}
