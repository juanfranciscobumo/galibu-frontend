package com.galibu.core.ui.components

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galibu.core.ui.theme.PolishBlue
import com.galibu.core.ui.theme.PolishDark
import com.galibu.core.ui.theme.Radius

/**
 * Sistema de coachmarks (pistas visuales) para guiar al usuario la primera vez
 * que visita cada pantalla o flujo.
 *
 * Clave de persistencia: "coachmark_<key>_v1" en SharedPreferences.
 * Sube la versión (VERSION_SUFFIX) cuando cambies el contenido para forzar que
 * se vuelva a mostrar.
 */
object CoachmarkManager {

    private const val PREFS_NAME = "galibu_coachmarks"
    private const val VERSION_SUFFIX = "_v1"
    private const val REMOTE_ENABLED_KEY = "remote_feature_coachmarks"

    /** Interruptor remoto (monitor ▸ Configuración ▸ feature.coachmarks). */
    private val remoteEnabled = mutableStateOf(true)
    private var remoteLoadedFromCache = false

    /** ¿Están habilitados los coachmarks? Apagado global desde el monitor no muestra ninguno. */
    fun isEnabled(): Boolean = remoteEnabled.value

    /**
     * Aplica el valor del monitor: si `feature.coachmarks` está en false no se
     * muestra ningún coachmark en la app. Se cachea para sobrevivir sin red.
     */
    fun applyRemoteConfig(ctx: Context?, config: Map<String, String>?) {
        val raw = config?.get("feature.coachmarks") ?: return
        val enabled = raw.trim().equals("true", ignoreCase = true) || raw.trim() == "1"
        remoteEnabled.value = enabled
        if (ctx != null) {
            try {
                ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().putBoolean(REMOTE_ENABLED_KEY, enabled).apply()
            } catch (ignored: Exception) {
                // Sin persistencia se conserva el valor en memoria.
            }
        }
    }

    @Composable
    fun rememberCoachmarkState(key: String): CoachmarkState {
        val ctx = LocalContext.current
        val shouldShow = mutableStateOf(false)

        androidx.compose.runtime.LaunchedEffect(key) {
            val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if (!remoteLoadedFromCache) {
                // Último valor conocido del monitor antes de la primera respuesta.
                remoteEnabled.value = prefs.getBoolean(REMOTE_ENABLED_KEY, true)
                remoteLoadedFromCache = true
            }
            shouldShow.value = isEnabled() && !prefs.getBoolean(key + VERSION_SUFFIX, false)
        }

        return CoachmarkState(
            key = key,
            shouldShow = shouldShow,
            onDismiss = {
                shouldShow.value = false
                ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().putBoolean(key + VERSION_SUFFIX, true).apply()
            },
            onReset = {
                shouldShow.value = true
                ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().remove(key + VERSION_SUFFIX).apply()
            }
        )
    }

    /** Reinicia un coachmark (útil para tests o "Volver a ver la guía" en Ajustes). */
    fun reset(ctx: Context, key: String) {
        ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().remove(key + VERSION_SUFFIX).apply()
    }

    /** Verifica si ya se mostró (para condicionales fuera de Compose). */
    fun wasShown(ctx: Context, key: String): Boolean {
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(key + VERSION_SUFFIX, false)
    }
}

data class CoachmarkState(
    val key: String,
    val shouldShow: androidx.compose.runtime.MutableState<Boolean>,
    val onDismiss: () -> Unit,
    val onReset: () -> Unit
) {
    fun dismiss() { onDismiss() }
    fun reset() { onReset() }
}

/** Un paso individual del coachmark. */
data class CoachmarkStep(
    val title: String,
    val body: String,
    val actionLabel: String? = null,
    val action: (() -> Unit)? = null
) {
    companion object {
        fun simple(
            title: String,
            body: String,
            actionLabel: String? = null
        ) = CoachmarkStep(title, body, actionLabel)
    }
}

/** Referencia a un elemento en pantalla (reservado para futuro uso con anclas). */
class CoachmarkAnchor constructor() {
    var bounds: androidx.compose.ui.geometry.Rect =
        androidx.compose.ui.geometry.Rect(androidx.compose.ui.geometry.Offset.Zero, androidx.compose.ui.geometry.Size.Zero)
}

/** Placeholder de ancla (no se usa aún). */
@Composable
fun Modifier.coachmarkAnchor(anchor: CoachmarkAnchor) = this

/**
 * Overlay del coachmark.
 *
 * Muestra una tarjeta centrada con una pista visual paso a paso. NO ocupa toda
 * la pantalla: el fondo es muy sutil y la tarjeta es del ancho del contenido.
 *
 * - Tocar fuera de la tarjeta avanza al siguiente paso (o cierra si es el último).
 * - "Saltar" cierra inmediatamente y marca como visto.
 * - "Entendido" avanza al siguiente paso (o cierra si es el último).
 * - Se muestra solo la primera vez (según SharedPreferences).
 */
@Composable
fun CoachmarkOverlay(
    steps: List<CoachmarkStep>,
    state: CoachmarkState,
    onAllCompleted: () -> Unit = {}
) {
    // El interruptor remoto del monitor manda: apagado no se dibuja nada.
    if (!CoachmarkManager.isEnabled() || !state.shouldShow.value || steps.isEmpty()) return

    var currentIndex by remember { mutableStateOf(0) }
    val step = steps[currentIndex]

    fun advanceOrFinish() {
        if (currentIndex < steps.size - 1) {
            currentIndex++
        } else {
            state.dismiss()
            onAllCompleted()
        }
    }

    // Fondo muy sutil que NO oscurece toda la pantalla.
    Surface(
        color = Color.Black.copy(alpha = 0.15f),
        modifier = Modifier
            .fillMaxSize()
            .clickable { advanceOrFinish() }
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(Radius.Lg),
            modifier = Modifier
                .padding(32.dp)
                .widthIn(max = 300.dp)
                .wrapContentSize(Alignment.Center)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Indicador de paso cuando hay varios.
                if (steps.size > 1) {
                    Text(
                        text = "Paso ${currentIndex + 1} de ${steps.size}",
                        color = PolishBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(
                    text = step.title,
                    color = PolishDark,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = step.body,
                    color = PolishDark.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    // Saltar: cierra inmediatamente y marca como visto.
                    androidx.compose.material3.TextButton(
                        onClick = { state.dismiss(); onAllCompleted() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Saltar", color = PolishBlue, fontWeight = FontWeight.Bold)
                    }
                    // Entendido: avanza al siguiente paso (o cierra si es el último).
                    Button(
                        onClick = { advanceOrFinish() },
                        colors = ButtonDefaults.buttonColors(containerColor = PolishBlue),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = step.actionLabel ?: "Entendido",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        if (step.actionLabel != null) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Tarjeta individual del coachmark (mantenida por compatibilidad). */
@Composable
fun CoachmarkCard(
    step: CoachmarkStep,
    index: Int,
    total: Int,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    // No-op: la lógica está embebida en CoachmarkOverlay.
}