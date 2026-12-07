package com.francisco.servidocpro.data.generator

import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.DocumentationInput
import com.francisco.servidocpro.data.model.LaptopComponent
import java.time.format.DateTimeFormatter

/**
 * Genera la documentación técnica en Español o Inglés con formato exacto y determinístico,
 * soportando tanto reparaciones estándar como casos CID (con causa seleccionable manteniendo
 * intactos el reporte y detalle de falla originales reportados por el cliente).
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

    const val QUICK_INSPECTION_TEXT_EN: String =
        "Device serial number validated\n\n" +
            "Bezel: ok\n\n" +
            "Display: ok\n\n" +
            "Top cover: ok\n\n" +
            "Touchpad: ok\n\n" +
            "Base enclosure: ok\n\n" +
            "Keyboard: ok\n\n" +
            "AC adapter: ok\n\n" +
            "Ports: ok"

    fun quickInspectionText(lang: AppLanguage): String =
        if (lang == AppLanguage.EN) QUICK_INSPECTION_TEXT_EN else QUICK_INSPECTION_TEXT

    const val QUICK_PRINTER_INSPECTION_TEXT: String =
        "se valida numero de serial del equipo\n\n" +
            "Carcasa / Cubiertas: ok\n\n" +
            "Panel de control / Pantalla: ok\n\n" +
            "Bandejas de papel: ok\n\n" +
            "Rodillos / Alimentador: ok\n\n" +
            "Tóner / Cartuchos: ok\n\n" +
            "Unidad fusora / Escáner: ok\n\n" +
            "Cable de poder: ok\n\n" +
            "Puertos (USB / Red): ok"

    const val QUICK_PRINTER_INSPECTION_TEXT_EN: String =
        "Device serial number validated\n\n" +
            "Covers / Casing: ok\n\n" +
            "Control panel / Display: ok\n\n" +
            "Paper trays: ok\n\n" +
            "Rollers / Feeder: ok\n\n" +
            "Toner / Cartridges: ok\n\n" +
            "Fuser unit / Scanner: ok\n\n" +
            "Power cord: ok\n\n" +
            "Ports (USB / Network): ok"

    fun quickPrinterInspectionText(lang: AppLanguage): String =
        if (lang == AppLanguage.EN) QUICK_PRINTER_INSPECTION_TEXT_EN else QUICK_PRINTER_INSPECTION_TEXT

    fun blankDocumentationTemplate(lang: AppLanguage): String {
        return if (lang == AppLanguage.EN) {
            buildString {
                appendLine("• Date: ")
                appendLine("• Technician: ")
                appendLine("• Repair Type: ")
                appendLine()
                appendLine("• Fault Report: ")
                appendLine("• Fault Detail: ")
                appendLine("• Diagnosis: ")
                appendLine()
                appendLine("• Components Used:")
                appendLine("   - ")
                appendLine()
                appendLine("• Repair Procedure:")
                appendLine("   1. ")
                appendLine("   2. ")
                appendLine("   3. ")
                appendLine("   4. ")
                appendLine()
                appendLine("• Client Confirmation: ")
                appendLine()
                appendLine("• Authorized Experts Center (CEA) Escalation: ")
                appendLine("• Action Plan: ")
                appendLine("• CEA Resolution: ")
                append("• CEA Agent Full Name: ")
            }
        } else {
            buildString {
                appendLine("• Fecha: ")
                appendLine("• Técnico: ")
                appendLine("• Tipo de reparación: ")
                appendLine()
                appendLine("• Reporte de falla: ")
                appendLine("• Detalle de la falla: ")
                appendLine("• Diagnóstico: ")
                appendLine()
                appendLine("• Componentes utilizados:")
                appendLine("   - ")
                appendLine()
                appendLine("• Procedimiento de reparación:")
                appendLine("   1. ")
                appendLine("   2. ")
                appendLine("   3. ")
                appendLine("   4. ")
                appendLine()
                appendLine("• Confirmación del cliente: ")
                appendLine()
                appendLine("• Escalada al Centro de Expertos Autorizado (CEA): ")
                appendLine("• Plan de acción: ")
                appendLine("• Resolución por parte del CEA: ")
                append("• Nombre y apellido del agente CEA: ")
            }
        }
    }

    fun buildCidDiagnosis(input: DocumentationInput): String {
        val lang = input.language
        val finding = input.cid.cause.finding(lang)
        return if (lang == AppLanguage.EN) {
            "Upon inspecting the device for the reported issue, evident Customer Induced Damage (CID) caused by $finding is confirmed; no parts are replaced and the corresponding warranty is voided"
        } else {
            "Al inspeccionar el equipo por la falla reportada, se constata evidente daño ocasionado por $finding (CID); no se realiza cambio de partes y se anula la garantía correspondiente"
        }
    }

    fun buildProcedureSteps(input: DocumentationInput): List<String> {
        val lang = input.language
        val customSteps = input.customProcedureSteps?.filter { it.isNotBlank() }
        if (!customSteps.isNullOrEmpty()) {
            return customSteps
        }

        if (input.cid.enabled) {
            val finding = input.cid.cause.finding(lang)
            return if (lang == AppLanguage.EN) {
                listOf(
                    "Performed physical and internal inspection of the device documenting photographic evidence",
                    "Confirmed evident Customer Induced Damage (CID) caused by $finding",
                    "No part replacement was performed and warranty was voided due to evident Customer Induced Damage",
                    "Reassembled the device in the same condition received and notified the customer of the CID resolution"
                )
            } else {
                listOf(
                    "Se realizó inspección física e interna del equipo documentando evidencia fotográfica",
                    "Se constató daño evidente ocasionado por $finding (CID)",
                    "No se efectuó cambio de partes y se procedió a anular la garantía por evidente daño ocasionado",
                    "Se ensambló nuevamente el equipo en las condiciones recibidas y se notificó al cliente la resolución por CID"
                )
            }
        }

        val templateCustom = input.faultTemplate.localizedCustomSteps(lang)
        if (!templateCustom.isNullOrEmpty() && input.selectedComponents.isEmpty()) {
            return templateCustom
        }

        val components = input.selectedComponents
        if (components.isEmpty()) {
            return if (lang == AppLanguage.EN) {
                listOf(
                    "Performed technical inspection and device diagnostics",
                    "Applied required adjustments and corrective actions",
                    "Conducted functional testing",
                    input.faultTemplate.localizedVerificationStep(lang)
                )
            } else {
                listOf(
                    "Se realizó inspección técnica y diagnóstico del equipo",
                    "Se aplicaron ajustes y acciones correctivas necesarias",
                    "Se llevaron a cabo pruebas de funcionamiento",
                    input.faultTemplate.localizedVerificationStep(lang)
                )
            }
        }

        if (components.size == 1) {
            val comp = components.first()
            return if (lang == AppLanguage.EN) {
                listOf(
                    "Removed ${comp.removedPhrase(lang)}",
                    "Installed ${comp.installedPhrase(lang)}",
                    "Conducted functional testing",
                    input.faultTemplate.localizedVerificationStep(lang)
                )
            } else {
                listOf(
                    "Se desmontó ${comp.removedPhrase(lang)}",
                    "Se instaló ${comp.installedPhrase(lang)}",
                    "Se llevaron a cabo pruebas de funcionamiento",
                    input.faultTemplate.localizedVerificationStep(lang)
                )
            }
        }

        val listText = joinComponentNames(components, lang)
        return if (lang == AppLanguage.EN) {
            listOf(
                "Removed the faulty components ($listText)",
                "Installed the new components ($listText)",
                "Conducted functional testing",
                input.faultTemplate.localizedVerificationStep(lang)
            )
        } else {
            listOf(
                "Se desmontaron los componentes defectuosos ($listText)",
                "Se instalaron los nuevos componentes ($listText)",
                "Se llevaron a cabo pruebas de funcionamiento",
                input.faultTemplate.localizedVerificationStep(lang)
            )
        }
    }

    private fun joinComponentNames(components: List<LaptopComponent>, lang: AppLanguage): String {
        val names = components.map { it.localizedName(lang).lowercase() }
        val conj = if (lang == AppLanguage.EN) " and " else " y "
        return when (names.size) {
            0 -> ""
            1 -> names[0]
            2 -> "${names[0]}$conj${names[1]}"
            else -> names.dropLast(1).joinToString(", ") + conj + names.last()
        }
    }

    fun generate(input: DocumentationInput): String {
        val lang = input.language
        val isEn = lang == AppLanguage.EN
        val formattedDate = input.date.format(dateFormatter)
        val technician = input.technicianName.trim().ifBlank { "Francisco Arrieta Parajeles" }

        // Reporte y detalle de falla SIEMPRE corresponden a la falla reportada por el cliente (o lo editado por el técnico)
        val reportTitle = input.customReportTitle?.takeIf { it.isNotBlank() }
            ?: input.faultTemplate.localizedReportTitle(lang)
        val faultDetail = input.customFaultDetail?.takeIf { it.isNotBlank() }
            ?: input.faultTemplate.localizedFaultDetail(lang)

        // Diagnóstico: si el técnico lo editó, usar ese; si CID está activo, diagnóstico CID; si no, diagnóstico estándar
        val diagnosis = input.customDiagnosis?.takeIf { it.isNotBlank() }
            ?: if (input.cid.enabled) buildCidDiagnosis(input)
            else input.faultTemplate.localizedDiagnosis(lang)

        val componentsBlock = when {
            input.cid.enabled -> {
                if (isEn) "   - Not applicable (no part replaced due to CID / warranty void)"
                else "   - No aplica (parte no reemplazada por CID / anulación de garantía)"
            }
            input.selectedComponents.isEmpty() -> {
                if (isEn) "   - Not applicable (maintenance / software only)"
                else "   - No aplica (solo mantenimiento / software)"
            }
            else -> {
                input.selectedComponents.joinToString("\n") { "   - ${it.localizedName(lang)}" }
            }
        }

        val steps = buildProcedureSteps(input)
        val procedureBlock = steps.mapIndexed { index, step ->
            "   ${index + 1}. $step"
        }.joinToString("\n")

        val confirmation = input.clientConfirmation?.takeIf { it.isNotBlank() }
            ?: when {
                input.cid.enabled && isEn -> DocumentationInput.CID_CLIENT_CONFIRMATION_EN
                input.cid.enabled -> DocumentationInput.CID_CLIENT_CONFIRMATION_ES
                isEn -> DocumentationInput.DEFAULT_CLIENT_CONFIRMATION_EN
                else -> DocumentationInput.DEFAULT_CLIENT_CONFIRMATION_ES
            }

        val na = if (isEn) "Not applicable" else "No aplicable"
        val ceaEscalation = if (input.cea.applicable) input.cea.detail.ifBlank { if (isEn) "Applicable" else "Aplicable" } else na
        val ceaPlan = if (input.cea.applicable) input.cea.actionPlan.ifBlank { if (isEn) "In progress" else "En seguimiento" } else na
        val ceaResolution = if (input.cea.applicable) input.cea.resolution.ifBlank { if (isEn) "Resolved" else "Resuelto" } else na
        val ceaAgent = if (input.cea.applicable) input.cea.agentName.ifBlank { if (isEn) "TBD" else "Por definir" } else na

        return if (isEn) {
            buildString {
                appendLine("• Date: $formattedDate")
                appendLine("• Technician: $technician")
                appendLine("• Repair Type: ${input.serviceType.displayText(lang)}")
                appendLine()
                appendLine("• Fault Report: $reportTitle")
                appendLine("• Fault Detail: $faultDetail")
                appendLine("• Diagnosis: $diagnosis")
                appendLine()
                appendLine("• Components Used:")
                appendLine(componentsBlock)
                appendLine()
                appendLine("• Repair Procedure:")
                appendLine(procedureBlock)
                appendLine()
                appendLine("• Client Confirmation: $confirmation")
                appendLine()
                appendLine("• Authorized Experts Center (CEA) Escalation: $ceaEscalation")
                appendLine("• Action Plan: $ceaPlan")
                appendLine("• CEA Resolution: $ceaResolution")
                append("• CEA Agent Full Name: $ceaAgent")
            }
        } else {
            buildString {
                appendLine("• Fecha: $formattedDate")
                appendLine("• Técnico: $technician")
                appendLine("• Tipo de reparación: ${input.serviceType.displayText(lang)}")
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
                appendLine("• Confirmación del cliente: $confirmation")
                appendLine()
                appendLine("• Escalada al Centro de Expertos Autorizado (CEA): $ceaEscalation")
                appendLine("• Plan de acción: $ceaPlan")
                appendLine("• Resolución por parte del CEA: $ceaResolution")
                append("• Nombre y apellido del agente CEA: $ceaAgent")
            }
        }
    }

    fun generateBoletaObservations(input: DocumentationInput): String {
        val lang = input.language
        if (input.cid.enabled) {
            val cause = input.cid.cause.label(lang).lowercase()
            return if (lang == AppLanguage.EN) {
                "Customer Induced Damage (CID) confirmed due to $cause. No part replaced; warranty voided."
            } else {
                "Se evidencia daño ocasionado por $cause (CID). No se cambia parte y se anula garantía."
            }
        }
        val comps = input.selectedComponents
        return if (comps.isEmpty()) {
            if (lang == AppLanguage.EN) {
                "Diagnostics and corrective actions performed (${input.faultTemplate.localizedTitle(lang).lowercase()}). Device operates normally."
            } else {
                "Se realiza diagnóstico y corrección de falla (${input.faultTemplate.localizedTitle(lang).lowercase()}). Equipo opera con normalidad."
            }
        } else {
            val compText = joinComponentNames(comps, lang)
            if (lang == AppLanguage.EN) {
                "Replaced $compText; device powers on and operates normally."
            } else {
                "Se procede con el reemplazo de $compText y el equipo levanta y opera con normalidad."
            }
        }
    }
}
