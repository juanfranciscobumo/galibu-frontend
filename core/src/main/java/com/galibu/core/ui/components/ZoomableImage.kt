package com.galibu.core.ui.components

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.size.Size
import com.galibu.core.ui.utils.ImageUtils

/**
 * Componente que envuelve una URL de imagen y permite ampliarla al hacer tap.
 * Úsalo para fotos de perfil, fotos de trabajo, imágenes de chat, etc.
 *
 * [url] puede ser una URL de Firebase Storage, data-URI o null (no se dibuja nada).
 */
@Composable
fun ZoomableImageUrl(
    url: String?,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (url.isNullOrBlank()) return

    var expanded by remember { mutableStateOf(false) }

    // El thumbnail sigue dibujado mientras el visor está abierto: si se quitaba
    // del layout (else), el ítem de la lista colapsaba detrás del diálogo.
    val resolved = ImageUtils.getCoilModel(url)
    Box(
        modifier = modifier.clickable { expanded = true }
    ) {
        AsyncImage(
            model = resolved,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize()
        )
    }

    if (expanded) {
        ImageViewerDialog(
            model = url,
            contentDescription = contentDescription,
            onDismiss = { expanded = false }
        )
    }
}

/**
 * Tope de ampliación para fotos antiguas guardadas a baja resolución: más allá
 * de 2× solo se ven pixeladas/estiradas. Las fotos nuevas se suben a ≥1024 px
 * y caben en pantalla sin superar este tope (o lo hacen mínimamente).
 */
private const val MAX_VIEWER_UPSCALE = 2f

/**
 * Diálogo de pantalla completa para ver una imagen ampliada.
 *
 * - Se decodifica a resolución original (`Size.ORIGINAL`) para no perder calidad.
 * - La imagen conserva su proporción (`ContentScale.Fit`) y no se estira más
 *   de [MAX_VIEWER_UPSCALE] veces su tamaño real.
 * - El fondo usa una copia desenfocada de la propia foto (API 31+) en vez de
 *   un negro plano; en versiones anteriores queda un fondo oscuro.
 */
@Composable
private fun ImageViewerDialog(
    model: String?,
    contentDescription: String?,
    onDismiss: () -> Unit
) {
    if (model.isNullOrBlank()) return

    val context = LocalContext.current
    val request = remember(model) {
        ImageRequest.Builder(context)
            .data(ImageUtils.getCoilModel(model))
            .size(Size.ORIGINAL)
            .build()
    }
    val painter = rememberAsyncImagePainter(model = request)
    val state = painter.state
    val isLoaded = state is AsyncImagePainter.State.Success
    val isError = state is AsyncImagePainter.State.Error
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color.Black,
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Fondo ambiente: la misma foto difuminada en vez de negro plano.
                if (isLoaded && supportsBlur) {
                    Image(
                        painter = painter,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.45f,
                        modifier = Modifier
                            .fillMaxSize()
                            .blur(36.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                )

                // Contenedor con márgenes para la X superior y la pista inferior.
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isLoaded -> {
                            val intrinsic = painter.intrinsicSize
                            if (intrinsic.width > 0f && intrinsic.height > 0f) {
                                val containerWidth = constraints.maxWidth.toFloat()
                                val containerHeight = constraints.maxHeight.toFloat()
                                val fitScale = minOf(
                                    containerWidth / intrinsic.width,
                                    containerHeight / intrinsic.height
                                )
                                // Solo se amplía hasta 2× su tamaño real: una foto
                                // pequeña se ve nítida en el centro, no estirada a
                                // toda la pantalla.
                                val scale = minOf(fitScale, MAX_VIEWER_UPSCALE)
                                    .coerceAtLeast(0.01f)
                                val density = LocalDensity.current
                                val widthDp = with(density) {
                                    (intrinsic.width * scale).toDp()
                                }
                                val heightDp = with(density) {
                                    (intrinsic.height * scale).toDp()
                                }
                                Image(
                                    painter = painter,
                                    contentDescription = contentDescription,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(widthDp, heightDp)
                                )
                            }
                        }
                        isError -> {
                            Text(
                                text = "No se pudo cargar la imagen",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 14.sp
                            )
                        }
                        else -> {
                            CircularProgressIndicator(color = Color.White)
                        }
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = "Toca para cerrar",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                )
            }
        }
    }
}
