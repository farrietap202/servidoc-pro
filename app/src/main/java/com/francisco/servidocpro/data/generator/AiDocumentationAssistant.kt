package com.francisco.servidocpro.data.generator

import com.francisco.servidocpro.data.catalog.FaultCatalog
import com.francisco.servidocpro.data.model.FaultTemplate
import com.francisco.servidocpro.data.model.LaptopComponent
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
    val customReportTitle: String? = null,
    val customFaultDetail: String? = null,
    val customDiagnosis: String? = null,
    val customProcedureSteps: List<String>? = null,
    val customClientConfirmation: String? = null,
    val sourceLabel: String = "IA Local Inteligente (Offline)",
    val explanation: String = ""
)

/**
 * Asistente de IA híbrido 100% gratuito:
 * 1) Motor local inteligente (offline, instantáneo):
 *    - Prioriza detección de CID (daño ocasionado por derrame de líquido / anulación de garantía).
 *    - Detecta fallas estándar y todos los componentes mencionados.
 *    - Para trabajos extensos o personalizados (múltiples tareas como limpieza, pasta térmica,
 *      BIOS, drivers, tatuado, respaldos, pruebas específicas), construye automáticamente pasos
 *      técnicos completos manteniendo siempre la estructura exacta de la plantilla lista para copiar.
 * 2) Modo IA en la nube (opcional): si se configura un endpoint gratuito (ej. Cloudflare Workers AI).
 */
object AiDocumentationAssistant {

    private fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }

    private fun isCidDescription(clean: String): Boolean {
        val cidSignals = listOf(
            "cid", "derrame", "liquido", "agua", "cafe", "mojado", "humedad",
            "sulfatacion", "corrosion", "anula garantia", "dano ocasionado",
            "dano inducido", "no se cambia", "no cubre garantia"
        )
        return cidSignals.any { clean.contains(it) }
    }

    private fun extractExtraTechnicalSteps(clean: String): List<String> {
        val extras = mutableListOf<String>()
        if (clean.contains("limpieza") || clean.contains("limpio") || clean.contains("polvo")) {
            extras.add("Se realizó limpieza interna preventiva y remoción de polvo del equipo")
        }
        if (clean.contains("pasta termica") || clean.contains("pasta")) {
            extras.add("Se aplicó nueva pasta térmica de alta conductividad en el procesador")
        }
        if (clean.contains("bios") || clean.contains("firmware")) {
            extras.add("Se actualizó el firmware BIOS a la última versión oficial del fabricante")
        }
        if (clean.contains("driver") || clean.contains("controlador")) {
            extras.add("Se instalaron y actualizaron los controladores oficiales del sistema")
        }
        if (clean.contains("tatuado") || clean.contains("dmi") || clean.contains("serial")) {
            extras.add("Se realizó la configuración de información DMI / tatuado del equipo")
        }
        if (clean.contains("windows") || clean.contains("sistema operativo") || clean.contains("formateo")) {
            extras.add("Se realizó la restauración y configuración del sistema operativo")
        }
        if (clean.contains("respaldo") || clean.contains("backup")) {
            extras.add("Se efectuó respaldo preventivo de la información del usuario")
        }
        if (clean.contains("bitlocker") || clean.contains("clave")) {
            extras.add("Se validó el desbloqueo y estado de cifrado BitLocker con el cliente")
        }
        if (clean.contains("estres") || clean.contains("temperatura") || clean.contains("termica")) {
            extras.add("Se ejecutaron pruebas de estabilidad y monitoreo térmico bajo carga")
        }
        return extras
    }

    fun analyzeLocally(userNotes: String): AiSuggestion {
        val rawTrimmed = userNotes.trim()
        val clean = normalize(rawTrimmed)

        // 1. Prioridad máxima: CID (Daño ocasionado por derrame de líquido)
        if (isCidDescription(clean)) {
            val cidFault = FaultCatalog.findFaultById("cid_liquid_damage")
            val customDetail = if (rawTrimmed.length > 55) {
                "Se evidencia daño ocasionado por derrame de líquido (CID): ${rawTrimmed.replaceFirstChar { it.uppercase() }}"
            } else null
            return AiSuggestion(
                matchedFault = cidFault,
                matchedComponents = emptyList(),
                customFaultDetail = customDetail,
                customClientConfirmation = cidFault.defaultClientConfirmation,
                sourceLabel = "IA Local Inteligente (CID Detectado)",
                explanation = "Se detectó CID por derrame de líquido. Se aplicó la plantilla estándar de anulación de garantía sin cambio de partes."
            )
        }

        // 2. Puntuar fallas del catálogo por coincidencia de palabras clave
        val scoredFaults = FaultCatalog.faults
            .filter { it.id != "cid_liquid_damage" }
            .map { fault ->
                var score = 0
                fault.keywords.forEach { kw ->
                    val normKw = normalize(kw)
                    if (clean.contains(normKw)) {
                        score += if (normKw.contains(" ")) 4 else 2
                    }
                }
                if (clean.contains(normalize(fault.title))) score += 5
                fault to score
            }.sortedByDescending { it.second }

        val topMatch = scoredFaults.firstOrNull { it.second > 0 }
        val bestFault = topMatch?.first ?: FaultCatalog.findFaultById("no_power")

        // 3. Detectar todos los componentes mencionados en la descripción
        val detectedComponents = FaultCatalog.components.filter { comp ->
            comp.keywords.any { kw -> clean.contains(normalize(kw)) }
        }

        val finalComponents = if (detectedComponents.isNotEmpty()) {
            detectedComponents
        } else if (topMatch != null) {
            FaultCatalog.getDefaultComponentsFor(bestFault)
        } else {
            emptyList()
        }

        // 4. Detectar acciones adicionales o trabajo extenso para redactar pasos abiertos manteniendo la plantilla
        val extraSteps = extractExtraTechnicalSteps(clean)
        val isExtendedWork = extraSteps.isNotEmpty() || rawTrimmed.length >= 65 || topMatch == null

        if (!isExtendedWork) {
            val explanation = buildString {
                append("Detecté la falla estándar \"${bestFault.title}\"")
                if (finalComponents.isNotEmpty()) {
                    append(" y ${finalComponents.size} componente(s): ")
                    append(finalComponents.joinToString(", ") { it.shortName })
                    append(".")
                } else {
                    append(" sin reemplazo de piezas físicas.")
                }
                append(" Se aplicó la plantilla fija estándar.")
            }
            return AiSuggestion(
                matchedFault = bestFault,
                matchedComponents = finalComponents,
                sourceLabel = "IA Local Inteligente (Plantilla Fija)",
                explanation = explanation
            )
        }

        // Modo abierto para trabajos extensos o casos personalizados manteniendo 100% la estructura de la plantilla
        val steps = mutableListOf<String>()
        if (finalComponents.size == 1) {
            val c = finalComponents.first()
            steps.add("Se desmontó ${c.removedPhrase()}")
            steps.add("Se instaló ${c.installedPhrase()}")
        } else if (finalComponents.size > 1) {
            val names = finalComponents.map { it.name.lowercase() }
            val joined = if (names.size == 2) {
                "${names[0]} y ${names[1]}"
            } else {
                names.dropLast(1).joinToString(", ") + " y " + names.last()
            }
            steps.add("Se desmontaron los componentes defectuosos ($joined)")
            steps.add("Se instalaron los nuevos componentes ($joined)")
        } else {
            steps.add("Se realizó diagnóstico técnico integral e inspección del equipo")
        }

        steps.addAll(extraSteps)
        steps.add("Se llevaron a cabo pruebas completas de funcionamiento")
        steps.add(bestFault.verificationStep)

        val formattedNote = rawTrimmed.replaceFirstChar { it.uppercase() }.trimEnd('.')
        val customDetail = if (topMatch == null || rawTrimmed.length >= 65) {
            formattedNote
        } else {
            null
        }
        val customDiagnosis = if (topMatch == null) {
            "Tras la inspección técnica se confirma la condición reportada ($formattedNote) y se define la intervención correctiva correspondiente"
        } else {
            null
        }

        val explanation = buildString {
            append("Modo abierto aplicado: detecté \"${bestFault.title}\"")
            if (finalComponents.isNotEmpty()) {
                append(", ${finalComponents.size} componente(s)")
            }
            if (extraSteps.isNotEmpty()) {
                append(" y ${extraSteps.size} tarea(s) adicional(es)")
            }
            append(", manteniendo el formato exacto de tu plantilla.")
        }

        return AiSuggestion(
            matchedFault = bestFault,
            matchedComponents = finalComponents,
            customFaultDetail = customDetail,
            customDiagnosis = customDiagnosis,
            customProcedureSteps = steps.distinct(),
            sourceLabel = "IA Local Inteligente (Trabajo Extenso / Abierto)",
            explanation = explanation
        )
    }

    /**
     * Si se configura un endpoint gratuito de IA (Cloudflare Worker / compatible),
     * intenta enriquecer la redacción para casos especiales; si no hay red o endpoint,
     * usa instantáneamente el motor local inteligente.
     */
    suspend fun analyzeSmart(
        userNotes: String,
        cloudAiEndpoint: String = ""
    ): AiSuggestion = withContext(Dispatchers.IO) {
        val localResult = analyzeLocally(userNotes)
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
                put("detectedFault", localResult.matchedFault.title)
                put("detectedComponents", JSONArray(localResult.matchedComponents.map { it.name }))
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
            }

            if (conn.responseCode in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val report = json.optString("reportTitle").takeIf { it.isNotBlank() }
                val detail = json.optString("faultDetail").takeIf { it.isNotBlank() }
                val diag = json.optString("diagnosis").takeIf { it.isNotBlank() }
                val stepsJson = json.optJSONArray("procedureSteps")
                val steps = if (stepsJson != null && stepsJson.length() > 0) {
                    (0 until stepsJson.length()).mapNotNull { i ->
                        stepsJson.optString(i).takeIf { it.isNotBlank() }
                    }
                } else null

                return@withContext localResult.copy(
                    customReportTitle = report,
                    customFaultDetail = detail,
                    customDiagnosis = diag,
                    customProcedureSteps = steps,
                    sourceLabel = "IA en la Nube (Cloudflare Workers AI)",
                    explanation = "Redacción técnica optimizada con IA en la nube manteniendo el formato estándar."
                )
            }
        } catch (_: Exception) {
            // Fallback transparente al motor local
        }

        localResult
    }
}
