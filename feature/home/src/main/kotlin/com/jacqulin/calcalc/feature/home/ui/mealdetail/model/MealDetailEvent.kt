package com.jacqulin.calcalc.feature.home.ui.mealdetail.model

import android.net.Uri
import com.jacqulin.calcalc.core.domain.model.MealType

sealed interface MealDetailEvent {
    data class MealTypeSelected(val type: MealType) : MealDetailEvent

    data object OnFavoriteChanged : MealDetailEvent

    data class OnPhotoSelected(val uri: Uri) : MealDetailEvent

    data object OnPhotoClicked : MealDetailEvent

    data class OnNameChanged(val field: String) : MealDetailEvent

//    data class PortionWeightChanged(val weight: String) : MealDetailEvent

    object OnBackClick : MealDetailEvent
}
