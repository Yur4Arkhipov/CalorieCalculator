package com.jacqulin.calcalc.feature.profile.ui.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.taskmanager.core.model.AiApiProvider

@Composable
fun AiApiConfigurationCard(
    provider: AiApiProvider,
    apiToken: String,
    isTokenVisible: Boolean,
    baseUrl: String,
    onProviderSelected: (AiApiProvider) -> Unit,
    onApiTokenChanged: (String) -> Unit,
    onTokenVisibilityChanged: () -> Unit,
    onBaseUrlChanged: (String) -> Unit,
    modifier: Modifier = Modifier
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

                Text(
                    text = stringResource(R.string.ai_token_security_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (provider == AiApiProvider.OPENAI_COMPATIBLE) {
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
            provider = AiApiProvider.OPENAI_COMPATIBLE,
            apiToken = "sk-example-token",
            isTokenVisible = false,
            baseUrl = "",
            onProviderSelected = {},
            onApiTokenChanged = {},
            onTokenVisibilityChanged = {},
            onBaseUrlChanged = {}
        )
    }
}
