package com.jacqulin.calcalc.feature.profile.model

import com.jacqulin.taskmanager.core.model.AiApiProvider

data class AiSettingsUiState(
    val provider: AiApiProvider = AiApiProvider.YANDEX,
    val apiToken: String = "",
    val isTokenVisible: Boolean = false,
    val folderId: String = "",
    val isFolderIdVisible: Boolean = false,
    val baseUrl: String = "",
    val isHintVisible: Boolean = false,
    val areTokensSaved: Boolean = false,
    val isUpdatingTokens: Boolean = false,
) {
    fun isYandexTokensSavingAllowed() = apiToken.isNotBlank()
}
