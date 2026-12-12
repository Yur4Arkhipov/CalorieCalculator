package com.jacqulin.calcalc.core.database.di

import com.jacqulin.calcalc.core.database.MealLyticsDatabase
import com.jacqulin.calcalc.core.database.dao.MealDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object DaosModule {

    @Provides
    fun provideMealDao(db: MealLyticsDatabase): MealDao = db.mealDao()

}
