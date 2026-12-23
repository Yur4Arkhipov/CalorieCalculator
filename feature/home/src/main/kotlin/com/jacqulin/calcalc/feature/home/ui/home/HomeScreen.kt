package com.jacqulin.calcalc.feature.home.ui.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jacqulin.calcalc.core.designsystem.R
import com.jacqulin.calcalc.core.designsystem.component.FloatingActionButton
import com.jacqulin.calcalc.core.designsystem.component.FloatingBottomBarScrollPadding
import com.jacqulin.calcalc.core.domain.model.TempImage
import com.jacqulin.calcalc.feature.home.ui.components.rememberCameraPermissionRequest
import com.jacqulin.calcalc.feature.home.ui.home.sections.AddMealBottomSheet
import com.jacqulin.calcalc.feature.home.ui.home.sections.CalendarSection
import com.jacqulin.calcalc.feature.home.ui.home.sections.CaloriesSection
import com.jacqulin.calcalc.feature.home.ui.home.sections.TodayMealsSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToMacroDetail: () -> Unit = {},
    onNavigateToAiMealDescription: () -> Unit = {},
    onNavigateToManualAddMeal: () -> Unit = {},
    onNavigateToAddFavoriteMeal: () -> Unit = {},
    onNavigateToMealReview: (TempImage) -> Unit,
    onNavigateToMealDetail: (Int) -> Unit = { },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddFoodSheet by remember { mutableStateOf(false) }
    val lazyListState = rememberLazyListState()
    var cameraSession by remember { mutableStateOf<TempImage?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearSelection()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val temp = cameraSession
        if (temp != null) {
            viewModel.onCameraResult(success = success, temp = temp)
        }
        cameraSession = null
    }

    val requestCameraPermission = rememberCameraPermissionRequest {
        viewModel.onCameraPermissionResult(granted = true)
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.onGalleryResult(uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is HomeUiEvent.LaunchCamera -> {
                    cameraSession = event.tempImage
                    cameraLauncher.launch(event.tempImage.uri)
                }
                is HomeUiEvent.RequestCameraPermission -> {
                    requestCameraPermission()
                }
                is HomeUiEvent.LaunchGallery -> {
                    galleryLauncher.launch("image/*")
                }
                is HomeUiEvent.NavigateToMealReview -> {
                    onNavigateToMealReview(event.tempImage)
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                icon = painterResource(R.drawable.ic_add),
                contentDescription = stringResource(R.string.home_add_meal),
                onClick = { showAddFoodSheet = true },
                modifier = Modifier.padding(bottom = 40.dp)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding(),
                    start = paddingValues.calculateStartPadding(LocalLayoutDirection.current) + 12.dp,
                    end = paddingValues.calculateEndPadding(LocalLayoutDirection.current) + 12.dp
                )
        ) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(
                    bottom = FloatingBottomBarScrollPadding
                )
            ) {
                item {
                    CalendarSection(
                        currentWeekIndex = uiState.currentWeekIndex,
                        weeks = uiState.weeks,
                        onDateSelected = viewModel::onDateSelected,
                        onWeekChanged = viewModel::onWeekChanged
                    )
                }
                item {
                    CaloriesSection(uiState = uiState)
                }

                item {
                    TodayMealsSection(
                        meals = uiState.mealsToday,
                        selectedMealIds = uiState.selectedMealIds,
                        onDetailClick = onNavigateToMacroDetail,
                        onMealClick = viewModel::onMealClick,
                        onMealLongClick = viewModel::onMealLongClick,
                        onDeleteClick = viewModel::deleteSelected,
                        onNavigateToMealDetail = onNavigateToMealDetail
                    )
                }
            }

            if (showAddFoodSheet) {
                AddMealBottomSheet(
                    isAiAccessAllowed = uiState.isAiAccessAllowed,
                    onFavorite = {
                        showAddFoodSheet = false
                        onNavigateToAddFavoriteMeal()
                    },
                    onManual = {
                        showAddFoodSheet = false
                        onNavigateToManualAddMeal()
                    },
                    onAiDescription = {
                        if (uiState.isAiAccessAllowed) {
                            showAddFoodSheet = false
                            onNavigateToAiMealDescription()
                        }
                    },
                    onCamera = {
                        if (uiState.isAiAccessAllowed) {
                            viewModel.onRequestCameraPermission()
                            showAddFoodSheet = false
                        }
                    },
                    onGallery = {
                        if (uiState.isAiAccessAllowed) {
                            viewModel.onAddPhotoFromGallery()
                            showAddFoodSheet = false
                        }
                    },
                    onDismiss = { showAddFoodSheet = false }
                )
            }
        }
    }
}
