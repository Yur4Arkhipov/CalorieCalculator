package com.jacqulin.calcalc.feature.profile.model

interface AiSettingsEffect {

    data object NavigateToBack : AiSettingsEffect

    data class ShowSnackbar(val message: String) : AiSettingsEffect
}
