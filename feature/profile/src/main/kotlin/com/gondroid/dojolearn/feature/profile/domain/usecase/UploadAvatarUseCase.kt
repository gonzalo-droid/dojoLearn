package com.gondroid.dojolearn.feature.profile.domain.usecase

import android.net.Uri
import com.gondroid.dojolearn.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class UploadAvatarUseCase @Inject constructor(
    private val repository: ProfileRepository,
) {
    suspend operator fun invoke(uri: Uri): Result<String> = repository.uploadAvatar(uri)
}
