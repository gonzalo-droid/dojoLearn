package com.gondroid.dojolearn.feature.auth.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.dojolearn.core.datastore.OnboardingPreferences
import com.gondroid.dojolearn.feature.auth.domain.usecase.CheckSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SplashDestination {
    data object Login : SplashDestination
    data object Onboarding : SplashDestination
    data object Main : SplashDestination
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val checkSessionUseCase: CheckSessionUseCase,
    private val onboardingPreferences: OnboardingPreferences,
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination?>(null)
    val destination: StateFlow<SplashDestination?> = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                checkSessionUseCase(),
                onboardingPreferences.isOnboardingCompleted,
            ) { isLoggedIn, isOnboardingCompleted ->
                when {
                    isLoggedIn -> SplashDestination.Main
                    isOnboardingCompleted -> SplashDestination.Login
                    else -> SplashDestination.Onboarding
                }
            }.first().let { _destination.value = it }
        }
    }
}
