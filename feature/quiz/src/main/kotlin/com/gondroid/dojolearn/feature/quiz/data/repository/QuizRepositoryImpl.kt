package com.gondroid.dojolearn.feature.quiz.data.repository

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.quiz.data.api.QuizApi
import com.gondroid.dojolearn.feature.quiz.data.dto.SubmitQuizRequestDto
import com.gondroid.dojolearn.feature.quiz.domain.model.Quiz
import com.gondroid.dojolearn.feature.quiz.domain.model.QuizDetail
import com.gondroid.dojolearn.feature.quiz.domain.model.QuizResult
import com.gondroid.dojolearn.feature.quiz.domain.repository.QuizRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuizRepositoryImpl @Inject constructor(
    private val api: QuizApi,
) : QuizRepository {

    override fun getQuizzes(courseId: Int): Flow<ApiResult<List<Quiz>>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = api.getQuizzes(courseId)
            val body = response.body()
            when {
                response.isSuccessful && body?.success == true ->
                    emit(ApiResult.Success((body.data ?: emptyList()).map { it.toDomain() }))
                else -> emit(
                    ApiResult.Error(
                        code = response.code(),
                        message = body?.message ?: "Error al obtener evaluaciones",
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error de conexión"))
        }
    }

    override fun getQuizDetail(quizId: Int): Flow<ApiResult<QuizDetail>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = api.getQuizDetail(quizId)
            val body = response.body()
            when {
                response.isSuccessful && body?.success == true -> {
                    val detail = body.data
                    if (detail != null) {
                        emit(ApiResult.Success(detail.toDomain()))
                    } else {
                        emit(ApiResult.Error(message = "Evaluación no encontrada"))
                    }
                }
                else -> emit(
                    ApiResult.Error(
                        code = response.code(),
                        message = body?.message ?: "Error al obtener detalle de evaluación",
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error de conexión"))
        }
    }

    override suspend fun submitQuiz(quizId: Int, answers: Map<Int, Int>): Result<QuizResult> =
        runCatching {
            val requestBody = SubmitQuizRequestDto(
                answers = answers.mapKeys { it.key.toString() },
            )
            val response = api.submitQuiz(quizId, requestBody)
            val body = response.body()
            val data = body?.data
            requireNotNull(data) { body?.message ?: "Error al enviar respuestas" }
            data.toDomain()
        }
}
