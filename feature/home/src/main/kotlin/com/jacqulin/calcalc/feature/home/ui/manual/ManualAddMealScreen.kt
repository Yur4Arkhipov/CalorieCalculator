package com.jacqulin.calcalc.feature.home.ui.manual

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.core.util.effects.SnackbarMessageCode
import com.jacqulin.calcalc.feature.home.ui.components.CreateMealHeader
import com.jacqulin.calcalc.feature.home.ui.components.MealTypeSelector
import com.jacqulin.calcalc.feature.home.ui.components.NutritionSummary
import com.jacqulin.calcalc.feature.home.ui.manual.components.IngredientRow
import com.jacqulin.calcalc.feature.home.ui.manual.components.ProductSearch
import com.jacqulin.calcalc.feature.home.ui.manual.model.ManualAddMealEffect
import com.jacqulin.calcalc.feature.home.ui.manual.model.ManualAddMealEvent
import com.jacqulin.calcalc.feature.home.ui.manual.model.ManualAddMealUiState
import com.jacqulin.calcalc.feature.home.ui.manual.model.MealPortion
import com.jacqulin.taskmanager.core.model.CatalogProduct

@Composable
fun ManualAddMealRoute(
    viewModel: ManualAddMealScreenViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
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
                is ManualAddMealEffect.CloseScreen -> navigateBack()
                is ManualAddMealEffect.NavigateToSearch -> onSearchClick()
                is ManualAddMealEffect.ShowSnackbar -> {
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
internal fun ManualAddMealScreen(
    uiState: ManualAddMealUiState,
    onEvent: (ManualAddMealEvent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val focusManager = LocalFocusManager.current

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
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Box(
                Modifier.fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        onEvent(ManualAddMealEvent.OnSaveClick)
                    },
                    enabled = uiState.canSave,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Text(stringResource(if (uiState.isSaving) R.string.home_ai_text_saving else R.string.save))
                }
            }
        }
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
                .verticalScroll(
                    state = rememberScrollState(),
                    overscrollEffect = null
                ),
        ) {
            CreateMealHeader(
                title = stringResource(R.string.home_manual_add_meal),
                onBackClick = {
                    onEvent(ManualAddMealEvent.OnBackClick)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Meal type",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    MealTypeSelector(
                        selectedMealType = uiState.selectedMealType,
                        modifier = Modifier.widthIn(max = 360.dp),
                        onMealTypeSelected = { mealType ->
                            focusManager.clearFocus(force = true)
                            onEvent(ManualAddMealEvent.MealTypeSelected(mealType))
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.home_manual_field_product_name),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(
                    value = uiState.mealName,
                    onValueChange = { input ->
                        if (input.length <= 36) {
                            onEvent(ManualAddMealEvent.MealNameChanged(input))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    trailingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_edit),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.review_meal_ingredients),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                val count = uiState.ingredients.size
                Text(
                    text = pluralStringResource(R.plurals.home_manual_ingredient_count, count, count),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            ProductSearch(
                onClick = { onEvent(ManualAddMealEvent.OnSearchClick) },
            )

            uiState.ingredients.forEachIndexed { index, ingredient ->
                Spacer(Modifier.height(8.dp))
                IngredientRow(ingredient) {
                    onEvent(ManualAddMealEvent.RemoveIngredient(uiState.portions[index].barcode))
                }
            }

            Spacer(Modifier.height(16.dp))

            NutritionSummary(
                nutrition = uiState.nutrition,
                title = stringResource(R.string.home_manual_total_nutrition),
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 920)
@Composable
private fun ManualAddMealScreenPreview() {
    CalorieCalculatorTheme {
        ManualAddMealScreen(
            uiState = ManualAddMealUiState(
                mealName = "Berry oat bowl",
                portions = listOf(
                    CatalogProduct("1", "Greek yogurt", "", "", 60.0, 10.0, 1.0, 4.0),
                    CatalogProduct("2", "Rolled oats", "", "", 380.0, 15.0, 7.0, 68.0),
                    CatalogProduct("3", "Blueberries", "", "", 55.0, 0.7, 0.3, 15.0)
                ).map { MealPortion(it) }
            ),
            onEvent = {},
        )
    }
}
