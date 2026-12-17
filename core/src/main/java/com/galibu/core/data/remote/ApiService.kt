package com.galibu.core.data.remote

import com.galibu.core.data.model.ChatMessage
import com.galibu.core.data.model.JobRequest
import com.galibu.core.data.model.UserProfile
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // Presence
    @POST("presence/heartbeat")
    suspend fun presenceHeartbeat(@Query("sessionId") sessionId: String)

    @POST("presence/disconnect")
    suspend fun presenceDisconnect(@Query("sessionId") sessionId: String)

    @GET("presence/users/{userId}")
    suspend fun userPresence(@Path("userId") userId: String): PresenceDto

    // Auth (public; no token needed)
    @POST("auth/register")
    suspend fun register(@Body req: RegisterRequestDto): AuthResponseDto

    @POST("auth/login")
    suspend fun login(@Body req: LoginRequestDto): AuthResponseDto

    @POST("auth/google")
    suspend fun google(@Body req: GoogleLoginRequestDto): AuthResponseDto

    /** Reactiva una cuenta desactivada dentro del periodo de gracia (LOCAL). */
    @POST("auth/reactivate")
    suspend fun reactivate(@Body req: LoginRequestDto): AuthResponseDto

    /** Reactiva una cuenta desactivada dentro del periodo de gracia (Google). */
    @POST("auth/reactivate-google")
    suspend fun reactivateWithGoogle(@Body req: GoogleLoginRequestDto): AuthResponseDto

    @POST("auth/refresh")
    suspend fun refresh(@Body req: RefreshRequestDto): AuthResponseDto

    @POST("auth/logout")
    suspend fun logout()

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body req: ForgotPasswordRequestDto)

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body req: ResetPasswordRequestDto)

    // Users
    @GET("users/me")
    suspend fun getMe(): UserProfile

    @PATCH("users/me")
    suspend fun updateMe(@Body req: UpdateProfileDto): UserProfile

    @POST("users/me/roles")
    suspend fun addRole(@Body req: AddRoleDto): UserProfile

    @PATCH("users/me/password")
    suspend fun changePassword(@Body req: PasswordChangeDto)

    @DELETE("users/me")
    suspend fun deleteMe()

    @GET("users/professionals")
    suspend fun professionals(): List<UserProfile>

    @GET("users/{id}")
    suspend fun getUser(@Path("id") id: String): UserProfile

    // Jobs
    @GET("jobs/open")
    suspend fun openJobs(): List<JobRequest>

    @GET("jobs")
    suspend fun jobs(
        @Query("clientId") clientId: String?,
        @Query("professionalId") professionalId: String?,
        @Query("status") status: String?
    ): List<JobRequest>

    @GET("jobs/{id}")
    suspend fun getJob(@Path("id") id: String): JobRequest

    @POST("jobs")
    suspend fun createJob(@Body req: CreateJobDto): JobRequest

    @PATCH("jobs/{id}/cancel")
    suspend fun cancelJob(@Path("id") id: String, @Query("reason") reason: String? = null): JobRequest

    @DELETE("jobs/{id}")
    suspend fun deleteJob(@Path("id") id: String)

    @POST("jobs/{id}/accept")
    suspend fun acceptJob(@Path("id") id: String): JobRequest

    @POST("jobs/{id}/apply")
    suspend fun applyToJob(@Path("id") id: String): JobRequest

    @POST("jobs/{id}/client-accept")
    suspend fun clientAcceptJob(@Path("id") id: String): JobRequest

    @POST("jobs/{id}/professional-accept")
    suspend fun professionalAcceptJob(@Path("id") id: String): JobRequest

    /** El cliente rechaza una postulación concreta (la solicitud sigue abierta). */
    @POST("jobs/{id}/reject")
    suspend fun rejectApplication(@Path("id") id: String): JobRequest

    @POST("jobs/{id}/start")
    suspend fun startService(@Path("id") id: String, @Body req: StartServiceRequest): JobRequest

    @POST("jobs/{id}/finish")
    suspend fun finishService(@Path("id") id: String, @Body req: RatingRequestDto): JobRequest

    // Wallet
    @GET("wallet/transactions")
    suspend fun walletTransactions(): List<WalletTransactionDto>

    // Wallet · pagos en línea con Bold
    @POST("wallet/bold/checkout")
    suspend fun createBoldCheckout(@Body req: AmountDto): BoldCheckoutResponse

    @GET("wallet/bold/orders/{orderId}")
    suspend fun boldOrderStatus(@Path("orderId") orderId: String): BoldOrderStatusResponse

    @GET("wallet/bold/orders")
    suspend fun boldOrders(): List<BoldOrderDto>

    // Ratings
    @POST("jobs/{jobId}/ratings")
    suspend fun rateJob(@Path("jobId") jobId: String, @Body req: RatingRequestDto): RatingDto

    @GET("jobs/{jobId}/ratings")
    suspend fun jobRatings(@Path("jobId") jobId: String): List<RatingDto>

    @GET("users/{userId}/ratings")
    suspend fun userRatings(@Path("userId") userId: String): List<RatingDto>

    // Subscription
    @GET("subscription/me")
    suspend fun getSubscription(): SubscriptionDto

    @POST("subscription/checkout")
    suspend fun createSubscriptionCheckout(@Body req: SubscriptionCheckoutRequest): BoldCheckoutResponse

    @POST("subscription/cancel")
    suspend fun cancelSubscription(): SubscriptionDto

    // Chat
    @GET("jobs/{jobId}/chats")
    suspend fun jobChats(@Path("jobId") jobId: String): List<ChatMessage>

    @POST("jobs/{jobId}/chats")
    suspend fun sendChat(@Path("jobId") jobId: String, @Body req: CreateChatMessageRequest): ChatMessage

    @POST("jobs/{jobId}/chats/read")
    suspend fun markChatsRead(@Path("jobId") jobId: String)

    /** No leídos por conversación en una sola llamada (badges de la app). */
    @GET("chats/unread")
    suspend fun unreadChatCounts(): Map<String, Long>

    @POST("jobs/{jobId}/typing")
    suspend fun setTyping(@Path("jobId") jobId: String, @Body req: TypingRequestDto)

    @GET("jobs/{jobId}/typing")
    suspend fun typing(@Path("jobId") jobId: String): Map<String, Boolean>

    /** Versiones de los datos del usuario para refrescar solo lo que cambió. */
    @GET("sync/state")
    suspend fun syncState(): SyncStateDto

    @DELETE("jobs/{jobId}/chats/{messageId}")
    suspend fun deleteChat(@Path("jobId") jobId: String, @Path("messageId") messageId: String)

    // Fotos: el backend valida, almacena y construye la URL de Firebase Storage.
    @Multipart
    @POST("storage/upload")
    suspend fun uploadStorageImage(
        @Query("kind") kind: String,
        @Query("photoId") photoId: String? = null,
        @Query("imageId") imageId: String? = null,
        @Query("jobId") jobId: String? = null,
        @Part file: MultipartBody.Part
    ): StorageUploadResponse

    // Soporte (chat de ayuda con el equipo de Bues App)
    @GET("support/conversation")
    suspend fun supportConversation(): SupportConversationDto

    @POST("support/messages")
    suspend fun sendSupportMessage(@Body req: SendSupportMessageRequest): SupportMessageDto

    // Sugerencias (buzón propio, respondido desde el monitor como el soporte)
    @GET("support/suggestions/conversation")
    suspend fun suggestionConversation(): SupportConversationDto

    @POST("support/suggestions/messages")
    suspend fun sendSuggestionMessage(@Body req: SendSupportMessageRequest): SupportMessageDto

    // Configuración pública (interruptores de funcionalidad desde el monitor)
    @GET("config/public")
    suspend fun publicConfig(): Map<String, String>

    // Geo (public)
    @GET("geo/departments")
    suspend fun departments(): List<NamedDto>

    @GET("geo/departments/{id}/municipalities")
    suspend fun municipalities(@Path("id") id: Long): List<NamedDto>

    @GET("geo/tree")
    suspend fun geoTree(): List<DepartmentTreeDto>

    @GET("geo/categories")
    suspend fun categories(): List<NamedDto>

    @POST("geo/categories")
    suspend fun addCategory(@Body req: Map<String, String>): NamedDto

    // Dispositivos / Push FCM
    @POST("devices/token")
    suspend fun registerDeviceToken(@Body req: DeviceTokenRequestDto)

    @HTTP(method = "DELETE", path = "devices/token", hasBody = true)
    suspend fun removeDeviceToken(@Body req: DeviceTokenRequestDto)
}

data class StorageUploadResponse(
    val url: String = "",
    val path: String = "",
    val contentType: String = ""
)

/** Synchronous variant used by the token authenticator (own bare client, no auth loop). */
interface AuthRefreshApi {
    @POST("auth/refresh")
    fun refresh(@Body req: RefreshRequestDto): Call<AuthResponseDto>
}
