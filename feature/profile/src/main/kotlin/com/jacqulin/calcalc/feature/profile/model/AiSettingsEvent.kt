package com.jacqulin.calcalc.feature.profile.model

import com.jacqulin.calcalc.feature.profile.AiApiProvider

sealed interface AiSettingsEvent {

    data object DismissHint : AiSettingsEvent

    data class OnProviderSelected(val provider: AiApiProvider) : AiSettingsEvent

    data object OnBackClicked: AiSettingsEvent

    data class OnApiTokenChanged(val token: String) : AiSettingsEvent

    data object OnTokenVisibilityChanged: AiSettingsEvent

    data class OnBaseUrlChanged(val baseUrl: String) : AiSettingsEvent

    data object OnCheckConnection: AiSettingsEvent

}
