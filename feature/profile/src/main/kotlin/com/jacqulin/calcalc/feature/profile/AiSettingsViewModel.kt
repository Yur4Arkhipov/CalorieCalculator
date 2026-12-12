package com.jacqulin.calcalc.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jacqulin.calcalc.core.domain.usecase.settings.ClearAiTokensUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.ObserveYandexModelUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.SetYandexModelUseCase
import kotlinx.coroutines.flow.catch
import com.jacqulin.calcalc.core.util.errors.ErrorHandler
import kotlinx.coroutines.CancellationException
import com.jacqulin.calcalc.core.domain.usecase.settings.CheckAiTokensSavedUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.DismissAiSettingsHintUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.IsAiSettingsHintDismissedUseCase
import com.jacqulin.calcalc.core.domain.usecase.settings.SaveAiTokensUseCase
import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.feature.profile.model.AiSettingsMessage
import com.jacqulin.calcalc.feature.profile.model.AiSettingsEffect
import com.jacqulin.calcalc.feature.profile.model.AiSettingsEvent
import com.jacqulin.calcalc.feature.profile.model.AiSettingsUiState
import com.jacqulin.taskmanager.core.model.AiApiProvider
import com.jacqulin.taskmanager.core.model.AiData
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

@HiltViewModel
class AiSettingsViewModel @Inject constructor(
    observeYandexModel: ObserveYandexModelUseCase,
    private val setYandexModel: SetYandexModelUseCase,
    private val isAiSettingsHintDismissedUseCase: IsAiSettingsHintDismissedUseCase,
    private val dismissAiSettingsHintUseCase: DismissAiSettingsHintUseCase,
    private val saveAiTokensUseCase: SaveAiTokensUseCase,
    private val checkAiTokensSavedUseCase: CheckAiTokensSavedUseCase,
    private val clearAiTokensUseCase: ClearAiTokensUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(AiSettingsUiState())
    val uiState: StateFlow<AiSettingsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<AiSettingsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeYandexModel()
                .catch { error ->
                    _effects.send(AiSettingsEffect.ShowSnackbar(AiSettingsMessage.Error(ErrorHandler.mapError(error))))
                }
                .collect { model -> _uiState.update { it.copy(selectedModel = model) } }
        }
        viewModelScope.launch {
            val isHintDismissed = isAiSettingsHintDismissedUseCase()
            var areTokensSaved = false

            when (val result = checkAiTokensSavedUseCase()) {
                is Result.Success -> {
                    areTokensSaved = result.data

                }
                is Result.Error -> {
                    val message = AiSettingsMessage.Error(result.error)
                    _effects.send(AiSettingsEffect.ShowSnackbar(message))
                }
            }

            _uiState.update {
                it.copy(
                    isHintVisible = !isHintDismissed,
                    areTokensSaved = areTokensSaved
                )
            }
        }
    }

    fun onEvent(event: AiSettingsEvent) {
        when (event) {
            is AiSettingsEvent.OnModelSelected -> viewModelScope.launch {
                try {
                    setYandexModel(event.model)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _effects.send(AiSettingsEffect.ShowSnackbar(AiSettingsMessage.Error(ErrorHandler.mapError(e))))
                }
            }

            AiSettingsEvent.OnClearTokens -> clearTokens()

            AiSettingsEvent.DismissHint -> dismissHint()

            is AiSettingsEvent.OnProviderSelected -> selectProvider(event.provider)

            AiSettingsEvent.OnBackClicked -> onBackClicked()

            is AiSettingsEvent.OnApiTokenChanged -> onApiTokenChanged(event.token)

            is AiSettingsEvent.OnFolderIdChanged -> onFolderIdChanged(event.folderId)

            AiSettingsEvent.OnTokenVisibilityChanged -> onTokenVisibilityChanged()

            AiSettingsEvent.OnFolderIdVisibilityChanged -> onFolderIdVisibilityChanged()

            is AiSettingsEvent.OnBaseUrlChanged -> onBaseUrlChanged(event.baseUrl)

            is AiSettingsEvent.OnSaveTokens -> saveYandexTokens()
        }
    }

    private fun dismissHint() {
        _uiState.update { it.copy(isHintVisible = false) }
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
            it.copy(provider = provider)
        }
    }

    private fun onApiTokenChanged(token: String) {
        _uiState.update {
            it.copy(apiToken = token)
        }
    }

    private fun onFolderIdChanged(folderId: String) {
        _uiState.update {
            it.copy(folderId = folderId)
        }
    }

    private fun onTokenVisibilityChanged() {
        _uiState.update { it.copy(isTokenVisible = !it.isTokenVisible) }
    }

    private fun onFolderIdVisibilityChanged() {
        _uiState.update { it.copy(isFolderIdVisible = !it.isFolderIdVisible) }
    }

    private fun onBaseUrlChanged(baseUrl: String) {
        _uiState.update {
            it.copy(baseUrl = baseUrl)
        }
    }

    private fun clearTokens() {
        val state = _uiState.value
        if (!state.areTokensSaved || state.isUpdatingTokens) return
        _uiState.update { it.copy(isUpdatingTokens = true) }
        viewModelScope.launch {
            try {
                clearAiTokensUseCase()
                _uiState.update {
                    it.copy(
                        areTokensSaved = false,
                        apiToken = "",
                        folderId = "",
                        isTokenVisible = false,
                        isFolderIdVisible = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _effects.send(AiSettingsEffect.ShowSnackbar(AiSettingsMessage.Error(ErrorHandler.mapError(e))))
            } finally {
                _uiState.update { it.copy(isUpdatingTokens = false) }
            }
        }
    }

    private fun saveYandexTokens() {
        val state = _uiState.value
        if (!state.isYandexTokensSavingAllowed()) {
            return
        }

        _uiState.update { it.copy(isUpdatingTokens = true) }
        viewModelScope.launch {
            val aiData = AiData(
                token = state.apiToken,
                folderId = state.folderId,
            )
            val result = withContext(Dispatchers.IO) {
                saveAiTokensUseCase(aiData)
            }
            when (result) {
                is Result.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            areTokensSaved = true,
                            isUpdatingTokens = false,
                            apiToken = if (current.apiToken == state.apiToken) "" else current.apiToken,
                            folderId = if (current.folderId == state.folderId) "" else current.folderId
                        )
                    }

                    _effects.send(AiSettingsEffect.ShowSnackbar(aiData.savedFieldsMessage()))
                }

                is Result.Error -> {
                    val message = AiSettingsMessage.Error(result.error)
                    _uiState.update { it.copy(isUpdatingTokens = false) }
                    _effects.send(AiSettingsEffect.ShowSnackbar(message))
                }
            }
        }
    }
}

private fun AiData.savedFieldsMessage(): AiSettingsMessage = when {
    token.isBlank() -> AiSettingsMessage.FolderIdUpdated
    folderId.isBlank() -> AiSettingsMessage.ApiTokenUpdated
    else -> AiSettingsMessage.CredentialsUpdated
}
