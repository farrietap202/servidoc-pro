package com.francisco.servidocpro.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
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

    var showAdvanced by remember { mutableStateOf(false) }
    val isBeta = BuildConfig.UPDATE_CHANNEL == "beta"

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
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Ui.ScreenPadding)
                .padding(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(Ui.SectionGap)
        ) {
            // ==================== ACTUALIZACIONES ====================
            SectionCard(
                title = if (isEn) "App updates" else "Actualizaciones",
                icon = Icons.Outlined.SystemUpdate,
                trailing = {
                    StatusPill(
                        text = if (isBeta) "BETA" else (if (isEn) "Stable" else "Estable"),
                        container = if (isBeta) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                        content = if (isBeta) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            ) {
                Text(
                    text = if (isEn) "Installed version" else "Versión instalada",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (isBeta) {
                        if (isEn) "Beta channel: you receive beta versions only." else "Canal beta: recibes solo versiones beta."
                    } else {
                        if (isEn) "Stable channel." else "Canal estable."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { viewModel.checkForUpdates() },
                    enabled = !state.isCheckingUpdate && state.updateDownloadProgress == null,
                    shape = RoundedCornerShape(Ui.ControlRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Ui.PrimaryButtonHeight)
                ) {
                    if (state.isCheckingUpdate) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(if (isEn) "Checking…" else "Buscando…", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Outlined.SystemUpdate, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text(if (isEn) "Check and update" else "Buscar y actualizar", fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = if (isEn) "If there is a new version it downloads and opens the installer automatically."
                    else "Si hay una versión nueva, se descarga y abre el instalador automáticamente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )

                state.updateDownloadProgress?.let { progress ->
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (isEn) "Downloading update" else "Descargando actualización",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Text("$progress%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    )
                }

                state.updateResult?.let { result ->
                    Spacer(Modifier.height(12.dp))
                    when (result) {
                        is UpdateCheckResult.UpToDate -> InfoBanner(
                            text = if (isEn) "You already have the latest version (v${result.currentVersion})."
                            else "Ya tienes la última versión (v${result.currentVersion}).",
                            icon = Icons.Outlined.CheckCircle,
                            container = MaterialTheme.colorScheme.secondaryContainer,
                            content = MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        is UpdateCheckResult.Error -> InfoBanner(
                            text = result.message,
                            icon = Icons.Outlined.ErrorOutline,
                            container = MaterialTheme.colorScheme.errorContainer,
                            content = MaterialTheme.colorScheme.onErrorContainer
                        )

                        is UpdateCheckResult.Available -> {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(Ui.ControlRadius),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (isEn) "New version: ${result.release.versionTag}"
                                        else "Versión nueva: ${result.release.versionTag}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = result.release.releaseNotes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier
                                            .heightIn(max = 220.dp)
                                            .verticalScroll(rememberScrollState())
                                    )
                                    result.release.apkDownloadUrl?.let { url ->
                                        Button(
                                            onClick = { viewModel.downloadAndInstallUpdate(url) },
                                            enabled = state.updateDownloadProgress == null,
                                            shape = RoundedCornerShape(Ui.ControlRadius),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(if (isEn) "Install again" else "Instalar de nuevo")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ==================== PERFIL ====================
            SectionCard(title = if (isEn) "Technician profile" else "Perfil del técnico", icon = Icons.Outlined.Person) {
                OutlinedTextField(
                    value = techName,
                    onValueChange = { techName = it },
                    label = { Text(if (isEn) "Technician full name" else "Nombre completo del técnico") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                FilledTonalButton(
                    onClick = {
                        viewModel.updateTechnicianName(techName)
                        viewModel.showMessage(if (isEn) "Technician name saved" else "Nombre del técnico guardado")
                    },
                    enabled = techName.trim() != state.docInput.technicianName.trim(),
                    shape = RoundedCornerShape(Ui.ControlRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Ui.ButtonHeight)
                ) {
                    Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEn) "Save name" else "Guardar nombre")
                }
            }

            // ==================== APARIENCIA ====================
            SectionCard(title = if (isEn) "Appearance" else "Apariencia", icon = Icons.Outlined.Palette) {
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
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // ==================== AVANZADO ====================
            SectionCard(
                title = if (isEn) "Advanced" else "Avanzado",
                subtitle = if (isEn) "Update repository and cloud AI" else "Repositorio de actualizaciones e IA en la nube",
                icon = Icons.Outlined.Tune,
                trailing = {
                    IconButton(onClick = { showAdvanced = !showAdvanced }) {
                        Icon(
                            if (showAdvanced) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = if (isEn) "Show advanced" else "Mostrar avanzado"
                        )
                    }
                }
            ) {
                AnimatedVisibility(visible = showAdvanced) {
                    Column(verticalArrangement = Arrangement.spacedBy(Ui.FieldGap)) {
                        OutlinedTextField(
                            value = githubRepo,
                            onValueChange = {
                                githubRepo = it
                                viewModel.updateGithubRepo(it)
                            },
                            label = { Text(if (isEn) "GitHub repository (user/repo)" else "Repositorio GitHub (usuario/repo)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = if (isEn) {
                                "The app includes a free offline local AI. Optionally connect a free Cloudflare Worker with Workers AI:"
                            } else {
                                "La app incluye IA local offline gratuita. Opcionalmente puedes conectar un Cloudflare Worker gratuito con Workers AI:"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = aiEndpoint,
                            onValueChange = {
                                aiEndpoint = it
                                viewModel.updateCloudAiEndpoint(it)
                            },
                            label = { Text(if (isEn) "AI Worker URL (https://…)" else "URL del Worker IA (https://…)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                if (!showAdvanced) {
                    Text(
                        text = if (aiEndpoint.isBlank()) (if (isEn) "Cloud AI: off (local AI in use)" else "IA en la nube: desactivada (se usa la IA local)")
                        else (if (isEn) "Cloud AI: on" else "IA en la nube: activada"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
