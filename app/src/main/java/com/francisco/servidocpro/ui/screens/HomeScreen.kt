package com.francisco.servidocpro.ui.screens

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.francisco.servidocpro.BuildConfig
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
    var showWaitingDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showAllComponents by remember { mutableStateOf(false) }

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

    // Numeración de secciones según el formato (J&J no tiene falla/componentes ni CEA).
    var sectionNo = 0
    fun nextNo(): Int = ++sectionNo

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(
                                text = "ServiDoc Pro",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEn) "Technical documentation" else "Documentación técnica",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (BuildConfig.UPDATE_CHANNEL == "beta") {
                            Spacer(Modifier.width(8.dp))
                            StatusPill(text = "BETA")
                        }
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.toggleLanguage() },
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(Icons.Outlined.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isEn) "EN" else "ES", fontWeight = FontWeight.Bold)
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
                                if (isEn) "Switch to light mode" else "Cambiar a modo claro"
                            } else {
                                if (isEn) "Switch to dark mode" else "Cambiar a modo oscuro"
                            }
                        )
                    }
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.SETTINGS) }) {
                        Icon(Icons.Outlined.Settings, contentDescription = if (isEn) "Settings" else "Ajustes")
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
            // ==================== FORMATO: HP / LENOVO / J&J ====================
            BrandSelector(state = state, onSelect = { viewModel.setBrand(it) })

            // ==================== ASISTENTE IA ====================
            AiCard(state = state, viewModel = viewModel)

            // ==================== ACCIONES RÁPIDAS ====================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isJj) {
                    val cidActive = state.docInput.cid.enabled
                    QuickTile(
                        text = if (cidActive) (if (isEn) "CID on" else "CID activo") else "CID",
                        icon = Icons.Outlined.WarningAmber,
                        active = cidActive,
                        activeContainer = MaterialTheme.colorScheme.error,
                        activeContent = MaterialTheme.colorScheme.onError,
                        idleTint = MaterialTheme.colorScheme.error,
                        onClick = { viewModel.toggleCidMode() }
                    )
                }
                val waiting = state.docInput.waitingPart.enabled
                QuickTile(
                    text = if (isEn) "Waiting part" else "Esperando parte",
                    icon = Icons.Outlined.HourglassTop,
                    active = waiting,
                    activeContainer = MaterialTheme.colorScheme.tertiary,
                    activeContent = MaterialTheme.colorScheme.onTertiary,
                    idleTint = MaterialTheme.colorScheme.tertiary,
                    onClick = { showWaitingDialog = true }
                )
                QuickTile(
                    text = if (isEn) "Clear" else "Limpiar",
                    icon = Icons.Outlined.CleaningServices,
                    active = false,
                    activeContainer = MaterialTheme.colorScheme.primary,
                    activeContent = MaterialTheme.colorScheme.onPrimary,
                    idleTint = MaterialTheme.colorScheme.primary,
                    onClick = { showClearDialog = true }
                )
            }

            if (!isJj) {
                Column {
                    FieldLabel(if (isEn) "Copy inspection template" else "Copiar plantilla de inspección")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.copyInspectionToClipboard() },
                            shape = RoundedCornerShape(Ui.ControlRadius),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (isEn) "Laptop" else "Equipo", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { viewModel.copyPrinterInspectionToClipboard() },
                            shape = RoundedCornerShape(Ui.ControlRadius),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (isEn) "Printer" else "Impresora", maxLines = 1)
                        }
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
                    shape = RoundedCornerShape(Ui.CardRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(Ui.FieldGap)) {
                        SectionHeader(
                            title = if (isEn) "CID – Customer Induced Damage" else "CID – Daño inducido por el cliente",
                            subtitle = if (isEn) "Warranty void" else "Anula la garantía",
                            icon = Icons.Outlined.WarningAmber,
                            accent = MaterialTheme.colorScheme.error
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                            label = { Text(if (isEn) "Fault report (from customer)" else "Reporte de falla (del cliente)") },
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
            SectionCard(
                title = if (isEn) "Service details" else "Datos del servicio",
                number = nextNo()
            ) {
                Surface(
                    onClick = {
                        val d = state.docInput.date
                        DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth -> viewModel.setDate(LocalDate.of(year, month + 1, dayOfMonth)) },
                            d.year,
                            d.monthValue - 1,
                            d.dayOfMonth
                        ).show()
                    },
                    shape = RoundedCornerShape(Ui.ControlRadius),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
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
                        Text(
                            if (isEn) "Change" else "Cambiar",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                if (isJj) {
                    JjOrderQuickFields(state = state, viewModel = viewModel)
                } else {
                    FieldLabel(if (isEn) "Repair type" else "Tipo de reparación")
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
                SectionCard(
                    title = if (isEn) "Reported fault & replaced parts" else "Falla y partes cambiadas",
                    number = nextNo()
                ) {
                    FieldLabel(if (isEn) "Category" else "Categoría")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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

                    Spacer(Modifier.height(Ui.FieldGap))

                    ExposedDropdownMenuBox(
                        expanded = faultDropdownExpanded,
                        onExpandedChange = { faultDropdownExpanded = !faultDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = state.docInput.faultTemplate.localizedTitle(lang),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(if (isEn) "Standard fault" else "Falla estándar") },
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
                        Spacer(Modifier.height(16.dp))
                        val selectedComps = state.docInput.selectedComponents
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Outlined.Memory, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isEn) "Replaced components" else "Componentes reemplazados",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            StatusPill(
                                text = selectedComps.size.toString(),
                                container = MaterialTheme.colorScheme.primaryContainer,
                                content = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        if (selectedComps.isEmpty()) {
                            Text(
                                text = if (isEn) "No parts replaced." else "Sin partes reemplazadas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                selectedComps.forEach { comp ->
                                    InputChip(
                                        selected = true,
                                        onClick = { viewModel.toggleComponent(comp) },
                                        label = { Text(comp.localizedShortName(lang)) },
                                        trailingIcon = {
                                            Icon(
                                                Icons.Outlined.Clear,
                                                contentDescription = if (isEn) "Remove" else "Quitar",
                                                modifier = Modifier.size(InputChipDefaults.IconSize)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                        TextButton(
                            onClick = { showAllComponents = !showAllComponents },
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Icon(
                                if (showAllComponents) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (showAllComponents) (if (isEn) "Hide component list" else "Ocultar lista de componentes")
                                else (if (isEn) "Add or change components" else "Agregar o cambiar componentes")
                            )
                        }
                        AnimatedVisibility(visible = showAllComponents) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = componentSearch,
                                    onValueChange = { componentSearch = it },
                                    placeholder = { Text(if (isEn) "Search component…" else "Buscar componente…") },
                                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                                    trailingIcon = if (componentSearch.isNotEmpty()) {
                                        {
                                            IconButton(onClick = { componentSearch = "" }) {
                                                Icon(Icons.Outlined.Clear, contentDescription = if (isEn) "Clear" else "Borrar")
                                            }
                                        }
                                    } else null,
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    filteredComponents.forEach { comp ->
                                        val isSelected = selectedComps.any { it.id == comp.id }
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
                                if (filteredComponents.isEmpty()) {
                                    Text(
                                        text = if (isEn) "No components match the search." else "Ningún componente coincide con la búsqueda.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ==================== ESCALADA CEA (SOLO HP) ====================
            if (brand.includesCea) {
                val cea = state.docInput.cea
                SectionCard(
                    title = if (isEn) "CEA escalation" else "Escalada CEA",
                    subtitle = if (cea.applicable) (if (isEn) "Applicable · HP only" else "Aplicable · solo HP")
                    else (if (isEn) "Not applicable · optional" else "No aplicable · opcional"),
                    number = nextNo(),
                    trailing = {
                        Switch(
                            checked = cea.applicable,
                            onCheckedChange = { enabled -> viewModel.updateCea(cea.copy(applicable = enabled)) }
                        )
                    }
                ) {
                    AnimatedVisibility(visible = cea.applicable) {
                        Column(verticalArrangement = Arrangement.spacedBy(Ui.FieldGap)) {
                            OutlinedTextField(
                                value = cea.detail,
                                onValueChange = { viewModel.updateCea(cea.copy(detail = it)) },
                                label = { Text(if (isEn) "Escalation details" else "Detalle de la escalada") },
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = cea.actionPlan,
                                onValueChange = { viewModel.updateCea(cea.copy(actionPlan = it)) },
                                label = { Text(if (isEn) "Action plan" else "Plan de acción") },
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = cea.resolution,
                                onValueChange = { viewModel.updateCea(cea.copy(resolution = it)) },
                                label = { Text(if (isEn) "CEA resolution" else "Resolución del CEA") },
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = cea.agentName,
                                onValueChange = { viewModel.updateCea(cea.copy(agentName = it)) },
                                label = { Text(if (isEn) "CEA agent full name" else "Nombre y apellido del agente CEA") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    if (!cea.applicable) {
                        Text(
                            text = if (isEn) "Turn it on only if the case was escalated to the CEA."
                            else "Actívala solo si el caso se escaló al Centro de Expertos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ==================== DOCUMENTACIÓN LISTA PARA COPIAR ====================
            DocumentationCard(
                state = state,
                viewModel = viewModel,
                onEdit = { showEditDialog = true }
            )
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

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            icon = { Icon(Icons.Outlined.CleaningServices, contentDescription = null) },
            title = { Text(if (isEn) "Start a new service?" else "¿Empezar un servicio nuevo?") },
            text = {
                Text(
                    if (isEn) "Clears both screens (documentation, PDF order and customer signature) and sets today's date. Your technician signature is kept."
                    else "Borra ambas pantallas (documentación, boleta y firma del cliente) y pone la fecha de hoy. Tu firma de técnico se conserva."
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.resetToTodayAndClearCustom()
                    showClearDialog = false
                }) { Text(if (isEn) "Clear" else "Limpiar") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text(if (isEn) "Cancel" else "Cancelar") }
            }
        )
    }
}

/** Tarjeta de la documentación final: vista previa plegable y acciones (copiar, editar, compartir, boleta). */
@Composable
private fun DocumentationCard(
    state: MainUiState,
    viewModel: ServiDocViewModel,
    onEdit: () -> Unit
) {
    val isEn = state.language == AppLanguage.EN
    val brand = state.brand
    var expanded by remember { mutableStateOf(false) }
    val lineCount = remember(state.displayedText) { state.displayedText.lines().size }
    val collapsible = lineCount > 14

    SectionCard(
        title = if (isEn) "Documentation ready to copy" else "Documentación lista para copiar",
        icon = Icons.Outlined.Description,
        trailing = if (state.isManuallyEdited) {
            { StatusPill(text = if (isEn) "Edited" else "Editada", icon = Icons.Outlined.Edit) }
        } else null
    ) {
        BrandSegmented(state = state, onSelect = { viewModel.setBrand(it) })
        Spacer(Modifier.height(Ui.FieldGap))

        if (state.isManuallyEdited) {
            InfoBanner(
                text = if (isEn) "Manual edit active: form changes won't apply until you restore."
                else "Edición manual activa: los cambios del formulario no se aplican hasta restaurar.",
                icon = Icons.Outlined.Edit,
                container = MaterialTheme.colorScheme.tertiaryContainer,
                content = MaterialTheme.colorScheme.onTertiaryContainer,
                action = {
                    TextButton(onClick = { viewModel.restoreAutomaticDocumentation() }) {
                        Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isEn) "Restore" else "Restaurar")
                    }
                }
            )
            Spacer(Modifier.height(Ui.FieldGap))
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = RoundedCornerShape(Ui.ControlRadius),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.animateContentSize()) {
                SelectionContainer {
                    Text(
                        text = state.displayedText,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 21.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = if (collapsible && !expanded) 14 else Int.MAX_VALUE,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = if (collapsible) 0.dp else 12.dp)
                    )
                }
                if (collapsible) {
                    TextButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (expanded) (if (isEn) "Show less" else "Ver menos")
                            else (if (isEn) "Show all ($lineCount lines)" else "Ver todo ($lineCount líneas)")
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = { viewModel.copyDocumentationToClipboard() },
            modifier = Modifier
                .fillMaxWidth()
                .height(Ui.PrimaryButtonHeight),
            shape = RoundedCornerShape(Ui.ControlRadius)
        ) {
            Icon(Icons.Outlined.ContentCopy, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (isEn) "Copy documentation" else "Copiar documentación",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(
                onClick = onEdit,
                modifier = Modifier
                    .weight(1f)
                    .height(Ui.ButtonHeight),
                shape = RoundedCornerShape(Ui.ControlRadius)
            ) {
                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isEn) "Edit" else "Editar", fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
            OutlinedButton(
                onClick = { viewModel.shareDocumentationText() },
                modifier = Modifier
                    .weight(1f)
                    .height(Ui.ButtonHeight),
                shape = RoundedCornerShape(Ui.ControlRadius)
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isEn) "Share" else "Compartir", fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
        }

        Spacer(Modifier.height(8.dp))

        FilledTonalButton(
            onClick = { viewModel.navigateTo(AppScreen.BOLETA_SIGNATURE) },
            modifier = Modifier
                .fillMaxWidth()
                .height(Ui.PrimaryButtonHeight),
            shape = RoundedCornerShape(Ui.ControlRadius),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (isEn) "PDF service order & signature" else "Boleta PDF y firma",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
        }

        TextButton(
            onClick = { viewModel.copyBlankDocumentationToClipboard() },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (isEn) "Copy blank template (${brand.displayName})" else "Copiar plantilla limpia (${brand.displayName})",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Botón de acción rápida tipo mosaico: icono arriba, texto abajo. */
@Composable
private fun RowScope.QuickTile(
    text: String,
    icon: ImageVector,
    active: Boolean,
    activeContainer: Color,
    activeContent: Color,
    idleTint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (active) activeContainer else MaterialTheme.colorScheme.surface,
        border = if (active) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .heightIn(min = 76.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (active) activeContent else idleTint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (active) activeContent else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 16.sp
            )
        }
    }
}

/** Selector principal de formato con descripción del tipo de trabajo. */
@Composable
fun BrandSelector(state: MainUiState, onSelect: (EquipmentBrand) -> Unit) {
    val isEn = state.language == AppLanguage.EN
    Card(
        shape = RoundedCornerShape(Ui.CardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = if (isEn) "Format" else "Formato",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(8.dp))
            BrandSegmented(state = state, onSelect = onSelect)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (state.brand == EquipmentBrand.JJ) Icons.Outlined.SupportAgent else Icons.Outlined.Build,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when (state.brand) {
                        EquipmentBrand.HP -> if (isEn) "Technical support · includes CEA escalation" else "Soporte técnico · incluye escalada CEA"
                        EquipmentBrand.LENOVO -> if (isEn) "Technical support · no CEA escalation" else "Soporte técnico · sin escalada CEA"
                        EquipmentBrand.JJ -> if (isEn) "Remote hands · HCL J&J LATAM order" else "Manos remotas · boleta HCL J&J LATAM"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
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
                shape = SegmentedButtonDefaults.itemShape(idx, EquipmentBrand.entries.size),
                colors = SegmentedButtonDefaults.colors(inactiveContainerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(b.displayName, fontWeight = FontWeight.Bold, maxLines = 1)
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
        shape = RoundedCornerShape(Ui.CardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(Ui.FieldGap)) {
            SectionHeader(
                title = if (isEn) "AI assistant" else "Asistente IA",
                subtitle = if (isJj) {
                    if (isEn) "Tell it what you did on site: it writes Diagnostic, Actions, Solution, Result and Notes."
                    else "Cuéntale lo que hiciste en sitio: redacta Diagnóstico, Acciones, Solución, Resultado y Notas."
                } else {
                    if (isEn) "Tell it the fault, what you found and what you did: it writes the documentation and the PDF."
                    else "Cuéntale la falla, qué encontraste y qué hiciste: redacta la documentación y la boleta PDF."
                },
                icon = Icons.Outlined.AutoAwesome,
                accent = MaterialTheme.colorScheme.secondary
            )
            OutlinedTextField(
                value = state.aiNotes,
                onValueChange = { viewModel.updateAiNotes(it) },
                placeholder = { Text(if (isEn) "What was wrong and what did you do?" else "¿Qué falla tenía y qué hiciste?") },
                minLines = 3,
                maxLines = 8,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                trailingIcon = if (state.aiNotes.isNotEmpty()) {
                    {
                        IconButton(onClick = { viewModel.updateAiNotes("") }) {
                            Icon(Icons.Outlined.Clear, contentDescription = if (isEn) "Clear" else "Borrar")
                        }
                    }
                } else null,
                shape = RoundedCornerShape(Ui.ControlRadius),
                modifier = Modifier.fillMaxWidth()
            )
            if (state.aiNotes.isBlank()) {
                Text(
                    text = if (isEn) "Examples (tap to use):" else "Ejemplos (toca para usar):",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    examples.forEach { sample ->
                        AssistChip(
                            onClick = { viewModel.updateAiNotes(sample) },
                            label = {
                                Text(
                                    sample,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.width(210.dp)
                                )
                            }
                        )
                    }
                }
            }
            Button(
                onClick = { viewModel.runAiAssistant(state.aiNotes) },
                enabled = !state.isAiLoading && (state.aiNotes.isNotBlank() || isJj),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Ui.ButtonHeight),
                shape = RoundedCornerShape(Ui.ControlRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                if (state.isAiLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onSecondary)
                    Spacer(Modifier.width(10.dp))
                    Text(if (isEn) "Writing…" else "Redactando…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEn) "Write with AI" else "Redactar con IA", fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            state.lastAiSuggestion?.let { suggestion ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(Ui.ControlRadius),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(start = 12.dp, top = 10.dp, end = 4.dp, bottom = 2.dp)) {
                        Text(
                            suggestion.sourceLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        if (suggestion.explanation.isNotBlank()) {
                            Text(
                                suggestion.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp, end = 8.dp)
                            )
                        }
                        TextButton(
                            onClick = { viewModel.rewriteWithAiAgain() },
                            enabled = !state.isAiLoading,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEn) "Write another version" else "Redactar otra versión", maxLines = 1)
                        }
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
        shape = RoundedCornerShape(Ui.CardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeader(
                title = if (isEn) "Waiting for part" else "Esperando parte",
                subtitle = if (isEn) "Repair incomplete" else "Reparación incompleta",
                icon = Icons.Outlined.HourglassTop,
                accent = MaterialTheme.colorScheme.tertiary
            )
            SummaryLine(if (isEn) "Required part" else "Parte requerida", wp.requiredPartLabel.ifBlank { "-" })
            SummaryLine(
                if (isEn) "On this visit" else "En esta visita",
                if (wp.somethingChanged) (if (isEn) "Replaced: " else "Se cambió: ") + wp.changedDetail.ifBlank { "-" }
                else if (isEn) "Nothing was replaced" else "No se cambió nada"
            )
            SummaryLine(
                if (isEn) "Carried parts" else "Partes que llevas",
                wp.carriedParts.label(lang) + if (wp.carriedPartsDetail.isNotBlank()) " (${wp.carriedPartsDetail})" else ""
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 2.dp)) {
                FilledTonalButton(onClick = onEdit, shape = RoundedCornerShape(Ui.ControlRadius)) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isEn) "Edit" else "Editar")
                }
                OutlinedButton(onClick = onRemove, shape = RoundedCornerShape(Ui.ControlRadius)) {
                    Icon(Icons.Outlined.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isEn) "Remove" else "Quitar")
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.75f))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
    }
}

/** Campos rápidos de la orden J&J en la pantalla principal (el resto está en la boleta). */
@Composable
private fun JjOrderQuickFields(state: MainUiState, viewModel: ServiDocViewModel) {
    val isEn = state.language == AppLanguage.EN
    val jj = state.boleta.jj
    var pasted by remember(jj.reportedIssue) { mutableStateOf(jj.reportedIssue) }
    Column(verticalArrangement = Arrangement.spacedBy(Ui.FieldGap)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = jj.wo,
                onValueChange = { v -> viewModel.updateJj { it.copy(wo = v, cso = if (it.cso.isBlank() || it.cso == it.wo) v else it.cso) } },
                label = { Text("WO") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = jj.cso,
                onValueChange = { v -> viewModel.updateJj { it.copy(cso = v) } },
                label = { Text("CSO") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = jj.startService,
                onValueChange = { v -> viewModel.updateJj { it.copy(startService = v) } },
                label = { Text(if (isEn) "Start time" else "Hora inicio") },
                placeholder = { Text("09:00") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = jj.endService,
                onValueChange = { v -> viewModel.updateJj { it.copy(endService = v) } },
                label = { Text(if (isEn) "End time" else "Hora fin") },
                placeholder = { Text("11:00") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = pasted,
            onValueChange = { pasted = it },
            label = { Text(if (isEn) "Order text (Reported issue)" else "Texto de la orden (Reported issue)") },
            placeholder = { Text(if (isEn) "Paste the full order here" else "Pega aquí la orden completa") },
            minLines = 3,
            maxLines = 8,
            modifier = Modifier.fillMaxWidth()
        )
        FilledTonalButton(
            onClick = { viewModel.applyJjTicket(pasted) },
            enabled = pasted.isNotBlank(),
            shape = RoundedCornerShape(Ui.ControlRadius),
            modifier = Modifier
                .fillMaxWidth()
                .height(Ui.ButtonHeight)
        ) {
            Icon(Icons.Outlined.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (isEn) "Read order" else "Leer orden", fontWeight = FontWeight.SemiBold)
        }
        Text(
            text = if (isEn) "Fills RITM, TASK, contact, email, phone and address."
            else "Llena RITM, TASK, contacto, email, teléfono y dirección.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (jj.contactPerson.isNotBlank()) {
            InfoBanner(
                text = listOf(jj.contactPerson, jj.phone, jj.email).filter { it.isNotBlank() }.joinToString(" · "),
                icon = Icons.Outlined.SupportAgent,
                container = MaterialTheme.colorScheme.secondaryContainer,
                content = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}
