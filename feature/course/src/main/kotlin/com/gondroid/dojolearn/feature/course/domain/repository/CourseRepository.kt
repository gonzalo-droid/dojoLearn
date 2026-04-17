package com.gondroid.dojolearn.feature.course.domain.repository

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.course.domain.model.CourseDetail
import com.gondroid.dojolearn.feature.course.domain.model.CourseFile
import com.gondroid.dojolearn.feature.course.domain.model.Topic
import kotlinx.coroutines.flow.Flow

interface CourseRepository {
    fun getCourseDetail(subscriptionId: Int): Flow<ApiResult<CourseDetail>>
    fun getTopics(courseId: Int): Flow<ApiResult<List<Topic>>>
    fun getCourseFiles(subscriptionId: Int): Flow<ApiResult<List<CourseFile>>>
    suspend fun markTopicComplete(courseId: Int): Result<Unit>
}
