package com.jacqulin.calcalc.core.domain.repository

interface UiPreferencesRepository {
    suspend fun dismissProfileHint()
    suspend fun isProfileHintDismissed(): Boolean
    suspend fun dismissAiSettingsHint()
    suspend fun isAiSettingsHintDismissed(): Boolean
}
