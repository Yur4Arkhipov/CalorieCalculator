package com.jacqulin.calcalc.core.data.repository

import com.jacqulin.calcalc.core.database.dao.MealDao
import com.jacqulin.calcalc.core.database.entity.IngredientEntity
import com.jacqulin.calcalc.core.database.entity.MealEntity
import com.jacqulin.calcalc.core.database.entity.toDomain
import com.jacqulin.calcalc.core.domain.model.DayData
import com.jacqulin.calcalc.core.domain.model.MacroNutrients
import com.jacqulin.calcalc.core.domain.model.Meal
import com.jacqulin.calcalc.core.domain.repository.MealRepository
import com.jacqulin.calcalc.core.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MealRepositoryImpl @Inject constructor(
    private val mealDao: MealDao,
    private val userPreferencesRepository: UserPreferencesRepository
) : MealRepository {

    private fun getDateKey(date: Date): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)
    }

    override fun observeDayData(date: Date): Flow<DayData> {
        val dateKey = getDateKey(date)

        return combine(
            mealDao.observeMealsForDate(dateKey),
            userPreferencesRepository.observeUserProfile()
        ) { entities, profile ->

            val meals = entities.map { it.toDomain() }

            val macros = MacroNutrients(
                calories = meals.sumOf { it.calories },
                protein = meals.sumOf { it.proteins },
                carb = meals.sumOf { it.carbs },
                fat = meals.sumOf { it.fats },
                caloriesGoal = profile.caloriesGoal,
                proteinsGoal = profile.proteinGoal,
                carbsGoal = profile.carbsGoal,
                fatsGoal = profile.fatGoal
            )

            DayData(
                meals = meals,
                macros = macros
            )
        }
    }

    override fun observeFavoriteMeals(): Flow<List<Meal>> {
        return mealDao.observeFavoriteMeals().map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun addMeal(date: Date, meal: Meal) {
        val dateKey = getDateKey(date)
        val mealEntity = MealEntity(
            name = meal.name,
            calories = meal.calories,
            protein = meal.proteins,
            fat = meal.fats,
            carbs = meal.carbs,
            weight = meal.weight,
            time = meal.time,
            type = meal.type,
            date = dateKey,
            imageUri = meal.imageUri
        )
        mealDao.insertMealWithIngredients(mealEntity, meal.ingredientEntities())
    }

    private fun Meal.ingredientEntities() =
        ingredient.map { ing ->
            IngredientEntity(
                mealId = id,
                name = ing.name,
                weight = ing.weight,
                calories = ing.calories,
                protein = ing.protein,
                carb = ing.carb,
                fat = ing.fat
            )
        }

    override suspend fun updateMeal(meal: Meal, replaceIngredients: Boolean) {
        val existing = mealDao.getMealById(meal.id)
        val updated = existing.copy(
            name = meal.name,
            weight = meal.weight,
            calories = meal.calories,
            protein = meal.proteins,
            fat = meal.fats,
            carbs = meal.carbs,
            imageUri = meal.imageUri,
            isFavorite = meal.isFavorite,
            type = meal.type
        )
        if (replaceIngredients) {
            mealDao.updateMealWithIngredients(updated, meal.ingredientEntities())
        } else {
            mealDao.updateMeal(updated)
        }
    }

    override suspend fun deleteMeal(meal: Meal) {
        val existing = mealDao.getMealById(meal.id)
        mealDao.deleteMeal(existing)
    }

    override suspend fun removeFromFavorites(ids: List<Int>) {
        mealDao.removeFromFavorites(ids)
    }

    override suspend fun getMealDetail(mealId: Int): Meal {
        return mealDao
            .getMealWithIngredients(mealId)
            .toDomain()
    }
}
