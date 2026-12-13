package com.francisco.servidocpro.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
                    Text(
                        if (isEn) "PDF Service Order & Signature" else "Boleta PDF y Firma Cliente",
                        fontWeight = FontWeight.Bold
                    )
                },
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
            SectionCard(title = if (isEn) "Device Brand / Order Format" else "Marca del Equipo / Formato de Boleta") {
                BrandSegmented(state = state, onSelect = { viewModel.setBrand(it) })
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isEn) "The PDF uses the same text as \"Documentation Ready to Copy\" (including your manual edits)."
                    else "La boleta PDF usa el mismo texto de \"Documentación Lista para Copiar\" (incluida tu edición manual).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Descarga rápida (en blanco / solo firma sin tener que bajar)
            PdfActionsCard(state = state, viewModel = viewModel)

            if (b.brand == EquipmentBrand.JJ) {
                JjBoletaForm(state = state, viewModel = viewModel)
            } else {
                HpLenovoBoletaForm(state = state, viewModel = viewModel)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HpLenovoBoletaForm(state: MainUiState, viewModel: ServiDocViewModel) {
    val lang = state.language
    val isEn = lang == AppLanguage.EN
    val b = state.boleta

    SectionCard(title = if (isEn) "NETSER Service Order Data" else "Datos de la Boleta NETSER") {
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
            label = {
                Text(if (isEn) "Device Model (e.g. HP EliteBook 840 G8)" else "Modelo del equipo (ej. HP EliteBook 840 G8)")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = b.companyAndContact,
            onValueChange = { v -> viewModel.updateBoleta { it.copy(companyAndContact = v) } },
            label = { Text(if (isEn) "Company / Contact Person" else "Empresa / Persona de Contacto") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = b.startTime,
                onValueChange = { v -> viewModel.updateBoleta { it.copy(startTime = v) } },
                label = { Text(if (isEn) "Start Time" else "Hora Inicio") },
                placeholder = { Text("09:00") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = b.endTime,
                onValueChange = { v -> viewModel.updateBoleta { it.copy(endTime = v) } },
                label = { Text(if (isEn) "End Time" else "Hora Fin") },
                placeholder = { Text("10:00") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = b.visitNumber,
                onValueChange = { v -> viewModel.updateBoleta { it.copy(visitNumber = v) } },
                label = { Text(if (isEn) "Visit" else "Visita") },
                singleLine = true,
                modifier = Modifier.weight(0.7f)
            )
        }
    }

    // ==================== CARGADOR ORIGINAL Y CT ====================
    SectionCard(title = if (isEn) "Original Charger Available" else "Cargador Original Disponible") {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = b.originalChargerAvailable == true,
                onClick = { viewModel.updateBoleta { it.copy(originalChargerAvailable = true) } },
                shape = SegmentedButtonDefaults.itemShape(0, 2)
            ) {
                Text(if (isEn) "Yes (Available)" else "Sí (Disponible)", fontWeight = FontWeight.Medium)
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
                    label = { Text(if (isEn) "Charger CT / Serial" else "CT / Serial del Cargador") },
                    placeholder = { Text(if (isEn) "Enter CT manually..." else "Ingresa el CT manualmente...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // ==================== REVISIÓN FÍSICA ====================
    SectionCard(title = if (isEn) "Physical Inspection" else "Revisión Física del Equipo") {
        val phys = b.physicalReview
        val detailHint = if (isEn) "Details (optional)" else "Detalle (opcional)"
        PhysicalCheckRow(
            label = if (isEn) "Scratches" else "Rayas",
            checked = phys.rayas,
            note = phys.rayasNote,
            placeholder = detailHint,
            onCheckedChange = { c -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(rayas = c)) } },
            onNoteChange = { n -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(rayasNote = n)) } }
        )
        PhysicalCheckRow(
            label = if (isEn) "Dents" else "Golpes",
            checked = phys.golpes,
            note = phys.golpesNote,
            placeholder = detailHint,
            onCheckedChange = { c -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(golpes = c)) } },
            onNoteChange = { n -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(golpesNote = n)) } }
        )
        PhysicalCheckRow(
            label = if (isEn) "Dirt" else "Suciedad",
            checked = phys.suciedad,
            note = phys.suciedadNote,
            placeholder = detailHint,
            onCheckedChange = { c -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(suciedad = c)) } },
            onNoteChange = { n -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(suciedadNote = n)) } }
        )
        PhysicalCheckRow(
            label = if (isEn) "Loose/Broken" else "Flojo / Roto",
            checked = phys.flojoRoto,
            note = phys.flojoRotoNote,
            placeholder = detailHint,
            onCheckedChange = { c -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(flojoRoto = c)) } },
            onNoteChange = { n -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(flojoRotoNote = n)) } }
        )
        PhysicalCheckRow(
            label = if (isEn) "Wear" else "Desgaste",
            checked = phys.desgaste,
            note = phys.desgasteNote,
            placeholder = detailHint,
            onCheckedChange = { c -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(desgaste = c)) } },
            onNoteChange = { n -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(desgasteNote = n)) } }
        )
        PhysicalCheckRow(
            label = if (isEn) "Other" else "Otros",
            checked = phys.otros,
            note = phys.otrosNote,
            placeholder = detailHint,
            onCheckedChange = { c -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(otros = c)) } },
            onNoteChange = { n -> viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(otrosNote = n)) } }
        )
    }

    // ==================== PARTES ====================
    SectionCard(title = if (isEn) "Parts on Service Order (${b.parts.size})" else "Partes en Boleta (${b.parts.size})") {
        if (b.parts.isEmpty()) {
            Text(
                text = if (isEn) "No physical parts selected." else "Sin componentes físicos seleccionados.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            b.parts.forEachIndexed { idx, part ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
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
        OutlinedButton(
            onClick = {
                viewModel.updateBoleta { cur ->
                    cur.copy(parts = cur.parts + BoletaPartRow("", "", PartReturnStatus.CONSUMIDA))
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isEn) "+ Add another part row" else "+ Agregar otra fila de parte")
        }
    }

    // ==================== RESULTADO ====================
    SectionCard(title = if (isEn) "Service Result" else "Resultado del Servicio") {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = b.outcome == RepairOutcome.COMPLETA,
                onClick = { viewModel.updateBoleta { it.copy(outcome = RepairOutcome.COMPLETA) } },
                label = { Text(if (isEn) "Repair Completed" else "Reparación Completa") }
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
        Spacer(Modifier.height(6.dp))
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
    SectionCard(title = if (isEn) "Client Signature & Rating" else "Firma del Cliente y Calificación") {
        OutlinedTextField(
            value = b.clientFullName,
            onValueChange = { v -> viewModel.updateBoleta { it.copy(clientFullName = v) } },
            label = { Text(if (isEn) "Client Full Name" else "Nombre y Apellido del Cliente") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = if (isEn) "Service rating (1 to 10): ${b.satisfactionRating}"
            else "Calificación del servicio (1 al 10): ${b.satisfactionRating}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (1..10).forEach { score ->
                FilterChip(
                    selected = b.satisfactionRating == score,
                    onClick = { viewModel.updateBoleta { it.copy(satisfactionRating = score) } },
                    label = { Text(score.toString(), fontWeight = FontWeight.Bold) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isEn) "Touchscreen signature" else "Firma en pantalla táctil",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedButton(onClick = { viewModel.clearSignature() }) {
                Icon(Icons.Outlined.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isEn) "Clear" else "Limpiar")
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

    SectionCard(title = if (isEn) "PDF Options" else "Opciones del PDF") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (isEn) "Add page 2 with the full documentation" else "Agregar hoja 2 con la documentación completa",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = b.includeFullDocumentationPage,
                onCheckedChange = { c -> viewModel.updateBoleta { it.copy(includeFullDocumentationPage = c) } }
            )
        }
    }

    // ==================== GENERAR / DESCARGAR / COMPARTIR PDF ====================
    PdfActionsCard(state = state, viewModel = viewModel)
}

@Composable
private fun PhysicalCheckRow(
    label: String,
    checked: Boolean,
    note: String,
    placeholder: String,
    onCheckedChange: (Boolean) -> Unit,
    onNoteChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(checked = checked, onCheckedChange = onCheckedChange)
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.width(98.dp)
            )
            OutlinedTextField(
                value = note,
                onValueChange = onNoteChange,
                placeholder = { Text(placeholder) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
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

/** Selector Llena / En blanco / Solo firma + Descargar y Compartir. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PdfActionsCard(state: MainUiState, viewModel: ServiDocViewModel) {
    val lang = state.language
    val isEn = lang == AppLanguage.EN
    SectionCard(title = if (isEn) "PDF Service Order (${state.brand.displayName})" else "Boleta PDF (${state.brand.displayName})") {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            PdfMode.entries.forEachIndexed { idx, mode ->
                SegmentedButton(
                    selected = state.pdfMode == mode,
                    onClick = { viewModel.setPdfMode(mode) },
                    shape = SegmentedButtonDefaults.itemShape(idx, PdfMode.entries.size)
                ) {
                    Text(mode.label(lang), maxLines = 1)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = when (state.pdfMode) {
                PdfMode.FILLED -> if (isEn) "With all the information entered and the signatures." else "Con toda la información colocada y las firmas."
                PdfMode.BLANK -> if (isEn) "Empty form, no data." else "Boleta vacía, sin datos."
                PdfMode.SIGNATURE_ONLY -> if (isEn) "Empty form with only the signature(s)." else "Boleta vacía solo con la(s) firma(s)."
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.generatePdf(share = false) },
                enabled = !state.isGeneratingPdf,
                modifier = Modifier
                    .weight(1.2f)
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (state.isGeneratingPdf) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Outlined.Download, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (isEn) "Download" else "Descargar", fontWeight = FontWeight.Bold)
                }
            }
            FilledTonalButton(
                onClick = { viewModel.generatePdf(share = true) },
                enabled = !state.isGeneratingPdf,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (isEn) "Share" else "Compartir", fontWeight = FontWeight.SemiBold)
            }
        }
        state.lastGeneratedPdf?.let { pdf ->
            Spacer(Modifier.height(10.dp))
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isEn) "PDF ready: ${pdf.fileName}" else "PDF listo: ${pdf.fileName}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { viewModel.openLastPdf() }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEn) "Open" else "Abrir")
                        }
                        OutlinedButton(onClick = { viewModel.shareLastPdf() }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEn) "Share" else "Compartir")
                        }
                    }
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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JjBoletaForm(state: MainUiState, viewModel: ServiDocViewModel) {
    val lang = state.language
    val isEn = lang == AppLanguage.EN
    val b = state.boleta
    val jj = b.jj
    var showEquipment by remember { mutableStateOf(jj.sku.isNotBlank() || jj.serialNumber.isNotBlank()) }

    SectionCard(title = if (isEn) "Header" else "Encabezado") {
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
        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            CheckRow("ITW", jj.itw, { c -> viewModel.updateJj { it.copy(itw = c) } })
            CheckRow("Premium", jj.premium, { c -> viewModel.updateJj { it.copy(premium = c) } })
            CheckRow("Repeat Repair", jj.repeatRepair, { c -> viewModel.updateJj { it.copy(repeatRepair = c) } })
        }
    }

    SectionCard(title = "1.- Customer Information") {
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

    SectionCard(title = "2.- Equipment Receiving Status / Reported issue") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = jj.reportedIssue,
                onValueChange = { v -> viewModel.updateJj { it.copy(reportedIssue = v) } },
                label = { Text(if (isEn) "Reported issue (order text)" else "Reported issue (texto de la orden)") },
                minLines = 4,
                maxLines = 10,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = { viewModel.applyJjTicket(jj.reportedIssue) },
                enabled = jj.reportedIssue.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEn) "Read order and fill customer data" else "Leer orden y llenar datos del cliente")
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

    SectionCard(title = "3.- Diagnostic and repair Info") {
        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            CheckRow("Reported Info Confirm", jj.reportedInfoConfirm, { c -> viewModel.updateJj { it.copy(reportedInfoConfirm = c) } })
            CheckRow("Additional Issue", jj.additionalIssue, { c -> viewModel.updateJj { it.copy(additionalIssue = c) } })
            CheckRow("No Trouble Found", jj.noTroubleFound, { c -> viewModel.updateJj { it.copy(noTroubleFound = c) } })
            CheckRow("CID", jj.cid, { c -> viewModel.updateJj { it.copy(cid = c) } })
        }
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (isEn) "Diagnostic, Actions, Solution, Result and Notes are taken from \"Documentation Ready to Copy\". Use \"Edit\" there to change them."
                else "Diagnostic, Actions, Solution, Result y Notes se toman de \"Documentación Lista para Copiar\". Usa \"Editar\" allí para cambiarlos.",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(8.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(if (isEn) "Result" else "Resultado", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        val effective = if (state.docInput.waitingPart.enabled) JjResult.INCOMPLETE_REPAIR else jj.result
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            JjResult.entries.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pair.forEach { r ->
                        FilterChip(
                            selected = effective == r,
                            onClick = { viewModel.updateJj { it.copy(result = r) } },
                            label = { Text(r.labelEn, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    SectionCard(title = if (isEn) "Usage parts" else "Partes (Usage part / code)") {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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

    SectionCard(title = if (isEn) "Service times" else "Horas del servicio") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JjField("Start Service", jj.startService, Modifier.weight(1f)) { v -> viewModel.updateJj { it.copy(startService = v) } }
            JjField("End of Service", jj.endService, Modifier.weight(1f)) { v -> viewModel.updateJj { it.copy(endService = v) } }
        }
    }

    SectionCard(title = "4. Signatures") {
        OutlinedTextField(
            value = b.clientFullName,
            onValueChange = { v -> viewModel.updateBoleta { it.copy(clientFullName = v) } },
            label = { Text(if (isEn) "Customer full name" else "Nombre del cliente") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Customer Signature", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            OutlinedButton(onClick = { viewModel.clearSignature() }) { Text(if (isEn) "Clear" else "Limpiar") }
        }
        SignaturePad(
            strokes = b.signatureStrokes,
            placeholderText = if (isEn) "Customer signs here" else "Firma del cliente aquí",
            onStrokeComplete = { stroke, w, h -> viewModel.addSignatureStroke(stroke, w, h) }
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Technician Signature", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    if (isEn) "Saved for future orders" else "Se guarda para las próximas boletas",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(onClick = { viewModel.clearTechSignature() }) { Text(if (isEn) "Clear" else "Limpiar") }
        }
        SignaturePad(
            strokes = b.techSignatureStrokes,
            placeholderText = if (isEn) "Technician signs here" else "Firma del técnico aquí",
            onStrokeComplete = { stroke, w, h -> viewModel.addTechSignatureStroke(stroke, w, h) }
        )
    }

    PdfActionsCard(state = state, viewModel = viewModel)
}
