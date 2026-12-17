package com.galibu.core.data.local

import androidx.room.*
import com.galibu.core.data.model.*
import kotlinx.coroutines.flow.Flow

/**
 * `JobRequest` completo, pero nunca devolver `photos` gigante/invalido a CursorWindow.
 * La copia completa puede volver del backend; no se necesita base64/original local.
 */
private const val JOB_REQUEST_SAFE_SELECT =
    "SELECT id, category, title, description, budgetMin, address, latitude, longitude, status, clientId, clientName, professionalId, professionalName, finalPrice, createdAt, updatedAt, completionRating, completionReview, clientRatingOfPro, clientReviewOfPro, proRatingOfClient, proReviewOfClient, department, municipality, proHourlyRate, suggestedPrice, counterOfferAmount, counterOfferSender, source, parentJobId, " +
    "CASE " +
    "WHEN photos IS NULL THEN NULL " +
    "WHEN length(photos) > 900000 THEN NULL " +
    "WHEN photos LIKE '%data:image%' THEN NULL " +
    "WHEN photos LIKE '%base64%' THEN NULL " +
    "WHEN photos LIKE '%content://%' THEN NULL " +
    "WHEN photos LIKE '%file://%' THEN NULL " +
    "WHEN photos LIKE '%http://%' THEN NULL " +
    "ELSE photos END AS photos, verificationCode FROM job_requests"

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE id = :id")
    fun getUserByIdFlow(id: String): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE id = :id")
    suspend fun getUserByIdSync(id: String): UserProfile?

    @Query("SELECT * FROM user_profiles WHERE email = :email LIMIT 1")
    suspend fun getUserByEmailSync(email: String): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserProfile)

    @Update
    suspend fun updateUser(user: UserProfile)

    @Query("DELETE FROM user_profiles WHERE id = :id")
    suspend fun deleteUserById(id: String)

    @Query("DELETE FROM user_profiles WHERE (role = 'PROFESSIONAL' OR role = 'BOTH') AND id NOT IN (:ids) AND id != :currentUserId")
    suspend fun deleteProfessionalsNotIn(ids: List<String>, currentUserId: String)

    @Query("DELETE FROM user_profiles WHERE (role = 'PROFESSIONAL' OR role = 'BOTH') AND id != :currentUserId")
    suspend fun deleteAllProfessionalsExcept(currentUserId: String)

    @Query("SELECT * FROM user_profiles WHERE (role = 'PROFESSIONAL' OR role = 'BOTH') ORDER BY name ASC")
    fun getProfessionalsFlow(): Flow<List<UserProfile>>

    @Query("DELETE FROM user_profiles")
    suspend fun deleteAllUserProfiles()
}

@Dao
interface JobRequestDao {
    @Query("$JOB_REQUEST_SAFE_SELECT ORDER BY createdAt DESC")
    fun getAllJobsFlow(): Flow<List<JobRequest>>

    @Query("$JOB_REQUEST_SAFE_SELECT WHERE category = :category ORDER BY createdAt DESC")
    fun getJobsByCategoryFlow(category: String): Flow<List<JobRequest>>

    @Query("$JOB_REQUEST_SAFE_SELECT WHERE clientId = :clientId ORDER BY createdAt DESC")
    fun getJobsByClientFlow(clientId: String): Flow<List<JobRequest>>

    @Query("$JOB_REQUEST_SAFE_SELECT WHERE professionalId = :professionalId ORDER BY createdAt DESC")
    fun getJobsByProfessionalFlow(professionalId: String): Flow<List<JobRequest>>

    @Query("$JOB_REQUEST_SAFE_SELECT WHERE id = :id")
    fun getJobByIdFlow(id: String): Flow<JobRequest?>

    @Query("$JOB_REQUEST_SAFE_SELECT WHERE id = :id")
    suspend fun getJobByIdSync(id: String): JobRequest?

    @Query("$JOB_REQUEST_SAFE_SELECT WHERE professionalId = :proId AND status NOT IN ('COMPLETED', 'CANCELLED') ORDER BY createdAt DESC LIMIT 1")
    suspend fun getActiveJobWithProfessionalSync(proId: String): JobRequest?

    /**
     * Hilo de consulta directa (`chat_...`) con un profesional. Se usa al abrir
     * el chat desde el directorio para no reutilizar una postulación (que sí
     * tiene `parentJobId` y muestra acciones de contratación).
     */
    @Query("$JOB_REQUEST_SAFE_SELECT WHERE professionalId = :proId AND id GLOB 'chat_*' AND status NOT IN ('COMPLETED', 'CANCELLED') ORDER BY createdAt DESC LIMIT 1")
    suspend fun getDirectChatWithProfessionalSync(proId: String): JobRequest?

    @Query("$JOB_REQUEST_SAFE_SELECT WHERE status = 'OPEN' ORDER BY createdAt DESC")
    fun getOpenJobsFlow(): Flow<List<JobRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: JobRequest)

    @Update
    suspend fun updateJob(job: JobRequest)

    @Query("DELETE FROM job_requests WHERE id = :id")
    suspend fun deleteJobById(id: String)

    @Query("DELETE FROM job_requests")
    suspend fun deleteAllJobs()

    @Query("DELETE FROM job_requests WHERE id NOT IN (:ids)")
    suspend fun deleteJobsNotIn(ids: List<String>)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages WHERE jobId = :jobId ORDER BY timestamp ASC")
    fun getMessagesForJobFlow(jobId: String): Flow<List<ChatMessage>>

    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC")
    fun getAllMessagesFlow(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Query("SELECT * FROM chat_messages WHERE pendingSync = 1 ORDER BY timestamp ASC")
    suspend fun getPendingMessages(): List<ChatMessage>

    @Query("UPDATE chat_messages SET read = 1 WHERE jobId = :jobId AND senderId != :currentUserId")
    suspend fun markMessagesAsRead(jobId: String, currentUserId: String)

    @Query("DELETE FROM chat_messages WHERE id = :messageId")
    suspend fun deleteMessage(messageId: String)

    @Query("DELETE FROM chat_messages")
    suspend fun deleteAllChatMessages()
}

@Dao
interface AppNotificationDao {
    @Query("SELECT * FROM app_notifications WHERE userId = :userId ORDER BY timestamp DESC")
    fun getNotificationsForUserFlow(userId: String): Flow<List<AppNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotification)

    /** Evita duplicar la misma push recibida dos veces en poco tiempo. */
    @Query(
        "SELECT EXISTS(SELECT 1 FROM app_notifications " +
            "WHERE userId = :userId AND title = :title AND body = :body AND timestamp > :sinceMs)"
    )
    suspend fun hasRecentSameNotification(userId: String, title: String, body: String, sinceMs: Long): Boolean

    @Query("UPDATE app_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("UPDATE app_notifications SET isRead = 1 WHERE userId = :userId AND jobId = :jobId")
    suspend fun markJobAsRead(userId: String, jobId: String)

    @Query("DELETE FROM app_notifications")
    suspend fun deleteAllNotifications()
}

