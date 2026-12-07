package com.jacqulin.calcalc.feature.profile.ui.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.taskmanager.core.model.AiApiProvider
import com.jacqulin.taskmanager.core.model.YandexModel

@Composable
fun AiApiConfigurationCard(
    selectedModel: YandexModel,
    onModelSelected: (YandexModel) -> Unit,
    provider: AiApiProvider,
    apiToken: String,
    isTokenVisible: Boolean,
    folderId: String,
    isFolderIdVisible: Boolean,
    modifier: Modifier = Modifier,
    baseUrl: String = "",
    onProviderSelected: (AiApiProvider) -> Unit,
    onApiTokenChanged: (String) -> Unit,
    onFolderIdChanged: (String) -> Unit,
    onTokenVisibilityChanged: () -> Unit,
    onFolderIdVisibilityChanged: () -> Unit,
    onBaseUrlChanged: (String) -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.ai_provider),
                modifier = modifier,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            AiProviderSelector(
                selectedProvider = provider,
                onProviderSelected = onProviderSelected
            )

            if (provider == AiApiProvider.YANDEX) {
                Text(
                    text = stringResource(R.string.ai_model),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        YandexModel.entries.forEach { model ->
                            AiSelectorOption(
                                label = model.displayName,
                                selected = selectedModel == model,
                                onClick = { onModelSelected(model) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.ai_api_token),
                modifier = modifier,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AiApiTokenField(
                    value = apiToken,
                    isVisible = isTokenVisible,
                    onValueChange = onApiTokenChanged,
                    onVisibilityChange = onTokenVisibilityChanged
                )
            }

            if (provider == AiApiProvider.YANDEX) {
                Text(
                    text = stringResource(R.string.ai_folder_id),
                    modifier = modifier,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                AiApiTokenField(
                    value = folderId,
                    isVisible = isFolderIdVisible,
                    isToken = false,
                    onValueChange = onFolderIdChanged,
                    onVisibilityChange = onFolderIdVisibilityChanged
                )

                Text(
                    text = stringResource(R.string.ai_token_security_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (provider == AiApiProvider.OPENAI_COMPATIBLE) {
                Text(
                    text = stringResource(R.string.ai_base_url),
                    modifier = modifier,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                AiBaseUrlField(
                    value = baseUrl,
                    onValueChange = onBaseUrlChanged
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiApiConfigurationCardPreview() {
    CalorieCalculatorTheme {
        AiApiConfigurationCard(
            selectedModel = YandexModel.QWEN_3_6,
            onModelSelected = {},
            provider = AiApiProvider.YANDEX,
            apiToken = "sk-example-token",
            isTokenVisible = false,
            folderId = "",
            isFolderIdVisible = false,
            baseUrl = "",
            onProviderSelected = {},
            onApiTokenChanged = {},
            onTokenVisibilityChanged = {},
            onBaseUrlChanged = {},
            onFolderIdChanged = {},
            onFolderIdVisibilityChanged = {}
        )
    }
}
