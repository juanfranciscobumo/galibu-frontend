package com.galibu.core.ui.viewmodels

import android.app.Application
import android.util.Log
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.galibu.core.data.local.AppDatabase
import com.galibu.core.data.firebase.FirebaseService
import com.galibu.core.data.remote.ApiClient
import com.galibu.core.data.remote.ApiService
import com.galibu.core.data.remote.TokenStore
import com.galibu.core.data.model.*
import com.galibu.core.data.repository.EMAIL_ALREADY_REGISTERED_SENTINEL
import com.galibu.core.data.repository.GalibuRepository
import com.galibu.core.ui.components.GalibuAlertType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Consulta directa abierta desde el directorio pero todavía no enviada.
 * No existe en el backend: el hilo se crea recién con el primer mensaje.
 */
data class DirectChatDraft(
    val proId: String,
    val proName: String,
    val proSpecialty: String,
    val address: String,
    val department: String,
    val municipality: String,
    val clientId: String,
    val clientName: String
) {
    fun toJobRequest(): JobRequest = JobRequest(
        id = directDraftJobId(proId),
        category = proSpecialty,
        title = if (proSpecialty.isBlank()) "Consulta directa" else "Consulta sobre $proSpecialty",
        description = "Chat de consulta directa con el profesional $proName.",
        // En un borrador no hay solicitud real: no se inventa un estado.
        status = "",
        clientId = clientId,
        clientName = clientName,
        professionalId = proId,
        professionalName = proName,
        address = address,
        department = department,
        municipality = municipality
    )
}

/** Id local del borrador; nunca se envía al backend. */
fun directDraftJobId(proId: String): String = "draft_direct_$proId"

open class SharedViewModel(application: Application) : AndroidViewModel(application) {

    protected val database = AppDatabase.getDatabase(application)
    val tokenStore = com.galibu.core.data.AppGraph.tokenStore(application)
    val apiService: ApiService = ApiClient.authedService(tokenStore)
    val firebaseService = FirebaseService(apiService)

    /**
     * Repositorio único del proceso (ver [com.galibu.core.data.AppGraph]).
     * Cliente y profesional comparten sesión, base local y flujos.
     */
    val repository = com.galibu.core.data.AppGraph.repository(application)

    val currentUser: StateFlow<UserProfile?> = repository.currentUser

    fun refreshAll() {
        viewModelScope.launch {
            try {
                repository.refreshAll()
                com.galibu.core.data.AppGraph.refreshGeoConfig(getApplication())
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Error en refreshAll: ${e.localizedMessage}")
            }
        }
    }

    /** Sesión restaurada a nivel de proceso (ver [com.galibu.core.data.AppGraph]). */
    val sessionReady: StateFlow<Boolean> = com.galibu.core.data.AppGraph.sessionReady

    private val _activeRole = MutableStateFlow<String?>(null)
    val activeRole: StateFlow<String?> = _activeRole.asStateFlow()

    /** Rol de la app en la que corre la sesión (CLIENT/PROFESSIONAL). Para usuarios BOTH
     *  define el modo activo y se usa para corregir el peer del chat y la dirección del
     *  rating tras restaurar la sesión. */
    private var appRole: String? = null

    private val modePrefs by lazy {
        getApplication<Application>()
            .getSharedPreferences("galibu_mode", android.content.Context.MODE_PRIVATE)
    }

    /** Último modo usado (CLIENT/PROFESSIONAL) para restaurarlo al abrir la app. */
    private fun persistedMode(): String? =
        modePrefs.getString("last_mode", null)?.takeIf { it == "CLIENT" || it == "PROFESSIONAL" }

    fun setAppRole(role: String) {
        // Clamp: el modo activo nunca puede ser uno que la cuenta no tiene.
        val safeRole = if (currentUser.value.hasCapability(role)) role.uppercase() else currentUser.value.preferredMode(role)
        appRole = safeRole
        modePrefs.edit().putString("last_mode", safeRole).apply()
        _activeRole.value = safeRole
        // Si la sesión ya estaba restaurada con el rol de la otra app, expándela.
        viewModelScope.launch {
            repository.resetRefreshThrottle()
            if (repository.ensureRole(safeRole)) {
                _activeRole.value = safeRole
            }
        }
    }

    /** Banner in-app único del proceso (ver [com.galibu.core.data.AppGraph]). */
    val activeBannerNotification = com.galibu.core.data.AppGraph.activeBannerNotification

    private val _isGlobalLoading = MutableStateFlow(false)
    val isGlobalLoading = _isGlobalLoading.asStateFlow()

    private val _globalLoadingMessage = MutableStateFlow("Cargando...")
    val globalLoadingMessage = _globalLoadingMessage.asStateFlow()

    fun showLoading(message: String = "Sincronizando con Firebase...") {
        _globalLoadingMessage.value = message
        _isGlobalLoading.value = true
    }

    fun hideLoading() {
        _isGlobalLoading.value = false
    }

    /** Reset de sesión seguro: ningún overlay/role/alert/selección puede bloquear la siguiente cuenta. */
    fun resetSessionState() {
        _isGlobalLoading.value = false
        _globalLoadingMessage.value = "Cargando..."
        _globalAlert.value = null
        appRole = null
        _activeRole.value = null
        _selectedJobId.value = null
        _pendingApplyJobId.value = null
        _requireProfileCompletion.value = false
        _bypassProfileCompletion.value = false
        _directChatDraft.value = null
        _unreadCounts.value = emptyMap()
        _subscription.value = null
        _typingStatus.value = emptyMap()
        typingJob?.cancel()
        typingJob = null
        ratingLastSent.clear()
        _startServiceError.value = null
        modePrefs.edit().remove("last_mode").apply()
    }

    data class GlobalAlert(
        val title: String,
        val message: String,
        val type: GalibuAlertType = GalibuAlertType.INFO,
        /** Acción opcional al pulsar el botón principal (p. ej. abrir Bues Pro). */
        val onConfirm: (() -> Unit)? = null
    )

    private val _globalAlert = MutableStateFlow<GlobalAlert?>(null)
    val globalAlert = _globalAlert.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 64)
    val snackbarMessages: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    fun showSnackbar(message: String) {
        _snackbarMessage.tryEmit(message)
    }

    /**
     * Muestra una alerta con el diseño único de Bues App.
     *
     * Una alerta nunca debe convivir con el overlay de carga: si había un proceso
     * bloqueante visible, se oculta antes de mostrar el mensaje.
     *
     * [isError] se conserva por compatibilidad con el código existente. Si no se
     * especifica [type], se infiere success/error/warning/info a partir del texto.
     */
    fun showAlert(
        title: String,
        message: String,
        isError: Boolean = false,
        type: GalibuAlertType? = null,
        onConfirm: (() -> Unit)? = null
    ) {
        hideLoading()
        _globalAlert.value = GlobalAlert(
            title = title,
            message = message,
            type = type ?: inferAlertType(title, message, isError),
            onConfirm = onConfirm
        )
    }

    fun showSuccess(message: String, title: String = "Aviso", onConfirm: (() -> Unit)? = null) =
        showAlert(title, message, type = GalibuAlertType.SUCCESS, onConfirm = onConfirm)

    fun showError(message: String, title: String = "Aviso", onConfirm: (() -> Unit)? = null) =
        showAlert(title, message, type = GalibuAlertType.ERROR, onConfirm = onConfirm)

    fun showWarning(message: String, title: String = "Aviso", onConfirm: (() -> Unit)? = null) =
        showAlert(title, message, type = GalibuAlertType.WARNING, onConfirm = onConfirm)

    fun showInfo(message: String, title: String = "Aviso", onConfirm: (() -> Unit)? = null) =
        showAlert(title, message, type = GalibuAlertType.INFO, onConfirm = onConfirm)

    /**
     * Botón principal de la alerta ("Entendido"): cierra la alerta y ejecuta la
     * acción asociada (si existe). Descartar tocando fuera usa [dismissAlert] y
     * no ejecuta la acción.
     */
    fun confirmAlert() {
        val action = _globalAlert.value?.onConfirm
        _globalAlert.value = null
        action?.invoke()
    }

    fun dismissAlert() {
        _globalAlert.value = null
    }

    private fun inferAlertType(
        title: String,
        message: String,
        isError: Boolean
    ): GalibuAlertType {
        if (isError) return GalibuAlertType.ERROR
        val text = "$title $message".lowercase()

        val errorSignals = listOf(
            "no se pudo", "error", "falló", "fallo", "inválid", "incorrect",
            "no permitida", "no disponible", "problema", "conexión", "conexion",
            "no funciona"
        )
        if (errorSignals.any { text.contains(it) }) return GalibuAlertType.ERROR

        val successSignals = listOf(
            "exitos", "éxito", "exito", "gracias", "enviado", "enviada",
            "acept", "ofreciste", "sincronizado", "finalizad", "actualizad",
            "creada", "publicada", "calificaste", "archivad", "completado",
            "completada"
        )
        if (successSignals.any { text.contains(it) }) return GalibuAlertType.SUCCESS

        val warningSignals = listOf(
            "selecciona", "ingresa", "escribe", "permiso", "gps", "apagado",
            "desactivad", "insuficiente", "mínimo", "minimo", "muy baja",
            "no tienes", "valida", "primero", "por favor", "revisa",
            "denegad", "debes", "no puedes"
        )
        if (warningSignals.any { text.contains(it) }) return GalibuAlertType.WARNING

        return GalibuAlertType.INFO
    }

    private val _backendDepartments: StateFlow<List<FirebaseDepartment>> =
        com.galibu.core.data.AppGraph.departments
    val backendDepartments: StateFlow<List<FirebaseDepartment>> = _backendDepartments

    private val _backendCategories: StateFlow<List<FirebaseCategory>> =
        com.galibu.core.data.AppGraph.categories
    val backendCategories: StateFlow<List<FirebaseCategory>> = _backendCategories

    init {
        // La restauración de sesión, el colector de notificaciones y la carga de
        // configuración viven una sola vez en el proceso (AppGraph). Así el modo
        // cliente y el profesional no duplican trabajo ni banners.
        com.galibu.core.data.AppGraph.start(getApplication())

        viewModelScope.launch {
            currentUser.collect { user ->
                if (user != null) {
                    // El modo activo lo define el último modo elegido por el usuario
                    // (persistido) o, si nunca cambió, la capacidad principal de la cuenta.
                    // preferredMode() aplica clamp: nunca arranca en un modo sin capacidad.
                    _activeRole.value = when {
                        appRole != null && user.hasCapability(appRole) -> appRole
                        else -> user.preferredMode(appRole ?: persistedMode())
                    }
                } else {
                    _activeRole.value = null
                }
            }
        }
    }

    /** Recarga departamentos y categorías del backend (para pantallas que los listan). */
    fun refreshGeoConfig() {
        com.galibu.core.data.AppGraph.refreshGeoConfig(getApplication())
    }

    fun addCategory(name: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                showLoading("Agregando categoría...")
                val success = repository.addCategory(name)
                hideLoading()
                if (success) {
                    try {
                        com.galibu.core.data.AppGraph.updateCategories(repository.getCategories())
                    } catch (e: Exception) {
                        Log.e("SharedViewModel", "Error reloading categories: ${e.localizedMessage}")
                    }
                }
                onResult(success)
            } catch (e: Exception) {
                hideLoading()
                Log.e("SharedViewModel", "Error adding category: ${e.localizedMessage}")
                showSnackbar("No se pudo agregar la categoría. Inténtalo de nuevo.")
                onResult(false)
            }
        }
    }

    val allJobs: StateFlow<List<JobRequest>> = repository.getAllJobs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val professionals: StateFlow<List<UserProfile>> = repository.getAllProfessionals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val openJobs: StateFlow<List<JobRequest>> = repository.getOpenJobs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<AppNotification>> = repository.getNotificationsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Conteo de la campanita: solo no leídas entre las que la pantalla de
     * notificaciones muestra (las 10 más recientes de las últimas 2 semanas,
     * que ya vienen filtradas por el repositorio). Al marcar una como leída
     * el conteo baja en la misma emisión del flujo.
     */
    val unreadNotificationsCount: StateFlow<Int> = notifications
        .map { list -> list.sortedByDescending { it.timestamp }.take(10).count { !it.isRead } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _selectedJobId = MutableStateFlow<String?>(null)
    val selectedJobId = _selectedJobId.asStateFlow()

    /**
     * Solicitud publicada desde la que el profesional abrió el chat sin
     * postularse todavía ("Contactar cliente"). Mientras esté activa no existe
     * hilo en el servidor; la postulación se crea recién al enviar el primer
     * mensaje, para que abrir el chat no envíe nada por sí solo.
     */
    private val _pendingApplyJobId = MutableStateFlow<String?>(null)
    val pendingApplyJobId = _pendingApplyJobId.asStateFlow()

    /**
     * Consulta directa abierta desde el directorio del cliente. Igual que la
     * postulación del profesional, no se crea nada en el backend al abrir el
     * chat: la solicitud nace con el primer mensaje.
     */
    private val _directChatDraft = MutableStateFlow<DirectChatDraft?>(null)
    val directChatDraft = _directChatDraft.asStateFlow()

    val directChatDraftJob: StateFlow<JobRequest?> = _directChatDraft
        .map { it?.toJobRequest() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _typingStatus = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val typingStatus = _typingStatus.asStateFlow()

    // Completado forzoso del perfil tras Google con datos faltantes.
    private val _requireProfileCompletion = MutableStateFlow(false)
    val requireProfileCompletion = _requireProfileCompletion.asStateFlow()

    fun setRequireProfileCompletion(value: Boolean) {
        _requireProfileCompletion.value = value
    }

    /**
     * Un registro nuevo no fuerza el modal “editar perfil” al entrar. El gate
     * sigue activo para login/Google con datos incompletos si esta bandera no
     * fue puesta por el flujo de registro.
     */
    private val _bypassProfileCompletion = MutableStateFlow(false)
    val bypassProfileCompletion = _bypassProfileCompletion.asStateFlow()

    fun setBypassProfileCompletion(value: Boolean) {
        _bypassProfileCompletion.value = value
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val isPartnerTyping: StateFlow<Boolean> = typingStatus
        .map { map ->
            val currentUserId = currentUser.value?.id ?: ""
            map.filterKeys { it != currentUserId }.values.any { it }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    protected var activeChatsListener: com.google.firebase.firestore.ListenerRegistration? = null

    override fun onCleared() {
        super.onCleared()
        activeChatsListener?.remove()
    }

    /** Todos los mensajes locales: listas de conversaciones y conteo de no leídos. */
    val allChatMessages: StateFlow<List<ChatMessage>> = repository.getAllChatMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * No leídos por solicitud, calculados en el backend en una sola consulta.
     * Es la fuente de los badges: no depende de que el cuerpo del chat esté en Room.
     */
    private val _unreadCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val unreadCounts: StateFlow<Map<String, Int>> = _unreadCounts.asStateFlow()

    fun refreshUnreadCounts() {
        viewModelScope.launch {
            repository.fetchUnreadChatCounts()?.let { counts ->
                _unreadCounts.value = counts
            }
        }
    }

    /** Al abrir un chat se marca leído también en el mapa para que el badge baje al instante. */
    fun clearUnread(jobId: String) {
        _unreadCounts.update { current -> current - jobId }
    }

    /**
     * Escucha en tiempo real los chats de varios jobs (listas de conversaciones).
     * Devuelve los registros para liberarlos con [stopListeningToChats].
     */
    fun pullChatsForJobs(jobIds: List<String>): List<com.google.firebase.firestore.ListenerRegistration?> {
        return jobIds.map { repository.pullChatsForJob(it) }
    }

    fun refreshChatsForJobs(jobIds: List<String>) {
        viewModelScope.launch {
            jobIds.forEach { jobId ->
                try { repository.refreshChatsForJob(jobId) } catch (e: Exception) {
                    Log.e("SharedViewModel", "Falla refrescar chat $jobId: ${e.localizedMessage}")
                }
            }
        }
    }

    fun stopListeningToChats(listeners: List<com.google.firebase.firestore.ListenerRegistration?>) {
        listeners.forEach { registration ->
            try {
                registration?.remove()
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla liberar listener de chat: ${e.localizedMessage}")
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedJob: StateFlow<JobRequest?> = _selectedJobId
        .flatMapLatest { id ->
            if (id != null) repository.getJobById(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedJobMessages: StateFlow<List<ChatMessage>> = _selectedJobId
        .flatMapLatest { id ->
            if (id != null) repository.getChatMessagesForJob(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun loginWithGoogle(
        idToken: String? = null,
        email: String,
        name: String,
        avatarUrl: String?,
        role: String,
        customPhone: String? = null,
        customDepartment: String? = null,
        customMunicipality: String? = null,
        customAddress: String? = null,
        customCategory: String? = null,
        workPhotos: List<String> = emptyList(),
        customHourlyRate: Double? = null,
        onResult: (String?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                showLoading("Iniciando sesión segura con Google...")
                val error = repository.loginWithGoogle(
                    idToken = idToken,
                    email = email,
                    name = name,
                    avatarUrl = avatarUrl,
                    role = role,
                    customPhone = customPhone,
                    customDepartment = customDepartment,
                    customMunicipality = customMunicipality,
                    customAddress = customAddress,
                    customCategory = customCategory,
                    customWorkPhotos = workPhotos,
                    customHourlyRate = customHourlyRate,
                    context = getApplication<Application>()
                )
                if (error == null) {
                    // El modo activo nunca puede exceder las capacidades reales
                    // de la cuenta (p. ej. una cuenta Google nueva, que nace CLIENT).
                    _activeRole.value = appRole?.takeIf { currentUser.value.hasCapability(it) } ?: role
                    registerFcmToken()
                    refreshAll()
                }
                onResult(error)
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla inicio de sesión con Google: ${e.localizedMessage}")
                com.galibu.core.data.telemetry.AppTelemetry.error(
                    "auth",
                    "Google login falló al guardar la sesión",
                    e
                )
                onResult("No se pudo iniciar sesión con Google. Inténtalo nuevamente.")
            } finally {
                hideLoading()
            }
        }
    }

    fun login(email: String, password: String, role: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                showLoading("Verificando credenciales...")
                kotlinx.coroutines.delay(1000)
                val errorMsg = repository.login(email, password, role)
                if (errorMsg == null) {
                    _activeRole.value = appRole ?: role
                    registerFcmToken()
                    refreshAll()
                }
                onResult(errorMsg)
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla inicio de sesión con contraseña: ${e.localizedMessage}")
                com.galibu.core.data.telemetry.AppTelemetry.error(
                    "auth",
                    "Login con contraseña falló al guardar la sesión",
                    e
                )
                onResult(e.localizedMessage ?: "Error desconocido durante el inicio de sesión.")
                val warning = AppNotification(
                    userId = "",
                    title = "Error de Sesión 🔐",
                    body = "No se pudo conectar al servidor: ${e.localizedMessage}"
                )
                database.appNotificationDao().insertNotification(warning)
            } finally {
                hideLoading()
            }
        }
    }

    /**
     * Reactiva una cuenta desactivada dentro del periodo de gracia.
     */
    fun reactivate(email: String, password: String, role: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                showLoading("Reactivando tu cuenta...")
                val errorMsg = repository.reactivate(email, password, role)
                if (errorMsg == null) {
                    _activeRole.value = appRole ?: role
                    registerFcmToken()
                    refreshAll()
                }
                onResult(errorMsg)
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla reactivación: ${e.localizedMessage}")
                onResult(e.localizedMessage ?: "No se pudo reactivar la cuenta.")
            } finally {
                hideLoading()
            }
        }
    }

    /** Reactiva una cuenta desactivada creada con Google. */
    fun reactivateWithGoogle(idToken: String, role: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                showLoading("Reactivando tu cuenta...")
                val errorMsg = repository.reactivateWithGoogle(idToken, role)
                if (errorMsg == null) {
                    _activeRole.value = appRole ?: role
                    registerFcmToken()
                    refreshAll()
                }
                onResult(errorMsg)
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla reactivación con Google: ${e.localizedMessage}")
                onResult(e.localizedMessage ?: "No se pudo reactivar la cuenta con Google.")
            } finally {
                hideLoading()
            }
        }
    }

    /**
     * Registra el token FCM (si existe) en el backend tras iniciar sesión.
     */
    private fun registerFcmToken() {
        viewModelScope.launch {
            try {
                val token = firebaseService.getStoredFcmToken(getApplication<Application>())
                if (token?.isNotBlank() == true) {
                    repository.registerDeviceToken(token, "ANDROID")
                }
            } catch (e: Exception) {
                Log.e("SharedViewModel", "registerFcmToken falló: ${e.localizedMessage}")
            }
        }
    }

    /**
     * Fuerza un refresco de jobs ignorando el throttle (se invoca al recibir un push FCM).
     */
    fun forceRefreshJobs() {
        viewModelScope.launch {
            try {
                repository.forceRefreshJobs()
            } catch (e: Exception) {
                Log.e("SharedViewModel", "forceRefreshJobs falló: ${e.localizedMessage}")
            }
        }
    }

    /**
     * Verifica si hay un refresh pendiente de jobs por push FCM y lo ejecuta.
     * Se llama al reanudar la pantalla de solicitudes.
     */
    fun checkPendingJobRefresh() {
        val firebase = FirebaseService()
        if (firebase.hasPendingJobRefresh(getApplication<Application>())) {
            forceRefreshJobs()
        }
    }

    /**
     * Envía al correo un código de 6 dígitos para restablecer la contraseña.
     * El backend no revela si el email existe; las cuentas de Google se salen.
     */
    fun sendPasswordResetEmail(email: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                showLoading("Enviando código de recuperación...")
                onResult(repository.forgotPassword(email))
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla al enviar código de recuperación: ${e.localizedMessage}")
                onResult(e.localizedMessage ?: "No se pudo enviar el código de recuperación.")
            } finally {
                hideLoading()
            }
        }
    }

    /**
     * Restablece la contraseña con el código solicitado antes.
     */
    fun resetPassword(email: String, code: String, newPassword: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                if (newPassword.length < 8) {
                    onResult("La nueva contraseña debe tener al menos 8 caracteres.")
                    return@launch
                }
                showLoading("Actualizando contraseña...")
                onResult(repository.resetPassword(email, code, newPassword))
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla al restablecer contraseña: ${e.localizedMessage}")
                onResult(e.localizedMessage ?: "No se pudo restablecer la contraseña.")
            } finally {
                hideLoading()
            }
        }
    }

    fun register(
        name: String,
        email: String,
        phone: String,
        password: String = "",
        role: String,
        category: String?,
        department: String? = "Bogotá D.C.",
        municipality: String? = "Bogotá",
        profilePhotoUrl: String? = null,
        address: String? = "",
        workPhotos: List<String> = emptyList(),
        hourlyRate: Double? = null,
        acceptedTerms: Boolean = false,
        googleIdToken: String? = null,
        onResult: (String?) -> Unit
    ) {
        // Un registro nuevo aterriza en el menú Inicio. La bandera se activa
        // antes de crear la sesión para que el gate de "completar perfil" no
        // alcance a mostrarse durante la transición al dashboard.
        _bypassProfileCompletion.value = true
        _requireProfileCompletion.value = false
        viewModelScope.launch {
            try {
                showLoading("Creando nueva cuenta de usuario...")
                kotlinx.coroutines.delay(1200)
                repository.registerUser(
                    getApplication<Application>(),
                    name, email, phone, password, role, category,
                    department, municipality, profilePhotoUrl, address,
                    workPhotos, hourlyRate, acceptedTerms, googleIdToken
                )
                onResult(null)
            } catch (e: Exception) {
                // El registro no se completó: retirar el bypass para que un
                // inicio de sesión posterior vuelva a evaluar el perfil.
                _bypassProfileCompletion.value = false
                Log.e("SharedViewModel", "Falla de registro: ${e.localizedMessage}")
                val rawMsg = e.localizedMessage ?: ""
                val alreadyRegistered = rawMsg.contains("EMAIL_EXISTS", ignoreCase = true) ||
                    rawMsg.contains("ya está registrado", ignoreCase = true)
                onResult(
                    if (alreadyRegistered) EMAIL_ALREADY_REGISTERED_SENTINEL
                    else rawMsg.ifBlank { "Error de comunicación con el servidor" }
                )
            } finally {
                hideLoading()
            }
        }
    }

    fun updateProfile(name: String, phone: String = "", workCategory: String?, profilePhotoUrl: String?, department: String? = "Bogotá D.C.", municipality: String? = "Bogotá", address: String? = null, hourlyRate: Double? = null, workPhotos: List<String>? = null, workDescription: String? = null) {
        viewModelScope.launch {
            try {
                showLoading("Actualizando información de tu perfil...")
                kotlinx.coroutines.delay(1000)

                // Teléfono sin UI: en blanco conserva el número actual.
                val finalPhone = phone.ifBlank { currentUser.value?.phone ?: "" }                
                var finalPhotoUrl = profilePhotoUrl
                val currentUserId = currentUser.value?.id ?: "unknown"
                if (!profilePhotoUrl.isNullOrEmpty() && !isFirebaseStorageUrl(profilePhotoUrl)) {
                    try {
                        val bytes = when {
                            profilePhotoUrl.startsWith("data:image") -> {
                                val comma = profilePhotoUrl.indexOf(',')
                                if (comma == -1) null else android.util.Base64.decode(
                                    profilePhotoUrl.substring(comma + 1),
                                    android.util.Base64.DEFAULT
                                )
                            }
                            profilePhotoUrl.startsWith("content://") || profilePhotoUrl.startsWith("file://") -> {
                                val uri = profilePhotoUrl.toUri()
                                getApplication<Application>().contentResolver.openInputStream(uri)?.use { it.readBytes() }
                            }
                            profilePhotoUrl.startsWith("http://") || profilePhotoUrl.startsWith("https://") -> {
                                val connection = java.net.URL(profilePhotoUrl).openConnection() as java.net.HttpURLConnection
                                connection.connectTimeout = 5000
                                connection.readTimeout = 5000
                                try { connection.inputStream.use { it.readBytes() } } finally { connection.disconnect() }
                            }
                            else -> {
                                val file = java.io.File(profilePhotoUrl)
                                if (file.exists()) file.readBytes() else null
                            }
                        }
                        if (bytes == null) error("No se pudo leer la imagen seleccionada")
                        val uploadedUrl = firebaseService.uploadProfilePhoto(currentUserId, bytes)
                        finalPhotoUrl = uploadedUrl
                    } catch (e: Exception) {
                        Log.e("SharedViewModel", "Error reading/uploading chosen image: ${e.javaClass.simpleName}")
                        showSnackbar("No se pudo subir la foto. Inténtalo de nuevo.")
                        return@launch
                    }
                }

                // Sube las fotos nuevas del portafolio y conserva las que ya son URL.
                val finalWorkPhotos = workPhotos?.let { photos ->
                    uploadPortfolioPhotos(currentUserId, photos)
                }
                
                val synced = repository.updateProfile(
                    name = name,
                    phone = finalPhone,
                    workCategory = workCategory,
                    profilePhotoUrl = finalPhotoUrl,
                    department = department,
                    municipality = municipality,
                    address = address,
                    hourlyRate = hourlyRate,
                    workPhotos = finalWorkPhotos?.joinToString("|"),
                    workDescription = workDescription
                )
                if (!synced) {
                    showWarning("Perfil guardado localmente; no se pudo sincronizar con el servidor.")
                }
                // No emitir aquí otro "Perfil actualizado": las pantallas de
                // perfil ya muestran su propia confirmación (p. ej.
                // "Información actualizada exitosamente"). Antes salían dos
                // Snackbars + una confirmación por hosts duplicados.
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla actualización de perfil: ${e.localizedMessage}")
                val user = currentUser.value
                val warning = AppNotification(
                    userId = user?.id ?: "",
                    title = "Perfil Actualizado Localmente ⏳",
                    body = "Tu perfil se guardó de forma local en el dispositivo. Falló sincronización con Firebase Firestore: ${e.localizedMessage}"
                )
                database.appNotificationDao().insertNotification(warning)
            } finally {
                hideLoading()
            }
        }
    }

    private fun isFirebaseStorageUrl(value: String): Boolean =
        value.startsWith("https://firebasestorage.googleapis.com/") ||
            value.startsWith("https://storage.googleapis.com/")

    /**
     * Sube las fotos nuevas del portafolio (data URI, content:// o file://) y
     * conserva sólo URLs Firebase Storage. Si una subida falla, no se envía el
     * valor original local/base64 al backend.
     */
    private suspend fun uploadPortfolioPhotos(userId: String, photos: List<String>): List<String> =
        withContext(Dispatchers.IO) {
        // IO: aquí se leen archivos/content:// y se descargan URLs HTTP; hacerlo
        // en el Main de viewModelScope congelaba la UI o lanzaba
        // NetworkOnMainThreadException abortando el guardado del perfil.
        val uploaded = mutableListOf<String>()
        photos.forEachIndexed { index, photo ->
            val value = photo.trim()
            if (value.isBlank()) return@forEachIndexed
            if (isFirebaseStorageUrl(value)) {
                uploaded.add(value)
                return@forEachIndexed
            }

            val bytes = try {
                when {
                    value.startsWith("data:image") -> {
                        val comma = value.indexOf(',')
                        if (comma == -1) null else android.util.Base64.decode(
                            value.substring(comma + 1),
                            android.util.Base64.DEFAULT
                        )
                    }
                    value.startsWith("content://") || value.startsWith("file://") -> {
                        getApplication<Application>().contentResolver
                            .openInputStream(value.toUri())
                            ?.use { it.readBytes() }
                    }
                    value.startsWith("http://") || value.startsWith("https://") -> {
                        val connection = java.net.URL(value).openConnection() as java.net.HttpURLConnection
                        connection.connectTimeout = 5000
                        connection.readTimeout = 5000
                        try { connection.inputStream.use { it.readBytes() } } finally { connection.disconnect() }
                    }
                    else -> {
                        val file = java.io.File(value)
                        if (file.exists()) file.readBytes() else null
                    }
                }
            } catch (e: Exception) {
                Log.e("SharedViewModel", "No se pudo leer la foto ${index + 1} del portafolio: ${e.javaClass.simpleName}")
                null
            }

            if (bytes == null) {
                showSnackbar("No se pudo procesar la foto ${index + 1}.")
                return@forEachIndexed
            }

            val stored = try {
                firebaseService.uploadWorkPhoto(
                    userId = userId,
                    photoId = "${index}_${System.currentTimeMillis()}",
                    photoBytes = bytes
                )
            } catch (e: Exception) {
                Log.e("SharedViewModel", "No se pudo subir la foto ${index + 1} del portafolio: ${e.localizedMessage}")
                showSnackbar("No se pudo subir la foto ${index + 1}.")
                return@forEachIndexed
            }
            uploaded.add(stored)
        }
        uploaded
    }

    fun updateUserDirectly(profile: UserProfile) {
        viewModelScope.launch {
            repository.updateUserDirectly(profile)
        }
    }

    /**
     * Upgrade explícito desde Perfil: activa la capacidad que falta
     * (CLIENT o PROFESSIONAL) y, si se pasa [workCategory], persiste los
     * datos profesionales del upgrade. La capacidad profesional exige
     * categoría, descripción y al menos una foto (las del parámetro o las
     * ya guardadas en el perfil); sin alguno se rechaza antes de tocar
     * el backend.
     */
    fun upgradeCapability(
        role: String,
        workCategory: String? = null,
        hourlyRate: Double? = null,
        workPhotos: List<String>? = null,
        workDescription: String? = null,
        onResult: (String?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                showLoading("Activando tu nueva capacidad...")
                val upperRole = role.trim().uppercase()
                val needsProfessional = upperRole == "PROFESSIONAL" || upperRole == "BOTH"
                if (needsProfessional) {
                    val current = currentUser.value
                    val effectiveCategory = workCategory?.takeIf { it.isNotBlank() } ?: current?.workCategory
                    if (effectiveCategory.isNullOrBlank()) {
                        onResult("Completa tu categoría profesional para poder ofrecer servicios.")
                        return@launch
                    }
                    val effectiveDescription = workDescription?.takeIf { it.isNotBlank() } ?: current?.workDescription
                    if (effectiveDescription.isNullOrBlank()) {
                        onResult("Completa la descripción de tus servicios para poder ofrecerlos.")
                        return@launch
                    }
                    val hasPhotos = workPhotos?.any { it.isNotBlank() } == true ||
                        !current?.workPhotos.isNullOrBlank()
                    if (!hasPhotos) {
                        onResult("Agrega al menos una foto de tus trabajos para poder ofrecer servicios.")
                        return@launch
                    }
                }
                val upgraded = repository.addRole(upperRole)
                if (upgraded == null) {
                    onResult("No se pudo activar la capacidad. Revisa tu conexión e inténtalo de nuevo.")
                    return@launch
                }
                if (needsProfessional) {
                    val finalPortfolio = workPhotos?.takeIf { photos -> photos.any { it.isNotBlank() } }?.let { photos ->
                        try {
                            uploadPortfolioPhotos(currentUser.value?.id ?: "unknown", photos).joinToString("|")
                        } catch (e: Exception) {
                            Log.e("SharedViewModel", "Falla subiendo fotos de portafolio: ${e.localizedMessage}")
                            null
                        }
                    }
                    val mergedCategory = workCategory?.takeIf { it.isNotBlank() } ?: upgraded.workCategory
                    repository.updateProfile(
                        name = upgraded.name,
                        phone = upgraded.phone,
                        workCategory = mergedCategory,
                        profilePhotoUrl = upgraded.profilePhotoUrl,
                        department = upgraded.department ?: "Bogotá D.C.",
                        municipality = upgraded.municipality ?: "Bogotá",
                        address = upgraded.address,
                        hourlyRate = hourlyRate ?: upgraded.hourlyRate,
                        workPhotos = finalPortfolio ?: upgraded.workPhotos,
                        workDescription = workDescription?.takeIf { it.isNotBlank() } ?: upgraded.workDescription
                    )
                }
                onResult(null)
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla al activar capacidad: ${e.localizedMessage}")
                onResult(e.localizedMessage ?: "No se pudo activar la capacidad.")
            } finally {
                hideLoading()
            }
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                showLoading("Actualizando contraseña segura...")
                kotlinx.coroutines.delay(1000)
                onResult(repository.changePassword(currentPassword, newPassword))
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla cambio de contraseña: ${e.localizedMessage}")
                onResult(e.localizedMessage ?: "No se pudo cambiar la contraseña.")
            } finally {
                hideLoading()
            }
        }
    }

    fun deleteAccount(onResult: (String?) -> Unit = {}) {
        viewModelScope.launch {
            try {
                showLoading("Eliminando tu cuenta de forma segura...")
                kotlinx.coroutines.delay(1500)
                val error = repository.deleteAccount()
                if (error == null) {
                    _selectedJobId.value = null
                    _pendingApplyJobId.value = null
                }
                onResult(error)
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla eliminación de cuenta: ${e.localizedMessage}")
                onResult(e.localizedMessage ?: "No se pudo eliminar la cuenta.")
            } finally {
                hideLoading()
            }
        }
    }

    fun cancelJobRequest(jobId: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                showLoading("Cancelando solicitud...")
                repository.cancelJobRequest(jobId)
                onResult(true)
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla cancelando solicitud: ${e.localizedMessage}")
                onResult(false)
            } finally {
                hideLoading()
            }
        }
    }

    // --- Subscription (Bues Pro) ---

    private val _subscription = MutableStateFlow<com.galibu.core.data.remote.SubscriptionDto?>(null)
    val subscription: StateFlow<com.galibu.core.data.remote.SubscriptionDto?> = _subscription.asStateFlow()

    /** Baja el estado del plan del profesional desde el backend. */
    fun loadSubscription() {
        viewModelScope.launch {
            try {
                val result = repository.getSubscription()
                if (result != null) {
                    _subscription.value = result
                } else {
                    Log.e("SharedViewModel", "Suscripción desconocida (fallo de red/servidor)")
                    showSnackbar("No se pudo cargar tu suscripción. Revisa tu conexión.")
                }
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla cargando suscripción: ${e.localizedMessage}")
                showSnackbar("No se pudo cargar tu suscripción. Revisa tu conexión.")
            }
        }
    }

    /** Crea el link de pago de Bold para activar o renovar Bues Pro. */
    fun startSubscriptionCheckout(
        plan: String,
        onCheckout: (com.galibu.core.data.remote.BoldCheckoutResponse) -> Unit
    ) {
        viewModelScope.launch {
            try {
                showLoading("Conectando con Bold...")
                val checkout = repository.createSubscriptionCheckout(plan)
                if (checkout.checkoutUrl.isBlank()) {
                    showError("Bold no devolvió un link de pago. Inténtalo de nuevo.")
                    return@launch
                }
                onCheckout(checkout)
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla creando checkout de suscripción: ${e.localizedMessage}")
                showError("No se pudo iniciar el pago de Bues Pro. Verifica tu conexión.")
            } finally {
                hideLoading()
            }
        }
    }

    /** Cancela la renovación; el acceso ya pagado sigue hasta el vencimiento. */
    fun cancelSubscription(onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                showLoading("Cancelando renovación...")
                _subscription.value = repository.cancelSubscription()
                showSnackbar("Renovación cancelada. Conservas Bues Pro hasta el vencimiento.")
                onResult(true)
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla cancelando suscripción: ${e.localizedMessage}")
                showError("No se pudo cancelar la renovación. Inténtalo de nuevo.")
                onResult(false)
            } finally {
                hideLoading()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                showLoading("Cerrando tu sesión de forma segura...")
                kotlinx.coroutines.delay(1000)
                // Desregistra el token FCM del backend antes de cerrar la sesión.
                try {
                    val token = firebaseService.getStoredFcmToken(getApplication<Application>())
                    if (!token.isNullOrBlank()) {
                        repository.removeDeviceToken(token, "ANDROID")
                    }
                } catch (e: Exception) {
                    Log.e("SharedViewModel", "removeDeviceToken falló: ${e.localizedMessage}")
                }
                repository.logout()
                resetSessionState()
                _selectedJobId.value = null
                _pendingApplyJobId.value = null
                com.galibu.core.data.AppGraph.activeBannerNotification.value = null
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla al cerrar sesión: ${e.localizedMessage}")
                showError("No se pudo cerrar la sesión. Verifica tu conexión e inténtalo nuevamente.")
            } finally {
                hideLoading()
            }
        }
    }

    // --- Job Selection ---

    /** Push del sistema para eventos del ciclo de vida. Cada app lo implementa. */
    protected open fun dispatchEventPush(notif: AppNotification) {}

    /** Push del sistema para movimientos de la billetera. Por defecto usa el canal de eventos. */
    protected open fun dispatchWalletPush(notif: AppNotification) = dispatchEventPush(notif)

    /**
     * Guarda una notificación en la campanita local y lanza el push del sistema.
     * [wallet] permite usar un canal de notificación específico para recargas.
     */
    protected fun publishUserNotification(
        title: String,
        body: String,
        jobId: String? = null,
        wallet: Boolean = false
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            try {
                val notification = AppNotification(
                    userId = user.id,
                    title = title,
                    body = body,
                    timestamp = System.currentTimeMillis(),
                    isRead = false,
                    jobId = jobId
                )
                database.appNotificationDao().insertNotification(notification)
                if (wallet) {
                    dispatchWalletPush(notification)
                } else {
                    dispatchEventPush(notification)
                }
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla publicando notificación: ${e.localizedMessage}")
            }
        }
    }

    /** Baja los jobs del backend (dispara detección de eventos aceptar/iniciar/finalizar). */
    fun refreshMyJobs(force: Boolean = false) {
        viewModelScope.launch {
            try {
                if (force) repository.forceRefreshJobs() else repository.refreshJobs()
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla refrescar jobs: ${e.localizedMessage}")
            }
        }
    }

    /** Actualiza el directorio de profesionales (solo cuando se está viendo). */
    fun refreshProfessionals() {
        viewModelScope.launch {
            try {
                repository.refreshProfessionals()
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla refrescar profesionales: ${e.localizedMessage}")
            }
        }
    }

    /** Relee el perfil/plan del usuario (p. ej. si cambió desde otro dispositivo). */
    fun refreshMe() {
        viewModelScope.launch {
            try {
                repository.refreshMe()
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla refrescar perfil: ${e.localizedMessage}")
            }
        }
    }

    fun selectJob(jobId: String?) {
        activeChatsListener?.remove()
        activeChatsListener = null

        _selectedJobId.value = jobId

        if (jobId != null) {
            // En un chat en borrador todavía no hay conversación en el backend
            // (no existe la postulación ni la consulta directa): no se intenta
            // bajar mensajes ni detalle.
            val isDraft = jobId == _pendingApplyJobId.value || isDirectDraftJob(jobId)
            if (!isDraft) {
                activeChatsListener = repository.pullChatsForJob(jobId)
            }
            if (!isDraft) {
                viewModelScope.launch {
                    try {
                        repository.refreshJobDetails(jobId)
                    } catch (e: Exception) {
                        Log.e("SharedViewModel", "Error refrescando detalle: ${e.localizedMessage}")
                    }
                }
            }
        }
    }

    /** Re-baja el detalle del job seleccionado (estado/datos actualizados) sin tocar listeners. */
    fun refreshSelectedJob() {
        val jobId = _selectedJobId.value ?: return
        viewModelScope.launch {
            try {
                repository.refreshJobDetails(jobId)
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Error refrescando detalle: ${e.localizedMessage}")
            }
        }
    }

    // --- Chat ---

    val messages: StateFlow<List<ChatMessage>> = selectedJobMessages

    private var typingJob: kotlinx.coroutines.Job? = null

    /**
     * Prepara un chat en borrador con el cliente de una solicitud publicada.
     * No se envía ninguna postulación: eso ocurre con el primer mensaje (ver
     * [sendMessage]).
     */
    fun prepareContactDraft(parentJobId: String) {
        _pendingApplyJobId.value = parentJobId
    }

    /** True si el id corresponde al borrador de consulta directa actual. */
    fun isDirectDraftJob(jobId: String?): Boolean {
        val draft = _directChatDraft.value ?: return false
        return jobId == directDraftJobId(draft.proId)
    }

    /**
     * Abre un chat de consulta directa sin crear nada en el backend. El hilo
     * real se crea con el primer mensaje (ver [ensureDirectChatForDraft]).
     * Devuelve el id local del borrador.
     */
    fun prepareDirectChatDraft(proId: String, proName: String, proSpecialty: String): String? {
        val user = currentUser.value ?: return null
        val draft = DirectChatDraft(
            proId = proId,
            proName = proName,
            proSpecialty = proSpecialty,
            address = user.address ?: "Ubicación del cliente",
            department = user.department ?: "Bogotá D.C.",
            municipality = user.municipality ?: "Bogotá",
            clientId = user.id,
            clientName = user.name
        )
        _directChatDraft.value = draft
        val draftId = directDraftJobId(proId)
        selectJob(draftId)
        return draftId
    }

    /**
     * Primer mensaje de la consulta directa: aquí se crea el hilo en el backend
     * (o se reutiliza el que ya exista con ese profesional).
     */
    private suspend fun ensureDirectChatForDraft(): String? {
        val draft = _directChatDraft.value ?: return null
        val realId = repository.resolveChatJobId(
            proId = draft.proId,
            proName = draft.proName,
            proSpecialty = draft.proSpecialty,
            jobId = null,
            direct = true
        )
        if (realId != null) {
            _directChatDraft.value = null
            selectJob(realId)
        }
        return realId
    }

    /**
     * Primer mensaje del chat en borrador: aquí sí se crea la postulación y el
     * hilo pasa a ser el de la postulación (`app_...`).
     */
    private suspend fun ensureApplicationForDraft(): String? {
        val parentId = _pendingApplyJobId.value ?: return null
        val application = repository.applyToJob(parentId)
        _pendingApplyJobId.value = null
        selectJob(application.id)
        return application.id
    }

    /**
     * Los errores al enviar el primer mensaje de una postulación también pueden
     * ser 402 (cuota gratis agotada). Deben mostrar la alerta/paywall de Bues
     * Pro, no el aviso genérico de "solicitud cerrada".
     */
    private fun handleChatDraftError(e: Exception, fallback: String) {
        val http = e as? retrofit2.HttpException
        val serverMessage = http?.let { repository.backendErrorMessage(it) }
        val detail = serverMessage ?: e.localizedMessage.orEmpty()
        val isBuesProRequired = http?.code() == 402 ||
            detail.contains("servicios gratis", ignoreCase = true) ||
            detail.contains("Bues Pro", ignoreCase = true)
        if (isBuesProRequired) {
            Log.e("SharedViewModel", "Cuota gratis agotada al enviar mensaje: $detail")
            onBuesProRequired(
                detail.ifBlank {
                    "Usaste tus 3 servicios gratis. Activa Bues Pro para seguir tomando trabajos."
                }
            )
            return
        }
        if (detail.contains("servicio aceptado o en progreso", ignoreCase = true)) {
            // Regla de negocio: ya hay un servicio ACCEPTED/IN_PROGRESS con
            // este cliente/profesional en la misma categoría.
            showWarning(detail)
            return
        }
        if (http?.code() == 409) {
            // La solicitud o la conversación ya se cerró (p. ej. el otro
            // participante finalizó). Refrescar para bloquear el chat ya mismo.
            refreshSelectedJob()
            showWarning(
                detail.ifBlank { "Esta conversación está cerrada. No se pueden enviar más mensajes." },
                title = "Conversación cerrada"
            )
        } else {
            showSnackbar(if (detail.isNotBlank()) "No se pudo enviar el mensaje: $detail" else fallback)
        }
    }

    fun startListening(jobId: String) {
        selectJob(jobId)
        if (jobId == _pendingApplyJobId.value || isDirectDraftJob(jobId)) {
            // Chat en borrador: aún no hay hilo ni estado de escritura en el backend.
            typingJob?.cancel()
            typingJob = null
            _typingStatus.value = emptyMap()
            return
        }
        typingJob?.cancel()
        typingJob = viewModelScope.launch {
            repository.listenTypingStatus(jobId).collect {
                _typingStatus.value = it
            }
        }
        viewModelScope.launch {
            repository.markAsRead(jobId)
            clearUnread(jobId)
        }
    }

    fun stopListening() {
        val jobId = _selectedJobId.value
        if (jobId != null && jobId != _pendingApplyJobId.value && !isDirectDraftJob(jobId)) {
            viewModelScope.launch {
                repository.setTypingStatus(jobId, false)
            }
        }
        typingJob?.cancel()
        typingJob = null
        _typingStatus.value = emptyMap()
        _pendingApplyJobId.value = null
        _directChatDraft.value = null
        selectJob(null)
    }

    fun setTyping(typing: Boolean) {
        val jobId = _selectedJobId.value ?: return
        if (jobId == _pendingApplyJobId.value || isDirectDraftJob(jobId)) return
        viewModelScope.launch {
            repository.setTypingStatus(jobId, typing)
        }
    }

    fun sendChatMessage(text: String) {
        sendMessage(text)
    }

    fun sendMessage(text: String) {
        val jobId = _selectedJobId.value ?: return
        if (text.trim().isEmpty()) return
        // Chat en borrador: el primer mensaje es el que envía la postulación.
        if (jobId == _pendingApplyJobId.value) {
            viewModelScope.launch {
                try {
                    showLoading("Enviando mensaje...")
                    val applicationId = ensureApplicationForDraft()
                    if (applicationId == null) {
                        // La postulación ya no se pudo crear: antes se salía sin
                        // avisar y el mensaje simplemente desaparecía.
                        showSnackbar("No se pudo enviar el mensaje: la solicitud ya no está disponible.")
                        return@launch
                    }
                    repository.sendChatMessage(applicationId, text)
                } catch (e: Exception) {
                    handleChatDraftError(e, "No se pudo enviar el mensaje. Puede que la solicitud ya esté cerrada.")
                } finally {
                    hideLoading()
                }
            }
            return
        }
        // Consulta directa en borrador: el primer mensaje crea el hilo real.
        if (isDirectDraftJob(jobId)) {
            viewModelScope.launch {
                try {
                    showLoading("Enviando mensaje...")
                    val realId = ensureDirectChatForDraft()
                    if (realId == null) {
                        showSnackbar("No se pudo iniciar la conversación. Inténtalo de nuevo.")
                        return@launch
                    }
                    repository.sendChatMessage(realId, text)
                } catch (e: Exception) {
                    handleChatDraftError(e, "No se pudo enviar el mensaje. Verifica tu conexión.")
                } finally {
                    hideLoading()
                }
            }
            return
        }
        viewModelScope.launch {
            // Offline-first: se guarda local como pendiente y se intenta enviar;
            // si falla queda en Room para reintentar al abrir el chat (no se pierde).
            val local = repository.queueChatMessage(jobId, text)
            if (local == null) {
                showSnackbar("No se pudo enviar el mensaje. Verifica tu conexión.")
                return@launch
            }
            try {
                repository.sendChatMessageToServer(jobId, text)
                repository.deleteChatMessageById(local.id)
            } catch (e: retrofit2.HttpException) {
                // 4xx de negocio (p. ej. 409 conversación cerrada): el mensaje
                // no se reintenta para siempre; se descarta el pendiente y se
                // muestra el motivo real del backend.
                if (e.code() in listOf(400, 402, 403, 404, 409, 410, 422)) {
                    repository.deleteChatMessageById(local.id)
                    handleChatDraftError(e, "No se pudo enviar el mensaje.")
                } else {
                    Log.e("SharedViewModel", "Falla enviar mensaje (queda pendiente): ${e.localizedMessage}")
                    showSnackbar("Sin conexión: tu mensaje se enviará cuando vuelva la conexión.")
                }
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla enviar mensaje (queda pendiente): ${e.localizedMessage}")
                showSnackbar("Sin conexión: tu mensaje se enviará cuando vuelva la conexión.")
            }
        }
    }

    /** Reintenta los mensajes encolados sin conexión, en orden de envío. */
    fun retryPendingChatMessages() {
        viewModelScope.launch {
            val pending = try {
                repository.getPendingChatMessages()
            } catch (e: Exception) {
                return@launch
            }
            for (msg in pending) {
                try {
                    repository.sendChatMessageToServer(msg.jobId, msg.text)
                    repository.deleteChatMessageById(msg.id)
                } catch (e: retrofit2.HttpException) {
                    if (e.code() in listOf(400, 402, 403, 404, 409, 410, 422)) {
                        // Error definitivo: no dejar el mensaje pendiente para siempre.
                        repository.deleteChatMessageById(msg.id)
                        if (e.code() == 409) {
                            runCatching { repository.refreshJobDetails(msg.jobId) }
                            if (msg.jobId == _selectedJobId.value) {
                                val detail = repository.backendErrorMessage(e).orEmpty()
                                showWarning(
                                    detail.ifBlank { "Esta conversación está cerrada. No se pueden enviar más mensajes." },
                                    title = "Conversación cerrada"
                                )
                            }
                        }
                    } else {
                        Log.e("SharedViewModel", "Reintento de mensaje pendiente falló: ${e.localizedMessage}")
                    }
                } catch (e: Exception) {
                    Log.e("SharedViewModel", "Reintento de mensaje pendiente falló: ${e.localizedMessage}")
                }
            }
        }
    }

    fun sendMessage(message: ChatMessage) {
        val jobId = _selectedJobId.value ?: return
        viewModelScope.launch {
            try {
                val targetId = when {
                    jobId == _pendingApplyJobId.value -> {
                        val applicationId = ensureApplicationForDraft()
                        if (applicationId == null) {
                            showSnackbar("No se pudo enviar el mensaje: la solicitud ya no está disponible.")
                            return@launch
                        }
                        applicationId
                    }
                    isDirectDraftJob(jobId) -> {
                        val realId = ensureDirectChatForDraft()
                        if (realId == null) {
                            showSnackbar("No se pudo iniciar la conversación. Inténtalo de nuevo.")
                            return@launch
                        }
                        realId
                    }
                    else -> jobId
                }
                repository.sendMessage(targetId, message)
            } catch (e: Exception) {
                handleChatDraftError(e, "No se pudo enviar el mensaje. Inténtalo de nuevo.")
            }
        }
    }

    fun sendImageMessage(imageBytes: ByteArray) {
        val jobId = _selectedJobId.value ?: return
        viewModelScope.launch {
            try {
                showLoading("Enviando imagen...")
                val targetId = when {
                    jobId == _pendingApplyJobId.value -> {
                        val applicationId = ensureApplicationForDraft()
                        if (applicationId == null) {
                            showSnackbar("No se pudo enviar la imagen: la solicitud ya no está disponible.")
                            return@launch
                        }
                        applicationId
                    }
                    isDirectDraftJob(jobId) -> {
                        val realId = ensureDirectChatForDraft()
                        if (realId == null) {
                            showSnackbar("No se pudo iniciar la conversación. Inténtalo de nuevo.")
                            return@launch
                        }
                        realId
                    }
                    else -> jobId
                }
                repository.sendImageMessage(targetId, imageBytes)
            } catch (e: Exception) {
                handleChatDraftError(e, "No se pudo enviar la imagen. Puede que la solicitud ya esté cerrada.")
            } finally {
                hideLoading()
            }
        }
    }

    // --- Payments ---

    /**
     * Finaliza el servicio contra el backend. El pago entre cliente y profesional
     * ocurre fuera de la app (efectivo/Nequi/transferencia), por eso no se cobra
     * nada aquí: solo se cierra el trabajo y se habilita la calificación.
     */
    fun payAndCompleteJob(
        jobId: String,
        paymentMethod: String,
        onResult: () -> Unit,
        onFailure: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                showLoading("Finalizando servicio...")
                repository.finishService(jobId)
                onResult()
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla finalizando servicio: ${e.localizedMessage}")
                showError("No se pudo finalizar el servicio. Verifica tu conexión e inténtalo de nuevo.")
                // La hoja de confirmación muestra un spinner local: si la petición
                // falla hay que liberarlo o el usuario queda bloqueado en ella.
                onFailure()
            } finally {
                hideLoading()
            }
        }
    }

    /**
     * Finaliza el servicio desde el chat. Lo usa el profesional en trabajos en
     * curso; replica el mismo comportamiento que el detalle: cierra el trabajo
     * y, si se envía calificación, la registra en la misma llamada.
     */
    open fun finishService(
        jobId: String,
        stars: Int? = null,
        comment: String? = null,
        onResult: () -> Unit = {},
        onFailure: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                showLoading("Finalizando servicio...")
                repository.finishService(jobId, stars, comment)
                repository.refreshJobDetails(jobId)
                onResult()
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla finalizando servicio: ${e.localizedMessage}")
                showError("No se pudo finalizar el servicio. Verifica tu conexión e inténtalo de nuevo.")
                onFailure()
            } finally {
                hideLoading()
            }
        }
    }

    /** jobId -> timestamp del último envío de calificación (para deduplicar doble clic). */
    private val ratingLastSent = mutableMapOf<String, Long>()
    private val RATING_COOLDOWN_MS = 6_000L

    fun submitRating(
        jobId: String,
        rating: Float,
        review: String,
        isClientRating: Boolean,
        onSuccess: (() -> Unit)? = null
    ) {
        val now = System.currentTimeMillis()
        val last = ratingLastSent[jobId] ?: 0L
        if (now - last < RATING_COOLDOWN_MS) {
            Log.d("SharedViewModel", "submitRating ignorado (cooldown) para jobId=$jobId")
            return
        }
        ratingLastSent[jobId] = now
        Log.d("SharedViewModel", "submitRating iniciado jobId=$jobId stars=$rating isClient=$isClientRating")
        viewModelScope.launch {
            try {
                showLoading("Enviando calificación...")
                repository.submitServiceRating(jobId, rating, review, isClientRating)
                if (onSuccess != null) onSuccess() else showSnackbar("Calificación publicada.")
                Log.d("SharedViewModel", "submitRating OK jobId=$jobId")
            } catch (e: retrofit2.HttpException) {
                Log.e("SharedViewModel", "Falla calificar servicio: ${e.code()} ${e.localizedMessage}")
                val serverMsg = repository.backendErrorMessage(e)
                showError(serverMsg ?: "No se pudo enviar la calificación. Inténtalo de nuevo.")
            } catch (e: java.io.IOException) {
                Log.e("SharedViewModel", "Falla calificar servicio (red): ${e.localizedMessage}")
                showError("Sin conexión: no se pudo enviar la calificación. Verifica tu internet.")
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla calificar servicio: ${e.localizedMessage}")
                showError("No se pudo enviar la calificación. Inténtalo de nuevo.")
            } finally {
                // Libera el cooldown tras un breve margen para evitar reenvío inmediato.
                viewModelScope.launch {
                    delay(RATING_COOLDOWN_MS)
                    ratingLastSent.remove(jobId)
                }
                hideLoading()
            }
        }
    }

    // --- Notifications ---

    fun markNotificationAsRead(id: Int) {
        viewModelScope.launch {
            try {
                repository.markNotificationAsRead(id)
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla marcar notificación: ${e.localizedMessage}")
            }
        }
    }

    private val _startServiceError = MutableStateFlow<String?>(null)

    /**
     * Error del último intento de iniciar servicio. Se muestra dentro de la hoja
     * del código para que el usuario pueda corregirlo sin perder el contexto.
     */
    val startServiceError: StateFlow<String?> = _startServiceError.asStateFlow()

    protected fun publishStartServiceError(message: String?) {
        _startServiceError.value = message
    }

    fun clearStartServiceError() {
        _startServiceError.value = null
    }

    open fun startService(jobId: String, verificationCode: String, onResult: () -> Unit = {}) {
        viewModelScope.launch {
            publishStartServiceError(null)
            try {
                showLoading("Validando código...")
                repository.startService(jobId, verificationCode)
                repository.refreshJobDetails(jobId)
                hideLoading()
                onResult()
            } catch (e: retrofit2.HttpException) {
                hideLoading()
                val serverMessage = repository.backendErrorMessage(e)
                Log.e("SharedViewModel", "Error al iniciar servicio: ${e.code()} ${serverMessage ?: e.localizedMessage}")
                if (e.code() == 402) {
                    publishStartServiceError(null)
                    onBuesProRequired(
                        serverMessage
                            ?: "Usaste tus 3 servicios gratis. Activa Bues Pro para seguir tomando trabajos."
                    )
                } else {
                    publishStartServiceError(
                        when (e.code()) {
                            // El backend usa 403 tanto para "código inválido" como para
                            // "no eres el profesional asignado": se distingue por el texto.
                            403 -> when {
                                serverMessage == null ->
                                    "El código no es correcto. Pídele al cliente que lo revise e inténtalo de nuevo."
                                serverMessage.contains("código", ignoreCase = true) ->
                                    "El código no es correcto. Pídele al cliente que lo revise e inténtalo de nuevo."
                                else -> serverMessage
                            }
                            409 -> serverMessage
                                ?: "El servicio ya no se puede iniciar en su estado actual."
                            else -> serverMessage
                                ?: "No se pudo iniciar el servicio. Inténtalo de nuevo."
                        }
                    )
                }
            } catch (e: java.io.IOException) {
                hideLoading()
                Log.e("SharedViewModel", "Error al iniciar servicio (red): ${e.localizedMessage}")
                publishStartServiceError(
                    "Sin conexión: no se pudo validar el código. Revisa tu internet e inténtalo de nuevo."
                )
            } catch (e: Exception) {
                hideLoading()
                Log.e("SharedViewModel", "Error al iniciar servicio: ${e.localizedMessage}")
                publishStartServiceError("No se pudo iniciar el servicio. Inténtalo de nuevo.")
            } finally {
                hideLoading()
            }
        }
    }

    open fun cancelJob(jobId: String, reason: String = "", onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.cancelJob(jobId, reason)
                onComplete()
            } catch (e: retrofit2.HttpException) {
                Log.e("SharedViewModel", "Falla cancelar solicitud: ${e.code()} ${e.localizedMessage}")
                val serverMsg = repository.backendErrorMessage(e)
                showError(serverMsg ?: "No se pudo cancelar la solicitud. Inténtalo de nuevo.")
            } catch (e: java.io.IOException) {
                Log.e("SharedViewModel", "Falla cancelar solicitud (red): ${e.localizedMessage}")
                showError("Sin conexión: no se pudo cancelar la solicitud. Verifica tu internet.")
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla cancelar solicitud: ${e.localizedMessage}")
                showError("No se pudo cancelar la solicitud. Inténtalo de nuevo.")
            }
        }
    }

    /**
     * Punto de extensión cuando el backend exige el plan (HTTP 402, servicios
     * gratis agotados). La app profesional lo sobrescribe para abrir el plan
     * Bues Pro además del aviso.
     */
    protected open fun onBuesProRequired(message: String) {
        showWarning(message, "Bues Pro")
    }

    open fun professionalAccept(jobId: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                showLoading("Aceptando solicitud...")
                repository.professionalAcceptJob(jobId)
                repository.refreshJobDetails(jobId)
                hideLoading()
                showSnackbar("Solicitud aceptada. Puedes iniciar el servicio.")
                onComplete()
            } catch (e: retrofit2.HttpException) {
                hideLoading()
                val serverMessage = repository.backendErrorMessage(e)
                Log.e("SharedViewModel", "Error al aceptar solicitud: HTTP ${e.code()} ${serverMessage ?: e.localizedMessage}")
                if (e.code() == 402) {
                    onBuesProRequired(
                        serverMessage
                            ?: "Usaste tus 3 servicios gratis. Activa Bues Pro para seguir tomando trabajos."
                    )
                } else {
                    showError(serverMessage ?: "No se pudo aceptar la solicitud. Inténtalo de nuevo.")
                }
            } catch (e: java.io.IOException) {
                hideLoading()
                Log.e("SharedViewModel", "Error al aceptar solicitud (red): ${e.localizedMessage}")
                showError("Sin conexión: no se pudo aceptar la solicitud. Verifica tu internet.")
            } catch (e: Exception) {
                hideLoading()
                Log.e("SharedViewModel", "Error al aceptar solicitud: ${e.localizedMessage}")
                showError("No se pudo aceptar la solicitud. Inténtalo de nuevo.")
            } finally {
                hideLoading()
            }
        }
    }

    open fun clientAcceptJob(jobId: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                showLoading("Aceptando al profesional...")
                repository.clientAcceptJob(jobId)
                repository.refreshJobDetails(jobId)
                hideLoading()
                showSnackbar("Profesional aceptado. Pueden iniciar el servicio.")
                onComplete()
            } catch (e: retrofit2.HttpException) {
                hideLoading()
                Log.e("SharedViewModel", "Error al aceptar profesional: HTTP ${e.code()} ${e.localizedMessage}")
                showError(
                    repository.backendErrorMessage(e)
                        ?: "No se pudo aceptar al profesional. Inténtalo de nuevo."
                )
            } catch (e: Exception) {
                hideLoading()
                Log.e("SharedViewModel", "Error al aceptar profesional: ${e.localizedMessage}")
                showError("No se pudo aceptar al profesional. Inténtalo de nuevo.")
            } finally {
                hideLoading()
            }
        }
    }

    /**
     * El cliente rechaza una postulación concreta. La solicitud sigue abierta
     * para otras postulaciones; el chat de ese profesional queda cerrado.
     */
    fun rejectApplication(jobId: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                showLoading("Rechazando postulación...")
                repository.rejectApplication(jobId)
                repository.refreshJobDetails(jobId)
                hideLoading()
                showSnackbar("Postulación rechazada. La solicitud sigue abierta para otros profesionales.")
                onComplete()
            } catch (e: Exception) {
                hideLoading()
                Log.e("SharedViewModel", "Error al rechazar postulación: ${e.localizedMessage}")
                showError("No se pudo rechazar la postulación. Inténtalo de nuevo.")
            } finally {
                hideLoading()
            }
        }
    }

    /** Marca como leídas todas las notificaciones de una solicitud (al abrir su detalle). */
    fun markJobNotificationsAsRead(jobId: String) {
        viewModelScope.launch {
            try {
                val userId = currentUser.value?.id ?: return@launch
                repository.markJobNotificationsAsRead(userId, jobId)
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Falla marcar notificaciones del job: ${e.localizedMessage}")
            }
        }
    }

    fun markAllNotificationsAsRead() {
        viewModelScope.launch {
            try {
                val currentNotifications = notifications.value
                currentNotifications.forEach { notif ->
                    if (!notif.isRead) {
                        repository.markNotificationAsRead(notif.id)
                    }
                }
            } catch (e: Exception) {
                Log.e("SharedViewModel", "Error marking all notifications read: ${e.localizedMessage}")
            }
        }
    }

    fun triggerSimulatedFcmPush(title: String, body: String) {
        viewModelScope.launch {
            val user = currentUser.value ?: return@launch
            val notification = AppNotification(
                userId = user.id,
                title = title,
                body = body,
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
            database.appNotificationDao().insertNotification(notification)
        }
    }
}

