package com.jacqulin.calcalc.feature.home.ui.manual.model

import com.jacqulin.taskmanager.core.model.CatalogProduct
import com.jacqulin.taskmanager.core.model.Ingredient
import kotlin.math.roundToInt

/** A serving in this meal. The catalog product always keeps its original values. */
data class MealPortion(
    val product: CatalogProduct,
    val amount: Int = 100,
    val kcal100: Double = product.kcal100,
    val protein100: Double = product.protein100,
    val fat100: Double = product.fat100,
    val carbs100: Double = product.carbs100
) {
    val barcode: String get() = product.barcode

    fun toIngredient() = Ingredient(
        name = product.name,
        weight = amount,
        calories = (kcal100 * amount / 100).roundToInt(),
        protein = (protein100 * amount / 100).roundToInt(),
        fat = (fat100 * amount / 100).roundToInt(),
        carb = (carbs100 * amount / 100).roundToInt()
    )
}
