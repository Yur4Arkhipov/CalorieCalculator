package com.jacqulin.calcalc.core.domain.model

import com.jacqulin.taskmanager.core.model.Ingredient

data class Meal(
    val id: Int = 0,
    val name: String,
    val calories: Int,
    val proteins: Int = 0,
    val carbs: Int = 0,
    val fats: Int = 0,
    val weight: Int = 0,
    val time: String,
    val type: MealType,
    val imageUri: String? = null,
    val isFavorite: Boolean = false,
    val ingredient: List<Ingredient> = listOf()
)

enum class MealType {
    BREAKFAST,
    LUNCH,
    DINNER,
    SNACK
}
