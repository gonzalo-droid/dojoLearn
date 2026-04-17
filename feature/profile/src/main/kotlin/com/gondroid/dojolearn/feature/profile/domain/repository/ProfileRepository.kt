package com.gondroid.dojolearn.feature.profile.domain.repository

import android.net.Uri
import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.profile.domain.model.Payment
import com.gondroid.dojolearn.feature.profile.domain.model.ProfileUpdateRequest
import com.gondroid.dojolearn.feature.profile.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun getProfile(): Flow<ApiResult<UserProfile>>
    suspend fun updateProfile(request: ProfileUpdateRequest): Result<UserProfile>
    suspend fun uploadAvatar(uri: Uri): Result<String>
    fun getPayments(page: Int = 1): Flow<ApiResult<List<Payment>>>
}
