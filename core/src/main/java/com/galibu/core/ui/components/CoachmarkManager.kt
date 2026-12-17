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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galibu.core.ui.theme.PolishBlue
import com.galibu.core.ui.theme.PolishDark
import com.galibu.core.ui.theme.Radius
import com.galibu.core.ui.theme.SurfaceMuted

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

    @Composable
    fun rememberCoachmarkState(key: String): CoachmarkState {
        val ctx = LocalContext.current
        var shouldShow by remember { mutableStateOf(false) }

        androidx.compose.runtime.LaunchedEffect(key) {
            val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val prefsKey = key + VERSION_SUFFIX
            shouldShow = !prefs.getBoolean(prefsKey, false)
        }

        return CoachmarkState(
            key = key,
            shouldShow = shouldShow,
            onDismiss = {
                ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().putBoolean(key + VERSION_SUFFIX, true).apply()
            },
            onReset = {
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
    var shouldShow: Boolean,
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
        fun simple(title: String, body: String) = CoachmarkStep(title, body)
    }
}

/** Referencia a un elemento en pantalla para posicionar el coachmark (futuro uso). */
class CoachmarkAnchor constructor() {
    var bounds: Rect = Rect(Offset.Zero, Size.Zero)
}

/** Placeholder de ancla (no se usa aún en el overlay simple). */
@Composable
fun Modifier.coachmarkAnchor(anchor: CoachmarkAnchor) = this

/**
 * Overlay simple centrado que muestra los pasos del coachmark uno tras otro.
 * Se cierra al terminar todos los pasos o al pulsar "Saltar".
 */
@Composable
fun CoachmarkOverlay(
    steps: List<CoachmarkStep>,
    state: CoachmarkState,
    onAllCompleted: () -> Unit = {}
) {
    if (!state.shouldShow || steps.isEmpty()) return

    var currentIndex by remember { mutableStateOf(0) }
    val step = steps[currentIndex]

    fun advance() {
        if (currentIndex < steps.size - 1) {
            currentIndex++
        } else {
            state.dismiss()
            onAllCompleted()
        }
    }

    Surface(
        color = Color.Black.copy(alpha = 0.6f),
        modifier = Modifier
            .fillMaxSize()
            .clickable { advance() }
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(Radius.Lg),
            modifier = Modifier
                .padding(32.dp)
                .widthIn(max = 300.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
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
                    androidx.compose.material3.TextButton(
                        onClick = { state.dismiss(); onAllCompleted() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Saltar", color = PolishBlue, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { advance() },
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
