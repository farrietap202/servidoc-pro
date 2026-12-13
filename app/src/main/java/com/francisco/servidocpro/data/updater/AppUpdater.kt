package com.francisco.servidocpro.data.updater

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val versionTag: String,
    val releaseName: String,
    val releaseNotes: String,
    val apkDownloadUrl: String?,
    val isNewer: Boolean
)

sealed class UpdateCheckResult {
    data class Available(val release: ReleaseInfo) : UpdateCheckResult()
    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

object AppUpdater {

    /**
     * Compara dos versiones semánticas (ej. "1.0.0" vs "v1.1.0" o "1.0.8-beta.2").
     * Retorna > 0 si remoteVersion es mayor que currentVersion.
     * Una beta es menor que la versión estable con el mismo número (1.0.8-beta.3 < 1.0.8);
     * entre betas se compara el número final (beta.2 > beta.1). "-debug" se ignora.
     */
    fun compareVersions(remoteVersion: String, currentVersion: String): Int {
        val remoteParts = parseVersionNumbers(remoteVersion)
        val currentParts = parseVersionNumbers(currentVersion)
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r.compareTo(c)
        }
        return betaNumber(remoteVersion).compareTo(betaNumber(currentVersion))
    }

    private fun parseVersionNumbers(raw: String): List<Int> {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V").substringBefore("-")
        return cleaned.split(".").map { it.toIntOrNull() ?: 0 }
    }

    /** Número de beta ("1.0.8-beta.2" → 2); una versión estable cuenta como la mayor. */
    private fun betaNumber(raw: String): Int {
        val match = Regex("""-beta\.?(\d*)""", RegexOption.IGNORE_CASE).find(raw)
            ?: return Int.MAX_VALUE
        return match.groupValues[1].toIntOrNull() ?: 0
    }

    fun isBetaTag(tag: String): Boolean = tag.contains("-beta", ignoreCase = true)

    /**
     * Del listado de /releases elige la versión más nueva del canal indicado:
     * "beta" → solo etiquetas con -beta; "stable" → solo etiquetas sin -beta.
     */
    fun pickLatestForChannel(releases: JSONArray, channel: String): JSONObject? {
        val wantBeta = channel.equals("beta", ignoreCase = true)
        var best: JSONObject? = null
        for (i in 0 until releases.length()) {
            val rel = releases.optJSONObject(i) ?: continue
            if (rel.optBoolean("draft", false)) continue
            val tag = rel.optString("tag_name", "")
            if (tag.isBlank() || isBetaTag(tag) != wantBeta) continue
            if (best == null || compareVersions(tag, best.optString("tag_name")) > 0) best = rel
        }
        return best
    }

    suspend fun checkForUpdates(
        githubRepo: String,
        currentVersion: String,
        channel: String = "stable"
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val repo = githubRepo.trim().removePrefix("https://github.com/").trim('/')
        if (!repo.contains("/")) {
            return@withContext UpdateCheckResult.Error(
                "Configura el repositorio GitHub en formato usuario/repositorio."
            )
        }

        try {
            val isBeta = channel.equals("beta", ignoreCase = true)
            val apiUrl = if (isBeta) "https://api.github.com/repos/$repo/releases?per_page=30"
            else "https://api.github.com/repos/$repo/releases/latest"
            val conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 10000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "ServiDocPro-Android-Updater")
            }

            if (conn.responseCode == 404) {
                return@withContext UpdateCheckResult.UpToDate(currentVersion)
            }
            if (conn.responseCode !in 200..299) {
                return@withContext UpdateCheckResult.Error(
                    "No se pudo consultar actualizaciones (HTTP ${conn.responseCode})."
                )
            }

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = if (isBeta) {
                pickLatestForChannel(JSONArray(body), channel)
                    ?: return@withContext UpdateCheckResult.UpToDate(currentVersion)
            } else JSONObject(body)
            val tagName = json.optString("tag_name", currentVersion)
            val releaseName = json.optString("name", tagName)
            val notes = json.optString("body", "Mejoras de estabilidad y nuevas funciones.")

            var apkUrl: String? = null
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url")
                        break
                    }
                }
            }

            val isNewer = compareVersions(tagName, currentVersion) > 0
            if (isNewer && !apkUrl.isNullOrBlank()) {
                UpdateCheckResult.Available(
                    ReleaseInfo(
                        versionTag = tagName,
                        releaseName = releaseName,
                        releaseNotes = notes,
                        apkDownloadUrl = apkUrl,
                        isNewer = true
                    )
                )
            } else {
                UpdateCheckResult.UpToDate(currentVersion)
            }
        } catch (e: Exception) {
            UpdateCheckResult.Error(
                "Error de conexión al buscar actualizaciones: ${e.localizedMessage ?: "sin internet"}"
            )
        }
    }

    suspend fun downloadAndInstallApk(
        context: Context,
        downloadUrl: String,
        onProgress: (Int) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val apkFile = File(updatesDir, "ServiDocPro-update.apk")

            val conn = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = 15000
                readTimeout = 30000
                setRequestProperty("User-Agent", "ServiDocPro-Android-Updater")
            }

            if (conn.responseCode !in 200..299) {
                return@withContext Result.failure(IllegalStateException("Error al descargar APK (HTTP ${conn.responseCode})"))
            }

            val totalBytes = conn.contentLengthLong
            conn.inputStream.use { input ->
                FileOutputStream(apkFile).use { output ->
                    val buffer = ByteArray(8192)
                    var downloaded = 0L
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0) {
                            onProgress(((downloaded * 100) / totalBytes).toInt().coerceIn(0, 100))
                        }
                    }
                }
            }

            onProgress(100)

            withContext(Dispatchers.Main) {
                val apkUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile
                )
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(apkUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(installIntent)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
