package com.galibu.core.data.firebase

import android.util.Log
import androidx.core.graphics.scale
import com.galibu.core.data.remote.ApiService
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

// A simple, pure await extension for Firebase Tasks to avoid extra library dependencies
suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { t ->
        if (t.isSuccessful) {
            cont.resume(t.result)
        } else {
            cont.resumeWithException(t.exception ?: RuntimeException("Error en operación de Firebase Task"))
        }
    }
}

/**
 * Servicios de Firebase que siguen en uso:
 *  - Storage: fotos de perfil, trabajos e imágenes del chat.
 *  - Auth: recuperación de contraseña ("¿Olvidaste tu contraseña?") y cierre de sesión.
 *  - FCM: notificaciones push.
 *
 * El resto de la aplicación (perfiles, solicitudes, postulaciones, chat y notificaciones)
 * usa el backend propio.
 */
class FirebaseService(private val apiService: ApiService? = null) {

    // Lazy reference to FirebaseAuth instance to prevent early-crash if SDK is not initialized
    val auth: FirebaseAuth? by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            Log.e("FirebaseService", "Instancia Firebase no inicializada: ${e.javaClass.simpleName}")
            null
        }
    }

    fun isFirebaseInitialized(): Boolean {
        return auth != null
    }

    // --- FCM token y pendiente de refresh (SharedPreferences) ---

    private companion object {
        const val FCM_PREFS = "galibu_fcm"
        const val FCM_TOKEN_KEY = "fcm_token"
        const val FCM_KEY_ALIAS = "galibu_fcm_aes_v1"
        const val PENDING_REFRESH_KEY = "pending_job_refresh"
    }

    /**
     * Guarda el token FCM cifrado (llamado desde GalibuMessagingService.onNewToken).
     */
    fun storeFcmToken(context: android.content.Context, token: String) {
        com.galibu.core.data.remote.EncryptedStringStore(context, FCM_PREFS, FCM_KEY_ALIAS)
            .put(FCM_TOKEN_KEY, token)
    }

    /**
     * Lee el token FCM guardado (migra texto plano de instalaciones viejas).
     * Para registrarlo en el backend tras iniciar sesión.
     */
    fun getStoredFcmToken(context: android.content.Context): String? {
        return com.galibu.core.data.remote.EncryptedStringStore(context, FCM_PREFS, FCM_KEY_ALIAS)
            .get(FCM_TOKEN_KEY)
    }

    /**
     * Marca que hay un refresh pendiente de jobs (llamado desde GalibuMessagingService.onMessageReceived).
     */
    fun markPendingJobRefresh(context: android.content.Context) {
        context.getSharedPreferences(FCM_PREFS, android.content.Context.MODE_PRIVATE)
            .edit()
            .putBoolean(PENDING_REFRESH_KEY, true)
            .apply()
    }

    /**
     * Verifica y borra la marca de refresh pendiente. Devuelve true si había uno pendiente.
     */
    fun hasPendingJobRefresh(context: android.content.Context): Boolean {
        val prefs = context.getSharedPreferences(FCM_PREFS, android.content.Context.MODE_PRIVATE)
        val pending = prefs.getBoolean(PENDING_REFRESH_KEY, false)
        if (pending) {
            prefs.edit().remove(PENDING_REFRESH_KEY).apply()
        }
        return pending
    }

    /**
     * Firebase Auth Sign Out
     */
    fun firebaseSignOut() {
        try {
            auth?.signOut()
        } catch (e: Exception) {
            Log.e("FirebaseService", "Error al cerrar sesión de Firebase Auth: ${e.javaClass.simpleName}")
        }
    }

    /**
     * Firebase Auth Send Password Reset Email
     */
    suspend fun firebaseSendPasswordResetEmail(email: String) {
        val currentAuth = auth ?: throw IllegalStateException("Firebase Auth no disponible")
        try {
            currentAuth.sendPasswordResetEmail(email).awaitTask()
        } catch (e: Exception) {
            Log.e("FirebaseService", "Error enviando correo de recuperación en Firebase Auth: ${e.javaClass.simpleName}")
            throw e
        }
    }

    /**
     * Sube una imagen por el backend autenticado. Firebase Storage no recibe
     * escrituras directas del cliente; las reglas remotas permanecen deny-all.
     */
    private suspend fun uploadImageViaBackend(
        kind: String,
        photoId: String? = null,
        imageId: String? = null,
        jobId: String? = null,
        photoBytes: ByteArray
    ): String {
        if (photoBytes.isEmpty()) throw IllegalStateException("La imagen está vacía.")
        val backend = apiService ?: throw IllegalStateException("Firebase Storage no disponible. No se pudo subir la imagen.")
        try {
            // Content-Type real lo detecta el backend; no reenviar una URL local
            // ni contenido original. Nunca guardar base64/content:// ni relleno.
            val filePart = MultipartBody.Part.createFormData(
                name = "file",
                filename = "image",
                body = photoBytes.toRequestBody("application/octet-stream".toMediaTypeOrNull())
            )
            val response = backend.uploadStorageImage(
                kind = kind,
                photoId = photoId,
                imageId = imageId,
                jobId = jobId,
                file = filePart
            )
            val url = response.url.trim()
            if (!url.startsWith("https://")) {
                throw IllegalStateException("Firebase Storage no devolvió una URL válida.")
            }
            return url
        } catch (e: Exception) {
            Log.e("FirebaseService", "Error uploading image via backend: ${e.javaClass.simpleName}")
            throw e
        }
    }

    /** Sube una foto de portafolio. `userId` lo deriva el backend del JWT. */
    suspend fun uploadWorkPhoto(userId: String, photoId: String, photoBytes: ByteArray): String =
        uploadImageViaBackend(
            kind = "work",
            photoId = photoId,
            photoBytes = photoBytes
        )

    /** Sube una imagen de chat; `jobId` exige participación server-side. */
    suspend fun uploadChatImage(jobId: String, imageId: String, photoBytes: ByteArray): String =
        uploadImageViaBackend(
            kind = "chat",
            imageId = imageId,
            jobId = jobId,
            photoBytes = photoBytes
        )

    /** Sube el avatar. `userId` lo deriva el backend del JWT. */
    suspend fun uploadProfilePhoto(userId: String, photoBytes: ByteArray): String =
        uploadImageViaBackend(
            kind = "profile",
            photoBytes = photoBytes
        )

}
