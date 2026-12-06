package com.jacqulin.calcalc.feature.profile.model

import com.jacqulin.calcalc.feature.profile.AiApiProvider
import com.jacqulin.calcalc.feature.profile.AiConnectionResult

data class AiSettingsUiState(
    val provider: AiApiProvider = AiApiProvider.OPENAI,
    val apiToken: String = "",
    val isTokenVisible: Boolean = false,
    val baseUrl: String = "",
    val isHintVisible: Boolean = false,
    val connectionResult: AiConnectionResult = AiConnectionResult.NotChecked,
    // Will be derived from DataStore when credential persistence is implemented.
    val isConnected: Boolean = false
)
