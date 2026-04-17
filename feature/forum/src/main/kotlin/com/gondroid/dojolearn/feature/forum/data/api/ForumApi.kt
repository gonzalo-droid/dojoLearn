package com.gondroid.dojolearn.feature.forum.data.api

import com.gondroid.dojolearn.core.network.model.BaseResponse
import com.gondroid.dojolearn.feature.forum.data.dto.ConversationMessageResponse
import com.gondroid.dojolearn.feature.forum.data.dto.ConversationResponse
import com.gondroid.dojolearn.feature.forum.data.dto.SendMessageRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ForumApi {

    @GET("conversations")
    suspend fun getConversations(
        @Query("course_id") courseId: Int,
        @Query("to_support") toSupport: Boolean = false,
    ): Response<BaseResponse<List<ConversationResponse>>>

    @GET("conversations")
    suspend fun getSupportConversations(
        @Query("to_support") toSupport: Boolean = true,
    ): Response<BaseResponse<List<ConversationResponse>>>

    @GET("messages/{uuid}")
    suspend fun getMessages(
        @Path("uuid") uuid: String,
    ): Response<BaseResponse<List<ConversationMessageResponse>>>

    @POST("messages")
    suspend fun sendMessage(
        @Body request: SendMessageRequest,
    ): Response<BaseResponse<Unit?>>
}
