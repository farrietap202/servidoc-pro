package com.francisco.servidocpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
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
import androidx.compose.material.icons.outlined.Info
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
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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

    val canSave = part.isNotBlank()
    val save = {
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
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            if (isEn) "Waiting for part" else "Esperando parte",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Outlined.Close, contentDescription = if (isEn) "Close" else "Cerrar")
                        }
                    },
                    actions = {
                        Button(onClick = save, enabled = canSave, modifier = Modifier.padding(end = 8.dp)) {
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoBanner(
                    text = if (isEn) "The repair stays incomplete. This is added to the documentation and the PDF order."
                    else "La reparación queda incompleta. Esto se agrega a la documentación y a la boleta.",
                    icon = Icons.Outlined.HourglassTop,
                    container = MaterialTheme.colorScheme.tertiaryContainer,
                    content = MaterialTheme.colorScheme.onTertiaryContainer
                )

                QuestionTitle(1, if (isEn) "Which part is needed to complete the repair?" else "¿Qué parte se necesita para la reparación?")
                OutlinedTextField(
                    value = part,
                    onValueChange = { part = it },
                    label = { Text(if (isEn) "Required part" else "Parte requerida") },
                    placeholder = { Text(if (isEn) "e.g. keyboard" else "ej. teclado") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    quickParts.forEach { comp ->
                        val name = comp.localizedName(language).lowercase()
                        FilterChip(
                            selected = part.equals(name, ignoreCase = true),
                            onClick = { part = name },
                            label = { Text(comp.localizedShortName(language)) }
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

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                QuestionTitle(2, if (isEn) "Was anything replaced on this visit?" else "¿Se cambió algo en esta visita?")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !changed,
                        onClick = { changed = false },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text(if (isEn) "No" else "No se cambió", maxLines = 1) }
                    SegmentedButton(
                        selected = changed,
                        onClick = { changed = true },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text(if (isEn) "Yes" else "Sí se cambió", maxLines = 1) }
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

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                QuestionTitle(3, if (isEn) "Will the parts you carried be needed for the next visit?" else "¿Las partes que llevas serán necesarias en la siguiente visita?")
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CarriedPartsNextVisit.entries.forEach { option ->
                        val selected = carried == option
                        Surface(
                            onClick = { carried = option },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selected, onClick = { carried = option })
                                Text(option.label(language), style = MaterialTheme.typography.bodyLarge)
                            }
                        }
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

                if (initial.enabled) {
                    OutlinedButton(
                        onClick = onRemove,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isEn) "Remove \"Waiting for part\"" else "Quitar \"Esperando parte\"")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun QuestionTitle(number: Int, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(
            text = "$number.",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.width(22.dp)
        )
        Text(text = text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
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
                    title = {
                        Text(
                            if (isEn) "Edit documentation" else "Editar documentación",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    },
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
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoBanner(
                    text = if (isEn) {
                        "Change anything you want. Keep the \"• Label:\" lines so the PDF picks up each field."
                    } else {
                        "Cambia lo que quieras. Mantén las líneas \"• Etiqueta:\" para que la boleta PDF tome cada campo."
                    },
                    icon = Icons.Outlined.Info
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, lineHeight = 22.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }
}
