package com.francisco.servidocpro.data.generator

import com.francisco.servidocpro.data.model.DocumentationInput
import com.francisco.servidocpro.data.model.LaptopComponent
import java.time.format.DateTimeFormatter

/**
 * Genera la documentación técnica con el formato exacto y determinístico
 * requerido para copiar y pegar directamente en el sistema de tickets.
 */
object DocumentationGenerator {

    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    const val QUICK_INSPECTION_TEXT: String =
        "se valida numero de serial del equipo\n\n" +
            "Bezel: ok\n\n" +
            "Display: ok\n\n" +
            "Top cover: ok\n\n" +
            "Touchpad: ok\n\n" +
            "Base enclousure: ok\n\n" +
            "Keyboard: ok\n\n" +
            "AC adapter: ok\n\n" +
            "Ports: ok"

    fun buildProcedureSteps(input: DocumentationInput): List<String> {
        val customSteps = input.customProcedureSteps?.filter { it.isNotBlank() }
        if (!customSteps.isNullOrEmpty()) {
            return customSteps
        }

        val templateCustom = input.faultTemplate.customProcedureSteps
        if (!templateCustom.isNullOrEmpty() && input.selectedComponents.isEmpty()) {
            return templateCustom
        }

        val components = input.selectedComponents
        if (components.isEmpty()) {
            return listOf(
                "Se realizó inspección técnica y diagnóstico del equipo",
                "Se aplicaron ajustes y acciones correctivas necesarias",
                "Se llevaron a cabo pruebas de funcionamiento",
                input.faultTemplate.verificationStep
            )
        }

        if (components.size == 1) {
            val comp = components.first()
            return listOf(
                "Se desmontó ${comp.removedPhrase()}",
                "Se instaló ${comp.installedPhrase()}",
                "Se llevaron a cabo pruebas de funcionamiento",
                input.faultTemplate.verificationStep
            )
        }

        val removedList = joinComponentNames(components)
        val installedList = joinComponentNames(components)
        return listOf(
            "Se desmontaron los componentes defectuosos ($removedList)",
            "Se instalaron los nuevos componentes ($installedList)",
            "Se llevaron a cabo pruebas de funcionamiento",
            input.faultTemplate.verificationStep
        )
    }

    private fun joinComponentNames(components: List<LaptopComponent>): String {
        val names = components.map { it.name.lowercase() }
        return when (names.size) {
            0 -> ""
            1 -> names[0]
            2 -> "${names[0]} y ${names[1]}"
            else -> names.dropLast(1).joinToString(", ") + " y " + names.last()
        }
    }

    fun generate(input: DocumentationInput): String {
        val formattedDate = input.date.format(dateFormatter)
        val technician = input.technicianName.trim().ifBlank { "Francisco Arrieta Parajeles" }
        val reportTitle = input.customReportTitle?.takeIf { it.isNotBlank() }
            ?: input.faultTemplate.reportTitle
        val faultDetail = input.customFaultDetail?.takeIf { it.isNotBlank() }
            ?: input.faultTemplate.faultDetail
        val diagnosis = input.customDiagnosis?.takeIf { it.isNotBlank() }
            ?: input.faultTemplate.diagnosis

        val componentsBlock = if (input.selectedComponents.isEmpty()) {
            val emptyLabel = input.faultTemplate.noComponentsText
                ?: "No aplica (solo mantenimiento / software)"
            "   - $emptyLabel"
        } else {
            input.selectedComponents.joinToString("\n") { "   - ${it.name}" }
        }

        val steps = buildProcedureSteps(input)
        val procedureBlock = steps.mapIndexed { index, step ->
            "   ${index + 1}. $step"
        }.joinToString("\n")

        val ceaEscalation = if (input.cea.applicable) input.cea.detail.ifBlank { "Aplicable" } else "No aplicable"
        val ceaPlan = if (input.cea.applicable) input.cea.actionPlan.ifBlank { "En seguimiento" } else "No aplicable"
        val ceaResolution = if (input.cea.applicable) input.cea.resolution.ifBlank { "Resuelto" } else "No aplicable"
        val ceaAgent = if (input.cea.applicable) input.cea.agentName.ifBlank { "Por definir" } else "No aplicable"

        return buildString {
            appendLine("• Fecha: $formattedDate")
            appendLine("• Técnico: $technician")
            appendLine("• Tipo de reparación: ${input.serviceType.displayText}")
            appendLine()
            appendLine("• Reporte de falla: $reportTitle")
            appendLine("• Detalle de la falla: $faultDetail")
            appendLine("• Diagnóstico: $diagnosis")
            appendLine()
            appendLine("• Componentes utilizados:")
            appendLine(componentsBlock)
            appendLine()
            appendLine("• Procedimiento de reparación:")
            appendLine(procedureBlock)
            appendLine()
            appendLine("• Confirmación del cliente: ${input.clientConfirmation}")
            appendLine()
            appendLine("• Escalada al Centro de Expertos Autorizado (CEA): $ceaEscalation")
            appendLine("• Plan de acción: $ceaPlan")
            appendLine("• Resolución por parte del CEA: $ceaResolution")
            append("• Nombre y apellido del agente CEA: $ceaAgent")
        }
    }

    fun generateBoletaObservations(input: DocumentationInput): String {
        if (input.faultTemplate.id == "cid_liquid_damage") {
            return "Se evidencia daño ocasionado por derrame de líquido (CID). No se cambia parte y se anula garantía."
        }
        val comps = input.selectedComponents
        return if (comps.isEmpty()) {
            "Se realiza diagnóstico y corrección de falla (${input.faultTemplate.title.lowercase()}). Equipo opera con normalidad."
        } else {
            val compText = joinComponentNames(comps)
            "Se procede con el reemplazo de $compText y el equipo levanta y opera con normalidad."
        }
    }
}
