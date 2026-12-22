package com.galibu.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galibu.core.data.model.normalizedEpochMs
import com.galibu.core.data.remote.RatingDto
import com.galibu.core.ui.theme.PolishBg
import com.galibu.core.ui.theme.PolishBlue
import com.galibu.core.ui.theme.PolishBorder
import com.galibu.core.ui.theme.PolishDark
import com.galibu.core.ui.theme.PolishGrayText
import com.galibu.core.ui.theme.PolishGreen
import com.galibu.core.ui.theme.PolishIce
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val RatingStarColor = Color(0xFFF59E0B)

/**
 * Divide un nombre para mostrarlo en dos renglones (nombre / apellidos).
 * Nombres de 4 o más palabras: las dos primeras van en el primer renglón.
 */
fun splitPersonName(name: String): Pair<String, String> {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    if (parts.isEmpty()) return "" to ""
    return if (parts.size >= 4) {
        parts.take(2).joinToString(" ") to parts.drop(2).joinToString(" ")
    } else {
        parts.first() to parts.drop(1).joinToString(" ")
    }
}

/**
 * Tarjeta homologada de persona (profesional contratado, postulante o cliente).
 *
 * Compartida entre la app cliente (detalle de solicitud) y la app profesional
 * (solicitud de servicio) para que foto, nombre, calificación, ubicación y
 * flecha de reseñas se vean igual en ambos lados.
 *
 * @param onClick si se entrega, la tarjeta es clickeable y muestra la flecha
 *   de reseñas al final del segundo renglón.
 * @param badgeText píldora superior opcional (p. ej. "Postulado").
 * @param secondaryText línea extra opcional (p. ej. antigüedad de la postulación).
 * @param onlineDot punto verde de conexión sobre la foto.
 * @param footer contenido opcional debajo de un divisor (p. ej. botón de chat).
 */
@Composable
fun PersonSummaryCard(
    name: String,
    photoUrl: String?,
    ratingAverage: Float,
    ratingCount: Int,
    location: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    badgeText: String? = null,
    secondaryText: String? = null,
    onlineDot: Boolean = false,
    footer: (@Composable () -> Unit)? = null
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, PolishBorder),
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (!badgeText.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(PolishGreen.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = PolishGreen,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = badgeText,
                            color = PolishGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(verticalAlignment = Alignment.Top) {
                val initials = name.trim()
                    .split(Regex("\\s+"))
                    .filter { it.isNotBlank() }
                    .take(2)
                    .map { it.take(1) }
                    .joinToString("")
                    .uppercase()
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(3.dp, PolishBlue, CircleShape)
                        .background(PolishIce),
                    contentAlignment = Alignment.Center
                ) {
                    if (!photoUrl.isNullOrBlank()) {
                        ZoomableImageUrl(
                            url = photoUrl,
                            contentDescription = "Foto de perfil",
                            modifier = Modifier.fillMaxSize(),
                            viewerStyle = ImageViewerStyle.PROFILE
                        )
                    } else {
                        Text(
                            text = initials.ifEmpty { "U" },
                            color = PolishBlue,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (onlineDot) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22C55E))
                                .border(2.dp, Color.White, CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    val (firstNameLine, lastNameLine) = splitPersonName(name)
                    Text(
                        text = firstNameLine,
                        color = PolishDark,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = lastNameLine,
                            color = PolishDark,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (onClick != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Ver reseñas",
                                tint = PolishGrayText,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = RatingStarColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f", ratingAverage),
                            color = PolishDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (ratingCount > 0) " · $ratingCount reseñas" else " · Sin reseñas",
                            color = PolishGrayText,
                            fontSize = 14.sp
                        )
                    }
                    if (!location.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = PolishGrayText,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = location,
                                color = PolishGrayText,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (!secondaryText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = PolishGrayText,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = secondaryText,
                                color = PolishGrayText,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            if (footer != null) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = PolishBorder)
                Spacer(modifier = Modifier.height(12.dp))
                footer()
            }
        }
    }
}

/**
 * Hoja inferior homologada con las calificaciones y reseñas de una persona.
 * Se usa igual desde el detalle del cliente y la solicitud del profesional.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonRatingsSheet(
    name: String,
    ratings: List<RatingDto>,
    onDismiss: () -> Unit,
    title: String = "Calificaciones y reseñas"
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = PolishDark,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishDark
                    )
                    Text(
                        text = name.ifBlank { "Usuario" },
                        color = PolishGrayText,
                        fontSize = 13.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            if (ratings.isEmpty()) {
                Text(
                    text = "Aún no tiene reseñas.",
                    color = PolishGrayText,
                    fontSize = 14.sp
                )
            } else {
                val dateFmt = remember {
                    SimpleDateFormat("dd MMM yyyy", Locale("es", "CO"))
                }
                ratings.forEach { rating ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PolishBg),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                (1..5).forEach { i ->
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (i <= rating.stars) RatingStarColor else PolishBorder,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = dateFmt.format(Date(rating.createdAt.normalizedEpochMs())),
                                    fontSize = 11.sp,
                                    color = PolishGrayText
                                )
                            }
                            if (!rating.comment.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "\"${rating.comment}\"",
                                    fontSize = 13.sp,
                                    color = PolishDark
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
