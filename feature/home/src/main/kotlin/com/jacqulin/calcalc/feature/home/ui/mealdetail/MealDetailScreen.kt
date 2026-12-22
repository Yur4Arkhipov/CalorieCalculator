package com.jacqulin.calcalc.feature.home.ui.mealdetail

import android.Manifest
import android.content.ActivityNotFoundException
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.core.domain.model.MealType
import com.jacqulin.calcalc.core.util.effects.SnackbarMessageCode
import com.jacqulin.calcalc.feature.home.ui.components.MealTypeSelector
import com.jacqulin.calcalc.feature.home.ui.mealdetail.components.MealDetailHeader
import com.jacqulin.calcalc.feature.home.ui.mealdetail.components.MealDetailPhoto
import com.jacqulin.calcalc.feature.home.ui.mealdetail.model.MealDetailEffect
import com.jacqulin.calcalc.feature.home.ui.mealdetail.model.MealDetailEvent
import com.jacqulin.calcalc.feature.home.ui.mealdetail.components.MealDetailNutrition
import com.jacqulin.calcalc.feature.home.ui.review.components.MealNameField
import com.jacqulin.taskmanager.core.model.Ingredient
import com.jacqulin.taskmanager.core.model.Nutrition
import java.util.Date
import kotlinx.coroutines.launch

@Composable
fun MealDetailRoute(
    modifier: Modifier = Modifier,
    viewModel: MealDetailViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val mealSaved = stringResource(R.string.effect_meal_saved)
    val saveError = stringResource(R.string.effect_meal_save_error)
    val changesSaved = stringResource(R.string.effect_changes_saved)
    val navigateBack by rememberUpdatedState(onBackClick)
    val scope = rememberCoroutineScope()
    val permissionRequired = stringResource(R.string.home_alert_dialog_access_required)
    val cameraUnavailable = stringResource(R.string.detail_camera_unavailable)

    BackHandler { viewModel.onEvent(MealDetailEvent.OnBackClick) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.onEvent(MealDetailEvent.OnPhotoSelected(it)) }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.onEvent(MealDetailEvent.OnCameraPermissionGranted)
        } else {
            scope.launch { snackbarHostState.showSnackbar(permissionRequired) }
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        viewModel.onEvent(MealDetailEvent.OnCameraResult(success))
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is MealDetailEffect.CloseScreen -> navigateBack()
                is MealDetailEffect.NavigateToBack -> onBackClick()
                is MealDetailEffect.ShowSnackbar -> {
                    val text = when (effect.messageCode) {
                        SnackbarMessageCode.MEAL_SAVED -> mealSaved
                        SnackbarMessageCode.MEAL_SAVE_ERROR -> saveError
                        SnackbarMessageCode.CHANGES_SAVED -> changesSaved
                    }
                    snackbarHostState.showSnackbar(text)
                }
                is MealDetailEffect.LaunchCamera -> {
                    try {
                        cameraLauncher.launch(effect.uri)
                    } catch (_: ActivityNotFoundException) {
                        viewModel.onEvent(MealDetailEvent.OnCameraResult(false))
                        snackbarHostState.showSnackbar(cameraUnavailable)
                    } catch (_: SecurityException) {
                        viewModel.onEvent(MealDetailEvent.OnCameraResult(false))
                        snackbarHostState.showSnackbar(permissionRequired)
                    }
                }
            }
        }
    }

    MealDetailScreen(
        uiState = uiState,
        modifier = modifier,
        onBackClick = { viewModel.onEvent(MealDetailEvent.OnBackClick) },
        onEvent = viewModel::onEvent,
        onTakePhoto = { permissionLauncher.launch(Manifest.permission.CAMERA) },
        onChoosePhoto = { galleryLauncher.launch("image/*") },
        onRemovePhoto = viewModel::onRemovePhoto,
        onMealTypeSelected = viewModel::onMealTypeSelected,
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun MealDetailScreen(
    uiState: MealDetailUiState,
    onBackClick: () -> Unit,
    onEvent: (MealDetailEvent) -> Unit,
    onTakePhoto: () -> Unit,
    onChoosePhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onMealTypeSelected: (MealType) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val nameFocusRequester = remember { FocusRequester() }

    Scaffold(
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
                .verticalScroll(
                    state = rememberScrollState(),
                    overscrollEffect = null
                ),
        ) {
            MealDetailHeader(
                title = stringResource(R.string.detail_meal_title),
                savedTime = uiState.lastSavedAtMillis?.let { timestamp ->
                    DateFormat.getTimeFormat(LocalContext.current).format(Date(timestamp))
                },
                onBackClick = onBackClick,
                isFavorite = uiState.isFavoriteMeal,
                onFavoriteClick = {
                    onEvent(MealDetailEvent.OnFavoriteChanged)
                },
                modifier = modifier,
            )

            MealNameField(
                value = uiState.name,
                onValueChanged = { onEvent(MealDetailEvent.OnNameChanged(it)) },
                focusManager = focusManager,
                nameFocusRequester = nameFocusRequester,
                keyboardController = keyboardController
            )

            Spacer(Modifier.height(10.dp))

            MealDetailPhoto(
                imagePath = uiState.meal?.imageUri,
                mealName = uiState.name,
                onTakePhoto = onTakePhoto,
                onChoosePhoto = onChoosePhoto,
                onRemovePhoto = onRemovePhoto,
                enabled = !uiState.isSavingPhoto,
            )

            MealTypeSelector(
                selectedMealType = uiState.selectedMealType,
                onMealTypeSelected = onMealTypeSelected,
                modifier = Modifier.padding(top = 12.dp)
            )

            uiState.nutrition?.let { nutrition ->
                MealDetailNutrition(
                    nutrition = nutrition,
                    onWeightChange = { onEvent(MealDetailEvent.PortionWeightChanged(it)) },
                    onApply = { onEvent(MealDetailEvent.NutritionChanged(it)) }
                )
            }
        }
    }
}

@Preview(name = "Детали блюда", locale = "ru", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun MealDetailScreenPreview() {
    CalorieCalculatorTheme {
        MealDetailScreen(
            uiState = MealDetailUiState(
                name = "Гречка с курицей",
                lastSavedAtMillis = System.currentTimeMillis(),
                selectedMealType = MealType.LUNCH,
                nutrition = Nutrition(
                    name = "Гречка с курицей",
                    weight = 350,
                    calories = 468,
                    protein = 53,
                    fat = 8,
                    carb = 42,
                    ingredient = listOf(
                        Ingredient("Гречка", 200, 220, 7, 2, 42),
                        Ingredient("Куриная грудка", 150, 248, 46, 6, 0)
                    )
                ),
                isFavoriteMeal = true,
            ),
            onBackClick = {},
            onEvent = {},
            onTakePhoto = {},
            onChoosePhoto = {},
            onRemovePhoto = {},
            onMealTypeSelected = {},
        )
    }
}
