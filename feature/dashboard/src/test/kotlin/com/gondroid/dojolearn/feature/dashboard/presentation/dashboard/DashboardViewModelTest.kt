package com.gondroid.dojolearn.feature.dashboard.presentation.dashboard

import com.gondroid.dojolearn.core.datastore.UserPreferences
import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.dashboard.domain.model.DashboardStats
import com.gondroid.dojolearn.feature.dashboard.domain.usecase.DashboardData
import com.gondroid.dojolearn.feature.dashboard.domain.usecase.GetDashboardDataUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val getDashboardDataUseCase = mockk<GetDashboardDataUseCase>()
    private val userPreferences = mockk<UserPreferences>()
    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: DashboardViewModel

    private val emptyDashboardData = DashboardData(
        inProgress = emptyList(),
        completed = emptyList(),
        packages = emptyList(),
        progress = emptyList(),
        stats = DashboardStats(0, 0, 0, 0),
    )

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { userPreferences.userName } returns flowOf("Carlos")
        every { userPreferences.userAvatar } returns flowOf(null)
        every { getDashboardDataUseCase() } returns flowOf(
            ApiResult.Loading,
            ApiResult.Success(emptyDashboardData),
        )
        viewModel = DashboardViewModel(getDashboardDataUseCase, userPreferences)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `initial load sets userName from userPreferences`() {
        assertEquals("Carlos", viewModel.uiState.value.userName)
    }

    @Test
    fun `initial load completes and sets isLoading false`() {
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `selectTab updates activeTab`() {
        viewModel.selectTab(DashboardTab.Completed)
        assertEquals(DashboardTab.Completed, viewModel.uiState.value.activeTab)
    }

    @Test
    fun `selectTab to Packages updates activeTab`() {
        viewModel.selectTab(DashboardTab.Packages)
        assertEquals(DashboardTab.Packages, viewModel.uiState.value.activeTab)
    }

    @Test
    fun `loadDashboard on error sets error message`() = runTest {
        every { getDashboardDataUseCase() } returns flowOf(
            ApiResult.Error(message = "Sin conexión"),
        )
        viewModel.loadDashboard()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Sin conexión", state.error)
        assertFalse(state.isLoading)
    }

    @Test
    fun `loadDashboard success updates stats`() = runTest {
        val stats = DashboardStats(inProgressCount = 3, completedCount = 2, packagesCount = 1, certificatesCount = 1)
        val data = emptyDashboardData.copy(stats = stats)
        every { getDashboardDataUseCase() } returns flowOf(ApiResult.Success(data))
        viewModel.loadDashboard()
        advanceUntilIdle()

        assertEquals(3, viewModel.uiState.value.stats.inProgressCount)
        assertEquals(2, viewModel.uiState.value.stats.completedCount)
    }

    @Test
    fun `default activeTab is InProgress`() {
        assertEquals(DashboardTab.InProgress, viewModel.uiState.value.activeTab)
    }
}
