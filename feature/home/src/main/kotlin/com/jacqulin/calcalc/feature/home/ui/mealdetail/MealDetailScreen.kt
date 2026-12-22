package com.jacqulin.calcalc.feature.home.ui.mealdetail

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
import com.jacqulin.calcalc.feature.home.ui.review.IngredientUi
import com.jacqulin.calcalc.feature.home.ui.review.components.MealNameField
import java.util.Date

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

    BackHandler { viewModel.onEvent(MealDetailEvent.OnBackClick) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.onEvent(MealDetailEvent.OnPhotoSelected(uri)) }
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
                MealDetailEffect.LaunchGallery -> {
                    galleryLauncher.launch("image/*")
                }
            }
        }
    }

    MealDetailScreen(
        uiState = uiState,
        modifier = modifier,
        onBackClick = { viewModel.onEvent(MealDetailEvent.OnBackClick) },
        onEvent = viewModel::onEvent,
        onRemovePhoto = viewModel::onRemovePhoto,
        onMealTypeSelected = viewModel::onMealTypeSelected,
        onWeightChanged = viewModel::onWeightChanged,
        onCaloriesChanged = viewModel::onCaloriesChanged,
        onProteinsChanged = viewModel::onProteinsChanged,
        onFatsChanged = viewModel::onFatsChanged,
        onCarbsChanged = viewModel::onCarbsChanged,
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun MealDetailScreen(
    uiState: MealDetailUiState,
    onBackClick: () -> Unit,
    onEvent: (MealDetailEvent) -> Unit,
    onRemovePhoto: () -> Unit,
    onMealTypeSelected: (MealType) -> Unit,
    onWeightChanged: (String) -> Unit,
    onCaloriesChanged: (String) -> Unit,
    onProteinsChanged: (String) -> Unit,
    onFatsChanged: (String) -> Unit,
    onCarbsChanged: (String) -> Unit,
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
                onPhotoClick = {
                    onEvent(MealDetailEvent.OnPhotoClicked)
                },
                onRemovePhoto = onRemovePhoto,
                enabled = !uiState.isSavingPhoto,
            )

            MealTypeSelector(
                selectedMealType = uiState.selectedMealType,
                onMealTypeSelected = onMealTypeSelected,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        /*Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .focusable()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { focusManager.clearFocus() }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(imageHeight)
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                ) {
                    val imageUri = uiState.meal?.imageUri
                    if (imageUri != null) {
                        AsyncImage(
                            model = File(imageUri),
                            contentDescription = uiState.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.ic_food),
                            contentDescription = stringResource(R.string.placeholder_image),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    }

                    TopOverlay(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = paddingValues.calculateTopPadding() + 16.dp,
                                start = paddingValues.calculateStartPadding(LocalLayoutDirection.current) + 12.dp,
                                end = paddingValues.calculateEndPadding(LocalLayoutDirection.current) + 12.dp
                            )
                            .align(Alignment.TopCenter),
                        isError = false,
                        isFavorite = uiState.isFavoriteMeal,
                        showFavoriteButton = true,
                        onFavoriteClick = onFavoriteChanged,
                        onBackClick = onBackClick
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(20.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.9f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
                                    )
                                )
                            )
                    )
                }

                Column(
                    modifier = Modifier
                        .padding(
                            top = 24.dp,
                            bottom = paddingValues.calculateBottomPadding(),
                            start = paddingValues.calculateStartPadding(LocalLayoutDirection.current) + 12.dp,
                            end = paddingValues.calculateEndPadding(LocalLayoutDirection.current) + 12.dp
                        )
                        .fillMaxWidth()
                ) {
                    if (uiState.isLoading) {
//                        MealReviewLoading(color = reviewLoadingColor)
                    } else if(uiState.isError) {
//                        TODO: add screen elements for error
                    } else {
                        MealNameField(
                            value = uiState.name,
                            onValueChanged = onNameChange,
                            focusManager = focusManager,
                            nameFocusRequester = nameFocusRequester,
                            keyboardController = keyboardController
                        )

                        Spacer(modifier = Modifier.height(8.dp))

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
                                            onMealTypeSelected(mealType)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        MealWeightField(
                            weight = uiState.weight,
                            onWeightChange = onWeightChanged
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        NutrientsGrid(
                            calories = uiState.calories,
                            protein = uiState.proteins,
                            fat = uiState.fats,
                            carbs = uiState.carbs,
                            onCaloriesChange = onCaloriesChanged,
                            onProteinChange = onProteinsChanged,
                            onFatChange = onFatsChanged,
                            onCarbsChange = onCarbsChanged
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(text = stringResource(R.string.review_meal_ingredients))

                        Spacer(modifier = Modifier.height(8.dp))

                        if (uiState.ingredients.isNotEmpty()) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                uiState.ingredients.forEach { ingredient ->
                                    IngredientCard(ingredient)
                                }
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.detail_no_ingredients),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            if (uiState.isSaveIconEnable) {
                FloatingActionButton(
                    icon = painterResource(R.drawable.ic_check),
                    contentDescription = stringResource(R.string.save),
                    onClick = onSaveUpdatedMeal,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                )
            }
        }*/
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
                weight = "350",
                calories = "468",
                proteins = "53",
                fats = "8",
                carbs = "42",
                ingredients = listOf(
                    IngredientUi("Гречка", "200", "220", "7", "2", "42"),
                    IngredientUi("Куриная грудка", "150", "248", "46", "6", "0")
                ),
                isFavoriteMeal = true,
            ),
            onBackClick = {},
            onEvent = {},
            onRemovePhoto = {},
            onMealTypeSelected = {},
            onWeightChanged = {},
            onCaloriesChanged = {},
            onProteinsChanged = {},
            onFatsChanged = {},
            onCarbsChanged = {},
        )
    }
}
