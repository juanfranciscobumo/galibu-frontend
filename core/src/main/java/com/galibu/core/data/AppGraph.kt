package com.galibu.core.data

import android.app.Application
import android.util.Log
import com.galibu.core.data.firebase.FirebaseService
import com.galibu.core.data.local.AppDatabase
import com.galibu.core.data.model.AppNotification
import com.galibu.core.data.model.FirebaseCategory
import com.galibu.core.data.model.FirebaseDepartment
import com.galibu.core.data.remote.ApiClient
import com.galibu.core.data.remote.KeystoreTokenStorage
import com.galibu.core.data.remote.SessionEvents
import com.galibu.core.data.remote.SyncStateDto
import com.galibu.core.data.remote.TokenStore
import com.galibu.core.data.repository.GalibuRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Grafo de dependencias del proceso.
 *
 * Existe un único [GalibuRepository] para toda la app, de modo que el modo
 * cliente y el modo profesional compartan la misma sesión, la misma base local
 * y los mismos flujos. Antes cada ViewModel construía su propio repositorio y
 * los dos estados podían divergir (saldo viejo, usuario nulo, notificaciones
 * duplicadas) al cambiar de modo.
 */
object AppGraph {

    @Volatile
    private var repositoryInstance: GalibuRepository? = null

    @Volatile
    private var tokenStoreInstance: TokenStore? = null

    /**
     * Alcance del proceso para el trabajo que debe existir una sola vez:
     * restaurar sesión, escuchar notificaciones y cargar configuración.
     * Antes vivía en cada ViewModel, así que al entrar a modo profesional se
     * duplicaban el colector y las cargas.
     */
    private val processScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _sessionReady = MutableStateFlow(false)
    val sessionReady: StateFlow<Boolean> = _sessionReady.asStateFlow()

    private val _departments = MutableStateFlow<List<FirebaseDepartment>>(emptyList())
    val departments: StateFlow<List<FirebaseDepartment>> = _departments.asStateFlow()

    private val _categories = MutableStateFlow<List<FirebaseCategory>>(emptyList())
    val categories: StateFlow<List<FirebaseCategory>> = _categories.asStateFlow()

    /** Notificación que la app muestra como banner in-app. Única para todo el proceso. */
    val activeBannerNotification = MutableStateFlow<AppNotification?>(null)

    /** Aviso mostrado tras cerrar la sesión local por rechazo definitivo del servidor. */
    data class SessionEndedNotice(val title: String, val message: String)

    private val _sessionEndedNotice = MutableStateFlow<SessionEndedNotice?>(null)
    val sessionEndedNotice: StateFlow<SessionEndedNotice?> = _sessionEndedNotice.asStateFlow()

    fun dismissSessionEndedNotice() {
        _sessionEndedNotice.value = null
    }

    /**
     * La app está en primer plano. Lo actualiza la Activity principal y lo usa
     * FCM para no mostrar push del sistema ni banner mientras el usuario está
     * leyendo el chat (los mensajes se ven directamente en la conversación).
     */
    @Volatile
    private var appInForeground = false

    fun setAppForeground(value: Boolean) {
        appInForeground = value
    }

    fun isAppForeground(): Boolean = appInForeground

    /**
     * Se emite al recibir un push FCM. Sirve para refrescar al instante la UI
     * (antes el push solo dejaba un flag que se consumía al recomponer, así que
     * la lista podía tardar hasta el siguiente sondeo de 60 s).
     */
    private val _pushSignal = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    val pushSignal: SharedFlow<Unit> = _pushSignal.asSharedFlow()

    /**
     * Cambios detectados en el backend. Cada pantalla escucha solo el dominio
     * que está mostrando, así que el refresco ocurre al instante y no se
     * descargan listas que el usuario no está viendo.
     */
    private val _syncEvents = MutableSharedFlow<SyncScope>(extraBufferCapacity = 16)
    val syncEvents: SharedFlow<SyncScope> = _syncEvents.asSharedFlow()

    /** Canal para despertar el sondeo cuando llega una push. */
    private val syncWakeup = Channel<Unit>(Channel.CONFLATED)
    private var realtimeSyncJob: Job? = null

    @Volatile
    private var lastSyncState: SyncStateDto? = null

    @Volatile
    private var lastSyncUserId: String? = null

    private const val SYNC_POLL_MS = 3_000L
    private const val SYNC_ERROR_RETRY_MS = 10_000L

    /**
     * Lo asigna la Activity (que sí conoce la clase de destino y el helper de
     * push). El repositorio solo invoca este callback.
     */
    @Volatile
    var eventPushHandler: ((AppNotification) -> Unit)? = null

    @Volatile
    private var globalSyncStarted = false

    /**
     * Arranca una sola vez la sincronización global del proceso. Es idempotente:
     * da igual cuántos ViewModels (cliente/profesional) llamen a [start].
     */
    fun start(application: Application) {
        if (globalSyncStarted) return
        synchronized(this) {
            if (globalSyncStarted) return
            globalSyncStarted = true

            val repo = repository(application)
            repo.onEventNotification = { notification ->
                eventPushHandler?.invoke(notification)
            }

            processScope.launch {
                try {
                    if (repo.currentUser.value == null && repo.restoreSession()) {
                        repo.refreshAll()
                    }
                } catch (e: Exception) {
                    Log.e("AppGraph", "Error restaurando sesión: ${e.localizedMessage}")
                } finally {
                    _sessionReady.value = true
                }
            }

            // Refresh rechazado de forma definitiva (sesión reemplazada por
            // otro dispositivo, tokens revocados, etc.): limpiar la sesión
            // local sin llamar a /auth/logout y avisar en la UI.
            processScope.launch {
                SessionEvents.ended.filterNotNull().collect { ended ->
                    SessionEvents.consumeEnded()
                    try {
                        repo.endSessionLocally()
                    } catch (e: Exception) {
                        Log.e("AppGraph", "Error cerrando sesión local: ${e.localizedMessage}")
                    }
                    val message = if (ended.code == SessionEvents.REASON_SESSION_REPLACED) {
                        ended.message?.takeIf { it.isNotBlank() }
                            ?: SessionEvents.DEFAULT_SESSION_REPLACED_MESSAGE
                    } else {
                        SessionEvents.GENERIC_SESSION_ENDED_MESSAGE
                    }
                    _sessionEndedNotice.value = SessionEndedNotice(
                        title = "Sesión cerrada",
                        message = message
                    )
                }
            }

            processScope.launch {
                var firstCollect = true
                repo.getNotificationsFlow().collect { list ->
                    if (firstCollect) {
                        firstCollect = false
                        return@collect
                    }
                    if (list.isNotEmpty()) {
                        val latest = list.maxByOrNull { it.timestamp }
                        if (latest != null && System.currentTimeMillis() - latest.timestamp < 15000) {
                            activeBannerNotification.value = latest
                        }
                    }
                }
            }

            processScope.launch { loadGeoConfig(repo) }
        }
    }

    /** Recarga departamentos y categorías desde el backend. */
    fun refreshGeoConfig(application: Application) {
        processScope.launch { loadGeoConfig(repository(application)) }
    }

    /** Actualiza las categorías tras crear una nueva. */
    fun updateCategories(categories: List<FirebaseCategory>) {
        _categories.value = categories
    }

    /**
     * Llamado desde [com.galibu.core.data.firebase.GalibuMessagingService] al
     * recibir un push: avisa a la UI y pide una sincronización inmediata.
     * El sondeo en primer plano solo refresca la pantalla visible; si el
     * sondeo no está activo (app en segundo plano) se conserva el refresco
     * directo como respaldo.
     */
    fun onPushReceived(application: Application) {
        _pushSignal.tryEmit(Unit)
        if (realtimeSyncJob?.isActive == true) {
            requestImmediateSync()
        } else {
            processScope.launch {
                try {
                    repository(application).forceRefreshJobs()
                } catch (e: Exception) {
                    Log.e("AppGraph", "Refresco tras push falló: ${e.localizedMessage}")
                }
            }
        }
    }

    /**
     * Arranca el sondeo ligero de cambios mientras la app está en primer plano.
     * Es idempotente y lo controla la Activity en onStart/onStop.
     */
    fun startRealtimeSync(application: Application) {
        if (realtimeSyncJob?.isActive == true) return
        synchronized(this) {
            if (realtimeSyncJob?.isActive == true) return
            lastSyncState = null
            lastSyncUserId = null
            realtimeSyncJob = processScope.launch {
                while (isActive) {
                    val repo = repository(application)
                    val user = repo.currentUser.value
                    if (user == null) {
                        lastSyncState = null
                        lastSyncUserId = null
                        delay(1_000)
                        continue
                    }
                    // Al cambiar de cuenta se reinicia la línea base para no
                    // comparar versiones de usuarios distintos.
                    if (user.id != lastSyncUserId) {
                        lastSyncUserId = user.id
                        lastSyncState = null
                    }

                    val state = try {
                        repo.fetchSyncState()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.d("AppGraph", "Sync falló: ${e.localizedMessage}")
                        null
                    }

                    if (state == null) {
                        delay(SYNC_ERROR_RETRY_MS)
                        continue
                    }

                    val previous = lastSyncState
                    lastSyncState = state
                    if (previous != null) {
                        if (state.jobs != previous.jobs) _syncEvents.tryEmit(SyncScope.JOBS)
                        if (state.chats != previous.chats) _syncEvents.tryEmit(SyncScope.CHATS)
                        if (state.professionals != previous.professionals) {
                            _syncEvents.tryEmit(SyncScope.PROFESSIONALS)
                        }
                        if (state.profile != previous.profile) _syncEvents.tryEmit(SyncScope.PROFILE)
                    }

                    // Duerme hasta el siguiente ciclo, salvo que llegue una push.
                    withTimeoutOrNull(SYNC_POLL_MS) { syncWakeup.receive() }
                }
            }
        }
    }

    /** Detiene el sondeo al pasar la app a segundo plano. */
    fun stopRealtimeSync() {
        realtimeSyncJob?.cancel()
        realtimeSyncJob = null
        lastSyncState = null
        lastSyncUserId = null
    }

    /** Fuerza una comprobación inmediata (push FCM, volver del background, etc.). */
    fun requestImmediateSync() {
        syncWakeup.trySend(Unit)
    }

    // --- Presencia ---
    private var presenceJob: Job? = null
    private val presenceSessionId: String = java.util.UUID.randomUUID().toString()
    private const val PRESENCE_HEARTBEAT_MS = 15_000L

    /**
     * Marca al usuario como Conectado mientras la app está en primer plano.
     * Se envía heartbeat periódico; una pantalla de chat solo lee el estado
     * del otro usuario.
     */
    fun startPresence(application: Application) {
        presenceJob?.cancel()
        val repo = repository(application)
        presenceJob = processScope.launch {
            while (isActive) {
                val loggedIn = repo.currentUser.value?.id?.isNotBlank() == true
                if (loggedIn) {
                    try {
                        repo.presenceHeartbeat(presenceSessionId)
                    } catch (e: Exception) {
                        Log.d("AppGraph", "Heartbeat presence falló: ${e.localizedMessage}")
                    }
                }
                delay(PRESENCE_HEARTBEAT_MS)
            }
        }
    }

    /** Marca esta sesión como Desconectada al pasar la app a segundo plano. */
    fun stopPresence(application: Application) {
        presenceJob?.cancel()
        presenceJob = null
        if (tokenStore(application).hasTokens()) {
            processScope.launch {
                try {
                    repository(application).presenceDisconnect(presenceSessionId)
                } catch (e: Exception) {
                    Log.d("AppGraph", "Disconnect presence falló: ${e.localizedMessage}")
                }
            }
        }
    }

    private suspend fun loadGeoConfig(repo: GalibuRepository) {
        try {
            _departments.value = repo.getDepartments()
            _categories.value = repo.getCategories()
        } catch (e: Exception) {
            Log.e("AppGraph", "Error cargando configuración: ${e.localizedMessage}")
        }
    }

    fun tokenStore(application: Application): TokenStore =
        tokenStoreInstance ?: synchronized(this) {
            tokenStoreInstance ?: TokenStore(KeystoreTokenStorage(application))
                .also { tokenStoreInstance = it }
        }

    fun repository(application: Application): GalibuRepository =
        repositoryInstance ?: synchronized(this) {
            repositoryInstance ?: build(application).also { repositoryInstance = it }
        }

    private fun build(application: Application): GalibuRepository {
        val database = AppDatabase.getDatabase(application)
        val tokenStore = tokenStore(application)
        val apiService = ApiClient.authedService(tokenStore)
        return GalibuRepository(
            userProfileDao = database.userProfileDao(),
            jobRequestDao = database.jobRequestDao(),
            chatMessageDao = database.chatMessageDao(),
            notificationDao = database.appNotificationDao(),
            firebaseService = FirebaseService(apiService),
            apiService = apiService,
            tokenStore = tokenStore
        )
    }
}
