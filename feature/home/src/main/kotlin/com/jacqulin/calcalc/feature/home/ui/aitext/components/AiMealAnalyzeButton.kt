package com.jacqulin.calcalc.feature.home.ui.aitext.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.extensions.shimmerEffect
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme

@Composable
fun AiMealAnalyzeButton(
    isEnabled: Boolean,
    isProcessing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .shimmerEffect(isProcessing),
        shape = RoundedCornerShape(10.dp),
        enabled = isEnabled && !isProcessing,
        colors = ButtonDefaults.buttonColors(
            disabledContainerColor = if (isProcessing)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = if (isProcessing)
                MaterialTheme.colorScheme.onPrimary
            else
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        )
    ) {
        if (!isProcessing) {
            Icon(
                painter = painterResource(R.drawable.ic_ai),
                contentDescription = null,
                tint = if (!isEnabled)
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                else
                    MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))
        }

        Text(
            text = stringResource(
                if (isProcessing)
                    R.string.home_ai_text_analyzing
                else
                    R.string.home_ai_text_analyze
            ),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 4.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AiMealAnalyzeButtonPreview() {
    CalorieCalculatorTheme {
        AiMealAnalyzeButton(
            isEnabled = true,
            isProcessing = false,
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AiMealAnalyzeButtonNotEnablePreview() {
    CalorieCalculatorTheme {
        AiMealAnalyzeButton(
            isEnabled = false,
            isProcessing = false,
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AiMealAnalyzeButtonProcessingPreview() {
    CalorieCalculatorTheme {
        AiMealAnalyzeButton(
            isEnabled = true,
            isProcessing = true,
            onClick = {}
        )
    }
}
