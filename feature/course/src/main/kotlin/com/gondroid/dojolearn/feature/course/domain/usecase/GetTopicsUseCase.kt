package com.gondroid.dojolearn.feature.course.domain.usecase

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.course.domain.model.Topic
import com.gondroid.dojolearn.feature.course.domain.repository.CourseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTopicsUseCase @Inject constructor(
    private val repository: CourseRepository,
) {
    operator fun invoke(courseId: Int): Flow<ApiResult<List<Topic>>> =
        repository.getTopics(courseId)
}
