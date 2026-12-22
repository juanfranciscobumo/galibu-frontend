package com.galibu.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.compose.ui.graphics.Color
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.galibu.core.ui.theme.*
import com.galibu.core.ui.theme.ErrorRed
import com.galibu.core.ui.theme.PolishGrayText
import com.galibu.core.ui.theme.WarningAmber
import com.galibu.core.ui.theme.StatusAccepted
import com.galibu.core.ui.theme.StatusCancelled
import com.galibu.core.ui.theme.StatusCompleted
import com.galibu.core.ui.theme.StatusNegotiating
import com.galibu.core.ui.theme.StatusOpen
import java.io.Serializable

/**
 * Campos obligatorios del perfil (los exige el completado forzoso tras Google).
 */
fun UserProfile.hasMissingRequiredFields(): Boolean {
    return name.isBlank() ||
        department.isNullOrBlank() ||
        municipality.isNullOrBlank() ||
        address.isNullOrBlank()
}

fun UserProfile.hasMissingProfessionalFields(): Boolean {
    // Solo se exige la categoría: la tarifa por hora puede quedar sin definir
    // (no hay campo en la edición de perfil para todos los casos) y no debe
    // bloquear la navegación del usuario.
    return workCategory.isNullOrBlank()
}

/**
 * Capacidades de la cuenta. `role` (CLIENT/PROFESSIONAL/BOTH) es una capacidad,
 * no un modo activo: el modo lo decide la app. Centralizar estas reglas evita
 * que cada pantalla compare el rol a mano con criterios distintos.
 *
 * - [canHire]: puede contratar (crear solicitudes).
 * - [canOffer]: puede ofrecer servicios (ver ofertas, ofertar, cobrar).
 * - [hasCapability]: ¿puede operar en el modo [mode]?
 * - [preferredMode]: modo inicial válido para la cuenta (nunca un modo que no tiene).
 * - [hasMissingForMode]: gate de onboarding para operar en [mode].
 */
fun UserProfile?.canHire(): Boolean =
    this?.role?.equals("CLIENT", ignoreCase = true) == true ||
        this?.role?.equals("BOTH", ignoreCase = true) == true

fun UserProfile?.canOffer(): Boolean =
    this?.role?.equals("PROFESSIONAL", ignoreCase = true) == true ||
        this?.role?.equals("BOTH", ignoreCase = true) == true

/** ¿El usuario tiene la capacidad para operar en [mode] (CLIENT/PROFESSIONAL)? */
fun UserProfile?.hasCapability(mode: String?): Boolean = when (mode?.uppercase()) {
    "CLIENT" -> canHire()
    "PROFESSIONAL" -> canOffer()
    else -> false
}

/**
 * Modo activo inicial para esta cuenta: respeta [persisted] solo si la cuenta
 * tiene esa capacidad; si no, cae a la capacidad principal (default CLIENT).
 * Nunca arranca en un modo que la cuenta no tiene.
 */
fun UserProfile?.preferredMode(persisted: String?): String = when {
    hasCapability(persisted) -> persisted!!.uppercase()
    canOffer() && !canHire() -> "PROFESSIONAL"
    else -> "CLIENT"
}

/**
 * Gate de onboarding para operar en [mode]: CLIENT exige los datos básicos;
 * PROFESSIONAL exige además la categoría profesional. Devuelve true si falta algo.
 */
fun UserProfile?.hasMissingForMode(mode: String?): Boolean {
    if (this == null) return true
    if (hasMissingRequiredFields()) return true
    return if (mode?.uppercase() == "PROFESSIONAL") hasMissingProfessionalFields() else false
}

/** ¿Este usuario puede operar como profesional? (lo usa el switch de modo del Perfil). */
fun UserProfile?.canSwitchToProfessional(): Boolean = canOffer()

/** ¿Este usuario puede operar como cliente? (lo usa el switch de modo del Perfil). */
fun UserProfile?.canSwitchToClient(): Boolean = canHire()

@JsonClass(generateAdapter = true)
@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "", // "CLIENT" or "PROFESSIONAL"
    @Json(name = "verified")
    val isVerified: Boolean = true,
    val rating: Float = 5.0f,
    val completedJobs: Int = 0,
    val balance: Double = 0.0,
    val subscriptionPlan: String = "FREE",
    val subscriptionStatus: String = "NONE",
    val subscriptionExpiresAt: Long? = null,
    val documentType: String? = null,
    val documentPhotoSimulatedUrl: String? = null,
    val workCategory: String? = null,
    val verificationStatus: String = "VERIFIED",
    /** Legado: ya no se escribe; la migración 27→28 lo limpia. Se conserva la
     *  columna vacía por compatibilidad de esquema (sin DROP). */
    val password: String = "",
    val profilePhotoUrl: String? = null,
    val department: String? = "Bogotá D.C.",
    val municipality: String? = "Bogotá",
    val address: String? = "",
    val workPhotos: String? = null,
    val workDescription: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val hourlyRate: Double? = null,
    val acceptedTerms: Boolean = false,
    val authProvider: String = "LOCAL"
) : Serializable

@JsonClass(generateAdapter = true)
@Entity(tableName = "job_requests")
data class JobRequest(
    @PrimaryKey val id: String = "",
    val category: String = "",
    val title: String = "",
    val description: String = "",
    val budgetMin: Double = 0.0,
    val address: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val status: String = "",
    val clientId: String = "",
    val clientName: String = "",
    val professionalId: String? = null,
    val professionalName: String? = null,
    val finalPrice: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
    /** Última actualización en el servidor (aprox. de cuándo se completó el servicio). */
    val updatedAt: Long = 0L,
    val completionRating: Float? = null,
    val completionReview: String? = null,
    val clientRatingOfPro: Float? = null,
    val clientReviewOfPro: String? = null,
    val proRatingOfClient: Float? = null,
    val proReviewOfClient: String? = null,
    val department: String? = "Bogotá D.C.",
    val municipality: String? = "Bogotá",
    val proHourlyRate: Double? = null,
    val suggestedPrice: Double? = null,
    val counterOfferAmount: Double? = null,
    val counterOfferSender: String? = null,
    /** Origen de la solicitud: PUBLISH (publicada) o DIRECTORY (contratación directa). */
    val source: String? = null,
    /**
     * Solicitud padre cuando este registro es una postulación de un profesional.
     * Cada postulación tiene su propio hilo de chat.
     */
    val parentJobId: String? = null,
  /** Fotos adjuntas a la solicitud (pipe-separated CSV de URLs/data URIs). */
    val photos: String? = null,
    /** Código de verificación de 6 dígitos para iniciar el servicio. */
    val verificationCode: String? = null
) : Serializable

/**
 * Limita el tamaño de las fotos que se guardan en Room.
 *
 * `job_requests` guarda las fotos como data URIs base64 separadas por `|`.
 * Si una fila supera el límite de `CursorWindow` (~2 MB), SQLite lanza
 * "Couldn't read row N, col 0 from CursorWindow" al leer la tabla y la app
 * se cierra. Se conservan fotos completas hasta el tope; las que no caben
 * siguen disponibles en el backend.
 */
fun sanitizePhotosForRoom(photos: String?, maxChars: Int = 900_000): String? {
    if (photos.isNullOrBlank()) return null
    val limit = maxChars.coerceAtLeast(1)
    val kept = StringBuilder()
    for (raw in photos.split('|')) {
        val value = raw.trim()
        if (value.isEmpty()) continue
        // Nunca persistir originales locales/base64; el backend conserva original.
        if (value.startsWith("data:image") ||
            value.startsWith("base64", ignoreCase = true) ||
            value.startsWith("content://") ||
            value.startsWith("file://") ||
            value.startsWith("http://")
        ) continue
        if (value.length > limit) continue
        if (kept.length + value.length + 1 > limit) continue
        if (kept.isNotEmpty()) kept.append('|')
        kept.append(value)
    }
    return kept.toString().ifEmpty { null }
}

/**
 * Direct-chat threads created only to open a conversation (ids "chat_*") are not
 * real job requests and must be hidden from solicitudes lists/counters.
 */
fun JobRequest.isDirectChat(): Boolean = id.startsWith("chat_")

/** Dos semanas de retención visual/cuenta en el centro de notificaciones. */
const val NOTIFICATION_RETENTION_MS = 14L * 24 * 60 * 60 * 1000

/** Notificación reciente (últimas dos semanas); `timestamp` se guarda en ms. */
fun AppNotification.isWithinLastTwoWeeks(nowMillis: Long = System.currentTimeMillis()): Boolean =
    timestamp >= nowMillis - NOTIFICATION_RETENTION_MS

/** Normaliza epoch en segundos a milisegundos (defensivo: el backend usa ms). */
fun Long.normalizedEpochMs(): Long =
    if (this in 1 until 1_000_000_000_000L) this * 1000 else this

/**
 * Última actividad conocida del job en ms: `updatedAt` del servidor (se mueve al
 * completar, iniciar, calificar…) o `createdAt` si la fila es anterior a la
 * migración que empezó a guardarlo. Sirve para atribuir un servicio al mes en
 * que ocurrió, no al mes en que se pidió.
 */
fun JobRequest.lastActivityAt(): Long =
    (updatedAt.takeIf { it > 0 } ?: createdAt).normalizedEpochMs()

/**
 * Valor de referencia del servicio para estadísticas: precio final o, si falta,
 * el presupuesto publicado. No es el precio real (ese se acuerda por chat y no
 * se persiste).
 */
fun JobRequest.serviceAmount(): Double = finalPrice ?: budgetMin

/**
 * Código de verificación que puede mostrar la UI del cliente: solo con
 * profesional asignado y contratación aceptada (`ACCEPTED` en la postulación,
 * `ASSIGNED` en la solicitud padre). El backend ya lo oculta en el resto de
 * casos; esta comprobación evita exponer un valor viejo de la caché Room.
 */
fun JobRequest.visibleVerificationCode(): String? {
    val normalized = status.uppercase()
    if (professionalId.isNullOrBlank()) return null
    if (normalized != "ACCEPTED" && normalized != "ASSIGNED") return null
    return verificationCode?.takeIf { it.isNotBlank() }
}

/** Colores y textos de estado, compartidos entre cliente y profesional. */
fun getStatusColor(status: String): Color {
    return when (status.uppercase()) {
        "OPEN", "ABIERTO" -> StatusOpen
        "NEGOTIATING", "NEGOCIANDO" -> StatusNegotiating
        "ACCEPTED", "ACEPTADO", "IN_PROGRESS", "EN_PROGRESO" -> StatusAccepted
        "COMPLETED", "COMPLETADO" -> StatusCompleted
        "CANCELLED", "CANCELADO" -> StatusCancelled
        "PENDING_RATING", "PENDIENTE_CALIFICACION" -> WarningAmber
        "PENDING", "PENDIENTE" -> WarningAmber
        else -> PolishGrayText
    }
}

fun getStatusText(status: String): String {
    return when (status.uppercase()) {
        "OPEN", "ABIERTO" -> "Abierto"
        "NEGOTIATING", "NEGOCIANDO" -> "Negociando"
        "ACCEPTED", "ACEPTADO", "IN_PROGRESS", "EN_PROGRESO" -> "Aceptado"
        "COMPLETED", "COMPLETADO" -> "Completado"
        "CANCELLED", "CANCELADO" -> "Cancelado"
        "PENDING_RATING", "PENDIENTE_CALIFICACION" -> "Por calificar"
        "PENDING", "PENDIENTE" -> "Pendiente"
        else -> status
    }
}

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey val id: String = java.util.UUID.randomUUID().toString(),
    val jobId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val type: String = "text",
    val read: Boolean = false,
    /** Mensaje encolado sin conexión: aún no confirmado por el servidor. */
    val pendingSync: Boolean = false
) : Serializable

@Entity(tableName = "app_notifications")
data class AppNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    /** Solicitud relacionada (para abrir su detalle al tocar). Null en notificaciones viejas. */
    val jobId: String? = null
) : Serializable

data class FirebaseDepartment(
    val name: String = "",
    val municipalities: List<String> = emptyList()
) : Serializable

data class FirebaseCategory(
    val name: String = ""
) : Serializable

