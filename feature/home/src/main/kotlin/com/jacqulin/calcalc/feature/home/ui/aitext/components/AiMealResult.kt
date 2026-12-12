package com.jacqulin.calcalc.feature.home.ui.aitext.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.extensions.displayName
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.core.designsystem.theme.CarbsMain
import com.jacqulin.calcalc.core.designsystem.theme.FatMain
import com.jacqulin.calcalc.core.designsystem.theme.ProteinMain
import com.jacqulin.calcalc.core.domain.model.MealType
import com.jacqulin.calcalc.feature.home.ui.components.CreateMealHeader
import com.jacqulin.taskmanager.core.model.Ingredient
import com.jacqulin.taskmanager.core.model.Nutrition

internal enum class MealEditor { Name, Nutrition, Ingredient }

@Composable
internal fun AiMealResult(
    nutrition: Nutrition,
    mealType: MealType,
    enabled: Boolean,
    onBack: () -> Unit,
    onAnalyze: () -> Unit,
    onChange: (Nutrition) -> Unit,
    modifier: Modifier = Modifier
) {
    var editor by rememberSaveable { mutableStateOf<MealEditor?>(null) }
    var ingredientIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CreateMealHeader(
            title = stringResource(R.string.home_ai_add_meal),
            onBackClick = onBack
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = nutrition.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                enabled = enabled,
                onClick = { editor = MealEditor.Name }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = stringResource(R.string.ai_rename),
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Text(
            text = stringResource(R.string.ai_meal_weight, mealType.displayName(), nutrition.weight),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        ResultPanel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.ai_estimated),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.weight(1f),
                )

                Text(
                    text = stringResource(R.string.ai_edit_nutrition),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(
                            interactionSource = null,
                            indication = ripple(color = MaterialTheme.colorScheme.primary),
                            enabled = enabled,
                            role = Role.Button,
                            onClick = { editor = MealEditor.Nutrition }
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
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

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                macros.forEach { (_, grams, color) ->
                    Spacer(Modifier
                        .weight(grams.coerceAtLeast(1).toFloat())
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

        ResultPanel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.review_meal_ingredients),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )

                Text(
                    text = stringResource(R.string.ai_add),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(
                            interactionSource = null,
                            indication = ripple(color = MaterialTheme.colorScheme.primary),
                            enabled = enabled,
                            role = Role.Button,
                            onClick = {
                                ingredientIndex = null
                                editor = MealEditor.Ingredient
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }

            nutrition.ingredient.forEachIndexed { index, item ->
                if (index > 0) HorizontalDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(
                            interactionSource = null,
                            indication = ripple(color = MaterialTheme.colorScheme.primary),
                            enabled = enabled,
                            role = Role.Button
                        ) {
                            ingredientIndex = index
                            editor = MealEditor.Ingredient
                        }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(item.name)
                        Text(
                            text = "${item.weight} ${stringResource(R.string.weight_suffix)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(stringResource(R.string.home_ai_text_calories_suffix, item.calories))
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_forward),
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            
            Text(
                text = stringResource(R.string.ai_ingredient_totals), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = stringResource(R.string.ai_analyze_again),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clickable(
                    enabled = enabled,
                    onClick = onAnalyze
                )
                .align(Alignment.CenterHorizontally)
                .padding(16.dp)
        )
    }

    editor?.let { mode ->
        MealResultEditor(
            mode,
            nutrition,
            ingredientIndex,
            onDismiss = { editor = null },
            onSave = {
                onChange(it)
                editor = null
            }
        )
    }
}

@Composable
private fun ResultPanel(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface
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

@Preview(name = "Результат анализа", locale = "ru", showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun AiMealResultPreview() {
    CalorieCalculatorTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AiMealResult(
                nutrition = Nutrition(
                    name = "Курица с рисом",
                    weight = 350,
                    calories = 414,
                    protein = 42,
                    fat = 6,
                    carb = 48,
                    ingredient = listOf(
                        Ingredient("Курица на гриле", 120, 198, 36, 6, 0),
                        Ingredient("Варёный рис", 150, 188, 4, 0, 42),
                        Ingredient("Брокколи на пару", 80, 28, 2, 0, 6)
                    )
                ),
                mealType = MealType.BREAKFAST,
                enabled = true,
                onBack = {},
                onAnalyze = {},
                onChange = {}
            )
        }
    }
}
