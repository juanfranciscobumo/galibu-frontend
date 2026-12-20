package com.galibu.professional.ui.screens

import android.widget.Toast
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.PaddingValues
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.galibu.core.data.model.JobRequest
import com.galibu.core.data.model.UserProfile
import com.galibu.core.data.model.hasMissingForMode
import com.galibu.core.data.model.isWithinLastTwoWeeks
import com.galibu.core.data.model.normalizedEpochMs
import com.galibu.core.data.model.lastActivityAt
import com.galibu.core.data.model.serviceAmount
import com.galibu.core.data.model.hasMissingRequiredFields
import com.galibu.core.data.model.hasMissingProfessionalFields
import com.galibu.core.data.model.isDirectChat
import com.galibu.core.data.model.getStatusColor
import com.galibu.core.data.model.getStatusText
import com.galibu.core.data.SyncScope
import com.galibu.core.data.AppGraph
import com.galibu.core.data.remote.RatingDto
import com.galibu.core.ui.components.CategoryBadge
import com.galibu.core.ui.components.ChatRequestMetaRow
import com.galibu.core.ui.screens.ChatAndPaymentsScreen
import com.galibu.core.ui.components.GalibuAlertDialog
import com.galibu.core.ui.components.GalibuAlertType
import com.galibu.core.ui.components.BoldCheckoutDialog
import com.galibu.core.ui.components.GalibuLoadingOverlay
import com.galibu.core.ui.components.GalibuRatingSheet
import com.galibu.core.ui.components.PrimaryContactButton
import com.galibu.core.ui.components.PhotoCarousel
import com.galibu.core.ui.components.RequestSummaryCard
import com.galibu.core.ui.components.UserPresenceBadge
import com.galibu.core.ui.components.ImageViewerStyle
import com.galibu.core.ui.components.ZoomableImageUrl
import com.galibu.core.ui.components.CoachmarkAnchor
import com.galibu.core.ui.components.CoachmarkManager
import com.galibu.core.ui.components.CoachmarkOverlay
import com.galibu.core.ui.components.CoachmarkState
import com.galibu.core.ui.components.CoachmarkStep
// import removed

import com.galibu.core.ui.theme.ErrorRed
import com.galibu.core.ui.theme.PolishBlue
import com.galibu.core.ui.theme.PolishIce
import com.galibu.core.ui.screens.NotificationsAndHistoryScreen
import com.galibu.professional.ui.viewmodels.ProfessionalViewModel
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import com.galibu.core.ui.theme.PolishBg
import com.galibu.core.ui.theme.PolishBorder
import com.galibu.core.ui.theme.PolishDark
import com.galibu.core.ui.theme.PolishGrayText
import com.galibu.core.ui.theme.PolishGreen
import com.galibu.core.ui.theme.Radius

// Clean premium Light Palette matching the high-fidelity screenshots 
private val proBg = PolishBg      // Ultra-clean light gray/blue page background
private val proCardBg = Color(0xFFFFFFFF)  // Solid crisp white cards
private val proPrimary = PolishBlue  // Eye-catching brand blue
private val proTextMain = PolishDark // Sleek slate near-black primary texts
private val proTextSec = PolishGrayText  // Muted gray support texts
private val proBorder = PolishBorder   // Light gray borders for dividers
private val proGreenStyle = PolishGreen// Active/Verified emerald green
private val proRedStyle = Color(0xFFDC2626)  // Warning/Critical red
private val proOrangeStyle = Color(0xFFEAB308)// Gold Star Rating yellow

data class ProDisplayJob(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val budgetMin: Double,
    val duration: Int,
    val address: String,
    val clientName: String,
    val clientId: String = "",
    val isDemo: Boolean = false,
    val isHighPriority: Boolean = false,
    val timeAgo: String = "Hace 5 min",
    val createdAt: Long = 0L,
    val distance: String = "",
    val clientRating: String = "",
    val isDirectHire: Boolean = false,
    val counterOfferAmount: Double? = null,
    val counterOfferSender: String? = null,
    val proHourlyRate: Double? = null,
    val status: String = "NEGOTIATING",
    val suggestedPrice: Double? = null,
    val proRatingOfClient: Float? = null,
    val clientRatingOfPro: Float? = null,
    val proReviewOfClient: String? = null,
    val clientReviewOfPro: String? = null,
    val municipality: String = "",
    val department: String = "",
    val source: String? = null,
    val photos: String? = null,
    /** Padre de la publicación cuando esta tarjeta es una postulación. */
    val parentJobId: String? = null
)

fun formatDate(timestamp: Long): String {
    val ts = if (timestamp < 1_000_000_000_000L) timestamp * 1000 else timestamp
    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(ts))
}

fun formatTimeAgo(timestamp: Long): String {
    // Normaliza segundos vs milisegundos y calcula en cada composición.
    val ts = if (timestamp < 1_000_000_000_000L) timestamp * 1000 else timestamp
    val diff = (System.currentTimeMillis() - ts).coerceAtLeast(0)
    if (diff < 0) return "Hace un momento"
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24
    val weeks = days / 7
    val months = days / 30

    return when {
        minutes < 1 -> "Hace un momento"
        minutes < 60 -> "Hace $minutes min"
        hours < 24 -> "Hace $hours ${if (hours == 1L) "hora" else "horas"}"
        days < 7 -> "Hace $days ${if (days == 1L) "día" else "días"}"
        weeks < 4 -> "Hace $weeks ${if (weeks == 1L) "semana" else "semanas"}"
        else -> "Hace $months ${if (months == 1L) "mes" else "meses"}"
    }
}

sealed class ProfessionalScreenState {
    object Loading : ProfessionalScreenState()
    data class Success(
        val currentUser: UserProfile,
        val openJobs: List<JobRequest>,
        val allJobs: List<JobRequest>
    ) : ProfessionalScreenState()
    data class Error(val message: String) : ProfessionalScreenState()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfessionalDashboardScreen(
    viewModel: ProfessionalViewModel,
    pendingDetailJobId: String? = null,
    returnToInicioSignal: Int = 0,
    onPendingDetailConsumed: () -> Unit = {},
    onNavigateToChat: (String) -> Unit,
    onOpenChatFromDetail: (String, String) -> Unit = { _, chatId -> onNavigateToChat(chatId) },
    onNavigateToNegotiation: (String) -> Unit,
    onSwitchRole: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    // Interruptor global de coachmarks (monitor): se refresca sin bloquear la UI.
    LaunchedEffect(Unit) {
        try {
            CoachmarkManager.applyRemoteConfig(context, viewModel.repository.getPublicConfig())
        } catch (e: Exception) {
            // Sin conexión: se conserva el último valor conocido.
        }
    }
    val currentUser by viewModel.currentUser.collectAsState()
    val openJobs by viewModel.openJobs.collectAsState()
    val allJobs by viewModel.allJobs.collectAsState()
    val notifications by viewModel.notifications.collectAsState(initial = emptyList())
    val unreadNotificationsCount by viewModel.unreadNotificationsCount.collectAsState(initial = 0)
    val allMessages by viewModel.allChatMessages.collectAsState()
    val unreadCounts by viewModel.unreadCounts.collectAsState()

    // Historial de calificaciones: se carga al abrir el dashboard (no al
    // entrar a la pestaña) para que al tocarla ya esté listo.
    var historyRatings by remember { mutableStateOf<List<RatingDto>>(emptyList()) }
    var historyLoading by remember { mutableStateOf(true) }
    LaunchedEffect(currentUser?.id) {
        val uid = currentUser?.id ?: return@LaunchedEffect
        historyLoading = true
        try {
            historyRatings = viewModel.repository.getUserRatings(uid)
        } catch (e: Exception) {
            historyRatings = emptyList()
        }
        historyLoading = false
    }
    // Badges de no leídos: se refrescan al entrar, con cada push y al volver
    // de segundo plano (p. ej. tocando una notificación).
    LaunchedEffect(Unit) { viewModel.refreshUnreadCounts() }
    LaunchedEffect(Unit) {
        com.galibu.core.data.AppGraph.pushSignal.collect {
            viewModel.refreshUnreadCounts()
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshUnreadCounts()
        // Con la app en segundo plano el sistema dibuja la push y no llama a
        // onMessageReceived, así que al volver se refrescan las solicitudes
        // (sin esperar al throttle) para que la lista ya esté al día.
        viewModel.forceRefreshJobs()
    }
    val boldCheckout by viewModel.boldCheckout.collectAsState()
    // Los snackbars se muestran en el host raíz (MainActivity); no duplicar
    // otro SnackbarHost aquí, que pintaría cada mensaje dos veces.

    // Escucha inicial de mis chats activos al entrar al dashboard.
    // Los mensajes nuevos llegan por push FCM; al abrir un chat específico
    // se hace pull inmediato de ese hilo (ver ChatAndPaymentsScreen).
    val myChatJobIds = remember(allJobs, allMessages, currentUser) {
        val sentIds = allMessages.filter { it.senderId == currentUser?.id }.map { it.jobId }.toSet()
        allJobs.filter {
            (it.professionalId == currentUser?.id || it.id in sentIds) &&
                it.status.uppercase() !in listOf("COMPLETED", "COMPLETADO", "CANCELLED", "CANCELADO")
        }.map { it.id }
    }
    LaunchedEffect(myChatJobIds) {
        if (myChatJobIds.isNotEmpty()) {
            viewModel.pullChatsForJobs(myChatJobIds)
        }
    }

    // Conversaciones activas (las mismas que muestra el tab Mensajes).
    val activeChatJobIds = remember(allJobs, allMessages, currentUser) {
        val sentIds = allMessages.filter { it.senderId == currentUser?.id }.map { it.jobId }.toSet()
        allJobs.filter { job ->
            (job.professionalId == currentUser?.id || job.id in sentIds) &&
                job.status.uppercase() !in listOf("COMPLETED", "COMPLETADO", "CANCELLED", "CANCELADO")
        }.map { it.id }.toSet()
    }
    // El colector de sincronización vive mientras dura la pantalla: si cambia
    // la lista de chats activos, se usa siempre la versión más reciente.
    val activeChatJobIdsState = rememberUpdatedState(activeChatJobIds)

    // Fotos de los clientes de mis chats (para el avatar de Mensajes).
    var clientPhotoUrls by remember { mutableStateOf<Map<String, String?>>(emptyMap()) }
    LaunchedEffect(activeChatJobIds, allJobs) {
        val ids = allJobs.mapNotNull { it.clientId }.distinct().filter { it !in clientPhotoUrls }
        if (ids.isNotEmpty()) {
            val loaded = ids.associateWith { id ->
                try {
                    viewModel.repository.getUserById(id)?.profilePhotoUrl
                } catch (e: Exception) {
                    null
                }
            }
            clientPhotoUrls = clientPhotoUrls + loaded
        }
    }

    // Contador del menú: mensajes sin leer de conversaciones activas, tomados
    // del backend (autoritativo) para no depender de que el hilo esté en Room.
    val unreadChatCount = remember(activeChatJobIds, unreadCounts) {
        activeChatJobIds.sumOf { unreadCounts[it] ?: 0 }
    }

    val scope = rememberCoroutineScope()
    var showNotificationsDialog by rememberSaveable { mutableStateOf(false) }

    // Re-chequeo periódico de mis solicitudes: detecta oferta aceptada,
    // cliente que finaliza/califica y servicio completado (campanita + push).
    // Permiso de notificaciones del sistema (Android 13+) para las push de eventos.
    val pushPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            pushPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Estado del plan Pro: alimenta el pill del encabezado y la pestaña "Mi Plan".
    LaunchedEffect(Unit) { viewModel.loadSubscription() }

    // Screen State Centralized
    val screenState = remember(currentUser, openJobs, allJobs) {
        val user = currentUser
        if (user == null) {
            ProfessionalScreenState.Loading
        } else {
            ProfessionalScreenState.Success(user, openJobs, allJobs)
        }
    }

    // 5 main navigation tabs requested by user: "trabajos", "mi wallet", "mensajes", "historial", "perfil"
    var selectedTab by rememberSaveable { mutableStateOf("Inicio") }
    // El subformulario de Perfil (editar/foto/clave) oculta el menú inferior.
    var hideBottomBar by rememberSaveable { mutableStateOf(false) }

    // Coachmarks: anclas y estado por pestaña (solo primera vez)
    val inicioAnchor = remember { CoachmarkAnchor() }
    val mensajesAnchor = remember { CoachmarkAnchor() }
    val historialAnchor = remember { CoachmarkAnchor() }
    val perfilAnchor = remember { CoachmarkAnchor() }
    val navAnchor = remember { CoachmarkAnchor() }

    val inicioCoachmark = CoachmarkManager.rememberCoachmarkState("professional_inicio")
    val mensajesCoachmark = CoachmarkManager.rememberCoachmarkState("professional_mensajes")
    val historialCoachmark = CoachmarkManager.rememberCoachmarkState("professional_historial")
    val perfilCoachmark = CoachmarkManager.rememberCoachmarkState("professional_perfil")
    val navCoachmark = CoachmarkManager.rememberCoachmarkState("professional_nav")

    // Coachmarks overlay (solo primera vez): se muestran encima del contenido.
    CoachmarkOverlay(
        steps = when (selectedTab) {
            "Inicio" -> if (inicioCoachmark.shouldShow.value) listOf(
                CoachmarkStep.simple("Mis trabajos disponibles", "Aquí ves las solicitudes de clientes que coinciden con tu categoría y ubicación. Toca una para ver el detalle y hacer una oferta."),
                CoachmarkStep.simple("Solicitar servicio", "Desde el detalle de un cliente puedes enviarle tu oferta y empezar a conversar por chat.")
            ) else emptyList()
            "Mensajes" -> if (mensajesCoachmark.shouldShow.value) listOf(
                CoachmarkStep.simple("Tus conversaciones", "Aquí ves todos tus chats con clientes. Toca uno para abrirlo y responder.")
            ) else emptyList()
            "Historial" -> if (historialCoachmark.shouldShow.value) listOf(
                CoachmarkStep.simple("Historial de servicios", "Servicios completados, calificaciones recibidas y tu reputación como profesional.")
            ) else emptyList()
            "Perfil" -> if (perfilCoachmark.shouldShow.value) listOf(
                CoachmarkStep.simple("Tu perfil y ajustes", "Edita tu foto, gestiona tu suscripción Bues Pro y accede a soporte o sugerencias.")
            ) else emptyList()
            else -> emptyList()
        },
        state = when (selectedTab) {
            "Inicio" -> inicioCoachmark
            "Mensajes" -> mensajesCoachmark
            "Historial" -> historialCoachmark
            "Perfil" -> perfilCoachmark
            else -> navCoachmark
        }
    ) {}

    // Coachmark global de navegación (primera vez que se abre la app)
    CoachmarkOverlay(
        steps = if (navCoachmark.shouldShow.value) listOf(
            CoachmarkStep.simple(
                title = "Navega por la app",
                body = "La barra inferior te lleva a Inicio, Mi Plan, Mensajes, Historial y Perfil."
            )
        ) else emptyList(),
        state = navCoachmark
    ) {}

    // Al cargar la pantalla, verifica si llegó un push FCM mientras estaba fuera
    // y refresca los jobs si es necesario.
    LaunchedEffect(currentUser?.id) {
        if (currentUser != null) {
            viewModel.checkPendingJobRefresh()
        }
    }

    // Al cambiar de pestaña se refresca la pantalla que se acaba de abrir. Así
    // no queda vieja si el cambio ocurrió mientras el usuario estaba en otra
    // pestaña (el sondeo no refresca pantallas que no se están viendo).
    LaunchedEffect(selectedTab, currentUser?.id) {
        if (currentUser == null) return@LaunchedEffect
        when (selectedTab) {
            "Inicio" -> viewModel.refreshMyJobs(force = true)
            "Mensajes" -> {
                viewModel.refreshMyJobs(force = true)
                viewModel.refreshUnreadCounts()
            }
            "Mi Plan" -> viewModel.loadSubscription()
            "Perfil" -> viewModel.refreshMe()
        }
    }

    // El refresco de solicitudes ya no depende de un temporizador de 60 s:
    // AppGraph avisa cuando el backend cambia y aquí se actualiza solo la
    // pestaña visible (ver el colector de syncEvents más abajo).

    // Completado forzoso tras Google: ir a Perfil, abrir edición y bloquear
    // el resto hasta guardar todos los campos obligatorios.
    val requireCompletion by viewModel.requireProfileCompletion.collectAsState()
    val bypassProfileCompletion by viewModel.bypassProfileCompletion.collectAsState()
    LaunchedEffect(requireCompletion, currentUser, bypassProfileCompletion) {
        val user = currentUser
        if (!bypassProfileCompletion &&
            user != null && (user.hasMissingRequiredFields() || user.hasMissingProfessionalFields())) {
            viewModel.setRequireProfileCompletion(true)
        }
        if (requireCompletion) {
            if (bypassProfileCompletion) {
                selectedTab = "Inicio"
                viewModel.setRequireProfileCompletion(false)
                return@LaunchedEffect
            }
            selectedTab = "Perfil"
            if (user != null && !user.hasMissingRequiredFields() && !user.hasMissingProfessionalFields()) {
                viewModel.setRequireProfileCompletion(false)
            }
        } else if (bypassProfileCompletion) {
            selectedTab = "Inicio"
        }
    }

    var isAvailable by rememberSaveable { mutableStateOf(true) }
    var dismissedJobIds by rememberSaveable { mutableStateOf(emptySet<String>()) }


    var showPlanSheet by remember { mutableStateOf(false) }
    var selectedPlan by rememberSaveable { mutableStateOf("MONTHLY") }

    var selectedJobForRating by remember { mutableStateOf<JobRequest?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // El backend responde 402 cuando se agotaron los 3 servicios gratis: abre el paywall.
    val paywallRequested by viewModel.paywallRequested.collectAsState()
    LaunchedEffect(paywallRequested) {
        if (paywallRequested) {
            showPlanSheet = true
            viewModel.dismissPaywall()
        }
    }

    // Real jobs from Firestore matching professional specifications
    val proCategory = currentUser?.workCategory ?: ""
    val proMuni = currentUser?.municipality ?: ""
    val proDept = currentUser?.department ?: ""

    // Publicaciones a las que ya me postulé: se retiran del marketplace y
    // viven en "Mis trabajos activos" con su propio chat.
    val myAppliedParentIds = remember(allJobs, currentUser) {
        allJobs.filter { job ->
            !job.parentJobId.isNullOrBlank() &&
                job.professionalId == currentUser?.id &&
                job.status.uppercase() !in listOf("CANCELLED", "CANCELADO")
        }.mapNotNull { it.parentJobId }.toSet()
    }

    // Solicitudes abiertas en las que aún no me he postulado.
    val availableJobsForPro = remember(openJobs, currentUser, myAppliedParentIds) {
        openJobs.filter { job ->
            val notCreatedByMe = job.clientId != (currentUser?.id ?: "")
            // Excluir solicitudes ya tomadas por otro profesional.
            val notTaken = job.professionalId.isNullOrBlank()
            notCreatedByMe && notTaken && job.id !in myAppliedParentIds
        }
    }

    val filteredRealJobs = availableJobsForPro

    val realMappedJobs = remember(filteredRealJobs, currentUser) {
        filteredRealJobs.map { job ->
            val isHigh = job.budgetMin >= 30000
            val distText = ""
            val crText = ""
            ProDisplayJob(
                id = job.id,
                title = job.title,
                description = job.description,
                category = job.category,
                budgetMin = job.budgetMin,
                duration = 2,
                address = job.address,
                clientName = job.clientName,
                clientId = job.clientId,
                isDemo = false,
                isHighPriority = isHigh,
                timeAgo = formatTimeAgo(job.createdAt),
                distance = distText,
                clientRating = crText,
                status = job.status,
                createdAt = job.createdAt,
                suggestedPrice = job.suggestedPrice,
                proRatingOfClient = job.proRatingOfClient,
                clientRatingOfPro = job.clientRatingOfPro,
                proReviewOfClient = job.proReviewOfClient,
                clientReviewOfPro = job.clientReviewOfPro,
                municipality = job.municipality.orEmpty(),
                department = job.department.orEmpty(),
                source = job.source,
                photos = job.photos,
                parentJobId = job.parentJobId,
                proHourlyRate = job.proHourlyRate ?: currentUser?.hourlyRate
            )
        }
    }

    // Combined active jobs filtered out if dismissed
    val combinedJobs = remember(realMappedJobs, dismissedJobIds) {
        realMappedJobs.filter { it.id !in dismissedJobIds }
    }

    val matchingJobs = remember(combinedJobs) {
        combinedJobs
    }
    
    val otherJobs = remember(combinedJobs, matchingJobs) {
        emptyList<ProDisplayJob>()
    }

    // Fotos de los clientes (solicitantes) para mostrarlas en las tarjetas.
    val clientPhotoMap = remember { mutableStateMapOf<String, String?>() }
    LaunchedEffect(allJobs) {
        val uniqueIds = allJobs.map { it.clientId }.distinct().filter { it.isNotBlank() && !clientPhotoMap.containsKey(it) }
        uniqueIds.forEach { clientId ->
            try {
                val profile = viewModel.repository.getUserById(clientId)
                clientPhotoMap[clientId] = profile?.profilePhotoUrl
            } catch (e: Exception) {
                clientPhotoMap[clientId] = null
            }
        }
    }

    // Direct hiring requests from clients (direct-chat threads are not solicitudes).
    // Incluye mi trabajo asignado activo (ACCEPTED/IN_PROGRESS): su hogar es esta
    // sección, no el marketplace (que excluye lo asignado a mí).
    val directRealJobs = remember(allJobs, currentUser) {
        allJobs.filter { job ->
            val status = job.status.uppercase()
            val activeStatus = status in listOf(
                "OPEN", "NEGOTIATING", "NEGOCIANDO", "ACCEPTED", "ACEPTADO",
                "IN_PROGRESS", "EN_PROGRESO", "PENDING_RATING", "PENDIENTE_CALIFICACION"
            )
            // Si el cliente ya finalizó pero el profesional aún no calificó,
            // la solicitud debe seguir visible en Inicio para poder cerrarla.
            val completedPendingMyRating = status in listOf("COMPLETED", "COMPLETADO") &&
                job.proRatingOfClient == null

            job.professionalId == currentUser?.id &&
                (activeStatus || completedPendingMyRating)
        }
    }

    val directMappedJobs = remember(directRealJobs, currentUser) {
        directRealJobs.map { job ->
            val isHigh = job.budgetMin >= 30000
            val distText = ""
            val crText = ""
            ProDisplayJob(
                id = job.id,
                title = job.title,
                description = job.description,
                category = job.category,
                budgetMin = job.budgetMin,
                duration = 2,
                address = job.address,
                clientName = job.clientName,
                clientId = job.clientId,
                isDemo = false,
                isHighPriority = isHigh,
                timeAgo = if ((job.source ?: "") == "APPLICATION") "Postulación enviada"
                    else "Contratación Directa 🎯",
                distance = distText,
                clientRating = crText,
                isDirectHire = (job.source ?: "") == "DIRECTORY",
                counterOfferAmount = job.counterOfferAmount,
                counterOfferSender = job.counterOfferSender,
                proHourlyRate = job.proHourlyRate ?: currentUser?.hourlyRate,
                suggestedPrice = job.suggestedPrice,
                createdAt = job.createdAt,
                status = job.status,
                proRatingOfClient = job.proRatingOfClient,
                clientRatingOfPro = job.clientRatingOfPro,
                proReviewOfClient = job.proReviewOfClient,
                clientReviewOfPro = job.clientReviewOfPro,
                source = job.source,
                photos = job.photos,
                parentJobId = job.parentJobId
            )
        }
    }

    // Client Profile popup/dialog states
    var selectedClientIdForProfile by remember { mutableStateOf<String?>(null) }
    var selectedClientProfile by remember { mutableStateOf<UserProfile?>(null) }
    // Se guarda el snapshot del detalle abierto. Antes se reinicializaba con
    // `remember(pendingDetailJobId, ...)`, así que al consumir el id pendiente
    // (justo al volver del chat) el detalle se cerraba solo y caía en Inicio.
    var selectedJobForProfileDetails by remember { mutableStateOf<ProDisplayJob?>(null) }
    var isLoadingClientProfile by remember { mutableStateOf(false) }
    var showProRatingSheet by remember { mutableStateOf(false) }
    // Confirmación explícita antes de cerrar el servicio: la calificación es
    // opcional, pero finalizar nunca debe ocurrir solo por abrir o cerrar una hoja.
    var showProFinalizeConfirm by remember { mutableStateOf(false) }
    var clientRatings by remember { mutableStateOf<List<RatingDto>>(emptyList()) }
    var showClientRatingsHistory by remember { mutableStateOf(false) }
    // Diálogo de código de verificación para iniciar el servicio.
    var showStartServiceCodeDialog by remember { mutableStateOf(false) }
    var startServiceVerificationCode by remember { mutableStateOf("") }

    /** Cuando el profesional califica un servicio, vuelve al menú Inicio. */
    fun returnToInicioAfterRating() {
        selectedTab = "Inicio"
        selectedJobForProfileDetails = null
        selectedClientIdForProfile = null
        showProRatingSheet = false
        showProFinalizeConfirm = false
        selectedJobForRating = null
    }

    // Petición externa (p. ej. calificación desde el chat) para volver a Inicio.
    LaunchedEffect(returnToInicioSignal) {
        if (returnToInicioSignal > 0) returnToInicioAfterRating()
    }

    // Acciones directas desde la tarjeta del marketplace, sin abrir el detalle.
    // "Contactar cliente" abre la conversación sin postularse: la postulación
    // se envía recién con el primer mensaje del profesional.
    val sendJobRequest: (String) -> Unit = { jobId ->
        viewModel.prepareContactDraft(jobId)
        selectedClientIdForProfile = null
        selectedJobForProfileDetails = null
        onNavigateToChat(jobId)
    }
    val openJobChat: (String) -> Unit = { jobId ->
        viewModel.selectJob(jobId)
        onNavigateToChat(jobId)
    }
    // Al abrir el detalle se consulta el estado fresco del backend (una sola
    // petición) para no finalizar sobre datos viejos cuando el cliente ya cerró.
    // Mientras el detalle siga abierto, cada cambio real del backend vuelve a
    // traer el snapshot: el usuario ve el nuevo estado sin salir de la pantalla.
    LaunchedEffect(selectedJobForProfileDetails?.id) {
        val id = selectedJobForProfileDetails?.id ?: return@LaunchedEffect

        suspend fun refreshSnapshot() {
            val snap = try {
                viewModel.repository.getJobSnapshot(id)
            } catch (e: Exception) {
                null
            } ?: return
            selectedJobForProfileDetails = selectedJobForProfileDetails?.copy(
                status = snap.status,
                clientRatingOfPro = snap.clientRatingOfPro,
                proRatingOfClient = snap.proRatingOfClient
            )
        }

        refreshSnapshot()
        AppGraph.syncEvents.collect { scope ->
            if (scope == SyncScope.JOBS) refreshSnapshot()
        }
    }

    // Refresco dirigido por cambios reales del backend. Solo se actualiza la
    // pestaña que el usuario está viendo; el detalle abierto se refresca en el
    // efecto de arriba.
    LaunchedEffect(currentUser?.id) {
        if (currentUser == null) return@LaunchedEffect
        AppGraph.syncEvents.collect { scope ->
            when (scope) {
                SyncScope.JOBS -> {
                    if (selectedJobForProfileDetails == null &&
                        (selectedTab == "Inicio" || selectedTab == "Mensajes")
                    ) {
                        viewModel.refreshMyJobs(force = true)
                    }
                    // Historial: una nueva calificación debe aparecer sin salir.
                    if (selectedTab == "Historial") {
                        val uid = currentUser?.id
                        if (uid != null) {
                            historyRatings = try {
                                viewModel.repository.getUserRatings(uid)
                            } catch (e: Exception) {
                                historyRatings
                            }
                        }
                    }
                }
                SyncScope.CHATS -> {
                    viewModel.refreshUnreadCounts()
                    if (selectedTab == "Mensajes") {
                        viewModel.refreshChatsForJobs(activeChatJobIdsState.value.toList())
                    }
                }
                SyncScope.PROFILE -> {
                    viewModel.refreshMe()
                    if (selectedTab == "Mi Plan") viewModel.loadSubscription()
                }
                SyncScope.PROFESSIONALS -> Unit
            }
        }
    }

    LaunchedEffect(selectedClientIdForProfile, selectedJobForProfileDetails?.id) {
        val clientId = selectedClientIdForProfile
        if (clientId != null && clientId.isNotEmpty()) {
            isLoadingClientProfile = true
            try {
                var user = viewModel.repository.getUserById(clientId)
                if (user == null) {
                    // Sin perfil real en backend/Room: no fabricar datos ni
                    // persistirlos. El detalle solo se muestra con perfil real.
                    selectedClientProfile = null
                    clientRatings = emptyList()
                    viewModel.showSnackbar("No pudimos cargar el perfil del cliente.")
                } else {
                    if (user.profilePhotoUrl.isNullOrEmpty()) {
                        // Ensure profilePhotoUrl is never empty for clients
                        user = user.copy(profilePhotoUrl = "")
                        viewModel.repository.updateUserDirectly(user)
                    }
                    selectedClientProfile = user
                    clientRatings = viewModel.repository.getUserRatings(clientId)
                }
            } finally {
                isLoadingClientProfile = false
            }
        } else {
            selectedClientProfile = null
            isLoadingClientProfile = false
        }
    }

    // Overlay mientras se trae el perfil del cliente (consulta al backend).
    if (isLoadingClientProfile) {
        GalibuLoadingOverlay(
            isLoading = true,
            message = "Cargando perfil del cliente..."
        )
    }

    // Real historical active jobs
    val professionalActiveJobs = remember(allJobs, currentUser) {
        allJobs.filter { job ->
            val isAssignedPro = job.professionalId == currentUser?.id
            !job.isDirectChat() && isAssignedPro && (job.status == "OPEN" || job.status == "ACCEPTED" || job.status == "IN_PROGRESS" || job.status == "COMPLETED" || job.status == "NEGOTIATING" || job.status == "PENDING_RATING")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(proBg)
    ) {
        when (val state = screenState) {
            is ProfessionalScreenState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = proPrimary)
                }
            }
            is ProfessionalScreenState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.message,
                        color = Color.Red,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
            is ProfessionalScreenState.Success -> {
                // MAIN SCROLLABLE CONTENT BODY
                Column(
                    modifier = if (selectedTab == "Perfil") {
                        Modifier
                            .fillMaxSize()
                            .padding(bottom = if (hideBottomBar) 0.dp else 90.dp)
                    } else {
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 90.dp) // Leave exact space for bottom menu
                    }
                ) {
            when (selectedTab) {
                "Inicio" -> {
                    val firstName = remember(currentUser?.name) {
                        currentUser?.name?.trim()?.substringBefore(" ")?.ifBlank { "Usuario" } ?: "Usuario"
                    }
                    // Gate de onboarding: con perfil incompleto no se operan
                    // solicitudes hasta completarlo en Perfil.
                    val needsProfile = remember(currentUser) {
                        currentUser.hasMissingForMode("PROFESSIONAL")
                    }
                    if (needsProfile) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .clickable { selectedTab = "Perfil" },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFF59E0B).copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = Color(0xFF92400E),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Completa tu perfil para recibir solicitudes",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF92400E)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Sin categoría y datos básicos no puedes ofertar ni recibir solicitudes.",
                                        fontSize = 12.sp,
                                        color = Color(0xFFB45309)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = Color(0xFF92400E),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    // --- HEADER BLOCK (homologado con el inicio del cliente) ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "¡Hola, $firstName!",
                                    color = proTextSec,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(PolishGreen.copy(alpha = 0.1f))
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "Profesionales",
                                        color = PolishGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Solicitudes",
                                color = proTextMain,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Gestiona las solicitudes de servicio\nde tus clientes.",
                                color = proTextSec,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                            if (combinedJobs.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(30.dp))
                                        .background(proPrimary.copy(alpha = 0.1f))
                                        .border(1.dp, proPrimary.copy(alpha = 0.2f), RoundedCornerShape(30.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(proPrimary)
                                        )
                                        Text(
                                            text = "${combinedJobs.size} ${if (combinedJobs.size == 1) "nueva" else "nuevas"}",
                                            color = proPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.align(Alignment.Top),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Bell notification icon (igual que el cliente)
                            val unreadRealCount = unreadNotificationsCount
                            Box {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFF1F5F9))
                                        .clickable { showNotificationsDialog = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Notifications,
                                        contentDescription = "Notificaciones",
                                        tint = PolishDark,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                if (unreadRealCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE53935))
                                            .align(Alignment.TopEnd),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (unreadRealCount > 9) "9+" else unreadRealCount.toString(),
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            // Plan pill: muestra Bues Pro o los servicios gratis restantes.
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(30.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(Color(0xFF10B981), Color(0xFF059669))
                                        )
                                    )
                                    .clickable { selectedTab = "Mi Plan" }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .shadow(1.dp, RoundedCornerShape(30.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Plan",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    val sub by viewModel.subscription.collectAsState()
                                    Text(
                                        text = when {
                                            sub?.active == true -> "Pro"
                                            sub?.freeServicesRemaining != null -> "${sub?.freeServicesRemaining} restantes"
                                            else -> "Plan"
                                        },
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // --- DIRECT HIRING REQUESTS ---
                    if (directMappedJobs.isNotEmpty()) {
                        Text(
                            text = "MIS TRABAJOS ACTIVOS",
                            color = proPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                        directMappedJobs.forEach { job ->
                            JobRequestItem(
                                job = job,
                                onClientClick = { clickedId ->
                                    selectedClientIdForProfile = clickedId
                                    selectedJobForProfileDetails = job
                                },
                                onSendRequest = sendJobRequest,
                                onOpenChat = openJobChat,
                                clientPhotoUrl = clientPhotoMap[job.clientId],
                                unreadCount = unreadCounts[job.id] ?: 0,
                                presenceContent = {
                                    UserPresenceBadge(
                                        userId = job.clientId,
                                        viewModel = viewModel,
                                        testTag = "home_user_presence_${job.id}"
                                    )
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // --- LIST OF JOB REQUEST REQUISITIONS ---
                    // Trabajos completados esperando calificación del cliente: arriba del todo.
                    val jobsPendingRating = remember(allJobs, currentUser) {
                        allJobs.filter {
                            it.professionalId == currentUser?.id &&
                                it.status.uppercase() in listOf("COMPLETED", "COMPLETADO") &&
                                it.proRatingOfClient != null &&
                                it.clientRatingOfPro == null
                        }
                    }

                    jobsPendingRating.forEach { job ->
                        AcceptedServiceYellowBanner(
                            job = job
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Display Solicitudes cards separated in two categories if any are OPEN/available
                    if (combinedJobs.isNotEmpty()) {
                        if (matchingJobs.isNotEmpty()) {
                            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp)) {
                                Text(
                                    text = "Clientes que requieren tu servicio",
                                    color = proTextMain,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Nuevas solicitudes",
                                    color = proTextSec,
                                    fontSize = 13.sp
                                )
                            }
                            matchingJobs.forEach { job ->
                                JobRequestItem(
                                    job = job,
                                    onClientClick = { clickedId ->
                                        selectedClientIdForProfile = clickedId
                                        selectedJobForProfileDetails = job
                                    },
                                    onSendRequest = sendJobRequest,
                                    onOpenChat = openJobChat,
                                    clientPhotoUrl = clientPhotoMap[job.clientId],
                                    unreadCount = unreadCounts[job.id] ?: 0,
                                    presenceContent = {
                                        UserPresenceBadge(
                                            userId = job.clientId,
                                            viewModel = viewModel,
                                            testTag = "home_user_presence_${job.id}"
                                        )
                                    }
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }

                        if (otherJobs.isNotEmpty()) {
                            Text(
                                text = "Servicios disponibles",
                                color = proTextMain,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp)
                            )
                            otherJobs.forEach { job ->
                                JobRequestItem(
                                    job = job,
                                    onClientClick = { clickedId ->
                                        selectedClientIdForProfile = clickedId
                                        selectedJobForProfileDetails = job
                                    },
                                    onSendRequest = sendJobRequest,
                                    onOpenChat = openJobChat,
                                    clientPhotoUrl = clientPhotoMap[job.clientId],
                                    unreadCount = unreadCounts[job.id] ?: 0,
                                    presenceContent = {
                                        UserPresenceBadge(
                                            userId = job.clientId,
                                            viewModel = viewModel,
                                            testTag = "home_user_presence_${job.id}"
                                        )
                                    }
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .clickable { selectedTab = "Historial" },
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Undo,
                                    contentDescription = null,
                                    tint = proPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Ver solicitudes anteriores",
                                    color = proPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    } else if (directMappedJobs.isEmpty()) {
                        // Only show seeking state if there are neither requests nor active ones
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 50.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.HourglassEmpty,
                                contentDescription = null,
                                tint = proTextSec,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Buscando requerimientos...",
                                color = proTextMain,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            val locationLabel = remember(currentUser) {
                                val muni = currentUser?.municipality ?: "Bogotá"
                                val dept = currentUser?.department ?: "Bogotá"
                                if (muni.equals(dept, ignoreCase = true) || dept.contains(muni, ignoreCase = true)) {
                                    "Atendiendo $muni y alrededores."
                                } else {
                                    "Atendiendo $muni, $dept y alrededores."
                                }
                            }
                            Text(
                                text = locationLabel,
                                color = proTextSec,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }
                }

                "Mi Plan" -> {
                    // --- MI PLAN (Bues Pro) ---
                    LaunchedEffect(Unit) { viewModel.loadSubscription() }
                    val sub by viewModel.subscription.collectAsState()
                    val myCompleted = remember(allJobs, currentUser) {
                        allJobs.filter { it.professionalId == currentUser?.id && it.status == "COMPLETED" }
                    }
                    val monthStartMs = remember {
                        java.util.Calendar.getInstance().apply {
                            set(java.util.Calendar.DAY_OF_MONTH, 1)
                            set(java.util.Calendar.HOUR_OF_DAY, 0)
                            set(java.util.Calendar.MINUTE, 0)
                            set(java.util.Calendar.SECOND, 0)
                            set(java.util.Calendar.MILLISECOND, 0)
                        }.timeInMillis
                    }
                    // finalPrice nunca lo escribe el backend hoy: serviceAmount()
                    // usa el mismo criterio que el resto de la app (precio final
                    // o, en su defecto, el presupuesto del servicio).
                    // "Este mes" por última actividad del job: createdAt marcaba el
                    // mes en que se pidió, no en el que se completó.
                    val monthEarnings = myCompleted
                        .filter { it.lastActivityAt() >= monthStartMs }
                        .sumOf { it.serviceAmount() }
                    val totalEarnings = myCompleted.sumOf { it.serviceAmount() }
                    val localAcceptCount = remember(allJobs, currentUser) {
                        allJobs.count { it.professionalId == currentUser?.id && it.status in listOf("ACCEPTED", "IN_PROGRESS", "COMPLETED") }
                    }
                    // El contador que gatea la cuota gratis es el del backend;
                    // Room puede estar desfasado, así que manda la suscripción.
                    val acceptCount = sub?.freeServicesUsed ?: localAcceptCount
                    val planActive = sub?.active ?: (currentUser?.subscriptionPlan == "PRO")
                    // null mientras la suscripción no ha cargado: no se inventa "3 de 3".
                    val totalFree = sub?.freeServicesTotal ?: 3
                    val usedFree = sub?.freeServicesUsed ?: localAcceptCount
                    val remaining = sub?.freeServicesRemaining
                        ?: if (sub != null) (totalFree - usedFree).coerceAtLeast(0) else null
                    // Barra del plan: servicios gratis usados o avance del periodo
                    // Pro. El color pasa de verde a naranja y luego a rojo.
                    val planBarFraction = if (planActive) {
                        com.galibu.core.ui.utils.PlanProgress.proElapsedFraction(
                            System.currentTimeMillis(), sub?.expiresAt, sub?.periodStart
                        )
                    } else if (remaining == null) 0f else {
                        com.galibu.core.ui.utils.PlanProgress.freeUsedFraction(usedFree, totalFree)
                    }
                    val planBarColor = com.galibu.core.ui.utils.PlanProgress.colorFor(planBarFraction)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Mi Plan",
                            color = proTextMain,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                planActive -> "Bues Pro activo"
                                remaining == 0 -> "Ya usaste tus $totalFree servicios gratis"
                                else -> "$totalFree servicios gratis, luego Bues Pro"
                            },
                            color = proTextSec,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 1.dp)
                        )

                        // Tarjeta del plan
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(6.dp, RoundedCornerShape(20.dp))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = if (planActive) {
                                                listOf(PolishGreen, Color(0xFF15803D))
                                            } else {
                                                listOf(Color(0xFF2563EB), Color(0xFF1D4ED8))
                                            }
                                        )
                                    )
                                    .padding(24.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(planBarColor)
                                    )
                                    Spacer(modifier = Modifier.width(7.dp))
                                    Text(
                                        text = if (planActive) "Bues Pro activo" else "Plan gratuito",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (planActive) {
                                        "Acceso ilimitado a trabajos"
                                    } else if (remaining != null) {
                                        "$usedFree de $totalFree servicios gratis usados"
                                    } else {
                                        "Consultando servicios…"
                                    },
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (planActive) {
                                        sub?.expiresAt?.let { "Tu suscripción vence el ${formatDate(it)}." }
                                            ?: "Tu suscripción está activa."
                                    } else if (remaining == 0) {
                                        "Ya usaste tus $totalFree servicios gratis. Activa Bues Pro para seguir tomando trabajos."
                                    } else {
                                        "El cliente nunca paga. Tú solo pagas cuando superas los $totalFree servicios."
                                    },
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 12.sp
                                )
                                if (planActive || remaining != null) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    LinearProgressIndicator(
                                        progress = { planBarFraction },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = planBarColor,
                                        trackColor = Color.White.copy(alpha = 0.25f)
                                    )
                                }
                            }
                        }

                        // Botón de plan
                        Button(
                            onClick = { showPlanSheet = true },
                            colors = ButtonDefaults.buttonColors(containerColor = proPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .shadow(2.dp, RoundedCornerShape(14.dp)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (planActive) Icons.Default.Autorenew else Icons.Default.Star,
                                    contentDescription = "Plan",
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (planActive) "Renovar o cambiar plan" else "Activar Bues Pro",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Stats Row of 3 Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Col 1: Este mes
                            Card(
                                colors = CardDefaults.cardColors(containerColor = proCardBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, proBorder, RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDownward,
                                        contentDescription = null,
                                        tint = proRedStyle,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "$${com.galibu.core.ui.utils.PriceUtils.formatThousands(monthEarnings.toLong().toString())}",
                                        color = proTextMain,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Este mes",
                                        color = proTextSec,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            // Col 2: Ingresos
                            Card(
                                colors = CardDefaults.cardColors(containerColor = proCardBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, proBorder, RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowUpward,
                                        contentDescription = null,
                                        tint = proGreenStyle,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "$${com.galibu.core.ui.utils.PriceUtils.formatThousands(totalEarnings.toLong().toString())}",
                                        color = proTextMain,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Ingresos",
                                        color = proTextSec,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            // Col 3: Aceptaciones
                            Card(
                                colors = CardDefaults.cardColors(containerColor = proCardBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, proBorder, RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = proPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "$acceptCount",
                                        color = proTextMain,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Servicios usados",
                                        color = proTextSec,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Detalle del plan
                        Text(
                            text = "Detalle del plan",
                            color = proTextMain,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PlanInfoRow(
                                "Servicios gratis usados",
                                if (remaining != null) "$usedFree de $totalFree" else "Consultando…"
                            )
                            PlanInfoRow(
                                "Servicios gratis restantes",
                                if (remaining != null) "$remaining disponibles" else "Consultando…"
                            )
                            PlanInfoRow(
                                "Plan mensual",
                                "$${com.galibu.core.ui.utils.PriceUtils.formatThousands((sub?.monthlyPrice ?: 29900.0).toLong().toString())} COP"
                            )
                            PlanInfoRow(
                                "Plan anual",
                                "$${com.galibu.core.ui.utils.PriceUtils.formatThousands((sub?.yearlyPrice ?: 299000.0).toLong().toString())} COP"
                            )
                            PlanInfoRow(
                                "Estado",
                                when {
                                    planActive && sub?.status == "CANCELLED" -> "Cancelada · acceso hasta el vencimiento"
                                    planActive -> "Activa"
                                    else -> "Gratuito"
                                }
                            )
                        }

                        if (planActive) {
                            if (sub?.status == "CANCELLED") {
                                TextButton(onClick = { showPlanSheet = true }) {
                                    Text("Reactivar Bues Pro", color = proPrimary, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                TextButton(onClick = { viewModel.cancelSubscription { } }) {
                                    Text("Cancelar renovación", color = proRedStyle, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Text(
                            text = "Los pagos entre cliente y profesional se acuerdan por fuera de la app " +
                                "(efectivo, Nequi o transferencia). Bues App solo cobra la suscripción del profesional.",
                            color = proTextSec,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                "Mensajes" -> {
                    // --- MENSAJES VIEW ---
                    // Solo solicitudes activas: las cerradas no generan conversación.
                    // Incluye jobs donde escribí aunque aún no me asignen (pre-oferta).
                    val activeChatJobs = remember(allJobs, activeChatJobIds) {
                        allJobs.filter { it.id in activeChatJobIds }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Mensajes",
                            color = proTextMain,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (activeChatJobs.isNotEmpty()) {
                            Text(
                                text = "${activeChatJobs.size} conversaciones activas",
                                color = proTextSec,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(top = 1.dp)
                            )
                        }

                        if (activeChatJobs.isEmpty()) {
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
                                        .background(proPrimary.copy(alpha = 0.05f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Chat,
                                        contentDescription = null,
                                        tint = proPrimary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Sin conversaciones activas",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = proTextMain
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Aquí aparecerán tus chats presenciales con clientes.",
                                    fontSize = 13.sp,
                                    color = proTextSec,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        } else {
                            activeChatJobs.forEach { jobItem ->
                                val initials = (jobItem.clientName ?: "Cliente").trim().take(2).uppercase()
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = proCardBg),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, proBorder, RoundedCornerShape(16.dp))
                                        .clickable {
                                            viewModel.selectJob(jobItem.id)
                                            onNavigateToChat(jobItem.id)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Avatar: foto del cliente si está disponible; si no, iniciales.
                                        val clientPhotoUrl = jobItem.clientId?.let { clientPhotoUrls[it] }
                                        val clientPhotoModel = remember(clientPhotoUrl) {
                                            com.galibu.core.ui.utils.ImageUtils.getCoilModel(clientPhotoUrl)
                                        }
                                        if (clientPhotoUrl != null) {
                                            ZoomableImageUrl(
                                                url = clientPhotoUrl,
                                                contentDescription = jobItem.clientName ?: "Cliente",
                                                modifier = Modifier
                                                    .size(50.dp)
                                                    .clip(CircleShape),
                                                viewerStyle = ImageViewerStyle.PROFILE
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(50.dp)
                                                    .clip(CircleShape)
                                                    .background(proPrimary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = initials,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            val itemUnread = unreadCounts[jobItem.id] ?: 0
                                            val itemLastMsg = remember(allMessages, jobItem.id) {
                                                allMessages.filter { it.jobId == jobItem.id }.maxByOrNull { it.timestamp }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = jobItem.clientName ?: "Cliente",
                                                    color = proTextMain,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (itemUnread > 0) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(20.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(0xFFE53935)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = if (itemUnread > 9) "9+" else "$itemUnread",
                                                            color = Color.White,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                } else {
                                                    Text(
                                                        text = "Activo",
                                                        color = proGreenStyle,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            ChatRequestMetaRow(
                                                category = jobItem.category,
                                                isDirect = jobItem.isDirectChat() ||
                                                    (jobItem.source ?: "PUBLISH") == "DIRECTORY"
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = itemLastMsg?.text?.takeIf { it.isNotBlank() } ?: jobItem.title,
                                                color = if (itemUnread > 0) proTextMain else proTextSec,
                                                fontSize = 13.sp,
                                                fontWeight = if (itemUnread > 0) FontWeight.SemiBold else FontWeight.Normal,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
    }
}
            }
        }
    }
}

                }

                "Historial" -> {
                    // --- HISTORIAL VIEW: calificaciones recibidas ---
                    val totalRatings = historyRatings.size
                    val avgRating = if (historyRatings.isNotEmpty()) historyRatings.map { it.stars }.average() else 0.0
                    val last20Ratings = historyRatings.take(20)
                    val dateFmt = remember { java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale("es", "CO")) }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Historial",
                            color = proTextMain,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (historyLoading) {
                            Text(
                                text = "Cargando calificaciones...",
                                color = proTextSec,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = proPrimary)
                            }
                            return@Column
                        }
                        if (historyRatings.isEmpty()) {
                            // Vacío: mismo estilo que Mensajes sin conversaciones,
                            // con ícono de historial y sin contadores ni resumen.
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
                                        .background(proPrimary.copy(alpha = 0.05f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = null,
                                        tint = proPrimary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    "Aún no tienes calificaciones",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = proTextMain,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Tus calificaciones aparecerán aquí.",
                                    color = proTextSec,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            return@Column
                        }
                        Text(
                            text = "$totalRatings calificaciones recibidas",
                            color = proTextSec,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = proCardBg),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Promedio", fontSize = 12.sp, color = proTextSec, fontWeight = FontWeight.Medium)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(String.format(Locale.US, "%.1f", avgRating), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = proTextMain)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row {
                                        (1..5).forEach { i ->
                                            Icon(Icons.Default.Star, contentDescription = null, tint = if (i <= avgRating.toInt()) Color(0xFFF59E0B) else PolishBorder, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = proCardBg),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Calificaciones", fontSize = 12.sp, color = proTextSec, fontWeight = FontWeight.Medium)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("$totalRatings", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = proTextMain)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("comentarios", fontSize = 12.sp, color = proTextSec)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "ÚLTIMAS CALIFICACIONES",
                            color = proTextSec,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                            last20Ratings.forEach { rating ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = proCardBg),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            (1..5).forEach { i ->
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = if (i <= rating.stars) Color(0xFFF59E0B) else PolishBorder,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = dateFmt.format(java.util.Date(rating.createdAt.normalizedEpochMs())),
                                                fontSize = 11.sp,
                                                color = proTextSec
                                            )
                                        }
                                        if (!rating.comment.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = rating.comment ?: "",
                                                fontSize = 13.sp,
                                                color = proTextMain
                                            )
                                        }
                                    }
                                }
                            }
                            if (historyRatings.size > 20) {
                                Text(
                                    text = "Mostrando las 20 más recientes de $totalRatings",
                                    fontSize = 12.sp,
                                    color = proTextSec,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                    }
                }

                "Perfil" -> {
                    ProfileScreen(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize(),
                        onNavigateToNotifications = { showNotificationsDialog = true },
                        forceEdit = requireCompletion && !bypassProfileCompletion,
                        onSubScreenOpen = { hideBottomBar = it },
                        onSwitchRole = onSwitchRole
                    )
                }
            }
        }

        // --- FIXED PREMIUM NAVIGATION BAR (Bottom Menu requested by user) ---
        // Oculto en subformularios de Perfil (tienen su flecha de atrás).
        if (selectedTab != "Perfil" || !hideBottomBar) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .border(2.dp, PolishBorder, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 80.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ícono relleno cuando la pestaña está seleccionada y de contorno cuando no
                // (convención actual de Material 3). Pair = (seleccionado, no seleccionado).
                listOf(
                    Triple("Inicio", Icons.Default.Home to Icons.Outlined.Home, "Inicio"),
                    Triple("Mi Plan", Icons.Default.Star to Icons.Outlined.Star, "Mi Plan"),
                    Triple("Mensajes", Icons.Default.ChatBubble to Icons.Outlined.ChatBubble, "Mensajes"),
                    Triple("Historial", Icons.Default.History to Icons.Outlined.History, "Historial"),
                    Triple("Perfil", Icons.Default.Person to Icons.Outlined.Person, "Perfil")
                ).forEach { (label, iconPair, value) ->
                    val isSelected = selectedTab == value
                    val icon = if (isSelected) iconPair.first else iconPair.second
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { if (!requireCompletion) selectedTab = value }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Tiny top blue line for selected tab (Matching Image 1)
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(proPrimary)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(3.dp))
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Icono homologado con cliente + contador legible dentro del tab.
                        Box(
                            modifier = Modifier.size(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) proPrimary else proTextSec,
                                modifier = Modifier.size(24.dp)
                            )
                            // Red count indicator with real unread messages inside Mensajes
                            if (label == "Mensajes" && unreadChatCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE53935))
                                        .border(1.dp, Color.White, CircleShape)
                                        .align(Alignment.TopEnd),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (unreadChatCount > 9) "9+" else "$unreadChatCount",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = label,
                            color = if (isSelected) proPrimary else proTextSec,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        }



    // Hoja inferior para activar o renovar Bues Pro.
    if (showPlanSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPlanSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = proCardBg,
            dragHandle = { BottomSheetDefaults.DragHandle(color = proBorder) }
        ) {
            val sub by viewModel.subscription.collectAsState()
            val planActive = sub?.active == true
            val monthly = sub?.monthlyPrice ?: 29900.0
            val yearly = sub?.yearlyPrice ?: 299000.0
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
                    .navigationBarsPadding()
                    .imePadding()
                    .testTag("plan_bottom_sheet")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(proPrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = proPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bues Pro",
                            fontWeight = FontWeight.Bold,
                            color = proTextMain,
                            fontSize = 20.sp
                        )
                        Text(
                            text = if (planActive) "Tu plan está activo" else "Suscripción del profesional",
                            color = proTextSec,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = { showPlanSheet = false }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = proTextSec
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Tus primeros 3 servicios son gratis. Después, activa Bues Pro para seguir " +
                        "tomando trabajos. El cliente nunca paga por usar la app.",
                    color = proTextSec,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Elige tu plan",
                    color = proTextMain,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                PlanOptionCard(
                    title = "Mensual",
                    price = "$${com.galibu.core.ui.utils.PriceUtils.formatThousands(monthly.toLong().toString())} COP",
                    detail = "Renueva cada mes",
                    selected = selectedPlan == "MONTHLY",
                    onClick = { selectedPlan = "MONTHLY" }
                )
                Spacer(modifier = Modifier.height(10.dp))
                PlanOptionCard(
                    title = "Anual",
                    price = "$${com.galibu.core.ui.utils.PriceUtils.formatThousands(yearly.toLong().toString())} COP",
                    detail = "Ahorra 2 meses",
                    selected = selectedPlan == "YEARLY",
                    onClick = { selectedPlan = "YEARLY" }
                )

                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = {
                        showPlanSheet = false
                        viewModel.startPlanCheckout(selectedPlan)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = proPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("dialog_plan_confirm")
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (planActive) "Renovar con Bold" else "Activar con Bold",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 15.sp
                    )
                }
                Text(
                    text = "El pago se procesa en la pasarela segura de Bold (tarjeta, PSE, Nequi o Botón Bancolombia).",
                    color = proTextSec,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
                TextButton(
                    onClick = { showPlanSheet = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Volver", color = proTextSec)
                }
            }
        }
    }

    // Checkout de Bold (suscripción Bues Pro).
    boldCheckout?.let { checkout ->
        BoldCheckoutDialog(
            url = checkout.checkoutUrl,
            onClose = { viewModel.closeBoldCheckout() },
            onPaymentReturn = { viewModel.confirmBoldPayment() }
        )
    }

    // Calificación del cliente: hoja homologada en todas las pantallas.
    if (selectedJobForRating != null) {
        val ratingJob = selectedJobForRating!!
        val clientName = ratingJob.clientName
        GalibuRatingSheet(
            title = "Calificar al cliente",
            targetRole = "cliente",
            targetName = clientName,
            onDismissRequest = { selectedJobForRating = null },
            onSubmit = { rating, comment ->
                viewModel.submitRating(
                    jobId = ratingJob.id,
                    rating = rating.toFloat(),
                    review = comment,
                    isClientRating = false,
                    onSuccess = {
                        viewModel.showSnackbar("Calificaste a $clientName con $rating estrellas. ¡Gracias!")
                    }
                )
                selectedJobForProfileDetails = selectedJobForProfileDetails?.copy(
                    proRatingOfClient = rating.toFloat(),
                    proReviewOfClient = comment
                )
                returnToInicioAfterRating()
            }
        )
    }

    if (showDeleteDialog) {
        GalibuAlertDialog(
            title = "¿Eliminar tu Cuenta de Bues App?",
            message = "Tu cuenta se desactivará durante 30 días. Si vuelves a iniciar sesión con tu correo y contraseña dentro de ese plazo, se reactivará y conservarás tu historial, calificaciones y saldo. Si no lo haces, eliminaremos tus datos personales y fotos; el historial de servicios compartido se conservará de forma anónima para la otra persona. ¿Deseas continuar?",
            type = GalibuAlertType.ERROR,
            confirmText = "Eliminar",
            dismissText = "Cancelar",
            confirmColor = Color(0xFFEF4444),
            onConfirm = {
                viewModel.deleteAccount()
                showDeleteDialog = false
            },
            onDismissRequest = { showDeleteDialog = false }
        )
    }

    // Diálogo de código de verificación para iniciar el servicio.
    if (showStartServiceCodeDialog && selectedJobForProfileDetails != null) {
        val jobDetail = selectedJobForProfileDetails!!
        val codeError by viewModel.startServiceError.collectAsState()
        ModalBottomSheet(
            onDismissRequest = {
                showStartServiceCodeDialog = false
                startServiceVerificationCode = ""
                viewModel.clearStartServiceError()
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Text(
                    text = "Iniciar servicio",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = proTextMain
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Ingresa el código de verificación de 6 dígitos que el cliente te compartió.",
                    fontSize = 13.sp,
                    color = proTextSec
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = startServiceVerificationCode,
                    onValueChange = { value ->
                        if (value.length <= 6 && value.all { c -> c.isDigit() }) {
                            startServiceVerificationCode = value
                            if (codeError != null) viewModel.clearStartServiceError()
                        }
                    },
                    placeholder = { Text("000000", color = proTextSec) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = codeError != null,
                    supportingText = {
                        if (codeError != null) {
                            Text(text = codeError!!, color = ErrorRed, fontSize = 12.sp)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (startServiceVerificationCode.length == 6) {
                            viewModel.startService(jobDetail.id, startServiceVerificationCode) {
                                showStartServiceCodeDialog = false
                                startServiceVerificationCode = ""
                                viewModel.clearStartServiceError()
                            }
                        }
                    },
                    enabled = startServiceVerificationCode.length == 6,
                    colors = ButtonDefaults.buttonColors(containerColor = proPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Iniciar", color = Color.White)
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        showStartServiceCodeDialog = false
                        startServiceVerificationCode = ""
                        viewModel.clearStartServiceError()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Cancelar", color = proTextSec) }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }


    if (selectedClientProfile != null) {
        val client = selectedClientProfile!!
        // Chat dentro del detalle: barra minimizada + hoja expandible (no pantalla aparte).
        val detailChatJob = selectedJobForProfileDetails
        var detailChatExpanded by remember(detailChatJob?.id) { mutableStateOf(false) }
        LaunchedEffect(detailChatJob?.id) {
            val chatId = detailChatJob?.id ?: return@LaunchedEffect
            if ((unreadCounts[chatId] ?: 0) > 0) {
                viewModel.selectJob(chatId)
                detailChatExpanded = true
            }
        }
        BackHandler(enabled = detailChatExpanded) { detailChatExpanded = false }
        BackHandler(enabled = !detailChatExpanded) {
            selectedClientIdForProfile = null
            selectedJobForProfileDetails = null
        }
        fun openDetailChat() {
            val chatJob = detailChatJob ?: return
            val realJob = allJobs.find { it.id == chatJob.id }
            val assigned = realJob?.professionalId == currentUser?.id
            val isChild = !(realJob?.parentJobId ?: chatJob.parentJobId).isNullOrBlank()
            val isDirect = realJob?.isDirectChat() ?: chatJob.id.startsWith("chat_")
            if (!assigned && !isChild && !isDirect) {
                viewModel.prepareContactDraft(chatJob.id)
            }
            viewModel.selectJob(chatJob.id)
            detailChatExpanded = true
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(proBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { selectedClientIdForProfile = null },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = proTextMain,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Solicitud de servicio",
                            color = proTextMain,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = selectedJobForProfileDetails?.category ?: "",
                            color = proTextSec,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        UserPresenceBadge(
                            userId = selectedJobForProfileDetails?.clientId,
                            viewModel = viewModel,
                            testTag = "service_request_user_presence"
                        )
                    }
                }

                // Scrollable content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    // Client Card (tap para ver calificaciones y reseñas reales)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showClientRatingsHistory = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val initials = client.name.trim().split(" ").take(2).map { it.take(1) }.joinToString("").uppercase()
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .border(3.dp, PolishBlue, CircleShape)
                                    .background(PolishIce),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!client.profilePhotoUrl.isNullOrEmpty()) {
                                    ZoomableImageUrl(
                                        url = client.profilePhotoUrl,
                                        contentDescription = "Foto de perfil",
                                        modifier = Modifier.fillMaxSize(),
                                        viewerStyle = ImageViewerStyle.PROFILE
                                    )
                                } else {
                                    Text(
                                        text = initials.ifEmpty { "U" },
                                        color = Color.White,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF22C55E))
                                        .border(2.dp, Color.White, CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = client.name,
                                    color = proTextMain,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val ratingsAvg = if (clientRatings.isNotEmpty()) {
                                    clientRatings.map { it.stars }.average().toFloat()
                                } else {
                                    client.rating
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = proOrangeStyle,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = String.format(java.util.Locale.US, "%.1f", ratingsAvg),
                                        color = proTextMain,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (clientRatings.isNotEmpty()) " · ${clientRatings.size} reseñas" else " · Sin reseñas",
                                        color = proTextSec,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Place,
                                        contentDescription = null,
                                        tint = proTextSec,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    val muni = client.municipality?.takeIf { it.isNotBlank() } ?: "Rionegro"
                                    val dept = client.department?.takeIf { it.isNotBlank() } ?: "Antioquia"
                                    Text(
                                        text = if (muni.equals(dept, ignoreCase = true)) muni else "$muni, $dept",
                                        color = proTextSec,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = proTextSec,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Service Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F7FF)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            val jobDetail = selectedJobForProfileDetails
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = jobDetail?.category ?: "Servicio",
                                    color = proTextMain,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = jobDetail?.description?.takeIf { it.isNotBlank() }
                                        ?: jobDetail?.title?.takeIf { it.isNotBlank() }
                                        ?: jobDetail?.category ?: "",
                                    color = proTextSec,
                                    fontSize = 14.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = null,
                                        tint = proTextSec,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = jobDetail?.let { formatTimeAgo(it.createdAt) } ?: "",
                                        color = proTextSec,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = proTextSec,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = jobDetail?.address?.takeIf { it.isNotBlank() } ?: "Sin dirección",
                                        color = proTextSec,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))



                    // Fotos adjuntas por el cliente (opcionales).
                    val jobPhotos = selectedJobForProfileDetails?.photos
                        ?.split("|")
                        ?.map { it.trim() }
                        ?.filter { it.isNotBlank() }
                        ?: emptyList()
                    if (jobPhotos.isNotEmpty()) {
                        Text(
                            text = "Fotos de la solicitud",
                            color = proTextMain,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // El carrusel ya permite ampliar cada foto con un tap.
                        PhotoCarousel(
                            photos = jobPhotos,
                            contentDescription = "Foto de la solicitud"
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Precio de mi oferta + Contactar (homologado sheet cliente)
                    selectedJobForProfileDetails?.let { detailPrice ->
                        val livePriceJob = allJobs.find { it.id == detailPrice.id }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val detailOffered = (livePriceJob?.suggestedPrice ?: detailPrice.suggestedPrice)?.takeIf { it > 0 }
                                    ?: (livePriceJob?.counterOfferAmount ?: detailPrice.counterOfferAmount)?.takeIf { it > 0 }
                                    ?: (livePriceJob?.budgetMin ?: detailPrice.budgetMin).takeIf { it > 0 }
                                detailOffered?.let { offered ->
                                    Text(
                                        text = "$ ${com.galibu.core.ui.utils.PriceUtils.formatThousands(offered.toLong().toString())} COP",
                                        color = proTextMain,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Precio ofertado por el cliente",
                                        color = proTextSec,
                                        fontSize = 13.sp
                                    )
                                } ?: Text(
                                    text = "Precio a convenir",
                                    color = proTextSec,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Offer Card
                    selectedJobForProfileDetails?.let { detail ->
                        val realJob = allJobs.find { it.id == detail.id }
                        val assignedToMe = realJob?.professionalId == currentUser?.id
                        // Usar el estado más reciente: el job en Room se actualiza al
                        // iniciar/finalizar el servicio y este detalle es una copia.
                        // Si Room aún no refrescó, la copia (detail) puede estar más
                        // adelantada (p. ej. recién finalicé), así que se prefiere
                        // el estado terminal cuando alguna de las dos fuentes lo tiene.
                        val terminalStatuses = setOf("COMPLETED", "COMPLETADO", "CANCELLED", "CANCELADO")
                        val detailStatus = when {
                            realJob?.status in terminalStatuses -> realJob!!.status
                            detail.status in terminalStatuses -> detail.status
                            else -> realJob?.status ?: detail.status
                        }
                        // Igual con los campos de negociación: la copia se queda vieja
                        // cuando el cliente responde o cuando yo contraoferto.
                        val isApplication = !(realJob?.parentJobId ?: detail.parentJobId).isNullOrBlank()
                        if (detailStatus == "NEGOTIATING" && assignedToMe && isApplication) {
                            // Postulación enviada: el cliente aún no la elige.
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Postulación enviada",
                                        color = Color(0xFFB45309),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Acuerda el precio y los detalles por el chat. El cliente elegirá al profesional y podrás iniciar el servicio cuando te acepte.",
                                        color = proTextSec,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        } else if ((detailStatus == "ACCEPTED" || detailStatus == "NEGOTIATING") && assignedToMe) {
                            // Negociación acordada: el profesional puede iniciar el servicio.
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE9F7EF)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = if (detailStatus == "NEGOTIATING") "Servicio en negociación" else "Servicio aceptado",
                                        color = proGreenStyle,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (detailStatus == "NEGOTIATING") "Acordaron el precio por el chat. Inicia el servicio cuando llegues." else "El cliente aceptó tu oferta. Inicia el servicio cuando llegues.",
                                        color = proTextSec,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    if (!(detailStatus == "NEGOTIATING" && !isApplication)) {
                                        Button(
                                            onClick = {
                                                startServiceVerificationCode = ""
                                                showStartServiceCodeDialog = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = proPrimary),
                                            shape = RoundedCornerShape(14.dp),
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Iniciar servicio",
                                                color = Color.White,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (detailStatus == "IN_PROGRESS" && assignedToMe) {
                            // En progreso: solo queda finalizar.
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE9F7EF)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Servicio en progreso",
                                        color = proGreenStyle,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Finaliza el servicio cuando termines el trabajo.",
                                        color = proTextSec,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = {
                                            showProFinalizeConfirm = true
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                        shape = RoundedCornerShape(14.dp),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Finalizar servicio",
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        } else if (detailStatus == "COMPLETED" || detailStatus == "CANCELLED") {
                            // Servicio cerrado: sin botones.
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE9F7EF)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = if (detailStatus == "COMPLETED") "Servicio finalizado" else "Servicio cancelado",
                                        color = proGreenStyle,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Gracias por usar Bues App.",
                                        color = proTextSec,
                                        fontSize = 12.sp
                                    )
                                    if (detailStatus == "COMPLETED" && detail.proRatingOfClient == null) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                allJobs.find { it.id == detail.id }?.let { real ->
                                                    selectedJobForRating = real
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = proPrimary),
                                            shape = RoundedCornerShape(14.dp),
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Calificar al cliente",
                                                color = Color.White,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                        // Sin ofertas: el precio y los detalles se acuerdan por el chat.
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE9F7EF)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFD9F0DF)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Chat,
                                            contentDescription = null,
                                            tint = proGreenStyle,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (assignedToMe) "Acuerda el precio por el chat" else "Solicitud disponible",
                                            color = proGreenStyle,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (assignedToMe) {
                                                "El precio y los detalles del servicio se definen en la conversación con el cliente."
                                            } else {
                                                "Conversa con el cliente y acuerda el precio por el chat. Tu solicitud se envía al escribir el primer mensaje."
                                            },
                                            color = proTextSec,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Spacer(modifier = Modifier.height(if (detailChatJob != null) 96.dp else 24.dp))
                }
            }

            // Barra minimizada del chat: siempre visible en el detalle.
            val miniJob = detailChatJob
            if (miniJob != null && !detailChatExpanded) {
                val miniUnread = unreadCounts[miniJob.id] ?: 0
                val lastMsg = remember(allMessages, miniJob.id) {
                    allMessages.filter { it.jobId == miniJob.id }.maxByOrNull { it.timestamp }
                }
                val preview = when {
                    lastMsg == null -> "Toca para abrir la conversación"
                    lastMsg.type == "image" -> "Foto"
                    else -> lastMsg.text
                }
                val peerName = client.name.takeIf { it.isNotBlank() } ?: "el cliente"
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(Radius.Xl),
                    color = proPrimary,
                    shadowElevation = 14.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openDetailChat() }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = peerName.trim().take(2).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Chat con $peerName",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = preview,
                                color = Color.White.copy(alpha = 0.85f),
                                fontWeight = if (miniUnread > 0) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (miniUnread > 0) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(ErrorRed)
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (miniUnread > 9) "9+" else "$miniUnread",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Abrir chat", tint = proPrimary, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }

            // Hoja de chat maximizada dentro del detalle (no es pantalla aparte).
            val sheetJob = detailChatJob
            AnimatedVisibility(
                visible = detailChatExpanded && sheetJob != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                if (sheetJob != null) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.32f))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { detailChatExpanded = false }
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .fillMaxHeight(0.9f),
                            shape = RoundedCornerShape(topStart = Radius.Xxl, topEnd = Radius.Xxl),
                            color = Color.White,
                            shadowElevation = 16.dp
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp, bottom = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(42.dp)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(PolishBorder)
                                    )
                                }
                                ChatAndPaymentsScreen(
                                    viewModel = viewModel,
                                    onBack = { detailChatExpanded = false },
                                    onRated = {
                                        detailChatExpanded = false
                                        returnToInicioAfterRating()
                                    },
                                    isDirectConsult = allJobs.find { it.id == sheetJob.id }?.isDirectChat() ?: sheetJob.id.startsWith("chat_"),
                                    embedded = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
}
}
    // Finalizar servicio: confirmación explícita. Solo este botón cierra el
    // trabajo; abrir o cerrar la hoja de calificación después no cambia el estado.
    if (showProFinalizeConfirm && selectedJobForProfileDetails != null) {
        val jobToFinish = selectedJobForProfileDetails!!
        GalibuAlertDialog(
            title = "Finalizar servicio",
            message = "¿Confirmas que terminaste el servicio de ${jobToFinish.title.ifBlank { "labor técnica" }}? " +
                "El trabajo quedará como finalizado y podrás calificar al cliente (opcional).",
            type = GalibuAlertType.WARNING,
            confirmText = "Finalizar servicio",
            dismissText = "Cancelar",
            confirmColor = Color(0xFFEF4444),
            onConfirm = {
                showProFinalizeConfirm = false
                val jobId = jobToFinish.id
                viewModel.finishService(jobId, null, null) {
                    scope.launch {
                        val snap = try {
                            viewModel.repository.getJobSnapshot(jobId)
                        } catch (e: Exception) {
                            null
                        }
                        selectedJobForProfileDetails = selectedJobForProfileDetails?.copy(
                            status = snap?.status ?: "COMPLETED",
                            proRatingOfClient = snap?.proRatingOfClient
                                ?: selectedJobForProfileDetails?.proRatingOfClient,
                            clientRatingOfPro = snap?.clientRatingOfPro
                                ?: selectedJobForProfileDetails?.clientRatingOfPro
                        )
                        showProRatingSheet = true
                    }
                }
            },
            onDismissRequest = { showProFinalizeConfirm = false }
        )
    }

    // Calificación del profesional al cliente: se ofrece después de finalizar.
    // La calificación es opcional; cerrar la hoja sin calificar no cambia el estado.
    if (showProRatingSheet && selectedJobForProfileDetails != null) {
        val ratingJob = selectedJobForProfileDetails!!
        GalibuRatingSheet(
            title = "Calificar al cliente",
            targetRole = "cliente",
            targetName = ratingJob.clientName,
            onDismissRequest = { showProRatingSheet = false },
            onSubmit = { rating, comment ->
                viewModel.submitRating(
                    jobId = ratingJob.id,
                    rating = rating.toFloat(),
                    review = comment,
                    isClientRating = false,
                    onSuccess = {
                        viewModel.showSnackbar("Calificaste a ${ratingJob.clientName.ifBlank { "el cliente" }} con $rating estrellas. ¡Gracias!")
                    }
                )
                returnToInicioAfterRating()
            }
        )
    }

    // Historial de calificaciones y reseñas del cliente (vuelve al detalle al cerrar).
    if (showClientRatingsHistory) {
        ModalBottomSheet(
            onDismissRequest = { showClientRatingsHistory = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = "Calificaciones y reseñas",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = proTextMain
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = selectedClientProfile?.name?.takeIf { it.isNotBlank() } ?: "Cliente",
                    color = proTextSec,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                if (clientRatings.isEmpty()) {
                    Text(
                        text = "Aún no tiene reseñas.",
                        color = proTextSec,
                        fontSize = 14.sp
                    )
                } else {
                    clientRatings.forEach { rating ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = PolishBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row {
                                    (1..5).forEach { i ->
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = if (i <= rating.stars) proOrangeStyle else PolishBorder,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                if (!rating.comment.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "\"${rating.comment}\"",
                                        fontSize = 13.sp,
                                        color = proTextSec,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
    // Pantalla completa de notificaciones (igual que el cliente).
    if (showNotificationsDialog) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            NotificationsAndHistoryScreen(
                viewModel = viewModel,
                onBack = { showNotificationsDialog = false },
                onOpenJob = { jobId ->
                    showNotificationsDialog = false
                    viewModel.markJobNotificationsAsRead(jobId)
                    val displayJob = (combinedJobs + directMappedJobs).find { it.id == jobId }
                    if (displayJob != null) {
                        selectedJobForProfileDetails = displayJob
                        selectedClientIdForProfile = displayJob.clientId
                    } else {
                        viewModel.showSnackbar("Esta solicitud ya no está disponible.")
                    }
                },
                emptyMessage = "Aquí se grabarán tus alertas push de ofertas, inicios, finalizaciones y pagos en tiempo real."
            )
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobRequestItem(
    job: ProDisplayJob,
    onClientClick: (String) -> Unit,
    onSendRequest: (String) -> Unit = {},
    onOpenChat: (String) -> Unit = {},
    clientPhotoUrl: String? = null,
    unreadCount: Int = 0,
    presenceContent: (@Composable () -> Unit)? = null
) {
    val finalPriceVal = if (job.isDirectHire) {
        job.counterOfferAmount ?: job.budgetMin
    } else {
        job.budgetMin
    }

    val normalized = job.status.uppercase()
    // Servicio cerrado pero el profesional aún no ha calificado al cliente:
    // igual que en la app cliente, el estado visible es "Por calificar".
    val pendingMyRating = normalized in listOf(
        "COMPLETED", "COMPLETADO", "PENDING_RATING", "PENDIENTE_CALIFICACION"
    ) && job.proRatingOfClient == null
    val statusColor = if (pendingMyRating) Color(0xFFD97706) else getStatusColor(job.status)
    val statusText = if (pendingMyRating) "Por calificar" else getStatusText(job.status)
    val cardPrice = job.suggestedPrice?.takeIf { it > 0 }
        ?: if (job.isDirectHire || (job.source ?: "PUBLISH") == "DIRECTORY") finalPriceVal.takeIf { it > 0 } else null

    val isOpenAvailable = normalized == "OPEN"
    val isAssignedToMe = normalized in listOf(
        "NEGOTIATING", "NEGOCIANDO", "ACCEPTED", "ACEPTADO", "IN_PROGRESS", "EN_PROGRESO"
    )

    Column {
        RequestSummaryCard(
            timeAgo = formatTimeAgo(job.createdAt),
            category = job.category,
            statusLabel = statusText,
            statusBackground = statusColor,
            statusContentColor = Color.White,
            isDirect = (job.source ?: "PUBLISH") == "DIRECTORY",
            title = job.title.ifEmpty { "Servicio de ${job.category}" },
            description = job.description,
            priceText = cardPrice?.let { "$ ${com.galibu.core.ui.utils.PriceUtils.formatThousands(it.toLong().toString())} COP" }
                ?: "Precio a convenir",
            address = job.address.ifEmpty { "Sin dirección" },
            onClick = { onClientClick(job.clientId) },
            photoContent = {
                Box {
                    if (clientPhotoUrl != null) {
                        ZoomableImageUrl(
                            url = clientPhotoUrl,
                            contentDescription = "Cliente",
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(2.dp, PolishBlue, CircleShape),
                            viewerStyle = ImageViewerStyle.PROFILE
                        )
                    }
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(ErrorRed)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (unreadCount > 9) "9+" else "$unreadCount",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            infoContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (job.clientRating.isNotBlank()) {
                        Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = proOrangeStyle, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = job.clientRating, color = proTextMain, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "•", color = proTextSec, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = job.clientName,
                        color = proTextSec,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (presenceContent != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    presenceContent()
                }
            }
        )
    }
}

@Composable
fun ProRadarScanner(
    isAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isAvailable) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
            shape = RoundedCornerShape(16.dp),
            modifier = modifier
                .height(180.dp)
                .border(1.dp, proBorder, RoundedCornerShape(16.dp))
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(PolishBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = "Radar inactivo",
                            tint = proTextSec,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Radar en Pausa",
                        color = proTextMain,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Ponte 'On' para recibir alertas activas",
                        color = proTextSec,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        return
    }

    val infiniteTransition = rememberInfiniteTransition(label = "RadarSweep")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = proCardBg),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .height(180.dp)
            .border(1.dp, proPrimary.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(proGreenStyle)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "RADAR ACTIVO",
                        color = proGreenStyle,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
                Text(
                    text = "Buscando...",
                    color = proTextSec,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val centerOffset = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = Math.min(size.width, size.height) / 2.1f

                    drawCircle(
                        color = proPrimary.copy(alpha = 0.04f),
                        radius = maxRadius,
                        center = centerOffset
                    )
                    drawCircle(
                        color = proPrimary.copy(alpha = 0.1f),
                        radius = maxRadius,
                        center = centerOffset,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = proPrimary.copy(alpha = 0.15f),
                        radius = maxRadius * 0.66f,
                        center = centerOffset,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = proPrimary.copy(alpha = 0.2f),
                        radius = maxRadius * 0.33f,
                        center = centerOffset,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                    )

                    drawLine(
                        color = proBorder,
                        start = Offset(centerOffset.x - maxRadius, centerOffset.y),
                        end = Offset(centerOffset.x + maxRadius, centerOffset.y),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = proBorder,
                        start = Offset(centerOffset.x, centerOffset.y - maxRadius),
                        end = Offset(centerOffset.x, centerOffset.y + maxRadius),
                        strokeWidth = 1.dp.toPx()
                    )

                    val sweepRad = Math.toRadians(sweepAngle.toDouble())
                    val sweepTarget = Offset(
                        (centerOffset.x + maxRadius * Math.cos(sweepRad)).toFloat(),
                        (centerOffset.y + maxRadius * Math.sin(sweepRad)).toFloat()
                    )
                    drawLine(
                        color = proPrimary.copy(alpha = 0.8f),
                        start = centerOffset,
                        end = sweepTarget,
                        strokeWidth = 2.dp.toPx()
                    )
                    
                    drawCircle(
                        color = proPrimary.copy(alpha = 0.3f * (1f - pulseScale)),
                        radius = 16.dp.toPx() * pulseScale,
                        center = centerOffset
                    )
                    drawCircle(
                        color = proPrimary,
                        radius = 4.dp.toPx(),
                        center = centerOffset
                    )

                    // Target 1: chapinero
                    val target1 = Offset(centerOffset.x + maxRadius * 0.5f, centerOffset.y - maxRadius * 0.4f)
                    drawCircle(
                        color = proGreenStyle.copy(alpha = 0.4f + 0.6f * pulseScale),
                        radius = 5.dp.toPx() * (0.8f + 0.4f * pulseScale),
                        center = target1
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.dp.toPx(),
                        center = target1
                    )

                    // Target 2: usaquen
                    val target2 = Offset(centerOffset.x - maxRadius * 0.6f, centerOffset.y + maxRadius * 0.3f)
                    drawCircle(
                        color = proPrimary.copy(alpha = 0.5f + 0.5f * (1.0f - pulseScale)),
                        radius = 4.dp.toPx() * (1.2f - 0.2f * pulseScale),
                        center = target2
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.dp.toPx(),
                        center = target2
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.9f))
                        .border(0.5.dp, proPrimary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "GPS Sincronizado",
                        color = proTextSec,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AcceptedServiceYellowBanner(
    job: com.galibu.core.data.model.JobRequest
) {
    val agreedPrice = job.finalPrice ?: job.budgetMin
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, PolishBorder), // light slate/gray border
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // El cliente todavía no ha calificado: mismo estado que ve en su app.
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFFBEB))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Por calificar",
                        color = Color(0xFFD97706),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Price display: agreed price
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Precio acordado",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                    Text(
                        text = "$${com.galibu.core.ui.utils.PriceUtils.formatThousands(agreedPrice.toLong().toString())}",
                        color = PolishBlue,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Real job data
            Text(
                text = job.title.ifEmpty { job.category },
                color = PolishDark,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${job.category} · ${formatTimeAgo(job.createdAt)}",
                color = PolishGrayText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Ya califiqué al finalizar: sin botón, solo espera de la calificación del cliente.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEFF6FF))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = Color(0xFF2563EB),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Esperando calificación de ${job.clientName}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2563EB)
                    )
                }
            }
        }
    }
}

@Composable
fun RespondidasSection(
    respondedJobs: List<Pair<String, String>> // list of (Title, Status: "Aceptado", "Rechazado")
) {
    if (respondedJobs.isNotEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "RESPONDIDAS",
                color = Color(0xFF94A3B8), // slate/gray supporting text secondary
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    respondedJobs.forEachIndexed { index, (title, status) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                // Status colored dot
                                val dotColor = when (status) {
                                    "Aceptado" -> Color(0xFF22C55E) // Green dot
                                    else -> Color(0xFF94A3B8) // Gray dot
                                }
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = title,
                                    color = Color(0xFF475569), // Slate dark text
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            
                            // Trailing text and icon
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                when (status) {
                                    "Aceptado" -> {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF94A3B8),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Aceptado",
                                            color = Color(0xFF475569),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    "Rechazado" -> {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = null,
                                            tint = Color(0xFF94A3B8),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Rechazado",
                                            color = Color(0xFF94A3B8),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    else -> {
                                        // Custom formatted status
                                        Text(
                                            text = status,
                                            color = Color(0xFFEA580C),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        
                        if (index < respondedJobs.size - 1) {
                            HorizontalDivider(
                                color = Color(0xFFF1F5F9),
                                thickness = 1.dp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Fila de información del plan (etiqueta + valor). */
@Composable
private fun PlanInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(proCardBg)
            .border(1.dp, proBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = proTextSec,
            fontSize = 13.sp
        )
        Text(
            text = value,
            color = proTextMain,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Tarjeta seleccionable de plan (mensual/anual). */
@Composable
private fun PlanOptionCard(
    title: String,
    price: String,
    detail: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) proPrimary.copy(alpha = 0.08f) else proCardBg)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) proPrimary else proBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = proPrimary)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = proTextMain,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = detail,
                color = proTextSec,
                fontSize = 11.sp
            )
        }
        Text(
            text = price,
            color = proPrimary,
            fontWeight = FontWeight.Black,
            fontSize = 15.sp
        )
    }
}



// Convierte un JobRequest en ProDisplayJob para poder restaurar el detalle
// cuando la solicitud ya no está en las listas del marketplace (por ejemplo,
// tras postularse). Solo se usan los campos que muestra el detalle.
private fun JobRequest.toDetailDisplayJob(currentUser: UserProfile?): ProDisplayJob {
    return ProDisplayJob(
        id = id,
        title = title,
        description = description,
        category = category,
        budgetMin = budgetMin,
        duration = 2,
        address = address,
        clientName = clientName,
        clientId = clientId,
        isDemo = false,
        isHighPriority = budgetMin >= 30000,
        timeAgo = formatTimeAgo(createdAt),
        distance = "",
        clientRating = "",
        status = status,
        createdAt = createdAt,
        suggestedPrice = suggestedPrice,
        proRatingOfClient = proRatingOfClient,
        clientRatingOfPro = clientRatingOfPro,
        proReviewOfClient = proReviewOfClient,
        clientReviewOfPro = clientReviewOfPro,
        municipality = municipality.orEmpty(),
        department = department.orEmpty(),
        source = source,
        photos = photos,
        parentJobId = parentJobId,
        proHourlyRate = proHourlyRate ?: currentUser?.hourlyRate,
        isDirectHire = (source ?: "") == "DIRECTORY"
    )
}
