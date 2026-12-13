package com.francisco.servidocpro.data.generator

import com.francisco.servidocpro.data.catalog.FaultCatalog
import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.CarriedPartsNextVisit
import com.francisco.servidocpro.data.model.CidCause
import com.francisco.servidocpro.data.model.CidState
import com.francisco.servidocpro.data.model.EquipmentBrand
import com.francisco.servidocpro.data.model.FaultTemplate
import com.francisco.servidocpro.data.model.LaptopComponent
import com.francisco.servidocpro.data.model.RemoteHandsWork
import com.francisco.servidocpro.data.model.WaitingPartState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.Normalizer

data class AiSuggestion(
    val matchedFault: FaultTemplate,
    val matchedComponents: List<LaptopComponent>,
    val cidState: CidState = CidState(),
    val customReportTitle: String? = null,
    val customFaultDetail: String? = null,
    val customDiagnosis: String? = null,
    val customProcedureSteps: List<String>? = null,
    val waitingPart: WaitingPartState? = null,
    val remoteHands: RemoteHandsWork? = null,
    val sourceLabel: String = "IA Local Inteligente (Offline)",
    val explanation: String = ""
)

/**
 * IA local (offline, gratuita) que interpreta lo que el técnico escribe con sus propias palabras
 * y redacta la documentación en tono técnico profesional:
 *  - Separa las notas en frases y las clasifica (síntoma, hallazgo, acción, resultado, espera de parte).
 *  - Convierte la primera persona ("cambié la placa") a redacción profesional ("Se reemplazó la placa").
 *  - Detecta la falla del catálogo (tolerante a errores de escritura), componentes, CID y "Esperando parte".
 *  - Para J&J redacta Diagnóstico / Acciones / Solución / Resultado / Notas de manos remotas.
 *  - "Otra redacción" ([variant]) cambia sinónimos para no repetir siempre el mismo texto.
 */
object AiDocumentationAssistant {

    // ==================== NORMALIZACIÓN ====================

    private fun normChar(c: Char): Char {
        val d = Normalizer.normalize(c.lowercaseChar().toString(), Normalizer.Form.NFD)
        return d.firstOrNull() ?: c
    }

    /** Minúsculas sin tildes, conservando exactamente la misma longitud que el texto original. */
    private fun normalizeSameLength(text: String): String = String(CharArray(text.length) { normChar(text[it]) })

    private fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }

    private fun tokens(clean: String): List<String> = clean.split(Regex("[^a-z0-9ñ]+")).filter { it.isNotBlank() }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val tmp = dp[j]
                dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + if (a[i - 1] == b[j - 1]) 0 else 1)
                prev = tmp
            }
        }
        return dp[b.length]
    }

    /** Coincidencia de palabra clave tolerante a errores de escritura (ej. "pamtalla" ~ "pantalla"). */
    private fun keywordMatches(clean: String, words: List<String>, keyword: String): Boolean {
        val kw = normalize(keyword)
        if (kw.contains(" ")) return clean.contains(kw)
        if (kw.length <= 3) return words.contains(kw)
        if (clean.contains(kw)) return true
        if (kw.length < 6) return false
        return words.any { w -> kotlin.math.abs(w.length - kw.length) <= 1 && levenshtein(w, kw) <= 1 }
    }

    // ==================== DETECCIÓN ====================

    private fun detectCidCause(clean: String): CidCause? {
        val negatedCid = listOf("sin cid", "no es cid", "no hay cid", "no cid", "no presenta cid", "no aplica cid").any { clean.contains(it) }
        if (negatedCid) return null
        return when {
            listOf("bicho", "insecto", "cucaracha", "hormiga", "plaga", "biolog", "insect", "pest", "cockroach").any { clean.contains(it) } ->
                CidCause.BIOLOGICAL_CONTAMINATION

            listOf("derrame", "liquido", "mojado", "humedad", "sulfat", "corrosion", "oxidad", "liquid", "spill", "coffee", "wet").any { clean.contains(it) } &&
                !clean.contains("sin derrame") && !clean.contains("sin humedad") ->
                CidCause.LIQUID_SPILL

            listOf("golpe", "caida", "se cayo", "fractura", "quebr", "impacto", "dropped", "impact", "cracked").any { clean.contains(it) } &&
                (clean.contains("cid") || clean.contains("garantia") || clean.contains("dano ocasionado") || clean.contains("warranty")) ->
                CidCause.IMPACT_PHYSICAL

            listOf("manipulacion", "abierto por tercero", "no autorizado", "tamper", "unauthorized").any { clean.contains(it) } ->
                CidCause.TAMPERING_UNAUTHORIZED

            listOf("sobrecarga", "quemado", "quemadura", "corto externo", "surge", "burn").any { clean.contains(it) } &&
                (clean.contains("cid") || clean.contains("garantia") || clean.contains("warranty") || clean.contains("quemad")) ->
                CidCause.ELECTRICAL_OVERLOAD

            listOf("cid", "anula garantia", "dano ocasionado", "dano inducido", "customer induced", "void warranty").any { clean.contains(it) } ->
                CidCause.LIQUID_SPILL

            else -> null
        }
    }

    private val waitingMarkers = listOf(
        "esperando parte", "esperando la parte", "esperando repuesto", "en espera de", "a la espera de", "espera de parte",
        "pendiente de parte", "pendiente la parte", "pendiente por parte", "queda pendiente", "falta la parte", "falta parte",
        "falto la parte", "hace falta", "se requiere", "se necesita", "necesita una", "necesita un", "requiere una", "requiere un",
        "se pidio", "se solicito", "se ordeno", "pedir parte", "pedir la", "solicitar parte", "solicitar la", "ordenar parte",
        "waiting for part", "waiting part", "pending part", "part on order", "needs a new", "requires a new", "order the part", "ordered part"
    )

    private fun isWaitingClause(clean: String): Boolean = waitingMarkers.any { clean.contains(it) }

    private fun detectCarriedParts(clean: String): CarriedPartsNextVisit {
        val notNeeded = listOf(
            "no sera necesaria", "no seran necesarias", "no se ocupa", "no se ocupara", "no sirve", "no sirvio", "no se uso",
            "no se utilizo", "se devuelve", "se devolvera", "devolver la parte", "no la necesito", "no las necesito",
            "not needed", "will not be needed", "not be needed", "return the part"
        )
        val needed = listOf(
            "sera necesaria", "seran necesarias", "se ocupara", "se usara", "se utilizara", "la dejo", "las dejo", "se queda en sitio",
            "se queda la parte", "llevarla de nuevo", "llevar de nuevo", "will be needed", "keep the part", "needed next visit"
        )
        return when {
            notNeeded.any { clean.contains(it) } -> CarriedPartsNextVisit.NOT_NEEDED
            needed.any { clean.contains(it) } -> CarriedPartsNextVisit.NEEDED
            else -> CarriedPartsNextVisit.NONE_CARRIED
        }
    }

    // ==================== FRASES ====================

    private enum class ClauseKind { WAITING, CARRIED, ACTION, RESULT, FINDING, SYMPTOM, OTHER }

    private data class Clause(val original: String, val clean: String, val kind: ClauseKind)

    private val actionStems = listOf(
        "cambi", "reemplac", "reemplaz", "sustitu", "instal", "coloqu", "puse", "limpi", "actualic", "actualiz", "reinstal",
        "formate", "configur", "reconect", "conect", "desconect", "ajust", "apret", "revis", "verifiqu", "verific", "valid",
        "prob", "desarm", "arm", "ensambl", "resete", "reinici", "flashe", "recuper", "di acceso", "di consola", "brind",
        "respald", "aplic", "realic", "hice", "etiquet", "tome foto", "tome fotos", "apag", "encend", "mov", "ponch", "tend",
        "pase cable", "medi", "copi", "descargu", "carg", "mont", "desmont", "rackee", "reacomod", "reasent", "repar", "solde",
        "replaced", "installed", "cleaned", "updated", "upgraded", "reinstalled", "configured", "reconnected", "connected",
        "disconnected", "tested", "checked", "verified", "reseated", "rebooted", "restarted", "provided", "flashed", "applied",
        "labeled", "patched", "removed", "swapped", "powered", "moved", "ran ", "performed", "el ingeniero", "the engineer", "the remote engineer"
    )

    /** Inicios de frase que indican una nueva idea (se usan para separar las notas). */
    private val clauseStarters: List<String> by lazy {
        (actionStems + listOf(
            "luego", "despues", "entonces", "ya ", "quedo", "sigue", "continua", "persiste", "esperando", "queda", "pendiente",
            "falta", "se requiere", "se necesita", "las partes", "la parte", "el ingeniero", "the engineer", "it works", "works",
            "encontr", "detect", "tenia", "habia", "presentaba", "found", "noticed", "still", "waiting", "se ", "le ", "lo "
        )).distinct()
    }

    private val splitRegex: Regex by lazy {
        val look = clauseStarters.joinToString("|") { Regex.escape(it) }
        Regex(
            "[.;\\n]+|\\s*,\\s*(?:y\\s+)?(?=(?:$look))|\\s+(?:y|and)\\s+(?=(?:$look))|\\s+(?:pero|but|luego|despues|and then|then)\\s+"
        )
    }

    private val resultMarkers = listOf(
        "quedo funcionando", "quedo operando", "quedo bien", "quedo ok", "quedo trabajando", "ya funciona", "ya enciende", "ya prende",
        "funciona bien", "funciona correctamente", "funcionando correctamente", "enciende correctamente", "opera normal", "solucionado",
        "se soluciono", "resuelto", "todo ok", "todo bien", "sin problemas", "working", "works fine", "works properly", "resolved",
        "fixed", "up and running", "services restored", "operando"
    )

    private val findingMarkers = listOf(
        "encontr", "detect", "tenia", "presentaba", "estaba", "se observ", "observe", "note que", "habia", "se evidenci", "evidenci",
        "found", "had a", "was damaged", "was broken", "noticed", "identified", "identifique"
    )

    private val subjectFillers = Regex(
        "^(?:(?:yo|entonces|luego|despues|después|y|tambien|también|ademas|además|primero|finalmente|al final|se procede a|procedi a|procedí a|i|then|also|finally|first)\\s+)+",
        RegexOption.IGNORE_CASE
    )

    private fun startsWithStem(clean: String, stems: List<String>): Boolean {
        val c = clean.trimStart()
        return stems.any { st -> c.startsWith(st) || c.startsWith("se $st") || c.startsWith("se le $st") || c.startsWith("le $st") || c.startsWith("lo $st") || c.startsWith("la $st") }
    }

    private fun classify(original: String): Clause {
        val stripped = original.trim().replace(subjectFillers, "")
        val clean = normalize(stripped)
        val carried = Regex("\\b(?:parte|partes|repuesto|repuestos|part|parts)\\b.{0,20}\\b(?:lleve|llevo|llevamos|carried|brought)").containsMatchIn(clean) ||
            Regex("^(?:la|las|el|los|the)?\\s*(?:parte|partes|parts|part)\\s+(?:no\\s+)?(?:sera|seran|will)").containsMatchIn(clean)
        val kind = when {
            carried -> ClauseKind.CARRIED
            isWaitingClause(clean) -> ClauseKind.WAITING
            resultMarkers.any { clean.contains(it) } && !startsWithStem(clean, actionStems) -> ClauseKind.RESULT
            startsWithStem(clean, actionStems) -> ClauseKind.ACTION
            findingMarkers.any { clean.startsWith(it) || clean.startsWith("se $it") || clean.contains(" $it") } -> ClauseKind.FINDING
            clean.isNotBlank() -> ClauseKind.SYMPTOM
            else -> ClauseKind.OTHER
        }
        return Clause(stripped, clean, kind)
    }

    /** Separa las notas en frases usando el texto sin tildes, pero conservando el texto original. */
    private fun splitOriginal(notes: String): List<String> {
        val n = normalizeSameLength(notes)
        val out = mutableListOf<String>()
        var last = 0
        splitRegex.findAll(n).forEach { m ->
            out.add(notes.substring(last, m.range.first))
            last = m.range.last + 1
        }
        out.add(notes.substring(last))
        return out
    }

    private fun splitClauses(notes: String): List<Clause> {
        val parts = splitOriginal(notes).map { it.trim().trim(',', ' ') }.filter { it.length >= 2 }
        val result = mutableListOf<Clause>()
        parts.forEach { p ->
            var c = classify(p)
            val persists = listOf("sigue", "continua", "persiste", "still").any { c.clean.startsWith(it) }
            if (c.kind == ClauseKind.SYMPTOM && persists && result.any { it.kind == ClauseKind.ACTION }) {
                c = c.copy(kind = ClauseKind.FINDING)
            }
            // Frases sin verbo (ej. "teclado y pantalla") se unen a la acción anterior
            val prev = result.lastOrNull()
            if (prev != null && prev.kind == ClauseKind.ACTION && c.kind == ClauseKind.SYMPTOM && c.clean.split(" ").size <= 4 &&
                !c.clean.startsWith("no ")
            ) {
                result[result.lastIndex] = prev.copy(original = "${prev.original}, ${c.original}")
            } else {
                result.add(c)
            }
        }
        return result
    }

    private fun detectNotesLanguage(clean: String): AppLanguage {
        val w = tokens(clean)
        val es = listOf("el", "la", "de", "que", "se", "no", "y", "con", "equipo", "una", "un", "los", "las", "por", "para", "cambie", "quedo")
        val en = listOf("the", "and", "with", "was", "is", "to", "of", "device", "replaced", "after", "on", "it", "for")
        val esScore = w.count { it in es }
        val enScore = w.count { it in en }
        return if (enScore > esScore) AppLanguage.EN else AppLanguage.ES
    }

    // ==================== REDACCIÓN PROFESIONAL ====================

    private data class VerbRule(val pattern: Regex, val variantsEs: List<String>)

    private fun rule(pattern: String, vararg variants: String) =
        VerbRule(Regex("^(?:$pattern)\\b\\s*"), variants.toList())

    /** Primera persona / pasiva informal (normalizada, sin tildes) -> redacción técnica en español. */
    private val spanishVerbRules = listOf(
        rule("(?:se le |le |se )?(?:cambie|cambio|cambiamos|reemplace|reemplazo|reemplazamos|sustitui|sustituyo)", "Se reemplazó", "Se realizó el reemplazo de", "Se sustituyó"),
        rule("(?:se )?(?:reinstale|reinstalo)", "Se reinstaló", "Se realizó la reinstalación de"),
        rule("(?:se )?(?:instale|instalo|instalamos|coloque|coloco|puse)", "Se instaló", "Se colocó"),
        rule("(?:se )?(?:limpie|limpio|limpiamos)", "Se realizó limpieza de", "Se efectuó limpieza de"),
        rule("(?:se )?(?:actualice|actualizo|actualizamos)", "Se actualizó", "Se realizó la actualización de"),
        rule("(?:se )?(?:formatee|formateo)", "Se formateó", "Se realizó el formateo de"),
        rule("(?:se )?(?:configure|configuro|configuramos)", "Se configuró", "Se realizó la configuración de"),
        rule("(?:se )?(?:reconecte|reconecto)", "Se reconectó", "Se realizó la reconexión de"),
        rule("(?:se )?(?:desconecte|desconecto)", "Se desconectó"),
        rule("(?:se )?(?:conecte|conecto|conectamos)", "Se conectó"),
        rule("(?:se )?(?:ajuste|ajusto|apriete|apreto)", "Se ajustó", "Se realizó el ajuste de"),
        rule("(?:se )?(?:revise|reviso|revisamos)", "Se revisó", "Se inspeccionó"),
        rule("(?:se )?(?:verifique|verifico|valide|valido)", "Se verificó", "Se validó"),
        rule("(?:se )?(?:probe|probo|probamos)", "Se probó", "Se realizaron pruebas de"),
        rule("(?:se )?(?:desarme|desarmo|desensamble)", "Se desensambló", "Se desarmó"),
        rule("(?:se )?(?:arme|armo|ensamble|ensamblo)", "Se ensambló", "Se armó nuevamente"),
        rule("(?:se )?(?:resetee|reseteo|reinicie|reinicio)", "Se reinició", "Se realizó el reinicio de"),
        rule("(?:se )?(?:flashee|flasheo|recupere|recupero)", "Se recuperó", "Se realizó la recuperación de"),
        rule("(?:se )?(?:di|dio|brinde|brindo)(?: el)? acceso", "Se brindó acceso", "Se proporcionó acceso"),
        rule("(?:se )?(?:di|brinde) consola", "Se brindó acceso de consola", "Se proporcionó acceso de consola"),
        rule("(?:se )?(?:respalde|respaldo)", "Se respaldó", "Se realizó el respaldo de"),
        rule("(?:se )?(?:aplique|aplico)", "Se aplicó"),
        rule("(?:se )?(?:realice|realizo|hice|hizo)", "Se realizó", "Se efectuó"),
        rule("(?:se )?(?:etiquete|etiqueto)", "Se etiquetó", "Se rotuló"),
        rule("(?:se )?(?:tome|tomo)(?: las| unas)? fotos?", "Se tomaron fotografías", "Se documentó con fotografías"),
        rule("(?:se )?(?:apague|apago)", "Se apagó"),
        rule("(?:se )?(?:encendi|encendio|prendi|prendio)", "Se encendió"),
        rule("(?:se )?(?:movi|movio)", "Se movió", "Se reubicó"),
        rule("(?:se )?(?:ponche|poncho)", "Se ponchó"),
        rule("(?:se )?(?:tendi|tendio|pase|paso)", "Se tendió"),
        rule("(?:se )?(?:medi|midio)", "Se midió"),
        rule("(?:se )?(?:copie|copio)", "Se copió"),
        rule("(?:se )?(?:descargue|descargo)", "Se descargó"),
        rule("(?:se )?(?:cargue|cargo)", "Se cargó"),
        rule("(?:se )?(?:desmonte|desmonto)", "Se desmontó"),
        rule("(?:se )?(?:monte|monto|rackee)", "Se montó", "Se instaló en rack"),
        rule("(?:se )?(?:reacomode|reacomodo|reasente|reasento)", "Se reasentó", "Se reacomodó"),
        rule("(?:se )?(?:repare|reparo)", "Se reparó"),
        rule("(?:se )?(?:solde|soldo)", "Se soldó")
    )

    private data class EnRule(val pattern: Regex, val variants: List<String>)

    private fun enRule(pattern: String, vararg variants: String) =
        EnRule(Regex("^(?:i |we )?(?:$pattern)\\b\\s*"), variants.toList())

    private val englishVerbRules = listOf(
        enRule("replaced|swapped|changed", "Replaced", "Performed replacement of"),
        enRule("reinstalled", "Reinstalled"),
        enRule("installed|put", "Installed"),
        enRule("cleaned", "Cleaned", "Performed cleaning of"),
        enRule("updated|upgraded", "Updated", "Upgraded"),
        enRule("configured|set up", "Configured"),
        enRule("reconnected|reseated", "Reseated", "Reconnected"),
        enRule("connected", "Connected"),
        enRule("disconnected", "Disconnected"),
        enRule("tested", "Tested", "Performed testing of"),
        enRule("checked|verified|validated", "Verified", "Validated"),
        enRule("rebooted|restarted", "Rebooted", "Restarted"),
        enRule("provided", "Provided"),
        enRule("flashed|recovered", "Recovered"),
        enRule("applied", "Applied"),
        enRule("labeled|labelled", "Labeled"),
        enRule("patched", "Patched"),
        enRule("removed", "Removed"),
        enRule("moved", "Moved"),
        enRule("powered", "Powered"),
        enRule("performed|ran", "Performed")
    )

    /** Palabras frecuentes que se escriben sin tilde o siglas que van en mayúscula. */
    private val wordFixes: Map<String, String> = mapOf(
        "bateria" to "batería", "lineas" to "líneas", "linea" to "línea", "electrico" to "eléctrico", "termico" to "térmico", "baterias" to "baterías", "camara" to "cámara", "termica" to "térmica", "electrica" to "eléctrica",
        "energia" to "energía", "diagnostico" to "diagnóstico", "tactil" to "táctil", "modulo" to "módulo", "tambien" to "también",
        "despues" to "después", "conexion" to "conexión", "configuracion" to "configuración", "actualizacion" to "actualización",
        "instalacion" to "instalación", "informacion" to "información", "sesion" to "sesión", "contrasena" to "contraseña",
        "boton" to "botón", "raton" to "ratón", "sistema operativo" to "sistema operativo", "telefono" to "teléfono",
        "bios" to "BIOS", "uefi" to "UEFI", "ssd" to "SSD", "hdd" to "HDD", "ram" to "RAM", "usb" to "USB", "usb-c" to "USB-C",
        "lcd" to "LCD", "led" to "LED", "cpu" to "CPU", "gpu" to "GPU", "wifi" to "Wi-Fi", "wi-fi" to "Wi-Fi", "windows" to "Windows",
        "ip" to "IP", "sfp" to "SFP", "ap" to "AP", "aps" to "APs", "poe" to "PoE", "vlan" to "VLAN", "rj45" to "RJ45", "ios" to "IOS",
        "dmi" to "DMI", "tpm" to "TPM", "nvme" to "NVMe", "hp" to "HP", "lenovo" to "Lenovo", "teams" to "Teams", "zoom" to "Zoom",
        "tftp" to "TFTP", "ups" to "UPS", "pdu" to "PDU", "mb" to "placa madre", "edp" to "eDP", "fat32" to "FAT32", "ok" to "OK", "dc" to "DC", "ac" to "AC", "hdmi" to "HDMI", "vga" to "VGA", "rma" to "RMA"
    )

    private fun polishWords(text: String): String {
        var out = text.replace(Regex("\\bde el\\b"), "del").replace(Regex("\\ba el\\b"), "al")
        out = out.replace(Regex("[A-Za-zÁÉÍÓÚáéíóúÑñ0-9-]+")) { m ->
            val key = normalize(m.value)
            val fix = wordFixes[key]
            if (fix != null && (m.value == m.value.lowercase() || key.length <= 4)) fix else m.value
        }
        return out.replace(Regex("\\s+"), " ").trim().trimEnd('.', ',', ';')
    }

    private fun capitalize(text: String): String = text.replaceFirstChar { it.uppercase() }

    /** Une frases con "; " dejando en minúscula el inicio de las siguientes (salvo siglas). */
    private fun joinSentences(items: List<String>): String = items.mapIndexed { i, t ->
        if (i == 0 || (t.length > 1 && t[1].isUpperCase())) t else t.replaceFirstChar { it.lowercase() }
    }.joinToString("; ")

    /** Redacta una acción en tono técnico: "cambié la placa madre" -> "Se reemplazó la placa madre". */
    private fun rewriteAction(clause: Clause, lang: AppLanguage, variant: Int): String {
        val original = clause.original.trim()
        val normalized = normalizeSameLength(original)
        if (lang == AppLanguage.EN) {
            englishVerbRules.forEach { r ->
                val m = r.pattern.find(normalized) ?: return@forEach
                val rest = original.substring(m.range.last + 1).trim().ifBlank { "the device" }
                return polishWords("${r.variants[variant % r.variants.size]} $rest")
            }
            return polishWords(capitalize(original.replace(Regex("^(?i)i\\s+"), "")))
        }
        spanishVerbRules.forEach { r ->
            val m = r.pattern.find(normalized) ?: return@forEach
            var rest = original.substring(m.range.last + 1).trim()
            val prefix = r.variantsEs[variant % r.variantsEs.size]
            if (rest.isBlank() && !prefix.contains("acceso") && !prefix.contains("fotograf")) rest = "el equipo"
            return polishWords(capitalize("$prefix $rest"))
        }
        // "el ingeniero actualizó el IOS" -> "El ingeniero remoto actualizó el IOS"
        if (normalized.startsWith("the engineer")) {
            return polishWords("The remote engineer" + original.substring("the engineer".length))
        }
        if (normalized.startsWith("el ingeniero") && !normalized.startsWith("el ingeniero remoto")) {
            return polishWords("El ingeniero remoto" + original.substring("el ingeniero".length))
        }
        return polishWords(capitalize(original))
    }

    private fun rewriteFinding(clause: Clause, lang: AppLanguage): String {
        val original = clause.original.trim()
        val n = normalizeSameLength(original)
        if (lang == AppLanguage.EN) {
            val r = Regex("^(?:i |we )?(found|noticed|identified)\\b\\s*").find(n)
            return polishWords(if (r != null) "found ${original.substring(r.range.last + 1).trim()}" else original.replaceFirstChar { it.lowercase() })
        }
        if (Regex("^(?:sigue|continua|persiste)\\b").containsMatchIn(n)) {
            return polishWords("posterior a la intervención, el equipo ${original.replaceFirstChar { it.lowercase() }}")
        }
        val rules = listOf(
            Regex("^(?:se )?(?:encontre|encontro|encontramos)\\b\\s*") to "se encontró",
            Regex("^(?:se )?(?:detecte|detecto|identifique|identifico)\\b\\s*") to "se detectó",
            Regex("^(?:se )?(?:observe|observo|note que|evidencie|evidencio)\\b\\s*") to "se observó",
            Regex("^(?:el equipo )?(?:tenia|presentaba)\\b\\s*") to "el equipo presentaba",
            Regex("^habia\\b\\s*") to "se encontró",
            Regex("^estaba\\b\\s*") to "se encontraba"
        )
        rules.forEach { (re, rep) ->
            val m = re.find(n) ?: return@forEach
            return polishWords("$rep ${original.substring(m.range.last + 1).trim()}")
        }
        return polishWords(original.replaceFirstChar { it.lowercase() })
    }

    private val deviceVerbStarts = listOf(
        "no ", "se ", "enciende", "apaga", "calienta", "reinicia", "hace", "presenta", "muestra", "tiene", "parpadea", "pita",
        "suena", "da ", "carga", "sigue", "continua", "falla", "marca", "queda", "pierde", "tarda", "congela", "traba", "sobrecalienta", "emite"
    )

    private fun rewriteSymptom(clause: Clause, lang: AppLanguage): String {
        val original = clause.original.trim()
        val n = clause.clean
        if (lang == AppLanguage.EN) {
            return polishWords(if (n.startsWith("no ") || n.startsWith("does") || n.startsWith("won")) "The device ${original.replaceFirstChar { it.lowercase() }}" else capitalize(original))
        }
        val subjectless = deviceVerbStarts.any { n.startsWith(it) } && !n.startsWith("no hay") && !n.startsWith("no tiene")
        return polishWords(if (subjectless) "El equipo ${original.replaceFirstChar { it.lowercase() }}" else capitalize(original))
    }

    private fun rewriteResult(clause: Clause, lang: AppLanguage, variant: Int): String {
        val isEn = lang == AppLanguage.EN
        val variantsEs = listOf(
            "Se realizaron pruebas de funcionamiento y el equipo quedó operando correctamente",
            "Se validó el funcionamiento del equipo y opera con normalidad",
            "Se ejecutaron pruebas finales y el equipo funciona correctamente"
        )
        val variantsEn = listOf(
            "Performed functional testing and the device is operating correctly",
            "Validated device operation; it works normally",
            "Ran final tests and the device works properly"
        )
        return if (isEn) variantsEn[variant % variantsEn.size] else variantsEs[variant % variantsEs.size]
    }

    private data class ExtraStep(val triggers: List<String>, val es: String, val en: String)

    private val extraSteps = listOf(
        ExtraStep(listOf("limpieza", "limpi", "polvo", "clean"), "Se realizó limpieza interna preventiva y remoción de polvo del equipo", "Performed preventive internal cleaning and dust removal"),
        ExtraStep(listOf("pasta termica", "thermal paste"), "Se aplicó nueva pasta térmica de alta conductividad en el procesador", "Applied fresh high-conductivity thermal paste on the processor"),
        ExtraStep(listOf("bios", "firmware"), "Se actualizó el firmware BIOS a la última versión oficial del fabricante", "Updated BIOS firmware to the latest official manufacturer version"),
        ExtraStep(listOf("driver", "controlador"), "Se instalaron y actualizaron los controladores oficiales del sistema", "Installed and updated official system drivers"),
        ExtraStep(listOf("tatuado", "tatue", "dmi", "tattoo"), "Se realizó la configuración de información DMI / tatuado del equipo", "Configured DMI / system tattoo information"),
        ExtraStep(listOf("windows", "sistema operativo", "formate", "reinstall", "reinstal"), "Se realizó la restauración y configuración del sistema operativo", "Restored and configured the operating system"),
        ExtraStep(listOf("respald", "backup"), "Se efectuó respaldo preventivo de la información del usuario", "Performed preventive backup of user data"),
        ExtraStep(listOf("bitlocker"), "Se validó el desbloqueo y estado de cifrado BitLocker con el cliente", "Verified BitLocker encryption unlock status with the customer"),
        ExtraStep(listOf("estres", "temperatura", "stress"), "Se ejecutaron pruebas de estabilidad y monitoreo térmico bajo carga", "Executed stability and thermal monitoring stress tests under load")
    )

    /** Pasos técnicos estándar mencionados en las notas que el técnico no redactó como acción. */
    private fun extractExtraTechnicalSteps(clean: String, lang: AppLanguage, alreadyWritten: List<String>): List<String> {
        val written = alreadyWritten.map { normalize(it) }
        return extraSteps.filter { ex ->
            ex.triggers.any { clean.contains(it) } && written.none { w -> ex.triggers.any { w.contains(it) } }
        }.map { if (lang == AppLanguage.EN) it.en else it.es }
    }

    private fun overlaps(step: String, others: List<String>): Boolean {
        val keyWords = tokens(normalize(step)).filter { it.length >= 5 }.toSet()
        if (keyWords.isEmpty()) return false
        return others.any { o ->
            val ow = tokens(normalize(o)).filter { it.length >= 5 }.toSet()
            ow.intersect(keyWords).size >= minOf(2, keyWords.size)
        }
    }

    private fun mentions(text: String, comp: LaptopComponent): Boolean {
        val clean = normalize(text)
        val words = tokens(clean)
        return comp.keywords.any { keywordMatches(clean, words, it) } || clean.contains(normalize(comp.name))
    }

    private fun detectRequiredPart(waitingClauses: List<Clause>, lang: AppLanguage): Pair<String, String> {
        val text = waitingClauses.joinToString(" ") { it.original }
        val comp = FaultCatalog.components.firstOrNull { mentions(text, it) }
        val pn = Regex("\\b(?:p/?n|pn|parte|part|numero de parte|part number)\\s*#?:?\\s*((?=[A-Z0-9-]*\\d)[A-Z0-9]{2,}[-A-Z0-9]{3,})", RegexOption.IGNORE_CASE).find(text)
            ?.groupValues?.get(1)?.uppercase().orEmpty()
        if (comp != null) return comp.localizedName(lang).lowercase() to pn
        // Texto libre después de "parte"/"de"/"for"
        val n = normalizeSameLength(text)
        val m = Regex("(?:esperando|espera de|pendiente de|falta|requiere|necesita|pidio|solicito|ordeno|waiting for|requires|needs|order)\\s+(?:la |el |una |un |the |a |new |nueva |nuevo )*(?:parte |repuesto |part )?(?:de |del |para |for )?(.+)").find(n)
        val free = m?.groupValues?.get(1)?.let { text.substring(n.indexOf(it)).take(60) }?.trim().orEmpty()
        return polishWords(free.replace(Regex("(?i)^(la|el|una|un)\\s+"), "")) to pn
    }

    // ==================== ANÁLISIS PRINCIPAL ====================

    fun analyzeLocally(
        userNotes: String,
        lang: AppLanguage = AppLanguage.ES,
        brand: EquipmentBrand = EquipmentBrand.HP,
        variant: Int = 0
    ): AiSuggestion {
        val isEn = lang == AppLanguage.EN
        val rawTrimmed = userNotes.trim()
        val clean = normalize(rawTrimmed)
        val words = tokens(clean)
        val sameLanguage = detectNotesLanguage(clean) == lang
        val clauses = splitClauses(rawTrimmed)

        // 1. Falla reportada (tolerante a errores de escritura)
        val scoredFaults = FaultCatalog.faults.map { fault ->
            var score = 0
            fault.keywords.forEach { kw ->
                if (keywordMatches(clean, words, kw)) score += if (kw.contains(" ")) 4 else 2
            }
            if (clean.contains(normalize(fault.title)) || clean.contains(normalize(fault.titleEn))) score += 5
            fault to score
        }.sortedByDescending { it.second }
        val topMatch = scoredFaults.firstOrNull { it.second > 0 }
        val bestFault = topMatch?.first ?: FaultCatalog.findFaultById("no_power")

        // 2. Esperando parte
        val waitingClauses = clauses.filter { it.kind == ClauseKind.WAITING }
        val actionClauses = clauses.filter { it.kind == ClauseKind.ACTION }
        val replacedClauses = actionClauses.filter { c ->
            listOf("cambi", "reemplac", "reemplaz", "sustitu", "replaced", "swapped", "instal").any { c.clean.contains(it) }
        }
        val negatedChange = listOf("no se cambio", "no cambie", "no se reemplazo", "sin cambiar", "no se hizo cambio", "nothing was replaced", "no parts replaced", "no se cambio nada", "no cambie nada")
            .any { clean.contains(it) }
        val waitingPart = if (waitingClauses.isNotEmpty()) {
            val (part, pn) = detectRequiredPart(waitingClauses, lang)
            val changedDetail = if (!negatedChange && replacedClauses.isNotEmpty()) {
                val comps = FaultCatalog.components.filter { comp -> replacedClauses.any { mentions(it.original, comp) } }
                if (comps.isNotEmpty()) DocumentationGenerator.joinComponentNames(comps, lang)
                else replacedClauses.joinToString(", ") { rewriteAction(it, lang, 0).substringAfter(' ').substringAfter(' ') }
            } else ""
            WaitingPartState(
                enabled = true,
                requiredPart = part,
                requiredPartNumber = pn,
                somethingChanged = changedDetail.isNotBlank(),
                changedDetail = changedDetail,
                carriedParts = detectCarriedParts(clean)
            )
        } else null

        // 3. Manos remotas J&J
        if (brand == EquipmentBrand.JJ) {
            return analyzeRemoteHands(clauses, clean, lang, sameLanguage, variant, waitingPart)
        }

        // 4. CID (manteniendo la falla reportada por el cliente)
        val cidCause = if (waitingPart == null) detectCidCause(clean) else null
        if (cidCause != null) {
            return AiSuggestion(
                matchedFault = bestFault,
                matchedComponents = emptyList(),
                cidState = CidState(enabled = true, cause = cidCause),
                sourceLabel = if (isEn) "Smart Local AI (CID Detected)" else "IA Local Inteligente (CID Detectado)",
                explanation = if (isEn) {
                    "CID detected (${cidCause.labelEn}) while keeping the customer's reported issue (\"${bestFault.titleEn}\"). No parts replaced; warranty voided."
                } else {
                    "Se detectó CID (${cidCause.labelEs}) manteniendo la falla reportada por el cliente (\"${bestFault.title}\"). Sin cambio de partes y con anulación de garantía."
                }
            )
        }

        // 5. Componentes cambiados (solo los mencionados en acciones de cambio; si no hay, los mencionados en general)
        val replacedText = replacedClauses.joinToString(" ") { it.original }
        val componentsInActions = FaultCatalog.components.filter { mentions(replacedText, it) }
        val componentsAnywhere = FaultCatalog.components.filter { comp ->
            comp.keywords.any { keywordMatches(clean, words, it) }
        }
        val finalComponents = when {
            waitingPart != null -> if (waitingPart.somethingChanged) componentsInActions else emptyList()
            negatedChange -> emptyList()
            componentsInActions.isNotEmpty() -> componentsInActions
            actionClauses.isEmpty() && componentsAnywhere.isNotEmpty() -> componentsAnywhere
            actionClauses.isEmpty() && topMatch != null -> FaultCatalog.getDefaultComponentsFor(bestFault)
            else -> emptyList()
        }

        // 6. Redacción con sus propias palabras
        val symptoms = clauses.filter { it.kind == ClauseKind.SYMPTOM }
        val findings = clauses.filter { it.kind == ClauseKind.FINDING }
        val results = clauses.filter { it.kind == ClauseKind.RESULT }

        val steps = mutableListOf<String>()
        if (sameLanguage) {
            actionClauses.forEach { steps.add(rewriteAction(it, lang, variant)) }
        }
        val mentionedInSteps = steps.isNotEmpty()
        if (!mentionedInSteps) {
            if (finalComponents.size == 1) {
                val c = finalComponents.first()
                steps.add(if (isEn) "Removed ${c.removedPhrase(lang)}" else "Se desmontó ${c.removedPhrase(lang)}")
                steps.add(if (isEn) "Installed ${c.installedPhrase(lang)}" else "Se instaló ${c.installedPhrase(lang)}")
            } else if (finalComponents.size > 1) {
                val joined = DocumentationGenerator.joinComponentNames(finalComponents, lang)
                steps.add(if (isEn) "Removed the faulty components ($joined)" else "Se desmontaron los componentes defectuosos ($joined)")
                steps.add(if (isEn) "Installed the new components ($joined)" else "Se instalaron los nuevos componentes ($joined)")
            }
        }
        extractExtraTechnicalSteps(clean, lang, steps).forEach { extra -> if (!overlaps(extra, steps)) steps.add(extra) }
        if (steps.isEmpty()) {
            steps.add(if (isEn) "Performed comprehensive technical inspection and diagnostics" else "Se realizó diagnóstico técnico integral e inspección del equipo")
        }
        if (waitingPart == null) {
            if (results.isNotEmpty() && sameLanguage) {
                steps.add(rewriteResult(results.first(), lang, variant))
            } else {
                steps.add(if (isEn) "Conducted comprehensive functional testing" else "Se llevaron a cabo pruebas completas de funcionamiento")
            }
            steps.add(bestFault.localizedVerificationStep(lang))
        }

        val strongMatch = (topMatch?.second ?: 0) >= 2
        val customDetail = if (sameLanguage && symptoms.isNotEmpty()) {
            joinSentences(symptoms.map { rewriteSymptom(it, lang) })
        } else if (topMatch == null && rawTrimmed.isNotBlank()) {
            capitalize(rawTrimmed).trimEnd('.')
        } else null

        val customReport = if (!strongMatch && sameLanguage && symptoms.isNotEmpty()) {
            rewriteSymptom(symptoms.first(), lang).let { if (it.length > 90) it.take(87).trimEnd() + "..." else it }
        } else null

        val customDiagnosis = when {
            sameLanguage && findings.isNotEmpty() -> {
                val f = findings.joinToString("; ") { rewriteFinding(it, lang) }
                if (isEn) "During diagnostics, $f" else "Al realizar el diagnóstico del equipo, $f"
            }
            topMatch == null && rawTrimmed.isNotBlank() -> {
                if (isEn) "Technical inspection confirms the reported condition and defines the corrective intervention"
                else "Tras la inspección técnica se confirma la condición reportada y se define la intervención correctiva correspondiente"
            }
            else -> null
        }

        val explanation = buildString {
            if (isEn) {
                append("AI wrote the documentation from your notes: fault \"${bestFault.titleEn}\"")
                if (finalComponents.isNotEmpty()) append(", ${finalComponents.size} part(s) replaced")
                append(", ${steps.size} procedure step(s)")
                if (waitingPart != null) append(". Waiting for part: ${waitingPart.requiredPartLabel.ifBlank { "to define" }}")
                if (!sameLanguage) append(". Notes are in another language: standard wording used")
                append(".")
            } else {
                append("La IA redactó la documentación con tus notas: falla \"${bestFault.title}\"")
                if (finalComponents.isNotEmpty()) append(", ${finalComponents.size} parte(s) cambiada(s)")
                append(", ${steps.size} paso(s) de procedimiento")
                if (waitingPart != null) append(". Esperando parte: ${waitingPart.requiredPartLabel.ifBlank { "por definir" }}")
                if (!sameLanguage) append(". Las notas están en otro idioma: se usó redacción estándar")
                append(".")
            }
        }

        return AiSuggestion(
            matchedFault = bestFault,
            matchedComponents = finalComponents,
            customReportTitle = customReport,
            customFaultDetail = customDetail,
            customDiagnosis = customDiagnosis,
            customProcedureSteps = steps.distinct(),
            waitingPart = waitingPart,
            sourceLabel = if (isEn) "Smart Local AI (written from your notes)" else "IA Local Inteligente (redactado con tus notas)",
            explanation = explanation
        )
    }

    private fun analyzeRemoteHands(
        clauses: List<Clause>,
        clean: String,
        lang: AppLanguage,
        sameLanguage: Boolean,
        variant: Int,
        waitingPart: WaitingPartState?
    ): AiSuggestion {
        val isEn = lang == AppLanguage.EN
        val actions = mutableListOf<String>()
        if (sameLanguage) {
            clauses.filter { it.kind == ClauseKind.ACTION }.forEach { actions.add(rewriteAction(it, lang, variant)) }
        }
        val hasConsole = clean.contains("consola") || clean.contains("console")
        if (hasConsole && actions.none { normalize(it).contains("consol") }) {
            actions.add(0, if (isEn) "Provided console access to the equipment using laptop and console cable" else "Se proporciona acceso de consola al equipo mediante laptop y cable de consola")
        }
        if (actions.none { normalize(it).contains("coordin") }) {
            actions.add(
                0,
                if (isEn) "Coordinated site access with the local contact and established communication with the remote engineer"
                else "Se coordina el ingreso al sitio con el contacto local y se establece comunicación con el ingeniero remoto"
            )
        }
        val results = clauses.filter { it.kind == ClauseKind.RESULT }
        if (waitingPart == null) {
            actions.add(
                if (isEn) "Validated with the remote engineer the completion of the activity"
                else "Se valida con el ingeniero remoto la finalización de la actividad"
            )
        }

        val findings = clauses.filter { it.kind == ClauseKind.FINDING || it.kind == ClauseKind.SYMPTOM }
        val diagnostic = if (sameLanguage && findings.isNotEmpty()) {
            val f = findings.joinToString("; ") { rewriteFinding(it, lang) }
            if (isEn) "On site as remote hands (FSO): $f" else "En sitio como manos remotas (FSO), $f"
        } else null

        val solution = if (results.isNotEmpty() && sameLanguage) {
            val r = results.first()
            val subjectless = listOf("quedo", "ya ", "funciona", "opera", "levanto", "levanta").any { r.clean.startsWith(it) }
            val body = polishWords(r.original.replaceFirstChar { it.lowercase() })
            if (isEn) "Activity completed; $body"
            else "Actividad completada; ${if (subjectless) "el equipo $body" else body}"
        } else null

        val notes = buildList {
            if (clean.contains("foto") || clean.contains("photo")) add(if (isEn) "Photographic evidence taken" else "Se tomó evidencia fotográfica")
            if (clean.contains("teams") || clean.contains("zoom") || clean.contains("bridge") || clean.contains("puente")) {
                add(if (isEn) "Communication with the remote engineer through the conference bridge" else "Comunicación con el ingeniero remoto por medio del puente de conferencia")
            }
        }.joinToString(". ").ifBlank { null }

        return AiSuggestion(
            matchedFault = FaultCatalog.findFaultById("no_power"),
            matchedComponents = emptyList(),
            waitingPart = waitingPart,
            remoteHands = RemoteHandsWork(
                diagnostic = diagnostic,
                actions = actions.distinct(),
                solution = solution,
                result = null,
                notes = notes
            ),
            sourceLabel = if (isEn) "Smart Local AI (J&J remote hands)" else "IA Local Inteligente (J&J manos remotas)",
            explanation = if (isEn) {
                "AI wrote the remote hands report: ${actions.size} action(s)${if (waitingPart != null) ", waiting for part" else ""}."
            } else {
                "La IA redactó el reporte de manos remotas: ${actions.size} acción(es)${if (waitingPart != null) ", esperando parte" else ""}."
            }
        )
    }

    suspend fun analyzeSmart(
        userNotes: String,
        lang: AppLanguage = AppLanguage.ES,
        cloudAiEndpoint: String = "",
        brand: EquipmentBrand = EquipmentBrand.HP,
        variant: Int = 0
    ): AiSuggestion = withContext(Dispatchers.IO) {
        val localResult = analyzeLocally(userNotes, lang, brand, variant)
        val endpoint = cloudAiEndpoint.trim()
        if (endpoint.isEmpty() || !endpoint.startsWith("https://")) {
            return@withContext localResult
        }

        try {
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 12000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }

            val payload = JSONObject().apply {
                put("notes", userNotes)
                put("language", lang.code)
                put("brand", brand.name)
                put("detectedFault", localResult.matchedFault.localizedTitle(lang))
                put("detectedComponents", JSONArray(localResult.matchedComponents.map { it.localizedName(lang) }))
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
            }

            if (conn.responseCode in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                fun str(key: String) = json.optString(key).takeIf { it.isNotBlank() }
                fun list(key: String): List<String>? {
                    val arr = json.optJSONArray(key) ?: return null
                    return (0 until arr.length()).mapNotNull { i -> arr.optString(i).takeIf { it.isNotBlank() } }.ifEmpty { null }
                }

                val remote = if (brand == EquipmentBrand.JJ) {
                    RemoteHandsWork(
                        diagnostic = str("diagnostic") ?: localResult.remoteHands?.diagnostic,
                        actions = list("actions") ?: localResult.remoteHands?.actions,
                        solution = str("solution") ?: localResult.remoteHands?.solution,
                        result = str("result") ?: localResult.remoteHands?.result,
                        notes = str("notes") ?: localResult.remoteHands?.notes
                    )
                } else null

                return@withContext localResult.copy(
                    customReportTitle = str("reportTitle") ?: localResult.customReportTitle,
                    customFaultDetail = str("faultDetail") ?: localResult.customFaultDetail,
                    customDiagnosis = str("diagnosis") ?: localResult.customDiagnosis,
                    customProcedureSteps = list("procedureSteps") ?: localResult.customProcedureSteps,
                    remoteHands = remote ?: localResult.remoteHands,
                    sourceLabel = "Cloud AI (Cloudflare Workers AI)",
                    explanation = if (lang == AppLanguage.EN) "Technical documentation optimized via Cloud AI." else "Redacción técnica optimizada con IA en la nube."
                )
            }
        } catch (_: Exception) {
            // Fallback local transparente
        }

        localResult
    }
}
