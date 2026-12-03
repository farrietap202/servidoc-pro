package com.francisco.servidocpro.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.francisco.servidocpro.data.model.AppLanguage

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantDialog(
    language: AppLanguage,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onAnalyze: (String) -> Unit
) {
    val isEn = language == AppLanguage.EN
    var notes by remember { mutableStateOf("") }

    val quickExamples = if (isEn) {
        listOf(
            "No power reported; CID liquid spill found, no part replaced and warranty void",
            "No power reported; CID biological contamination (insects) inside board",
            "Broken display; CID impact/drop damage found",
            "Replaced motherboard and keyboard, internal cleaning, thermal paste, BIOS and drivers update",
            "USB-C port damaged, replaced motherboard"
        )
    } else {
        listOf(
            "No enciende; CID por derrame de líquido, no se cambia parte y se anula garantía",
            "No enciende; CID por contaminación biológica (bichos/insectos) en placa",
            "Pantalla rota; CID por golpe o caída evidente en el equipo",
            "Se cambió placa madre y teclado, limpieza interna, pasta térmica y actualización de BIOS y drivers",
            "Puerto USB-C dañado, reemplacé placa madre"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null) },
        title = {
            Text(if (isEn) "AI Documentation Assistant" else "Asistente IA de Documentación")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isEn) {
                        "Briefly describe the reported issue, CID findings, or extended work performed. The AI will structure it while keeping your exact template format."
                    } else {
                        "Describe brevemente la falla reportada, hallazgos CID o trabajos extensos realizados. La IA lo estructurará manteniendo tu plantilla exacta."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = {
                        Text(if (isEn) "What happened and what was done?" else "¿Qué falla tenía y qué se realizó?")
                    },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = if (isEn) "Quick examples:" else "Ejemplos rápidos:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    quickExamples.forEach { sample ->
                        AssistChip(
                            onClick = { notes = sample },
                            label = { Text(sample, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAnalyze(notes) },
                enabled = !isLoading && notes.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (isEn) "Apply AI" else "Aplicar IA")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEn) "Cancel" else "Cancelar")
            }
        }
    )
}
