package com.jacqulin.calcalc.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jacqulin.calcalc.core.designsystem.component.FloatingBottomBarScrollPadding
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.core.domain.model.ActivityLevel
import com.jacqulin.calcalc.core.domain.model.Gender
import com.jacqulin.calcalc.core.domain.model.Goal
import com.jacqulin.calcalc.core.domain.model.UserProfile
import com.jacqulin.calcalc.feature.profile.model.ProfileEffect
import com.jacqulin.calcalc.feature.profile.model.ProfileEvent
import com.jacqulin.calcalc.feature.profile.model.ProfileUiState
import com.jacqulin.calcalc.feature.profile.ui.EditMacrosSheet
import com.jacqulin.calcalc.feature.profile.ui.EditParamsSheet
import com.jacqulin.calcalc.feature.profile.ui.NutriGoalsCard
import com.jacqulin.calcalc.feature.profile.ui.ProfileStatsCard
import com.jacqulin.calcalc.feature.profile.ui.SettingsCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    versionName: String,
    onNavigateToAiSettings: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val paramsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val macrosSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ProfileEffect.ShowSnackbar ->  {
//                    snackbarHostState.showSnackbar(
//                        message = effect.message
//                    )
                }
                is ProfileEffect.NavigateToAiSettings -> onNavigateToAiSettings()
            }
        }
    }

    ProfileScreenContent(
        versionName = versionName,
        uiState = uiState,
        onEvent = viewModel::onEvent,
        paramsSheetState = paramsSheetState,
        macrosSheetState = macrosSheetState
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreenContent(
    versionName: String,
    uiState: ProfileUiState,
    onEvent: (ProfileEvent) -> Unit,
    paramsSheetState: SheetState,
    macrosSheetState: SheetState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(
                top = paddingValues.calculateTopPadding(),
                bottom = paddingValues.calculateBottomPadding(),
                start = paddingValues.calculateStartPadding(LocalLayoutDirection.current) + 12.dp,
                end = paddingValues.calculateEndPadding(LocalLayoutDirection.current) + 12.dp
            )
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    bottom = FloatingBottomBarScrollPadding
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                overscrollEffect = null
            ) {
                item {
                    ProfileStatsCard(
                        profile = uiState.userProfile,
                        onEditClick = { onEvent(ProfileEvent.OpenParamsSheet) }
                    )
                }
                item {
                    NutriGoalsCard(
                        profile = uiState.userProfile,
                        onEditClick = { onEvent(ProfileEvent.OpenMacrosSheet) },
                        isHintDismissed = uiState.isProfileHintDismissed,
                        onDismissHint = { onEvent(ProfileEvent.DismissProfileHint) }
                    )
                }
                item {
                    SettingsCard(
                        versionName = versionName,
                        selectedLanguage = uiState.lang,
                        onLanguageSelected = { language ->
                            onEvent(ProfileEvent.OnLanguageSelected(language))
                        },
                        onAiSettingsClicked = {
                            onEvent(ProfileEvent.OnAiSettingsClicked)
                        }
                    )
                }
            }
        }
        if (uiState.isParamsSheetOpen) {
            ModalBottomSheet(
                containerColor = MaterialTheme.colorScheme.surface,
                onDismissRequest = { onEvent(ProfileEvent.CloseParamsSheet) },
                sheetState = paramsSheetState,
                sheetGesturesEnabled = false,
                dragHandle = null
            ) {
                EditParamsSheet(
                    profile = uiState.userProfile,
                    onDismiss = { onEvent(ProfileEvent.CloseParamsSheet) },
                    onSave = { age, height, weight, gender, goal, activity ->
                        onEvent(
                            ProfileEvent.SaveParams(
                                age,
                                height,
                                weight,
                                gender,
                                goal,
                                activity
                            )
                        )
                    }
                )
            }
        }
        if (uiState.isMacrosSheetOpen) {
            ModalBottomSheet(
                containerColor = MaterialTheme.colorScheme.surface,
                onDismissRequest = { onEvent(ProfileEvent.CloseMacrosSheet) },
                sheetState = macrosSheetState,
                sheetGesturesEnabled = false,
                dragHandle = null
            ) {
                EditMacrosSheet(
                    profile = uiState.userProfile,
                    onDismiss = { onEvent(ProfileEvent.CloseMacrosSheet) },
                    onSave = { calories, protein, carbs, fat ->
                        onEvent(ProfileEvent.SaveMacros(calories, protein, carbs, fat))
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileScreenContentPreview() {
    CalorieCalculatorTheme {
        val paramsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val macrosSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ProfileScreenContent(
            versionName = "—",
            uiState = ProfileUiState(
                isLoading = false,
                userProfile = UserProfile(
                    age = 20,
                    height = 165,
                    weight = 60,
                    gender = Gender.MALE,
                    goal = Goal.MAINTAIN,
                    activityLevel = ActivityLevel.MODERATE,
                    caloriesGoal = 2458,
                    proteinGoal = 117,
                    carbsGoal = 351,
                    fatGoal = 65
                )
            ),
            onEvent = {},
            paramsSheetState = paramsSheetState,
            macrosSheetState = macrosSheetState
        )
    }
}
