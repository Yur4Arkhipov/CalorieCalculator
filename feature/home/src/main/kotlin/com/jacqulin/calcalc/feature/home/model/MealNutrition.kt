package com.jacqulin.calcalc.feature.home.model

import com.jacqulin.taskmanager.core.model.Ingredient
import com.jacqulin.taskmanager.core.model.Nutrition

internal fun List<Ingredient>.toMealNutrition(name: String): Nutrition = Nutrition(
    name = name,
    ingredient = this,
    weight = sumOf { it.weight },
    calories = sumOf { it.calories },
    protein = sumOf { it.protein },
    fat = sumOf { it.fat },
    carb = sumOf { it.carb }
)
