package com.gondroid.dojolearn.feature.dashboard.data.repository

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.dashboard.data.api.DashboardApi
import com.gondroid.dojolearn.feature.dashboard.domain.model.CourseProgress
import com.gondroid.dojolearn.feature.dashboard.domain.model.Subscription
import com.gondroid.dojolearn.feature.dashboard.domain.repository.DashboardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardRepositoryImpl @Inject constructor(
    private val api: DashboardApi,
) : DashboardRepository {

    override fun getSubscriptionsInProgress(page: Int): Flow<ApiResult<List<Subscription>>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = api.getSubscriptions(isFinished = 0, notInLearningPackage = 1, page = page)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                emit(ApiResult.Success((body.data ?: emptyList()).map { it.toDomain() }))
            } else {
                emit(ApiResult.Error(code = response.code(), message = body?.message ?: "Error al obtener suscripciones"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error de conexión"))
        }
    }

    override fun getSubscriptionsCompleted(page: Int): Flow<ApiResult<List<Subscription>>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = api.getSubscriptions(isFinished = 1, page = page)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                emit(ApiResult.Success((body.data ?: emptyList()).map { it.toDomain() }))
            } else {
                emit(ApiResult.Error(code = response.code(), message = body?.message ?: "Error al obtener suscripciones"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error de conexión"))
        }
    }

    override fun getSubscriptionPackages(page: Int): Flow<ApiResult<List<Subscription>>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = api.getSubscriptions(classification = "learning_package", page = page)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                emit(ApiResult.Success((body.data ?: emptyList()).map { it.toDomain() }))
            } else {
                emit(ApiResult.Error(code = response.code(), message = body?.message ?: "Error al obtener paquetes"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error de conexión"))
        }
    }

    override fun getCoursesProgress(courseIds: List<Int>): Flow<ApiResult<List<CourseProgress>>> = flow {
        emit(ApiResult.Loading)
        try {
            val response = api.getCoursesProgress(mapOf("course_ids" to courseIds))
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                emit(ApiResult.Success((body.data ?: emptyList()).map { it.toDomain() }))
            } else {
                emit(ApiResult.Error(code = response.code(), message = body?.message ?: "Error al obtener progreso"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error de conexión"))
        }
    }
}
