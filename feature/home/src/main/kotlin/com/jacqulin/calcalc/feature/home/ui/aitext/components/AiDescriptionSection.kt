package com.jacqulin.calcalc.feature.home.ui.aitext.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme

private const val MaxDescriptionLength = 200

@Composable
fun AiDescriptionSection(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    var showHelp by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.ai_description_title),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Box {
                IconButton(onClick = { showHelp = true }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_help_outline),
                        contentDescription = stringResource(R.string.home_ai_text_how_does_it_work),
                        modifier = Modifier.size(20.dp),
                        tint = colors.onSurfaceVariant
                    )
                }
                DropdownMenu(expanded = showHelp, onDismissRequest = { showHelp = false }) {
                    Text(
                        text = stringResource(R.string.home_ai_text_how_work_description),
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = { if (it.length <= MaxDescriptionLength) onValueChange(it) },
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 136.dp),
            shape = RoundedCornerShape(16.dp),
            placeholder = { Text(stringResource(R.string.ai_description_example)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                unfocusedBorderColor = colors.outlineVariant,
                unfocusedPlaceholderColor = colors.onSurfaceVariant
            )
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.ai_description_hint),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.ai_description_count, value.length, MaxDescriptionLength),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiDescriptionSectionPreview() {
    CalorieCalculatorTheme {
        AiDescriptionSection(value = "", onValueChange = {}, enabled = true)
    }
}
