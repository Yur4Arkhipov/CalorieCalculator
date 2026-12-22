package com.jacqulin.calcalc.feature.home.ui.mealdetail.model

import android.net.Uri
import com.jacqulin.calcalc.core.util.effects.SnackbarMessageCode

sealed interface MealDetailEffect {
    data object CloseScreen : MealDetailEffect

    data object NavigateToBack : MealDetailEffect

    data class ShowSnackbar(
        val messageCode: SnackbarMessageCode,
        val isError: Boolean
    ) : MealDetailEffect

    data class LaunchCamera(val uri: Uri) : MealDetailEffect
}
