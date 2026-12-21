package io.github.bonfiglioalessio.openlauncher.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class ObsidianReleaseInfo(
    val tagName: String,
    val apkDownloadUrl: String,
)

/**
 * Lightweight, dependency-free GitHub Releases updater for Obsidian Launcher.
 * Checks https://api.github.com/repos/itsjatin080/friendly-os/releases/latest
 * and installs via FileProvider + ACTION_VIEW package installer.
 */
object ObsidianUpdater {
    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/itsjatin080/friendly-os/releases/tags/latest"
    private const val PREF_NAME = "obsidian_updater"
    private const val KEY_LAST_CHECK_MS = "last_check_ms"
    private const val KEY_INSTALLED_PUBLISHED_AT = "installed_published_at"
    private const val CHECK_INTERVAL_MS = 24 * 60 * 60 * 1000L

    fun currentVersionName(context: Context): String = runCatching {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
    }.getOrDefault("1.0.0")

    fun shouldCheckToday(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val last = prefs.getLong(KEY_LAST_CHECK_MS, 0L)
        return (System.currentTimeMillis() - last) >= CHECK_INTERVAL_MS
    }

    suspend fun checkForUpdate(context: Context): ObsidianReleaseInfo? = withContext(Dispatchers.IO) {
        runCatching {
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_LAST_CHECK_MS, System.currentTimeMillis())
                .apply()

            val conn = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/vnd.github+json")
            }
            if (conn.responseCode !in 200..299) return@runCatching null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val json = JSONObject(body)
            val nameOrTag = json.optString("name", json.optString("tag_name", "latest")).trim()
            val publishedAt = json.optString("published_at", "").trim()
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val lastInstalled = prefs.getString(KEY_INSTALLED_PUBLISHED_AT, null)
            if (publishedAt.isNotEmpty() && publishedAt == lastInstalled) {
                return@runCatching null
            }

            val assets = json.optJSONArray("assets") ?: return@runCatching null
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name", "")
                val url = asset.optString("browser_download_url", "")
                if (name.endsWith(".apk", ignoreCase = true) && url.isNotBlank()) {
                    return@runCatching ObsidianReleaseInfo(tagName = nameOrTag, apkDownloadUrl = url)
                }
            }
            null
        }.getOrNull()
    }

    suspend fun downloadAndInstall(
        context: Context,
        downloadUrl: String,
        onProgress: (Float) -> Unit = {},
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val apkFile = File(updatesDir, "obsidian-update.apk")

            val conn = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 30_000
            }
            if (conn.responseCode !in 200..299) return@runCatching false
            val total = conn.contentLength.toLong().coerceAtLeast(1L)

            conn.inputStream.use { input ->
                FileOutputStream(apkFile).use { output ->
                    val buffer = ByteArray(8 * 1024)
                    var downloaded = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                    }
                }
            }
            conn.disconnect()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile,
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            true
        }.getOrDefault(false)
    }

    internal fun isNewerSemver(remoteTag: String, localVersion: String): Boolean {
        val remoteParts = remoteTag.removePrefix("v").substringBefore("-").split(".")
            .map { it.toIntOrNull() ?: 0 }
        val localParts = localVersion.removePrefix("v").substringBefore("-").split(".")
            .map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }
}
