package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

enum class ApkUpdatePhase {
    IDLE,
    CONNECTING,
    DOWNLOADING,
    READY,
    NEEDS_PERMISSION,
    INSTALLING,
    CANCELLED,
    ERROR
}

data class ApkUpdateProgress(
    val phase: ApkUpdatePhase = ApkUpdatePhase.IDLE,
    val percent: Int = 0,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val statusMessage: String? = null,
    val apkFilePath: String? = null,
    val tagName: String? = null
) {
    val isBusy: Boolean
        get() = phase == ApkUpdatePhase.CONNECTING || phase == ApkUpdatePhase.DOWNLOADING

    val isReadyToInstall: Boolean
        get() = phase == ApkUpdatePhase.READY ||
            phase == ApkUpdatePhase.NEEDS_PERMISSION ||
            phase == ApkUpdatePhase.INSTALLING
}

sealed class InstallLaunchResult {
    data object Launched : InstallLaunchResult()
    data class NeedsPermission(val message: String) : InstallLaunchResult()
    data class Failed(val message: String) : InstallLaunchResult()
}

/**
 * Native Android in-app APK downloader & installer.
 * Runs on a dedicated background ExecutorService, follows HTTP 301/302/303/307/308 redirects
 * (required for GitHub Releases CDN), throttles progress updates to ~100ms for silky-smooth
 * 144Hz Compose UI, handles Android O+ unknown-app-sources permission, and launches the
 * system package installer via FileProvider content:// URIs.
 */
object InAppApkUpdater {
    private const val APK_FILE_NAME = "BD-Bar-Council-Prep-update.apk"
    private const val TMP_FILE_NAME = "BD-Bar-Council-Prep-update.apk.part"
    private const val MAX_REDIRECTS = 10
    private const val PROGRESS_THROTTLE_MS = 100L
    private const val BUFFER_SIZE = 16 * 1024

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "InAppApkUpdater").apply { isDaemon = true }
    }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val isCancelled = AtomicBoolean(false)
    private val isRunning = AtomicBoolean(false)
    private val activeConnection = AtomicReference<HttpURLConnection?>(null)

    private val userAgent: String
        get() = "BD-Bar-Council-Prep-App/${AppVersion.APP_VERSION}"

    fun downloadAndInstall(
        context: Context,
        url: String,
        tagName: String,
        onProgress: (ApkUpdateProgress) -> Unit
    ) {
        val appContext = context.applicationContext
        val sanitizedUrl = url.trim()
        if (!sanitizedUrl.startsWith("https://") && !sanitizedUrl.startsWith("http://")) {
            emitOnMain(
                onProgress,
                ApkUpdateProgress(
                    phase = ApkUpdatePhase.ERROR,
                    statusMessage = "Invalid update URL.",
                    tagName = tagName
                )
            )
            return
        }

        // Cancel any previous lingering download before starting a new one.
        if (isRunning.get()) {
            cancelDownload()
        }

        isCancelled.set(false)
        isRunning.set(true)

        emitOnMain(
            onProgress,
            ApkUpdateProgress(
                phase = ApkUpdatePhase.CONNECTING,
                percent = 0,
                downloadedBytes = 0L,
                totalBytes = 0L,
                statusMessage = "Connecting to GitHub Releases...",
                tagName = tagName
            )
        )

        executor.execute {
            var connection: HttpURLConnection? = null
            var tempFile: File? = null
            try {
                val targetDir = resolveApkDirectory(appContext)
                if (!targetDir.exists() && !targetDir.mkdirs()) {
                    throw IOException("Unable to create download directory.")
                }

                val finalFile = File(targetDir, APK_FILE_NAME)
                val partFile = File(targetDir, TMP_FILE_NAME)
                tempFile = partFile
                if (partFile.exists()) {
                    partFile.delete()
                }

                connection = openConnectionFollowingRedirects(sanitizedUrl)
                activeConnection.set(connection)

                if (isCancelled.get()) {
                    partFile.delete()
                    emitOnMain(
                        onProgress,
                        ApkUpdateProgress(
                            phase = ApkUpdatePhase.CANCELLED,
                            statusMessage = "Download cancelled.",
                            tagName = tagName
                        )
                    )
                    return@execute
                }

                val responseCode = connection.responseCode
                if (responseCode !in 200..299) {
                    throw IOException("Server returned HTTP $responseCode while downloading APK.")
                }

                val contentLength = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    connection.contentLengthLong
                } else {
                    connection.contentLength.toLong()
                }.coerceAtLeast(0L)

                var downloaded = 0L
                var lastEmitAt = 0L
                var lastPercent = -1

                emitOnMain(
                    onProgress,
                    ApkUpdateProgress(
                        phase = ApkUpdatePhase.DOWNLOADING,
                        percent = 0,
                        downloadedBytes = 0L,
                        totalBytes = contentLength,
                        statusMessage = "Downloading update...",
                        tagName = tagName
                    )
                )

                BufferedInputStream(connection.inputStream, BUFFER_SIZE).use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buffer = ByteArray(BUFFER_SIZE)
                        while (true) {
                            if (isCancelled.get()) {
                                throw DownloadCancelledException()
                            }
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read

                            val now = SystemClock.elapsedRealtime()
                            val pct = if (contentLength > 0L) {
                                ((downloaded * 100L) / contentLength).toInt().coerceIn(0, 99)
                            } else {
                                0
                            }
                            if (now - lastEmitAt >= PROGRESS_THROTTLE_MS || (contentLength > 0L && pct != lastPercent && pct >= 99)) {
                                lastEmitAt = now
                                lastPercent = pct
                                emitOnMain(
                                    onProgress,
                                    ApkUpdateProgress(
                                        phase = ApkUpdatePhase.DOWNLOADING,
                                        percent = pct,
                                        downloadedBytes = downloaded,
                                        totalBytes = contentLength,
                                        statusMessage = "Downloading update...",
                                        tagName = tagName
                                    )
                                )
                            }
                        }
                        output.flush()
                    }
                }

                if (isCancelled.get()) {
                    throw DownloadCancelledException()
                }

                if (downloaded <= 0L || !isValidApkHeader(partFile)) {
                    throw IOException("Downloaded file is not a valid Android APK.")
                }

                if (finalFile.exists()) {
                    finalFile.delete()
                }
                if (!partFile.renameTo(finalFile)) {
                    partFile.copyTo(finalFile, overwrite = true)
                    partFile.delete()
                }
                tempFile = null

                val totalFinal = if (contentLength > 0L) maxOf(contentLength, downloaded) else downloaded

                emitOnMain(
                    onProgress,
                    ApkUpdateProgress(
                        phase = ApkUpdatePhase.READY,
                        percent = 100,
                        downloadedBytes = downloaded,
                        totalBytes = totalFinal,
                        statusMessage = "Download complete",
                        apkFilePath = finalFile.absolutePath,
                        tagName = tagName
                    )
                )

                // Auto-launch installer (or prompt for Unknown App Sources permission on Android O+)
                mainHandler.post {
                    when (val launch = launchInstallerInternal(appContext, finalFile, openSettingsIfNeeded = true)) {
                        is InstallLaunchResult.Launched -> {
                            onProgress(
                                ApkUpdateProgress(
                                    phase = ApkUpdatePhase.INSTALLING,
                                    percent = 100,
                                    downloadedBytes = downloaded,
                                    totalBytes = totalFinal,
                                    statusMessage = "Installer opened — tap Update to finish.",
                                    apkFilePath = finalFile.absolutePath,
                                    tagName = tagName
                                )
                            )
                        }
                        is InstallLaunchResult.NeedsPermission -> {
                            onProgress(
                                ApkUpdateProgress(
                                    phase = ApkUpdatePhase.NEEDS_PERMISSION,
                                    percent = 100,
                                    downloadedBytes = downloaded,
                                    totalBytes = totalFinal,
                                    statusMessage = launch.message,
                                    apkFilePath = finalFile.absolutePath,
                                    tagName = tagName
                                )
                            )
                        }
                        is InstallLaunchResult.Failed -> {
                            onProgress(
                                ApkUpdateProgress(
                                    phase = ApkUpdatePhase.READY,
                                    percent = 100,
                                    downloadedBytes = downloaded,
                                    totalBytes = totalFinal,
                                    statusMessage = launch.message,
                                    apkFilePath = finalFile.absolutePath,
                                    tagName = tagName
                                )
                            )
                        }
                    }
                }
            } catch (_: DownloadCancelledException) {
                tempFile?.delete()
                emitOnMain(
                    onProgress,
                    ApkUpdateProgress(
                        phase = ApkUpdatePhase.CANCELLED,
                        statusMessage = "Download cancelled.",
                        tagName = tagName
                    )
                )
            } catch (e: Exception) {
                tempFile?.delete()
                if (isCancelled.get()) {
                    emitOnMain(
                        onProgress,
                        ApkUpdateProgress(
                            phase = ApkUpdatePhase.CANCELLED,
                            statusMessage = "Download cancelled.",
                            tagName = tagName
                        )
                    )
                } else {
                    emitOnMain(
                        onProgress,
                        ApkUpdateProgress(
                            phase = ApkUpdatePhase.ERROR,
                            statusMessage = e.localizedMessage?.takeIf { it.isNotBlank() }
                                ?: "Failed to download APK. Check connection or use browser download.",
                            tagName = tagName
                        )
                    )
                }
            } finally {
                activeConnection.set(null)
                runCatching { connection?.disconnect() }
                isRunning.set(false)
            }
        }
    }

    fun cancelDownload() {
        isCancelled.set(true)
        val conn = activeConnection.getAndSet(null)
        if (conn != null) {
            Thread {
                runCatching { conn.disconnect() }
            }.start()
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(false)
        } else {
            true
        }
    }

    fun openInstallUnknownAppsSettings(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true
        return runCatching {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun getReadyApkFile(context: Context, explicitPath: String? = null): File? {
        if (!explicitPath.isNullOrBlank()) {
            val explicit = File(explicitPath)
            if (explicit.exists() && explicit.length() > 0L && isValidApkHeader(explicit)) {
                return explicit
            }
        }
        val externalDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        val candidates = listOfNotNull(
            externalDir?.let { File(it, APK_FILE_NAME) },
            File(context.cacheDir, APK_FILE_NAME)
        )
        return candidates.firstOrNull { it.exists() && it.length() > 0L && isValidApkHeader(it) }
    }

    fun installDownloadedApk(context: Context, explicitPath: String? = null): InstallLaunchResult {
        val apkFile = getReadyApkFile(context, explicitPath)
            ?: return InstallLaunchResult.Failed("Downloaded APK file not found. Please download again.")
        return launchInstallerInternal(context.applicationContext, apkFile, openSettingsIfNeeded = true)
    }

    private fun launchInstallerInternal(
        context: Context,
        apkFile: File,
        openSettingsIfNeeded: Boolean
    ): InstallLaunchResult {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !canInstallPackages(context)) {
            if (openSettingsIfNeeded) {
                openInstallUnknownAppsSettings(context)
            }
            return InstallLaunchResult.NeedsPermission(
                "Allow 'Install unknown apps', then tap Install Update"
            )
        }

        return try {
            val authority = "${context.packageName}.fileprovider"
            val contentUri: Uri = FileProvider.getUriForFile(context, authority, apkFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            InstallLaunchResult.Launched
        } catch (e: Exception) {
            InstallLaunchResult.Failed(
                e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Could not open Android installer. Try downloading via browser."
            )
        }
    }

    @Throws(IOException::class)
    private fun openConnectionFollowingRedirects(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(MAX_REDIRECTS) {
            if (isCancelled.get()) throw DownloadCancelledException()
            val url = URL(currentUrl)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = false // Handle 301/302/303/307/308 manually across hosts
                setRequestProperty("User-Agent", userAgent)
                setRequestProperty("Accept", "application/vnd.android.package-archive,application/octet-stream,*/*")
            }
            activeConnection.set(conn)
            val code = conn.responseCode
            when (code) {
                HttpURLConnection.HTTP_MOVED_PERM,   // 301
                HttpURLConnection.HTTP_MOVED_TEMP,   // 302
                HttpURLConnection.HTTP_SEE_OTHER,    // 303
                307,                                 // Temporary Redirect
                308 -> {                             // Permanent Redirect
                    val location = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (location.isNullOrBlank()) {
                        throw IOException("Redirect response (HTTP $code) missing Location header.")
                    }
                    val resolved = URL(url, location).toString()
                    if (!resolved.startsWith("https://") && !resolved.startsWith("http://")) {
                        throw IOException("Blocked unsupported redirect protocol.")
                    }
                    currentUrl = resolved
                }
                else -> return conn
            }
        }
        throw IOException("Too many redirects while downloading APK.")
    }

    private fun resolveApkDirectory(context: Context): File {
        val ext = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        if (ext != null && (ext.exists() || ext.mkdirs())) {
            return ext
        }
        return context.cacheDir
    }

    private fun isValidApkHeader(file: File): Boolean {
        if (!file.exists() || file.length() < 4L) return false
        return try {
            FileInputStream(file).use { fis ->
                val header = ByteArray(4)
                val read = fis.read(header)
                read == 4 &&
                    header[0] == 0x50.toByte() && // 'P'
                    header[1] == 0x4B.toByte() && // 'K'
                    (header[2] == 0x03.toByte() || header[2] == 0x05.toByte()) &&
                    (header[3] == 0x04.toByte() || header[3] == 0x06.toByte())
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun emitOnMain(callback: (ApkUpdateProgress) -> Unit, progress: ApkUpdateProgress) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            callback(progress)
        } else {
            mainHandler.post { callback(progress) }
        }
    }

    private class DownloadCancelledException : IOException("Download cancelled")
}
