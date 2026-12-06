package com.jacqulin.calcalc.feature.profile.model

import com.jacqulin.calcalc.core.domain.model.ActivityLevel
import com.jacqulin.calcalc.core.domain.model.Gender
import com.jacqulin.calcalc.core.domain.model.Goal
import com.jacqulin.taskmanager.core.model.AppLanguage

sealed interface ProfileEvent {
    data object OpenParamsSheet : ProfileEvent
    data object CloseParamsSheet : ProfileEvent
    data class SaveParams(
        val age: Int, val height: Int, val weight: Int,
        val gender: Gender, val goal: Goal, val activityLevel: ActivityLevel
    ) : ProfileEvent
    data object OpenMacrosSheet : ProfileEvent
    data object CloseMacrosSheet : ProfileEvent
    data class SaveMacros(
        val calories: Int, val protein: Int,
        val carbs: Int, val fat: Int
    ) : ProfileEvent
    data object DismissProfileHint : ProfileEvent
    data class OnLanguageSelected(val language: AppLanguage) : ProfileEvent
    data object OnAiSettingsClicked : ProfileEvent
}
