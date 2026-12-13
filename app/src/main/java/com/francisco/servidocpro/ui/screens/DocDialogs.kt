package com.francisco.servidocpro.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.francisco.servidocpro.data.catalog.FaultCatalog
import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.CarriedPartsNextVisit
import com.francisco.servidocpro.data.model.WaitingPartState

/**
 * "Esperando parte": pregunta qué parte se necesita, si se cambió algo en la visita y si
 * las partes que lleva el técnico serán o no necesarias en la siguiente visita.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WaitingPartDialog(
    language: AppLanguage,
    initial: WaitingPartState,
    suggestedChanged: String,
    onDismiss: () -> Unit,
    onSave: (WaitingPartState) -> Unit,
    onRemove: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    var part by remember { mutableStateOf(initial.requiredPart) }
    var partNumber by remember { mutableStateOf(initial.requiredPartNumber) }
    var changed by remember { mutableStateOf(initial.somethingChanged) }
    var changedDetail by remember { mutableStateOf(initial.changedDetail.ifBlank { suggestedChanged }) }
    var carried by remember { mutableStateOf(initial.carriedParts) }
    var carriedDetail by remember { mutableStateOf(initial.carriedPartsDetail) }

    val quickParts = listOf("motherboard", "display", "keyboard", "battery", "ssd", "palmrest", "fan", "dc_jack")
        .mapNotNull { FaultCatalog.componentsById[it] }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.HourglassTop, contentDescription = null) },
        title = { Text(if (isEn) "Waiting for part" else "Esperando parte") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    if (isEn) "Which part is needed to complete the repair?" else "¿Qué parte es necesaria para la reparación?",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                OutlinedTextField(
                    value = part,
                    onValueChange = { part = it },
                    label = { Text(if (isEn) "Required part" else "Parte requerida") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    quickParts.forEach { comp ->
                        val name = comp.localizedName(language).lowercase()
                        FilterChip(
                            selected = part.equals(name, ignoreCase = true),
                            onClick = { part = name },
                            label = { Text(comp.localizedShortName(language), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = partNumber,
                    onValueChange = { partNumber = it },
                    label = { Text(if (isEn) "Part number (optional)" else "Número de parte (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    if (isEn) "Was anything replaced on this visit?" else "¿Se cambió algo en esta visita?",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !changed,
                        onClick = { changed = false },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text(if (isEn) "Nothing replaced" else "No se cambió nada") }
                    SegmentedButton(
                        selected = changed,
                        onClick = { changed = true },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text(if (isEn) "Yes, replaced" else "Sí se cambió") }
                }
                if (changed) {
                    OutlinedTextField(
                        value = changedDetail,
                        onValueChange = { changedDetail = it },
                        label = { Text(if (isEn) "What was replaced?" else "¿Qué se cambió?") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    if (isEn) "Will the parts you carried be needed for the next visit?"
                    else "¿Las partes que llevas serán necesarias para la siguiente visita?",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CarriedPartsNextVisit.entries.forEach { option ->
                        FilterChip(
                            selected = carried == option,
                            onClick = { carried = option },
                            label = { Text(option.label(language)) },
                            leadingIcon = if (carried == option) {
                                { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                if (carried != CarriedPartsNextVisit.NONE_CARRIED) {
                    OutlinedTextField(
                        value = carriedDetail,
                        onValueChange = { carriedDetail = it },
                        label = { Text(if (isEn) "Carried parts (optional)" else "Partes que llevas (opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        WaitingPartState(
                            enabled = true,
                            requiredPart = part.trim(),
                            requiredPartNumber = partNumber.trim(),
                            somethingChanged = changed,
                            changedDetail = if (changed) changedDetail.trim() else "",
                            carriedParts = carried,
                            carriedPartsDetail = if (carried == CarriedPartsNextVisit.NONE_CARRIED) "" else carriedDetail.trim()
                        )
                    )
                },
                enabled = part.isNotBlank()
            ) { Text(if (isEn) "Save" else "Guardar") }
        },
        dismissButton = {
            Row {
                if (initial.enabled) {
                    TextButton(onClick = onRemove) { Text(if (isEn) "Remove" else "Quitar") }
                }
                TextButton(onClick = onDismiss) { Text(if (isEn) "Cancel" else "Cancelar") }
            }
        }
    )
}

/** Editor de pantalla completa para cambiar manualmente la documentación lista para copiar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditDocumentationDialog(
    language: AppLanguage,
    initialText: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val isEn = language == AppLanguage.EN
    var text by remember { mutableStateOf(initialText) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(if (isEn) "Edit documentation" else "Editar documentación", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Outlined.Close, contentDescription = if (isEn) "Close" else "Cerrar")
                        }
                    },
                    actions = {
                        Button(onClick = { onSave(text) }, modifier = Modifier.padding(end = 8.dp)) {
                            Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEn) "Save" else "Guardar")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isEn) {
                        "Change anything you want. Keep the \"• Label:\" lines so the PDF picks up each field."
                    } else {
                        "Cambia lo que quieras. Mantén las líneas \"• Etiqueta:\" para que la boleta PDF tome cada campo."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, lineHeight = 18.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }
}
