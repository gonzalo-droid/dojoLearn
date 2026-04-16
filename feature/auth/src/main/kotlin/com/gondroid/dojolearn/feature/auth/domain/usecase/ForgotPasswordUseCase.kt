package com.gondroid.dojolearn.feature.auth.domain.usecase

import com.gondroid.dojolearn.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class ForgotPasswordUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String): Result<Unit> =
        repository.forgotPassword(email)
}
