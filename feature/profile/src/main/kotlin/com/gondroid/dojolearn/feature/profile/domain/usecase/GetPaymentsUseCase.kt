package com.gondroid.dojolearn.feature.profile.domain.usecase

import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.profile.domain.model.Payment
import com.gondroid.dojolearn.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPaymentsUseCase @Inject constructor(
    private val repository: ProfileRepository,
) {
    operator fun invoke(page: Int = 1): Flow<ApiResult<List<Payment>>> =
        repository.getPayments(page)
}
