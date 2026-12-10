package com.galibu.core.data.firebase

import android.util.Log
import androidx.core.graphics.scale
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import com.google.android.gms.tasks.Task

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
 * El resto de la aplicación (perfiles, solicitudes, ofertas, chat y notificaciones)
 * usa el backend propio.
 */
class FirebaseService {

    // Lazy reference to FirebaseAuth instance to prevent early-crash if SDK is not initialized
    val auth: FirebaseAuth? by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            Log.e("FirebaseService", "Instancia Firebase no inicializada (falta google-services.json o inicializar FirebaseApp). Se usará simulador local.", e)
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
        const val PENDING_REFRESH_KEY = "pending_job_refresh"
    }

    /**
     * Guarda el token FCM en SharedPreferences (llamado desde GalibuMessagingService.onNewToken).
     */
    fun storeFcmToken(context: android.content.Context, token: String) {
        context.getSharedPreferences(FCM_PREFS, android.content.Context.MODE_PRIVATE)
            .edit()
            .putString(FCM_TOKEN_KEY, token)
            .apply()
    }

    /**
     * Lee el token FCM guardado (para registrarlo en el backend tras iniciar sesión).
     */
    fun getStoredFcmToken(context: android.content.Context): String? {
        return context.getSharedPreferences(FCM_PREFS, android.content.Context.MODE_PRIVATE)
            .getString(FCM_TOKEN_KEY, null)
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
            Log.e("FirebaseService", "Error al cerrar sesión de Firebase Auth", e)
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
            Log.e("FirebaseService", "Error enviando correo de recuperación en Firebase Auth: ${e.localizedMessage}")
            throw e
        }
    }

    /**
     * Upload user's work/portfolio photo.
     * Simulated as uploading files to Firebase Storage: `gs://ofreceya-jobs/work_photos/{userId}_{photoId}.jpg`
     */
    suspend fun uploadWorkPhoto(userId: String, photoId: String, photoBytes: ByteArray): String {
        Log.d("FirebaseService", "Uploading work photo for user: $userId, photoId: $photoId to Firebase Storage.")

        if (!isFirebaseInitialized()) {
            throw IllegalStateException("Firebase Storage no disponible. No se pudo subir la foto.")
        }
        try {
            val storageRef = FirebaseStorage.getInstance().reference
            val photoRef = storageRef.child("work_photos/${userId}_${photoId}.jpg")
            photoRef.putBytes(photoBytes).awaitTask()
            val downloadUrl = photoRef.downloadUrl.awaitTask()
            return downloadUrl.toString()
        } catch (e: Exception) {
            Log.e("FirebaseService", "Error uploading work photo to Firebase Storage: ${e.localizedMessage}")
            // No guardar base64/content:// original ni imágenes de relleno.
            throw e
        }
    }

    /**
     * Upload chat image.
     */
    suspend fun uploadChatImage(jobId: String, imageId: String, photoBytes: ByteArray): String {
        Log.d("FirebaseService", "Uploading chat image for job: $jobId to Firebase Storage.")
        if (!isFirebaseInitialized()) {
            throw IllegalStateException("Firebase Storage no disponible. No se pudo subir la imagen.")
        }
        try {
            val storageRef = FirebaseStorage.getInstance().reference
            val photoRef = storageRef.child("chat_images/${jobId}_${imageId}.jpg")
            photoRef.putBytes(photoBytes).awaitTask()
            val downloadUrl = photoRef.downloadUrl.awaitTask()
            return downloadUrl.toString()
        } catch (e: Exception) {
            Log.e("FirebaseService", "Error uploading chat image to Firebase Storage: ${e.localizedMessage}")
            // Fail-closed: nunca enviar base64 ni URLs externas al backend.
            throw e
        }
    }

    /**
     * Upload user's avatar profile photo.
     * Simulated as uploading files to Firebase Storage: `gs://ofreceya-jobs/profiles/{userId}_avatar.jpg`
     */
    suspend fun uploadProfilePhoto(userId: String, photoBytes: ByteArray): String {
        Log.d("FirebaseService", "Uploading profile photo for user: $userId to Firebase Storage.")

        if (!isFirebaseInitialized()) {
            throw IllegalStateException("Firebase Storage no disponible. No se pudo subir la foto.")
        }
        try {
            val storageRef = FirebaseStorage.getInstance().reference
            val photoRef = storageRef.child("profiles/${userId}_avatar.jpg")
            photoRef.putBytes(photoBytes).awaitTask()
            val downloadUrl = photoRef.downloadUrl.awaitTask()
            return downloadUrl.toString()
        } catch (e: Exception) {
            Log.e("FirebaseService", "Error uploading profile photo to Firebase Storage: ${e.localizedMessage}")
            throw e
        }
    }

}
