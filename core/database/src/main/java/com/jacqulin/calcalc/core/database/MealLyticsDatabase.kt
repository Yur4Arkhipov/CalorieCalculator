package com.jacqulin.calcalc.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.jacqulin.calcalc.core.database.dao.MealDao
import com.jacqulin.calcalc.core.database.entity.IngredientEntity
import com.jacqulin.calcalc.core.database.entity.MealEntity

@Database(
    entities = [
        MealEntity::class,
        IngredientEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class MealLyticsDatabase : RoomDatabase() {
    abstract fun mealDao(): MealDao

//    companion object {
//        fun provideMigrations() = arrayOf()
//    }
}
