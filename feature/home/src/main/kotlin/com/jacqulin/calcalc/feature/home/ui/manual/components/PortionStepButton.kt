package com.jacqulin.calcalc.feature.home.ui.manual.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R

@Composable
internal fun PortionStepButton(
    increase: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val description = stringResource(if (increase) R.string.portion_more else R.string.portion_less)
    val tint = if (enabled) colors.primary else colors.onSurface.copy(alpha = 0.38f)

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(50.dp).semantics {
            role = Role.Button
            contentDescription = description
        },
        shape = RoundedCornerShape(14.dp),
        color = if (increase && enabled) colors.primary.copy(alpha = 0.1f)
        else colors.primaryContainer.copy(alpha = 0.4f)
    ) {
        Canvas(Modifier.padding(18.dp)) {
            val stroke = 2.dp.toPx()
            drawLine(
                tint,
                Offset(0f, center.y),
                Offset(size.width, center.y),
                stroke, StrokeCap.Round
            )
            if (increase) {
                drawLine(
                    tint,
                    Offset(center.x, 0f),
                    Offset(center.x, size.height),
                    stroke,
                    StrokeCap.Round
                )
            }
        }
    }
}
