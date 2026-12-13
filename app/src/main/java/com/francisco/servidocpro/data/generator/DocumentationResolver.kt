package com.francisco.servidocpro.data.generator

import com.francisco.servidocpro.data.model.BoletaData
import com.francisco.servidocpro.data.model.DocumentationInput
import com.francisco.servidocpro.data.model.JjResult
import java.text.Normalizer

/**
 * Campos finales de la documentación, ya sea la generada automáticamente (IA / plantilla)
 * o la que el técnico editó manualmente con el botón "Editar". Son los mismos que se
 * imprimen en la boleta PDF, así el PDF siempre refleja exactamente lo que se copia.
 */
data class ResolvedDocFields(
    val fullText: String,
    val reportTitle: String,
    val faultDetail: String,
    val diagnosis: String,
    val components: List<String>,
    val steps: List<String>,
    val confirmation: String,
    val jjDiagnostic: String,
    val jjActions: List<String>,
    val jjSolution: String,
    val jjResultText: String,
    val jjNotes: String
)

object DocumentationResolver {

    private fun norm(text: String): String =
        Normalizer.normalize(text.lowercase().trim(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")

    /** Campo leído del texto: valor en la misma línea + ítems de lista debajo. */
    private data class ParsedField(val inline: String, val items: List<String>) {
        val text: String
            get() = inline.ifBlank { items.joinToString(" ") }.trim()
        val list: List<String>
            get() = items.ifEmpty { if (inline.isNotBlank()) listOf(inline) else emptyList() }
    }

    private val sectionHeader = Regex("^\\d+\\.-")
    private val listPrefix = Regex("^(?:-|\\d+[.)])\\s*")

    private fun parse(text: String): Map<String, ParsedField> {
        val result = LinkedHashMap<String, Pair<String, MutableList<String>>>()
        var current: String? = null
        for (raw in text.lines()) {
            val t = raw.trim()
            when {
                t.startsWith("•") -> {
                    val body = t.removePrefix("•").trim()
                    val idx = body.indexOf(':')
                    if (idx > 0) {
                        val key = norm(body.substring(0, idx))
                        result[key] = body.substring(idx + 1).trim() to mutableListOf()
                        current = key
                    } else {
                        current = null
                    }
                }
                sectionHeader.containsMatchIn(t) -> current = null
                t.isEmpty() -> Unit
                current != null -> {
                    val item = t.replace(listPrefix, "").trim()
                    if (item.isNotEmpty()) result[current]?.second?.add(item)
                }
            }
        }
        return result.mapValues { ParsedField(it.value.first, it.value.second) }
    }

    private fun Map<String, ParsedField>.find(vararg labels: String): ParsedField? =
        labels.firstNotNullOfOrNull { this[norm(it)] }

    private fun isPlaceholder(value: String): Boolean =
        value.isBlank() || value == "-"

    private fun stripResultLabel(value: String): String {
        val n = norm(value)
        JjResult.entries.forEach { r ->
            listOf(r.labelEn, r.labelEs).forEach { label ->
                if (n.startsWith(norm(label))) {
                    return value.substring(label.length).trimStart(' ', '–', '-', ':').trim()
                }
            }
        }
        return value
    }

    fun resolve(input: DocumentationInput, boleta: BoletaData, overrideText: String?): ResolvedDocFields {
        val lang = input.language
        val jj = boleta.jj
        val auto = ResolvedDocFields(
            fullText = DocumentationGenerator.generate(input, boleta),
            reportTitle = input.customReportTitle?.takeIf { it.isNotBlank() } ?: input.faultTemplate.localizedReportTitle(lang),
            faultDetail = input.customFaultDetail?.takeIf { it.isNotBlank() } ?: input.faultTemplate.localizedFaultDetail(lang),
            diagnosis = DocumentationGenerator.buildDiagnosis(input),
            components = DocumentationGenerator.buildComponentsLines(input),
            steps = DocumentationGenerator.buildProcedureSteps(input),
            confirmation = DocumentationGenerator.buildConfirmation(input),
            jjDiagnostic = DocumentationGenerator.remoteHandsDiagnostic(input, jj),
            jjActions = DocumentationGenerator.remoteHandsActions(input, jj),
            jjSolution = DocumentationGenerator.remoteHandsSolution(input),
            jjResultText = DocumentationGenerator.remoteHandsResultText(input),
            jjNotes = DocumentationGenerator.remoteHandsNotes(input)
        )
        if (overrideText.isNullOrBlank()) return auto

        val f = parse(overrideText)
        fun text(default: String, vararg labels: String): String =
            f.find(*labels)?.text?.takeUnless { isPlaceholder(it) } ?: default
        fun list(default: List<String>, vararg labels: String): List<String> =
            f.find(*labels)?.list?.filterNot { isPlaceholder(it) }?.takeIf { it.isNotEmpty() } ?: default

        return ResolvedDocFields(
            fullText = overrideText,
            reportTitle = text(auto.reportTitle, "Reporte de falla", "Fault Report"),
            faultDetail = text(auto.faultDetail, "Detalle de la falla", "Fault Detail"),
            diagnosis = text(auto.diagnosis, "Diagnóstico", "Diagnosis"),
            components = list(auto.components, "Componentes utilizados", "Components Used"),
            steps = list(auto.steps, "Procedimiento de reparación", "Repair Procedure"),
            confirmation = text(auto.confirmation, "Confirmación del cliente", "Client Confirmation"),
            jjDiagnostic = text(auto.jjDiagnostic, "Diagnóstico", "Diagnostic"),
            jjActions = list(auto.jjActions, "Acciones", "Actions"),
            jjSolution = text(auto.jjSolution, "Solución", "Solution"),
            jjResultText = f.find("Resultado", "Result")?.text?.takeUnless { isPlaceholder(it) }
                ?.let { stripResultLabel(it) } ?: auto.jjResultText,
            jjNotes = text(auto.jjNotes, "Notas", "Notes")
        )
    }
}
