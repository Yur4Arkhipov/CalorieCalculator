package com.jacqulin.calcalc.feature.home.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.core.designsystem.theme.CarbsMain
import com.jacqulin.calcalc.core.designsystem.theme.FatMain
import com.jacqulin.calcalc.core.designsystem.theme.ProteinMain
import com.jacqulin.taskmanager.core.model.Nutrition

@Composable
internal fun NutritionSummary(
    nutrition: Nutrition,
    title: String,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    action: (@Composable () -> Unit)? = null
) {
    MealPanel(containerColor) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.weight(1f)
            )
            action?.invoke()
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = nutrition.calories.toString(),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.alignByBaseline()
            )

            Text(
                text = stringResource(R.string.calories_suffix),
                modifier = Modifier.alignByBaseline()
            )
        }

        val macros = listOf(
            Triple(R.string.proteins, nutrition.protein, ProteinMain),
            Triple(R.string.fats, nutrition.fat, FatMain),
            Triple(R.string.carbs, nutrition.carb, CarbsMain)
        )

        val segments = macros.filter { it.second > 0 }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(4.dp)),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            segments.forEach { (_, grams, color) ->
                Spacer(Modifier
                    .weight(grams.toFloat())
                    .height(6.dp)
                    .background(color, RoundedCornerShape(4.dp))
                )
            }
        }

        Row {
            macros.forEach { (label, grams, color) ->
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier
                            .size(8.dp)
                            .background(color, RoundedCornerShape(4.dp))
                        )

                        Spacer(Modifier.width(6.dp))

                        Text(
                            text = stringResource(label),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    Text(
                        text = "$grams ${stringResource(R.string.weight_suffix)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
internal fun MealPanel(
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NutritionSummaryPreview() {
    CalorieCalculatorTheme {
        NutritionSummary(
            nutrition = Nutrition("Berry oat bowl", 270, 287, 23, 4, 42, emptyList()),
            title = stringResource(R.string.home_manual_total_nutrition)
        )
    }
}
