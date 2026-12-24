package com.jacqulin.calcalc.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.jacqulin.calcalc.main.App
import com.jacqulin.calcalc.main.rememberAppState

@Composable
fun RootScreen(viewModel: RootViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    when (uiState) {
        RootUiState.Loading -> {}
        RootUiState.Onboarding -> OnboardingNavGraph()
        RootUiState.Main -> {
            val appState = rememberAppState()
            App(appState = appState)
        }
    }
}
