package io.github.bonfiglioalessio.openlauncher.util

import android.content.Context
import android.content.Intent
import android.os.Process
import io.github.bonfiglioalessio.openlauncher.ObsidianCrashRecoveryActivity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.system.exitProcess

private const val MAX_LOG_BYTES = 64 * 1024 // 64 KB
private const val CRASH_LOOP_WINDOW_MS = 3_000L

/**
 * Writes uncaught exceptions to device-protected/filesDir `crash_log.txt`, then
 * launches [ObsidianCrashRecoveryActivity] in an isolated `:crash` process.
 * Includes an anti-crash-loop guard: if the previous crash was < 3 seconds ago,
 * falls back to the system default crash handler.
 */
class CrashHandler(
    private val context: Context,
    private val defaultHandler: Thread.UncaughtExceptionHandler?,
) : Thread.UncaughtExceptionHandler {

    override fun uncaughtException(t: Thread, e: Throwable) {
        val summary = buildString {
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            append("=== $timestamp [${t.name}] ===\n")
            append(e.stackTraceToString())
            append("\n")
        }

        val storageContext = context.createDeviceProtectedStorageContext() ?: context
        var isCrashLoop = false

        try {
            val timestampFile = File(storageContext.filesDir, "last_crash_ms")
            val now = System.currentTimeMillis()
            val lastCrash = timestampFile.takeIf { it.exists() }?.readText()?.trim()?.toLongOrNull() ?: 0L
            isCrashLoop = (now - lastCrash) in 0 until CRASH_LOOP_WINDOW_MS
            timestampFile.writeText(now.toString())

            val logFile = File(storageContext.filesDir, "crash_log.txt")
            logFile.appendText(summary)
            trimLog(logFile)
        } catch (_: Exception) {
            // Never let the crash handler itself crash
        }

        if (isCrashLoop) {
            defaultHandler?.uncaughtException(t, e)
            return
        }

        try {
            val intent = Intent(context, ObsidianCrashRecoveryActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                putExtra(ObsidianCrashRecoveryActivity.EXTRA_ERROR_SUMMARY, summary.take(8_000))
            }
            context.startActivity(intent)
            Process.killProcess(Process.myPid())
            exitProcess(10)
        } catch (_: Exception) {
            defaultHandler?.uncaughtException(t, e)
        }
    }

    private fun trimLog(file: File) {
        if (file.length() <= MAX_LOG_BYTES) return
        val content = file.readText()
        file.writeText(content.takeLast(MAX_LOG_BYTES))
    }
}
