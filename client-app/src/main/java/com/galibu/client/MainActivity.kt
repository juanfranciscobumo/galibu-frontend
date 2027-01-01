package com.galibu.client

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galibu.core.ui.screens.auth.AuthScreen
import com.galibu.core.data.model.hasCapability
import com.galibu.core.data.model.hasMissingForMode
import com.galibu.core.data.model.preferredMode
import com.galibu.core.ui.screens.ChatAndPaymentsScreen
import com.galibu.core.ui.screens.NotificationsAndHistoryScreen
import com.galibu.client.ui.screens.ClientDashboardScreen
import com.galibu.professional.ui.screens.ProfessionalDashboardScreen
import com.galibu.client.ui.viewmodels.ClientViewModel
import com.galibu.professional.ui.viewmodels.ProfessionalViewModel
import com.galibu.core.ui.theme.*
import com.galibu.core.ui.theme.DarkGrayBg
import com.galibu.core.ui.theme.GalibuTheme
import com.galibu.core.ui.theme.PolishBlue
import com.galibu.core.ui.components.GalibuLoadingOverlay
import com.galibu.core.ui.components.GalibuAlertDialog
import com.galibu.core.ui.components.GalibuAlertType
import com.galibu.core.data.remote.ApiConfig
import com.galibu.core.data.telemetry.AppTelemetry
import androidx.lifecycle.ViewModelProvider
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.painterResource

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: ClientViewModel

    /**
     * El ViewModel del modo profesional se crea solo cuando se necesita. Antes se
     * instanciaba siempre en onCreate, lo que duplicaba la restauración de sesión,
     * los coletores de notificaciones y las cargas de configuración al arrancar.
     */
    private val proViewModel: ProfessionalViewModel by lazy {
        ViewModelProvider(this)[ProfessionalViewModel::class.java]
    }
    private val pendingOpenJobId = androidx.compose.runtime.mutableStateOf<String?>(null)

    /**
     * El `jobId` llega como extra cuando la notificación la dibuja el sistema
     * (push en segundo plano) o como `open_job_id` en versiones anteriores.
     */
    private fun extractJobIdFromIntent(intent: android.content.Intent?): String? =
        intent?.getStringExtra("jobId") ?: intent?.getStringExtra("open_job_id")

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingOpenJobId.value = extractJobIdFromIntent(intent)
    }

    override fun onStart() {
        super.onStart()
        // Sondeo ligero de cambios solo con la app en primer plano. Las
        // pantallas visibles se refrescan al instante cuando cambia su dominio.
        com.galibu.core.data.AppGraph.startRealtimeSync(application)
        com.galibu.core.data.AppGraph.setAppForeground(true)
        // Presencia: conectado mientras la app está dentro/en primer plano.
        com.galibu.core.data.AppGraph.startPresence(application)
    }

    override fun onStop() {
        com.galibu.core.data.AppGraph.setAppForeground(false)
        com.galibu.core.data.AppGraph.stopRealtimeSync()
        com.galibu.core.data.AppGraph.stopPresence(application)
        AppTelemetry.flush()
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Capturas: se respeta el último valor del monitor (permitidas por defecto).
        com.galibu.core.ui.utils.ScreenshotPolicy.apply(
            this,
            com.galibu.core.ui.utils.ScreenshotPolicy.isAllowed(this)
        )
        enableEdgeToEdge()
        ApiConfig.baseUrl = BuildConfig.API_URL
        AppTelemetry.init("galibu", BuildConfig.VERSION_NAME)
        pendingOpenJobId.value = extractJobIdFromIntent(intent)

        viewModel = ViewModelProvider(this)[ClientViewModel::class.java]

        // El repositorio solo conoce un callback; la Activity decide cómo se
        // muestra la push del sistema. Se registra una vez por proceso.
        com.galibu.core.data.AppGraph.eventPushHandler = { notif ->
            // Las push de ofertas del flujo legado ya no existen; se ignoran.
        }

        setContent {
            GalibuTheme {
                val currentUser by viewModel.currentUser.collectAsState()
                val sessionReady by viewModel.sessionReady.collectAsState()
                val activeRole by viewModel.activeRole.collectAsState()
                val activeNotification by viewModel.activeBannerNotification.collectAsState()
                val clientIsGlobalLoading by viewModel.isGlobalLoading.collectAsState()
                val clientGlobalLoadingMessage by viewModel.globalLoadingMessage.collectAsState()
                // El modo profesional usa otra instancia de SharedViewModel: el
                // overlay debe escuchar la del rol activo o sus procesos quedan
                // sin indicador de carga (login, guardar perfil, iniciar servicio).
                val proIsGlobalLoading by proViewModel.isGlobalLoading.collectAsState()
                val proGlobalLoadingMessage by proViewModel.globalLoadingMessage.collectAsState()
                val isGlobalLoading = if (activeRole == "PROFESSIONAL") proIsGlobalLoading else clientIsGlobalLoading
                val globalLoadingMessage = if (activeRole == "PROFESSIONAL") proGlobalLoadingMessage else clientGlobalLoadingMessage
                val globalAlert by viewModel.globalAlert.collectAsState()
                val sessionEndedNotice by com.galibu.core.data.AppGraph.sessionEndedNotice.collectAsState()
                val snackbarHostState = remember { SnackbarHostState() }
                var pendingDetailJobId by remember { mutableStateOf<String?>(null) }
                // Señal para pedir al dashboard volver a Inicio (p. ej. tras calificar).
                var returnToInicioSignal by remember { mutableIntStateOf(0) }
                // Profesional cuyo detalle debe reabrirse al volver del chat.
                var pendingProfessionalId by rememberSaveable { mutableStateOf<String?>(null) }
                // El chat abierto desde el detalle del profesional es una consulta
                // directa: no muestra "Acordar precio" ni "Contratar profesional".
                var chatIsDirectConsult by rememberSaveable { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    viewModel.snackbarMessages.collect { msg ->
                        snackbarHostState.showSnackbar(msg)
                    }
                }

                // El modo profesional usa su propio ViewModel: sus snackbars se
                // muestran en este host raíz, que queda por encima del chat
                // superpuesto (antes se perdían detrás del overlay del chat).
                LaunchedEffect(activeRole) {
                    if (activeRole == "PROFESSIONAL") {
                        proViewModel.snackbarMessages.collect { msg ->
                            snackbarHostState.showSnackbar(msg)
                        }
                    }
                }

                var currentRoute by rememberSaveable { mutableStateOf("AUTH") }
                var selectedTab by rememberSaveable { mutableStateOf("HOME") }

                // Cambio A→logout→B / A→B: nunca conservar overlays, route, selection,
                // chat o preferencias del usuario anterior. Los IDs son locales de sesión.
                var previousUserId by remember { mutableStateOf<String?>(null) }
                LaunchedEffect(currentUser?.id) {
                    viewModel.hideLoading()
                    proViewModel.hideLoading()
                    viewModel.dismissAlert()
                    proViewModel.dismissAlert()
                    // El jobId de una push solo se descarta si cambia una sesión ya
                    // iniciada (logout/cambio de cuenta). En arranque en frío llega
                    // desde onCreate antes de restaurar la sesión: conservarlo para
                    // que el efecto consumidor lo abra cuando haya usuario activo.
                    if (previousUserId != null && previousUserId != currentUser?.id) {
                        pendingOpenJobId.value = null
                    }
                    previousUserId = currentUser?.id
                    pendingDetailJobId = null
                    pendingProfessionalId = null
                    chatIsDirectConsult = false
                    returnToInicioSignal = 0
                    selectedTab = "HOME"
                    if (currentUser == null) {
                        currentRoute = "AUTH"
                        viewModel.resetSessionState()
                        proViewModel.resetSessionState()
                    } else {
                        // Un login nuevo descarta cualquier aviso de sesión anterior.
                        com.galibu.core.data.AppGraph.dismissSessionEndedNotice()
                    }
                }

                // Único punto de entrada del cambio de modo. Mantiene los dos
                // ViewModels alineados con el modo activo y enruta al dashboard.
                // El destino se resuelve contra la capacidad real de la cuenta:
                // si el modo pedido ya no existe (p. ej. last_mode inválido),
                // se corrige a un modo válido en lugar de quedarse en AUTH.
                val switchMode: (String) -> Unit = { role ->
                    val resolved = currentUser.preferredMode(role)
                    viewModel.setAppRole(resolved)
                    proViewModel.setAppRole(resolved)
                    currentRoute = if (resolved == "PROFESSIONAL") "PROFESSIONAL_DASHBOARD" else "CLIENT_DASHBOARD"
                }

                LaunchedEffect(currentRoute, selectedTab) {
                    val screen = if (currentRoute == "CLIENT_DASHBOARD") {
                        "$currentRoute/$selectedTab"
                    } else {
                        currentRoute
                    }
                    AppTelemetry.screen(screen)
                }

                // Apertura desde una push del sistema: ir al detalle de la solicitud
                // usando el ViewModel del modo activo (antes siempre usaba el de cliente).
                LaunchedEffect(pendingOpenJobId.value, currentUser?.id, activeRole) {
                    val jobId = pendingOpenJobId.value
                    if (jobId != null && currentUser != null && activeRole != null) {
                        pendingOpenJobId.value = null
                        if (activeRole == "PROFESSIONAL") {
                            proViewModel.selectJob(jobId)
                            proViewModel.markJobNotificationsAsRead(jobId)
                        } else {
                            viewModel.selectJob(jobId)
                            viewModel.markJobNotificationsAsRead(jobId)
                        }
                        chatIsDirectConsult = false
                        currentRoute = "CHAT"
                    }
                }

                LaunchedEffect(activeNotification) {
                    if (activeNotification != null) {
                        kotlinx.coroutines.delay(5000)
                        viewModel.activeBannerNotification.value = null
                    }
                }

                LaunchedEffect(currentUser, activeRole) {
                    AppTelemetry.setUser(currentUser?.id, currentUser?.role)
                    if (currentUser == null) {
                        currentRoute = "AUTH"
                    } else if (activeRole != null && currentRoute == "AUTH") {
                        // SharedViewModel resuelve el modo inicial (último usado o
                        // capacidad de la cuenta); aquí solo se enruta. El gate de
                        // completado de perfil lo aplica cada dashboard con su propio
                        // ViewModel, para no mezclar el estado cliente/profesional.
                        if (activeRole == "PROFESSIONAL") {
                            currentRoute = "PROFESSIONAL_DASHBOARD"
                        } else {
                            currentRoute = "CLIENT_DASHBOARD"
                        }
                    }
                }

                var showSplash by rememberSaveable { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(2000)
                    showSplash = false
                }

                // Keep the splash until the persisted-session check finishes, so a
                // restored session never flashes the login screen on cold start.
                val stillLoading = showSplash || !sessionReady || (currentUser != null && activeRole == null)

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = if (stillLoading) Color.White else DarkGrayBg
                ) {
                    if (stillLoading) {
                        Box(
                            modifier = Modifier.fillMaxSize().background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_splash_logo),
                                    contentDescription = "Logo Bues App",
                                    modifier = Modifier.size(92.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Bues App", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold, color = PolishBlue)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Servicios que conectan,",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PolishDark,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                                Text(
                                    text = "soluciones que llegan.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = PolishBlue,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                            }
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize().imePadding()) {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                            ) { innerPadding ->
                                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                                    if (activeRole == "PROFESSIONAL") {
                                        when (currentRoute) {
                                            "AUTH" -> androidx.compose.runtime.key(currentUser?.id ?: "signed-out") {
                                                AuthScreen(
                                                    viewModel = proViewModel,
                                                    logoResId = com.galibu.professional.R.drawable.img_splash_logo,
                                                    googleIconResId = com.galibu.professional.R.drawable.ic_google,
                                                    onAuthSuccess = { currentRoute = "PROFESSIONAL_DASHBOARD" },
                                                    onRegisterSuccess = {
                                                        proViewModel.setBypassProfileCompletion(true)
                                                        proViewModel.setRequireProfileCompletion(false)
                                                        viewModel.setBypassProfileCompletion(true)
                                                        viewModel.setRequireProfileCompletion(false)
                                                        currentRoute = "PROFESSIONAL_DASHBOARD"
                                                    }
                                                )
                                            }
                                            "PROFESSIONAL_DASHBOARD", "CHAT" -> {
                                                // Se mantiene el dashboard (y su detalle) compuesto
                                                // mientras el chat se superpone, para que al volver
                                                // no se pierda el estado ni haya flash del Inicio.
                                                Box(modifier = Modifier.fillMaxSize()) {
                                                    androidx.compose.runtime.key(currentUser?.id ?: "signed-out") {
                                                        ProfessionalDashboardScreen(
                                                        viewModel = proViewModel,
                                                        pendingDetailJobId = pendingDetailJobId,
                                                        returnToInicioSignal = returnToInicioSignal,
                                                        onPendingDetailConsumed = { pendingDetailJobId = null },
                                                        onNavigateToChat = { jobId ->
                                                            proViewModel.selectJob(jobId)
                                                            currentRoute = "CHAT"
                                                        },
                                                        onOpenChatFromDetail = { detailJobId, chatJobId ->
                                                            pendingDetailJobId = detailJobId
                                                            proViewModel.selectJob(chatJobId)
                                                            currentRoute = "CHAT"
                                                        },
                                                        onNavigateToNegotiation = { jobId ->
                                                            proViewModel.selectJob(jobId)
                                                            currentRoute = "CHAT"
                                                        },
                                                            onSwitchRole = { switchMode("CLIENT") }
                                                        )
                                                    }
                                                    if (currentRoute == "CHAT") {
                                                        ChatAndPaymentsScreen(
                                                            viewModel = proViewModel,
                                                            onBack = {
                                                                currentRoute = "PROFESSIONAL_DASHBOARD"
                                                            },
                                                            onRated = {
                                                                returnToInicioSignal = returnToInicioSignal + 1
                                                                currentRoute = "PROFESSIONAL_DASHBOARD"
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                            "NOTIFICATIONS_HISTORY" -> NotificationsAndHistoryScreen(
                                                viewModel = proViewModel,
                                                onBack = { currentRoute = "PROFESSIONAL_DASHBOARD" },
                                                onOpenJob = { jobId ->
                                                    proViewModel.selectJob(jobId)
                                                    currentRoute = "CHAT"
                                                },
                                                emptyMessage = "Aquí se grabarán tus alertas push de solicitudes, inicios, finalizaciones y recargas de saldo en tiempo real."
                                            )
                                        }
                                    } else {
                                        when (currentRoute) {
                                            "AUTH" -> androidx.compose.runtime.key(currentUser?.id ?: "signed-out") {
                                                AuthScreen(
                                                    viewModel = viewModel,
                                                    logoResId = com.galibu.client.R.drawable.img_splash_logo,
                                                    googleIconResId = com.galibu.client.R.drawable.ic_google,
                                                    onAuthSuccess = { currentRoute = "CLIENT_DASHBOARD" },
                                                    onRegisterSuccess = {
                                                        viewModel.setBypassProfileCompletion(true)
                                                        viewModel.setRequireProfileCompletion(false)
                                                        currentRoute = "CLIENT_DASHBOARD"
                                                    }
                                                )
                                            }
                                            "CLIENT_DASHBOARD", "CHAT" -> {
                                                // Se mantiene el dashboard (y su detalle) compuesto
                                                // mientras el chat se superpone, igual que en modo
                                                // profesional: al volver no se pierde el estado ni hay
                                                // flash de Profesionales, del detalle o del Inicio.
                                                Box(modifier = Modifier.fillMaxSize()) {
                                                    androidx.compose.runtime.key(currentUser?.id ?: "signed-out") {
                                                        ClientDashboardScreen(
                                                            viewModel = viewModel,
                                                            pendingDetailJobId = pendingDetailJobId,
                                                            returnToInicioSignal = returnToInicioSignal,
                                                            onPendingDetailConsumed = { pendingDetailJobId = null },
                                                            pendingProfessionalId = pendingProfessionalId,
                                                            onPendingProfessionalConsumed = { pendingProfessionalId = null },
                                                            onNavigateToChat = { jobId ->
                                                                chatIsDirectConsult = false
                                                                viewModel.selectJob(jobId)
                                                                currentRoute = "CHAT"
                                                            },
                                                            onOpenChatFromDetail = { detailJob, chatJobId ->
                                                                pendingDetailJobId = detailJob.id
                                                                chatIsDirectConsult = false
                                                                viewModel.selectJob(chatJobId)
                                                                currentRoute = "CHAT"
                                                            },
                                                            onOpenChatFromProfessional = { proId, chatJobId ->
                                                                pendingProfessionalId = proId
                                                                chatIsDirectConsult = true
                                                                viewModel.selectJob(chatJobId)
                                                                currentRoute = "CHAT"
                                                            },
                                                            onNavigateToNotifications = {
                                                                selectedTab = "ALERTS"
                                                                currentRoute = "NOTIFICATIONS_HISTORY"
                                                            },
                                                            onSwitchRole = { switchMode("PROFESSIONAL") }
                                                        )
                                                    }
                                                    if (currentRoute == "CHAT") {
                                                        ChatAndPaymentsScreen(
                                                            viewModel = viewModel,
                                                            isDirectConsult = chatIsDirectConsult,
                                                            onBack = {
                                                                pendingProfessionalId = null
                                                                chatIsDirectConsult = false
                                                                currentRoute = "CLIENT_DASHBOARD"
                                                            },
                                                            // "Contactar profesional" desde el detalle: si el cliente
                                                            // envió un mensaje, atrás regresa al Inicio, no al detalle.
                                                            onBackIfMessageSent = if (chatIsDirectConsult) {
                                                                {
                                                                    pendingProfessionalId = null
                                                                    chatIsDirectConsult = false
                                                                    returnToInicioSignal = returnToInicioSignal + 1
                                                                    currentRoute = "CLIENT_DASHBOARD"
                                                                }
                                                            } else null,
                                                            onRated = {
                                                                pendingProfessionalId = null
                                                                pendingDetailJobId = null
                                                                chatIsDirectConsult = false
                                                                returnToInicioSignal = returnToInicioSignal + 1
                                                                currentRoute = "CLIENT_DASHBOARD"
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                            "NOTIFICATIONS_HISTORY" -> NotificationsAndHistoryScreen(
                                                viewModel = viewModel,
                                                onBack = { currentRoute = "CLIENT_DASHBOARD" },
                                                onOpenJob = { jobId ->
                                                    chatIsDirectConsult = false
                                                    viewModel.selectJob(jobId)
                                                    currentRoute = "CHAT"
                                                },
                                                emptyMessage = "Aquí se grabarán tus alertas push de solicitudes, verificaciones y pagos en tiempo real."
                                            )
                                        }
                                    }
                                }
                            }

                            // Banner in-app: novedades detectadas por sondeo (sin push
                            // del sistema). Se descarta solo a los 5 s o al tocarlo.
                            activeNotification?.let { banner ->
                                Card(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 48.dp, start = 16.dp, end = 16.dp)
                                        .fillMaxWidth()
                                        .clickable { viewModel.activeBannerNotification.value = null },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = PolishDark)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = banner.title,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        if (banner.body.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = banner.body,
                                                color = Color.White.copy(alpha = 0.85f),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }

                            // Global Loading Overlay
                            GalibuLoadingOverlay(
                                isLoading = isGlobalLoading,
                                message = globalLoadingMessage
                            )

                            // Global Alert Dialog
                            globalAlert?.let { alert ->
                                GalibuAlertDialog(
                                    title = alert.title,
                                    message = alert.message,
                                    type = alert.type,
                                    onConfirm = { viewModel.confirmAlert() },
                                    onDismissRequest = { viewModel.dismissAlert() }
                                )
                            }

                            // El modo profesional usa su propio ViewModel: sus alertas
                            // (showError/showAlert) antes no se dibujaban en ninguna
                            // parte y el usuario nunca veía el motivo del fallo.
                            if (activeRole == "PROFESSIONAL") {
                                val proAlert by proViewModel.globalAlert.collectAsState()
                                proAlert?.let { alert ->
                                    GalibuAlertDialog(
                                        title = alert.title,
                                        message = alert.message,
                                        type = alert.type,
                                        onConfirm = { proViewModel.confirmAlert() },
                                        onDismissRequest = { proViewModel.dismissAlert() }
                                    )
                                }
                            }

                            // Sesión cerrada desde el servidor (p. ej. login en
                            // otro dispositivo). Vive fuera de los ViewModels
                            // para sobrevivir al reset de sesión y verse en AUTH.
                            sessionEndedNotice?.let { notice ->
                                GalibuAlertDialog(
                                    title = notice.title,
                                    message = notice.message,
                                    type = GalibuAlertType.WARNING,
                                    confirmText = "Entendido",
                                    onConfirm = {
                                        com.galibu.core.data.AppGraph.dismissSessionEndedNotice()
                                    },
                                    onDismissRequest = {
                                        com.galibu.core.data.AppGraph.dismissSessionEndedNotice()
                                    }
                                )
                            }

                            SnackbarHost(hostState = snackbarHostState)
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // No se llama refreshAll() aquí para evitar llamadas innecesarias a la API.
        // Cada pantalla gestiona su propia carga de datos cuando se muestra.
    }
}

