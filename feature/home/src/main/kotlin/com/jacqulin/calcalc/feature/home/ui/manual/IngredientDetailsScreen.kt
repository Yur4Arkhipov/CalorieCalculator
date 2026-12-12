package com.jacqulin.calcalc.feature.home.ui.manual

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.feature.home.model.toMealNutrition
import com.jacqulin.calcalc.feature.home.ui.components.CreateMealHeader
import com.jacqulin.calcalc.feature.home.ui.components.MealPanel
import com.jacqulin.calcalc.feature.home.ui.components.NutritionSummary
import com.jacqulin.calcalc.feature.home.ui.manual.components.PortionPicker
import com.jacqulin.calcalc.feature.home.ui.manual.model.MealPortion
import com.jacqulin.taskmanager.core.model.CatalogProduct

@Composable
internal fun IngredientDetailsScreen(
    initial: MealPortion,
    selected: Boolean,
    onBackClick: () -> Unit,
    onConfirm: (MealPortion) -> Unit
) {
    val product = initial.product
    var amount by rememberSaveable { mutableStateOf(initial.amount.toString()) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var kcal by rememberSaveable { mutableStateOf(initial.kcal100.toString()) }
    var protein by rememberSaveable { mutableStateOf(initial.protein100.toString()) }
    var fat by rememberSaveable { mutableStateOf(initial.fat100.toString()) }
    var carbs by rememberSaveable { mutableStateOf(initial.carbs100.toString()) }
    val weight = amount.toIntOrNull() ?: 0
    val portion = initial.copy(
        amount = weight,
        kcal100 = kcal.toDoubleOrNull() ?: 0.0,
        protein100 = protein.toDoubleOrNull() ?: 0.0,
        fat100 = fat.toDoubleOrNull() ?: 0.0,
        carbs100 = carbs.toDoubleOrNull() ?: 0.0
    )
    val validNutrition = (kcal.toDoubleOrNull() ?: -1.0) in 0.0..1000.0 &&
        listOf(protein, fat, carbs).all { (it.toDoubleOrNull() ?: -1.0) in 0.0..100.0 }

    Scaffold(
        modifier = Modifier.imePadding(),
        bottomBar = {
            Button(
                onClick = { onConfirm(portion) },
                enabled = weight > 0 && validNutrition,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(if (selected) R.string.ai_save_changes else R.string.ai_add_ingredient))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState(), overscrollEffect = null)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CreateMealHeader(
                stringResource(R.string.portion_title),
                onBackClick
            )

            Text(
                stringResource(R.string.portion_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            MealPanel {
                Text(product.name, style = MaterialTheme.typography.titleLarge)
                val detail = listOf(product.brand, product.quantity).filter { it.isNotBlank() }.joinToString(" · ")
                if (detail.isNotEmpty()) {
                    Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            PortionPicker(amount, onChange = { amount = it })

            NutritionSummary(
                nutrition = listOf(portion.toIngredient()).toMealNutrition(product.name),
                title = stringResource(R.string.portion_total)
            ) {
                TextButton(
                    onClick = { editing = !editing },
                    enabled = !editing || validNutrition
                ) {
                    Text(stringResource(if (editing) R.string.ingredient_done else R.string.ai_edit_nutrition))
                }
            }

            if (editing) {
                MealPanel {
                    Text(
                        text = stringResource(R.string.portion_base),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ValueField(R.string.calories, kcal, Modifier.weight(1f)) { kcal = it }
                        ValueField(R.string.proteins, protein, Modifier.weight(1f)) { protein = it }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ValueField(R.string.fats, fat, Modifier.weight(1f)) { fat = it }
                        ValueField(R.string.carbs, carbs, Modifier.weight(1f)) { carbs = it }
                    }
                    if (!validNutrition) {
                        Text(
                            text = stringResource(R.string.portion_values_invalid),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Text(
                stringResource(R.string.portion_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private val decimalInput = Regex("[0-9]{0,4}([.,][0-9]{0,4})?")

@Composable
private fun ValueField(label: Int, value: String, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (decimalInput.matches(it)) onChange(it.replace(',', '.')) },
        label = { Text(stringResource(label)) },
        modifier = modifier,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780, locale = "ru")
@Composable
private fun IngredientDetailsScreenPreview() {
    CalorieCalculatorTheme {
        IngredientDetailsScreen(
            initial = MealPortion(CatalogProduct("1", "Банан", "", "", 89.0, 1.1, 0.3, 22.8)),
            selected = false,
            onBackClick = {},
            onConfirm = {}
        )
    }
}
