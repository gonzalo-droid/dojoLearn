package com.gondroid.dojolearn.feature.profile.domain.usecase

import com.gondroid.dojolearn.feature.profile.domain.model.ProfileUpdateRequest
import com.gondroid.dojolearn.feature.profile.domain.model.UserProfile
import com.gondroid.dojolearn.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class UpdateProfileUseCase @Inject constructor(
    private val repository: ProfileRepository,
) {
    suspend operator fun invoke(request: ProfileUpdateRequest): Result<UserProfile> =
        repository.updateProfile(request)
}
