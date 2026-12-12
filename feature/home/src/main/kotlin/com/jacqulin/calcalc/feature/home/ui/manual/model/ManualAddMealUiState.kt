package com.jacqulin.calcalc.feature.home.ui.manual.model

import com.jacqulin.calcalc.core.domain.model.MealType
import com.jacqulin.taskmanager.core.model.CatalogProduct
import com.jacqulin.taskmanager.core.model.Ingredient

data class ManualAddMealUiState(
    val productQuery: String = "",
    val products: List<CatalogProduct>? = null,
    val searchFailed: Boolean = false,
    val selectedMealType: MealType = MealType.BREAKFAST,
    val mealName: String = "",
    val ingredients: List<Ingredient> = emptyList(),
    val weight: String = "",
    val calories: String = "",
    val proteins: String = "",
    val fats: String = "",
    val carbs: String = ""
)
