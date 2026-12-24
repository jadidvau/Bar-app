package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val tagName: String,
    val title: String,
    val releaseNotes: String,
    val publishedAt: String,
    val downloadUrl: String,
    val buildNumber: Int = 0
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(val info: AppUpdateInfo) : UpdateCheckResult()
    data class UpToDate(val latestInfo: AppUpdateInfo? = null) : UpdateCheckResult()
    data class OfflineOrError(val message: String) : UpdateCheckResult()
}

private sealed class FetchResult {
    data class Ok(val body: String) : FetchResult()
    data class HttpError(val code: Int) : FetchResult()
    data class NetworkError(val reason: String) : FetchResult()
}

object UpdateChecker {
    private val userAgent: String get() = "BD-Bar-Council-Prep-App/${AppVersion.APP_VERSION}"

    suspend fun checkForUpdates(
        dismissedTag: String,
        dismissedPublishedAt: String,
        manualCheck: Boolean
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        // 1. Primary check: GitHub Releases API
        val primary = httpGet(
            urlString = AppVersion.RELEASES_LATEST_API_URL,
            accept = "application/vnd.github+json"
        )
        var parsedInfo: AppUpdateInfo? = null
        var primaryFailureReason: String? = null

        when (primary) {
            is FetchResult.Ok -> {
                parsedInfo = runCatching { parseReleaseJson(primary.body) }.getOrNull()
                if (parsedInfo == null) {
                    primaryFailureReason = "Could not parse release JSON from GitHub API."
                }
            }
            is FetchResult.HttpError -> {
                primaryFailureReason = formatHttpError(primary.code)
            }
            is FetchResult.NetworkError -> {
                primaryFailureReason = primary.reason
            }
        }

        // 2. Fallback check: raw public/version.json (cache-busted) if API failed or returned 403/404
        if (parsedInfo == null) {
            val cacheBustedUrl = "${AppVersion.VERSION_JSON_FALLBACK_URL}?t=${System.currentTimeMillis()}"
            when (val fallback = httpGet(urlString = cacheBustedUrl, accept = "application/json")) {
                is FetchResult.Ok -> {
                    parsedInfo = runCatching { parseFallbackVersionJson(fallback.body) }.getOrNull()
                    if (parsedInfo == null && primaryFailureReason == null) {
                        primaryFailureReason = "Could not parse version.json fallback file."
                    }
                }
                is FetchResult.HttpError -> {
                    if (primary is FetchResult.HttpError) {
                        // Prefer the clearest primary HTTP code message (e.g., 403 rate limit or 404 private/no release)
                        primaryFailureReason = formatHttpError(primary.code)
                    } else {
                        primaryFailureReason = formatHttpError(fallback.code)
                    }
                }
                is FetchResult.NetworkError -> {
                    if (primaryFailureReason == null) {
                        primaryFailureReason = fallback.reason
                    }
                }
            }
        }

        val info = parsedInfo ?: return@withContext UpdateCheckResult.OfflineOrError(
            primaryFailureReason ?: "Network error: check internet connection."
        )

        val remoteBuild = info.buildNumber.takeIf { it > 0 } ?: extractBuildFromTag(info.tagName)
        val isSemverNewer = isNewerSemver(info.tagName, AppVersion.APP_VERSION)
        val isBuildNewer = remoteBuild > 0 && AppVersion.APP_BUILD >= 0 && remoteBuild > AppVersion.APP_BUILD &&
            !isOlderSemver(info.tagName, AppVersion.APP_VERSION)
        val isVersionNewer = isSemverNewer || (AppVersion.APP_BUILD > 0 && isBuildNewer)

        val isDifferentPublished = info.publishedAt.isNotBlank() && info.publishedAt != dismissedPublishedAt
        val isAlreadyDismissed = (info.tagName == dismissedTag && info.tagName != "latest") ||
            (info.publishedAt.isNotBlank() && info.publishedAt == dismissedPublishedAt && info.tagName == dismissedTag)

        val shouldShow = when {
            isVersionNewer && (manualCheck || !isAlreadyDismissed) -> true
            manualCheck && info.tagName == "latest" && isDifferentPublished -> true
            !manualCheck && info.tagName == "latest" && dismissedPublishedAt.isNotBlank() && isDifferentPublished && !isAlreadyDismissed -> true
            else -> false
        }

        if (shouldShow) {
            UpdateCheckResult.UpdateAvailable(info)
        } else {
            UpdateCheckResult.UpToDate(info)
        }
    }

    private fun formatHttpError(code: Int): String = when (code) {
        404 -> "HTTP 404: Repository may be private or no release published yet."
        403 -> "HTTP 403: GitHub rate limit reached — try again in a few minutes."
        429 -> "HTTP 429: Too many requests to GitHub — try again shortly."
        else -> "HTTP $code: GitHub returned an error while checking for updates."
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
            downloadUrl = apkUrl,
            buildNumber = extractBuildFromTag(tag)
        )
    }

    private fun parseFallbackVersionJson(raw: String): AppUpdateInfo {
        val obj = JSONObject(raw)
        val version = obj.optString("version", "").trim()
        val build = obj.optInt("build", 0)
        val tag = obj.optString("tag", if (version.isNotBlank()) "v$version" else "latest")
            .trim().ifBlank { "latest" }
        val notes = obj.optString("notes", "Build #$build").trim()
        val dl = obj.optString("downloadUrl", AppVersion.LATEST_APK_DOWNLOAD_URL)
            .trim().ifBlank { AppVersion.LATEST_APK_DOWNLOAD_URL }
        return AppUpdateInfo(
            tagName = tag,
            title = "BD Bar Council & Job Prep $tag",
            releaseNotes = notes.ifBlank { "Latest Android APK build with improvements and bug fixes." },
            publishedAt = if (build > 0) "build-$build" else tag,
            downloadUrl = dl,
            buildNumber = build
        )
    }

    private fun extractBuildFromTag(tag: String): Int {
        val parts = extractSemverParts(tag) ?: return 0
        return parts.getOrElse(2) { 0 }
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

    private fun isOlderSemver(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = extractSemverParts(remoteTag) ?: return false
        val currentParts = extractSemverParts(currentVersion) ?: return false
        for (i in 0 until 3) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r < c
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

    private fun httpGet(urlString: String, accept: String): FetchResult {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 12000
                instanceFollowRedirects = true
                setRequestProperty("Accept", accept)
                setRequestProperty("User-Agent", userAgent)
            }
            val code = conn.responseCode
            if (code in 200..299) {
                val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                FetchResult.Ok(body)
            } else {
                FetchResult.HttpError(code)
            }
        } catch (_: IOException) {
            FetchResult.NetworkError("Network error: check internet connection.")
        } catch (e: Exception) {
            FetchResult.NetworkError(e.localizedMessage ?: "Network error: check internet connection.")
        } finally {
            conn?.disconnect()
        }
    }
}
