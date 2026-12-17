package com.galibu.core.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.size.Size
import com.galibu.core.ui.theme.PolishBlue
import com.galibu.core.ui.utils.ImageSaver
import com.galibu.core.ui.utils.ImageUtils
import kotlinx.coroutines.launch

/**
 * Estilo del visor que se abre al tocar una foto.
 *
 * - [GALLERY]: galería a pantalla completa con fondo negro, contador y botón de
 *   descarga (fotos de portafolio, trabajos, solicitudes, chat).
 * - [PROFILE]: foto de perfil ampliada en círculo grande sobre fondo blanco.
 */
enum class ImageViewerStyle {
    GALLERY,
    PROFILE
}

/**
 * Componente que envuelve una URL de imagen y permite ampliarla al hacer tap.
 * Úsalo para fotos de perfil, fotos de trabajo, imágenes de chat, etc.
 *
 * [url] puede ser una URL de Firebase Storage, data-URI o null (no se dibuja nada).
 *
 * @param viewerStyle [ImageViewerStyle.GALLERY] (por defecto) o
 *   [ImageViewerStyle.PROFILE] para fotos de perfil.
 * @param gallery Lista completa de fotos cuando la imagen forma parte de un
 *   portafolio o carrusel: el visor permite deslizar entre todas y muestra
 *   el contador "posición / total". Si se omite se muestra solo [url].
 * @param galleryIndex Posición de [url] dentro de [gallery] (se usa si [url]
 *   aparece repetida o no se encuentra en la lista).
 */
@Composable
fun ZoomableImageUrl(
    url: String?,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    viewerStyle: ImageViewerStyle = ImageViewerStyle.GALLERY,
    gallery: List<String>? = null,
    galleryIndex: Int = 0
) {
    if (url.isNullOrBlank()) return

    var expanded by remember { mutableStateOf(false) }

    // El thumbnail sigue dibujado mientras el visor está abierto.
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
        when (viewerStyle) {
            ImageViewerStyle.PROFILE -> ProfilePhotoViewerDialog(
                model = url,
                contentDescription = contentDescription,
                onDismiss = { expanded = false }
            )
            ImageViewerStyle.GALLERY -> {
                val models = remember(url, gallery) {
                    val provided = gallery?.filter { it.isNotBlank() }.orEmpty()
                    if (provided.isEmpty()) listOf(url) else provided
                }
                val initialIndex = remember(url, gallery, galleryIndex, models) {
                    val found = models.indexOf(url)
                    if (found >= 0) found else galleryIndex.coerceIn(0, models.lastIndex)
                }
                GalleryViewerDialog(
                    models = models,
                    initialIndex = initialIndex,
                    contentDescription = contentDescription,
                    onDismiss = { expanded = false }
                )
            }
        }
    }
}

/**
 * Visor de galería a pantalla completa:
 * - Fondo negro y foto ajustada a la pantalla sin deformarse.
 * - Barra superior con cerrar (X), contador "actual / total" y descargar.
 * - Deslizamiento horizontal entre las fotos del portafolio/carrusel.
 * - La descarga guarda la foto en la galería del dispositivo.
 */
@Composable
private fun GalleryViewerDialog(
    models: List<String>,
    initialIndex: Int,
    contentDescription: String?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, (models.size - 1).coerceAtLeast(0)),
        pageCount = { models.size }
    )
    var downloading by remember { mutableStateOf(false) }
    var pendingDownload by remember { mutableStateOf<String?>(null) }

    fun startDownload(target: String) {
        if (downloading) return
        downloading = true
        scope.launch {
            val result = ImageSaver.saveToGallery(context, target)
            downloading = false
            Toast.makeText(
                context,
                if (result.isSuccess) "Imagen guardada en la galería"
                else "No se pudo descargar la imagen",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingDownload
        pendingDownload = null
        if (granted && target != null) {
            startDownload(target)
        } else if (!granted) {
            Toast.makeText(
                context,
                "Permiso necesario para guardar la imagen",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun requestDownload(target: String) {
        // Desde Android 10 (API 29) MediaStore permite escribir en Pictures sin
        // permisos. En versiones anteriores se pide WRITE_EXTERNAL_STORAGE.
        val needsPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            pendingDownload = target
            permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            startDownload(target)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            color = Color.Black,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(56.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        text = "${pagerState.currentPage + 1} / ${models.size}",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(
                        onClick = {
                            val target = models.getOrNull(pagerState.currentPage)
                            if (target != null) requestDownload(target)
                        },
                        enabled = !downloading
                    ) {
                        if (downloading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Descargar",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { page ->
                    GalleryPage(
                        model = models[page],
                        contentDescription = contentDescription,
                        onTap = onDismiss
                    )
                }

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(12.dp)
                )
            }
        }
    }
}

@Composable
private fun GalleryPage(
    model: String,
    contentDescription: String?,
    onTap: () -> Unit
) {
    val context = LocalContext.current
    val request = remember(model) {
        ImageRequest.Builder(context)
            .data(ImageUtils.getCoilModel(model))
            .size(Size.ORIGINAL)
            .build()
    }
    val painter = rememberAsyncImagePainter(model = request)
    val state = painter.state

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTap
            ),
        contentAlignment = Alignment.Center
    ) {
        when (state) {
            is AsyncImagePainter.State.Success -> {
                Image(
                    painter = painter,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            is AsyncImagePainter.State.Error -> {
                Text(
                    text = "No se pudo cargar la imagen",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 14.sp
                )
            }
            else -> CircularProgressIndicator(color = Color.White)
        }
    }
}

/**
 * Visor de foto de perfil: círculo grande que ocupa el ancho de la pantalla
 * sobre fondo blanco, con la foto recortada como en el avatar. Tocar en
 * cualquier parte (o atrás) cierra el visor.
 */
@Composable
private fun ProfilePhotoViewerDialog(
    model: String,
    contentDescription: String?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val request = remember(model) {
        ImageRequest.Builder(context)
            .data(ImageUtils.getCoilModel(model))
            .size(Size.ORIGINAL)
            .build()
    }
    val painter = rememberAsyncImagePainter(model = request)
    val state = painter.state

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            color = Color.White,
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val diameter = minOf(maxWidth, maxHeight)
                Box(
                    modifier = Modifier
                        .size(diameter)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    when (state) {
                        is AsyncImagePainter.State.Success -> {
                            Image(
                                painter = painter,
                                contentDescription = contentDescription,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        is AsyncImagePainter.State.Error -> {
                            Text(
                                text = "No se pudo cargar la imagen",
                                color = Color(0xFF334155),
                                fontSize = 14.sp
                            )
                        }
                        else -> CircularProgressIndicator(color = PolishBlue)
                    }
                }
            }
        }
    }
}
