package com.galibu.core.ui.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Progreso y color de la barra del plan en "Mi Plan".
 *
 * La barra se llena con el avance hacia el límite: servicios gratis
 * consumidos (plan gratuito) o tiempo transcurrido del periodo pagado
 * (Bues Pro). El color acompaña el avance: verde al inicio, naranja en el
 * tramo medio y rojo al agotar la cuota o acercarse el vencimiento.
 */
object PlanProgress {

    private val StartGreen = Color(0xFF22C55E)
    private val MidOrange = Color(0xFFF97316)
    private val EndRed = Color(0xFFEF4444)

    /** Progreso 0..1 del plan gratuito: 0 = ningún servicio usado, 1 = todos. */
    fun freeUsedFraction(used: Int, total: Int): Float {
        if (total <= 0) return 0f
        return (used.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    }

    /**
     * Progreso 0..1 del periodo Pro transcurrido. [periodStart] es el inicio
     * del periodo pagado; si no llega (backend antiguo), se aproxima con
     * [fallbackPeriodMs] hacia atrás desde el vencimiento.
     */
    fun proElapsedFraction(
        nowMs: Long,
        expiresAt: Long?,
        periodStart: Long?,
        fallbackPeriodMs: Long = 30L * 24 * 60 * 60 * 1000
    ): Float {
        if (expiresAt == null) return 0f
        val start = periodStart ?: (expiresAt - fallbackPeriodMs)
        val span = expiresAt - start
        if (span <= 0L) return if (nowMs >= expiresAt) 1f else 0f
        return ((nowMs - start).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    /**
     * Color según la fracción de avance:
     * 0 verde -> 1/3 verde apagado tendiendo a naranja -> 2/3 naranja -> 1 rojo.
     */
    fun colorFor(fraction: Float): Color {
        val f = fraction.coerceIn(0f, 1f)
        return if (f <= 2f / 3f) {
            lerp(StartGreen, MidOrange, f / (2f / 3f))
        } else {
            lerp(MidOrange, EndRed, (f - 2f / 3f) / (1f / 3f))
        }
    }
}
