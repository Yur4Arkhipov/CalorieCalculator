package com.jacqulin.calcalc.feature.home.ui.manual.model

import com.jacqulin.calcalc.core.domain.model.MealType
import com.jacqulin.calcalc.feature.home.model.toMealNutrition
import com.jacqulin.taskmanager.core.model.CatalogProduct
import com.jacqulin.taskmanager.core.model.Ingredient
import com.jacqulin.taskmanager.core.model.Nutrition

data class ManualAddMealUiState(
    val productQuery: String = "",
    val products: List<CatalogProduct>? = null,
    val searchFailed: Boolean = false,
    val selectedMealType: MealType = MealType.BREAKFAST,
    val mealName: String = "",
    val portions: List<MealPortion> = emptyList(),
    val weight: String = "",
    val calories: String = "",
    val proteins: String = "",
    val fats: String = "",
    val carbs: String = "",
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
) {
    val ingredients: List<Ingredient> = portions.map { it.toIngredient() }

    val searchResults: List<CatalogProduct>
        get() {
            val selectedCodes = portions.mapTo(mutableSetOf()) { it.barcode }
            return products.orEmpty().filterNot { it.barcode in selectedCodes }
        }

    val canSave: Boolean
        get() = !isSaving && !isSaved && mealName.isNotBlank() && ingredients.isNotEmpty()

    val nutrition: Nutrition
        get() = ingredients.toMealNutrition(mealName)
}
