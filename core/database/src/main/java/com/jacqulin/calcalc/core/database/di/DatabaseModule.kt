package com.jacqulin.calcalc.core.database.di

import android.content.Context
import androidx.room.Room
import com.jacqulin.calcalc.core.database.MealLyticsDatabase
import com.jacqulin.calcalc.core.database.ProductDatabase
import com.jacqulin.calcalc.core.database.dao.ProductDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MealLyticsDatabase =
        Room.databaseBuilder(
            context,
            MealLyticsDatabase::class.java,
            "meal_db"
        )
//            .addMigrations(*provideMigrations())
            .build()

    @Provides
    @Singleton
    fun provideProductDatabase(@ApplicationContext context: Context): ProductDatabase =
        Room.databaseBuilder(context, ProductDatabase::class.java, "products_ru.db")
            .createFromAsset("databases/products_ru.db")
            // Only the read-only product catalog is replaced. User meals live in meal_db.
            .fallbackToDestructiveMigrationFrom(true, 1)
            .build()

    @Provides
    fun provideProductDao(db: ProductDatabase): ProductDao = db.productDao()
}
