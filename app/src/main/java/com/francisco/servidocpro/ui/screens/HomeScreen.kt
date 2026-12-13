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
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.francisco.servidocpro.data.model.EquipmentBrand
import com.francisco.servidocpro.data.model.FaultCategory
import com.francisco.servidocpro.data.model.ServiceType
import com.francisco.servidocpro.data.model.ThemeMode
import com.francisco.servidocpro.data.model.WaitingPartState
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
    val brand = state.brand
    val isJj = brand == EquipmentBrand.JJ
    val snackbarHostState = remember { SnackbarHostState() }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }

    var faultDropdownExpanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<FaultCategory?>(null) }
    var componentSearch by remember { mutableStateOf("") }
    var showCeaSection by remember { mutableStateOf(false) }
    var showWaitingDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showComponents by remember { mutableStateOf(true) }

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
                            imageVector = if (isDarkActive) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = if (isDarkActive) {
                                if (isEn) "Switch to Light Mode" else "Cambiar a Modo Claro"
                            } else {
                                if (isEn) "Switch to Dark Mode" else "Cambiar a Modo Oscuro"
                            }
                        )
                    }
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.SETTINGS) }) {
                        Icon(Icons.Outlined.Settings, contentDescription = if (isEn) "Settings" else "Ajustes")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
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
            // ==================== FORMATO: HP / LENOVO / J&J ====================
            BrandSelector(state = state, onSelect = { viewModel.setBrand(it) })

            // ==================== ASISTENTE IA (EN LA MISMA PANTALLA) ====================
            AiCard(state = state, viewModel = viewModel)

            // ==================== ACCIONES RÁPIDAS ====================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isJj) {
                    val cidActive = state.docInput.cid.enabled
                    QuickButton(
                        text = if (cidActive) (if (isEn) "CID Active" else "CID Activo") else "CID",
                        icon = Icons.Outlined.WarningAmber,
                        active = cidActive,
                        activeColor = MaterialTheme.colorScheme.error,
                        idleColor = MaterialTheme.colorScheme.errorContainer,
                        onClick = { viewModel.toggleCidMode() }
                    )
                }
                val waiting = state.docInput.waitingPart.enabled
                QuickButton(
                    text = if (isEn) "Waiting part" else "Esperando parte",
                    icon = Icons.Outlined.HourglassTop,
                    active = waiting,
                    activeColor = MaterialTheme.colorScheme.tertiary,
                    idleColor = MaterialTheme.colorScheme.tertiaryContainer,
                    onClick = { showWaitingDialog = true }
                )
                OutlinedButton(
                    onClick = { viewModel.resetToTodayAndClearCustom() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isEn) "Clear" else "Limpiar", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
            }

            if (!isJj) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.copyInspectionToClipboard() },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isEn) "Copy Inspection" else "Copiar Inspección", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { viewModel.copyPrinterInspectionToClipboard() },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isEn) "Printer Inspection" else "Inspección Impresión", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }

            // ==================== ESPERANDO PARTE (RESUMEN) ====================
            AnimatedVisibility(visible = state.docInput.waitingPart.enabled) {
                WaitingPartSummary(
                    wp = state.docInput.waitingPart,
                    lang = lang,
                    onEdit = { showWaitingDialog = true },
                    onRemove = { viewModel.clearWaitingPart() }
                )
            }

            // ==================== CID ====================
            AnimatedVisibility(visible = !isJj && state.docInput.cid.enabled) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isEn) "CID — Customer Induced Damage (Warranty Void)" else "CID — Daño Inducido por el Cliente (Anula Garantía)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                            value = state.docInput.customDiagnosis ?: DocumentationGenerator.buildCidDiagnosis(state.docInput),
                            onValueChange = { viewModel.updateCustomDiagnosis(it) },
                            label = { Text(if (isEn) "Diagnosis (CID finding)" else "Diagnóstico (hallazgo CID)") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // ==================== DATOS DEL SERVICIO ====================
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
                                { _, year, month, dayOfMonth -> viewModel.setDate(LocalDate.of(year, month + 1, dayOfMonth)) },
                                d.year,
                                d.monthValue - 1,
                                d.dayOfMonth
                            ).show()
                        }
                    ) {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEn) "Change" else "Cambiar")
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (isJj) {
                    JjOrderQuickFields(state = state, viewModel = viewModel)
                } else {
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
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = ServiceType.entries.size)
                            ) {
                                Text(type.shortLabel, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            if (!isJj) {
                // ==================== FALLA + COMPONENTES ====================
                SectionCard(title = if (isEn) "2. Reported Fault & Replaced Parts" else "2. Falla Reportada y Partes Cambiadas") {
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
                                onClick = { selectedCategory = if (selectedCategory == category) null else category },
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
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = faultDropdownExpanded) },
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

                    if (!state.docInput.cid.enabled) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isEn) {
                                    "Replaced components (${state.docInput.selectedComponents.size})"
                                } else {
                                    "Componentes reemplazados (${state.docInput.selectedComponents.size})"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { showComponents = !showComponents }) {
                                Icon(if (showComponents) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, contentDescription = null)
                            }
                        }
                        AnimatedVisibility(visible = showComponents) {
                            Column {
                                OutlinedTextField(
                                    value = componentSearch,
                                    onValueChange = { componentSearch = it },
                                    placeholder = {
                                        Text(if (isEn) "Search component..." else "Buscar componente...")
                                    },
                                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(8.dp))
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
                    }
                }
            }

            // ==================== ESCALADA CEA (SOLO HP) ====================
            if (brand.includesCea) {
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
                                    text = if (isEn) "3. CEA Escalation (HP, optional)" else "3. Escalada CEA (HP, opcional)",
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
            }

            // ==================== DOCUMENTACIÓN LISTA PARA COPIAR ====================
            SectionCard(title = if (isEn) "Documentation Ready to Copy" else "Documentación Lista para Copiar") {
                BrandSegmented(state = state, onSelect = { viewModel.setBrand(it) })
                Spacer(Modifier.height(8.dp))

                if (state.isManuallyEdited) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isEn) "Manually edited – form changes won't apply until you restore"
                                else "Editada manualmente – los cambios del formulario no se aplican hasta restaurar",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.displayedText,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, lineHeight = 18.sp),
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

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEn) "Edit" else "Editar", fontWeight = FontWeight.SemiBold)
                    }
                    if (state.isManuallyEdited) {
                        OutlinedButton(
                            onClick = { viewModel.restoreAutomaticDocumentation() },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEn) "Restore" else "Restaurar", maxLines = 1)
                        }
                    }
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
                        text = if (isEn) "Copy Blank Template (${brand.displayName})" else "Copiar Documentación Limpia (${brand.displayName})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEn) "PDF Order & Sign" else "Boleta PDF y Firma")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showWaitingDialog) {
        WaitingPartDialog(
            language = lang,
            initial = state.docInput.waitingPart,
            suggestedChanged = DocumentationGenerator.joinComponentNames(state.docInput.selectedComponents, lang),
            onDismiss = { showWaitingDialog = false },
            onSave = {
                viewModel.setWaitingPart(it)
                showWaitingDialog = false
            },
            onRemove = {
                viewModel.clearWaitingPart()
                showWaitingDialog = false
            }
        )
    }

    if (showEditDialog) {
        EditDocumentationDialog(
            language = lang,
            initialText = state.displayedText,
            onDismiss = { showEditDialog = false },
            onSave = {
                viewModel.saveManualDocumentation(it)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun RowScope.QuickButton(
    text: String,
    icon: ImageVector,
    active: Boolean,
    activeColor: androidx.compose.ui.graphics.Color,
    idleColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .height(48.dp),
        contentPadding = PaddingValues(horizontal = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = if (active) activeColor else idleColor,
            contentColor = if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
        )
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

/** Selector principal de formato con descripción del tipo de trabajo. */
@Composable
fun BrandSelector(state: MainUiState, onSelect: (EquipmentBrand) -> Unit) {
    val isEn = state.language == AppLanguage.EN
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            BrandSegmented(state = state, onSelect = onSelect)
            Spacer(Modifier.height(6.dp))
            Text(
                text = when (state.brand) {
                    EquipmentBrand.HP -> if (isEn) "HP – Technical support (includes CEA escalation)" else "HP – Soporte técnico (incluye escalada CEA)"
                    EquipmentBrand.LENOVO -> if (isEn) "Lenovo – Technical support (no CEA)" else "Lenovo – Soporte técnico (sin escalada CEA)"
                    EquipmentBrand.JJ -> if (isEn) "J&J – Remote hands (HCL J&J LATAM order format)" else "J&J – Manos remotas (formato de boleta HCL J&J LATAM)"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandSegmented(state: MainUiState, onSelect: (EquipmentBrand) -> Unit) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        EquipmentBrand.entries.forEachIndexed { idx, b ->
            SegmentedButton(
                selected = state.brand == b,
                onClick = { onSelect(b) },
                shape = SegmentedButtonDefaults.itemShape(idx, EquipmentBrand.entries.size)
            ) {
                Text(b.displayName, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiCard(state: MainUiState, viewModel: ServiDocViewModel) {
    val lang = state.language
    val isEn = lang == AppLanguage.EN
    val isJj = state.brand == EquipmentBrand.JJ
    val examples = when {
        isJj && isEn -> listOf(
            "Provided console access to the switch, the engineer upgraded the IOS, rebooted the switch and it is working, took photos",
            "Replaced the SFP on port 24 and patched the fiber, the engineer confirmed the link is up",
            "Connected console cable to the firewall, waiting for part power supply, nothing was replaced"
        )
        isJj -> listOf(
            "Di acceso de consola al switch, el ingeniero actualizó el IOS, reinicié el switch y quedó funcionando, tomé fotos",
            "Cambié el SFP del puerto 24 y conecté la fibra, el ingeniero confirmó que el enlace levantó",
            "Conecté el cable de consola al firewall, queda esperando parte fuente de poder, no se cambió nada"
        )
        isEn -> listOf(
            "Device does not power on, found the motherboard shorted, replaced the motherboard and it works fine",
            "Broken display, replaced display and video flex, updated BIOS and drivers",
            "Keyboard keys not working, waiting for part keyboard, nothing replaced, the part I carried will not be needed",
            "No power; CID liquid spill found, no part replaced and warranty void"
        )
        else -> listOf(
            "No enciende, revisé y encontré la placa madre en corto, cambié la placa madre y quedó funcionando",
            "Pantalla con líneas, cambié la pantalla y el flex de video, actualicé BIOS y drivers",
            "Teclado no sirven algunas teclas, queda esperando parte teclado, no se cambió nada y la parte que llevé no será necesaria",
            "No enciende; CID por derrame de líquido, no se cambia parte y se anula garantía"
        )
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isEn) "AI Assistant – tell it what happened" else "Asistente IA – cuéntale qué pasó",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = if (isJj) {
                    if (isEn) "Write in your own words what you did on site. The AI writes Diagnostic, Actions, Solution, Result and Notes."
                    else "Escribe con tus palabras lo que hiciste en sitio. La IA redacta Diagnóstico, Acciones, Solución, Resultado y Notas."
                } else {
                    if (isEn) "Write the fault, what you found and what you did. The AI writes the full documentation and the PDF uses the same text."
                    else "Escribe la falla, qué encontraste y qué hiciste. La IA redacta toda la documentación y la boleta PDF usa el mismo texto."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = state.aiNotes,
                onValueChange = { viewModel.updateAiNotes(it) },
                placeholder = { Text(if (isEn) "What happened and what was done?" else "¿Qué falla tenía y qué se realizó?") },
                minLines = 3,
                maxLines = 7,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                examples.forEach { sample ->
                    AssistChip(
                        onClick = { viewModel.updateAiNotes(sample) },
                        label = { Text(sample.take(48) + if (sample.length > 48) "…" else "", style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.runAiAssistant(state.aiNotes) },
                    enabled = !state.isAiLoading && (state.aiNotes.isNotBlank() || isJj),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (state.isAiLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEn) "Write with AI" else "Redactar con IA", fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = { viewModel.rewriteWithAiAgain() },
                    enabled = !state.isAiLoading && state.lastAiSuggestion != null,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isEn) "Reword" else "Otra redacción", maxLines = 1)
                }
            }
            state.lastAiSuggestion?.let { suggestion ->
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(suggestion.sourceLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text(suggestion.explanation, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun WaitingPartSummary(
    wp: WaitingPartState,
    lang: AppLanguage,
    onEdit: () -> Unit,
    onRemove: () -> Unit
) {
    val isEn = lang == AppLanguage.EN
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = if (isEn) "Waiting for part – repair incomplete" else "Esperando parte – reparación incompleta",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.tertiary
            )
            Text((if (isEn) "Required part: " else "Parte requerida: ") + wp.requiredPartLabel.ifBlank { "-" }, style = MaterialTheme.typography.bodySmall)
            Text(
                if (wp.somethingChanged) (if (isEn) "Replaced: " else "Se cambió: ") + wp.changedDetail.ifBlank { "-" }
                else if (isEn) "Nothing was replaced on this visit" else "No se cambió nada en esta visita",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                (if (isEn) "Carried parts: " else "Partes que llevas: ") + wp.carriedParts.label(lang) +
                    if (wp.carriedPartsDetail.isNotBlank()) " (${wp.carriedPartsDetail})" else "",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = onEdit) { Text(if (isEn) "Edit" else "Editar") }
                OutlinedButton(onClick = onRemove) { Text(if (isEn) "Remove" else "Quitar") }
            }
        }
    }
}

/** Campos rápidos de la orden J&J en la pantalla principal (el resto está en la boleta). */
@Composable
private fun JjOrderQuickFields(state: MainUiState, viewModel: ServiDocViewModel) {
    val isEn = state.language == AppLanguage.EN
    val jj = state.boleta.jj
    var pasted by remember(jj.reportedIssue) { mutableStateOf(jj.reportedIssue) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = jj.wo,
                onValueChange = { v -> viewModel.updateJj { it.copy(wo = v, cso = if (it.cso.isBlank() || it.cso == it.wo) v else it.cso) } },
                label = { Text("WO") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = jj.cso,
                onValueChange = { v -> viewModel.updateJj { it.copy(cso = v) } },
                label = { Text("CSO") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = jj.startService,
                onValueChange = { v -> viewModel.updateJj { it.copy(startService = v) } },
                label = { Text(if (isEn) "Start" else "Inicio") },
                placeholder = { Text("09:00") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = jj.endService,
                onValueChange = { v -> viewModel.updateJj { it.copy(endService = v) } },
                label = { Text(if (isEn) "End" else "Fin") },
                placeholder = { Text("11:00") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = pasted,
            onValueChange = { pasted = it },
            label = { Text(if (isEn) "Paste the order text (Reported issue)" else "Pega el texto de la orden (Reported issue)") },
            minLines = 3,
            maxLines = 8,
            modifier = Modifier.fillMaxWidth()
        )
        FilledTonalButton(
            onClick = { viewModel.applyJjTicket(pasted) },
            enabled = pasted.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Outlined.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (isEn) "Read order (fills contact, email, phone, address)" else "Leer orden (llena contacto, email, teléfono, dirección)")
        }
        val t = jj.contactPerson.ifBlank { null }
        if (t != null) {
            Text(
                text = "${jj.contactPerson} · ${jj.phone} · ${jj.email}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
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
