package com.jacqulin.calcalc.feature.home.ui.manual.model

import com.jacqulin.calcalc.core.domain.model.MealType
import com.jacqulin.calcalc.feature.home.model.toMealNutrition
import com.jacqulin.taskmanager.core.model.CatalogProduct
import com.jacqulin.taskmanager.core.model.Ingredient
import com.jacqulin.taskmanager.core.model.Nutrition
import kotlin.math.roundToInt

data class ManualAddMealUiState(
    val productQuery: String = "",
    val products: List<CatalogProduct>? = null,
    val searchFailed: Boolean = false,
    val selectedMealType: MealType = MealType.BREAKFAST,
    val mealName: String = "",
    val selectedProducts: List<CatalogProduct> = emptyList(),
    val weight: String = "",
    val calories: String = "",
    val proteins: String = "",
    val fats: String = "",
    val carbs: String = "",
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
) {
    val ingredients: List<Ingredient> = selectedProducts.map { product ->
        Ingredient(
            name = product.name,
            weight = 100,
            calories = product.kcal100.roundToInt(),
            protein = product.protein100.roundToInt(),
            fat = product.fat100.roundToInt(),
            carb = product.carbs100.roundToInt()
        )
    }

    val searchResults: List<CatalogProduct>
        get() {
            val selectedCodes = selectedProducts.mapTo(mutableSetOf()) { it.barcode }
            return products.orEmpty().filterNot { it.barcode in selectedCodes }
        }

    val canSave: Boolean
        get() = !isSaving && !isSaved && mealName.isNotBlank() && ingredients.isNotEmpty()

    val nutrition: Nutrition
        get() = ingredients.toMealNutrition(mealName)
}
