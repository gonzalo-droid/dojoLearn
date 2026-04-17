package com.gondroid.dojolearn.feature.profile.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gondroid.dojolearn.core.datastore.UserPreferences
import com.gondroid.dojolearn.core.network.ApiResult
import com.gondroid.dojolearn.feature.profile.domain.model.UserProfile
import com.gondroid.dojolearn.feature.profile.domain.usecase.GetProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class ProfileUiState(
    val profile: UserProfile? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val userPreferences: UserPreferences,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        getProfileUseCase().onEach { result ->
            when (result) {
                is ApiResult.Loading -> _uiState.update { it.copy(isLoading = true, error = null) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
                is ApiResult.Success -> {
                    val profile = result.data
                    _uiState.update { it.copy(isLoading = false, profile = profile) }
                    userPreferences.saveUser(
                        id = profile.id,
                        email = profile.email,
                        name = profile.name,
                        avatar = profile.avatarUrl,
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}
