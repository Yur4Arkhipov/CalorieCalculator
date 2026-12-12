package com.jacqulin.calcalc.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.jacqulin.calcalc.core.database.dao.ProductDao
import com.jacqulin.calcalc.core.database.entity.ProductEntity

@Database(
    entities = [
        ProductEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class ProductDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
}
