package com.francisco.servidocpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.francisco.servidocpro.ui.screens.BoletaSignatureScreen
import com.francisco.servidocpro.ui.screens.HomeScreen
import com.francisco.servidocpro.ui.screens.SettingsScreen
import com.francisco.servidocpro.ui.theme.ServiDocProTheme
import com.francisco.servidocpro.ui.viewmodel.AppScreen
import com.francisco.servidocpro.ui.viewmodel.ServiDocViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ServiDocViewModel = viewModel()
            val state by viewModel.uiState.collectAsState()

            BackHandler(enabled = state.currentScreen != AppScreen.HOME) {
                viewModel.navigateTo(AppScreen.HOME)
            }

            ServiDocProTheme(themeMode = state.themeMode) {
                when (state.currentScreen) {
                    AppScreen.HOME -> HomeScreen(state = state, viewModel = viewModel)
                    AppScreen.BOLETA_SIGNATURE -> BoletaSignatureScreen(state = state, viewModel = viewModel)
                    AppScreen.SETTINGS -> SettingsScreen(state = state, viewModel = viewModel)
                }
            }
        }
    }
}
