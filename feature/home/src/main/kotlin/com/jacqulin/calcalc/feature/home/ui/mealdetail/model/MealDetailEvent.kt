package com.jacqulin.calcalc.feature.home.ui.mealdetail.model

import android.net.Uri
import com.jacqulin.calcalc.core.domain.model.MealType
import com.jacqulin.taskmanager.core.model.Nutrition

sealed interface MealDetailEvent {
    data class MealTypeSelected(val type: MealType) : MealDetailEvent

    data object OnFavoriteChanged : MealDetailEvent

    data class OnPhotoSelected(val uri: Uri) : MealDetailEvent

    data object OnCameraPermissionGranted : MealDetailEvent

    data class OnCameraResult(val success: Boolean) : MealDetailEvent

    data class OnNameChanged(val field: String) : MealDetailEvent

    data class PortionWeightChanged(val grams: Int) : MealDetailEvent

    data class NutritionChanged(val nutrition: Nutrition) : MealDetailEvent

    object OnBackClick : MealDetailEvent
}
