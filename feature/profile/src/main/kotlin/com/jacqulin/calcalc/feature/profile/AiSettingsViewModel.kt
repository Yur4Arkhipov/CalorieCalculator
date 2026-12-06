package com.jacqulin.calcalc.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jacqulin.calcalc.core.domain.usecase.settings.DismissAiSettingsHintUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.IsAiSettingsHintDismissedUseCase
import com.jacqulin.calcalc.feature.profile.model.AiSettingsEffect
import com.jacqulin.calcalc.feature.profile.model.AiSettingsEvent
import com.jacqulin.calcalc.feature.profile.model.AiSettingsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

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
    private val _uiState = MutableStateFlow(AiSettingsUiState())
    val uiState: StateFlow<AiSettingsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<AiSettingsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            val isDismissed = isAiSettingsHintDismissedUseCase()
            _uiState.update {
                it.copy(isHintVisible = !isDismissed)
            }
        }
    }

    fun onEvent(event: AiSettingsEvent) {
        when (event) {
            AiSettingsEvent.DismissHint -> dismissHint()
            
            is AiSettingsEvent.OnProviderSelected -> selectProvider(event.provider)

            AiSettingsEvent.OnBackClicked -> onBackClicked()

            is AiSettingsEvent.OnApiTokenChanged -> onApiTokenChanged(event.token)

            AiSettingsEvent.OnTokenVisibilityChanged -> onTokenVisibilityChanged()

            is AiSettingsEvent.OnBaseUrlChanged -> onBaseUrlChanged(event.baseUrl)

            AiSettingsEvent.OnCheckConnection -> checkConnection()
        }
    }

    private fun dismissHint() {
        _uiState.update {
            it.copy(isHintVisible = false)
        }
        viewModelScope.launch {
            dismissAiSettingsHintUseCase()
        }
    }

    private fun onBackClicked() {
        viewModelScope.launch {
            _effects.send(AiSettingsEffect.NavigateToBack)
        }
    }

    private fun selectProvider(provider: AiApiProvider) {
        _uiState.update {
            it.copy(provider = provider, connectionResult = AiConnectionResult.NotChecked)
        }
    }

    private fun onApiTokenChanged(token: String) {
        _uiState.update {
            it.copy(apiToken = token, connectionResult = AiConnectionResult.NotChecked)
        }
    }

    private fun onTokenVisibilityChanged() {
        _uiState.update { it.copy(isTokenVisible = !it.isTokenVisible) }
    }

    private fun onBaseUrlChanged(baseUrl: String) {
        _uiState.update {
            it.copy(baseUrl = baseUrl, connectionResult = AiConnectionResult.NotChecked)
        }
    }

    private fun checkConnection() {
        val current = _uiState.value
        if (current.apiToken.isBlank()) {
            _uiState.update {
                it.copy(connectionResult = AiConnectionResult.Failure(AiConnectionFailure.MissingToken))
            }
            return
        }

        val endpoint = when (current.provider) {
            AiApiProvider.OPENAI -> "https://api.openai.com/v1"
            AiApiProvider.COMPATIBLE -> current.baseUrl.trim().trimEnd('/')
        }
        if (!endpoint.startsWith("https://", ignoreCase = true)) {
            _uiState.update {
                it.copy(connectionResult = AiConnectionResult.Failure(AiConnectionFailure.InvalidEndpoint))
            }
            return
        }

        _uiState.update { it.copy(connectionResult = AiConnectionResult.Checking) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                requestModels(endpoint, current.apiToken.trim())
            }
            _uiState.update { it.copy(connectionResult = result) }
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