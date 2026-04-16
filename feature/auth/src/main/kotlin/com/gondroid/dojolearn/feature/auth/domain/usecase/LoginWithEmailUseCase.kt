package com.gondroid.dojolearn.feature.auth.domain.usecase

import com.gondroid.dojolearn.feature.auth.domain.model.AuthToken
import com.gondroid.dojolearn.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginWithEmailUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthToken> =
        repository.loginWithEmail(email, password)
}
