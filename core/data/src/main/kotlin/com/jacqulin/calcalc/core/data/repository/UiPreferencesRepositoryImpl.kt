package com.jacqulin.calcalc.core.data.repository

import com.jacqulin.calcalc.core.datastore.UiPreferencesDataSource
import com.jacqulin.calcalc.core.domain.repository.UiPreferencesRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UiPreferencesRepositoryImpl @Inject constructor(
    private val uiPreferencesDataSource: UiPreferencesDataSource
) : UiPreferencesRepository {

    override suspend fun dismissProfileHint() =
        uiPreferencesDataSource.dismissProfileHint()

    override suspend fun isProfileHintDismissed(): Boolean =
        uiPreferencesDataSource.isProfileHintDismissed()

    override suspend fun dismissAiSettingsHint() =
        uiPreferencesDataSource.dismissAiSettingsHint()

    override suspend fun isAiSettingsHintDismissed(): Boolean =
        uiPreferencesDataSource.isAiSettingsHintDismissed()
}
