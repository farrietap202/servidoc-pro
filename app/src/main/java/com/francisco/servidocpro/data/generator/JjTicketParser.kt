package com.francisco.servidocpro.data.generator

import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.JjBoletaData

/** Datos extraídos del texto "Reported issue / Field Service Requirements" de una orden J&J. */
data class JjTicketInfo(
    val ritm: String = "",
    val task: String = "",
    val siteId: String = "",
    val address: String = "",
    val dateTime: String = "",
    val supportType: String = "",
    val sdlName: String = "",
    val email: String = "",
    val phone: String = "",
    val requestRequirements: String = "",
    val role: String = "",
    val bridge: String = ""
) {
    val isEmpty: Boolean
        get() = ritm.isBlank() && task.isBlank() && siteId.isBlank() && sdlName.isBlank() && email.isBlank()
}

/**
 * Lee el texto pegado de la orden J&J (tal como viene en el correo / boleta) y extrae
 * RITM, TASK, Site ID, dirección, contacto (SDL), email, teléfono, tipo de soporte y rol.
 */
object JjTicketParser {

    private val ritmRegex = Regex("RITM\\d{6,}", RegexOption.IGNORE_CASE)
    private val taskRegex = Regex("TASK\\d{6,}", RegexOption.IGNORE_CASE)
    private val emailRegex = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
    private val phoneRegex = Regex("\\+?\\d[\\d\\s-]{6,}\\d")

    fun parse(raw: String): JjTicketInfo {
        if (raw.isBlank()) return JjTicketInfo()
        val text = raw.replace("\r", "")

        fun after(label: String): String {
            val m = Regex("${label}[ \\t]*:?[ \\t]*\"?([^\\n\"]+)", RegexOption.IGNORE_CASE).find(text)
            return m?.groupValues?.get(1)?.trim()?.trimEnd('"', '.')?.trim().orEmpty()
        }

        val sdlBlock = Regex("SDL Name,? ?email,? ?Tel#?[ \\t]*\"?([\\s\\S]{0,160})", RegexOption.IGNORE_CASE)
            .find(text)?.groupValues?.get(1).orEmpty()
        val sdlName = sdlBlock.lineSequence()
            .map { it.trim().trim('"') }
            .firstOrNull { it.isNotBlank() && !it.contains("@") && it.any { c -> c.isLetter() } }
            ?.replace(Regex("\\(\\d+\\)"), "")
            ?.trim()
            .orEmpty()

        val emailSource = if (sdlBlock.isNotBlank()) sdlBlock else text
        val email = emailRegex.find(emailSource)?.value ?: emailRegex.find(text)?.value.orEmpty()
        // Primero un número con "+" (internacional); si no, uno que no esté entre paréntesis (ID del SDL)
        val phone = (Regex("\\+\\d[\\d\\s-]{6,}\\d").find(sdlBlock) ?: Regex("\\+\\d[\\d\\s-]{6,}\\d").find(text)
            ?: phoneRegex.findAll(sdlBlock.ifBlank { text }).firstOrNull { m ->
                val digits = m.value.count { it.isDigit() }
                val before = (if (sdlBlock.isNotBlank()) sdlBlock else text).getOrNull(m.range.first - 1)
                digits in 8..15 && before != '('
            })?.value?.trim()?.replace(Regex("\\s+"), "").orEmpty()

        return JjTicketInfo(
            ritm = ritmRegex.find(text)?.value?.uppercase().orEmpty(),
            task = taskRegex.find(text)?.value?.uppercase().orEmpty(),
            siteId = Regex("Site ID[ \\t]*:[ \\t]*([A-Za-z0-9-]+)", RegexOption.IGNORE_CASE).find(text)?.groupValues?.get(1).orEmpty(),
            address = Regex("Address[ \\t]*:[ \\t]*\"?([^\\n\"]+)", RegexOption.IGNORE_CASE).find(text)?.groupValues?.get(1)?.trim().orEmpty(),
            dateTime = after("Date and time"),
            supportType = Regex("Support type[^\\n]*?\\)[ \\t]*([A-Za-z]+)", RegexOption.IGNORE_CASE).find(text)?.groupValues?.get(1).orEmpty(),
            sdlName = sdlName,
            email = email,
            phone = phone,
            requestRequirements = after("Request Requirements"),
            role = after("Field Service Role / Responsibility"),
            bridge = after("Conference Bridge Details")
        )
    }

    /** Resumen corto y profesional del requerimiento para la documentación lista para copiar. */
    fun summarize(raw: String, lang: AppLanguage): String {
        if (raw.isBlank()) return ""
        val t = parse(raw)
        if (t.isEmpty) {
            val collapsed = raw.replace(Regex("\\s+"), " ").trim()
            return if (collapsed.length > 260) collapsed.take(257).trimEnd() + "..." else collapsed
        }
        val isEn = lang == AppLanguage.EN
        val parts = mutableListOf<String>()
        parts.add("Field Service Requirements")
        val refs = listOf(t.ritm, t.task).filter { it.isNotBlank() }.joinToString(" / ")
        if (refs.isNotBlank()) parts.add(refs)
        if (t.siteId.isNotBlank()) parts.add("Site ID ${t.siteId}")
        if (t.dateTime.isNotBlank()) parts.add((if (isEn) "Date: " else "Fecha: ") + t.dateTime)
        if (t.supportType.isNotBlank()) parts.add((if (isEn) "Support: " else "Soporte: ") + t.supportType)
        if (t.requestRequirements.isNotBlank()) parts.add((if (isEn) "Request: " else "Requerimiento: ") + t.requestRequirements)
        if (t.role.isNotBlank()) parts.add((if (isEn) "Role: " else "Rol: ") + t.role)
        return parts.joinToString(" – ")
    }

    /** Completa los campos vacíos de la boleta J&J con lo que se pudo extraer del ticket. */
    fun applyTo(jj: JjBoletaData, raw: String): JjBoletaData {
        val t = parse(raw)
        return jj.copy(
            reportedIssue = raw,
            contactPerson = jj.contactPerson.ifBlank { formatContactName(t.sdlName) },
            email = jj.email.ifBlank { t.email },
            phone = jj.phone.ifBlank { t.phone },
            address = jj.address.ifBlank { t.address },
            serviceType = if (t.supportType.isNotBlank()) t.supportType.replaceFirstChar { it.uppercase() } else jj.serviceType
        )
    }

    /** "SERGIO BARRANTES MAYORGA" -> "BARRANTES MAYORGA, SERGIO" (formato de la boleta J&J). */
    fun formatContactName(name: String): String {
        val words = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.size < 2 || name.contains(",")) return name.trim()
        return words.drop(1).joinToString(" ") + ", " + words.first()
    }
}
