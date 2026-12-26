package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

sealed interface ApkDownloadState {
    data object Idle : ApkDownloadState
    data object Resolving : ApkDownloadState
    data class Downloading(
        val percent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : ApkDownloadState
    data class ReadyToInstall(val file: File) : ApkDownloadState
    data class Error(val message: String) : ApkDownloadState
}

object InAppApkDownloader {
    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
    private const val CONNECT_TIMEOUT_MS = 20_000
    private const val READ_TIMEOUT_MS = 30_000
    private const val MAX_REDIRECTS = 6

    fun formatMb(bytes: Long): String {
        val mb = bytes.toDouble() / (1024.0 * 1024.0)
        return String.format(Locale.FRANCE, "%.1f Mo", mb)
    }

    suspend fun downloadApk(
        context: Context,
        rawUrl: String,
        onProgress: (ApkDownloadState) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val cleanUrl = rawUrl.trim()
        if (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://")) {
            val err = IllegalArgumentException("URL de mise à jour invalide ou non configurée.")
            return@withContext Result.failure(err)
        }

        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val targetFile = File(updatesDir, "ha_gaming_pro_update.apk")
        val tempFile = File(updatesDir, "ha_gaming_pro_update.apk.part")
        if (tempFile.exists()) tempFile.delete()

        var connection: HttpURLConnection? = null
        try {
            onProgress(ApkDownloadState.Resolving)
            val resolvedUrl = resolveDirectDownloadUrl(cleanUrl)
            connection = openFollowingRedirects(resolvedUrl)

            val contentType = connection.contentType.orEmpty().lowercase(Locale.ROOT)
            if (contentType.contains("text/html")) {
                val html = connection.inputStream.bufferedReader().use { it.readText().take(200_000) }
                connection.disconnect()
                val extracted = extractMediaFireDirectUrl(html)
                if (extracted != null) {
                    connection = openFollowingRedirects(extracted)
                } else {
                    return@withContext Result.failure(
                        IllegalStateException(
                            "Ce lien ouvre une page web et ne permet pas le téléchargement direct. Utilise un lien direct .apk (ex : GitHub Release ou MediaFire direct)."
                        )
                    )
                }
            }

            val totalBytes = connection.contentLengthLong.coerceAtLeast(-1L)
            val finalContentType = connection.contentType.orEmpty().lowercase(Locale.ROOT)
            if (finalContentType.contains("text/html")) {
                return@withContext Result.failure(
                    IllegalStateException(
                        "Le serveur a renvoyé une page web au lieu du fichier APK. Vérifie le lien dans Admin > Config."
                    )
                )
            }

            var downloadedBytes = 0L
            var lastReportedPercent = -1
            var lastReportTimeMs = 0L
            val buffer = ByteArray(16 * 1024)

            BufferedInputStream(connection.inputStream).use { input ->
                FileOutputStream(tempFile).use { output ->
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloadedBytes += read

                        val now = System.currentTimeMillis()
                        val percent = if (totalBytes > 0L) {
                            ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 99)
                        } else {
                            ((downloadedBytes / (512L * 1024L)).toInt()).coerceIn(0, 95)
                        }
                        if (percent != lastReportedPercent || now - lastReportTimeMs > 250L) {
                            lastReportedPercent = percent
                            lastReportTimeMs = now
                            onProgress(
                                ApkDownloadState.Downloading(
                                    percent = percent,
                                    downloadedBytes = downloadedBytes,
                                    totalBytes = totalBytes
                                )
                            )
                        }
                    }
                    output.flush()
                }
            }

            if (!isValidApkFile(tempFile)) {
                tempFile.delete()
                return@withContext Result.failure(
                    IllegalStateException(
                        "Le fichier téléchargé n'est pas un APK valide. Vérifie l'URL directe de mise à jour."
                    )
                )
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            onProgress(
                ApkDownloadState.Downloading(
                    percent = 100,
                    downloadedBytes = targetFile.length(),
                    totalBytes = targetFile.length()
                )
            )
            onProgress(ApkDownloadState.ReadyToInstall(targetFile))
            Result.success(targetFile)
        } catch (e: CancellationException) {
            tempFile.delete()
            throw e
        } catch (e: Exception) {
            tempFile.delete()
            Result.failure(
                IllegalStateException(
                    e.localizedMessage ?: "Échec du téléchargement de la mise à jour."
                )
            )
        } finally {
            runCatching { connection?.disconnect() }
        }
    }

    private fun resolveDirectDownloadUrl(rawUrl: String): String {
        val lower = rawUrl.lowercase(Locale.ROOT)
        if (!lower.contains("mediafire.com")) return rawUrl
        if (lower.contains("download") && lower.endsWith(".apk")) return rawUrl
        return runCatching {
            val conn = openFollowingRedirects(rawUrl)
            val ct = conn.contentType.orEmpty().lowercase(Locale.ROOT)
            if (ct.contains("text/html")) {
                val html = conn.inputStream.bufferedReader().use { it.readText().take(250_000) }
                conn.disconnect()
                extractMediaFireDirectUrl(html) ?: rawUrl
            } else {
                val finalUrl = conn.url.toString()
                conn.disconnect()
                finalUrl
            }
        }.getOrDefault(rawUrl)
    }

    private fun extractMediaFireDirectUrl(html: String): String? {
        val buttonRegex = Regex(
            """id=["']downloadButton["'][^>]*href=["'](https?://[^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        buttonRegex.find(html)?.groupValues?.getOrNull(1)?.let { return it }

        val hrefFirstRegex = Regex(
            """href=["'](https?://download\d*\.mediafire\.com/[^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        hrefFirstRegex.find(html)?.groupValues?.getOrNull(1)?.let { return it }

        return null
    }

    private fun openFollowingRedirects(startUrl: String): HttpURLConnection {
        var currentUrl = startUrl
        repeat(MAX_REDIRECTS) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept", "*/*")
            }
            val code = conn.responseCode
            if (code in 300..399) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IllegalStateException("Redirection invalide ($code).")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
            } else if (code in 200..299) {
                return conn
            } else {
                conn.disconnect()
                throw IllegalStateException("Erreur serveur HTTP $code.")
            }
        }
        throw IllegalStateException("Trop de redirections pour télécharger l'APK.")
    }

    private fun isValidApkFile(file: File): Boolean {
        if (!file.exists() || file.length() < 1024L) return false
        return runCatching {
            val header = ByteArray(4)
            FileInputStream(file).use { it.read(header) }
            // ZIP/APK magic header: PK\x03\x04
            header[0] == 0x50.toByte() &&
                header[1] == 0x4B.toByte() &&
                header[2] == 0x03.toByte() &&
                header[3] == 0x04.toByte()
        }.getOrDefault(false)
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists()) {
            Toast.makeText(context, "Fichier APK introuvable.", Toast.LENGTH_SHORT).show()
            return false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            Toast.makeText(
                context,
                "Autorise l'installation depuis H.A Gaming Pro puis appuie sur « Installer maintenant ».",
                Toast.LENGTH_LONG
            ).show()
            runCatching {
                val settingsIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(settingsIntent)
            }
            return false
        }

        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            true
        }.onFailure {
            Toast.makeText(
                context,
                "Impossible de lancer l'installateur : ${it.localizedMessage}",
                Toast.LENGTH_LONG
            ).show()
        }.getOrDefault(false)
    }
}
