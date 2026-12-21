package com.galibu.core.data.firebase

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.galibu.core.data.AppGraph
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Servicio de mensajería Firebase Cloud Messaging.
 *
 * Responsabilidades:
 *  1. Capturar el token FCM y guardarlo en SharedPreferences. Si ya hay sesión,
 *     además lo registra en el backend (el token puede rotar en cualquier momento).
 *  2. Manejar mensajes push entrantes: mostrar la notificación del sistema (con
 *     toque que abre la app) y refrescar solicitudes al instante.
 *
 * El push es el canal rápido; el sondeo de 60 s sigue como respaldo por si el
 * dispositivo no tiene servicios de Google o la notificación se bloquea.
 */
class GalibuMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        FirebaseService().storeFcmToken(this, token)
        // Si el token rota con la sesión iniciada, el backend debe conocerlo ya;
        // si no, los push seguirían yendo al token viejo.
        val app = applicationContext as? Application ?: return
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                AppGraph.repository(app).registerDeviceToken(token, "ANDROID")
                Log.i("GalibuMessaging", "Token FCM rotado y registrado en el backend")
            } catch (e: Exception) {
                Log.e("GalibuMessaging", "No se pudo registrar el token rotado: ${e.localizedMessage}")
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val jobId = remoteMessage.data["jobId"]
        val kind = remoteMessage.data["kind"]

        // En primer plano el sistema no dibuja la notificación solo: la mostramos.
        val title = remoteMessage.notification?.title ?: remoteMessage.data["title"] ?: "Bues App"
        val body = remoteMessage.notification?.body ?: remoteMessage.data["body"] ?: ""
        // Los mensajes de chat no van a la campanita: se leen en la conversación.
        // Con la app abierta tampoco se muestra la notificación del sistema.
        // El título se comprueba también para versiones anteriores del backend
        // que aún no envían el campo `kind`.
        val isChat = kind == "CHAT" || title == "Nuevo mensaje"
        if (title.isNotBlank() || body.isNotBlank()) {
            if (!isChat || !AppGraph.isAppForeground()) {
                showLocalNotification(title, body, jobId)
            }
            if (!isChat) {
                persistInAppNotification(title, body, jobId)
            }
        }

        // Respaldo: al reabrir la pantalla de solicitudes también se refresca.
        if (jobId != null) {
            FirebaseService().markPendingJobRefresh(this)
        }

        // Refresco inmediato (ignora el throttle de 60 s).
        (applicationContext as? Application)?.let { app ->
            AppGraph.onPushReceived(app)
        }
    }

    /**
     * Registra la push en el centro de notificaciones local. Antes solo se
     * dibujaba la push del sistema; el menú de notificaciones no recibía nada.
     */
    private fun persistInAppNotification(title: String, body: String, jobId: String?) {
        val app = applicationContext as? Application ?: return
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val repository = AppGraph.repository(app)
                var userId = repository.currentUser.value?.id.orEmpty()
                if (userId.isBlank()) {
                    // App en killed/background en proceso nuevo: restaurar la
                    // sesión guardada para saber a qué usuario pertenece el push.
                    try {
                        repository.restoreSession()
                    } catch (e: Exception) {
                        Log.w("GalibuMessaging", "No se pudo restaurar sesión para persistir push: ${e.localizedMessage}")
                    }
                    userId = repository.currentUser.value?.id.orEmpty()
                }
                if (userId.isBlank()) return@launch
                val database = com.galibu.core.data.local.AppDatabase.getDatabase(app)
                val dao = database.appNotificationDao()
                val now = System.currentTimeMillis()
                val alreadySaved = dao.hasRecentSameNotification(
                    userId = userId,
                    title = title,
                    body = body,
                    sinceMs = now - 120_000
                )
                if (alreadySaved) return@launch
                dao.insertNotification(
                    com.galibu.core.data.model.AppNotification(
                        userId = userId,
                        title = title,
                        body = body,
                        timestamp = now,
                        isRead = false,
                        jobId = jobId
                    )
                )
            } catch (e: Exception) {
                Log.e("GalibuMessaging", "No se pudo guardar notificación in-app: ${e.localizedMessage}")
            }
        }
    }

    private fun showLocalNotification(title: String, body: String, jobId: String?) {
        val channelId = "galibu_jobs"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Trabajos y solicitudes",
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.description = "Notificaciones de solicitudes y cambios de estado"
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        // Tocar la push abre la app en la Activity principal de este módulo.
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            jobId?.let { putExtra("jobId", it) }
        }
        // Un requestCode por solicitud: si todas comparten el mismo, Android
        // reutiliza el PendingIntent y al tocar una push antigua se abriría la
        // última solicitud notificada.
        val pendingIntent = launchIntent?.let {
            PendingIntent.getActivity(
                this,
                jobId?.hashCode() ?: 0,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        // Icono pequeño: silueta blanca propia (Android exige un icono
        // monocromo). Antes se usaba el icono genérico "i" del sistema.
        val smallIcon = resources.getIdentifier("ic_notification", "drawable", packageName)
            .takeIf { it != 0 }
            ?: applicationInfo.icon
        // Icono grande: logo cuadrado de la app (color), visible a la derecha.
        val logoRes = resources.getIdentifier("img_notification_logo", "drawable", packageName)
            .takeIf { it != 0 }
            ?: resources.getIdentifier("img_splash_logo", "drawable", packageName)
        val largeIcon = if (logoRes != 0) {
            BitmapFactory.decodeResource(resources, logoRes)?.let { bitmap ->
                val maxSize = 256
                if (bitmap.width > maxSize || bitmap.height > maxSize) {
                    val ratio = minOf(
                        maxSize.toFloat() / bitmap.width,
                        maxSize.toFloat() / bitmap.height
                    )
                    Bitmap.createScaledBitmap(
                        bitmap,
                        (bitmap.width * ratio).toInt().coerceAtLeast(1),
                        (bitmap.height * ratio).toInt().coerceAtLeast(1),
                        true
                    )
                } else {
                    bitmap
                }
            }
        } else {
            null
        }

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(smallIcon)
            .setColor(0xFF0066FF.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
        if (largeIcon != null) {
            builder.setLargeIcon(largeIcon)
        }
        if (pendingIntent != null) {
            builder.setContentIntent(pendingIntent)
        }

        try {
            NotificationManagerCompat.from(this)
                .notify(jobId?.hashCode() ?: System.currentTimeMillis().toInt(), builder.build())
        } catch (e: SecurityException) {
            // Android 13+ sin permiso POST_NOTIFICATIONS: no se puede mostrar.
            Log.w("GalibuMessaging", "Notificación bloqueada por permisos: ${e.localizedMessage}")
        }
    }
}
