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
    val sourceLabel: String = "IA Local Inteligente (Offline)",
    val explanation: String = ""
)

/**
 * Asistente de IA híbrido 100% gratuito:
 * 1) Motor local inteligente (offline, instantáneo): analiza notas en lenguaje natural en español,
 *    detecta automáticamente la falla estándar del catálogo y todos los componentes mencionados,
 *    manteniendo 100% la consistencia de las plantillas fijas.
 * 2) Modo IA en la nube (opcional): si el usuario configura un endpoint gratuito (por ejemplo,
 *    un Cloudflare Worker con Workers AI), redacta casos atípicos personalizados en tono técnico.
 */
object AiDocumentationAssistant {

    private fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }

    fun analyzeLocally(userNotes: String): AiSuggestion {
        val clean = normalize(userNotes)

        // 1. Puntuar fallas del catálogo por coincidencia de palabras clave
        val scoredFaults = FaultCatalog.faults.map { fault ->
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

        val bestFault = scoredFaults.firstOrNull { it.second > 0 }?.first
            ?: FaultCatalog.findFaultById("no_power")

        // 2. Detectar todos los componentes mencionados en la descripción
        val detectedComponents = FaultCatalog.components.filter { comp ->
            comp.keywords.any { kw -> clean.contains(normalize(kw)) }
        }

        val finalComponents = if (detectedComponents.isNotEmpty()) {
            detectedComponents
        } else {
            FaultCatalog.getDefaultComponentsFor(bestFault)
        }

        val explanation = buildString {
            append("Detecté la falla estándar \"${bestFault.title}\"")
            if (finalComponents.isNotEmpty()) {
                append(" y ${finalComponents.size} componente(s): ")
                append(finalComponents.joinToString(", ") { it.shortName })
                append(".")
            } else {
                append(" sin reemplazo de piezas físicas.")
            }
            append(" Se aplicó la plantilla estandarizada para mantener consistencia.")
        }

        return AiSuggestion(
            matchedFault = bestFault,
            matchedComponents = finalComponents,
            sourceLabel = "IA Local Inteligente (Gratis / Offline)",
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
