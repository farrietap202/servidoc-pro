package com.francisco.servidocpro.data.prefs

import android.content.Context
import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.EquipmentBrand
import com.francisco.servidocpro.data.model.SignatureStroke
import com.francisco.servidocpro.data.model.ThemeMode

class AppPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("servidoc_pro_prefs", Context.MODE_PRIVATE)

    var language: AppLanguage
        get() {
            val saved = prefs.getString(KEY_LANGUAGE, AppLanguage.ES.name)
            return AppLanguage.entries.firstOrNull { it.name == saved } ?: AppLanguage.ES
        }
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value.name).apply()

    var technicianName: String
        get() = prefs.getString(KEY_TECHNICIAN, DEFAULT_TECHNICIAN) ?: DEFAULT_TECHNICIAN
        set(value) = prefs.edit().putString(KEY_TECHNICIAN, value.trim().ifBlank { DEFAULT_TECHNICIAN }).apply()

    var themeMode: ThemeMode
        get() {
            val saved = prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name)
            return ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
        }
        set(value) = prefs.edit().putString(KEY_THEME, value.name).apply()

    var defaultBrand: EquipmentBrand
        get() {
            val saved = prefs.getString(KEY_BRAND, EquipmentBrand.HP.name)
            return EquipmentBrand.entries.firstOrNull { it.name == saved } ?: EquipmentBrand.HP
        }
        set(value) = prefs.edit().putString(KEY_BRAND, value.name).apply()

    var githubRepo: String
        get() = prefs.getString(KEY_GITHUB_REPO, DEFAULT_GITHUB_REPO) ?: DEFAULT_GITHUB_REPO
        set(value) = prefs.edit().putString(KEY_GITHUB_REPO, value.trim()).apply()

    var cloudAiEndpoint: String
        get() = prefs.getString(KEY_CLOUD_AI, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CLOUD_AI, value.trim()).apply()

    /** Firma del técnico guardada (se reutiliza en todas las boletas J&J). */
    var techSignature: Triple<List<SignatureStroke>, Float, Float>
        get() = decodeSignature(prefs.getString(KEY_TECH_SIGNATURE, "") ?: "")
        set(value) = prefs.edit().putString(KEY_TECH_SIGNATURE, encodeSignature(value.first, value.second, value.third)).apply()

    companion object {
        fun encodeSignature(strokes: List<SignatureStroke>, w: Float, h: Float): String {
            if (strokes.isEmpty()) return ""
            return "$w,$h#" + strokes.joinToString("|") { s ->
                s.points.joinToString(";") { "${it.first.toInt()},${it.second.toInt()}" }
            }
        }

        fun decodeSignature(raw: String): Triple<List<SignatureStroke>, Float, Float> {
            if (raw.isBlank() || !raw.contains("#")) return Triple(emptyList(), 1f, 1f)
            return try {
                val (size, body) = raw.split("#", limit = 2)
                val (w, h) = size.split(",").map { it.toFloat() }
                val strokes = body.split("|").mapNotNull { part ->
                    val pts = part.split(";").mapNotNull { p ->
                        val xy = p.split(",")
                        if (xy.size == 2) (xy[0].toFloatOrNull() ?: return@mapNotNull null) to (xy[1].toFloatOrNull() ?: return@mapNotNull null) else null
                    }
                    if (pts.size >= 2) SignatureStroke(pts) else null
                }
                Triple(strokes, w, h)
            } catch (_: Exception) {
                Triple(emptyList(), 1f, 1f)
            }
        }


        const val DEFAULT_TECHNICIAN = "Francisco Arrieta Parajeles"
        const val DEFAULT_GITHUB_REPO = "farrietap202/servidoc-pro"

        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_TECHNICIAN = "technician_name"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_BRAND = "default_brand"
        private const val KEY_GITHUB_REPO = "github_repo"
        private const val KEY_CLOUD_AI = "cloud_ai_endpoint"
        private const val KEY_TECH_SIGNATURE = "tech_signature"
    }
}
