package com.gondroid.dojolearn.feature.auth.domain.usecase

import com.gondroid.dojolearn.feature.auth.domain.model.AuthToken
import com.gondroid.dojolearn.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginWithGoogleUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(idToken: String): Result<AuthToken> =
        repository.loginWithGoogle(idToken)
}
