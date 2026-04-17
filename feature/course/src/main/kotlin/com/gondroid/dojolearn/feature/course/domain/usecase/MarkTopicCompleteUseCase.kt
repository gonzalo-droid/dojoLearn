package com.gondroid.dojolearn.feature.course.domain.usecase

import com.gondroid.dojolearn.feature.course.domain.repository.CourseRepository
import javax.inject.Inject

class MarkTopicCompleteUseCase @Inject constructor(
    private val repository: CourseRepository,
) {
    suspend operator fun invoke(courseId: Int): Result<Unit> =
        repository.markTopicComplete(courseId)
}
