package com.jacqulin.calcalc.feature.profile.model

import com.jacqulin.taskmanager.core.model.AiApiProvider
import com.jacqulin.taskmanager.core.model.YandexModel

data class AiSettingsUiState(
    val provider: AiApiProvider = AiApiProvider.YANDEX,
    val selectedModel: YandexModel = YandexModel.QWEN_3_6,
    val apiToken: String = "",
    val isTokenVisible: Boolean = false,
    val folderId: String = "",
    val isFolderIdVisible: Boolean = false,
    val baseUrl: String = "",
    val isHintVisible: Boolean = false,
    val areTokensSaved: Boolean = false,
    val isUpdatingTokens: Boolean = false,
) {
    fun isYandexTokensSavingAllowed(): Boolean = !isUpdatingTokens && if (areTokensSaved) {
        apiToken.isNotBlank() || folderId.isNotBlank()
    } else {
        apiToken.isNotBlank() && folderId.isNotBlank()
    }
}
