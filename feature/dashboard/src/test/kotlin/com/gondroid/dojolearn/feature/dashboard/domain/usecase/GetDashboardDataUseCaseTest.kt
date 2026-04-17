package com.gondroid.dojolearn.feature.dashboard.domain.usecase

import app.cash.turbine.test
import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.dashboard.domain.model.DashboardStats
import com.gondroid.dojolearn.feature.dashboard.domain.repository.DashboardRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetDashboardDataUseCaseTest {

    private val repository = mockk<DashboardRepository>()
    private lateinit var useCase: GetDashboardDataUseCase

    @BeforeEach
    fun setUp() {
        useCase = GetDashboardDataUseCase(repository)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `emits Loading first`() = runTest {
        every { repository.getSubscriptionsInProgress() } returns flowOf(ApiResult.Success(emptyList()))
        every { repository.getSubscriptionsCompleted() } returns flowOf(ApiResult.Success(emptyList()))
        every { repository.getSubscriptionPackages() } returns flowOf(ApiResult.Success(emptyList()))

        useCase().test {
            assertEquals(ApiResult.Loading, awaitItem())
            val result = awaitItem()
            assertTrue(result is ApiResult.Success)
            awaitComplete()
        }
    }

    @Test
    fun `emits Success with correct stats when all repos succeed`() = runTest {
        every { repository.getSubscriptionsInProgress() } returns flowOf(ApiResult.Success(emptyList()))
        every { repository.getSubscriptionsCompleted() } returns flowOf(ApiResult.Success(emptyList()))
        every { repository.getSubscriptionPackages() } returns flowOf(ApiResult.Success(emptyList()))

        useCase().test {
            awaitItem() // Loading
            val result = awaitItem() as ApiResult.Success
            assertEquals(DashboardStats(0, 0, 0, 0), result.data.stats)
            awaitComplete()
        }
    }

    @Test
    fun `emits Error when inProgress repo fails`() = runTest {
        every { repository.getSubscriptionsInProgress() } returns flowOf(
            ApiResult.Error(message = "Network error"),
        )
        every { repository.getSubscriptionsCompleted() } returns flowOf(ApiResult.Success(emptyList()))
        every { repository.getSubscriptionPackages() } returns flowOf(ApiResult.Success(emptyList()))

        useCase().test {
            awaitItem() // Loading
            val result = awaitItem()
            assertTrue(result is ApiResult.Error)
            assertEquals("Network error", (result as ApiResult.Error).message)
            awaitComplete()
        }
    }
}
