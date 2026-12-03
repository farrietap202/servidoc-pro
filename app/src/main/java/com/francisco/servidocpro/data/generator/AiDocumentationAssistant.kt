package com.francisco.servidocpro.data.generator

import com.francisco.servidocpro.data.catalog.FaultCatalog
import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.CidCause
import com.francisco.servidocpro.data.model.CidState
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
    val cidState: CidState = CidState(),
    val customReportTitle: String? = null,
    val customFaultDetail: String? = null,
    val customDiagnosis: String? = null,
    val customProcedureSteps: List<String>? = null,
    val sourceLabel: String = "IA Local Inteligente (Offline)",
    val explanation: String = ""
)

object AiDocumentationAssistant {

    private fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }

    private fun detectCidCause(clean: String): CidCause? {
        return when {
            listOf("bicho", "bichos", "insecto", "cucaracha", "hormiga", "plaga", "biolog", "insect", "pest", "cockroach", "ant").any { clean.contains(it) } ->
                CidCause.BIOLOGICAL_CONTAMINATION

            listOf("derrame", "liquido", "agua", "cafe", "mojado", "humedad", "sulfatacion", "corrosion", "liquid", "spill", "water", "coffee", "wet").any { clean.contains(it) } ->
                CidCause.LIQUID_SPILL

            listOf("golpe", "caida", "se cayo", "fractura", "quebro", "impacto", "dropped", "drop", "impact", "cracked", "broken by user").any { clean.contains(it) } &&
                (clean.contains("cid") || clean.contains("garantia") || clean.contains("dano ocasionado") || clean.contains("warranty") || clean.contains("caida") || clean.contains("golpe")) ->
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

    private fun extractExtraTechnicalSteps(clean: String, lang: AppLanguage): List<String> {
        val isEn = lang == AppLanguage.EN
        val extras = mutableListOf<String>()
        if (clean.contains("limpieza") || clean.contains("limpio") || clean.contains("polvo") || clean.contains("clean")) {
            extras.add(
                if (isEn) "Performed preventive internal cleaning and dust removal"
                else "Se realizó limpieza interna preventiva y remoción de polvo del equipo"
            )
        }
        if (clean.contains("pasta termica") || clean.contains("pasta") || clean.contains("thermal paste")) {
            extras.add(
                if (isEn) "Applied fresh high-conductivity thermal paste on the processor"
                else "Se aplicó nueva pasta térmica de alta conductividad en el procesador"
            )
        }
        if (clean.contains("bios") || clean.contains("firmware")) {
            extras.add(
                if (isEn) "Updated BIOS firmware to the latest official manufacturer version"
                else "Se actualizó el firmware BIOS a la última versión oficial del fabricante"
            )
        }
        if (clean.contains("driver") || clean.contains("controlador")) {
            extras.add(
                if (isEn) "Installed and updated official system drivers"
                else "Se instalaron y actualizaron los controladores oficiales del sistema"
            )
        }
        if (clean.contains("tatuado") || clean.contains("dmi") || clean.contains("tattoo")) {
            extras.add(
                if (isEn) "Configured DMI / system tattoo information"
                else "Se realizó la configuración de información DMI / tatuado del equipo"
            )
        }
        if (clean.contains("windows") || clean.contains("sistema operativo") || clean.contains("formateo") || clean.contains("reinstall")) {
            extras.add(
                if (isEn) "Restored and configured the operating system"
                else "Se realizó la restauración y configuración del sistema operativo"
            )
        }
        if (clean.contains("respaldo") || clean.contains("backup")) {
            extras.add(
                if (isEn) "Performed preventive backup of user data"
                else "Se efectuó respaldo preventivo de la información del usuario"
            )
        }
        if (clean.contains("bitlocker")) {
            extras.add(
                if (isEn) "Verified BitLocker encryption unlock status with the customer"
                else "Se validó el desbloqueo y estado de cifrado BitLocker con el cliente"
            )
        }
        if (clean.contains("estres") || clean.contains("temperatura") || clean.contains("stress")) {
            extras.add(
                if (isEn) "Executed stability and thermal monitoring stress tests under load"
                else "Se ejecutaron pruebas de estabilidad y monitoreo térmico bajo carga"
            )
        }
        return extras
    }

    fun analyzeLocally(userNotes: String, lang: AppLanguage = AppLanguage.ES): AiSuggestion {
        val isEn = lang == AppLanguage.EN
        val rawTrimmed = userNotes.trim()
        val clean = normalize(rawTrimmed)

        // 1. Identificar la falla reportada por el cliente (aplica incluso si hay CID)
        val scoredFaults = FaultCatalog.faults.map { fault ->
            var score = 0
            fault.keywords.forEach { kw ->
                val normKw = normalize(kw)
                if (clean.contains(normKw)) {
                    score += if (normKw.contains(" ")) 4 else 2
                }
            }
            if (clean.contains(normalize(fault.title)) || clean.contains(normalize(fault.titleEn))) score += 5
            fault to score
        }.sortedByDescending { it.second }

        val topMatch = scoredFaults.firstOrNull { it.second > 0 }
        val bestFault = topMatch?.first ?: FaultCatalog.findFaultById("no_power")

        // 2. Verificar si es un caso CID (manteniendo la falla reportada del cliente intacta)
        val cidCause = detectCidCause(clean)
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

        // 3. Detectar todos los componentes mencionados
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

        // 4. Detectar trabajo extenso / abierto
        val extraSteps = extractExtraTechnicalSteps(clean, lang)
        val isExtendedWork = extraSteps.isNotEmpty() || rawTrimmed.length >= 65 || topMatch == null

        if (!isExtendedWork) {
            val explanation = if (isEn) {
                "Detected standard issue \"${bestFault.titleEn}\" with ${finalComponents.size} component(s). Standard template applied."
            } else {
                "Detecté la falla estándar \"${bestFault.title}\" con ${finalComponents.size} componente(s). Se aplicó la plantilla fija estándar."
            }
            return AiSuggestion(
                matchedFault = bestFault,
                matchedComponents = finalComponents,
                sourceLabel = if (isEn) "Smart Local AI (Standard Template)" else "IA Local Inteligente (Plantilla Fija)",
                explanation = explanation
            )
        }

        val steps = mutableListOf<String>()
        if (finalComponents.size == 1) {
            val c = finalComponents.first()
            steps.add(if (isEn) "Removed ${c.removedPhrase(lang)}" else "Se desmontó ${c.removedPhrase(lang)}")
            steps.add(if (isEn) "Installed ${c.installedPhrase(lang)}" else "Se instaló ${c.installedPhrase(lang)}")
        } else if (finalComponents.size > 1) {
            val names = finalComponents.map { it.localizedName(lang).lowercase() }
            val conj = if (isEn) " and " else " y "
            val joined = if (names.size == 2) "${names[0]}$conj${names[1]}"
            else names.dropLast(1).joinToString(", ") + conj + names.last()
            steps.add(if (isEn) "Removed the faulty components ($joined)" else "Se desmontaron los componentes defectuosos ($joined)")
            steps.add(if (isEn) "Installed the new components ($joined)" else "Se instalaron los nuevos componentes ($joined)")
        } else {
            steps.add(if (isEn) "Performed comprehensive technical inspection and diagnostics" else "Se realizó diagnóstico técnico integral e inspección del equipo")
        }

        steps.addAll(extraSteps)
        steps.add(if (isEn) "Conducted comprehensive functional testing" else "Se llevaron a cabo pruebas completas de funcionamiento")
        steps.add(bestFault.localizedVerificationStep(lang))

        val formattedNote = rawTrimmed.replaceFirstChar { it.uppercase() }.trimEnd('.')
        val customDetail = if (topMatch == null || rawTrimmed.length >= 65) formattedNote else null
        val customDiagnosis = if (topMatch == null) {
            if (isEn) "Technical inspection confirms the reported condition ($formattedNote) and defines the corrective intervention"
            else "Tras la inspección técnica se confirma la condición reportada ($formattedNote) y se define la intervención correctiva correspondiente"
        } else null

        val explanation = if (isEn) {
            "Open mode applied: detected \"${bestFault.titleEn}\", ${finalComponents.size} component(s) and ${extraSteps.size} extra task(s), keeping exact template formatting."
        } else {
            "Modo abierto aplicado: detecté \"${bestFault.title}\", ${finalComponents.size} componente(s) y ${extraSteps.size} tarea(s) adicional(es), manteniendo el formato exacto."
        }

        return AiSuggestion(
            matchedFault = bestFault,
            matchedComponents = finalComponents,
            customFaultDetail = customDetail,
            customDiagnosis = customDiagnosis,
            customProcedureSteps = steps.distinct(),
            sourceLabel = if (isEn) "Smart Local AI (Extended Work)" else "IA Local Inteligente (Trabajo Extenso)",
            explanation = explanation
        )
    }

    suspend fun analyzeSmart(
        userNotes: String,
        lang: AppLanguage = AppLanguage.ES,
        cloudAiEndpoint: String = ""
    ): AiSuggestion = withContext(Dispatchers.IO) {
        val localResult = analyzeLocally(userNotes, lang)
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
                put("detectedFault", localResult.matchedFault.localizedTitle(lang))
                put("detectedComponents", JSONArray(localResult.matchedComponents.map { it.localizedName(lang) }))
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
