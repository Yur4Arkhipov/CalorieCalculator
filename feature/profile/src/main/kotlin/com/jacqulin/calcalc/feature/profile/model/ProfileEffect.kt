package com.jacqulin.calcalc.feature.profile.model

sealed interface ProfileEffect {

    data object NavigateToAiSettings : ProfileEffect

    data class ShowSnackbar(val message: String) : ProfileEffect
}
