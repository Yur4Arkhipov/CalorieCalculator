package com.jacqulin.calcalc.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jacqulin.calcalc.core.domain.repository.OnboardingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class RootViewModel @Inject constructor(
    onboardingRepository: OnboardingRepository
) : ViewModel() {

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }

    val uiState: StateFlow<RootUiState> = onboardingRepository.isOnboardingCompleted
        .map { completed ->
            if (completed) RootUiState.Main else RootUiState.Onboarding
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = RootUiState.Loading
        )
}

sealed interface RootUiState {
    data object Loading : RootUiState
    data object Onboarding : RootUiState
    data object Main : RootUiState

    fun shouldKeepSplashScreen(): Boolean = this is Loading
}
