package com.jacqulin.calcalc.feature.home.navigation

import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.jacqulin.calcalc.feature.home.ui.aitext.AiMealDescriptionRoute
import com.jacqulin.calcalc.feature.home.ui.favorite.FavoriteMealChooseScreen
import com.jacqulin.calcalc.feature.home.ui.home.HomeScreen
import com.jacqulin.calcalc.feature.home.ui.macrodetail.MacroDetailScreen
import com.jacqulin.calcalc.feature.home.ui.review.MealReviewScreen
import kotlinx.serialization.Serializable
import androidx.navigation.toRoute
import com.jacqulin.calcalc.core.domain.model.TempImage
import com.jacqulin.calcalc.feature.home.ui.manual.ManualAddMealRoute
import com.jacqulin.calcalc.feature.home.ui.manual.IngredientSearchScreen
import com.jacqulin.calcalc.feature.home.ui.manual.IngredientDetailsScreen
import com.jacqulin.calcalc.feature.home.ui.manual.model.ManualAddMealEvent
import com.jacqulin.calcalc.feature.home.ui.manual.model.MealPortion
import com.jacqulin.calcalc.feature.home.ui.manual.ManualAddMealScreenViewModel
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jacqulin.calcalc.feature.home.ui.mealdetail.MealDetailScreen

@Serializable
data object HomeRoute

@Serializable
data object FavoriteMealChooseRoute

@Serializable
data object MacroDetailRoute

@Serializable
data object AiMealDescriptionRoute

@Serializable
data object ManualAddMealRoute

@Serializable
private data object IngredientSearchRoute

@Serializable
private data class IngredientDetailsRoute(val barcode: String)

@Serializable
data object HomeBaseRoute

@Serializable
data class MealReviewRoute(
    val filePath: String
)

@Serializable
data class MealDetailRoute(
    val mealId: Int
)

fun NavController.navigateToHome(navOptions: NavOptions) = navigate(route = HomeRoute, navOptions)

fun NavController.navigateToFavoriteChoose() = navigate(route = FavoriteMealChooseRoute)

fun NavController.navigateToMacroDetail() = navigate(route = MacroDetailRoute)

fun NavController.navigateToAiMealDescription() = navigate(route = AiMealDescriptionRoute)

fun NavController.navigateToManualAddMeal() = navigate(route = ManualAddMealRoute)

fun NavController.navigateToMealReview(temp: TempImage) = navigate(MealReviewRoute(temp.file.absolutePath))

fun NavController.navigateToMealDetail(mealId: Int) = navigate(MealDetailRoute(mealId))

fun NavGraphBuilder.homeSection(
    navController: NavController,
    onNavigateToFavoriteChoose: () -> Unit,
    onNavigateToMacroDetail: () -> Unit,
    onNavigateToAiMealDescription: () -> Unit,
    onNavigateToManualAddMeal: () -> Unit,
    onNavigateToMealReview: (TempImage) -> Unit,
    onNavigateToMealDetail: (Int) -> Unit,
    onBackClick: () -> Unit
) {
    navigation<HomeBaseRoute>(startDestination = HomeRoute) {
        composable<HomeRoute> {
            HomeScreen(
                onNavigateToAddFavoriteMeal = onNavigateToFavoriteChoose,
                onNavigateToMacroDetail = onNavigateToMacroDetail,
                onNavigateToAiMealDescription = onNavigateToAiMealDescription,
                onNavigateToManualAddMeal = onNavigateToManualAddMeal,
                onNavigateToMealReview = onNavigateToMealReview,
                onNavigateToMealDetail = onNavigateToMealDetail
            )
        }

        composable<FavoriteMealChooseRoute> {
            FavoriteMealChooseScreen(onBackClick = onBackClick)
        }

        composable<MacroDetailRoute> {
            MacroDetailScreen(
                onNavigateToMealDetail = onNavigateToMealDetail,
                onBackClick = onBackClick
            )
        }

        composable<AiMealDescriptionRoute> {
            AiMealDescriptionRoute(onBackClick = onBackClick)
        }

        composable<ManualAddMealRoute> {
            ManualAddMealRoute(
                onBackClick = onBackClick,
                onSearchClick = { navController.navigate(IngredientSearchRoute) { launchSingleTop = true } }
            )
        }

        composable<IngredientSearchRoute> { entry ->
            val mealEntry = remember(entry) { navController.getBackStackEntry<ManualAddMealRoute>() }
            val viewModel = hiltViewModel<ManualAddMealScreenViewModel>(mealEntry)
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            IngredientSearchScreen(
                state = state,
                onEvent = viewModel::onEvent,
                onDetails = { barcode ->
                    navController.navigate(IngredientDetailsRoute(barcode)) { launchSingleTop = true }
                },
                onBackClick = onBackClick
            )
        }

        composable<IngredientDetailsRoute> { entry ->
            val mealEntry = remember(entry) { navController.getBackStackEntry<ManualAddMealRoute>() }
            val viewModel = hiltViewModel<ManualAddMealScreenViewModel>(mealEntry)
            val barcode = entry.toRoute<IngredientDetailsRoute>().barcode
            val state = remember(entry) { viewModel.uiState.value }
            val selected = state.portions.firstOrNull { it.barcode == barcode }
            val portion = selected ?: state.products?.firstOrNull { it.barcode == barcode }?.let { MealPortion(it) }
            if (portion == null) {
                LaunchedEffect(entry) { onBackClick() }
            } else {
                IngredientDetailsScreen(
                    initial = portion,
                    selected = selected != null,
                    onBackClick = onBackClick,
                    onConfirm = {
                        viewModel.onEvent(ManualAddMealEvent.SavePortion(it))
                        onBackClick()
                    }
                )
            }
        }

        composable<MealReviewRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<MealReviewRoute>()

            MealReviewScreen(
                filePath = route.filePath,
                onBackClick = onBackClick
            )
        }

        composable<MealDetailRoute> {
            MealDetailScreen(
                onBackClick = onBackClick
            )
        }
    }
}
