package com.jacqulin.calcalc.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.feature.profile.model.AiSettingsEvent
import com.jacqulin.calcalc.feature.profile.model.AiSettingsUiState
import com.jacqulin.calcalc.feature.profile.ui.ai.AiApiConfigurationCard
import com.jacqulin.calcalc.feature.profile.ui.ai.AiConnectionFeedback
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
    AiSettingsScreenContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onBackClick = onBackClick,
        onProviderSelected = viewModel::onProviderSelected,
        onApiTokenChanged = viewModel::onApiTokenChanged,
        onTokenVisibilityChanged = viewModel::onTokenVisibilityChanged,
        onBaseUrlChanged = viewModel::onBaseUrlChanged,
        onCheckConnection = viewModel::checkConnection
    )
}

@Composable
fun AiSettingsScreenContent(
    uiState: AiSettingsUiState,
    onEvent: (AiSettingsEvent) -> Unit,
    onBackClick: () -> Unit,
    onProviderSelected: (AiApiProvider) -> Unit,
    onApiTokenChanged: (String) -> Unit,
    onTokenVisibilityChanged: () -> Unit,
    onBaseUrlChanged: (String) -> Unit,
    onCheckConnection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(focusManager) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.changes.any { it.pressed && !it.previousPressed }) {
                                focusManager.clearFocus()
                            }
                        }
                    }
                }
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AiSettingsHeader {
                onBackClick()
            }

            AiConnectionStatusCard(isConnected = uiState.isConnected)

            if (uiState.isHintVisible) {
                AiSettingsHintCard(
                    title = stringResource(R.string.ai_hint_title),
                    message = stringResource(R.string.ai_hint_message),
                    onDismiss = {
                        onEvent(AiSettingsEvent.DismissHint)
                    },
                )
            }

            AiApiConfigurationCard(
                provider = uiState.provider,
                apiToken = uiState.apiToken,
                isTokenVisible = uiState.isTokenVisible,
                baseUrl = uiState.baseUrl,
                onProviderSelected = onProviderSelected,
                onApiTokenChanged = onApiTokenChanged,
                onTokenVisibilityChanged = onTokenVisibilityChanged,
                onBaseUrlChanged = onBaseUrlChanged
            )

            Button(
                onClick = onCheckConnection,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = uiState.connectionResult != AiConnectionResult.Checking,
                shape = RoundedCornerShape(14.dp)
            ) {
                if (uiState.connectionResult == AiConnectionResult.Checking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(stringResource(R.string.ai_checking_connection))
                } else {
                    Text(
                        text = stringResource(R.string.ai_check_connection),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            AiConnectionFeedback(result = uiState.connectionResult)

            if (uiState.connectionResult == AiConnectionResult.Success) {
                AiRecognitionOptionsCard()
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
            onBackClick = {},
            onProviderSelected = {},
            onApiTokenChanged = {},
            onTokenVisibilityChanged = {},
            onBaseUrlChanged = {},
            onCheckConnection = {}
        )
    }
}
