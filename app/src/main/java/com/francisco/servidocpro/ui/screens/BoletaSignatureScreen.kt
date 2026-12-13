package com.francisco.servidocpro.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Power
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.BoletaPartRow
import com.francisco.servidocpro.data.model.EquipmentBrand
import com.francisco.servidocpro.data.model.JjResult
import com.francisco.servidocpro.data.model.JjUsagePart
import com.francisco.servidocpro.data.model.JjUsageStatus
import com.francisco.servidocpro.data.model.PartReturnStatus
import com.francisco.servidocpro.data.model.PdfMode
import com.francisco.servidocpro.data.model.RepairOutcome
import com.francisco.servidocpro.data.model.SignatureStroke
import com.francisco.servidocpro.ui.viewmodel.AppScreen
import com.francisco.servidocpro.ui.viewmodel.MainUiState
import com.francisco.servidocpro.ui.viewmodel.ServiDocViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoletaSignatureScreen(
    state: MainUiState,
    viewModel: ServiDocViewModel
) {
    val lang = state.language
    val isEn = lang == AppLanguage.EN
    val snackbarHostState = remember { SnackbarHostState() }
    val b = state.boleta

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            if (isEn) "PDF order & signature" else "Boleta PDF y firma",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEn) "Format: ${state.brand.displayName}" else "Formato: ${state.brand.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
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
        bottomBar = { PdfBottomBar(state = state, viewModel = viewModel) },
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
            Card(
                shape = RoundedCornerShape(Ui.CardRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    BrandSegmented(state = state, onSelect = { viewModel.setBrand(it) })
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isEn) "The PDF uses the same text as \"Documentation ready to copy\", including your edits."
                            else "La boleta usa el mismo texto de \"Documentación lista para copiar\", incluida tu edición.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            LastPdfCard(state = state, viewModel = viewModel)

            if (b.brand == EquipmentBrand.JJ) {
                JjBoletaForm(state = state, viewModel = viewModel)
            } else {
                HpLenovoBoletaForm(state = state, viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun HpLenovoBoletaForm(state: MainUiState, viewModel: ServiDocViewModel) {
    val lang = state.language
    val isEn = lang == AppLanguage.EN
    val b = state.boleta

    SectionCard(
        title = if (isEn) "NETSER order data" else "Datos de la boleta NETSER",
        icon = Icons.Outlined.Badge
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = b.caseId,
                onValueChange = { v -> viewModel.updateBoleta { it.copy(caseId = v) } },
                label = { Text("Case ID") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = b.workOrder,
                onValueChange = { v -> viewModel.updateBoleta { it.copy(workOrder = v) } },
                label = { Text("WO") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = b.serialNumber,
                onValueChange = { v -> viewModel.updateBoleta { it.copy(serialNumber = v) } },
                label = { Text("Serial") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = b.productNumber,
                onValueChange = { v -> viewModel.updateBoleta { it.copy(productNumber = v) } },
                label = { Text(if (isEn) "Product" else "Producto") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = b.modelName,
            onValueChange = { v -> viewModel.updateBoleta { it.copy(modelName = v) } },
            label = { Text(if (isEn) "Device model" else "Modelo del equipo") },
            placeholder = { Text("HP EliteBook 840 G8") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = b.companyAndContact,
            onValueChange = { v -> viewModel.updateBoleta { it.copy(companyAndContact = v) } },
            label = { Text(if (isEn) "Company / contact person" else "Empresa / persona de contacto") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = b.startTime,
                onValueChange = { v -> viewModel.updateBoleta { it.copy(startTime = v) } },
                label = { Text(if (isEn) "Start" else "Inicio") },
                placeholder = { Text("09:00") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = b.endTime,
                onValueChange = { v -> viewModel.updateBoleta { it.copy(endTime = v) } },
                label = { Text(if (isEn) "End" else "Fin") },
                placeholder = { Text("10:00") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = b.visitNumber,
                onValueChange = { v -> viewModel.updateBoleta { it.copy(visitNumber = v) } },
                label = { Text(if (isEn) "Visit" else "Visita") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.8f)
            )
        }
    }

    // ==================== CARGADOR ORIGINAL Y CT ====================
    SectionCard(
        title = if (isEn) "Original charger available?" else "¿Cargador original disponible?",
        icon = Icons.Outlined.Power
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = b.originalChargerAvailable == true,
                onClick = { viewModel.updateBoleta { it.copy(originalChargerAvailable = true) } },
                shape = SegmentedButtonDefaults.itemShape(0, 2)
            ) {
                Text(if (isEn) "Yes" else "Sí", fontWeight = FontWeight.Medium)
            }
            SegmentedButton(
                selected = b.originalChargerAvailable == false,
                onClick = {
                    viewModel.updateBoleta {
                        it.copy(originalChargerAvailable = false, chargerSerial = "")
                    }
                },
                shape = SegmentedButtonDefaults.itemShape(1, 2)
            ) {
                Text("No", fontWeight = FontWeight.Medium)
            }
        }

        AnimatedVisibility(visible = b.originalChargerAvailable == true) {
            Column {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = b.chargerSerial,
                    onValueChange = { v -> viewModel.updateBoleta { it.copy(chargerSerial = v) } },
                    label = { Text(if (isEn) "Charger CT / serial" else "CT / serie del cargador") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // ==================== REVISIÓN FÍSICA ====================
    SectionCard(
        title = if (isEn) "Physical inspection" else "Revisión física del equipo",
        subtitle = if (isEn) "Mark what you see; add a detail if needed" else "Marca lo que observes y agrega detalle si hace falta",
        icon = Icons.Outlined.Visibility
    ) {
        val phys = b.physicalReview
        val items = listOf(
            PhysicalItem(if (isEn) "Scratches" else "Rayas", phys.rayas, phys.rayasNote,
                { c -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(rayas = c)) } },
                { n -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(rayasNote = n)) } }),
            PhysicalItem(if (isEn) "Dents" else "Golpes", phys.golpes, phys.golpesNote,
                { c -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(golpes = c)) } },
                { n -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(golpesNote = n)) } }),
            PhysicalItem(if (isEn) "Dirt" else "Suciedad", phys.suciedad, phys.suciedadNote,
                { c -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(suciedad = c)) } },
                { n -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(suciedadNote = n)) } }),
            PhysicalItem(if (isEn) "Loose / broken" else "Flojo / roto", phys.flojoRoto, phys.flojoRotoNote,
                { c -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(flojoRoto = c)) } },
                { n -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(flojoRotoNote = n)) } }),
            PhysicalItem(if (isEn) "Wear" else "Desgaste", phys.desgaste, phys.desgasteNote,
                { c -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(desgaste = c)) } },
                { n -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(desgasteNote = n)) } }),
            PhysicalItem(if (isEn) "Other" else "Otros", phys.otros, phys.otrosNote,
                { c -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(otros = c)) } },
                { n -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(otrosNote = n)) } })
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEach { item ->
                FilterChip(
                    selected = item.checked,
                    onClick = { item.onChecked(!item.checked) },
                    label = { Text(item.label) },
                    leadingIcon = if (item.checked) {
                        { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null
                )
            }
        }
        items.filter { it.checked || it.note.isNotBlank() }.forEach { item ->
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = item.note,
                onValueChange = item.onNote,
                label = { Text((if (isEn) "Detail: " else "Detalle: ") + item.label.lowercase()) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    // ==================== PARTES ====================
    SectionCard(
        title = if (isEn) "Parts on the order" else "Partes en la boleta",
        icon = Icons.Outlined.Memory,
        trailing = {
            StatusPill(
                text = b.parts.size.toString(),
                container = MaterialTheme.colorScheme.primaryContainer,
                content = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    ) {
        if (b.parts.isEmpty()) {
            Text(
                text = if (isEn) "No physical parts selected." else "Sin componentes físicos seleccionados.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            b.parts.forEachIndexed { idx, part ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(Ui.ControlRadius),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                Column(
                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = (if (isEn) "Part " else "Parte ") + (idx + 1),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            viewModel.updateBoleta { cur ->
                                cur.copy(parts = cur.parts.filterIndexed { i, _ -> i != idx })
                            }
                        }) {
                            Icon(Icons.Outlined.Delete, contentDescription = if (isEn) "Remove part" else "Quitar parte")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(end = 8.dp)) {
                        OutlinedTextField(
                            value = part.partNumber,
                            onValueChange = { pn ->
                                viewModel.updateBoleta { cur ->
                                    val updated = cur.parts.toMutableList()
                                    updated[idx] = part.copy(partNumber = pn)
                                    cur.copy(parts = updated)
                                }
                            },
                            label = { Text(if (isEn) "Part #" else "N° de Parte") },
                            singleLine = true,
                            modifier = Modifier.weight(0.9f)
                        )
                        OutlinedTextField(
                            value = part.description,
                            onValueChange = { desc ->
                                viewModel.updateBoleta { cur ->
                                    val updated = cur.parts.toMutableList()
                                    updated[idx] = part.copy(description = desc)
                                    cur.copy(parts = updated)
                                }
                            },
                            label = { Text(if (isEn) "Description" else "Descripción") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PartReturnStatus.entries.forEach { st ->
                            FilterChip(
                                selected = part.status == st,
                                onClick = {
                                    viewModel.updateBoleta { cur ->
                                        val updated = cur.parts.toMutableList()
                                        updated[idx] = part.copy(status = st)
                                        cur.copy(parts = updated)
                                    }
                                },
                                label = { Text(st.label(lang)) }
                            )
                        }
                    }
                }
                }
            }
        }
        OutlinedButton(
            onClick = {
                viewModel.updateBoleta { cur ->
                    cur.copy(parts = cur.parts + BoletaPartRow("", "", PartReturnStatus.CONSUMIDA))
                }
            },
            shape = RoundedCornerShape(Ui.ControlRadius),
            modifier = Modifier
                .fillMaxWidth()
                .height(Ui.ButtonHeight)
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (isEn) "Add part" else "Agregar parte")
        }
    }

    // ==================== RESULTADO ====================
    SectionCard(
        title = if (isEn) "Service result" else "Resultado del servicio",
        icon = Icons.Outlined.TaskAlt
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = b.outcome == RepairOutcome.COMPLETA,
                onClick = { viewModel.updateBoleta { it.copy(outcome = RepairOutcome.COMPLETA) } },
                label = { Text(if (isEn) "Repair completed" else "Reparación completa") }
            )
            FilterChip(
                selected = b.outcome == RepairOutcome.INCOMPLETA,
                onClick = { viewModel.updateBoleta { it.copy(outcome = RepairOutcome.INCOMPLETA) } },
                label = { Text(if (isEn) "Incomplete" else "Incompleta") }
            )
            FilterChip(
                selected = b.outcome == RepairOutcome.CANCELADO,
                onClick = { viewModel.updateBoleta { it.copy(outcome = RepairOutcome.CANCELADO) } },
                label = { Text(if (isEn) "Cancelled" else "Cancelado") }
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = b.documentedInGitlab,
                onCheckedChange = { checked ->
                    viewModel.updateBoleta { it.copy(documentedInGitlab = checked) }
                }
            )
            Text(
                if (isEn) "Documented in Gitlab" else "Documentado en Gitlab",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }

    // ==================== FIRMA TÁCTIL Y CALIFICACIÓN ====================
    SectionCard(
        title = if (isEn) "Customer signature & rating" else "Firma del cliente y calificación",
        icon = Icons.Outlined.Draw
    ) {
        OutlinedTextField(
            value = b.clientFullName,
            onValueChange = { v -> viewModel.updateBoleta { it.copy(clientFullName = v) } },
            label = { Text(if (isEn) "Customer full name" else "Nombre y apellido del cliente") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (isEn) "Service rating (1–10)" else "Calificación del servicio (1–10)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            StatusPill(
                text = "${b.satisfactionRating}/10",
                container = MaterialTheme.colorScheme.primaryContainer,
                content = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(Modifier.height(8.dp))
        RatingSelector(rating = b.satisfactionRating, onSelect = { score -> viewModel.updateBoleta { it.copy(satisfactionRating = score) } })

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isEn) "Customer signature" else "Firma del cliente",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = { viewModel.clearSignature() }, enabled = b.signatureStrokes.isNotEmpty()) {
                Icon(Icons.Outlined.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isEn) "Clear" else "Borrar")
            }
        }

        Spacer(Modifier.height(6.dp))

        SignaturePad(
            strokes = b.signatureStrokes,
            placeholderText = if (isEn) "Sign here with your finger" else "Firme aquí con el dedo",
            onStrokeComplete = { stroke, w, h ->
                viewModel.addSignatureStroke(stroke, w, h)
            }
        )
    }

    SectionCard(
        title = if (isEn) "PDF options" else "Opciones del PDF",
        icon = Icons.Outlined.Tune
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isEn) "Page 2 with the full documentation" else "Hoja 2 con la documentación completa",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = if (isEn) "Recommended when the text is long" else "Recomendado si el texto es largo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = b.includeFullDocumentationPage,
                onCheckedChange = { c -> viewModel.updateBoleta { it.copy(includeFullDocumentationPage = c) } }
            )
        }
    }
}

private class PhysicalItem(
    val label: String,
    val checked: Boolean,
    val note: String,
    val onChecked: (Boolean) -> Unit,
    val onNote: (String) -> Unit
)

/** Calificación 1–10 en una sola fila, sin desplazamiento horizontal. */
@Composable
private fun RatingSelector(rating: Int, onSelect: (Int) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        (1..10).forEach { score ->
            val selected = score == rating
            Surface(
                onClick = { onSelect(score) },
                shape = RoundedCornerShape(10.dp),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = score.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun SignaturePad(
    strokes: List<SignatureStroke>,
    placeholderText: String,
    onStrokeComplete: (SignatureStroke, Float, Float) -> Unit
) {
    val activePoints = remember { mutableStateListOf<Offset>() }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            activePoints.clear()
                            activePoints.add(offset)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            activePoints.add(change.position)
                        },
                        onDragEnd = {
                            if (activePoints.size >= 2) {
                                val pts = activePoints.map { it.x to it.y }
                                onStrokeComplete(
                                    SignatureStroke(pts),
                                    canvasSize.width.toFloat().coerceAtLeast(1f),
                                    canvasSize.height.toFloat().coerceAtLeast(1f)
                                )
                            }
                            activePoints.clear()
                        },
                        onDragCancel = { activePoints.clear() }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeStyle = Stroke(
                    width = 5f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                val inkColor = Color(0xFF0F2050)

                drawLine(
                    color = Color(0xFFDDE3EC),
                    start = Offset(24f, size.height - 34f),
                    end = Offset(size.width - 24f, size.height - 34f),
                    strokeWidth = 2f
                )

                strokes.forEach { s ->
                    if (s.points.size >= 2) {
                        val path = Path().apply {
                            moveTo(s.points[0].first, s.points[0].second)
                            for (i in 1 until s.points.size) {
                                lineTo(s.points[i].first, s.points[i].second)
                            }
                        }
                        drawPath(path, color = inkColor, style = strokeStyle)
                    }
                }

                if (activePoints.size >= 2) {
                    val path = Path().apply {
                        moveTo(activePoints[0].x, activePoints[0].y)
                        for (i in 1 until activePoints.size) {
                            lineTo(activePoints[i].x, activePoints[i].y)
                        }
                    }
                    drawPath(path, color = inkColor, style = strokeStyle)
                }
            }

            if (strokes.isEmpty() && activePoints.isEmpty()) {
                Text(
                    text = placeholderText,
                    color = Color(0xFF94A3B8),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

/** Barra fija inferior: tipo de boleta (Llena / En blanco / Solo firma) + Descargar y Compartir. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PdfBottomBar(state: MainUiState, viewModel: ServiDocViewModel) {
    val lang = state.language
    val isEn = lang == AppLanguage.EN
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = Ui.ScreenPadding, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                PdfMode.entries.forEachIndexed { idx, mode ->
                    SegmentedButton(
                        selected = state.pdfMode == mode,
                        onClick = { viewModel.setPdfMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(idx, PdfMode.entries.size),
                        icon = {}
                    ) {
                        Text(mode.label(lang), maxLines = 1, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.generatePdf(share = false) },
                    enabled = !state.isGeneratingPdf,
                    modifier = Modifier
                        .weight(1f)
                        .height(Ui.ButtonHeight),
                    shape = RoundedCornerShape(Ui.ControlRadius)
                ) {
                    if (state.isGeneratingPdf) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isEn) "Download" else "Descargar", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
                FilledTonalButton(
                    onClick = { viewModel.generatePdf(share = true) },
                    enabled = !state.isGeneratingPdf,
                    modifier = Modifier
                        .weight(1f)
                        .height(Ui.ButtonHeight),
                    shape = RoundedCornerShape(Ui.ControlRadius)
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEn) "Share" else "Compartir", fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }
    }
}

/** Último PDF generado: abrir o compartir. */
@Composable
private fun LastPdfCard(state: MainUiState, viewModel: ServiDocViewModel) {
    val isEn = state.language == AppLanguage.EN
    val pdf = state.lastGeneratedPdf ?: return
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(Ui.CardRadius),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEn) "PDF ready" else "PDF listo",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = pdf.fileName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.openLastPdf() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(Ui.ControlRadius)
                ) {
                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isEn) "Open" else "Abrir")
                }
                OutlinedButton(
                    onClick = { viewModel.shareLastPdf() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(Ui.ControlRadius)
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isEn) "Share" else "Compartir")
                }
            }
        }
    }
}

@Composable
private fun JjField(label: String, value: String, modifier: Modifier = Modifier, singleLine: Boolean = true, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = singleLine,
        modifier = modifier
    )
}

@Composable
private fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Checkbox(checked = checked, onCheckedChange = onChange)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Formulario de la boleta J&J (Netser – HCL J&J LATAM), en el mismo orden que la boleta. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun JjBoletaForm(state: MainUiState, viewModel: ServiDocViewModel) {
    val lang = state.language
    val isEn = lang == AppLanguage.EN
    val b = state.boleta
    val jj = b.jj
    var showEquipment by remember { mutableStateOf(jj.sku.isNotBlank() || jj.serialNumber.isNotBlank()) }

    SectionCard(title = if (isEn) "Header" else "Encabezado", icon = Icons.Outlined.Badge) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JjField("WO", jj.wo, Modifier.weight(1f)) { v -> viewModel.updateJj { it.copy(wo = v) } }
            JjField("CSO", jj.cso, Modifier.weight(1f)) { v -> viewModel.updateJj { it.copy(cso = v) } }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JjField("Service Type", jj.serviceType, Modifier.weight(1f)) { v -> viewModel.updateJj { it.copy(serviceType = v) } }
            JjField("Req. Type", jj.reqType, Modifier.weight(1f)) { v -> viewModel.updateJj { it.copy(reqType = v) } }
            JjField(if (isEn) "Visit" else "Visita", b.visitNumber, Modifier.weight(0.7f)) { v -> viewModel.updateBoleta { it.copy(visitNumber = v) } }
        }
        FlowRow {
            CheckRow("ITW", jj.itw, { c -> viewModel.updateJj { it.copy(itw = c) } })
            CheckRow("Premium", jj.premium, { c -> viewModel.updateJj { it.copy(premium = c) } })
            CheckRow("Repeat Repair", jj.repeatRepair, { c -> viewModel.updateJj { it.copy(repeatRepair = c) } })
        }
    }

    SectionCard(title = "Customer Information", number = 1) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            JjField("Customer name", jj.customerName, Modifier.fillMaxWidth()) { v -> viewModel.updateJj { it.copy(customerName = v) } }
            JjField("Contact Person", jj.contactPerson, Modifier.fillMaxWidth()) { v -> viewModel.updateJj { it.copy(contactPerson = v) } }
            JjField("Company Name", jj.companyName, Modifier.fillMaxWidth()) { v -> viewModel.updateJj { it.copy(companyName = v) } }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JjField("Phone", jj.phone, Modifier.weight(1f)) { v -> viewModel.updateJj { it.copy(phone = v) } }
                JjField("Email", jj.email, Modifier.weight(1.3f)) { v -> viewModel.updateJj { it.copy(email = v) } }
            }
            JjField("Address", jj.address, Modifier.fillMaxWidth(), singleLine = false) { v -> viewModel.updateJj { it.copy(address = v) } }
        }
    }

    SectionCard(title = "Equipment Receiving Status", subtitle = "Reported issue", number = 2) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = jj.reportedIssue,
                onValueChange = { v -> viewModel.updateJj { it.copy(reportedIssue = v) } },
                label = { Text(if (isEn) "Reported issue (order text)" else "Reported issue (texto de la orden)") },
                minLines = 4,
                maxLines = 10,
                modifier = Modifier.fillMaxWidth()
            )
            FilledTonalButton(
                onClick = { viewModel.applyJjTicket(jj.reportedIssue) },
                enabled = jj.reportedIssue.isNotBlank(),
                shape = RoundedCornerShape(Ui.ControlRadius),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Ui.ButtonHeight)
            ) {
                Icon(Icons.Outlined.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isEn) "Read order and fill customer data" else "Leer orden y llenar datos del cliente", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            JjField("ETA", jj.eta, Modifier.fillMaxWidth()) { v -> viewModel.updateJj { it.copy(eta = v) } }
            CheckRow(
                if (isEn) "Equipment received (SKU / Serial / CT)" else "Se recibe equipo (SKU / Serie / CT)",
                showEquipment,
                { showEquipment = it }
            )
            AnimatedVisibility(visible = showEquipment) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        JjField("SKU", jj.sku, Modifier.weight(1f)) { v -> viewModel.updateJj { it.copy(sku = v) } }
                        JjField("Serial Number", jj.serialNumber, Modifier.weight(1f)) { v -> viewModel.updateJj { it.copy(serialNumber = v) } }
                    }
                    JjField("Description", jj.description, Modifier.fillMaxWidth()) { v -> viewModel.updateJj { it.copy(description = v) } }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        JjField("Reception Date", jj.receptionDate, Modifier.weight(1f)) { v -> viewModel.updateJj { it.copy(receptionDate = v) } }
                        JjField("Reception Via", jj.receptionVia, Modifier.weight(1f)) { v -> viewModel.updateJj { it.copy(receptionVia = v) } }
                    }
                    JjField("CT of the Charger", jj.chargerCt, Modifier.fillMaxWidth()) { v -> viewModel.updateJj { it.copy(chargerCt = v) } }
                }
            }
        }
    }

    SectionCard(title = "Diagnostic and Repair Info", number = 3) {
        FlowRow {
            CheckRow("Reported Info Confirm", jj.reportedInfoConfirm, { c -> viewModel.updateJj { it.copy(reportedInfoConfirm = c) } })
            CheckRow("Additional Issue", jj.additionalIssue, { c -> viewModel.updateJj { it.copy(additionalIssue = c) } })
            CheckRow("No Trouble Found", jj.noTroubleFound, { c -> viewModel.updateJj { it.copy(noTroubleFound = c) } })
            CheckRow("CID", jj.cid, { c -> viewModel.updateJj { it.copy(cid = c) } })
        }
        Spacer(Modifier.height(4.dp))
        InfoBanner(
            text = if (isEn) "Diagnostic, Actions, Solution, Result and Notes come from \"Documentation ready to copy\". Use \"Edit\" there to change them."
            else "Diagnostic, Actions, Solution, Result y Notes salen de \"Documentación lista para copiar\". Usa \"Editar\" allí para cambiarlos.",
            icon = Icons.Outlined.Info
        )
        Spacer(Modifier.height(12.dp))
        FieldLabel("Result")
        val effective = if (state.docInput.waitingPart.enabled) JjResult.INCOMPLETE_REPAIR else jj.result
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JjResult.entries.forEach { r ->
                FilterChip(
                    selected = effective == r,
                    onClick = { viewModel.updateJj { it.copy(result = r) } },
                    label = { Text(r.labelEn) },
                    leadingIcon = if (effective == r) {
                        { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null
                )
            }
        }
        if (state.docInput.waitingPart.enabled) {
            Text(
                text = if (isEn) "\"Waiting for part\" is on: result is Incomplete Repair." else "\"Esperando parte\" está activo: el resultado es Incomplete Repair.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.tertiary
            )
        }
    }

    SectionCard(title = "Usage parts", subtitle = if (isEn) "Part and usage code" else "Parte y código de uso", icon = Icons.Outlined.Memory) {
        val lastUsed = jj.usageParts.indexOfLast { !it.isEmpty }
        val visibleCount = maxOf(3, lastUsed + 2).coerceAtMost(jj.usageParts.size)
        jj.usageParts.take(visibleCount).forEachIndexed { idx, part ->
            Column(modifier = Modifier.padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    JjField("Usage part ${idx + 1}", part.part, Modifier.weight(1.3f)) { v ->
                        viewModel.updateJjUsagePart(idx, part.copy(part = v))
                    }
                    JjField("Usage code", part.code, Modifier.weight(1f)) { v ->
                        viewModel.updateJjUsagePart(idx, part.copy(code = v))
                    }
                }
                if (!part.isEmpty) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        JjUsageStatus.entries.forEach { st ->
                            FilterChip(
                                selected = part.status == st,
                                onClick = { viewModel.updateJjUsagePart(idx, part.copy(status = st)) },
                                label = { Text(st.labelEn) }
                            )
                        }
                    }
                }
            }
        }
    }

    SectionCard(title = if (isEn) "Service times" else "Horas del servicio", icon = Icons.Outlined.Schedule) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JjField("Start Service", jj.startService, Modifier.weight(1f)) { v -> viewModel.updateJj { it.copy(startService = v) } }
            JjField("End of Service", jj.endService, Modifier.weight(1f)) { v -> viewModel.updateJj { it.copy(endService = v) } }
        }
    }

    SectionCard(title = "Signatures", number = 4) {
        OutlinedTextField(
            value = b.clientFullName,
            onValueChange = { v -> viewModel.updateBoleta { it.copy(clientFullName = v) } },
            label = { Text(if (isEn) "Customer full name" else "Nombre del cliente") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Customer Signature", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            TextButton(onClick = { viewModel.clearSignature() }, enabled = b.signatureStrokes.isNotEmpty()) {
                Icon(Icons.Outlined.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isEn) "Clear" else "Borrar")
            }
        }
        SignaturePad(
            strokes = b.signatureStrokes,
            placeholderText = if (isEn) "Customer signs here" else "Firma del cliente aquí",
            onStrokeComplete = { stroke, w, h -> viewModel.addSignatureStroke(stroke, w, h) }
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Technician Signature", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    if (isEn) "Saved for future orders" else "Se guarda para las próximas boletas",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = { viewModel.clearTechSignature() }, enabled = b.techSignatureStrokes.isNotEmpty()) {
                Icon(Icons.Outlined.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isEn) "Clear" else "Borrar")
            }
        }
        SignaturePad(
            strokes = b.techSignatureStrokes,
            placeholderText = if (isEn) "Technician signs here" else "Firma del técnico aquí",
            onStrokeComplete = { stroke, w, h -> viewModel.addTechSignatureStroke(stroke, w, h) }
        )
    }
}
