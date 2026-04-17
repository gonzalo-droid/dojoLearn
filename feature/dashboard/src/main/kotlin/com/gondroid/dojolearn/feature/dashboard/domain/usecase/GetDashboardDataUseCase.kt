package com.gondroid.dojolearn.feature.dashboard.domain.usecase

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.dashboard.domain.model.CourseProgress
import com.gondroid.dojolearn.feature.dashboard.domain.model.DashboardStats
import com.gondroid.dojolearn.feature.dashboard.domain.model.Subscription
import com.gondroid.dojolearn.feature.dashboard.domain.repository.DashboardRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

data class DashboardData(
    val inProgress: List<Subscription>,
    val completed: List<Subscription>,
    val packages: List<Subscription>,
    val progress: List<CourseProgress>,
    val stats: DashboardStats,
)

class GetDashboardDataUseCase @Inject constructor(
    private val repository: DashboardRepository,
) {
    operator fun invoke(): Flow<ApiResult<DashboardData>> = flow {
        emit(ApiResult.Loading)
        try {
            val inProgressResult = repository.getSubscriptionsInProgress().first { it !is ApiResult.Loading }
            val completedResult = repository.getSubscriptionsCompleted().first { it !is ApiResult.Loading }
            val packagesResult = repository.getSubscriptionPackages().first { it !is ApiResult.Loading }

            val inProgress = when (inProgressResult) {
                is ApiResult.Success -> inProgressResult.data
                is ApiResult.Error -> { emit(inProgressResult); return@flow }
                is ApiResult.Loading -> { emit(ApiResult.Error(message = "Estado inesperado")); return@flow }
            }
            val completed = when (completedResult) {
                is ApiResult.Success -> completedResult.data
                is ApiResult.Error -> { emit(completedResult); return@flow }
                is ApiResult.Loading -> { emit(ApiResult.Error(message = "Estado inesperado")); return@flow }
            }
            val packages = when (packagesResult) {
                is ApiResult.Success -> packagesResult.data
                is ApiResult.Error -> { emit(packagesResult); return@flow }
                is ApiResult.Loading -> { emit(ApiResult.Error(message = "Estado inesperado")); return@flow }
            }

            val courseIds = (inProgress + completed).mapNotNull { it.course?.id }.distinct()
            val progressResult = if (courseIds.isNotEmpty()) {
                repository.getCoursesProgress(courseIds).first { it !is ApiResult.Loading }
            } else {
                ApiResult.Success(emptyList())
            }

            val progress = when (progressResult) {
                is ApiResult.Success -> progressResult.data
                else -> emptyList()
            }

            val stats = DashboardStats(
                inProgressCount = inProgress.size,
                completedCount = completed.size,
                packagesCount = packages.size,
                certificatesCount = completed.count { it.hasCertificate },
            )

            emit(ApiResult.Success(DashboardData(inProgress, completed, packages, progress, stats)))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(ApiResult.Error(message = e.message ?: "Error desconocido"))
        }
    }
}
