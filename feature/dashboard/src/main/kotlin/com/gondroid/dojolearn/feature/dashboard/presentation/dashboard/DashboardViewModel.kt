package com.gondroid.dojolearn.feature.dashboard.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.dojolearn.core.datastore.UserPreferences
import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.dashboard.domain.model.DashboardStats
import com.gondroid.dojolearn.feature.dashboard.domain.model.Subscription
import com.gondroid.dojolearn.feature.dashboard.domain.usecase.DashboardData
import com.gondroid.dojolearn.feature.dashboard.domain.usecase.GetDashboardDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class CourseWithProgress(
    val subscription: Subscription,
    val progress: Float,
)

enum class DashboardTab(val label: String) {
    InProgress("En progreso"),
    Completed("Completados"),
    Packages("Paquetes"),
}

data class DashboardUiState(
    val userName: String = "",
    val userAvatar: String? = null,
    val stats: DashboardStats = DashboardStats(0, 0, 0, 0),
    val activeTab: DashboardTab = DashboardTab.InProgress,
    val inProgressCourses: List<CourseWithProgress> = emptyList(),
    val completedCourses: List<CourseWithProgress> = emptyList(),
    val packages: List<Subscription> = emptyList(),
    val overallProgress: Float = 0f,
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getDashboardDataUseCase: GetDashboardDataUseCase,
    private val userPreferences: UserPreferences,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadUser()
        loadDashboard()
    }

    private fun loadUser() {
        userPreferences.userName.onEach { name ->
            _uiState.update { it.copy(userName = name ?: "") }
        }.launchIn(viewModelScope)
        userPreferences.userAvatar.onEach { avatar ->
            _uiState.update { it.copy(userAvatar = avatar) }
        }.launchIn(viewModelScope)
    }

    fun loadDashboard() {
        getDashboardDataUseCase().onEach { result ->
            when (result) {
                is ApiResult.Loading -> _uiState.update { it.copy(isLoading = true, error = null) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                is ApiResult.Success -> _uiState.update { mapDashboardData(it, result.data) }
            }
        }.launchIn(viewModelScope)
    }

    fun selectTab(tab: DashboardTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    private fun mapDashboardData(current: DashboardUiState, data: DashboardData): DashboardUiState {
        val progressMap = data.progress.associateBy { it.courseId }
        val inProgressCourses = data.inProgress.map { sub ->
            CourseWithProgress(sub, progressMap[sub.courseId]?.percentage ?: 0f)
        }
        val completedCourses = data.completed.map { sub ->
            CourseWithProgress(sub, progressMap[sub.courseId]?.percentage ?: 100f)
        }
        val overallProgress = if (data.progress.isNotEmpty()) {
            data.progress.map { it.percentage }.average().toFloat()
        } else 0f

        return current.copy(
            isLoading = false,
            error = null,
            stats = data.stats,
            inProgressCourses = inProgressCourses,
            completedCourses = completedCourses,
            packages = data.packages,
            overallProgress = overallProgress,
        )
    }
}
