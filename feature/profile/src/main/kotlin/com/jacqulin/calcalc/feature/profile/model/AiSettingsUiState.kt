package com.jacqulin.calcalc.feature.profile.model

import com.jacqulin.taskmanager.core.model.AiApiProvider

data class AiSettingsUiState(
    val provider: AiApiProvider = AiApiProvider.YANDEX,
    val apiToken: String = "",
    val baseUrl: String = "",
    val isTokenVisible: Boolean = false,
    val isHintVisible: Boolean = false,
    val areTokensSaved: Boolean = false,
) {
    fun isYandexTokensSavingAllowed() = apiToken.isNotBlank()
}
