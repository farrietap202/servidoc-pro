package com.francisco.servidocpro.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.francisco.servidocpro.BuildConfig
import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.ThemeMode
import com.francisco.servidocpro.data.updater.UpdateCheckResult
import com.francisco.servidocpro.ui.viewmodel.AppScreen
import com.francisco.servidocpro.ui.viewmodel.MainUiState
import com.francisco.servidocpro.ui.viewmodel.ServiDocViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: MainUiState,
    viewModel: ServiDocViewModel
) {
    val isEn = state.language == AppLanguage.EN
    val snackbarHostState = remember { SnackbarHostState() }
    var techName by remember(state.docInput.technicianName) { mutableStateOf(state.docInput.technicianName) }
    var githubRepo by remember(state.githubRepo) { mutableStateOf(state.githubRepo) }
    var aiEndpoint by remember(state.cloudAiEndpoint) { mutableStateOf(state.cloudAiEndpoint) }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEn) "Settings" else "Ajustes", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.HOME) }) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = if (isEn) "Back" else "Volver"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard(title = if (isEn) "Appearance (Light / Dark Mode)" else "Apariencia (Modo Claro / Oscuro)") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { idx, mode ->
                        SegmentedButton(
                            selected = state.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(idx, ThemeMode.entries.size)
                        ) {
                            Text(
                                text = when (mode) {
                                    ThemeMode.SYSTEM -> if (isEn) "System" else "Sistema"
                                    ThemeMode.LIGHT -> if (isEn) "Light" else "Claro"
                                    ThemeMode.DARK -> if (isEn) "Dark" else "Oscuro"
                                },
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            SectionCard(title = if (isEn) "Technician Profile" else "Perfil del Técnico") {
                OutlinedTextField(
                    value = techName,
                    onValueChange = { techName = it },
                    label = { Text(if (isEn) "Technician full name" else "Nombre completo del técnico") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.updateTechnicianName(techName)
                        viewModel.showMessage(if (isEn) "Technician name saved" else "Nombre del técnico guardado")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isEn) "Save Name" else "Guardar Nombre")
                }
            }

            SectionCard(title = if (isEn) "App Updates" else "Actualizaciones de la Aplicación") {
                Text(
                    text = if (isEn) "Installed version: v${BuildConfig.VERSION_NAME} (Android 11+)"
                    else "Versión instalada: v${BuildConfig.VERSION_NAME} (Android 11+)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = githubRepo,
                    onValueChange = {
                        githubRepo = it
                        viewModel.updateGithubRepo(it)
                    },
                    label = { Text(if (isEn) "GitHub Repository (user/repo)" else "Repositorio GitHub (usuario/repo)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { viewModel.checkForUpdates() },
                    enabled = !state.isCheckingUpdate && state.updateDownloadProgress == null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isCheckingUpdate) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(if (isEn) "Checking for updates..." else "Buscando actualizaciones...")
                    } else {
                        Icon(Icons.Outlined.SystemUpdate, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isEn) "Check & Update to Latest Version" else "Buscar y Actualizar a Última Versión")
                    }
                }

                state.updateDownloadProgress?.let { progress ->
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (isEn) "Downloading update: $progress%" else "Descargando actualización: $progress%",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                state.updateResult?.let { result ->
                    Spacer(Modifier.height(10.dp))
                    when (result) {
                        is UpdateCheckResult.UpToDate -> {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isEn) "You already have the latest version (v${result.currentVersion})."
                                    else "Ya tienes la última versión disponible (v${result.currentVersion}).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        is UpdateCheckResult.Error -> {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = result.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        is UpdateCheckResult.Available -> {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (isEn) "New version available: ${result.release.versionTag}"
                                        else "Nueva versión disponible: ${result.release.versionTag}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = result.release.releaseNotes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    result.release.apkDownloadUrl?.let { url ->
                                        Button(
                                            onClick = { viewModel.downloadAndInstallUpdate(url) },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                if (isEn) "Download & Install ${result.release.versionTag}"
                                                else "Descargar e Instalar ${result.release.versionTag}"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SectionCard(title = if (isEn) "Cloud AI Assistant (Optional / Free)" else "Asistente IA en la Nube (Opcional / Gratis)") {
                Text(
                    text = if (isEn) {
                        "The app includes free offline local AI. Optionally connect a free Cloudflare Worker with Workers AI:"
                    } else {
                        "La app incluye IA local offline gratuita. Opcionalmente puedes conectar un Cloudflare Worker gratuito con Workers AI:"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = aiEndpoint,
                    onValueChange = {
                        aiEndpoint = it
                        viewModel.updateCloudAiEndpoint(it)
                    },
                    label = { Text(if (isEn) "AI Worker URL (https://...)" else "URL del Worker IA (https://...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
