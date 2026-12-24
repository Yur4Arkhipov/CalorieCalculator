package com.jacqulin.calcalc.feature.home.ui.mealdetail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.feature.home.ui.aitext.components.MealEditor
import com.jacqulin.calcalc.feature.home.ui.aitext.components.MealResultEditor
import com.jacqulin.calcalc.feature.home.ui.aitext.components.NumberInput
import com.jacqulin.calcalc.feature.home.ui.components.NutritionSummary
import com.jacqulin.calcalc.feature.home.ui.manual.components.PortionStepButton
import com.jacqulin.calcalc.feature.home.ui.review.IngredientUi
import com.jacqulin.calcalc.feature.home.ui.review.components.IngredientCard
import com.jacqulin.taskmanager.core.model.Ingredient
import com.jacqulin.taskmanager.core.model.Nutrition

@Composable
internal fun MealDetailNutrition(
    nutrition: Nutrition,
    onWeightChange: (Int) -> Unit,
    onApply: (Nutrition) -> Unit
) {
    var editor by rememberSaveable { mutableStateOf<MealEditor?>(null) }
    var index by rememberSaveable { mutableStateOf<Int?>(null) }
    val focus = LocalFocusManager.current
    fun edit(mode: MealEditor, item: Int? = null) {
        focus.clearFocus()
        index = item
        editor = mode
    }

    Column(
        modifier = Modifier.padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PortionWeight(nutrition.weight, onWeightChange)
        NutritionSummary(
            nutrition = nutrition,
            title = stringResource(R.string.detail_nutrition)
        ) {
            Text(
                text = stringResource(R.string.ai_edit_nutrition),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        interactionSource = null,
                        indication = ripple(color = MaterialTheme.colorScheme.primary),
                        role = Role.Button,
                        onClick = { edit(MealEditor.Nutrition) }
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.review_meal_ingredients), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = nutrition.ingredient.size.toString(),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
            TextButton(onClick = { edit(MealEditor.Ingredient) }) {
                Icon(painterResource(R.drawable.ic_add), null, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.ai_add_ingredient))
            }
        }
        if (nutrition.ingredient.isEmpty()) {
            Text(
                stringResource(R.string.detail_no_ingredients),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        nutrition.ingredient.forEachIndexed { position, item ->
            IngredientCard(
                ingredient = IngredientUi(
                    name = item.name,
                    weight = item.weight.toString(),
                    calories = item.calories.toString(),
                    protein = item.protein.toString(),
                    fat = item.fat.toString(),
                    carb = item.carb.toString()
                ),
                onEdit = { edit(MealEditor.Ingredient, position) }
            )
        }
    }

    val selectedIndex = index
    if (selectedIndex != null && selectedIndex !in nutrition.ingredient.indices) return
    editor?.let { mode ->
        MealResultEditor(
            mode = mode,
            meal = nutrition,
            index = selectedIndex,
            mealDetails = true,
            onDismiss = { editor = null },
            onSave = {
                editor = null
                onApply(it)
            }
        )
    }
}

@Composable
private fun PortionWeight(grams: Int, onChange: (Int) -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.portion_weight), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.detail_total_weight),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            PortionStepButton(increase = false, enabled = grams > 1) {
                onChange((grams - 10).coerceAtLeast(1))
            }
            Surface(
                onClick = {
                    focus.clearFocus()
                    editing = true
                },
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    stringResource(R.string.home_manual_ingredient_amount, grams),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            PortionStepButton(increase = true, enabled = grams < 9999) {
                onChange((grams + 10).coerceAtMost(9999))
            }
        }
    }
    if (editing) {
        var input by rememberSaveable { mutableStateOf(grams.takeIf { it > 0 }?.toString().orEmpty()) }
        val value = input.toIntOrNull() ?: 0
        AlertDialog(
            onDismissRequest = { editing = false },
            text = {
                NumberInput(R.string.portion_weight, input, R.string.weight_suffix, Modifier.fillMaxWidth()) {
                    if (it.length <= 4) input = it
                }
            },
            confirmButton = {
                TextButton(enabled = value > 0, onClick = {
                    editing = false
                    onChange(value)
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { editing = false }) { Text(stringResource(R.string.home_dialog_cancel)) }
            }
        )
    }
}

@Preview(locale = "en", showBackground = true, widthDp = 390)
@Composable
private fun MealDetailNutritionPreview() {
    CalorieCalculatorTheme {
        MealDetailNutrition(
            nutrition = Nutrition(
                "Chicken & quinoa bowl", 275, 406, 42, 14, 26,
                listOf(
                    Ingredient("Grilled chicken", 120, 198, 37, 4, 0),
                    Ingredient("Cooked quinoa", 100, 120, 4, 2, 21),
                    Ingredient("Avocado", 55, 88, 1, 8, 5)
                )
            ),
            onWeightChange = {},
            onApply = {}
        )
    }
}
