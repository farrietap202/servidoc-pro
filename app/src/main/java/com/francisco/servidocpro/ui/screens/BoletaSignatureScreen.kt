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
import com.francisco.servidocpro.data.model.BoletaPartRow
import com.francisco.servidocpro.data.model.EquipmentBrand
import com.francisco.servidocpro.data.model.PartReturnStatus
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
                title = { Text("Boleta PDF y Firma Cliente", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.HOME) }) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Volver")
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
            // ==================== MARCA (LOGO DERECHO DEL PDF) ====================
            SectionCard(title = "Marca del Equipo (Logo en Boleta PDF)") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    EquipmentBrand.entries.forEachIndexed { idx, brand ->
                        SegmentedButton(
                            selected = b.brand == brand,
                            onClick = { viewModel.setBrand(brand) },
                            shape = SegmentedButtonDefaults.itemShape(idx, EquipmentBrand.entries.size)
                        ) {
                            Text(brand.displayName, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // ==================== DATOS DE ORDEN Y EQUIPO ====================
            SectionCard(title = "Datos de la Boleta NETSER") {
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
                        label = { Text("Producto") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = b.modelName,
                    onValueChange = { v -> viewModel.updateBoleta { it.copy(modelName = v) } },
                    label = { Text("Modelo del equipo (ej. HP EliteBook 840 G8)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = b.companyAndContact,
                    onValueChange = { v -> viewModel.updateBoleta { it.copy(companyAndContact = v) } },
                    label = { Text("Empresa / Persona de Contacto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = b.startTime,
                        onValueChange = { v -> viewModel.updateBoleta { it.copy(startTime = v) } },
                        label = { Text("Hora Inicio") },
                        placeholder = { Text("09:00") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = b.endTime,
                        onValueChange = { v -> viewModel.updateBoleta { it.copy(endTime = v) } },
                        label = { Text("Hora Fin") },
                        placeholder = { Text("10:00") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = b.visitNumber,
                        onValueChange = { v -> viewModel.updateBoleta { it.copy(visitNumber = v) } },
                        label = { Text("Visita") },
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                }
            }

            // ==================== CARGADOR ORIGINAL Y CT ====================
            SectionCard(title = "Cargador Original Disponible") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = b.originalChargerAvailable == true,
                        onClick = { viewModel.updateBoleta { it.copy(originalChargerAvailable = true) } },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) {
                        Text("Sí (Disponible)", fontWeight = FontWeight.Medium)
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
                            label = { Text("CT / Serial del Cargador") },
                            placeholder = { Text("Ingresa el CT manualmente...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // ==================== REVISIÓN FÍSICA ====================
            SectionCard(title = "Revisión Física del Equipo") {
                val phys = b.physicalReview
                PhysicalCheckRow(
                    label = "Rayas",
                    checked = phys.rayas,
                    note = phys.rayasNote,
                    onCheckedChange = { c ->
                        viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(rayas = c)) }
                    },
                    onNoteChange = { n ->
                        viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(rayasNote = n)) }
                    }
                )
                PhysicalCheckRow(
                    label = "Golpes",
                    checked = phys.golpes,
                    note = phys.golpesNote,
                    onCheckedChange = { c ->
                        viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(golpes = c)) }
                    },
                    onNoteChange = { n ->
                        viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(golpesNote = n)) }
                    }
                )
                PhysicalCheckRow(
                    label = "Suciedad",
                    checked = phys.suciedad,
                    note = phys.suciedadNote,
                    onCheckedChange = { c ->
                        viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(suciedad = c)) }
                    },
                    onNoteChange = { n ->
                        viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(suciedadNote = n)) }
                    }
                )
                PhysicalCheckRow(
                    label = "Flojo / Roto",
                    checked = phys.flojoRoto,
                    note = phys.flojoRotoNote,
                    onCheckedChange = { c ->
                        viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(flojoRoto = c)) }
                    },
                    onNoteChange = { n ->
                        viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(flojoRotoNote = n)) }
                    }
                )
                PhysicalCheckRow(
                    label = "Desgaste",
                    checked = phys.desgaste,
                    note = phys.desgasteNote,
                    onCheckedChange = { c ->
                        viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(desgaste = c)) }
                    },
                    onNoteChange = { n ->
                        viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(desgasteNote = n)) }
                    }
                )
                PhysicalCheckRow(
                    label = "Otros",
                    checked = phys.otros,
                    note = phys.otrosNote,
                    onCheckedChange = { c ->
                        viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(otros = c)) }
                    },
                    onNoteChange = { n ->
                        viewModel.updateBoleta { it.copy(physicalReview = it.physicalReview.copy(otrosNote = n)) }
                    }
                )
            }

            // ==================== PARTES (N° DE PARTE OPCIONAL) ====================
            SectionCard(title = "Partes en Boleta (${b.parts.size})") {
                if (b.parts.isEmpty()) {
                    Text(
                        text = "Sin componentes físicos seleccionados.",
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
                                    label = { Text("N° de Parte") },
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
                                    label = { Text("Descripción") },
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
                                        label = { Text(st.label) }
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
                    Text("+ Agregar otra fila de parte")
                }
            }

            // ==================== RESULTADO Y REVISIÓN ====================
            SectionCard(title = "Resultado del Servicio") {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = b.outcome == RepairOutcome.COMPLETA,
                        onClick = { viewModel.updateBoleta { it.copy(outcome = RepairOutcome.COMPLETA) } },
                        label = { Text("Reparación Completa") }
                    )
                    FilterChip(
                        selected = b.outcome == RepairOutcome.INCOMPLETA,
                        onClick = { viewModel.updateBoleta { it.copy(outcome = RepairOutcome.INCOMPLETA) } },
                        label = { Text("Incompleta") }
                    )
                    FilterChip(
                        selected = b.outcome == RepairOutcome.CANCELADO,
                        onClick = { viewModel.updateBoleta { it.copy(outcome = RepairOutcome.CANCELADO) } },
                        label = { Text("Cancelado") }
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
                    Text("Documentado en Gitlab", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // ==================== FIRMA TÁCTIL DEL CLIENTE ====================
            SectionCard(title = "Firma del Cliente y Calificación") {
                OutlinedTextField(
                    value = b.clientFullName,
                    onValueChange = { v -> viewModel.updateBoleta { it.copy(clientFullName = v) } },
                    label = { Text("Nombre y Apellido del Cliente") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Calificación del servicio (1 al 10): ${b.satisfactionRating}",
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
                        text = "Firma en pantalla táctil",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedButton(onClick = { viewModel.clearSignature() }) {
                        Icon(Icons.Outlined.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Limpiar")
                    }
                }

                Spacer(Modifier.height(6.dp))

                SignaturePad(
                    strokes = b.signatureStrokes,
                    onStrokeComplete = { stroke, w, h ->
                        viewModel.addSignatureStroke(stroke, w, h)
                    }
                )
            }

            // ==================== GENERAR / DESCARGAR / COMPARTIR PDF ====================
            Button(
                onClick = { viewModel.generateAndSavePdf() },
                enabled = !state.isGeneratingPdf,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (state.isGeneratingPdf) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Generar y Descargar Boleta PDF",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            FilledTonalButton(
                onClick = { viewModel.generateAndSharePdf() },
                enabled = !state.isGeneratingPdf,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Compartir PDF",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            state.lastGeneratedPdf?.let { pdf ->
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "PDF listo: ${pdf.fileName}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = { viewModel.openLastPdf() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Abrir PDF")
                            }
                            OutlinedButton(
                                onClick = { viewModel.shareLastPdf() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Compartir")
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PhysicalCheckRow(
    label: String,
    checked: Boolean,
    note: String,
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
                placeholder = { Text("Detalle (opcional)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SignaturePad(
    strokes: List<SignatureStroke>,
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

                // Línea guía de firma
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
                    text = "Firme aquí con el dedo",
                    color = Color(0xFF94A3B8),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}
