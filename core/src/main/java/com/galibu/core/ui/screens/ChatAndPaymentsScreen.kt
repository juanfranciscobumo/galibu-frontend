package com.galibu.core.ui.screens

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galibu.core.data.model.ChatMessage
import com.galibu.core.data.model.UserProfile
import com.galibu.core.data.SyncScope
import com.galibu.core.ui.utils.capitalizeFirstLetter
import com.galibu.core.ui.components.GalibuAlertDialog
import com.galibu.core.ui.components.GalibuAlertType
import com.galibu.core.ui.components.GalibuRatingSheet
import com.galibu.core.ui.components.PhotoSourceBottomSheet
import com.galibu.core.ui.components.rememberCameraCaptureLauncher
import com.galibu.core.ui.theme.*
import com.galibu.core.ui.viewmodels.SharedViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import com.galibu.core.ui.theme.PolishBg
import com.galibu.core.ui.theme.PolishBlue
import com.galibu.core.ui.theme.ErrorRed
import com.galibu.core.ui.theme.WarningAmber
import com.galibu.core.ui.theme.Radius
import com.galibu.core.ui.theme.PolishBorder
import com.galibu.core.ui.theme.PolishDark
import com.galibu.core.ui.theme.PolishGrayText
import com.galibu.core.ui.theme.PolishGreen

/**
 * Pantalla de chat y pagos compartida entre el modo cliente y el modo profesional.
 * Solo difieren en la resolución del nombre del contraparte cuando aún no hay
 * profesional asignado (lógica del cliente con bids) y en textos de fallback.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatAndPaymentsScreen(
    viewModel: SharedViewModel,
    onBack: () -> Unit,
    onHireProfessional: (String, Double) -> Unit = { _, _ -> },
    /** Chat de consulta abierto desde el directorio: sin acciones de contratación. */
    isDirectConsult: Boolean = false,
    /** Dentro de una hoja inferior: sin inset de barra de estado y con botón para minimizar. */
    embedded: Boolean = false,
    /**
     * Atrás especial usado cuando ya se envió un mensaje en este chat. Si no
     * se indica, atrás siempre usa [onBack]. Hoy lo usa el chat de
     * "Contactar profesional": si el cliente escribió, vuelve al Inicio.
     */
    onBackIfMessageSent: (() -> Unit)? = null,
    /** Llamado después de que el usuario califique el servicio; la app redirige a Inicio. */
    onRated: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // El botón atrás del sistema hace lo mismo que la flecha de la cabecera:
    // volver a la pantalla anterior en vez de cerrar la app. Si ya se envió
    // un mensaje y hay un destino especial configurado, se usa ese.
    var messageSentInChat by remember { mutableStateOf(false) }

    fun handleBack() {
        val special = onBackIfMessageSent
        if (messageSentInChat && special != null) {
            special()
        } else {
            onBack()
        }
    }

    androidx.activity.compose.BackHandler { handleBack() }
    val context = LocalContext.current
    var showImageSourceDialog by remember { mutableStateOf(false) }
    var showHireDialog by remember { mutableStateOf(false) }
    var showHireConfirm by remember { mutableStateOf(false) }
    var showRejectConfirm by remember { mutableStateOf(false) }
    var showRejectConsultConfirm by remember { mutableStateOf(false) }
    var hirePriceInput by remember { mutableStateOf("") }
    val imagePickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes: ByteArray? = inputStream?.readBytes()
                inputStream?.close()
                if (bytes != null) {
                    messageSentInChat = true
                    viewModel.sendImageMessage(bytes)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val launchChatCamera = rememberCameraCaptureLauncher(
        maxDim = 1024,
        onImageCaptured = { base64 ->
            try {
                val bytes = android.util.Base64.decode(
                    base64.substringAfter("base64,"),
                    android.util.Base64.DEFAULT
                )
                messageSentInChat = true
                viewModel.sendImageMessage(bytes)
            } catch (e: Exception) {
                e.printStackTrace()
                viewModel.showSnackbar("No se pudo enviar la foto. Inténtalo de nuevo.")
            }
        },
        onError = { message -> viewModel.showSnackbar(message) }
    )

    if (showImageSourceDialog) {
        PhotoSourceBottomSheet(
            title = "Adjuntar foto",
            message = "Elige de dónde deseas obtener la foto:",
            onDismiss = { showImageSourceDialog = false },
            onGallerySelected = {
                showImageSourceDialog = false
                imagePickerLauncher.launch("image/*")
            },
            onCameraSelected = {
                showImageSourceDialog = false
                launchChatCamera()
            }
        )
    }

    val currentUser by viewModel.currentUser.collectAsState()
    val activeRole by viewModel.activeRole.collectAsState()
    val roomJob by viewModel.selectedJob.collectAsState()
    val draftJob by viewModel.directChatDraftJob.collectAsState()
    // La consulta directa en borrador todavía no existe en Room/backend; se
    // muestra el job local con los datos del profesional.
    val job = roomJob ?: draftJob
    // Chat finalizado: se ve el historial pero no se puede escribir.
    val isChatLocked = remember(job?.status) {
        job?.status?.uppercase() in listOf("COMPLETED", "COMPLETADO", "CANCELLED", "CANCELADO")
    }
    val jobId by viewModel.selectedJobId.collectAsState()
    val pendingApplyJobId by viewModel.pendingApplyJobId.collectAsState()

    // Si el chat viene de un push a una solicitud que ya no existe, el job
    // nunca se resuelve: no dejar el encabezado en "Cargando..." infinito.
    var jobHeaderTimedOut by remember(jobId) { mutableStateOf(false) }
    LaunchedEffect(jobId) {
        if (jobId == null) return@LaunchedEffect
        jobHeaderTimedOut = false
        if (job == null) {
            delay(6_000)
            if (job == null) jobHeaderTimedOut = true
        }
    }

    val messages by viewModel.messages.collectAsState()
    val isPartnerTyping by viewModel.isPartnerTyping.collectAsState()

    // Nombre del remitente tomado de los mensajes (cubre pre-oferta sin bid ni asignado).
    val peerNameFromMessages = remember(messages, currentUser) {
        messages.filter { it.senderId != currentUser?.id }
            .maxByOrNull { it.timestamp }?.senderName?.takeIf { it.isNotBlank() }
    }
    val resolvedPeerName = job?.professionalName?.takeIf { it.isNotBlank() }
        ?: peerNameFromMessages

    var messageText by remember { mutableStateOf("") }
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var showPaymentSheet by remember { mutableStateOf(false) }
    var isPayingState by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var showProFinalizeConfirm by remember { mutableStateOf(false) }
    var isSavingState by remember { mutableStateOf(false) }
    // Código de verificación para que el profesional inicie el servicio desde
    // el chat, igual que en el detalle de la solicitud.
    var showStartServiceCodeDialog by remember { mutableStateOf(false) }
    var startServiceVerificationCode by remember { mutableStateOf("") }

    val quickMessages = listOf(
        "Estoy en camino 🚗",
        "Llego en 10 minutos 🕒",
        "Estoy afuera del domicilio 🏠",
        "Trabajo terminado con éxito 🛠️",
        "Por favor califícame en la app! ✅"
    )

    // Manage Chat Subscription Lifecycles dynamically
    LaunchedEffect(jobId) {
        val currentId = jobId
        if (currentId != null) {
            if (!viewModel.isDirectDraftJob(currentId)) {
                viewModel.repository.refreshJobDetails(currentId)
            }
            viewModel.startListening(currentId)
        }
    }

    // Mensaje nuevo con el chat abierto: se trae el hilo por push (sin polling)
    // y se marca leído para que el badge no quede colgado.
    LaunchedEffect(jobId) {
        val currentId = jobId ?: return@LaunchedEffect
        com.galibu.core.data.AppGraph.pushSignal.collect {
            if (viewModel.isDirectDraftJob(currentId)) return@collect
            viewModel.repository.refreshChatsForJob(currentId)
            viewModel.repository.markAsRead(currentId)
            viewModel.clearUnread(currentId)
        }
    }

    // Respaldo del push: si el sondeo de sincronización detecta un mensaje o un
    // cambio de estado, el chat abierto se actualiza sin esperar a otra pantalla.
    LaunchedEffect(jobId) {
        val currentId = jobId ?: return@LaunchedEffect
        com.galibu.core.data.AppGraph.syncEvents.collect { scope ->
            if (viewModel.isDirectDraftJob(currentId)) return@collect
            when (scope) {
                SyncScope.CHATS -> {
                    viewModel.repository.refreshChatsForJob(currentId)
                    viewModel.repository.markAsRead(currentId)
                    viewModel.clearUnread(currentId)
                }
                SyncScope.JOBS -> viewModel.repository.refreshJobDetails(currentId)
                else -> Unit
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopListening()
        }
    }

    // Dynamic Typing Detection
    LaunchedEffect(messageText) {
        if (messageText.isNotEmpty()) {
            viewModel.setTyping(true)
            delay(3000)
            viewModel.setTyping(false)
        } else {
            viewModel.setTyping(false)
        }
    }

    // Helper functions inside composable
    fun getAvatarInitialsAndColor(name: String): Pair<String, Color> {
        val cleanName = name.trim()
        if (cleanName.startsWith("Carlos")) return "CM" to PolishBlue
        if (cleanName.startsWith("Ana")) return "AT" to Color(0xFFFA7FC1)
        val words = cleanName.split("\\s+".toRegex())
        val initials = if (words.size >= 2) {
            "${words[0].take(1)}${words[1].take(1)}"
        } else if (cleanName.isNotEmpty()) {
            cleanName.take(2)
        } else {
            "U"
        }
        return initials.uppercase() to Color(0xFF005AC1)
    }

    fun formatCustomTime(msg: ChatMessage): String {
        if (msg.id == "101") return "9:10"
        if (msg.id == "102") return "9:11"
        if (msg.id == "103") return "9:12"
        if (msg.id == "-100") return "9:09"
        val sdf = java.text.SimpleDateFormat("H:mm", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(msg.timestamp))
    }

    // Scroll to bottom on new messages
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            lazyListState.animateScrollToItem(messages.size - 1)
        }
    }

    var otherUserProfile by remember { mutableStateOf<UserProfile?>(null) }
    val peerUserId = if (activeRole == "CLIENT") job?.professionalId else job?.clientId
    LaunchedEffect(job, activeRole) {
        val otherUserId = peerUserId
        if (otherUserId != null) {
            otherUserProfile = viewModel.repository.getUserById(otherUserId)
        }
    }

    // Presencia del otro usuario: Conectado = tiene la app abierta / heartbeat
    // reciente; Desconectado = no hay sesión activa. Se refresca en vivo.
    var peerOnline by remember(peerUserId) { mutableStateOf(false) }
    LaunchedEffect(peerUserId) {
        val otherUserId = peerUserId
        if (otherUserId.isNullOrBlank()) {
            peerOnline = false
            return@LaunchedEffect
        }
        while (isActive) {
            peerOnline = viewModel.repository.isUserOnline(otherUserId)
            delay(5_000)
        }
    }

    val otherUserPhotoUrl = remember(otherUserProfile, job, activeRole) {
        val otherUserId = if (activeRole == "CLIENT") job?.professionalId else job?.clientId
        val dbPhoto = otherUserProfile?.profilePhotoUrl
        if (!dbPhoto.isNullOrEmpty()) {
            dbPhoto
        } else {
            when (otherUserId) {
                "bot_carlos" -> "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=150&h=150&fit=crop"
                "bot_ana" -> "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150&h=150&fit=crop"
                else -> null
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))
    ) {
        val targetUserName = if (activeRole == "CLIENT") {
            resolvedPeerName ?: "Profesional"
        } else {
            job?.clientName ?: "Cliente"
        }

        val (initials, avatarColor) = getAvatarInitialsAndColor(targetUserName)

        // Toolbar Header styled exactly to Image 2
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .then(
                    if (embedded) Modifier
                    else Modifier.windowInsetsPadding(WindowInsets.statusBars)
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular grey Back Button (Image 2)
            IconButton(
                onClick = { handleBack() },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(Radius.Md))
                    .background(Color.White)
            ) {
                Icon(
                    imageVector = if (embedded) Icons.Default.KeyboardArrowDown
                    else Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = if (embedded) "Minimizar chat" else "Volver",
                    tint = PolishDark,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Professional Avatar with optional Green Online indicator
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(2.dp, PolishBlue, CircleShape)
            ) {
                if (!otherUserPhotoUrl.isNullOrEmpty()) {
                    val otherPhotoModel = remember(otherUserPhotoUrl) {
                        com.galibu.core.ui.utils.ImageUtils.getCoilModel(otherUserPhotoUrl)
                    }
                    coil.compose.AsyncImage(
                        model = otherPhotoModel,
                        contentDescription = "Foto de perfil",
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }

                // Online Dot Badge (for active chat)
                if (job?.status?.uppercase() == "ACCEPTED") {
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(1.5.dp)
                            .align(Alignment.BottomEnd)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(PolishGreen) // Bright green online circle
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // User Info Column
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = targetUserName,
                    color = PolishDark,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val (statusText, statusColor) = when {
                        job == null -> Pair(
                            if (jobHeaderTimedOut) "Chat no disponible" else "Cargando...",
                            PolishGrayText
                        )
                        // Consulta directa en borrador: todavía no existe una
                        // solicitud real, por lo que no hay estado que mostrar.
                        viewModel.isDirectDraftJob(jobId) -> Pair("Sin solicitud", PolishGrayText)
                        else -> when (job.status.uppercase()) {
                            "ACCEPTED", "ACEPTADO" -> Pair("Servicio activo", PolishGreen)
                            "IN_PROGRESS", "EN_PROGRESO" -> Pair("En progreso", PolishGreen)
                            "PENDING_RATING", "PENDIENTE_CALIFICACION" -> Pair("Por calificar", WarningAmber)
                            "COMPLETED", "COMPLETADO" -> Pair("Finalizado", PolishGrayText)
                            "OPEN", "ABIERTA", "NEGOTIATING", "NEGOCIANDO", "PENDING", "COUNTERED_BY_CLIENT", "COUNTERED_BY_PROFESSIONAL", "ASSIGNED" -> Pair("En negociación", Color(0xFF3B82F6))
                            "CANCELLED", "CANCELADO" -> Pair("Cancelado", ErrorRed)
                            "CLOSED", "CERRADO" -> Pair("Cerrado", PolishGrayText)
                            else -> Pair(job.status.ifBlank { "Desconocido" }, PolishGrayText)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Text(
                        text = statusText,
                        color = PolishGrayText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Estado del usuario del otro participante, separado del estado de la
        // solicitud. Conectado = app abierta con heartbeat reciente.
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("user_presence"),
            color = Color.White,
            shape = RoundedCornerShape(Radius.Lg),
            border = BorderStroke(1.dp, PolishBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Estado del usuario",
                    color = PolishGrayText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (peerOnline) PolishGreen else PolishGrayText.copy(alpha = 0.45f))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (peerOnline) "Conectado" else "Desconectado",
                        color = if (peerOnline) PolishGreen else PolishGrayText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Live Chat Messages Column
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val isOwn = msg.senderId == currentUser?.id
                    val isSystem = msg.senderId == "system"
                    val isSystemLightning = msg.senderId == "system_lightning"

                    if (isSystemLightning) {
                        // High fidelity Electrical Bolt Card right side (Image 2)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 160.dp, height = 110.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color(0xFF0091FF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FlashOn,
                                        contentDescription = "Electricidad",
                                        tint = Color(0xFFFFD600),
                                        modifier = Modifier.size(54.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "9:09",
                                    color = PolishGrayText,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }
                        }
                    } else if (isSystem) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 24.dp)
                                .clip(RoundedCornerShape(Radius.Sm))
                                .background(SurfaceMuted)
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = msg.text,
                                color = PolishGrayText,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        // Regular message bubbles styled exactly as in Image 2
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isOwn) Arrangement.End else Arrangement.Start
                        ) {
                            Column(
                                horizontalAlignment = if (isOwn) Alignment.End else Alignment.Start,
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 16.dp,
                                                topEnd = 16.dp,
                                                bottomStart = if (isOwn) 16.dp else 4.dp,
                                                bottomEnd = if (isOwn) 4.dp else 16.dp
                                            )
                                        )
                                        .background(
                                            if (isOwn) PolishBlue else Color.White
                                        )
                                        .then(
                                            if (!isOwn) {
                                                Modifier.border(
                                                    width = 1.dp,
                                                    color = SurfaceMuted,
                                                    shape = RoundedCornerShape(
                                                        topStart = 16.dp,
                                                        topEnd = 16.dp,
                                                        bottomStart = 4.dp,
                                                        bottomEnd = 16.dp
                                                    )
                                                )
                                            } else Modifier
                                        )
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    if (msg.type == "image") {
                                        coil.compose.AsyncImage(
                                            model = msg.text,
                                            contentDescription = "Imagen",
                                            modifier = Modifier
                                                .widthIn(max = 200.dp)
                                                .heightIn(max = 250.dp)
                                                .clip(RoundedCornerShape(Radius.Sm)),
                                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                        )
                                    } else {
                                        Text(
                                            text = msg.text,
                                            color = if (isOwn) Color.White else PolishDark,
                                            style = MaterialTheme.typography.titleSmall,
                                            lineHeight = 20.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    Text(
                                        text = formatCustomTime(msg),
                                        color = PolishGrayText,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    if (isOwn) {
                                        if (msg.read) {
                                            Text(
                                                text = "✓✓ leído",
                                                color = PolishBlue,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        } else {
                                            Text(
                                                text = "✓ enviado",
                                                color = PolishGrayText,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (isPartnerTyping) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Column(
                                horizontalAlignment = Alignment.Start,
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 16.dp,
                                                topEnd = 16.dp,
                                                bottomStart = 4.dp,
                                                bottomEnd = 16.dp
                                            )
                                        )
                                        .background(Color.White)
                                        .border(
                                            width = 1.dp,
                                            color = SurfaceMuted,
                                            shape = RoundedCornerShape(
                                                topStart = 16.dp,
                                                topEnd = 16.dp,
                                                bottomStart = 4.dp,
                                                bottomEnd = 16.dp
                                            )
                                        )
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    val partnerName = if (activeRole == "CLIENT") {
                                        resolvedPeerName ?: "Profesional"
                                    } else {
                                        job?.clientName ?: job?.professionalName ?: "Compañero"
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(12.dp),
                                            strokeWidth = 2.dp,
                                            color = PolishBlue
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "$partnerName está escribiendo...",
                                            color = PolishGrayText,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tarjeta "Acordar precio": cualquier participante puede proponer o
        // actualizar el precio sin salir del chat. El backend crea/actualiza la
        // oferta y publica el mensaje de sistema.
        val chatJobStatus = job?.status?.uppercase()
        val canAgreePrice = !isDirectConsult && !isChatLocked && jobId != null &&
            job?.professionalId?.isNotBlank() == true &&
            (chatJobStatus == "OPEN" || chatJobStatus == "NEGOTIATING") &&
             !job?.parentJobId.isNullOrBlank()
        if (canAgreePrice) {
            val referencePrice = job?.finalPrice ?: job?.budgetMin ?: 0.0
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(Radius.Lg))
                    .background(SurfaceBlueTint)
                    .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(Radius.Lg))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Handshake,
                    contentDescription = null,
                    tint = PolishBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Acordar precio",
                        color = PolishBlue,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (referencePrice > 0) {
                            "Referencia actual: $${NumberFormat.getNumberInstance(Locale.US).format(referencePrice)} COP"
                        } else {
                            "Aún no hay un precio acordado"
                        },
                        color = PolishGrayText,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        // Quick dialogue buttons for rapid response
        if (job?.status == "ACCEPTED") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickMessages.forEach { item ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radius.Xxl))
                            .background(Color.White)
                            .border(1.dp, PolishBorder, RoundedCornerShape(Radius.Xxl))
                            .clickable {
                                messageSentInChat = true
                                viewModel.sendChatMessage(item)
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(item, color = PolishBlue, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Chat finalizado: historial visible, sin escritura.
        if (isChatLocked) {
            // Servicio completado y pendiente de mi calificación: se ofrece la
            // acción en el propio chat, sin tener que salir a la home.
            val jobCompleted = job?.status?.uppercase() in listOf("COMPLETED", "COMPLETADO")
            val iAmClient = activeRole.equals("CLIENT", ignoreCase = true)
            val iStillHaveToRate = jobCompleted && if (iAmClient) {
                job?.clientRatingOfPro == null
            } else {
                job?.proRatingOfClient == null
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceMuted)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (iStillHaveToRate) {
                    Button(
                        onClick = { showReviewDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = WarningAmber),
                        shape = RoundedCornerShape(Radius.Md),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (iAmClient) "Calificar al profesional" else "Calificar al cliente",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
                Text(
                    text = "Chat finalizado. Puedes ver el historial, pero ya no se pueden enviar mensajes.",
                    color = PolishGrayText,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        } else {
        Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
            // Contratar profesional: el cliente contrata desde el chat. Si es una
            // postulación recibida, la acepta (y se cierran las demás); si es una
            // consulta directa, crea la solicitud con el presupuesto propuesto.
            val isClientMode = activeRole.equals("CLIENT", ignoreCase = true)
            val isApplication = !job?.parentJobId.isNullOrBlank()
            val canHireInChat = !isDirectConsult && isClientMode &&
                !job?.professionalId.isNullOrBlank() &&
                isApplication &&
                (job?.status?.uppercase() ?: "") in listOf("OPEN", "NEGOTIATING", "NEGOCIANDO")
            if (canHireInChat) {
                Button(
                    onClick = {
                        if (isApplication) {
                            showHireConfirm = true
                        } else {
                            hirePriceInput = ""
                            showHireDialog = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PolishGreen),
                    shape = RoundedCornerShape(Radius.Md),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Contratar profesional", color = Color.White, fontWeight = FontWeight.Bold)
                }
                // Rechazar solo aplica a una postulación activa (NEGOTIATING).
                val canRejectInChat = isApplication &&
                    (job?.status?.uppercase() ?: "") in listOf("NEGOTIATING", "NEGOCIANDO")
                if (canRejectInChat) {
                    OutlinedButton(
                        onClick = { showRejectConfirm = true },
                        shape = RoundedCornerShape(Radius.Md),
                        border = BorderStroke(1.dp, ErrorRed),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 8.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Rechazar profesional", fontWeight = FontWeight.Bold)
                    }
                }
            }
        // Consulta directa del profesional: aceptar o rechazar la solicitud.
        val isProDirectConsult = activeRole.equals("PROFESSIONAL", ignoreCase = true) &&
            (job?.id?.startsWith("chat_") == true) &&
            (job?.professionalId == currentUser?.id)
        val canAcceptRejectConsult = isProDirectConsult &&
            (job?.status?.uppercase() ?: "") in listOf("NEGOTIATING", "NEGOCIANDO")
        if (canAcceptRejectConsult) {
            Button(
                onClick = { job?.id?.let { viewModel.professionalAccept(it) } },
                colors = ButtonDefaults.buttonColors(containerColor = PolishGreen),
                shape = RoundedCornerShape(Radius.Md),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Aceptar solicitud", color = Color.White, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { showRejectConsultConfirm = true },
                shape = RoundedCornerShape(Radius.Md),
                border = BorderStroke(1.dp, ErrorRed),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 8.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Rechazar solicitud", fontWeight = FontWeight.Bold)
            }
        }

        // Chat en borrador ("Contactar cliente"): aún no se envió la postulación.
        // Se avisa que el primer mensaje es el que la envía.
        val isContactDraft = pendingApplyJobId != null && pendingApplyJobId == jobId
        if (isContactDraft) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceBlueTint)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = PolishBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Tu solicitud se envía al escribir el primer mensaje. Así solo contactas a los clientes que te interesan.",
                    color = PolishBlue,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Acciones de estado del servicio: las mismas que el detalle de la
        // solicitud, para que el chat sea autosuficiente en ambos roles.
        val iAmClient = activeRole.equals("CLIENT", ignoreCase = true)
        val assignedToMe = job?.professionalId == currentUser?.id

        // Profesional: iniciar el servicio cuando el cliente ya lo aceptó.
        if (!iAmClient && assignedToMe && chatJobStatus == "ACCEPTED") {
            Button(
                onClick = {
                    startServiceVerificationCode = ""
                    viewModel.clearStartServiceError()
                    showStartServiceCodeDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = PolishGreen),
                shape = RoundedCornerShape(Radius.Md),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Iniciar servicio", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        // Profesional: finalizar el servicio cuando está en curso.
        if (!iAmClient && assignedToMe && chatJobStatus == "IN_PROGRESS") {
            Button(
                onClick = { showProFinalizeConfirm = true },
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                shape = RoundedCornerShape(Radius.Md),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Finalizar servicio", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        // Cliente: cancelar la solicitud, igual que en el detalle. No aplica a
        // postulaciones (esas se rechazan) ni a trabajos en curso o cerrados.
        // En una consulta directa en borrador aún no hay solicitud que cancelar.
        val clientCanCancel = iAmClient && job?.parentJobId.isNullOrBlank() &&
            !viewModel.isDirectDraftJob(jobId) &&
            chatJobStatus !in listOf(
                "COMPLETED", "COMPLETADO", "CANCELLED", "CANCELADO",
                "CLOSED", "CERRADO", "IN_PROGRESS", "EN_PROGRESO"
            )
        if (clientCanCancel) {
            OutlinedButton(
                onClick = {
                    job?.id?.let { id ->
                        viewModel.cancelJob(id, "Cancelada por el cliente") { handleBack() }
                    }
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                border = BorderStroke(1.dp, ErrorRed),
                shape = RoundedCornerShape(Radius.Md),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cancelar solicitud", color = ErrorRed, fontWeight = FontWeight.Bold)
            }
        }

        // Calificación pendiente sin chat cerrado (PENDING_RATING).
        val pendingRating = chatJobStatus in listOf("PENDING_RATING", "PENDIENTE_CALIFICACION") &&
            if (iAmClient) job?.clientRatingOfPro == null else job?.proRatingOfClient == null
        if (pendingRating) {
            Button(
                onClick = { showReviewDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = WarningAmber),
                shape = RoundedCornerShape(Radius.Md),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (iAmClient) "Calificar al profesional" else "Calificar al cliente",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Consulta directa en borrador: se avisa que la solicitud se crea con
        // el primer mensaje (igual que el borrador de postulación del profesional).
        if (viewModel.isDirectDraftJob(jobId)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceBlueTint)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = PolishBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Tu consulta se envía al escribir el primer mensaje. Aún no se ha creado ninguna solicitud.",
                    color = PolishBlue,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Chat input bar matching Image 2 exactly
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .then(
                    if (embedded) Modifier
                    else Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                )
                .border(width = 1.dp, color = SurfaceMuted)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Attachment Icon Button in a border circle
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(Radius.Md))
                    .border(width = 1.dp, color = PolishBorder, shape = RoundedCornerShape(Radius.Md))
                    .clickable { showImageSourceDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = "Adjuntar Foto",
                    tint = PolishGrayText,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Message text input bar
            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it.capitalizeFirstLetter() },
                placeholder = { Text("Escribe un mensaje...", color = PolishGrayText, style = MaterialTheme.typography.bodyMedium) },
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PolishBorder,
                    unfocusedBorderColor = PolishBorder,
                    focusedContainerColor = PolishBg,
                    unfocusedContainerColor = PolishBg,
                    focusedTextColor = PolishDark,
                    unfocusedTextColor = PolishDark
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field")
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Send circular blue button
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(PolishBlue)
                    .clickable {
                        val input = messageText.trim()
                        if (input.isNotEmpty()) {
                            messageText = ""
                            messageSentInChat = true
                            viewModel.sendMessage(input)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Enviar",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        }
    }


    // Confirmación de finalización. El pago se acuerda por fuera de la app:
    // aquí solo se cierra el trabajo y se habilita la calificación.
    if (showPaymentSheet) {
        val finalPaymentValue = job?.finalPrice ?: job?.budgetMin ?: 20000.0
        ModalBottomSheet(
            onDismissRequest = { if (!isPayingState) showPaymentSheet = false },
            containerColor = CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Finalizar servicio",
                    fontWeight = FontWeight.Bold,
                    color = OffWhite,
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (!isPayingState) {
                    Text(
                        text = "El pago se acuerda directamente con el profesional (efectivo, Nequi o transferencia). " +
                            "Bues App no procesa ni retiene ese dinero.",
                        color = LightGray,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    HorizontalDivider(color = Color.Gray.copy(alpha = 0.1f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Monto convenido:", style = MaterialTheme.typography.bodyMedium, color = LightGray)
                        Text(
                            "$${NumberFormat.getNumberInstance(Locale.US).format(finalPaymentValue)} COP",
                            color = PolishGreen,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (!isPayingState) {
                            TextButton(onClick = { showPaymentSheet = false }) {
                                Text("Volver", color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    isPayingState = true
                                    job?.id?.let { id ->
                                        viewModel.payAndCompleteJob(
                                            jobId = id,
                                            paymentMethod = "Fuera de la app",
                                            onResult = {
                                                isPayingState = false
                                                showPaymentSheet = false
                                                showReviewDialog = true
                                            },
                                            onFailure = { isPayingState = false }
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                modifier = Modifier.testTag("submit_gateway_payment")
                            ) {
                                Text("Confirmar y finalizar", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = PolishGreen, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Finalizando servicio...",
                            color = OffWhite,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Calificación del servicio: hoja homologada en todas las pantallas.
    if (showReviewDialog) {
        val targetName = if (activeRole == "CLIENT") {
            resolvedPeerName ?: job?.professionalName ?: "el profesional"
        } else {
            job?.clientName ?: "el cliente"
        }
        GalibuRatingSheet(
            title = if (activeRole == "CLIENT") "Calificar al profesional" else "Calificar al cliente",
            targetName = targetName,
            onDismissRequest = { showReviewDialog = false },
            onSubmit = { rating, comment ->
                job?.id?.let { id ->
                    viewModel.submitRating(id, rating.toFloat(), comment, activeRole == "CLIENT")
                }
                showReviewDialog = false
                onRated?.invoke()
            }
        )
    }

    // Professional Dialog to Confirm Finalizing & Requesting Payment
    if (showProFinalizeConfirm) {
        val finalPaymentValue = job?.finalPrice ?: job?.budgetMin ?: 20000.0
        ModalBottomSheet(
            onDismissRequest = { if (!isSavingState) showProFinalizeConfirm = false },
            containerColor = CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Finalizar Servicio",
                    fontWeight = FontWeight.Bold,
                    color = OffWhite,
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (!isSavingState) {
                    Text(
                        text = "¿Estás seguro de que has completado el servicio de ${job?.title ?: "labor técnica"}?",
                        color = OffWhite,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Al finalizar, el trabajo quedará como completado y podrás calificar al cliente. " +
                            "Recuerda que el pago de $${NumberFormat.getNumberInstance(Locale.US).format(finalPaymentValue)} COP " +
                            "se acuerda directamente con el cliente (efectivo, Nequi o transferencia).",
                        color = LightGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showProFinalizeConfirm = false }) {
                            Text("Cancelar", color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                isSavingState = true
                                job?.id?.let { id ->
                                    viewModel.finishService(
                                        jobId = id,
                                        stars = null,
                                        comment = null,
                                        onResult = {
                                            isSavingState = false
                                            showProFinalizeConfirm = false
                                            showReviewDialog = true
                                        },
                                        onFailure = { isSavingState = false }
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            modifier = Modifier.testTag("submit_pro_finalize")
                        ) {
                            Text("Confirmar y Terminar", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = PolishGreen, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Registrando entrega de servicio...",
                            color = OffWhite,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Código de verificación para iniciar el servicio desde el chat.
    if (showStartServiceCodeDialog) {
        val codeError by viewModel.startServiceError.collectAsState()
        ModalBottomSheet(
            onDismissRequest = {
                showStartServiceCodeDialog = false
                startServiceVerificationCode = ""
                viewModel.clearStartServiceError()
            },
            containerColor = CardSurface,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                    fontWeight = FontWeight.Bold,
                    color = OffWhite,
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Ingresa el código de verificación de 6 dígitos que el cliente te compartió.",
                    color = LightGray,
                    style = MaterialTheme.typography.bodySmall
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
                    placeholder = { Text("000000", color = LightGray) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = codeError != null,
                    supportingText = {
                        if (codeError != null) {
                            Text(text = codeError!!, color = ErrorRed, fontSize = 12.sp)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = OffWhite,
                        unfocusedTextColor = OffWhite,
                        focusedBorderColor = PolishBlue,
                        unfocusedBorderColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (startServiceVerificationCode.length == 6) {
                            job?.id?.let { id ->
                                viewModel.startService(id, startServiceVerificationCode) {
                                    showStartServiceCodeDialog = false
                                    startServiceVerificationCode = ""
                                    viewModel.clearStartServiceError()
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PolishGreen),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = startServiceVerificationCode.length == 6
                ) {
                    Text("Iniciar servicio", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showHireDialog) {
        ModalBottomSheet(
            onDismissRequest = { showHireDialog = false },
            containerColor = CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Contratar profesional",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall,
                    color = OffWhite
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Presupuesto propuesto (opcional). Déjalo vacío si prefieres que el profesional cotice.")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = hirePriceInput,
                    onValueChange = { hirePriceInput = it.filter { c -> c.isDigit() } },
                    placeholder = { Text("Ej: 80000") },
                    prefix = { Text("$ ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { showHireDialog = false }) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        val price = hirePriceInput.toDoubleOrNull() ?: 0.0
                        val j = job
                        if (j != null) {
                            onHireProfessional(j.id, price)
                        }
                        showHireDialog = false
                        hirePriceInput = ""
                    }) { Text("Contratar profesional") }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showHireConfirm) {
        val proName = job?.professionalName?.takeIf { it.isNotBlank() } ?: "este profesional"
        GalibuAlertDialog(
            title = "Contratar profesional",
            message = "¿Deseas contratar a $proName? Se cerrarán las demás postulaciones " +
                "de esta solicitud.",
            type = GalibuAlertType.INFO,
            confirmText = "Contratar profesional",
            dismissText = "Cancelar",
            onConfirm = {
                showHireConfirm = false
                job?.id?.let { viewModel.clientAcceptJob(it) }
            },
            onDismissRequest = { showHireConfirm = false }
        )
    }

    if (showRejectConfirm) {
        val proName = job?.professionalName?.takeIf { it.isNotBlank() } ?: "este profesional"
        GalibuAlertDialog(
            title = "Rechazar profesional",
            message = "¿Deseas rechazar la postulación de $proName? Su conversación se cerrará " +
                "(el historial queda visible) y tu solicitud seguirá abierta para otros " +
                "profesionales.",
            type = GalibuAlertType.WARNING,
            confirmText = "Rechazar",
            dismissText = "Cancelar",
            confirmColor = ErrorRed,
            onConfirm = {
                showRejectConfirm = false
                job?.id?.let { viewModel.rejectApplication(it) }
            },
            onDismissRequest = { showRejectConfirm = false }
        )
    }

    if (showRejectConsultConfirm) {
        GalibuAlertDialog(
            title = "Rechazar solicitud",
            message = "¿Deseas rechazar esta consulta? La conversación se cerrará y el cliente será notificado.",
            type = GalibuAlertType.WARNING,
            confirmText = "Rechazar",
            dismissText = "Cancelar",
            confirmColor = ErrorRed,
            onConfirm = {
                showRejectConsultConfirm = false
                job?.id?.let { viewModel.cancelJob(it, "El profesional rechazó la consulta") }
            },
            onDismissRequest = { showRejectConsultConfirm = false }
        )
    }
}
}