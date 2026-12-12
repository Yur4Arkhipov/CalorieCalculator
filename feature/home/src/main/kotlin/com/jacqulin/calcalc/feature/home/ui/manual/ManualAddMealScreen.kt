package com.jacqulin.calcalc.feature.home.ui.manual

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.component.MealTypeCard
import com.jacqulin.calcalc.core.designsystem.component.NutrientField
import com.jacqulin.calcalc.core.domain.model.MealType
import com.jacqulin.calcalc.core.util.effects.SnackbarMessageCode
import com.jacqulin.calcalc.core.util.effects.UiEffect
import com.jacqulin.calcalc.core.util.funtions.filterNumericInput
import com.jacqulin.calcalc.feature.home.ui.manual.model.ManualAddMealEvent
import com.jacqulin.calcalc.feature.home.ui.manual.model.ManualAddMealUiState

@Composable
fun ManualAddMealRoute(
    viewModel: ManualAddMealScreenViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val mealSaved = stringResource(R.string.effect_meal_saved)
    val saveError = stringResource(R.string.effect_meal_save_error)
    val changesSaved = stringResource(R.string.effect_changes_saved)
    val navigateBack by rememberUpdatedState(onBackClick)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is UiEffect.CloseScreen -> navigateBack()
                is UiEffect.ShowSnackbar -> {
                    val text = when (effect.messageCode) {
                        SnackbarMessageCode.MEAL_SAVED -> mealSaved
                        SnackbarMessageCode.MEAL_SAVE_ERROR -> saveError
                        SnackbarMessageCode.CHANGES_SAVED -> changesSaved
                    }
                    snackbarHostState.showSnackbar(text)
                }
            }
        }
    }

    ManualAddMealScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        snackbarHostState = snackbarHostState
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualAddMealScreen(
    uiState: ManualAddMealUiState,
    onEvent: (ManualAddMealEvent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val focusManager = LocalFocusManager.current
    val nameFocus = remember { FocusRequester() }
    val caloriesFocus = remember { FocusRequester() }
    val proteinsFocus = remember { FocusRequester() }
    val fatsFocus = remember { FocusRequester() }
    val carbsFocus = remember { FocusRequester() }

    Scaffold(
        modifier = modifier,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding(),
                    start = paddingValues.calculateStartPadding(LocalLayoutDirection.current) + 12.dp,
                    end = paddingValues.calculateEndPadding(LocalLayoutDirection.current) + 12.dp
                )
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    focusManager.clearFocus(force = true)
                }
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    modifier = Modifier.size(26.dp),
                    onClick =  {
                        onEvent(ManualAddMealEvent.OnBackClick)
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.home_manual_back),
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = stringResource(R.string.home_manual_add_meal),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.widthIn(max = 360.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MealType.entries.forEach { mealType ->
                        MealTypeCard(
                            mealType = mealType,
                            isSelected = uiState.selectedMealType == mealType,
                            onClick = {
                                focusManager.clearFocus(force = true)
                                onEvent(ManualAddMealEvent.MealTypeSelected(mealType))
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

/*
            ProductSearch(uiState) { query ->
                onEvent(ManualAddMealEvent.ProductQueryChanged(query))
            }
*/

            OutlinedTextField(
                value = uiState.mealName,
                onValueChange = { input ->
                    if (input.length <= 36) {
                        onEvent(ManualAddMealEvent.MealNameChanged(input))
                    }
                },
                label = { Text(text = stringResource(R.string.home_manual_field_product_name)) } ,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(nameFocus),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_edit),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { caloriesFocus.requestFocus() })
            )

            OutlinedTextField(
                value = uiState.weight,
                onValueChange = { input ->
                    val filtered = filterNumericInput(
                        input = input,
                        maxLength = 4,
                        maxValue = 4000
                    )
                    onEvent(ManualAddMealEvent.MealWeightChanged(filtered))
                },
                label = { Text(text = stringResource(R.string.home_manual_field_product_weight)) } ,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(nameFocus),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_edit),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { caloriesFocus.requestFocus() })
            )

            Text(
                text = stringResource(R.string.home_manual_nutrition_value),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NutrientField(
                    label = stringResource(R.string.calories),
                    value = uiState.calories,
                    onValueChange = { input ->
                        val filtered = filterNumericInput(
                            input = input,
                            maxLength = 4,
                            maxValue = 2500
                        )
                        onEvent(ManualAddMealEvent.CaloriesChanged(filtered))
                    },
                    suffix = stringResource(R.string.calories_suffix),
                    focusRequester = caloriesFocus,
                    imeAction = ImeAction.Next,
                    onImeAction = { proteinsFocus.requestFocus() },
                    modifier = Modifier.weight(1f)
                )
                NutrientField(
                    label = stringResource(R.string.proteins),
                    value = uiState.proteins,
                    onValueChange = { input ->
                        val filtered = filterNumericInput(
                            input = input,
                            maxLength = 3,
                            maxValue = 150,
                        )
                        onEvent(ManualAddMealEvent.ProteinsChanged(filtered))
                    },
                    suffix = stringResource(R.string.weight_suffix),
                    focusRequester = proteinsFocus,
                    imeAction = ImeAction.Next,
                    onImeAction = { fatsFocus.requestFocus() },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NutrientField(
                    label = stringResource(R.string.fats),
                    value = uiState.fats,
                    onValueChange = { input ->
                        val filtered = filterNumericInput(
                            input = input,
                            maxLength = 3,
                            maxValue = 150,
                        )
                        onEvent(ManualAddMealEvent.FatsChanged(filtered))
                    },
                    suffix = stringResource(R.string.weight_suffix),
                    focusRequester = fatsFocus,
                    imeAction = ImeAction.Next,
                    onImeAction = { carbsFocus.requestFocus() },
                    modifier = Modifier.weight(1f)
                )
                NutrientField(
                    label = stringResource(R.string.carbs),
                    value = uiState.carbs,
                    onValueChange = { input ->
                        val filtered = filterNumericInput(
                            input = input,
                            maxLength = 3,
                            maxValue = 300,
                        )
                        onEvent(ManualAddMealEvent.CarbsChanged(filtered))
                    },
                    suffix = stringResource(R.string.weight_suffix),
                    focusRequester = carbsFocus,
                    imeAction = ImeAction.Done,
                    onImeAction = { focusManager.clearFocus(force = true) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    focusManager.clearFocus(force = true)
                    onEvent(ManualAddMealEvent.OnSaveClick)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = uiState.mealName.isNotBlank()
                    && uiState.calories.isNotBlank()
                    && uiState.proteins.isNotBlank()
                    && uiState.fats.isNotBlank()
                    && uiState.carbs.isNotBlank()
            ) {
                Text(
                    text = stringResource(R.string.save),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
/*
@Composable
private fun ProductSearch(state: ManualAddMealUiState, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = state.productQuery,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.home_manual_search)) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
    )

    if (state.searchFailed) {
        Text(stringResource(R.string.home_manual_search_error), color = MaterialTheme.colorScheme.error)
    }
    val products = state.products ?: return
    if (products.isEmpty()) {
        Text(stringResource(R.string.home_manual_search_empty))
    }
    products.forEach { product ->
        Column {
            Text(
                text = listOf(product.name, product.brand).filter { it.isNotBlank() }.joinToString(" · "),
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = stringResource(
                    R.string.home_manual_search_macros,
                    product.kcal100, product.protein100, product.fat100, product.carbs100
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}*/
