package com.gondroid.dojolearn.feature.auth.domain.usecase

import com.gondroid.dojolearn.feature.auth.domain.model.AuthToken
import com.gondroid.dojolearn.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginWithFacebookUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(accessToken: String): Result<AuthToken> =
        repository.loginWithFacebook(accessToken)
}
