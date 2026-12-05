package com.jacqulin.calcalc

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.jacqulin.calcalc.core.designsystem.theme.CalorieCalculatorTheme
import com.jacqulin.calcalc.core.domain.usecase.settings.InitializeAppLanguageUseCase
import com.jacqulin.calcalc.navigation.RootScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var initializeAppLanguageUseCase: InitializeAppLanguageUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initializeAppLanguageUseCase()

        enableEdgeToEdge()
        setContent {
            CalorieCalculatorTheme {
                RootScreen()
            }
        }
    }
}
