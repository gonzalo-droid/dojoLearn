package com.gondroid.dojolearn.feature.course.presentation.coursedetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.course.domain.model.CourseDetail
import com.gondroid.dojolearn.feature.course.domain.model.CourseFile
import com.gondroid.dojolearn.feature.course.domain.model.Topic
import com.gondroid.dojolearn.feature.course.domain.usecase.GetCourseDetailUseCase
import com.gondroid.dojolearn.feature.course.domain.usecase.GetCourseFilesUseCase
import com.gondroid.dojolearn.feature.course.domain.usecase.GetTopicsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

enum class CourseDetailTab { Temario, Info, Documentos }

data class CourseDetailUiState(
    val courseDetail: CourseDetail? = null,
    val topics: List<Topic> = emptyList(),
    val files: List<CourseFile> = emptyList(),
    val activeTab: CourseDetailTab = CourseDetailTab.Temario,
    val expandedModuleIds: Set<Int> = emptySet(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class CourseDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCourseDetailUseCase: GetCourseDetailUseCase,
    private val getTopicsUseCase: GetTopicsUseCase,
    private val getCourseFilesUseCase: GetCourseFilesUseCase,
) : ViewModel() {

    private val subscriptionId: Int = checkNotNull(savedStateHandle["subscriptionId"])
    private val courseId: Int = checkNotNull(savedStateHandle["courseId"])

    private val _uiState = MutableStateFlow(CourseDetailUiState())
    val uiState: StateFlow<CourseDetailUiState> = _uiState.asStateFlow()

    init {
        loadAll()
    }

    fun loadAll() {
        loadCourseDetail()
        loadTopics()
        loadFiles()
    }

    fun selectTab(tab: CourseDetailTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleModule(moduleId: Int) {
        _uiState.update { state ->
            val expanded = state.expandedModuleIds.toMutableSet()
            if (expanded.contains(moduleId)) expanded.remove(moduleId) else expanded.add(moduleId)
            state.copy(expandedModuleIds = expanded)
        }
    }

    private fun loadCourseDetail() {
        getCourseDetailUseCase(subscriptionId).onEach { result ->
            when (result) {
                is ApiResult.Loading -> _uiState.update { it.copy(isLoading = true) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, courseDetail = result.data) }
            }
        }.launchIn(viewModelScope)
    }

    private fun loadTopics() {
        getTopicsUseCase(courseId).onEach { result ->
            if (result is ApiResult.Success) {
                _uiState.update { it.copy(topics = result.data) }
            }
        }.launchIn(viewModelScope)
    }

    private fun loadFiles() {
        getCourseFilesUseCase(subscriptionId).onEach { result ->
            if (result is ApiResult.Success) {
                _uiState.update { it.copy(files = result.data) }
            }
        }.launchIn(viewModelScope)
    }
}
