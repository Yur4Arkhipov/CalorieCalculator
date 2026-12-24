package com.jacqulin.calcalc

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.core.domain.usecase.settings.InitializeAppLanguageUseCase
import com.jacqulin.calcalc.navigation.RootScreen
import com.jacqulin.calcalc.navigation.RootViewModel
import com.jacqulin.caloriecalculator.R
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var initializeAppLanguageUseCase: InitializeAppLanguageUseCase

    private val viewModel: RootViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        initializeAppLanguageUseCase()

        enableEdgeToEdge()

        splashScreen.setKeepOnScreenCondition { viewModel.uiState.value.shouldKeepSplashScreen() }
        splashScreen.setOnExitAnimationListener { splash ->
            splash.view.setBackgroundResource(R.drawable.splash_gradient)
            splash.view.animate()
                .alpha(0f)
                .setDuration(250L)
                .withEndAction { splash.remove() }
                .start()
        }

        setContent {
            CalorieCalculatorTheme {
                RootScreen(viewModel = viewModel)
            }
        }
    }
}
