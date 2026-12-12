package com.jacqulin.calcalc.feature.profile.model

import com.jacqulin.taskmanager.core.model.AiApiProvider
import com.jacqulin.taskmanager.core.model.YandexModel

sealed interface AiSettingsEvent {
    data class OnModelSelected(val model: YandexModel) : AiSettingsEvent
    data object OnClearTokens : AiSettingsEvent

    data object DismissHint : AiSettingsEvent

    data class OnProviderSelected(val provider: AiApiProvider) : AiSettingsEvent

    data object OnBackClicked: AiSettingsEvent

    data class OnApiTokenChanged(val token: String) : AiSettingsEvent

    data class OnFolderIdChanged(val folderId: String): AiSettingsEvent

    data object OnTokenVisibilityChanged: AiSettingsEvent

    data object OnFolderIdVisibilityChanged: AiSettingsEvent

    data class OnBaseUrlChanged(val baseUrl: String) : AiSettingsEvent

    data class OnSaveTokens(val token: String, val baseUrl: String): AiSettingsEvent

}
