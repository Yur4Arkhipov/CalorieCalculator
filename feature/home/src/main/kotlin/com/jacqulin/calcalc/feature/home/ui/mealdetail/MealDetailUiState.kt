package com.jacqulin.calcalc.feature.home.ui.mealdetail

import com.jacqulin.calcalc.core.domain.model.Meal
import com.jacqulin.calcalc.core.domain.model.MealType
import com.jacqulin.taskmanager.core.model.Nutrition

data class MealDetailUiState(
    val isSavingPhoto: Boolean = false,
    val lastSavedAtMillis: Long? = null,
    val isError: Boolean = false,
    val meal: Meal? = null,
    val name: String = "",
    val nutrition: Nutrition? = null,
    val description: String = "",
    val selectedMealType: MealType = MealType.BREAKFAST,
    val isFavoriteMeal: Boolean = false
)
