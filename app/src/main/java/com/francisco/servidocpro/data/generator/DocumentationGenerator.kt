package com.francisco.servidocpro.data.generator

import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.BoletaData
import com.francisco.servidocpro.data.model.CarriedPartsNextVisit
import com.francisco.servidocpro.data.model.DocumentationInput
import com.francisco.servidocpro.data.model.EquipmentBrand
import com.francisco.servidocpro.data.model.JjBoletaData
import com.francisco.servidocpro.data.model.JjResult
import com.francisco.servidocpro.data.model.JjUsageStatus
import com.francisco.servidocpro.data.model.LaptopComponent
import java.time.format.DateTimeFormatter

/**
 * Genera la documentación técnica en Español o Inglés con formato exacto y determinístico,
 * soportando tanto reparaciones estándar como casos CID (con causa seleccionable manteniendo
 * intactos el reporte y detalle de falla originales reportados por el cliente).
 *
 * Formatos: HP (soporte técnico con escalada CEA), Lenovo (soporte técnico sin CEA) y
 * J&J (manos remotas, estructurado igual que la boleta Netser – HCL J&J LATAM).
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

    // =====================================================================================
    // PLANTILLAS EN LIMPIO
    // =====================================================================================

    fun blankDocumentationTemplate(lang: AppLanguage, brand: EquipmentBrand = EquipmentBrand.HP): String {
        if (brand == EquipmentBrand.JJ) return blankRemoteHandsTemplate(lang)
        val isEn = lang == AppLanguage.EN
        return buildString {
            appendLine(if (isEn) "• Date: " else "• Fecha: ")
            appendLine(if (isEn) "• Technician: " else "• Técnico: ")
            appendLine(if (isEn) "• Repair Type: " else "• Tipo de reparación: ")
            appendLine()
            appendLine(if (isEn) "• Fault Report: " else "• Reporte de falla: ")
            appendLine(if (isEn) "• Fault Detail: " else "• Detalle de la falla: ")
            appendLine(if (isEn) "• Diagnosis: " else "• Diagnóstico: ")
            appendLine()
            appendLine(if (isEn) "• Components Used:" else "• Componentes utilizados:")
            appendLine("   - ")
            appendLine()
            appendLine(if (isEn) "• Repair Procedure:" else "• Procedimiento de reparación:")
            appendLine("   1. ")
            appendLine("   2. ")
            appendLine("   3. ")
            appendLine("   4. ")
            appendLine()
            if (brand.includesCea) {
                appendLine(if (isEn) "• Client Confirmation: " else "• Confirmación del cliente: ")
                appendLine()
                appendLine(if (isEn) "• Authorized Experts Center (CEA) Escalation: " else "• Escalada al Centro de Expertos Autorizado (CEA): ")
                appendLine(if (isEn) "• Action Plan: " else "• Plan de acción: ")
                appendLine(if (isEn) "• CEA Resolution: " else "• Resolución por parte del CEA: ")
                append(if (isEn) "• CEA Agent Full Name: " else "• Nombre y apellido del agente CEA: ")
            } else {
                append(if (isEn) "• Client Confirmation: " else "• Confirmación del cliente: ")
            }
        }
    }

    private fun blankRemoteHandsTemplate(lang: AppLanguage): String {
        val l = RemoteHandsLabels.of(lang)
        return buildString {
            appendLine("• ${l.date}: ")
            appendLine("• WO: ")
            appendLine("• CSO: ")
            appendLine("• ${l.serviceType}: ")
            appendLine()
            appendLine(l.section1)
            appendLine("• ${l.customer}: ")
            appendLine("• ${l.contact}: ")
            appendLine("• ${l.phone}: ")
            appendLine("• Email: ")
            appendLine("• ${l.address}: ")
            appendLine()
            appendLine(l.section2)
            appendLine("• ${l.equipment}: ")
            appendLine("• ${l.reportedIssue}: ")
            appendLine()
            appendLine(l.section3)
            appendLine("• ${l.validation}: ")
            appendLine("• ${l.diagnostic}: ")
            appendLine("• ${l.actions}:")
            appendLine("   1. ")
            appendLine("   2. ")
            appendLine("   3. ")
            appendLine("• ${l.solution}: ")
            appendLine("• ${l.result}: ")
            appendLine("• ${l.partsUsed}:")
            appendLine("   - ")
            appendLine("• ${l.notes}: ")
            appendLine("• ${l.startService}: ")
            appendLine("• ${l.endService}: ")
            append("• ${l.technician}: ")
        }
    }

    // =====================================================================================
    // HP / LENOVO (SOPORTE TÉCNICO)
    // =====================================================================================

    fun buildCidDiagnosis(input: DocumentationInput): String {
        val lang = input.language
        val finding = input.cid.cause.finding(lang)
        return if (lang == AppLanguage.EN) {
            "Upon inspecting the device for the reported issue, evident Customer Induced Damage (CID) caused by $finding is confirmed; no parts are replaced and the corresponding warranty is voided"
        } else {
            "Al inspeccionar el equipo por la falla reportada, se constata evidente daño ocasionado por $finding (CID); no se realiza cambio de partes y se anula la garantía correspondiente"
        }
    }

    /** Diagnóstico final mostrado en la documentación (incluye la parte requerida si está "Esperando parte"). */
    fun buildDiagnosis(input: DocumentationInput): String {
        val lang = input.language
        val base = input.customDiagnosis?.takeIf { it.isNotBlank() }
            ?: if (input.cid.enabled) buildCidDiagnosis(input)
            else input.faultTemplate.localizedDiagnosis(lang)
        val wp = input.waitingPart
        if (!wp.enabled || input.cid.enabled) return base
        val part = wp.requiredPartLabel.ifBlank { if (lang == AppLanguage.EN) "a replacement part" else "una parte de reemplazo" }
        val alreadyMentioned = normalizeForCompare(base).contains(normalizeForCompare(wp.requiredPart).ifBlank { "\u0000" })
        if (alreadyMentioned) return base
        return if (lang == AppLanguage.EN) {
            "${base.trimEnd('.')}; it is determined that $part is required to complete the repair"
        } else {
            "${base.trimEnd('.')}; se determina que se requiere $part para completar la reparación"
        }
    }

    private fun waitingPartSteps(input: DocumentationInput): List<String> {
        val lang = input.language
        val isEn = lang == AppLanguage.EN
        val wp = input.waitingPart
        val part = wp.requiredPartLabel.ifBlank { if (isEn) "the replacement part" else "la parte de reemplazo" }
        val steps = mutableListOf<String>()
        if (wp.somethingChanged) {
            val changed = wp.changedDetail.trim().ifBlank {
                joinComponentNames(input.selectedComponents, lang)
            }.ifBlank { if (isEn) "the affected component" else "el componente afectado" }
            steps.add(if (isEn) "Replaced $changed during this visit" else "Se realizó el reemplazo de $changed en esta visita")
        } else {
            steps.add(if (isEn) "No parts were replaced during this visit" else "No se realizó cambio de partes en esta visita")
        }
        steps.add(
            if (isEn) "Determined that $part is required to complete the repair"
            else "Se determina que se requiere $part para completar la reparación"
        )
        val carriedDetail = wp.carriedPartsDetail.trim()
        when (wp.carriedParts) {
            CarriedPartsNextVisit.NEEDED -> steps.add(
                if (isEn) "The parts carried on this visit${if (carriedDetail.isNotEmpty()) " ($carriedDetail)" else ""} will be needed for the next visit"
                else "Las partes llevadas en esta visita${if (carriedDetail.isNotEmpty()) " ($carriedDetail)" else ""} serán necesarias para la siguiente visita"
            )
            CarriedPartsNextVisit.NOT_NEEDED -> steps.add(
                if (isEn) "The parts carried on this visit${if (carriedDetail.isNotEmpty()) " ($carriedDetail)" else ""} will not be needed for the next visit"
                else "Las partes llevadas en esta visita${if (carriedDetail.isNotEmpty()) " ($carriedDetail)" else ""} no serán necesarias para la siguiente visita"
            )
            CarriedPartsNextVisit.NONE_CARRIED -> Unit
        }
        steps.add(
            if (isEn) "Repair remains pending until the required part arrives; next visit to be coordinated with the customer"
            else "La reparación queda pendiente a la espera de la parte requerida; se coordinará la siguiente visita con el cliente"
        )
        return steps
    }

    fun buildProcedureSteps(input: DocumentationInput): List<String> {
        val lang = input.language
        val customSteps = input.customProcedureSteps?.filter { it.isNotBlank() }
        val wp = input.waitingPart

        if (wp.enabled && !input.cid.enabled) {
            val isEn = lang == AppLanguage.EN
            val intro = if (!customSteps.isNullOrEmpty()) {
                // Pasos escritos por la IA / técnico, sin la verificación final de reparación completa
                customSteps.filterNot { looksLikeCompletionStep(it) }
            } else {
                listOf(
                    if (isEn) "Performed technical inspection and diagnostics of the reported issue"
                    else "Se realizó inspección técnica y diagnóstico de la falla reportada"
                )
            }
            val introReplaced = !customSteps.isNullOrEmpty() && intro.any { step ->
                val n = normalizeForCompare(step)
                listOf("reemplaz", "cambi", "sustitu", "replac", "swapp").any { n.contains(it) }
            }
            val wpSteps = waitingPartSteps(input).let { if (introReplaced && wp.somethingChanged) it.drop(1) else it }
            val merged = intro.toMutableList()
            wpSteps.forEach { step -> if (merged.none { sameMeaning(it, step) }) merged.add(step) }
            return merged
        }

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

    private fun looksLikeCompletionStep(step: String): Boolean {
        val n = normalizeForCompare(step)
        return listOf(
            "enciende correctamente", "supera las pruebas", "funciona correctamente", "opera con normalidad",
            "pruebas de funcionamiento", "pruebas completas", "passes", "works properly", "operates normally",
            "functional testing", "powers on properly"
        ).any { n.contains(it) }
    }

    private fun sameMeaning(a: String, b: String): Boolean =
        normalizeForCompare(a).take(40) == normalizeForCompare(b).take(40)

    private fun normalizeForCompare(text: String): String =
        java.text.Normalizer.normalize(text.lowercase().trim(), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")

    fun joinComponentNames(components: List<LaptopComponent>, lang: AppLanguage): String =
        joinWords(components.map { it.localizedName(lang).lowercase() }, lang)

    fun joinWords(names: List<String>, lang: AppLanguage): String {
        val conj = if (lang == AppLanguage.EN) " and " else " y "
        return when (names.size) {
            0 -> ""
            1 -> names[0]
            2 -> "${names[0]}$conj${names[1]}"
            else -> names.dropLast(1).joinToString(", ") + conj + names.last()
        }
    }

    fun buildComponentsLines(input: DocumentationInput): List<String> {
        val lang = input.language
        val isEn = lang == AppLanguage.EN
        val wp = input.waitingPart
        return when {
            input.cid.enabled -> listOf(
                if (isEn) "Not applicable (no part replaced due to CID / warranty void)"
                else "No aplica (parte no reemplazada por CID / anulación de garantía)"
            )
            wp.enabled && !wp.somethingChanged -> listOf(
                if (isEn) "Not applicable (no parts replaced on this visit – waiting for part)"
                else "No aplica (no se cambiaron partes en esta visita – esperando parte)"
            )
            wp.enabled && wp.changedDetail.isNotBlank() && input.selectedComponents.isEmpty() ->
                listOf(wp.changedDetail.trim())
            input.selectedComponents.isEmpty() -> listOf(
                if (isEn) "Not applicable (maintenance / software only)"
                else "No aplica (solo mantenimiento / software)"
            )
            else -> input.selectedComponents.map { it.localizedName(lang) }
        }
    }

    fun buildConfirmation(input: DocumentationInput): String {
        val isEn = input.language == AppLanguage.EN
        input.clientConfirmation?.takeIf { it.isNotBlank() }?.let { return it }
        if (input.waitingPart.enabled && !input.cid.enabled) {
            val part = input.waitingPart.requiredPartLabel
            val partText = if (part.isNotBlank()) " ($part)" else ""
            return if (isEn) {
                "The customer is informed that the repair remains pending until the required part$partText arrives and agrees to coordinate the next visit."
            } else {
                "Se informa al cliente que la reparación queda pendiente a la espera de la parte requerida$partText; el cliente queda enterado y de acuerdo en coordinar la siguiente visita."
            }
        }
        return when {
            input.cid.enabled && isEn -> DocumentationInput.CID_CLIENT_CONFIRMATION_EN
            input.cid.enabled -> DocumentationInput.CID_CLIENT_CONFIRMATION_ES
            isEn -> DocumentationInput.DEFAULT_CLIENT_CONFIRMATION_EN
            else -> DocumentationInput.DEFAULT_CLIENT_CONFIRMATION_ES
        }
    }

    /**
     * Genera la documentación lista para copiar según la marca / formato seleccionado.
     * [boleta] se usa para el formato J&J (datos de cliente, WO, RITM, partes, horas).
     */
    fun generate(input: DocumentationInput, boleta: BoletaData? = null): String {
        if (input.brand == EquipmentBrand.JJ) {
            return generateRemoteHands(input, boleta?.jj ?: JjBoletaData())
        }
        val lang = input.language
        val isEn = lang == AppLanguage.EN
        val formattedDate = input.date.format(dateFormatter)
        val technician = input.technicianName.trim().ifBlank { "Francisco Arrieta Parajeles" }

        // Reporte y detalle de falla SIEMPRE corresponden a la falla reportada por el cliente (o lo editado por el técnico)
        val reportTitle = input.customReportTitle?.takeIf { it.isNotBlank() }
            ?: input.faultTemplate.localizedReportTitle(lang)
        val faultDetail = input.customFaultDetail?.takeIf { it.isNotBlank() }
            ?: input.faultTemplate.localizedFaultDetail(lang)
        val diagnosis = buildDiagnosis(input)

        val componentsBlock = buildComponentsLines(input).joinToString("\n") { "   - $it" }
        val procedureBlock = buildProcedureSteps(input).mapIndexed { index, step ->
            "   ${index + 1}. $step"
        }.joinToString("\n")
        val confirmation = buildConfirmation(input)

        val na = if (isEn) "Not applicable" else "No aplicable"
        val ceaEscalation = if (input.cea.applicable) input.cea.detail.ifBlank { if (isEn) "Applicable" else "Aplicable" } else na
        val ceaPlan = if (input.cea.applicable) input.cea.actionPlan.ifBlank { if (isEn) "In progress" else "En seguimiento" } else na
        val ceaResolution = if (input.cea.applicable) input.cea.resolution.ifBlank { if (isEn) "Resolved" else "Resuelto" } else na
        val ceaAgent = if (input.cea.applicable) input.cea.agentName.ifBlank { if (isEn) "TBD" else "Por definir" } else na

        return buildString {
            appendLine(if (isEn) "• Date: $formattedDate" else "• Fecha: $formattedDate")
            appendLine(if (isEn) "• Technician: $technician" else "• Técnico: $technician")
            appendLine(
                if (isEn) "• Repair Type: ${input.serviceType.displayText(lang)}"
                else "• Tipo de reparación: ${input.serviceType.displayText(lang)}"
            )
            appendLine()
            appendLine(if (isEn) "• Fault Report: $reportTitle" else "• Reporte de falla: $reportTitle")
            appendLine(if (isEn) "• Fault Detail: $faultDetail" else "• Detalle de la falla: $faultDetail")
            appendLine(if (isEn) "• Diagnosis: $diagnosis" else "• Diagnóstico: $diagnosis")
            appendLine()
            appendLine(if (isEn) "• Components Used:" else "• Componentes utilizados:")
            appendLine(componentsBlock)
            appendLine()
            appendLine(if (isEn) "• Repair Procedure:" else "• Procedimiento de reparación:")
            appendLine(procedureBlock)
            appendLine()
            if (input.brand.includesCea) {
                appendLine(if (isEn) "• Client Confirmation: $confirmation" else "• Confirmación del cliente: $confirmation")
                appendLine()
                appendLine(
                    if (isEn) "• Authorized Experts Center (CEA) Escalation: $ceaEscalation"
                    else "• Escalada al Centro de Expertos Autorizado (CEA): $ceaEscalation"
                )
                appendLine(if (isEn) "• Action Plan: $ceaPlan" else "• Plan de acción: $ceaPlan")
                appendLine(if (isEn) "• CEA Resolution: $ceaResolution" else "• Resolución por parte del CEA: $ceaResolution")
                append(if (isEn) "• CEA Agent Full Name: $ceaAgent" else "• Nombre y apellido del agente CEA: $ceaAgent")
            } else {
                append(if (isEn) "• Client Confirmation: $confirmation" else "• Confirmación del cliente: $confirmation")
            }
        }
    }

    fun generateBoletaObservations(input: DocumentationInput): String {
        val lang = input.language
        val isEn = lang == AppLanguage.EN
        if (input.cid.enabled) {
            val cause = input.cid.cause.label(lang).lowercase()
            return if (isEn) {
                "Customer Induced Damage (CID) confirmed due to $cause. No part replaced; warranty voided."
            } else {
                "Se evidencia daño ocasionado por $cause (CID). No se cambia parte y se anula garantía."
            }
        }
        val wp = input.waitingPart
        if (wp.enabled) {
            val part = wp.requiredPartLabel.ifBlank { if (isEn) "replacement part" else "parte de reemplazo" }
            val changed = if (wp.somethingChanged) {
                val what = wp.changedDetail.trim().ifBlank { joinComponentNames(input.selectedComponents, lang) }
                if (isEn) "Replaced $what." else "Se cambió $what."
            } else {
                if (isEn) "No parts replaced." else "No se cambió ninguna parte."
            }
            val carried = when (wp.carriedParts) {
                CarriedPartsNextVisit.NEEDED -> if (isEn) " Carried parts needed for next visit." else " Partes llevadas serán necesarias en la próxima visita."
                CarriedPartsNextVisit.NOT_NEEDED -> if (isEn) " Carried parts not needed for next visit." else " Partes llevadas no serán necesarias en la próxima visita."
                CarriedPartsNextVisit.NONE_CARRIED -> ""
            }
            return if (isEn) "Waiting for part: $part. $changed$carried" else "En espera de parte: $part. $changed$carried"
        }
        val custom = input.customProcedureSteps?.filter { it.isNotBlank() && !looksLikeCompletionStep(it) }
        if (!custom.isNullOrEmpty()) {
            val summary = custom.take(3).joinToString("; ") { it.trimEnd('.') }
            return if (isEn) "$summary. Device operates normally." else "$summary. Equipo opera con normalidad."
        }
        val comps = input.selectedComponents
        return if (comps.isEmpty()) {
            if (isEn) {
                "Diagnostics and corrective actions performed (${input.faultTemplate.localizedTitle(lang).lowercase()}). Device operates normally."
            } else {
                "Se realiza diagnóstico y corrección de falla (${input.faultTemplate.localizedTitle(lang).lowercase()}). Equipo opera con normalidad."
            }
        } else {
            val compText = joinComponentNames(comps, lang)
            if (isEn) {
                "Replaced $compText; device powers on and operates normally."
            } else {
                "Se procede con el reemplazo de $compText y el equipo levanta y opera con normalidad."
            }
        }
    }

    // =====================================================================================
    // J&J (MANOS REMOTAS) – ESTRUCTURA IGUAL A LA BOLETA NETSER / HCL J&J LATAM
    // =====================================================================================

    fun remoteHandsDiagnostic(input: DocumentationInput, jj: JjBoletaData): String {
        input.remoteHands.diagnostic?.takeIf { it.isNotBlank() }?.let { return withWaitingPartDiagnosis(it, input) }
        val isEn = input.language == AppLanguage.EN
        val ticket = JjTicketParser.parse(jj.reportedIssue)
        val refs = listOf(ticket.ritm, ticket.task).filter { it.isNotBlank() }.joinToString(" / ")
        val refText = if (refs.isNotEmpty()) " $refs" else ""
        val siteText = if (ticket.siteId.isNotBlank()) (if (isEn) " at Site ID ${ticket.siteId}" else " en Site ID ${ticket.siteId}") else ""
        val base = if (isEn) {
            "Attended on site the remote hands request$refText$siteText; coordinated with the local contact and the remote engineer and validated access to the indicated equipment/rack"
        } else {
            "Se atiende en sitio el requerimiento de manos remotas$refText$siteText; se coordina con el contacto local y el ingeniero remoto y se valida el acceso al equipo/rack indicado"
        }
        return withWaitingPartDiagnosis(base, input)
    }

    private fun withWaitingPartDiagnosis(base: String, input: DocumentationInput): String {
        val wp = input.waitingPart
        if (!wp.enabled || wp.requiredPart.isBlank()) return base
        if (normalizeForCompare(base).contains(normalizeForCompare(wp.requiredPart))) return base
        return if (input.language == AppLanguage.EN) {
            "${base.trimEnd('.')}; it is determined that ${wp.requiredPartLabel} is required to complete the activity"
        } else {
            "${base.trimEnd('.')}; se determina que se requiere ${wp.requiredPartLabel} para completar la actividad"
        }
    }

    fun remoteHandsActions(input: DocumentationInput, jj: JjBoletaData): List<String> {
        val isEn = input.language == AppLanguage.EN
        val custom = input.remoteHands.actions?.filter { it.isNotBlank() }
        val base = if (!custom.isNullOrEmpty()) {
            custom
        } else {
            val ticket = JjTicketParser.parse(jj.reportedIssue)
            val contact = jj.contactPerson.ifBlank { ticket.sdlName }
            val contactText = if (contact.isNotBlank()) " ($contact)" else ""
            val console = ticket.role.isBlank() || normalizeForCompare(ticket.role + " " + jj.reportedIssue).contains("console")
            buildList {
                add(
                    if (isEn) "Coordinated site access with the local contact$contactText and established communication with the remote engineer"
                    else "Se coordina el ingreso al sitio con el contacto local$contactText y se establece comunicación con el ingeniero remoto"
                )
                if (console) {
                    add(
                        if (isEn) "Provided console access to the equipment using laptop and console cable"
                        else "Se proporciona acceso de consola al equipo mediante laptop y cable de consola"
                    )
                }
                add(
                    if (isEn) "Executed on site the remote engineer's instructions during the maintenance window"
                    else "Se ejecutan en sitio las indicaciones del ingeniero remoto durante la ventana de mantenimiento"
                )
                add(
                    if (isEn) "Validated with the remote engineer the completion of the activity"
                    else "Se valida con el ingeniero remoto la finalización de la actividad"
                )
            }
        }
        if (!input.waitingPart.enabled) return base
        val merged = base.filterNot { looksLikeCompletionStep(it) }.toMutableList()
        waitingPartSteps(input).forEach { step -> if (merged.none { sameMeaning(it, step) }) merged.add(step) }
        return merged
    }

    fun remoteHandsSolution(input: DocumentationInput): String {
        val isEn = input.language == AppLanguage.EN
        val wp = input.waitingPart
        if (wp.enabled) {
            val part = wp.requiredPartLabel.ifBlank { if (isEn) "the required part" else "la parte requerida" }
            return if (isEn) "Pending – waiting for $part to complete the activity on the next visit"
            else "Pendiente – en espera de $part para completar la actividad en la siguiente visita"
        }
        return input.remoteHands.solution?.takeIf { it.isNotBlank() }
            ?: if (isEn) "Remote hands activity completed according to the remote engineer's instructions"
            else "Actividad de manos remotas completada según las indicaciones del ingeniero remoto"
    }

    fun remoteHandsResultText(input: DocumentationInput): String {
        val isEn = input.language == AppLanguage.EN
        val wp = input.waitingPart
        if (wp.enabled) {
            val changed = if (wp.somethingChanged) {
                val what = wp.changedDetail.ifBlank { if (isEn) "components" else "componentes" }
                if (isEn) "Replaced $what on this visit" else "Se cambió $what en esta visita"
            } else {
                if (isEn) "Nothing was replaced on this visit" else "No se cambió nada en esta visita"
            }
            return if (isEn) "Incomplete – $changed; waiting for part" else "Incompleta – $changed; en espera de parte"
        }
        return input.remoteHands.result?.takeIf { it.isNotBlank() }
            ?: if (isEn) "The remote engineer confirms the activity was completed and services are operating correctly"
            else "El ingeniero remoto confirma que la actividad quedó completada y los servicios operan correctamente"
    }

    fun remoteHandsNotes(input: DocumentationInput): String {
        val isEn = input.language == AppLanguage.EN
        val base = input.remoteHands.notes?.takeIf { it.isNotBlank() }
            ?: if (isEn) "Technician attended with laptop, console cable, adapters and FAT32 USB drive as per field technician requirements"
            else "Se asiste con laptop, cable de consola, adaptadores y memoria USB FAT32 según los requerimientos del técnico de campo"
        val wp = input.waitingPart
        if (!wp.enabled) return base
        val carried = when (wp.carriedParts) {
            CarriedPartsNextVisit.NEEDED -> if (isEn) "Carried parts will be needed for the next visit" else "Las partes llevadas serán necesarias para la siguiente visita"
            CarriedPartsNextVisit.NOT_NEEDED -> if (isEn) "Carried parts will not be needed for the next visit" else "Las partes llevadas no serán necesarias para la siguiente visita"
            CarriedPartsNextVisit.NONE_CARRIED -> ""
        }
        val detail = wp.carriedPartsDetail.trim().let { if (it.isNotEmpty() && carried.isNotEmpty()) " ($it)" else "" }
        return if (carried.isEmpty()) base else "${base.trimEnd('.')}. $carried$detail"
    }

    fun effectiveJjResult(input: DocumentationInput, jj: JjBoletaData): JjResult =
        if (input.waitingPart.enabled) JjResult.INCOMPLETE_REPAIR else jj.result

    fun remoteHandsPartsLines(input: DocumentationInput, jj: JjBoletaData): List<String> {
        val isEn = input.language == AppLanguage.EN
        val parts = jj.usageParts.filterNot { it.isEmpty }
        if (parts.isEmpty()) {
            return listOf(if (isEn) "Not applicable" else "No aplica")
        }
        return parts.map { p ->
            val code = if (p.code.isNotBlank()) (if (isEn) " | Code: ${p.code}" else " | Código: ${p.code}") else ""
            val status = when (p.status) {
                JjUsageStatus.NO_USE -> if (isEn) "No Use" else "No usada"
                JjUsageStatus.USED_PART -> if (isEn) "Used Part" else "Parte usada"
                JjUsageStatus.DOA -> "DOA"
            }
            "${p.part.ifBlank { "-" }}$code | $status"
        }
    }

    fun validationText(jj: JjBoletaData, lang: AppLanguage): String {
        val isEn = lang == AppLanguage.EN
        val items = buildList {
            if (jj.reportedInfoConfirm) add(if (isEn) "Reported info confirmed" else "Información reportada confirmada")
            if (jj.additionalIssue) add(if (isEn) "Additional issue" else "Problema adicional")
            if (jj.noTroubleFound) add(if (isEn) "No trouble found" else "No se encontró falla")
            if (jj.cid) add("CID")
        }
        return items.joinToString(", ").ifBlank { if (isEn) "Not applicable" else "No aplica" }
    }

    fun generateRemoteHands(input: DocumentationInput, jj: JjBoletaData): String {
        val lang = input.language
        val isEn = lang == AppLanguage.EN
        val l = RemoteHandsLabels.of(lang)
        val ticket = JjTicketParser.parse(jj.reportedIssue)
        val technician = input.technicianName.trim().ifBlank { "Francisco Arrieta Parajeles" }
        val na = if (isEn) "Not applicable" else "No aplica"

        val equipment = listOf(jj.sku, jj.description, jj.serialNumber.let { if (it.isNotBlank()) "S/N $it" else "" })
            .filter { it.isNotBlank() }
            .joinToString(" / ")
            .ifBlank { if (isEn) "Not applicable (remote hands service)" else "No aplica (servicio de manos remotas)" }

        val serviceType = jj.serviceType.ifBlank { ticket.supportType.ifBlank { "Onsite" } } +
            (if (isEn) " – Remote hands (FSO)" else " – Manos remotas (FSO)")
        val result = effectiveJjResult(input, jj)

        return buildString {
            appendLine("• ${l.date}: ${input.date.format(dateFormatter)}")
            appendLine("• WO: ${jj.wo.ifBlank { "-" }}")
            appendLine("• CSO: ${jj.cso.ifBlank { jj.wo.ifBlank { "-" } }}")
            appendLine("• ${l.serviceType}: $serviceType")
            appendLine()
            appendLine(l.section1)
            appendLine("• ${l.customer}: ${jj.customerName.ifBlank { "HCL J&J LATAM" }}")
            appendLine("• ${l.contact}: ${jj.contactPerson.ifBlank { ticket.sdlName.ifBlank { "-" } }}")
            if (jj.companyName.isNotBlank()) appendLine("• ${l.company}: ${jj.companyName}")
            appendLine("• ${l.phone}: ${jj.phone.ifBlank { ticket.phone.ifBlank { "-" } }}")
            appendLine("• Email: ${jj.email.ifBlank { ticket.email.ifBlank { "-" } }}")
            appendLine("• ${l.address}: ${jj.address.ifBlank { ticket.address.ifBlank { "-" } }}")
            appendLine()
            appendLine(l.section2)
            appendLine("• ${l.equipment}: $equipment")
            appendLine("• ${l.reportedIssue}: ${JjTicketParser.summarize(jj.reportedIssue, lang).ifBlank { na }}")
            if (jj.eta.isNotBlank()) appendLine("• ETA: ${jj.eta}")
            appendLine()
            appendLine(l.section3)
            appendLine("• ${l.validation}: ${validationText(jj, lang)}")
            appendLine("• ${l.diagnostic}: ${remoteHandsDiagnostic(input, jj)}")
            appendLine("• ${l.actions}:")
            remoteHandsActions(input, jj).forEachIndexed { i, a -> appendLine("   ${i + 1}. $a") }
            appendLine("• ${l.solution}: ${remoteHandsSolution(input)}")
            appendLine("• ${l.result}: ${result.label(lang)} – ${remoteHandsResultText(input)}")
            appendLine("• ${l.partsUsed}:")
            remoteHandsPartsLines(input, jj).forEach { appendLine("   - $it") }
            appendLine("• ${l.notes}: ${remoteHandsNotes(input)}")
            appendLine("• ${l.startService}: ${jj.startService.ifBlank { "-" }}")
            appendLine("• ${l.endService}: ${jj.endService.ifBlank { "-" }}")
            append("• ${l.technician}: $technician")
        }
    }
}

/** Etiquetas del formato J&J (ES / EN) usadas al generar y al leer la documentación editada. */
data class RemoteHandsLabels(
    val date: String,
    val serviceType: String,
    val section1: String,
    val customer: String,
    val contact: String,
    val company: String,
    val phone: String,
    val address: String,
    val section2: String,
    val equipment: String,
    val reportedIssue: String,
    val section3: String,
    val validation: String,
    val diagnostic: String,
    val actions: String,
    val solution: String,
    val result: String,
    val partsUsed: String,
    val notes: String,
    val startService: String,
    val endService: String,
    val technician: String
) {
    companion object {
        val ES = RemoteHandsLabels(
            date = "Fecha",
            serviceType = "Tipo de servicio",
            section1 = "1.- Información del cliente",
            customer = "Cliente",
            contact = "Persona de contacto",
            company = "Empresa",
            phone = "Teléfono",
            address = "Dirección",
            section2 = "2.- Estado de recepción del equipo",
            equipment = "Equipo (SKU / Descripción / Serie)",
            reportedIssue = "Problema reportado",
            section3 = "3.- Información de diagnóstico y reparación",
            validation = "Validación",
            diagnostic = "Diagnóstico",
            actions = "Acciones",
            solution = "Solución",
            result = "Resultado",
            partsUsed = "Partes utilizadas",
            notes = "Notas",
            startService = "Inicio del servicio",
            endService = "Fin del servicio",
            technician = "Técnico"
        )
        val EN = RemoteHandsLabels(
            date = "Date",
            serviceType = "Service Type",
            section1 = "1.- Customer Information",
            customer = "Customer name",
            contact = "Contact Person",
            company = "Company Name",
            phone = "Phone",
            address = "Address",
            section2 = "2.- Equipment Receiving Status",
            equipment = "Equipment (SKU / Description / Serial)",
            reportedIssue = "Reported issue",
            section3 = "3.- Diagnostic and repair Info",
            validation = "Validation",
            diagnostic = "Diagnostic",
            actions = "Actions",
            solution = "Solution",
            result = "Result",
            partsUsed = "Usage parts",
            notes = "Notes",
            startService = "Start Service",
            endService = "End of Service",
            technician = "Repair Tech"
        )

        fun of(lang: AppLanguage): RemoteHandsLabels = if (lang == AppLanguage.EN) EN else ES
    }
}
