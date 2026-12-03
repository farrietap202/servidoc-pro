package com.francisco.servidocpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
            var showExitDialog by remember { mutableStateOf(false) }

            BackHandler(enabled = true) {
                if (state.currentScreen != AppScreen.HOME) {
                    viewModel.navigateTo(AppScreen.HOME)
                } else {
                    showExitDialog = true
                }
            }

            ServiDocProTheme(themeMode = state.themeMode) {
                when (state.currentScreen) {
                    AppScreen.HOME -> HomeScreen(state = state, viewModel = viewModel)
                    AppScreen.BOLETA_SIGNATURE -> BoletaSignatureScreen(state = state, viewModel = viewModel)
                    AppScreen.SETTINGS -> SettingsScreen(state = state, viewModel = viewModel)
                }

                if (showExitDialog) {
                    AlertDialog(
                        onDismissRequest = { showExitDialog = false },
                        title = { Text("¿Deseas salir?") },
                        text = { Text("¿Estás seguro de que quieres salir de ServiDoc Pro?") },
                        confirmButton = {
                            Button(onClick = {
                                showExitDialog = false
                                finish()
                            }) {
                                Text("Salir")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showExitDialog = false }) {
                                Text("Cancelar")
                            }
                        }
                    )
                }
            }
        }
    }
}
