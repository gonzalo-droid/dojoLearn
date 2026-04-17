package com.gondroid.dojolearn.feature.course.data.repository

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.course.data.api.CourseApi
import com.gondroid.dojolearn.feature.course.domain.model.CourseDetail
import com.gondroid.dojolearn.feature.course.domain.model.CourseFile
import com.gondroid.dojolearn.feature.course.domain.model.Topic
import com.gondroid.dojolearn.feature.course.domain.repository.CourseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CourseRepositoryImpl @Inject constructor(
    private val api: CourseApi,
) : CourseRepository {

    override fun getCourseDetail(subscriptionId: Int): Flow<ApiResult<CourseDetail>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = api.getSubscriptionDetail(subscriptionId)
            val body = response.body()
            when {
                response.isSuccessful && body?.success == true -> {
                    val course = body.data?.course
                    if (course != null) {
                        emit(ApiResult.Success(course.toDomain()))
                    } else {
                        emit(ApiResult.Error(message = "Curso no encontrado"))
                    }
                }
                else -> emit(ApiResult.Error(code = response.code(), message = body?.message ?: "Error al obtener curso"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error de conexión"))
        }
    }

    override fun getTopics(courseId: Int): Flow<ApiResult<List<Topic>>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = api.getTopicsPreview(courseId)
            val body = response.body()
            when {
                response.isSuccessful && body?.success == true ->
                    emit(ApiResult.Success((body.data ?: emptyList()).map { it.toDomain() }))
                else -> emit(ApiResult.Error(code = response.code(), message = body?.message ?: "Error al obtener temario"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error de conexión"))
        }
    }

    override fun getCourseFiles(subscriptionId: Int): Flow<ApiResult<List<CourseFile>>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = api.getCourseFiles(subscriptionId)
            val body = response.body()
            when {
                response.isSuccessful && body?.success == true ->
                    emit(ApiResult.Success((body.data ?: emptyList()).map { it.toDomain() }))
                else -> emit(ApiResult.Error(code = response.code(), message = body?.message ?: "Error al obtener archivos"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error de conexión"))
        }
    }

    override suspend fun markTopicComplete(courseId: Int): Result<Unit> = runCatching {
        api.markProgress(mapOf("course_ids" to listOf(courseId)))
    }
}
