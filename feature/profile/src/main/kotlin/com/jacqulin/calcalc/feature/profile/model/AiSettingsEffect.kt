package com.jacqulin.calcalc.feature.profile.model

import com.jacqulin.calcalc.core.util.errors.AppError

interface AiSettingsEffect {

    data object NavigateToBack : AiSettingsEffect

    data class ShowSnackbar(val message: AiSettingsMessage) : AiSettingsEffect
}

sealed interface AiSettingsMessage {
    data object ApiTokenUpdated : AiSettingsMessage
    data object FolderIdUpdated : AiSettingsMessage
    data object CredentialsUpdated : AiSettingsMessage
    data class Error(val cause: AppError) : AiSettingsMessage
}
