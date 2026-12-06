package com.jacqulin.calcalc.feature.profile.ui.ai

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme

@Composable
fun AiApiTokenField(
    value: String,
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    isToken: Boolean = true,
    onValueChange: (String) -> Unit,
    onVisibilityChange: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            if (isToken) Text("sk-••••••••••••••")
            else Text("a1••••••••••••••") },
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        visualTransformation = if (isVisible) VisualTransformation.None
            else PasswordVisualTransformation(),
        trailingIcon = {
            Icon(
                painter = if (isVisible) painterResource(R.drawable.ic_visibility_off)
                    else painterResource(R.drawable.ic_visibility_on),
                contentDescription = stringResource(
                    if (isVisible) R.string.ai_hide_token else R.string.ai_show_token
                ),
                modifier = Modifier
                    .size(20.dp)
                    .clickable(
                        indication = null,
                        interactionSource = null,
                        onClick = onVisibilityChange
                    )
            )
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun AiApiTokenFieldPreview() {
    CalorieCalculatorTheme {
        AiApiTokenField(
            value = "sk-example-token",
            isVisible = false,
            onValueChange = {},
            onVisibilityChange = {}
        )
    }
}
