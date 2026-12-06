package com.jacqulin.calcalc.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jacqulin.calcalc.core.domain.model.ActivityLevel
import com.jacqulin.calcalc.core.domain.model.Gender
import com.jacqulin.calcalc.core.domain.model.Goal
import com.jacqulin.calcalc.core.domain.model.UserProfile
import com.jacqulin.calcalc.core.domain.repository.UserPreferencesRepository
import com.jacqulin.calcalc.core.domain.usecase.settings.DismissProfileHintUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.GetLanguageUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.IsProfileHintDismissedUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.SetLanguageUseCase
import com.jacqulin.calcalc.feature.profile.model.ProfileEffect
import com.jacqulin.calcalc.feature.profile.model.ProfileEvent
import com.jacqulin.calcalc.feature.profile.model.ProfileUiState
import com.jacqulin.taskmanager.core.model.AppLanguage
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    isProfileHintDismissedUseCase: IsProfileHintDismissedUseCase,
    private val dismissProfileHintUseCase: DismissProfileHintUseCase,
    getLanguageUseCase: GetLanguageUseCase,
    private val setLanguageUseCase: SetLanguageUseCase
) : ViewModel() {

    private val localState = MutableStateFlow(ProfileUiState())

    private val selectedLanguage = MutableStateFlow(getLanguageUseCase())

    private val _effects = Channel<ProfileEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            val isDismissed = isProfileHintDismissedUseCase()
            localState.update {
                it.copy(isProfileHintDismissed = isDismissed)
            }
        }
    }

    val uiState: StateFlow<ProfileUiState> = combine(
        userPreferencesRepository.observeUserProfile(),
        localState,
        selectedLanguage
    ) { profile, local, lang ->
        local.copy(
            isLoading = false,
            userProfile = profile,
            lang = lang
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ProfileUiState(isLoading = true)
    )

    fun onEvent(event: ProfileEvent) {
        when (event) {
            ProfileEvent.OpenParamsSheet   -> localState.update { it.copy(isParamsSheetOpen = true) }
            ProfileEvent.CloseParamsSheet  -> localState.update { it.copy(isParamsSheetOpen = false) }
            ProfileEvent.OpenMacrosSheet   -> localState.update { it.copy(isMacrosSheetOpen = true) }
            ProfileEvent.CloseMacrosSheet  -> localState.update { it.copy(isMacrosSheetOpen = false) }
            ProfileEvent.DismissProfileHint -> {
                localState.update {
                    it.copy(isProfileHintDismissed = true)
                }
                viewModelScope.launch {
                    dismissProfileHintUseCase()
                }
            }
            is ProfileEvent.SaveParams     -> saveParams(event)
            is ProfileEvent.SaveMacros     -> saveMacros(event)
            is ProfileEvent.OnLanguageSelected -> onLanguageSelected(event.language)
            ProfileEvent.OnAiSettingsClicked -> {
                viewModelScope.launch {
                    _effects.send(ProfileEffect.NavigateToAiSettings)
                }
            }
        }
    }

    private fun onLanguageSelected(language: AppLanguage) {
        setLanguageUseCase(language)
        selectedLanguage.value = language
    }

    private fun saveParams(event: ProfileEvent.SaveParams) {
        val bmr = if (event.gender == Gender.MALE) {
            10.0 * event.weight + 6.25 * event.height - 5.0 * event.age + 5
        } else {
            10.0 * event.weight + 6.25 * event.height - 5.0 * event.age - 161
        }
        val activityMultiplier = when (event.activityLevel) {
            ActivityLevel.SEDENTARY   -> 1.2
            ActivityLevel.LIGHT       -> 1.375
            ActivityLevel.MODERATE    -> 1.55
            ActivityLevel.ACTIVE      -> 1.725
            ActivityLevel.VERY_ACTIVE -> 1.9
        }
        val tdee = bmr * activityMultiplier
        val calories = when (event.goal) {
            Goal.LOSE_WEIGHT -> (tdee * 0.85).toInt()
            Goal.MAINTAIN    -> tdee.toInt()
            Goal.GAIN_WEIGHT -> (tdee * 1.15).toInt()
        }
        val protein = (event.weight * 1.8).toInt()
        val fat     = (event.weight * 1.0).toInt()
        val carbs   = ((calories - protein * 4 - fat * 9) / 4).coerceAtLeast(0)

        viewModelScope.launch {
            userPreferencesRepository.saveUserData(
                UserProfile(
                    age = event.age, height = event.height, weight = event.weight,
                    gender = event.gender, goal = event.goal, activityLevel = event.activityLevel,
                    caloriesGoal = calories, proteinGoal = protein,
                    carbsGoal = carbs, fatGoal = fat
                )
            )
            localState.update { it.copy(isParamsSheetOpen = false) }
        }
    }

    private fun saveMacros(event: ProfileEvent.SaveMacros) {
        viewModelScope.launch {
            val current = uiState.value.userProfile
            userPreferencesRepository.saveUserData(
                current.copy(
                    caloriesGoal = event.calories,
                    proteinGoal  = event.protein,
                    carbsGoal    = event.carbs,
                    fatGoal      = event.fat
                )
            )
            localState.update { it.copy(isMacrosSheetOpen = false) }
        }
    }
}
