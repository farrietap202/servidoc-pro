package com.francisco.servidocpro.data.prefs

import android.content.Context
import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.EquipmentBrand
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

    companion object {
        const val DEFAULT_TECHNICIAN = "Francisco Arrieta Parajeles"
        const val DEFAULT_GITHUB_REPO = "farrietap202/servidoc-pro"

        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_TECHNICIAN = "technician_name"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_BRAND = "default_brand"
        private const val KEY_GITHUB_REPO = "github_repo"
        private const val KEY_CLOUD_AI = "cloud_ai_endpoint"
    }
}
