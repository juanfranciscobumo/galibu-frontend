package com.galibu.core.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galibu.core.data.model.AppNotification
import com.galibu.core.data.model.isWithinLastTwoWeeks
import com.galibu.core.ui.theme.Radius
import com.galibu.core.ui.theme.PolishGreen
import com.galibu.core.ui.theme.*
import com.galibu.core.ui.viewmodels.SharedViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pantalla de notificaciones e historial compartida entre el modo cliente y el modo
 * profesional. Solo se diferencia por el texto del estado vacío, que se pasa como
 * parámetro [emptyMessage].
 */
@Composable
fun NotificationsAndHistoryScreen(
    viewModel: SharedViewModel,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onOpenJob: (String) -> Unit = {},
    emptyMessage: String = "Aquí se grabarán tus alertas push en tiempo real."
) {
    val notifications by viewModel.notifications.collectAsState()
    BackHandler { onBack() }

    val recentNotifications = remember(notifications) {
        notifications.filter { it.isWithinLastTwoWeeks() }
    }
    val latestNotifications = remember(recentNotifications) {
        recentNotifications.sortedByDescending { it.timestamp }.take(10)
    }

    val dateFormatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkGrayBg)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Volver
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(Radius.Md))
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
            Text(
                text = "Notificaciones",
                color = OffWhite,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall
            )
        }

        if (latestNotifications.isEmpty()) {
            // Mismo estado vacío que Mensajes/Historial: icono en círculo + textos.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(SurfaceBlueTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = PolishBlue,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "No hay notificaciones",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = OffWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = emptyMessage,
                    fontSize = 13.sp,
                    color = LightGray,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            latestNotifications.forEach { item ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.isRead) CardSurface else SurfaceBlueTint
                    ),
                    shape = RoundedCornerShape(Radius.Md),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .border(1.dp, PolishBorder, RoundedCornerShape(Radius.Md))
                        .clickable {
                            viewModel.markNotificationAsRead(item.id)
                            item.jobId?.takeIf { it.isNotBlank() }?.let { onOpenJob(it) }
                        }
                        .testTag("notif_item_${item.id}")
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(Radius.Xs))
                                .background(if (item.isRead) Color.Transparent else PolishGreen)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title,
                                    fontWeight = if (item.isRead) FontWeight.Normal else FontWeight.Black,
                                    color = if (item.isRead) LightGray else OffWhite,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Text(
                                    text = dateFormatter.format(Date(item.timestamp)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            // Texto completo siempre visible: sin límite de líneas.
                            Text(
                                text = item.body,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}
