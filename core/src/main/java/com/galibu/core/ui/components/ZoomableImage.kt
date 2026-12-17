package com.galibu.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.galibu.core.ui.utils.ImageUtils
import com.galibu.core.ui.theme.PolishDark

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
 * Diálogo de pantalla completa para ver una imagen ampliada.
 */
@Composable
private fun ImageViewerDialog(
    model: String?,
    contentDescription: String?,
    onDismiss: () -> Unit
) {
    if (model.isNullOrBlank()) return

    // Dialog real: la imagen ampliada se dibuja encima de la pantalla, no dentro
    // del hueco del thumbnail (que la aplastaba en LazyColumn/Box pequeños).
    var loadFailed by remember(model) { mutableStateOf(false) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color.Black,
            modifier = Modifier
                .fillMaxSize()
                .clickable { onDismiss() }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // La imagen ocupa toda la pantalla disponible (Fit): con solo
                // límites máximos se dibujaba a su tamaño intrínseco y una foto
                // de perfil de 96 px quedaba minúscula sobre el fondo negro.
                AsyncImage(
                    model = ImageUtils.getCoilModel(model),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    onError = { loadFailed = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 56.dp)
                )

                if (loadFailed) {
                    Text(
                        text = "No se pudo cargar la imagen",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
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
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                )
            }
        }
    }
}
