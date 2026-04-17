package com.gondroid.dojolearn.feature.course.domain.usecase

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.course.domain.model.CourseDetail
import com.gondroid.dojolearn.feature.course.domain.repository.CourseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCourseDetailUseCase @Inject constructor(
    private val repository: CourseRepository,
) {
    operator fun invoke(subscriptionId: Int): Flow<ApiResult<CourseDetail>> =
        repository.getCourseDetail(subscriptionId)
}
