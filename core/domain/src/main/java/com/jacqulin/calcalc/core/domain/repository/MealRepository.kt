package com.jacqulin.calcalc.core.domain.repository

import com.jacqulin.calcalc.core.domain.model.DayData
import com.jacqulin.calcalc.core.domain.model.Meal
import kotlinx.coroutines.flow.Flow
import java.util.Date

interface MealRepository {
    fun observeDayData(date: Date): Flow<DayData>
    fun observeFavoriteMeals(): Flow<List<Meal>>
    suspend fun addMeal(date: Date, meal: Meal)
    suspend fun updateMeal(meal: Meal, replaceIngredients: Boolean = false)
    suspend fun deleteMeal(meal: Meal)
    suspend fun removeFromFavorites(ids: List<Int>)
    suspend fun getMealDetail(mealId: Int): Meal
}
