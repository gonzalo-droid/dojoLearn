package com.gondroid.dojolearn.feature.dashboard.domain.repository

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.dashboard.domain.model.CourseProgress
import com.gondroid.dojolearn.feature.dashboard.domain.model.Subscription
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {
    fun getSubscriptionsInProgress(page: Int = 1): Flow<ApiResult<List<Subscription>>>
    fun getSubscriptionsCompleted(page: Int = 1): Flow<ApiResult<List<Subscription>>>
    fun getSubscriptionPackages(page: Int = 1): Flow<ApiResult<List<Subscription>>>
    fun getCoursesProgress(courseIds: List<Int>): Flow<ApiResult<List<CourseProgress>>>
}
