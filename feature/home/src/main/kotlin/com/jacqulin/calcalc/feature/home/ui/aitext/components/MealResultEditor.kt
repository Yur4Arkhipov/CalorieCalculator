package com.jacqulin.calcalc.feature.home.ui.aitext.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.feature.home.model.toMealNutrition
import com.jacqulin.taskmanager.core.model.Ingredient
import com.jacqulin.taskmanager.core.model.Nutrition
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MealResultEditor(
    mode: MealEditor,
    meal: Nutrition,
    index: Int?,
    onDismiss: () -> Unit,
    mealDetails: Boolean = false,
    onSave: (Nutrition) -> Unit
) {
    ModalBottomSheet(
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetGesturesEnabled = false,
        dragHandle = null
    ) {
        MealResultEditorContent(mode, meal, index, onDismiss, onSave, mealDetails)
    }
}

@Composable
private fun MealResultEditorContent(
    mode: MealEditor,
    meal: Nutrition,
    index: Int?,
    onDismiss: () -> Unit,
    onSave: (Nutrition) -> Unit,
    mealDetails: Boolean = false
) {
    val ingredientMode = mode == MealEditor.Ingredient
    val item = if (ingredientMode && index != null) meal.ingredient[index] else null
    val initial = item ?: if (ingredientMode) Ingredient("", 0, 0, 0, 0, 0) else
        Ingredient(meal.name, meal.weight, meal.calories, meal.protein, meal.fat, meal.carb)
    var name by rememberSaveable { mutableStateOf(initial.name) }
    var weight by rememberSaveable { mutableStateOf(initial.weight.takeIf { it > 0 }?.toString().orEmpty()) }
    var calories by rememberSaveable { mutableStateOf(initial.calories.toString()) }
    var protein by rememberSaveable { mutableStateOf(initial.protein.toString()) }
    var fat by rememberSaveable { mutableStateOf(initial.fat.toString()) }
    var carbs by rememberSaveable { mutableStateOf(initial.carb.toString()) }
    val title = when (mode) {
        MealEditor.Name -> R.string.ai_rename
        MealEditor.Nutrition -> R.string.ai_edit_nutrition
        MealEditor.Ingredient -> if (item == null) R.string.ai_add_ingredient else R.string.ai_edit_ingredient
    }
    val validNumbers = listOf(calories, protein, fat, carbs).all { it.toIntOrNull() != null }
    val valid = when (mode) {
        MealEditor.Name -> name.isNotBlank()
        MealEditor.Nutrition -> validNumbers
        MealEditor.Ingredient -> name.isNotBlank() && (weight.toIntOrNull() ?: 0) > 0 && validNumbers
    }

    Column(
        modifier =  Modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = onDismiss
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_cancel),
                    contentDescription = stringResource(R.string.home_alert_dialog_close),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (mode != MealEditor.Nutrition) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                label = {
                    Text(
                        text =  stringResource(if (ingredientMode)
                            R.string.ai_ingredient_name
                        else
                            R.string.home_manual_field_product_name)
                    )
                }
            )
        }

        if (mealDetails && mode == MealEditor.Nutrition) {
            if (meal.weight > 0) {
                Text(
                    stringResource(R.string.detail_portion_hint, meal.weight),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumberInput(R.string.calories, calories, R.string.calories_suffix, Modifier.weight(1f)) {
                    calories = it
                }
                NumberInput(R.string.proteins, protein, R.string.weight_suffix, Modifier.weight(1f)) {
                    protein = it
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumberInput(R.string.carbs, carbs, R.string.weight_suffix, Modifier.weight(1f)) {
                    carbs = it
                }
                NumberInput(R.string.fats, fat, R.string.weight_suffix, Modifier.weight(1f)) {
                    fat = it
                }
            }
        } else if (mode != MealEditor.Name) {
            if (!ingredientMode) Text(stringResource(R.string.ai_adjust_estimate))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (ingredientMode) {
                    NumberInput(
                        R.string.profile_weight,
                        weight,
                        R.string.weight_suffix,
                        Modifier.weight(1f)
                    ) { next ->
                        weight = next
                        val grams = next.toIntOrNull()
                        if (item != null && item.weight > 0 && grams != null) {
                            fun scaled(amount: Int) = (amount.toDouble() * grams / item.weight).roundToInt().toString()
                            calories = scaled(item.calories)
                            protein = scaled(item.protein)
                            fat = scaled(item.fat)
                            carbs = scaled(item.carb)
                        }
                    }
                }

                NumberInput(
                    R.string.calories,
                    calories,
                    R.string.calories_suffix,
                    Modifier.weight(1f)
                ) { calories = it }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberInput(
                    R.string.proteins,
                    protein,
                    R.string.weight_suffix,
                    Modifier.weight(1f)
                ) { protein = it }

                NumberInput(
                    R.string.fats,
                    fat,
                    R.string.weight_suffix,
                    Modifier.weight(1f)) { fat = it }

                NumberInput(
                    R.string.carbs,
                    carbs,
                    R.string.weight_suffix,
                    Modifier.weight(1f)
                ) { carbs = it }
            }

            Text(
                text = stringResource(if (ingredientMode)
                    R.string.ai_scale_note
                else
                    R.string.ai_manual_note
                ),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Button(
            enabled = valid,
            onClick = {
                val result = when (mode) {
                    MealEditor.Name -> meal.copy(name = name.trim())
                    MealEditor.Nutrition -> meal.copy(
                        calories = calories.toInt(),
                        protein = protein.toInt(),
                        fat = fat.toInt(),
                        carb = carbs.toInt()
                    )
                    MealEditor.Ingredient -> {
                        val changed = Ingredient(
                            name.trim(),
                            weight.toInt(),
                            calories.toInt(),
                            protein.toInt(),
                            fat.toInt(),
                            carbs.toInt()
                        )
                        val items = meal.ingredient.toMutableList()
                        if (index == null) items.add(changed) else items[index] = changed
                        items.toMealNutrition(meal.name)
                    }
                }
                onSave(result)
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            val label = when {
                ingredientMode -> R.string.ai_save_ingredient
                mealDetails && mode == MealEditor.Nutrition -> R.string.detail_apply_nutrition
                else -> R.string.ai_save_changes
            }
            Text(stringResource(label))
        }

        if (ingredientMode && index != null) {
            TextButton(
                onClick = {
                    onSave(
                        meal.ingredient.filterIndexed { i, _ -> i != index }.toMealNutrition(meal.name)
                    )
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = stringResource(R.string.ai_remove_ingredient),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
internal fun NumberInput(
    label: Int,
    value: String,
    unit: Int,
    modifier: Modifier,
    onChange: (String) -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.labelMedium
        )

        OutlinedTextField(
            value = value,
            onValueChange = {
                if (it.isEmpty() || (it.all { digit -> digit in '0'..'9' } && it.toIntOrNull() != null))
                    onChange(it)
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            suffix = { Text(stringResource(unit)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
    }
}

@Composable
private fun EditorPreview(mode: MealEditor, index: Int? = null, mealDetails: Boolean = false) {
    CalorieCalculatorTheme {
        Surface {
            MealResultEditorContent(
                mode = mode,
                meal = Nutrition(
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
                index = index,
                onDismiss = {},
                mealDetails = mealDetails,
                onSave = {}
            )
        }
    }
}

@Preview(name = "Название блюда", locale = "ru", widthDp = 390)
@Composable
private fun MealNameEditorPreview() = EditorPreview(MealEditor.Name)

@Preview(name = "КБЖУ блюда", locale = "ru", widthDp = 390)
@Composable
private fun NutritionEditorPreview() = EditorPreview(MealEditor.Nutrition)

@Preview(name = "Edit nutrition", locale = "en", widthDp = 390)
@Composable
private fun MealDetailEditorPreview() = EditorPreview(MealEditor.Nutrition, mealDetails = true)

@Preview(name = "Редактирование ингредиента", locale = "ru", widthDp = 390)
@Composable
private fun EditIngredientPreview() = EditorPreview(MealEditor.Ingredient, index = 0)

@Preview(name = "Добавление ингредиента", locale = "ru", widthDp = 390)
@Composable
private fun AddIngredientPreview() = EditorPreview(MealEditor.Ingredient)
