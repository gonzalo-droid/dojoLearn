package com.gondroid.dojolearn.feature.quiz.data.api

import com.gondroid.dojolearn.core.network.model.BaseResponse
import com.gondroid.dojolearn.feature.quiz.data.dto.QuizDetailResponse
import com.gondroid.dojolearn.feature.quiz.data.dto.QuizResponse
import com.gondroid.dojolearn.feature.quiz.data.dto.QuizResultResponse
import com.gondroid.dojolearn.feature.quiz.data.dto.SubmitQuizRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface QuizApi {
    @GET("courses/{courseId}/quizzes")
    suspend fun getQuizzes(
        @Path("courseId") courseId: Int,
    ): Response<BaseResponse<List<QuizResponse>>>

    @GET("quizzes/{quizId}")
    suspend fun getQuizDetail(
        @Path("quizId") quizId: Int,
    ): Response<BaseResponse<QuizDetailResponse>>

    @POST("quizzes/{quizId}/submit")
    suspend fun submitQuiz(
        @Path("quizId") quizId: Int,
        @Body body: SubmitQuizRequestDto,
    ): Response<BaseResponse<QuizResultResponse>>
}
