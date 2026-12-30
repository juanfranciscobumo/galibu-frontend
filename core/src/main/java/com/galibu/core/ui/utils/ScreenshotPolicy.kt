package com.galibu.core.ui.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager

/**
 * Preferencia que permite o bloquea las capturas de pantalla en toda la app.
 * Se controla únicamente desde el monitor (Configuración ▸
 * `feature.allowScreenshots`); por defecto están permitidas. Al desactivarla
 * en el monitor se aplica FLAG_SECURE a la ventana de la Activity.
 */
object ScreenshotPolicy {
    private const val PREFS_NAME = "galibu_prefs"
    private const val KEY_ALLOW_SCREENSHOTS = "allow_screenshots"
    private const val REMOTE_KEY = "feature.allowScreenshots"

    /** Último valor conocido (cacheado del monitor); por defecto permitidas. */
    fun isAllowed(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ALLOW_SCREENSHOTS, true)

    /**
     * Aplica el valor del monitor: `feature.allowScreenshots=true` permite
     * capturas; `false` las bloquea. Se cachea para sobrevivir sin red.
     */
    fun applyRemoteConfig(context: Context?, config: Map<String, String>?) {
        val raw = config?.get(REMOTE_KEY) ?: return
        val normalized = raw.trim().lowercase()
        val allowed = normalized == "true" || normalized == "1" || normalized == "yes"
        if (context == null) return
        try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_ALLOW_SCREENSHOTS, allowed).apply()
        } catch (ignored: Exception) {
            // Sin persistencia se aplica igualmente a la ventana actual.
        }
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
