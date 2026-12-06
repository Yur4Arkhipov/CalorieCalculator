package com.jacqulin.calcalc.feature.profile.model

import com.jacqulin.calcalc.core.domain.model.ActivityLevel
import com.jacqulin.calcalc.core.domain.model.Gender
import com.jacqulin.calcalc.core.domain.model.Goal
import com.jacqulin.calcalc.core.domain.model.UserProfile
import com.jacqulin.taskmanager.core.model.AppLanguage

data class ProfileUiState(
    val isLoading: Boolean = true,
    val userProfile: UserProfile = UserProfile(
        age = 20,
        height = 165,
        weight = 65,
        gender = Gender.MALE,
        goal = Goal.MAINTAIN,
        activityLevel = ActivityLevel.MODERATE,
        caloriesGoal = 2000,
        proteinGoal = 150,
        carbsGoal = 250,
        fatGoal = 70
    ),
    val isParamsSheetOpen: Boolean = false,
    val isMacrosSheetOpen: Boolean = false,
    val isProfileHintDismissed: Boolean = false,
    val lang: AppLanguage = AppLanguage.ENGLISH
)
