package com.jacqulin.calcalc.feature.profile.ui.ai

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme

@Composable
fun AiBaseUrlField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(stringResource(R.string.ai_base_url_placeholder)) },
        singleLine = true,
        shape = MaterialTheme.shapes.large
    )
}

@Preview(showBackground = true)
@Composable
private fun AiBaseUrlFieldPreview() {
    CalorieCalculatorTheme {
        AiBaseUrlField(
            value = "",
            onValueChange = {}
        )
    }
}
