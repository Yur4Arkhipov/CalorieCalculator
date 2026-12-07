package com.jacqulin.calcalc.core.network.di

import com.jacqulin.calcalc.core.network.source.YandexNetworkDataSource
import com.jacqulin.calcalc.core.network.source.YandexNetworkDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkDataSourceModule {

    @Binds
    @Singleton
    internal abstract fun bindsProfileNetworkDataSource(
        impl: YandexNetworkDataSourceImpl,
    ): YandexNetworkDataSource
}
