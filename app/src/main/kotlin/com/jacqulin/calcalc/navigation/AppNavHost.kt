package com.jacqulin.calcalc.navigation

import com.jacqulin.caloriecalculator.BuildConfig
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import com.jacqulin.calcalc.feature.home.navigation.HomeBaseRoute
import com.jacqulin.calcalc.feature.home.navigation.homeSection
import com.jacqulin.calcalc.feature.home.navigation.navigateToAiMealDescription
import com.jacqulin.calcalc.feature.home.navigation.navigateToFavoriteChoose
import com.jacqulin.calcalc.feature.home.navigation.navigateToMacroDetail
import com.jacqulin.calcalc.feature.home.navigation.navigateToManualAddMeal
import com.jacqulin.calcalc.feature.home.navigation.navigateToMealDetail
import com.jacqulin.calcalc.feature.home.navigation.navigateToMealReview
import com.jacqulin.calcalc.feature.profile.navigation.profileScreen
import com.jacqulin.calcalc.feature.profile.navigation.navigateToAiSettings
import com.jacqulin.calcalc.feature.statistics.navigation.statisticsScreen
import com.jacqulin.calcalc.main.AppState

@Composable
fun AppNavHost(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val navController = appState.navController

    NavHost(
        navController = navController,
        startDestination = HomeBaseRoute,
        modifier = modifier
    ) {
        homeSection(
            navController = navController,
            onNavigateToFavoriteChoose = {
                navController.navigateToFavoriteChoose()
            },
            onNavigateToMacroDetail = {
                navController.navigateToMacroDetail()
            },
            onNavigateToAiMealDescription = {
                navController.navigateToAiMealDescription()
            },
            onNavigateToManualAddMeal = {
                navController.navigateToManualAddMeal()
            },
            onNavigateToMealReview = { tempImage ->
                navController.navigateToMealReview(tempImage)
            },
            onNavigateToMealDetail = { mealId ->
                navController.navigateToMealDetail(mealId)
            },
            onBackClick = navController::popBackStack
        )

        statisticsScreen()

        profileScreen(
            versionName = BuildConfig.VERSION_NAME,
            onNavigateToAiSettings = navController::navigateToAiSettings,
            onBackClick = navController::popBackStack
        )
    }
}
