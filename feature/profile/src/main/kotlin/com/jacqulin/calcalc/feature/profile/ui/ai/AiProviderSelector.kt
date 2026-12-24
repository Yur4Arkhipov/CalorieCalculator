package com.jacqulin.calcalc.feature.profile.ui.ai

import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.taskmanager.core.model.AiApiProvider

@Composable
fun AiProviderSelector(
    selectedProvider: AiApiProvider,
    onProviderSelected: (AiApiProvider) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .selectableGroup()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AiSelectorOption(
                label = stringResource(R.string.ai_provider_yandex),
                selected = selectedProvider == AiApiProvider.YANDEX,
                onClick = { onProviderSelected(AiApiProvider.YANDEX) },
                modifier = Modifier.weight(1f)
            )
/*            AiSelectorOption(
                label = stringResource(R.string.ai_provider_compatible),
                selected = selectedProvider == AiApiProvider.OPENAI_COMPATIBLE,
                onClick = { onProviderSelected(AiApiProvider.OPENAI_COMPATIBLE) },
                enabled = false,
                modifier = Modifier.weight(1f)
            )*/
        }
    }
}

@Composable
internal fun AiSelectorOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                enabled = enabled,
                onClick = onClick
            ),
        shape = RoundedCornerShape(11.dp),
        color = when {
            !enabled -> MaterialTheme.colorScheme.surfaceVariant
            selected -> MaterialTheme.colorScheme.surface
            else -> MaterialTheme.colorScheme.surfaceVariant
        }
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 11.dp
            ),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) {
                FontWeight.SemiBold
            } else {
                FontWeight.Normal
            },
            color = if (!enabled) {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
            } else if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AiProviderSelectorPreview() {
    CalorieCalculatorTheme {
        AiProviderSelector(
            selectedProvider = AiApiProvider.OPENAI_COMPATIBLE,
            onProviderSelected = {}
        )
    }
}
