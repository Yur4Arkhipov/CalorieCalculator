package com.jacqulin.calcalc.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.jacqulin.calcalc.core.database.entity.IngredientEntity
import com.jacqulin.calcalc.core.database.entity.MealEntity
import com.jacqulin.calcalc.core.database.entity.MealWithIngredients
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {

    @Query("SELECT * FROM meal WHERE date = :date ORDER BY time ASC")
    fun observeMealsForDate(date: String): Flow<List<MealEntity>>

    @Query("SELECT * FROM meal WHERE isFavorite = 1 ORDER BY name ASC")
    fun observeFavoriteMeals(): Flow<List<MealEntity>>

    @Query("SELECT * FROM meal WHERE id = :id LIMIT 1")
    suspend fun getMealById(id: Int): MealEntity

    @Transaction
    @Query("SELECT * FROM meal WHERE id = :id")
    suspend fun getMealWithIngredients(id: Int): MealWithIngredients

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredients(ingredients: List<IngredientEntity>)

    @Query("UPDATE meal SET isFavorite = 0 WHERE id IN (:ids)")
    suspend fun removeFromFavorites(ids: List<Int>)

    @Update
    suspend fun updateMeal(meal: MealEntity)

    @Query("DELETE FROM ingredient WHERE mealId = :mealId")
    suspend fun deleteIngredients(mealId: Int)

    @Transaction
    suspend fun updateMealWithIngredients(meal: MealEntity, ingredients: List<IngredientEntity>) {
        updateMeal(meal)
        deleteIngredients(meal.id)
        if (ingredients.isNotEmpty()) insertIngredients(ingredients)
    }

    @Delete
    suspend fun deleteMeal(meal: MealEntity)

    @Transaction
    suspend fun insertMealWithIngredients(meal: MealEntity, ingredients: List<IngredientEntity>) {
        val generatedMealId = insertMeal(meal).toInt()
        val ingredientsWithMealId = ingredients.map { it.copy(mealId = generatedMealId) }
        insertIngredients(ingredientsWithMealId)
    }
}
