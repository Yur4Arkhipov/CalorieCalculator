package com.jacqulin.calcalc.feature.home.ui.mealdetail.model

import com.jacqulin.calcalc.core.util.effects.SnackbarMessageCode

sealed interface MealDetailEffect {
    data object CloseScreen : MealDetailEffect

    data object NavigateToBack : MealDetailEffect

    data class ShowSnackbar(
        val messageCode: SnackbarMessageCode,
        val isError: Boolean
    ) : MealDetailEffect

    data object LaunchGallery : MealDetailEffect
}
