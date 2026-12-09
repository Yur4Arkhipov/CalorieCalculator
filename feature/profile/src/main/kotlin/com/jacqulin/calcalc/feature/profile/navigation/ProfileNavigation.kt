package com.jacqulin.calcalc.feature.profile.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.jacqulin.calcalc.feature.profile.ProfileScreen
import com.jacqulin.calcalc.feature.profile.AiSettingsScreen
import kotlinx.serialization.Serializable

@Serializable
data object ProfileRoute

@Serializable
data object ProfileBaseRoute

@Serializable
data object AiSettingsRoute

fun NavController.navigateToProfile(navOptions: NavOptions? = null) =
    navigate(ProfileRoute, navOptions)

fun NavController.navigateToAiSettings() = navigate(route = AiSettingsRoute)

fun NavGraphBuilder.profileScreen(
    versionName: String,
    onNavigateToAiSettings: () -> Unit,
    onBackClick: () -> Unit
) {
    composable<ProfileRoute> {
        ProfileScreen(versionName = versionName, onNavigateToAiSettings = onNavigateToAiSettings)
    }
    composable<AiSettingsRoute> {
        AiSettingsScreen(onBackClick = onBackClick)
    }
}
