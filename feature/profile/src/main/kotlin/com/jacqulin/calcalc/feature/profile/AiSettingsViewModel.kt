package com.jacqulin.calcalc.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jacqulin.calcalc.core.domain.usecase.settings.DismissAiSettingsHintUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.IsAiSettingsHintDismissedUseCase
import com.jacqulin.calcalc.feature.profile.model.AiSettingsEvent
import com.jacqulin.calcalc.feature.profile.model.AiSettingsUiState
import com.jacqulin.calcalc.feature.profile.model.ProfileEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AiApiProvider {
    OPENAI,
    COMPATIBLE
}

sealed interface AiConnectionResult {
    data object NotChecked : AiConnectionResult
    data object Checking : AiConnectionResult
    data object Success : AiConnectionResult
    data class Failure(val reason: AiConnectionFailure) : AiConnectionResult
}

enum class AiConnectionFailure {
    MissingToken,
    InvalidEndpoint,
    InvalidToken,
    ServerError,
    NetworkError
}

@HiltViewModel
class AiSettingsViewModel @Inject constructor(
    isAiSettingsHintDismissedUseCase: IsAiSettingsHintDismissedUseCase,
    private val dismissAiSettingsHintUseCase: DismissAiSettingsHintUseCase
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(AiSettingsUiState())
    val uiState: StateFlow<AiSettingsUiState> = mutableUiState.asStateFlow()

    init {
        viewModelScope.launch {
            val isDismissed = isAiSettingsHintDismissedUseCase()
            mutableUiState.update {
                it.copy(isHintVisible = !isDismissed)
            }
        }
    }

    fun onEvent(event: AiSettingsEvent) {
        when (event) {
            AiSettingsEvent.DismissHint -> {
                mutableUiState.update {
                    it.copy(isHintVisible = false)
                }
                viewModelScope.launch {
                    dismissAiSettingsHintUseCase()
                }
            }
        }
    }

    fun onProviderSelected(provider: AiApiProvider) {
        mutableUiState.update {
            it.copy(provider = provider, connectionResult = AiConnectionResult.NotChecked)
        }
    }

    fun onApiTokenChanged(token: String) {
        mutableUiState.update {
            it.copy(apiToken = token, connectionResult = AiConnectionResult.NotChecked)
        }
    }

    fun onTokenVisibilityChanged() {
        mutableUiState.update { it.copy(isTokenVisible = !it.isTokenVisible) }
    }

    fun onBaseUrlChanged(baseUrl: String) {
        mutableUiState.update {
            it.copy(baseUrl = baseUrl, connectionResult = AiConnectionResult.NotChecked)
        }
    }

    fun checkConnection() {
        val current = mutableUiState.value
        if (current.apiToken.isBlank()) {
            mutableUiState.update {
                it.copy(connectionResult = AiConnectionResult.Failure(AiConnectionFailure.MissingToken))
            }
            return
        }

        val endpoint = when (current.provider) {
            AiApiProvider.OPENAI -> "https://api.openai.com/v1"
            AiApiProvider.COMPATIBLE -> current.baseUrl.trim().trimEnd('/')
        }
        if (!endpoint.startsWith("https://", ignoreCase = true)) {
            mutableUiState.update {
                it.copy(connectionResult = AiConnectionResult.Failure(AiConnectionFailure.InvalidEndpoint))
            }
            return
        }

        mutableUiState.update { it.copy(connectionResult = AiConnectionResult.Checking) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                requestModels(endpoint, current.apiToken.trim())
            }
            mutableUiState.update { it.copy(connectionResult = result) }
        }
    }

    private fun requestModels(endpoint: String, token: String): AiConnectionResult {
        val connection = try {
            URL("${endpoint.trimEnd('/')}/models").openConnection() as HttpURLConnection
        } catch (_: Exception) {
            return AiConnectionResult.Failure(AiConnectionFailure.InvalidEndpoint)
        }

        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Authorization", "Bearer $token")
            when (connection.responseCode) {
                in 200..299 -> AiConnectionResult.Success
                401, 403 -> AiConnectionResult.Failure(AiConnectionFailure.InvalidToken)
                else -> AiConnectionResult.Failure(AiConnectionFailure.ServerError)
            }
        } catch (_: Exception) {
            AiConnectionResult.Failure(AiConnectionFailure.NetworkError)
        } finally {
            connection.disconnect()
        }
    }
}