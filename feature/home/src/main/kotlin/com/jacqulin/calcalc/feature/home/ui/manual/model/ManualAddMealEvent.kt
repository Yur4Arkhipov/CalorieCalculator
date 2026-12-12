package com.jacqulin.calcalc.feature.home.ui.manual.model

import com.jacqulin.calcalc.core.domain.model.MealType
import com.jacqulin.taskmanager.core.model.CatalogProduct

sealed class ManualAddMealEvent {
    data class AddIngredient(val product: CatalogProduct) : ManualAddMealEvent()
    data class SavePortion(val portion: MealPortion) : ManualAddMealEvent()
    data class RemoveIngredient(val barcode: String) : ManualAddMealEvent()
    data class ProductQueryChanged(val query: String) : ManualAddMealEvent()
    data class MealNameChanged(val name: String) : ManualAddMealEvent()
    data class MealWeightChanged(val weight: String) : ManualAddMealEvent()
    data class MealTypeSelected(val type: MealType) : ManualAddMealEvent()
    data class CaloriesChanged(val calories: String) : ManualAddMealEvent()
    data class ProteinsChanged(val proteins: String) : ManualAddMealEvent()
    data class FatsChanged(val fats: String) : ManualAddMealEvent()
    data class CarbsChanged(val carbs: String) : ManualAddMealEvent()
    object OnSaveClick : ManualAddMealEvent()
    object OnBackClick : ManualAddMealEvent()
    object OnSearchClick : ManualAddMealEvent()
}
