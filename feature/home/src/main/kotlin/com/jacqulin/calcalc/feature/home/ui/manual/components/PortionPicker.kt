package com.jacqulin.calcalc.feature.home.ui.manual.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.feature.home.ui.components.MealPanel

@Composable
internal fun PortionPicker(
    amount: String,
    onChange: (String) -> Unit
) {
    val weight = amount.toIntOrNull() ?: 0
    val less = stringResource(R.string.portion_less)
    val more = stringResource(R.string.portion_more)

    MealPanel {
        Text(
            text = stringResource(R.string.portion_weight),
            style = MaterialTheme.typography.titleSmall
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PortionStepButton(
                increase = false,
                enabled = weight > 0
            ) { onChange((weight - 10).coerceAtLeast(0).toString()) }

            OutlinedTextField(
                value = amount,
                onValueChange = { input ->
                    if (input.length <= 4 && input.all { it in '0'..'9' }) onChange(input)
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                isError = weight == 0,
                suffix = { Text(stringResource(R.string.weight_suffix)) },
                textStyle = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center),
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            PortionStepButton(
                increase = true,
                enabled = weight < 999
            ) { onChange((weight + 10).coerceAtMost(999).toString()) }
        }

        if (weight == 0) {
            Text(stringResource(R.string.portion_invalid), color = MaterialTheme.colorScheme.error)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(50, 100, 150, 200).forEach { grams ->
                Surface(
                    onClick = { onChange(grams.toString()) },
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.home_manual_ingredient_amount, grams),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun PortionPickerPreview() {
    PortionPicker(
        amount = "100",
        onChange = {}
    )
}
