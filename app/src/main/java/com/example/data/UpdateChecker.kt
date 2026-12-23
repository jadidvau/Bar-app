package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val tagName: String,
    val title: String,
    val releaseNotes: String,
    val publishedAt: String,
    val downloadUrl: String
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(val info: AppUpdateInfo) : UpdateCheckResult()
    data class UpToDate(val latestInfo: AppUpdateInfo? = null) : UpdateCheckResult()
    data class OfflineOrError(val message: String) : UpdateCheckResult()
}

object UpdateChecker {
    private const val USER_AGENT = "BD-Bar-Council-Prep-App/${AppVersion.APP_VERSION}"

    suspend fun checkForUpdates(
        dismissedTag: String,
        dismissedPublishedAt: String,
        manualCheck: Boolean
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val raw = httpGet(AppVersion.RELEASES_LATEST_API_URL)
            ?: return@withContext UpdateCheckResult.OfflineOrError(
                "Unable to check for updates right now. Please check your internet connection."
            )
        val info = runCatching { parseReleaseJson(raw) }.getOrNull()
            ?: return@withContext UpdateCheckResult.OfflineOrError(
                "Could not read release information from GitHub."
            )

        val isSemverNewer = isNewerSemver(info.tagName, AppVersion.APP_VERSION)
        val isDifferentPublished = info.publishedAt.isNotBlank() && info.publishedAt != dismissedPublishedAt
        val isAlreadyDismissed = info.publishedAt.isNotBlank() &&
            info.publishedAt == dismissedPublishedAt &&
            info.tagName == dismissedTag

        val shouldShow = when {
            isSemverNewer && (manualCheck || !isAlreadyDismissed) -> true
            manualCheck && isDifferentPublished -> true
            !manualCheck && dismissedPublishedAt.isNotBlank() && isDifferentPublished && !isAlreadyDismissed -> true
            else -> false
        }

        if (shouldShow) {
            UpdateCheckResult.UpdateAvailable(info)
        } else {
            UpdateCheckResult.UpToDate(info)
        }
    }

    private fun parseReleaseJson(raw: String): AppUpdateInfo {
        val obj = JSONObject(raw)
        val tag = obj.optString("tag_name", "latest").trim().ifBlank { "latest" }
        val name = obj.optString("name", "BD Bar Council & Job Prep ($tag)").trim()
        val body = obj.optString("body", "").trim()
        val publishedAt = obj.optString("published_at", "").trim()
        val assets = obj.optJSONArray("assets")
        var apkUrl = AppVersion.LATEST_APK_DOWNLOAD_URL
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val assetName = asset.optString("name", "")
                val dl = asset.optString("browser_download_url", "")
                if (assetName.endsWith(".apk", ignoreCase = true) && dl.startsWith("https://")) {
                    apkUrl = dl
                    break
                }
            }
        }
        return AppUpdateInfo(
            tagName = tag,
            title = name,
            releaseNotes = body.ifBlank { "Latest Android APK build with improvements and bug fixes." },
            publishedAt = publishedAt,
            downloadUrl = apkUrl
        )
    }

    private fun isNewerSemver(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = extractSemverParts(remoteTag) ?: return false
        val currentParts = extractSemverParts(currentVersion) ?: return false
        for (i in 0 until 3) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r > c
        }
        return false
    }

    private fun extractSemverParts(raw: String): List<Int>? {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        val match = Regex("""^(\d+)\.(\d+)(?:\.(\d+))?""").find(cleaned) ?: return null
        return listOf(
            match.groupValues[1].toIntOrNull() ?: 0,
            match.groupValues[2].toIntOrNull() ?: 0,
            match.groupValues[3].toIntOrNull() ?: 0
        )
    }

    private fun httpGet(urlString: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 12000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", USER_AGENT)
            }
            if (conn.responseCode in 200..299) {
                BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            } else null
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}
