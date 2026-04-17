package com.gondroid.dojolearn.feature.dashboard.domain.usecase

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.dashboard.domain.model.CourseProgress
import com.gondroid.dojolearn.feature.dashboard.domain.repository.DashboardRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCoursesProgressUseCase @Inject constructor(
    private val repository: DashboardRepository,
) {
    operator fun invoke(courseIds: List<Int>): Flow<ApiResult<List<CourseProgress>>> =
        repository.getCoursesProgress(courseIds)
}
