package com.hangowler.nativebeta

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.coroutines.coroutineContext

data class OrionRelease(
    val versionCode: Int,
    val versionName: String,
    val sha256: String,
    val sizeBytes: Long,
    val releaseNotes: String,
    val publishedAt: String
)

sealed class OrionCheck {
    data class Available(val release: OrionRelease) : OrionCheck()
    data object Current : OrionCheck()
    data object NotPublished : OrionCheck()
}

object OrionUpdateEngine {
    // Prevent an invalid or compromised update manifest from filling device storage.
    private const val MAX_APK_BYTES = OrionPolicy.MAX_APK_BYTES
    private const val BASE_URL = "https://hangowler.iamdebrizzy.workers.dev"
    private const val UPDATE_FEED = "$BASE_URL/api/nativebeta/app-update"
    private const val APK_FEED = "$BASE_URL/api/nativebeta/app-update/apk"

    fun installedVersion(context: Context): Pair<Int, String> {
        val info = if (Build.VERSION.SDK_INT >= 33) {
            context.packageManager.getPackageInfo(context.packageName, android.content.pm.PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        val code = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode.toInt() else {
            @Suppress("DEPRECATION")
            info.versionCode
        }
        return code to (info.versionName ?: "Unknown")
    }

    /** Checks the feed, retrying transient network failures. Throws [OrionUpdateException] on failure. */
    suspend fun check(context: Context): OrionCheck = withContext(Dispatchers.IO) {
        var lastFailure: Exception? = null
        for (attempt in 1..2) {
            coroutineContext.ensureActive()
            try {
                return@withContext checkOnce(context)
            } catch (failure: IOException) {
                lastFailure = failure
                if (attempt < 2) delay(OrionPolicy.backoffMillis(attempt))
            }
        }
        throw OrionUpdateException(OrionPolicy.friendlyMessage(lastFailure!!), retryable = true, cause = lastFailure)
    }

    private fun checkOnce(context: Context): OrionCheck {
        val connection = (URL("$UPDATE_FEED?ts=${System.currentTimeMillis()}").openConnection() as HttpURLConnection)
        try {
            connection.connectTimeout = 12000
            connection.readTimeout = 12000
            connection.setRequestProperty("Cache-Control", "no-cache")
            connection.setRequestProperty("Accept", "application/json")
            val status = connection.responseCode
            if (status == 404) return OrionCheck.NotPublished
            if (status in 500..599) throw IOException("Update service returned HTTP $status.")
            if (status != 200) throw OrionUpdateException("The update service is unavailable right now. Try again later.")
            val release = OrionPolicy.parseManifest(connection.inputStream.bufferedReader().use { it.readText() })
            if (release.versionCode <= installedVersion(context).first) return OrionCheck.Current
            return OrionCheck.Available(release)
        } finally { connection.disconnect() }
    }

    fun canInstallPackages(context: Context): Boolean =
        Build.VERSION.SDK_INT < 26 || context.packageManager.canRequestPackageInstalls()

    fun requestInstallPermission(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun isOnWifi(context: Context): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return OrionPolicy.allowedUnderWifiOnly(
            isWifi = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI),
            isEthernet = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET),
            isCellular = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR),
            isMetered = !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
        )
    }

    /**
     * Downloads, verifies and hands the APK to Android's installer. Transient network failures are
     * retried with backoff; integrity and signature failures never are. [onPhase] reports
     * "download", "verify" and "install" so the UI can show honest status.
     */
    suspend fun downloadAndInstall(context: Context, release: OrionRelease, wifiOnly: Boolean,
                                   onPhase: (String) -> Unit = {},
                                   onProgress: (Int) -> Unit): Unit = withContext(Dispatchers.IO) {
        // Revalidate the release at install time as well as at check time. A saved
        // update prompt can outlive an app restart or a newer installed version.
        if (context.packageName != "com.hangowler.beta") {
            throw SecurityException("This updater is only for com.hangowler.beta.")
        }
        if (!OrionPolicy.isInstallable(release, installedVersion(context).first)) {
            throw SecurityException("This Orion update is invalid or is no longer newer than the installed app.")
        }
        if (wifiOnly && !isOnWifi(context)) throw OrionUpdateException("Wi-Fi only is enabled. Connect to Wi-Fi or change the download preference.")
        removeStaleDownloads(context, release.versionCode)
        val apk = File(context.cacheDir, "orion-hangowler-${release.versionCode}.apk")
        var attempt = 0
        while (true) {
            attempt += 1
            coroutineContext.ensureActive()
            try {
                downloadVerified(context, release, apk, onPhase, onProgress)
                break
            } catch (failure: Exception) {
                if (failure is kotlinx.coroutines.CancellationException) throw failure
                val retryable = OrionPolicy.isRetryable(failure)
                if (!retryable || attempt >= OrionPolicy.MAX_ATTEMPTS) {
                    if (apk.exists()) apk.delete()
                    throw OrionUpdateException(OrionPolicy.friendlyMessage(failure), retryable, failure)
                }
                delay(OrionPolicy.backoffMillis(attempt))
            }
        }
        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", apk)
        val install = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        withContext(Dispatchers.Main) {
            onPhase("install")
            onProgress(100)
            context.startActivity(install)
        }
    }

    /** Old partial or superseded APKs would otherwise sit in the cache forever. */
    private fun removeStaleDownloads(context: Context, keepVersionCode: Int) {
        context.cacheDir.listFiles { file -> file.name.startsWith("orion-hangowler-") && file.name.endsWith(".apk") }
            ?.filter { it.name != "orion-hangowler-$keepVersionCode.apk" }
            ?.forEach { it.delete() }
    }

    private suspend fun downloadVerified(context: Context, release: OrionRelease, apk: File,
                                         onPhase: (String) -> Unit, onProgress: (Int) -> Unit) {
        withContext(Dispatchers.Main) { onPhase("download") }
        if (release.sizeBytes <= 0L || release.sizeBytes > MAX_APK_BYTES) {
            throw SecurityException("The APK size is outside the allowed update limit.")
        }
        val segment = File(context.cacheDir, "orion-hangowler-${release.versionCode}.segment")
        val chunkBytes = 1024L * 1024L
        var received = if (apk.exists()) apk.length() else 0L
        if (received > release.sizeBytes) {
            apk.delete()
            received = 0L
        }
        var lastProgress = -1
        while (received < release.sizeBytes) {
            coroutineContext.ensureActive()
            val startByte = received
            val endByte = minOf(startByte + chunkBytes - 1L, release.sizeBytes - 1L)
            var chunkAttempt = 0
            while (true) {
                chunkAttempt += 1
                if (segment.exists()) segment.delete()
                val connection = URL(APK_FEED).openConnection() as HttpURLConnection
                try {
                    connection.connectTimeout = 20000
                    connection.readTimeout = 30000
                    connection.instanceFollowRedirects = true
                    connection.setRequestProperty("Accept-Encoding", "identity")
                    connection.setRequestProperty("Cache-Control", "no-cache")
                    connection.setRequestProperty("User-Agent", "HangOwler-OrionStore/2")
                    connection.setRequestProperty("Range", "bytes=$startByte-$endByte")
                    val status = connection.responseCode
                    if (status in 500..599) throw IOException("APK segment request failed (HTTP $status).")
                    if (status == HttpURLConnection.HTTP_OK) {
                        // Some CDN/cache paths ignore Range and return the complete APK (200).
                        // Accept that response only as a full replacement, never append it to a
                        // partially downloaded file. The final SHA-256 and signer checks still run.
                        var fullBytes = 0L
                        connection.readTimeout = 120000
                        connection.inputStream.use { input ->
                            FileOutputStream(segment).use { output ->
                                val buffer = ByteArray(32 * 1024)
                                while (true) {
                                    coroutineContext.ensureActive()
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    fullBytes += count
                                    if (fullBytes > release.sizeBytes || fullBytes > MAX_APK_BYTES) {
                                        throw SecurityException("The full APK response exceeded the release manifest size.")
                                    }
                                    output.write(buffer, 0, count)
                                }
                                output.fd.sync()
                            }
                        }
                        if (fullBytes != release.sizeBytes) {
                            throw IOException("The server returned an incomplete full APK; retrying the download.")
                        }
                        if (apk.exists() && !apk.delete()) {
                            throw IOException("Could not replace the incomplete APK download.")
                        }
                        FileOutputStream(apk).use { output ->
                            segment.inputStream().use { input -> input.copyTo(output) }
                            output.fd.sync()
                        }
                        segment.delete()
                        received = fullBytes
                    } else {
                        if (status != HttpURLConnection.HTTP_PARTIAL) {
                            throw SecurityException("The update server did not honor the requested APK range (HTTP $status).")
                        }
                        val expectedLength = endByte - startByte + 1L
                        val expectedRange = "bytes $startByte-$endByte/${release.sizeBytes}"
                        if (connection.getHeaderField("Content-Range") != expectedRange ||
                            (connection.contentLengthLong >= 0L && connection.contentLengthLong != expectedLength)) {
                            throw SecurityException("The APK segment range or size did not match the release manifest.")
                        }
                        var segmentBytes = 0L
                        connection.inputStream.use { input ->
                            FileOutputStream(segment).use { output ->
                                val buffer = ByteArray(32 * 1024)
                                while (true) {
                                    coroutineContext.ensureActive()
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    segmentBytes += count
                                    if (segmentBytes > expectedLength) throw SecurityException("An APK segment exceeded its requested size.")
                                    output.write(buffer, 0, count)
                                }
                                output.fd.sync()
                            }
                        }
                        if (segmentBytes != expectedLength) throw IOException("An APK segment ended early; retrying only that segment.")
                        FileOutputStream(apk, true).use { output ->
                            segment.inputStream().use { input -> input.copyTo(output) }
                            output.fd.sync()
                        }
                        segment.delete()
                        received += expectedLength
                    }
                    val progress = ((received * 100L) / release.sizeBytes).toInt().coerceIn(0, 99)
                    if (progress != lastProgress) {
                        lastProgress = progress
                        withContext(Dispatchers.Main) { onProgress(progress) }
                    }
                    break
                } catch (failure: Exception) {
                    if (failure is kotlinx.coroutines.CancellationException) throw failure
                    if (failure !is IOException || chunkAttempt >= 4) throw failure
                    delay(750L * chunkAttempt)
                } finally {
                    connection.disconnect()
                }
            }
        }
        if (apk.length() != release.sizeBytes) throw IOException("The downloaded APK is incomplete.")
        segment.delete()
        withContext(Dispatchers.Main) { onPhase("verify") }
        val digest = MessageDigest.getInstance("SHA-256")
        apk.inputStream().use { input ->
            val buffer = ByteArray(32 * 1024)
            while (true) { val count = input.read(buffer); if (count < 0) break; digest.update(buffer, 0, count) }
        }
        val actual = digest.digest().joinToString("") { "%02x".format(it) }
        if (!actual.equals(release.sha256, ignoreCase = true)) {
            apk.delete()
            throw SecurityException("The downloaded APK failed its SHA-256 integrity check.")
        }
        verifyNativeBetaPackageAndSigner(context, apk, release)
    }

    /**
     * Fail closed before invoking Android's package installer. This prevents a
     * wrong-package APK or a differently signed build from being offered as an
     * in-place NativeBeta update.
     */
    private fun verifyNativeBetaPackageAndSigner(context: Context, apk: File, release: OrionRelease) {
        if (context.packageName != "com.hangowler.beta") {
            throw SecurityException("This updater is only for com.hangowler.beta.")
        }
        val manager = context.packageManager
        val archive = archiveInfo(manager, apk, signingCertificates = true)
            ?: throw SecurityException("The downloaded file is not a valid Android APK.")
        if (archive.packageName != context.packageName) {
            throw SecurityException("The update APK belongs to a different Android app.")
        }
        val archiveVersion = if (Build.VERSION.SDK_INT >= 28) archive.longVersionCode.toInt() else {
            @Suppress("DEPRECATION")
            archive.versionCode
        }
        if (archiveVersion != release.versionCode) {
            throw SecurityException("The APK version does not match the Orion release manifest.")
        }
        val installed = installedInfo(manager, context.packageName, signingCertificates = true)
        // Android does not always return signing details for an archive when asked through the
        // modern API, so retry through the legacy signatures API. An unreadable signer is still a
        // hard failure: the update is never installed unless both signers were read and are equal.
        var installedSigners = signerCertificates(installed)
        if (installedSigners.isEmpty()) installedSigners = signerCertificates(installedInfo(manager, context.packageName, signingCertificates = false))
        var archiveSigners = signerCertificates(archive)
        if (archiveSigners.isEmpty()) archiveSigners = signerCertificates(archiveInfo(manager, apk, signingCertificates = false) ?: archive)
        if (installedSigners.isEmpty()) {
            throw SecurityException("This app's own signing certificate could not be read, so the update was not installed. Your installed app was not changed.")
        }
        if (archiveSigners.isEmpty()) {
            throw SecurityException("The downloaded update's signing certificate could not be read, so it was not installed. Your installed app was not changed.")
        }
        if (!OrionPolicy.signersMatch(installedSigners, archiveSigners)) {
            val have = installedSigners.joinToString(",") { OrionPolicy.shortFingerprint(it) }
            val got = archiveSigners.joinToString(",") { OrionPolicy.shortFingerprint(it) }
            throw SecurityException("The update is signed with a different certificate (installed $have, update $got). Your installed app was not changed.")
        }
    }

    @Suppress("DEPRECATION")
    private fun archiveInfo(manager: android.content.pm.PackageManager, apk: File, signingCertificates: Boolean): android.content.pm.PackageInfo? {
        val flags = if (signingCertificates && Build.VERSION.SDK_INT >= 28) android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
            else android.content.pm.PackageManager.GET_SIGNATURES
        return if (Build.VERSION.SDK_INT >= 33) manager.getPackageArchiveInfo(apk.absolutePath, android.content.pm.PackageManager.PackageInfoFlags.of(flags.toLong()))
            else manager.getPackageArchiveInfo(apk.absolutePath, flags)
    }

    @Suppress("DEPRECATION")
    private fun installedInfo(manager: android.content.pm.PackageManager, packageName: String, signingCertificates: Boolean): android.content.pm.PackageInfo {
        val flags = if (signingCertificates && Build.VERSION.SDK_INT >= 28) android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
            else android.content.pm.PackageManager.GET_SIGNATURES
        return if (Build.VERSION.SDK_INT >= 33) manager.getPackageInfo(packageName, android.content.pm.PackageManager.PackageInfoFlags.of(flags.toLong()))
            else manager.getPackageInfo(packageName, flags)
    }

    /** Current signing certificates from whichever API populated them (modern first, legacy second). */
    @Suppress("DEPRECATION")
    private fun signerCertificates(info: android.content.pm.PackageInfo): List<ByteArray> {
        if (Build.VERSION.SDK_INT >= 28) {
            val signing = info.signingInfo
            val current = signing?.apkContentsSigners?.map { it.toByteArray() }.orEmpty()
            if (current.isNotEmpty()) return current
            val history = signing?.signingCertificateHistory?.map { it.toByteArray() }.orEmpty()
            if (history.isNotEmpty()) return listOf(history.last())
        }
        return info.signatures?.map { it.toByteArray() }.orEmpty()
    }
}
