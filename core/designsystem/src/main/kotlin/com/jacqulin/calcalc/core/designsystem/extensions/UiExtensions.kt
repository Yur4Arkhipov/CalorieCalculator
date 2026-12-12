package com.jacqulin.calcalc.core.designsystem.extensions

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.domain.model.MealType

@Composable
fun MealType.displayName(): String {
    return when (this) {
        MealType.BREAKFAST -> stringResource(R.string.meal_type_breakfast)
        MealType.LUNCH     -> stringResource(R.string.meal_type_lunch)
        MealType.DINNER    -> stringResource(R.string.meal_type_dinner)
        MealType.SNACK     -> stringResource(R.string.meal_type_snack)
    }
}

@Composable
fun Modifier.shimmerEffect(
    isActive: Boolean
): Modifier {
    if (!isActive) return this

    val transition = rememberInfiniteTransition(
        label = "shimmer"
    )

    val progress by transition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1500,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerProgress"
    )

    return this.drawWithContent {
        drawContent()

        val center = size.width * progress
        val shimmerWidth = size.width * 0.3f

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.3f),
                    Color.Transparent
                ),
                start = Offset(
                    center - shimmerWidth, 0f
                ),
                end = Offset(
                    center + shimmerWidth, size.height
                )
            )
        )
    }
}
