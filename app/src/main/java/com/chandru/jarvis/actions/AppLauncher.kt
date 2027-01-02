package com.chandru.jarvis.actions

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import java.util.Locale

object AppLauncher {

    private val commonAliases = mapOf(
        "youtube" to listOf("com.google.android.youtube"),
        "whatsapp" to listOf("com.whatsapp", "com.whatsapp.w4b"),
        "instagram" to listOf("com.instagram.android"),
        "chrome" to listOf("com.android.chrome"),
        "camera" to listOf("com.android.camera", "com.oppo.camera"),
        "gallery" to listOf("com.coloros.gallery3d", "com.google.android.apps.photos"),
        "settings" to listOf("com.android.settings"),
        "phone" to listOf("com.android.dialer", "com.google.android.dialer"),
        "messages" to listOf("com.google.android.apps.messaging")
    )

    fun openApp(context: Context, query: String): Result<String> {
        val normalized = query.trim().lowercase(Locale.ROOT)
        if (normalized.isEmpty()) {
            return Result.failure(IllegalArgumentException("App name empty"))
        }

        val pm = context.packageManager

        // 1. Check known aliases first
        commonAliases[normalized]?.forEach { pkg ->
            val launchIntent = pm.getLaunchIntentForPackage(pkg)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                return Result.success("Opened $query")
            }
        }

        // 2. Search installed launcher apps
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val activities = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)
        val match = activities.firstOrNull { resolveInfo ->
            val label = resolveInfo.loadLabel(pm)?.toString()?.lowercase(Locale.ROOT).orEmpty()
            val pkg = resolveInfo.activityInfo?.packageName?.lowercase(Locale.ROOT).orEmpty()
            label.contains(normalized) || pkg.contains(normalized)
        }

        return if (match != null) {
            val pkg = match.activityInfo.packageName
            val intent = pm.getLaunchIntentForPackage(pkg)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent != null) {
                context.startActivity(intent)
                Result.success("Opened ${match.loadLabel(pm)}")
            } else {
                Result.failure(IllegalStateException("Cannot launch $query"))
            }
        } else {
            Result.failure(NoSuchElementException("App '$query' kandupidikka mudiyala"))
        }
    }
}
