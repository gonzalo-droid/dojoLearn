package com.gondroid.dojolearn.feature.course.domain.usecase

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.course.domain.model.CourseFile
import com.gondroid.dojolearn.feature.course.domain.repository.CourseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCourseFilesUseCase @Inject constructor(
    private val repository: CourseRepository,
) {
    operator fun invoke(subscriptionId: Int): Flow<ApiResult<List<CourseFile>>> =
        repository.getCourseFiles(subscriptionId)
}
