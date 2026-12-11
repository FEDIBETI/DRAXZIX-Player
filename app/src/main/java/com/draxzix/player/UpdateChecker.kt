package com.draxzix.player

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

internal data class DraxzixUpdate(
    val version: String,
    val releaseNotes: String,
    val releaseUrl: String,
    val apkUrl: String?
)

internal sealed class UpdateCheckResult {
    data class Available(val update: DraxzixUpdate) : UpdateCheckResult()
    data object UpToDate : UpdateCheckResult()
    data class Failed(val message: String) : UpdateCheckResult()
}

internal suspend fun checkForDraxzixUpdate(context: Context): UpdateCheckResult =
    withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val currentVersion = context.packageManager
                .getPackageInfo(context.packageName, 0).versionName.orEmpty()
            connection = (URL(
                "https://api.github.com/repos/FEDIBETI/DRAXZIX-Player/releases/latest"
            ).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "DRAXZIX-Player-Update-Checker")
            }

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                return@withContext UpdateCheckResult.Failed(
                    "GitHub returned HTTP ${connection.responseCode}."
                )
            }

            val payload = connection.inputStream.bufferedReader().use { it.readText() }
            val release = JSONObject(payload)
            if (release.optBoolean("draft", false) || release.optBoolean("prerelease", false)) {
                return@withContext UpdateCheckResult.UpToDate
            }

            val tag = release.optString("tag_name").trim()
            val latestVersion = tag.removePrefix("v").removePrefix("V")
            if (latestVersion.isBlank() || compareVersions(latestVersion, currentVersion) <= 0) {
                return@withContext UpdateCheckResult.UpToDate
            }

            val assets = release.optJSONArray("assets")
            var apkUrl: String? = null
            if (assets != null) {
                for (index in 0 until assets.length()) {
                    val asset = assets.optJSONObject(index) ?: continue
                    val name = asset.optString("name")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url").takeIf { it.startsWith("https://") }
                        if (apkUrl != null) break
                    }
                }
            }

            UpdateCheckResult.Available(
                DraxzixUpdate(
                    version = latestVersion,
                    releaseNotes = release.optString("body").ifBlank { "No release notes were provided." },
                    releaseUrl = release.optString("html_url"),
                    apkUrl = apkUrl
                )
            )
        } catch (error: Exception) {
            UpdateCheckResult.Failed(error.message ?: "Unable to check for updates.")
        } finally {
            connection?.disconnect()
        }
    }

private fun compareVersions(first: String, second: String): Int {
    fun parts(value: String): List<Int> =
        Regex("\\d+").findAll(value).mapNotNull { it.value.toIntOrNull() }.toList()

    val left = parts(first)
    val right = parts(second)
    for (index in 0 until maxOf(left.size, right.size)) {
        val a = left.getOrElse(index) { 0 }
        val b = right.getOrElse(index) { 0 }
        if (a != b) return a.compareTo(b)
    }
    return 0
}
