package com.jacqulin.calcalc.feature.home.ui.aitext

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.component.AddMealSnackbar
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.core.domain.model.MealType
import com.jacqulin.calcalc.core.util.effects.SnackbarMessageCode
import com.jacqulin.calcalc.core.util.effects.UiEffect
import com.jacqulin.calcalc.feature.home.ui.aitext.components.AiDescriptionSection
import com.jacqulin.calcalc.feature.home.ui.aitext.components.AiMealAnalyzeButton
import com.jacqulin.calcalc.feature.home.ui.aitext.components.AiMealDescriptionHeader
import com.jacqulin.calcalc.feature.home.ui.aitext.components.AiMealTipsCard
import com.jacqulin.calcalc.feature.home.ui.aitext.components.AiMealTypeSelector
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import com.jacqulin.calcalc.feature.home.ui.aitext.components.AiMealResult
import com.jacqulin.taskmanager.core.model.Ingredient
import com.jacqulin.taskmanager.core.model.Nutrition
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun AiMealDescriptionRoute(
    modifier: Modifier = Modifier,
    viewModel: AiMealDescriptionViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var snackbarIsError by remember { mutableStateOf(false) }
    var snackbarVisible by remember { mutableStateOf(false) }
    var snackbarJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                UiEffect.CloseScreen -> onBackClick()
                is UiEffect.ShowSnackbar -> {
                    snackbarJob?.cancel()
                    snackbarMessage = when (effect.messageCode) {
                        SnackbarMessageCode.MEAL_SAVED -> "Блюдо успешно сохранено!"
                        SnackbarMessageCode.MEAL_SAVE_ERROR -> "Ошибка сохранения"
                        SnackbarMessageCode.CHANGES_SAVED -> "Изменения сохранены"
                    }
                    snackbarIsError = effect.isError
                    snackbarVisible = true

                    snackbarJob = launch {
                        if (effect.isError) {
                            delay(3000.milliseconds)
                            snackbarVisible = false
                        } else {
                            delay(2000.milliseconds)
                            snackbarVisible = false
                            onBackClick()
                        }
                    }
                }
            }
        }
    }

    AiMealDescriptionScreen(
        uiState = uiState,
        modifier = modifier,
        snackbarMessage = snackbarMessage,
        snackbarIsError = snackbarIsError,
        snackbarVisible = snackbarVisible,
        onBackClick = onBackClick,
        onDescriptionChange = viewModel::onDescriptionChange,
        onMealTypeSelected = viewModel::onMealTypeSelected,
        onAnalyze = viewModel::onAnalyze,
        onClearError = viewModel::clearError,
        onSave = viewModel::onSave,
        onResultChange = viewModel::updateResult
    )
}

@Composable
fun AiMealDescriptionScreen(
    uiState: AiMealDescriptionUiState,
    onBackClick: () -> Unit,
    onDescriptionChange: (String) -> Unit,
    onMealTypeSelected: (MealType) -> Unit,
    onAnalyze: () -> Unit,
    onClearError: () -> Unit,
    onSave: () -> Unit,
    onResultChange: (Nutrition) -> Unit,
    modifier: Modifier = Modifier,
    snackbarMessage: String? = null,
    snackbarIsError: Boolean = false,
    snackbarVisible: Boolean = snackbarMessage != null
) {
    val focusManager = LocalFocusManager.current
    val result = uiState.result
    val returnToDescription = { if (!uiState.isSaving) onDescriptionChange(uiState.description) }

    BackHandler(enabled = result != null, onBack = returnToDescription)

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (result != null) {
                Box(
                    Modifier.fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Button(
                        onClick = onSave,
                        enabled = !uiState.isSaving,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) {
                        val label = if (uiState.isSaving)
                            R.string.home_ai_text_saving
                        else
                            R.string.home_ai_text_diary
                        Text(stringResource(label))
                    }
                }
            } else Text(
                text = stringResource(R.string.home_ai_estimate_note),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        },
        snackbarHost = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                AnimatedVisibility(
                    visible = snackbarVisible,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    snackbarMessage?.let { message ->
                        AddMealSnackbar(
                            message = message,
                            type = if (snackbarIsError) {
                                SnackbarMessageCode.MEAL_SAVE_ERROR
                            } else {
                                SnackbarMessageCode.MEAL_SAVED
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        if (result != null) {
            AiMealResult(
                nutrition = result,
                mealType = uiState.selectedMealType,
                enabled = !uiState.isSaving,
                onBack = returnToDescription,
                onAnalyze = onAnalyze,
                onChange = onResultChange,
                modifier = Modifier.padding(paddingValues)
            )
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding(),
                    start = paddingValues.calculateStartPadding(LocalLayoutDirection.current) + 12.dp,
                    end = paddingValues.calculateEndPadding(LocalLayoutDirection.current) + 12.dp
                )
                .verticalScroll(rememberScrollState())
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    focusManager.clearFocus(force = true)
                },
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AiMealDescriptionHeader(onBackClick = onBackClick)

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AiMealTypeSelector(
                    selectedMealType = uiState.selectedMealType,
                    modifier = Modifier.widthIn(max = 360.dp),
                    onMealTypeSelected = { mealType ->
                        focusManager.clearFocus(force = true)
                        onMealTypeSelected(mealType)
                    }
                )
            }

            AiDescriptionSection(
                value = uiState.description,
                onValueChange = onDescriptionChange,
                enabled = !uiState.isProcessing
            )

            AiMealAnalyzeButton(
                isEnabled = uiState.description.isNotBlank() &&
                    !uiState.isProcessing &&
                    !uiState.isSaving,
                isProcessing = uiState.isProcessing,
                onClick = onAnalyze
            )

            uiState.error?.let { error ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onClearError) {
                            Text(text = stringResource(R.string.home_ai_text_ok))
                        }
                    }
                }
            }

            AiMealTipsCard()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AiMealDescriptionScreenPreview() {
    CalorieCalculatorTheme {
        AiMealDescriptionScreen(
            uiState = AiMealDescriptionUiState(
                description = "Гречка 200 г, курица 150 г",
                result = Nutrition(
                    name = "Гречка с курицей",
                    weight = 350,
                    calories = 455,
                    protein = 45,
                    fat = 12,
                    carb = 45,
                    ingredient = listOf(
                        Ingredient("Гречка", 200, 132, 4, 1, 27),
                        Ingredient("Курица", 150, 323, 41, 11, 0)
                    )
                )
            ),
            onBackClick = {},
            onDescriptionChange = {},
            onMealTypeSelected = {},
            onAnalyze = {},
            onClearError = {},
            onSave = {},
            onResultChange = {}
        )
    }
}
