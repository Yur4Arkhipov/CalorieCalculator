package com.jacqulin.calcalc.feature.home.ui.manual.model

import com.jacqulin.calcalc.core.util.effects.SnackbarMessageCode

interface ManualAddMealEffect {
    data object CloseScreen : ManualAddMealEffect
    data object NavigateToSearch : ManualAddMealEffect
    data class ShowSnackbar(
        val messageCode: SnackbarMessageCode,
        val isError: Boolean
    ) : ManualAddMealEffect
}
