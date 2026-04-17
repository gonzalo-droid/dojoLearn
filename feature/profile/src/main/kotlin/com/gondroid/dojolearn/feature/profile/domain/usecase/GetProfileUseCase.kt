package com.gondroid.dojolearn.feature.profile.domain.usecase

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.profile.domain.model.UserProfile
import com.gondroid.dojolearn.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val repository: ProfileRepository,
) {
    operator fun invoke(): Flow<ApiResult<UserProfile>> = repository.getProfile()
}
