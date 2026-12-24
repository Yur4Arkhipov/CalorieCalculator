package com.jacqulin.calcalc.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jacqulin.calcalc.core.designsystem.ErrorUiMapper
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.feature.profile.model.AiSettingsEffect
import com.jacqulin.calcalc.feature.profile.model.AiSettingsMessage
import com.jacqulin.calcalc.feature.profile.model.AiSettingsEvent
import com.jacqulin.calcalc.feature.profile.model.AiSettingsUiState
import com.jacqulin.calcalc.feature.profile.ui.ai.AiApiConfigurationCard
import com.jacqulin.calcalc.feature.profile.ui.ai.AiConnectionStatusCard
import com.jacqulin.calcalc.feature.profile.ui.ai.AiRecognitionOptionsCard
import com.jacqulin.calcalc.feature.profile.ui.ai.AiSettingsHeader
import com.jacqulin.calcalc.feature.profile.ui.ai.AiSettingsHintCard

@Composable
fun AiSettingsScreen(
    onBackClick: () -> Unit,
    viewModel: AiSettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val apiTokenUpdated = stringResource(R.string.ai_api_token_updated)
    val folderIdUpdated = stringResource(R.string.ai_folder_id_updated)
    val credentialsUpdated = stringResource(R.string.ai_credentials_updated)

    LaunchedEffect(viewModel, resources, apiTokenUpdated, folderIdUpdated, credentialsUpdated) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is AiSettingsEffect.ShowSnackbar -> {
                    val text = when (val message = effect.message) {
                        AiSettingsMessage.ApiTokenUpdated -> apiTokenUpdated
                        AiSettingsMessage.FolderIdUpdated -> folderIdUpdated
                        AiSettingsMessage.CredentialsUpdated -> credentialsUpdated
                        is AiSettingsMessage.Error -> resources.getString(ErrorUiMapper.messageRes(message.cause))
                    }
                    snackbarHostState.showSnackbar(text)
                }
                is AiSettingsEffect.NavigateToBack -> onBackClick()
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }
    ) { innerPadding ->
        AiSettingsScreenContent(
            uiState = uiState,
            modifier = Modifier.padding(innerPadding),
            onEvent = viewModel::onEvent,
        )
    }
}

@Composable
fun AiSettingsScreenContent(
    uiState: AiSettingsUiState,
    onEvent: (AiSettingsEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    fun onOutsideAction(event: AiSettingsEvent) {
        focusManager.clearFocus()
        onEvent(event)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(focusManager) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            }
            .verticalScroll(
                state = rememberScrollState(),
                overscrollEffect = null
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AiSettingsHeader {
            onOutsideAction(AiSettingsEvent.OnBackClicked)
        }

        AiConnectionStatusCard(isConnected = uiState.areTokensSaved)

        if (uiState.isHintVisible) {
            AiSettingsHintCard(
                title = stringResource(R.string.ai_hint_title),
                message = stringResource(R.string.ai_hint_message),
                onDismiss = {
                    onOutsideAction(AiSettingsEvent.DismissHint)
                },
            )
        }

        AiApiConfigurationCard(
            selectedModel = uiState.selectedModel,
            onModelSelected = { onOutsideAction(AiSettingsEvent.OnModelSelected(it)) },
            provider = uiState.provider,
            apiToken = uiState.apiToken,
            isTokenVisible = uiState.isTokenVisible,
            folderId = uiState.folderId,
            isFolderIdVisible = uiState.isFolderIdVisible,
            onProviderSelected = { provider ->
                onOutsideAction(AiSettingsEvent.OnProviderSelected(provider))
            },
            onApiTokenChanged = { token ->
                onEvent(AiSettingsEvent.OnApiTokenChanged(token))
            },
            onFolderIdChanged = { folderId ->
                onEvent(AiSettingsEvent.OnFolderIdChanged(folderId))
            },
            onTokenVisibilityChanged = {
                onEvent(AiSettingsEvent.OnTokenVisibilityChanged)
            },
            onFolderIdVisibilityChanged = {
                onEvent(AiSettingsEvent.OnFolderIdVisibilityChanged)
            },
            onBaseUrlChanged = { baseUrl ->
                onEvent(AiSettingsEvent.OnBaseUrlChanged(baseUrl))
            }
        )

        Button(
            onClick = {
                onOutsideAction(
                    AiSettingsEvent.OnSaveTokens(
                        token = uiState.apiToken,
                        baseUrl = uiState.baseUrl
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = uiState.isYandexTokensSavingAllowed(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = stringResource(R.string.ai_save_tokens),
                fontWeight = FontWeight.SemiBold
            )
        }

//        AiConnectionFeedback(result = uiState.connectionResult)

        if (uiState.areTokensSaved) {
            AiRecognitionOptionsCard()

            TextButton(
                onClick = { onOutsideAction(AiSettingsEvent.OnClearTokens) },
                enabled = !uiState.isUpdatingTokens,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = stringResource(R.string.ai_clear_tokens),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun AiSettingsScreenContentPreview() {
    CalorieCalculatorTheme {
        AiSettingsScreenContent(
            uiState = AiSettingsUiState(),
            onEvent = {},
        )
    }
}
