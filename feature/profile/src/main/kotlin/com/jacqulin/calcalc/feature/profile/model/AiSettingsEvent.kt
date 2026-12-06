package com.jacqulin.calcalc.feature.profile.model

sealed interface AiSettingsEvent {

    data object DismissHint : AiSettingsEvent

}
