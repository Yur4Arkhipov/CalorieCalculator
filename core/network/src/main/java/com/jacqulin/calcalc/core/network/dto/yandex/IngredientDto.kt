package com.jacqulin.calcalc.core.network.dto.yandex

import com.jacqulin.taskmanager.core.model.Ingredient
import kotlinx.serialization.Serializable

@Serializable
data class IngredientDto(
    val name: String,
    val weight: Int,
    val calories: Int,
    val protein: Int,
    val fat: Int,
    val carb: Int
)

fun IngredientDto.toDomain() = Ingredient(
    name = name,
    weight = weight,
    calories = calories,
    protein = protein,
    fat = fat,
    carb = carb
)

fun Ingredient.toDto(): IngredientDto {
    return IngredientDto(
        name = name,
        weight = weight,
        calories = calories,
        protein = protein,
        fat = fat,
        carb = carb
    )
}
