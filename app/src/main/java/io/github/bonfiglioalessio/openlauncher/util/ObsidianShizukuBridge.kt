package io.github.bonfiglioalessio.openlauncher.util

import android.content.Context
import android.content.pm.PackageManager

/**
 * Safe, zero-dependency Shizuku bridge for Obsidian Control Center.
 * Checks if Shizuku (`moe.shizuku.privileged.api`) is installed and running,
 * and falls back cleanly to native Android Settings Panels when unavailable.
 */
object ObsidianShizukuBridge {
    private const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"

    fun isShizukuInstalled(context: Context): Boolean = runCatching {
        context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
        true
    }.getOrDefault(false)

    fun isShizukuReady(context: Context): Boolean = runCatching {
        if (!isShizukuInstalled(context)) return@runCatching false
        val shizukuClass = Class.forName("rikka.shizuku.Shizuku")
        val pingMethod = shizukuClass.getMethod("pingBinder")
        val binderAlive = pingMethod.invoke(null) as? Boolean ?: false
        if (!binderAlive) return@runCatching false
        val checkPerm = shizukuClass.getMethod("checkSelfPermission")
        val permResult = checkPerm.invoke(null) as? Int ?: PackageManager.PERMISSION_DENIED
        permResult == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun requestPermissionIfAvailable(requestCode: Int = 1001): Boolean = runCatching {
        val shizukuClass = Class.forName("rikka.shizuku.Shizuku")
        val reqMethod = shizukuClass.getMethod("requestPermission", Int::class.javaPrimitiveType)
        reqMethod.invoke(null, requestCode)
        true
    }.getOrDefault(false)
}
