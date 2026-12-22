package com.jacqulin.calcalc.feature.home.ui.mealdetail.model

import com.jacqulin.calcalc.core.domain.model.Meal
import com.jacqulin.taskmanager.core.model.Nutrition
import kotlin.math.roundToInt

internal fun Meal.toNutrition() = Nutrition(name, weight, calories, proteins, fats, carbs, ingredient)

internal fun Meal.withNutrition(value: Nutrition) = copy(
    weight = value.weight,
    calories = value.calories,
    proteins = value.protein,
    fats = value.fat,
    carbs = value.carb,
    ingredient = value.ingredient
)

internal fun Nutrition.forPortion(grams: Int): Nutrition {
    if (weight <= 0 || grams == weight) return copy(weight = grams)
    fun scale(value: Int) = (value.toDouble() * grams / weight).roundToInt()

    // Round cumulative amounts so a complete ingredient list still adds up to the portion.
    var total = 0
    val items = ingredient.map { item ->
        val before = scale(total)
        total += item.weight
        item.copy(
            weight = scale(total) - before,
            calories = scale(item.calories),
            protein = scale(item.protein),
            fat = scale(item.fat),
            carb = scale(item.carb)
        )
    }
    return copy(
        weight = grams,
        calories = scale(calories),
        protein = scale(protein),
        fat = scale(fat),
        carb = scale(carb),
        ingredient = items
    )
}
