package com.jacqulin.calcalc.feature.profile.ui.ai

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.feature.profile.AiConnectionFailure
import com.jacqulin.calcalc.feature.profile.AiConnectionResult

@Composable
fun AiConnectionFeedback(
    result: AiConnectionResult,
    modifier: Modifier = Modifier
) {
    when (result) {
        AiConnectionResult.NotChecked,
        AiConnectionResult.Checking -> Unit

        AiConnectionResult.Success -> {
            Text(
                text = stringResource(R.string.ai_connection_success),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        is AiConnectionResult.Failure -> {
            val messageId = when (result.reason) {
                AiConnectionFailure.MissingToken -> R.string.ai_error_missing_token
                AiConnectionFailure.InvalidEndpoint -> R.string.ai_error_invalid_endpoint
                AiConnectionFailure.InvalidToken -> R.string.ai_error_invalid_token
                AiConnectionFailure.ServerError -> R.string.ai_error_server
                AiConnectionFailure.NetworkError -> R.string.ai_error_network
            }

            Card(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_error),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )

                    Spacer(Modifier.width(8.dp))

                    Column {
                        Text(
                            text = stringResource(R.string.ai_connection_error_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = stringResource(messageId),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiConnectionSuccessPreview() {
    CalorieCalculatorTheme {
        AiConnectionFeedback(result = AiConnectionResult.Success)
    }
}

@Preview(showBackground = true)
@Composable
private fun AiConnectionErrorPreview() {
    CalorieCalculatorTheme {
        AiConnectionFeedback(
            result = AiConnectionResult.Failure(AiConnectionFailure.InvalidToken)
        )
    }
}
