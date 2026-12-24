package com.example.ui

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.MainActivity
import com.example.R

const val EXTRA_LAUNCH_URL = "com.example.swiftbrowse.EXTRA_LAUNCH_URL"
const val EXTRA_LAUNCH_APP_NAME = "com.example.swiftbrowse.EXTRA_LAUNCH_APP_NAME"
const val EXTRA_LAUNCH_DESKTOP = "com.example.swiftbrowse.EXTRA_LAUNCH_DESKTOP"

fun pinWebAppShortcut(
    context: Context,
    id: String,
    appName: String,
    url: String,
    desktopPreferred: Boolean,
): Boolean {
    if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
        return false
    }
    return try {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra(EXTRA_LAUNCH_URL, url)
            putExtra(EXTRA_LAUNCH_APP_NAME, appName)
            putExtra(EXTRA_LAUNCH_DESKTOP, desktopPreferred)
        }
        val shortcut = ShortcutInfoCompat.Builder(context, "webapp_$id")
            .setShortLabel(appName.take(24).ifBlank { "Web App" })
            .setLongLabel(appName.ifBlank { "Web App" })
            .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher))
            .setIntent(launchIntent)
            .build()
        ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
    } catch (_: Exception) {
        false
    }
}
