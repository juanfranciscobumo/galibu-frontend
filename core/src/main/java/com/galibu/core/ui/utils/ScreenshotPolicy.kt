package com.galibu.core.ui.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager

/**
 * Preferencia que permite o bloquea las capturas de pantalla en toda la app.
 * Por defecto están permitidas; al desactivarlas se aplica FLAG_SECURE a la
 * ventana de la Activity.
 */
object ScreenshotPolicy {
    private const val PREFS_NAME = "galibu_prefs"
    private const val KEY_ALLOW_SCREENSHOTS = "allow_screenshots"

    fun isAllowed(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ALLOW_SCREENSHOTS, true)

    fun setAllowed(context: Context, allowed: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ALLOW_SCREENSHOTS, allowed)
            .apply()
        apply(context, allowed)
    }

    /** Aplica la preferencia a la ventana visible en este momento. */
    fun apply(context: Context, allowed: Boolean) {
        val window = context.findActivity()?.window ?: return
        if (allowed) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        }
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
