package com.francisco.servidocpro.ui.screens

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.francisco.servidocpro.data.catalog.FaultCatalog
import com.francisco.servidocpro.data.generator.DocumentationGenerator
import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.CidCause
import com.francisco.servidocpro.data.model.FaultCategory
import com.francisco.servidocpro.data.model.ServiceType
import com.francisco.servidocpro.data.model.ThemeMode
import com.francisco.servidocpro.ui.viewmodel.AppScreen
import com.francisco.servidocpro.ui.viewmodel.MainUiState
import com.francisco.servidocpro.ui.viewmodel.ServiDocViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: MainUiState,
    viewModel: ServiDocViewModel
) {
    val context = LocalContext.current
    val lang = state.language
    val isEn = lang == AppLanguage.EN
    val snackbarHostState = remember { SnackbarHostState() }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }

    var showAiDialog by remember { mutableStateOf(false) }
    var faultDropdownExpanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<FaultCategory?>(null) }
    var componentSearch by remember { mutableStateOf("") }
    var showCeaSection by remember { mutableStateOf(false) }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val filteredFaults = remember(selectedCategory) {
        if (selectedCategory == null) FaultCatalog.faults
        else FaultCatalog.faults.filter { it.category == selectedCategory }
    }

    val filteredComponents = remember(componentSearch, lang) {
        val q = componentSearch.trim().lowercase()
        if (q.isEmpty()) FaultCatalog.components
        else FaultCatalog.components.filter {
            it.name.lowercase().contains(q) ||
                it.nameEn.lowercase().contains(q) ||
                it.shortName.lowercase().contains(q) ||
                it.shortNameEn.lowercase().contains(q)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "ServiDoc Pro",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEn) "Technical Documentation" else "Documentación Técnica",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    // Botón ES / EN justo a la par del modo claro/oscuro
                    FilledTonalButton(
                        onClick = { viewModel.toggleLanguage() },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (isEn) "EN / ES" else "ES / EN",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    val isDarkActive = when (state.themeMode) {
                        ThemeMode.DARK -> true
                        ThemeMode.LIGHT -> false
                        ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    }
                    IconButton(onClick = { viewModel.toggleLightDark(isDarkActive) }) {
                        Icon(
                            imageVector = if (isDarkActive) {
                                Icons.Outlined.LightMode
                            } else {
                                Icons.Outlined.DarkMode
                            },
                            contentDescription = if (isDarkActive) {
                                if (isEn) "Switch to Light Mode" else "Cambiar a Modo Claro"
                            } else {
                                if (isEn) "Switch to Dark Mode" else "Cambiar a Modo Oscuro"
                            }
                        )
                    }
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.SETTINGS) }) {
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = if (isEn) "Settings" else "Ajustes"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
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
            // ==================== ACCESOS RÁPIDOS: INSPECCIÓN LAPTOP / IMPRESIÓN, CID Y LIMPIAR ====================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = { viewModel.copyInspectionToClipboard() },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.FactCheck,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isEn) "Copy Inspection" else "Copiar Inspección",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }

                FilledTonalButton(
                    onClick = { viewModel.copyPrinterInspectionToClipboard() },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Print,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isEn) "Copy Printer Inspection" else "Copiar Inspección Impresión",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val cidActive = state.docInput.cid.enabled
                FilledTonalButton(
                    onClick = { viewModel.toggleCidMode() },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (cidActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.errorContainer,
                        contentColor = if (cidActive) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (cidActive) (if (isEn) "CID Active" else "CID Activo") else "CID",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = { viewModel.resetToTodayAndClearCustom() },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CleaningServices,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isEn) "Clear All" else "Limpiar",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // ==================== TARJETA DE CONFIGURACIÓN CID (SI ESTÁ ACTIVO) ====================
            AnimatedVisibility(visible = state.docInput.cid.enabled) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                    ),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isEn) "CID — Customer Induced Damage (Warranty Void)" else "CID — Daño Inducido por el Cliente (Anula Garantía)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = if (isEn) {
                                "Select the CID cause found during inspection. The customer's reported issue stays independent and editable below:"
                            } else {
                                "Selecciona la causa del CID encontrada en la inspección. El reporte de falla del cliente se mantiene aparte y puedes ajustarlo abajo:"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CidCause.entries.forEach { cause ->
                                val selected = state.docInput.cid.cause == cause
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.setCidCause(cause) },
                                    label = { Text(cause.label(lang)) },
                                    leadingIcon = if (selected) {
                                        { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null
                                )
                            }
                        }

                        OutlinedTextField(
                            value = state.docInput.customReportTitle ?: state.docInput.faultTemplate.localizedReportTitle(lang),
                            onValueChange = { viewModel.updateCustomReportTitle(it) },
                            label = { Text(if (isEn) "Fault Report (reported by customer)" else "Reporte de falla (reportado por cliente)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = state.docInput.customFaultDetail ?: state.docInput.faultTemplate.localizedFaultDetail(lang),
                            onValueChange = { viewModel.updateCustomFaultDetail(it) },
                            label = { Text(if (isEn) "Fault Detail (reported symptom)" else "Detalle de la falla (síntoma reportado)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = state.docInput.customDiagnosis ?: DocumentationGenerator.buildCidDiagnosis(state.docInput),
                            onValueChange = { viewModel.updateCustomDiagnosis(it) },
                            label = { Text(if (isEn) "Diagnosis (CID finding)" else "Diagnóstico (hallazgo CID)") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // ==================== 1. DATOS DEL SERVICIO ====================
            SectionCard(title = if (isEn) "1. Service Details" else "1. Datos del Servicio") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEn) "Service date" else "Fecha del servicio",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = state.docInput.date.format(dateFormatter),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val d = state.docInput.date
                            DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    viewModel.setDate(LocalDate.of(year, month + 1, dayOfMonth))
                                },
                                d.year,
                                d.monthValue - 1,
                                d.dayOfMonth
                            ).show()
                        }
                    ) {
                        Icon(
                            Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEn) "Change" else "Cambiar")
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = if (isEn) "Repair type" else "Tipo de reparación",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ServiceType.entries.forEachIndexed { index, type ->
                        SegmentedButton(
                            selected = state.docInput.serviceType == type,
                            onClick = { viewModel.setServiceType(type) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = ServiceType.entries.size
                            )
                        ) {
                            Text(type.shortLabel, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                FilledTonalButton(
                    onClick = { showAiDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isEn) "AI Assistant: Describe issue & autofill"
                        else "Asistente IA: Describir falla y autocompletar"
                    )
                }

                state.lastAiSuggestion?.let { suggestion ->
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = suggestion.sourceLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = suggestion.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            // ==================== 2. FALLA ESTÁNDAR ====================
            SectionCard(
                title = if (isEn) "2. Reported Fault (Standard Template)" else "2. Falla Reportada (Plantilla Fija)"
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(if (isEn) "All" else "Todas") }
                    )
                    FaultCategory.entries.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = if (selectedCategory == category) null else category
                            },
                            label = { Text(category.displayName(lang)) }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = faultDropdownExpanded,
                    onExpandedChange = { faultDropdownExpanded = !faultDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = state.docInput.faultTemplate.localizedTitle(lang),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(if (isEn) "Select standard fault" else "Seleccionar falla estándar") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = faultDropdownExpanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = faultDropdownExpanded,
                        onDismissRequest = { faultDropdownExpanded = false }
                    ) {
                        filteredFaults.forEach { fault ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(fault.localizedTitle(lang), fontWeight = FontWeight.Medium)
                                        Text(
                                            text = fault.category.displayName(lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = {
                                    viewModel.selectFault(fault)
                                    faultDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // ==================== 3. COMPONENTES UTILIZADOS ====================
            if (!state.docInput.cid.enabled) {
                SectionCard(
                    title = if (isEn) {
                        "3. Replaced Components (${state.docInput.selectedComponents.size})"
                    } else {
                        "3. Componentes Reemplazados (${state.docInput.selectedComponents.size})"
                    }
                ) {
                    OutlinedTextField(
                        value = componentSearch,
                        onValueChange = { componentSearch = it },
                        placeholder = {
                            Text(
                                if (isEn) "Search component (e.g. board, keyboard, display)..."
                                else "Buscar componente (ej. placa, teclado, pantalla)..."
                            )
                        },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filteredComponents.forEach { comp ->
                            val isSelected = state.docInput.selectedComponents.any { it.id == comp.id }
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.toggleComponent(comp) },
                                label = { Text(comp.localizedShortName(lang)) },
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null
                            )
                        }
                    }
                }
            }

            // ==================== 4. ESCALADA CEA (OPCIONAL) ====================
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) "4. CEA Escalation (Optional)" else "4. Escalada CEA (Opcional)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (state.docInput.cea.applicable) {
                                    if (isEn) "Applicable" else "Aplicable"
                                } else {
                                    if (isEn) "Not applicable" else "No aplicable"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.docInput.cea.applicable,
                            onCheckedChange = { enabled ->
                                viewModel.updateCea(state.docInput.cea.copy(applicable = enabled))
                                showCeaSection = enabled
                            }
                        )
                        IconButton(onClick = { showCeaSection = !showCeaSection }) {
                            Icon(
                                if (showCeaSection) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = "Toggle CEA"
                            )
                        }
                    }

                    AnimatedVisibility(visible = showCeaSection && state.docInput.cea.applicable) {
                        Column(
                            modifier = Modifier.padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = state.docInput.cea.detail,
                                onValueChange = { viewModel.updateCea(state.docInput.cea.copy(detail = it)) },
                                label = { Text(if (isEn) "CEA Escalation details" else "Detalle de escalada CEA") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = state.docInput.cea.actionPlan,
                                onValueChange = { viewModel.updateCea(state.docInput.cea.copy(actionPlan = it)) },
                                label = { Text(if (isEn) "Action plan" else "Plan de acción") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = state.docInput.cea.resolution,
                                onValueChange = { viewModel.updateCea(state.docInput.cea.copy(resolution = it)) },
                                label = { Text(if (isEn) "CEA resolution" else "Resolución por parte del CEA") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = state.docInput.cea.agentName,
                                onValueChange = { viewModel.updateCea(state.docInput.cea.copy(agentName = it)) },
                                label = { Text(if (isEn) "CEA agent full name" else "Nombre y apellido del agente CEA") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // ==================== 5. VISTA PREVIA Y COPIAR INMEDIATO ====================
            SectionCard(
                title = if (isEn) "5. Documentation Ready to Copy" else "5. Documentación Lista para Copiar"
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.generatedText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 18.sp
                        ),
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.copyDocumentationToClipboard() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isEn) "Copy Documentation" else "Copiar Documentación",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { viewModel.copyBlankDocumentationToClipboard() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isEn) "Copy Blank Template" else "Copiar Documentación Limpia",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.shareDocumentationText() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEn) "Share" else "Compartir")
                    }

                    FilledTonalButton(
                        onClick = { viewModel.navigateTo(AppScreen.BOLETA_SIGNATURE) },
                        modifier = Modifier.weight(1.35f),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(Icons.Outlined.Draw, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEn) "Sign & PDF (Optional)" else "Firma y PDF (Opcional)")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showAiDialog) {
        AiAssistantDialog(
            language = lang,
            isLoading = state.isAiLoading,
            onDismiss = { showAiDialog = false },
            onAnalyze = { notes ->
                viewModel.runAiAssistant(notes)
                showAiDialog = false
            }
        )
    }
}

@Composable
fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            )
            content()
        }
    }
}
