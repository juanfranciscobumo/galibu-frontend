package com.galibu.client.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.core.content.ContextCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HistoryToggleOff
import androidx.compose.material.icons.filled.Rocket
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.ChatBubble
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.galibu.client.R
import com.galibu.core.data.model.AppNotification
import com.galibu.core.ui.utils.capitalizeFirstLetter
import com.galibu.core.ui.utils.GpsFix
import com.galibu.core.ui.utils.getCurrentGpsLocation
import com.galibu.core.ui.utils.isDeviceLocationEnabled
import com.galibu.core.ui.utils.matchCatalogName
import com.galibu.core.data.remote.RatingDto
import com.galibu.core.data.model.ChatMessage
import com.galibu.core.data.model.JobRequest
import com.galibu.core.data.model.UserProfile
import com.galibu.core.data.model.hasMissingRequiredFields
import com.galibu.core.data.model.canSwitchToProfessional
import com.galibu.core.data.model.isDirectChat
import com.galibu.core.data.model.isWithinLastTwoWeeks
import com.galibu.core.data.model.normalizedEpochMs
import com.galibu.core.data.SyncScope
import com.galibu.core.data.AppGraph
import com.galibu.core.ui.components.CategoryBadge
import com.galibu.core.ui.components.ChatRequestMetaRow
import com.galibu.core.ui.components.CategoryIconCircle
import com.galibu.core.ui.components.CoachmarkAnchor
import com.galibu.core.ui.components.CoachmarkManager
import com.galibu.core.ui.components.CoachmarkOverlay
import com.galibu.core.ui.components.CoachmarkState
import com.galibu.core.ui.components.CoachmarkStep
import com.galibu.core.ui.components.coachmarkAnchor
import com.galibu.core.ui.components.CategorySingleSelectField
import com.galibu.core.ui.components.GalibuAlertDialog
import com.galibu.core.ui.components.GalibuAlertType
import com.galibu.core.ui.components.GalibuRatingSheet
import com.galibu.core.ui.components.PhotoSourceBottomSheet
import com.galibu.core.ui.components.PhotoCarousel
import com.galibu.core.ui.components.ProfilePhotoSourceBottomSheet
import com.galibu.core.ui.components.PasswordField
import com.galibu.core.ui.components.ProfileOverviewContent
import com.galibu.core.ui.components.RequestSummaryCard
import com.galibu.core.ui.components.UserPresenceBadge
import com.galibu.core.ui.components.ServiceCategoryTag
import com.galibu.core.ui.components.ImageViewerStyle
import com.galibu.core.ui.components.ZoomableImageUrl
import com.galibu.core.ui.components.rememberCameraCaptureLauncher
import com.galibu.core.ui.screens.ChatAndPaymentsScreen
import com.galibu.core.ui.viewmodels.SharedViewModel
import com.galibu.core.ui.theme.ErrorRed
import com.galibu.core.ui.theme.PolishBg
import com.galibu.core.ui.theme.PolishBlue
import com.galibu.core.ui.theme.PolishBorder
import com.galibu.core.ui.theme.PolishCard
import com.galibu.core.ui.theme.PolishDark
import com.galibu.core.ui.theme.PolishGreen
import com.galibu.core.ui.theme.PolishGrayText
import com.galibu.core.ui.theme.PolishIce
import com.galibu.core.ui.theme.PolishNavy
import com.galibu.core.ui.theme.Radius
import com.galibu.core.ui.theme.StatusAccepted
import com.galibu.core.ui.theme.StatusCancelled
import com.galibu.core.ui.theme.StatusCompleted
import com.galibu.core.ui.theme.StatusNegotiating
import com.galibu.core.ui.theme.StatusOpen
import com.galibu.client.ui.viewmodels.ClientViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class ProfessionalModel(
    val id: String,
    val name: String,
    val ratePerHour: String,
    val tags: List<String>,
    val description: String,
    val photoUrl: String?,
    val rating: Float,
    val serviceCount: Int,
    val location: String,
    val isOnline: Boolean = false,
    val verified: Boolean = true,
    val workCategory: String? = null,
    val municipality: String? = null,
    val department: String? = null,
    val address: String? = null,
    val hourlyRate: Double? = null,
    val memberSince: String = "",
    val workPhotos: String? = null,
    val workDescription: String? = null
)

fun decodeBase64ToBitmap(base64Str: String): Bitmap? {
    return try {
        val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
    } catch (e: Exception) {
        null
    }
}

/**
 * Coil no interpreta directamente las fotos guardadas como data URL base64.
 * Este helper las convierte a Bitmap antes de pasarlas a AsyncImage.
 */
fun decodePhotoModel(photoUrl: String?): Any? {
    if (photoUrl.isNullOrBlank()) return null
    if (!photoUrl.startsWith("data:image/")) return photoUrl
    return try {
        val base64Data = photoUrl.substringAfter("base64,")
            .trim()
            .replace(" ", "+")
            .replace("\n", "")
            .replace("\r", "")
        val decodedBytes = Base64.decode(base64Data, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size) ?: photoUrl
    } catch (e: Exception) {
        photoUrl
    }
}

private fun getGreeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when {
        hour in 0..11 -> "Buenos días"
        hour in 12..17 -> "Buenas tardes"
        else -> "Buenas noches"
    }
}

/** Texto de antigüedad para la tarjeta de un profesional postulado. */
fun formatApplicationAge(timestamp: Long): String {
    val ts = timestamp.normalizedEpochMs()
    val diff = (System.currentTimeMillis() - ts).coerceAtLeast(0)
    val minutes = diff / TimeUnit.MINUTES.toMillis(1)
    val hours = diff / TimeUnit.HOURS.toMillis(1)
    val days = diff / TimeUnit.DAYS.toMillis(1)
    return when {
        minutes < 1 -> "Se postuló hace un momento"
        minutes < 60 -> "Se postuló hace $minutes min"
        hours == 1L -> "Se postuló hace 1 hora"
        hours < 24 -> "Se postuló hace $hours horas"
        days == 1L -> "Se postuló hace 1 día"
        else -> "Se postuló hace $days días"
    }
}

fun formatTimestamp(timestamp: Long): String {
    val ts = timestamp.normalizedEpochMs()
    val now = System.currentTimeMillis()
    val diff = (now - ts).coerceAtLeast(0)
    return when {
        diff < TimeUnit.MINUTES.toMillis(1) -> "ahora"
        diff < TimeUnit.HOURS.toMillis(1) -> "hace ${diff / TimeUnit.MINUTES.toMillis(1)} min"
        diff < TimeUnit.DAYS.toMillis(1) -> "hace ${diff / TimeUnit.HOURS.toMillis(1)} h"
        diff < TimeUnit.DAYS.toMillis(7) -> "hace ${diff / TimeUnit.DAYS.toMillis(1)} d"
        else -> {
            val sdf = SimpleDateFormat("dd/MM/yy", Locale.getDefault())
            sdf.format(Date(ts))
        }
    }
}

private fun getCategoryColor(category: String): Color {
    return when (category.lowercase()) {
        "plomería", "plomeria" -> Color(0xFF2563EB)    // Blue-600
        "electricidad" -> Color(0xFF059669)              // Emerald-600
        "carpintería", "carpinteria" -> Color(0xFFD97706) // Amber-600
        "pintura" -> Color(0xFFDB2777)                   // Pink-600
        "albañilería", "albanileria" -> Color(0xFF4F46E5) // Indigo-600
        "jardinería", "jardineria" -> PolishGreen  // Green-600
        "cerrajería", "cerrajeria" -> PolishGrayText  // Slate-500
        "fumigación", "fumigacion" -> Color(0xFF7C3AED)  // Violet-600
        "mecánica", "mecanica" -> Color(0xFFDC2626)      // Red-600
        "limpieza" -> Color(0xFF0891B2)                  // Cyan-600
        "tecnología", "tecnologia" -> Color(0xFF2563EB)  // Blue-600
        else -> PolishBlue
    }
}

private fun getCategoryIcon(category: String): String {
    return when (category.lowercase()) {
        "plomería", "plomeria" -> "🔧"
        "electricidad" -> "⚡"
        "carpintería", "carpinteria" -> "🪚"
        "pintura" -> "🎨"
        "albañilería", "albanileria" -> "🧱"
        "jardinería", "jardineria" -> "🌿"
        "cerrajería", "cerrajeria" -> "🔑"
        "fumigación", "fumigacion" -> "🐛"
        "mecánica", "mecanica" -> "🔩"
        "limpieza" -> "🧹"
        "tecnología", "tecnologia" -> "💻"
        else -> "📋"
    }
}

private fun getCategoryEmoji(category: String): String {
    return when (category.lowercase()) {
        "plomería", "plomeria" -> "\uD83D\uDCA7"
        "electricidad" -> "⚡"
        "carpintería", "carpinteria" -> "\uD83D\uDD28"
        "pintura" -> "\uD83C\uDFA8"
        "albañilería", "albanileria" -> "\uD83E\uDDF1"
        "jardinería", "jardineria" -> "\uD83C\uDF3F"
        "cerrajería", "cerrajeria" -> "\uD83D\uDD11"
        "fumigación", "fumigacion" -> "\uD83D\uDD12"
        "mecánica", "mecanica" -> "\uD83D\uDD29"
        "limpieza" -> "\uD83E\uDDF9"
        "tecnología", "tecnologia" -> "\uD83D\uDCBB"
        else -> "\uD83D\uDCCB"
    }
}

private fun getStatusColor(status: String): Color {
    return when (status.uppercase()) {
        "OPEN", "ABIERTO" -> StatusOpen
        "NEGOTIATING", "NEGOCIANDO" -> StatusNegotiating
        "ACCEPTED", "ACEPTADO", "IN_PROGRESS", "EN_PROGRESO" -> StatusAccepted
        "COMPLETED", "COMPLETADO" -> StatusCompleted
        "CANCELLED", "CANCELADO" -> StatusCancelled
        "PENDING_RATING", "PENDIENTE_CALIFICACION" -> Color(0xFFFF9800)
        "PENDING", "PENDIENTE" -> Color(0xFFFF9800)
        else -> PolishGrayText
    }
}

private fun getStatusText(status: String): String {
    return when (status.uppercase()) {
        "OPEN", "ABIERTO" -> "Abierto"
        "NEGOTIATING", "NEGOCIANDO" -> "Negociando"
        "ACCEPTED", "ACEPTADO", "IN_PROGRESS", "EN_PROGRESO" -> "Trabajo en curso"
        "COMPLETED", "COMPLETADO" -> "Completado"
        "CANCELLED", "CANCELADO" -> "Cancelado"
        "PENDING_RATING", "PENDIENTE_CALIFICACION" -> "Por calificar"
        "PENDING", "PENDIENTE" -> "Pendiente"
        else -> status
    }
}

private fun formatCurrency(amount: Double): String {
    val formatter = java.text.NumberFormat.getCurrencyInstance(Locale("es", "CO"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}

private fun getRatingDistribution(reviews: List<Pair<Float, String>>): Map<Int, Int> {
    val distribution = mutableMapOf<Int, Int>()
    for (i in 1..5) {
        distribution[i] = reviews.count { it.first.toInt() == i }
    }
    return distribution
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ClientDashboardScreen(
    viewModel: ClientViewModel,
    pendingDetailJobId: String? = null,
    returnToInicioSignal: Int = 0,
    onPendingDetailConsumed: () -> Unit = {},
    onNavigateToChat: (String) -> Unit,
    onOpenChatFromDetail: (JobRequest, String) -> Unit = { _, chatId -> onNavigateToChat(chatId) },
    pendingProfessionalId: String? = null,
    onPendingProfessionalConsumed: () -> Unit = {},
    onOpenChatFromProfessional: (String, String) -> Unit = { _, chatId -> onNavigateToChat(chatId) },
    onNavigateToNotifications: () -> Unit,
    onSwitchRole: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val currentUser by viewModel.currentUser.collectAsState()
    val professionals by viewModel.professionals.collectAsState()
    var historyRatings by remember { mutableStateOf<List<com.galibu.core.data.remote.RatingDto>>(emptyList()) }
    // Arranca en true: evita que el Historial muestre "0.0 / 0" mientras
    // llegan las calificaciones del backend.
    var historyLoading by remember { mutableStateOf(true) }
    LaunchedEffect(currentUser?.id) {
        val uid = currentUser?.id ?: return@LaunchedEffect
        historyLoading = true
        try { historyRatings = viewModel.repository.getUserRatings(uid) } catch (e: Exception) { historyRatings = emptyList() }
        historyLoading = false
    }
    val allJobs by viewModel.allJobs.collectAsState()
    val openJobs by viewModel.openJobs.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val unreadNotificationsCount by viewModel.unreadNotificationsCount.collectAsState()
    val allChatMessages by viewModel.allChatMessages.collectAsState()
    val unreadCounts by viewModel.unreadCounts.collectAsState()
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
    val backendCatList by viewModel.backendCategories.collectAsState()
    val backendDeptList by viewModel.backendDepartments.collectAsState()

    // Interruptor global de coachmarks (monitor): se refresca sin bloquear la UI.
    LaunchedEffect(Unit) {
        try {
            CoachmarkManager.applyRemoteConfig(context, viewModel.repository.getPublicConfig())
        } catch (e: Exception) {
            // Sin conexión: se conserva el último valor conocido.
        }
    }

    // Coachmarks: anclas para elementos clave de cada pestaña
    val inicioPostJobAnchor = remember { CoachmarkAnchor() }
    val inicioCategoriesAnchor = remember { CoachmarkAnchor() }
    val profesionalesFilterAnchor = remember { CoachmarkAnchor() }
    val profesionalesCardAnchor = remember { CoachmarkAnchor() }
    val mensajesTabAnchor = remember { CoachmarkAnchor() }
    val historialTabAnchor = remember { CoachmarkAnchor() }
    val perfilTabAnchor = remember { CoachmarkAnchor() }
    val bottomNavAnchor = remember { CoachmarkAnchor() }

    // Estado de coachmarks por pantalla
    val inicioCoachmark = CoachmarkManager.rememberCoachmarkState("client_inicio")
    val profesionalesCoachmark = CoachmarkManager.rememberCoachmarkState("client_profesionales")
    val mensajesCoachmark = CoachmarkManager.rememberCoachmarkState("client_mensajes")
    val historialCoachmark = CoachmarkManager.rememberCoachmarkState("client_historial")
    val perfilCoachmark = CoachmarkManager.rememberCoachmarkState("client_perfil")

    var selectedTab by remember { mutableIntStateOf(0) }
    val requireCompletion by viewModel.requireProfileCompletion.collectAsState()
    val bypassProfileCompletion by viewModel.bypassProfileCompletion.collectAsState()
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showProfessionalDetail by remember { mutableStateOf(false) }
    var selectedProfessional by remember { mutableStateOf<ProfessionalModel?>(null) }
    var showJobDetail by remember { mutableStateOf(pendingDetailJobId != null) }
    var showSupportScreen by rememberSaveable { mutableStateOf(false) }
    var selectedJobDetail by remember { mutableStateOf<JobRequest?>(allJobs.find { it.id == pendingDetailJobId }) }
    BackHandler(enabled = showJobDetail) {
        showJobDetail = false
        selectedJobDetail = null
    }

    /** Cuando el cliente califica un servicio, vuelve al menú Inicio. */
    fun returnToInicioAfterRating() {
        selectedTab = 0
        showJobDetail = false
        showProfessionalDetail = false
        showSupportScreen = false
        selectedJobDetail = null
    }

    // Petición externa (p. ej. calificación desde el chat) para volver a Inicio.
    LaunchedEffect(returnToInicioSignal) {
        if (returnToInicioSignal > 0) returnToInicioAfterRating()
    }

    // Si la lista se actualiza (push o sondeo) y el detalle está abierto, el
    // detalle debe reflejar el mismo estado sin cerrarse ni quedar viejo.
    LaunchedEffect(allJobs, showJobDetail) {
        val id = selectedJobDetail?.id ?: return@LaunchedEffect
        if (showJobDetail) {
            allJobs.find { it.id == id }?.let { selectedJobDetail = it }
        }
    }

    LaunchedEffect(pendingDetailJobId, allJobs) {
        val id = pendingDetailJobId ?: return@LaunchedEffect
        val job = allJobs.find { it.id == id }
        if (job != null) {
            selectedJobDetail = job
            showJobDetail = true
            onPendingDetailConsumed()
        } else {
            // Si la solicitud del push ya no existe (o nunca llegó a Room), el
            // spinner del detalle no debe quedar bloqueando el Inicio.
            delay(8_000)
            if (selectedJobDetail == null) {
                showJobDetail = false
                onPendingDetailConsumed()
            }
        }
    }
    var showJobPostForm by remember { mutableStateOf(false) }
    var customCategories by remember { mutableStateOf<List<String>>(emptyList()) }
    var showRatingDialog by remember { mutableStateOf(false) }
    var ratingJobId by remember { mutableStateOf("") }
    var showCancelJobDialog by remember { mutableStateOf(false) }
    var cancelJobId by remember { mutableStateOf("") }
    var showNotificationsPanel by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showChangePassword by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showActivateProfessional by remember { mutableStateOf(false) }
    // Aviso verde del perfil tras cambiar la contraseña (igual que en la app profesional).
    var passwordSuccessMessage by remember { mutableStateOf<String?>(null) }

    // Completado forzoso tras Google: ir a Perfil, abrir edición y bloquear
    // el resto hasta guardar todos los campos obligatorios.
    LaunchedEffect(requireCompletion, currentUser, bypassProfileCompletion) {
        if (bypassProfileCompletion) {
            selectedTab = 0
            showEditProfile = false
            viewModel.setRequireProfileCompletion(false)
            return@LaunchedEffect
        }
        if (requireCompletion) {
            selectedTab = 4
            showEditProfile = true
            val user = currentUser
            if (user != null && !user.hasMissingRequiredFields()) {
                viewModel.setRequireProfileCompletion(false)
            }
        }
    }

    val categories = remember(backendCatList) {
        if (backendCatList.isNotEmpty()) {
            backendCatList.map { it.name }
        } else {
            listOf(
                "Plomería", "Electricidad", "Carpintería", "Pintura",
                "Albañilería", "Jardinería", "Cerrajería", "Fumigación"
            )
        }
    }

    val departmentsAndMunicipalities = remember(backendDeptList) {
        if (backendDeptList.isNotEmpty()) {
            backendDeptList.map { it.name to it.municipalities }
        } else {
            listOf(
                "Antioquia" to listOf("Medellín", "Envigado", "Bello", "Rionegro"),
                "Bogotá D.C." to listOf("Bogotá"),
                "Valle del Cauca" to listOf("Cali", "Palmira", "Yumbo", "Jamundí"),
                "Atlántico" to listOf("Barranquilla", "Soledad", "Puerto Colombia"),
                "Santander" to listOf("Bucaramanga", "Floridablanca", "Girón")
            )
        }
    }


    val professionalModels = remember(professionals) {
        professionals.filter {
            (it.role.equals("PROFESSIONAL", ignoreCase = true) || it.role.equals("BOTH", ignoreCase = true)) &&
                // Una cuenta BOTH sin categoría todavía no ha completado su perfil
                // profesional (p. ej. un cliente que abrió la app profesional y salió).
                !it.workCategory.isNullOrBlank()
        }.map { profile ->
            ProfessionalModel(
                id = profile.id,
                name = profile.name,
                ratePerHour = profile.hourlyRate?.let { formatCurrency(it) } ?: "A convenir",
                tags = listOfNotNull(
                    profile.workCategory,
                    profile.department
                ),
                description = "Especialista en ${profile.workCategory ?: "servicios generales"}",
                photoUrl = profile.profilePhotoUrl,
                rating = profile.rating?.toFloat() ?: 0f,
                serviceCount = profile.completedJobs ?: 0,
                location = "${profile.municipality ?: ""}, ${profile.department ?: ""}".trim().trimEnd(','),
                isOnline = false,
                verified = profile.isVerified ?: false,
                workCategory = profile.workCategory,
                municipality = profile.municipality,
                department = profile.department,
                address = profile.address,
                hourlyRate = profile.hourlyRate,
                memberSince = "",
                workPhotos = profile.workPhotos,
                workDescription = profile.workDescription
            )
        }
    }

    val filteredProfessionals = remember(professionalModels, selectedCategory) {
        // workCategory guarda varias categorías unidas con ", " (registro y
        // upgrade multiselección): se compara por token, no el texto completo,
        // o casi ningún profesional coincide con el filtro.
        val wanted = selectedCategory?.trim()?.lowercase()
        professionalModels.filter { pro ->
            wanted.isNullOrEmpty() || pro.workCategory
                ?.split(",")
                ?.any { it.trim().lowercase() == wanted } == true
        }
    }

    // Volver desde el chat abierto en el detalle del profesional: se restaura
    // ese detalle en lugar de dejar al cliente en el Inicio.
    LaunchedEffect(pendingProfessionalId, professionalModels) {
        val id = pendingProfessionalId ?: return@LaunchedEffect
        val professional = professionalModels.find { it.id == id } ?: return@LaunchedEffect
        selectedProfessional = professional
        selectedTab = 1
        showProfessionalDetail = true
        onPendingProfessionalConsumed()
    }

    val professionalPhotoMap = remember(professionals) {
        professionals.associate { it.id to it.profilePhotoUrl }
    }

    val clientJobs = remember(allJobs, currentUser) {
        allJobs.filter { it.clientId == currentUser?.id }
    }

    // Escucha inicial de mis chats activos al entrar al dashboard.
    // Los mensajes nuevos llegan por push FCM; al abrir un chat específico
    // se hace pull inmediato de ese hilo (ver ChatAndPaymentsScreen).
    val myActiveChatIds = remember(allJobs, currentUser) {
        allJobs.filter { job ->
            job.clientId == currentUser?.id &&
                job.status.uppercase() !in listOf("COMPLETED", "COMPLETADO", "CANCELLED", "CANCELADO")
        }.map { it.id }
    }
    LaunchedEffect(myActiveChatIds) {
        if (myActiveChatIds.isNotEmpty()) {
            viewModel.pullChatsForJobs(myActiveChatIds)
        }
    }
    // El colector de sincronización vive mientras dura la pantalla: si la lista
    // de chats activos cambia, se usa siempre la versión más reciente.
    val activeChatIdsState = rememberUpdatedState(myActiveChatIds)

    // Contador del menú: mensajes sin leer de conversaciones activas, tomados
    // del backend (autoritativo) para no depender de que el hilo esté en Room.
    val unreadChatCount = remember(myActiveChatIds, unreadCounts) {
        myActiveChatIds.sumOf { unreadCounts[it] ?: 0 }
    }

    // Permiso de notificaciones del sistema (Android 13+) para las push de ofertas.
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

    val acceptedJobs = clientJobs.filter {
        it.status.uppercase() in listOf("ACCEPTED", "ACEPTADO", "IN_PROGRESS", "EN_PROGRESO")
    }

    val pendingRatingJobs = clientJobs.filter {
        it.status.uppercase() in listOf("PENDING_RATING", "PENDIENTE_CALIFICACION")
    }

    // Al entrar se sincroniza el estado real de las solicitudes (por ejemplo,
    // cuando el profesional finaliza el servicio mientras el cliente estaba fuera).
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
            0 -> viewModel.refreshMyJobs(force = true)
            1 -> viewModel.refreshProfessionals()
            2 -> {
                viewModel.refreshMyJobs(force = true)
                viewModel.refreshUnreadCounts()
            }
        }
    }

    // Refresco dirigido por cambios reales del backend. El sondeo de AppGraph
    // solo avisa cuando la versión cambió; aquí se actualiza únicamente la
    // pantalla que el usuario está viendo.
    LaunchedEffect(currentUser?.id) {
        if (currentUser == null) return@LaunchedEffect
        AppGraph.syncEvents.collect { scope ->
            when (scope) {
                SyncScope.JOBS -> {
                    // Inicio y Mensajes se alimentan de la lista de solicitudes;
                    // el detalle abierto también debe reflejar el cambio.
                    if (showJobDetail || selectedTab == 0 || selectedTab == 2) {
                        viewModel.refreshMyJobs(force = true)
                    }
                    // Historial: una nueva calificación debe aparecer sin salir.
                    if (selectedTab == 3) {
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
                    if (selectedTab == 2) {
                        viewModel.refreshChatsForJobs(activeChatIdsState.value)
                    }
                }
                SyncScope.PROFESSIONALS -> {
                    if (selectedTab == 1) viewModel.refreshProfessionals()
                }
                SyncScope.PROFILE -> viewModel.refreshMe()
            }
        }
    }

    Scaffold(
        topBar = { },
        bottomBar = {
            NavigationBar(
                selectedTab,
                { if (!requireCompletion) selectedTab = it },
                unreadMessages = unreadChatCount,
                navAnchor = bottomNavAnchor
            )
        },
        containerColor = PolishBg,
        // El Scaffold de MainActivity ya aplica los insets del sistema; si este
        // Scaffold interno los vuelve a aplicar, el encabezado queda ~24 dp más
        // abajo que en la app profesional. Se anulan para homologar la altura.
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> InicioTab(
                    currentUser = currentUser,
                    viewModel = viewModel,
                    categories = categories,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it },
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    clientJobs = clientJobs,
                    unreadCounts = unreadCounts,
                    onJobClick = { job ->
                        viewModel.selectJob(job.id)
                        onNavigateToChat(job.id)
                    },
                    onViewJobDetail = { job ->
                        selectedJobDetail = job
                        showJobDetail = true
                    },
                    onRateClick = { jobId ->
                        ratingJobId = jobId
                        showRatingDialog = true
                    },
                    onNotificationsClick = { onNavigateToNotifications() },
                    unreadNotifications = unreadNotificationsCount,
                    onPostJob = { showJobPostForm = true },
                    professionalPhotoMap = professionalPhotoMap,
                    postJobAnchor = inicioPostJobAnchor,
                    categoriesAnchor = inicioCategoriesAnchor
                )
                1 -> ProfesionalesTab(
                    viewModel = viewModel,
                    professionals = filteredProfessionals,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it },
                    categories = categories,
                    onProfessionalClick = { pro ->
                        selectedProfessional = pro
                        showProfessionalDetail = true
                    },
                    filterAnchor = profesionalesFilterAnchor,
                    cardAnchor = profesionalesCardAnchor
                )
                2 -> MensajesTab(
                    viewModel = viewModel,
                    clientJobs = allJobs.filter { it.clientId == currentUser?.id },
                    currentUserId = currentUser?.id,
                    unreadCounts = unreadCounts,
                    peerPhotoUrls = professionalPhotoMap,
                    onChatClick = { job ->
                        viewModel.selectJob(job.id)
                        onNavigateToChat(job.id)
                    },
                    tabAnchor = mensajesTabAnchor
                )
                3 -> HistorialTab(
                    ratings = historyRatings,
                    isLoading = historyLoading,
                    tabAnchor = historialTabAnchor
                )
                4 -> PerfilTab(
                    currentUser = currentUser,
                    onEditProfile = {
                        passwordSuccessMessage = null
                        showEditProfile = true
                    },
                    onChangePassword = {
                        passwordSuccessMessage = null
                        if (currentUser?.authProvider == "GOOGLE") {
                            viewModel.showInfo(
                                "Tu cuenta está vinculada a Google. " +
                                    "Cambia tu contraseña desde tu cuenta de Google."
                            )
                        } else {
                            showChangePassword = true
                        }
                    },
                    onDeleteAccount = { showDeleteAccountDialog = true },
                    onLogout = { showLogoutDialog = true },
                    onSupport = { showSupportScreen = true },
                    onSwitchRole = onSwitchRole,
                    onActivateProfessional = { showActivateProfessional = true },
                    successMessage = passwordSuccessMessage,
                    onDismissSuccess = { passwordSuccessMessage = null },
                    tabAnchor = perfilTabAnchor
                )
            }
        }
    }

    // Coachmark overlay: se muestra sobre todo el contenido (incluyendo bottom bar)
    // Solo el coachmark de la pestaña activa o el de navegación global.
    CoachmarkOverlay(
        steps = when (selectedTab) {
            0 -> if (inicioCoachmark.shouldShow.value) listOf(
                CoachmarkStep.simple(
                    title = "Publica tu primer trabajo",
                    body = "Pulsa el botón «+» para crear una solicitud y recibir cotizaciones de profesionales cercanos.",
                    actionLabel = "Siguiente"
                ),
                CoachmarkStep.simple(
                    title = "Filtra por categoría",
                    body = "Desliza las categorías para ver solo los profesionales que buscas.",
                    actionLabel = "Entendido"
                )
            ) else emptyList()
            1 -> if (profesionalesCoachmark.shouldShow.value) listOf(
                CoachmarkStep.simple(
                    title = "Filtra profesionales",
                    body = "Usa los chips de categoría para acotar la lista a lo que necesitas.",
                    actionLabel = "Siguiente"
                ),
                CoachmarkStep.simple(
                    title = "Solicita servicio",
                    body = "Toca «Solicitar servicio» en la tarjeta de un profesional para enviarle tu trabajo.",
                    actionLabel = "Entendido"
                )
            ) else emptyList()
            2 -> if (mensajesCoachmark.shouldShow.value) listOf(
                CoachmarkStep.simple(
                    title = "Tus conversaciones",
                    body = "Aquí verás todos tus chats con profesionales. Toca uno para abrirlo y responder.",
                    actionLabel = "Entendido"
                )
            ) else emptyList()
            3 -> if (historialCoachmark.shouldShow.value) listOf(
                CoachmarkStep.simple(
                    title = "Historial de servicios",
                    body = "Servicios completados, calificaciones dadas y recibidas. Tu reputación se construye aquí.",
                    actionLabel = "Entendido"
                )
            ) else emptyList()
            4 -> if (perfilCoachmark.shouldShow.value) listOf(
                CoachmarkStep.simple(
                    title = "Tu perfil y ajustes",
                    body = "Edita tu foto, cambia de modo (cliente/profesional), gestiona tu suscripción y accede a soporte.",
                    actionLabel = "Entendido"
                )
            ) else emptyList()
            else -> emptyList()
        },
        state = when (selectedTab) {
            0 -> inicioCoachmark
            1 -> profesionalesCoachmark
            2 -> mensajesCoachmark
            3 -> historialCoachmark
            4 -> perfilCoachmark
            else -> CoachmarkManager.rememberCoachmarkState("client_dummy")
        }
    ) {}

    // Coachmark global de navegación (se muestra una sola vez al abrir la app por primera vez)
    val navCoachmark = CoachmarkManager.rememberCoachmarkState("client_nav")
    CoachmarkOverlay(
        steps = if (navCoachmark.shouldShow.value) listOf(
            CoachmarkStep.simple(
                title = "Navega por la app",
                body = "La barra inferior te lleva a Inicio, Profesionales, Mensajes, Historial y Perfil. Cambia de pestaña cuando quieras.",
                actionLabel = "Empezar"
            )
        ) else emptyList(),
        state = navCoachmark
    ) {}

    if (showSupportScreen) {
        com.galibu.core.ui.screens.SupportScreen(
            viewModel = viewModel,
            onBack = { showSupportScreen = false }
        )
    }

    if (showProfessionalDetail && selectedProfessional != null) {
        ProfessionalDetailScreen(
            professional = selectedProfessional!!,
            viewModel = viewModel,
            onBack = { showProfessionalDetail = false },
            onHire = { pro, offeredPrice ->
                viewModel.createJobRequest(
                    category = pro.workCategory ?: "General",
                    title = "Servicio de ${pro.workCategory ?: "General"}",
                    description = "Solicitud de servicio para ${pro.workCategory ?: "servicios generales"}",
                    budget = offeredPrice,
                    address = currentUser?.address ?: "",
                    department = currentUser?.department ?: "",
                    municipality = currentUser?.municipality ?: "",
                    professionalId = pro.id,
                    professionalName = pro.name,
                    source = "DIRECTORY",
                    onSuccess = {
                        viewModel.showSuccess("Solicitud de cotización enviada")
                        showProfessionalDetail = false
                    },
                    onError = { msg ->
                        viewModel.showAlert("No se pudo contratar", msg, true)
                    }
                )
            },
            onChat = { pro ->
                viewModel.startChatWithProfessional(
                    proId = pro.id,
                    proName = pro.name,
                    proSpecialty = pro.workCategory ?: "",
                    direct = true,
                    onStarted = { chatId ->
                        viewModel.selectJob(chatId)
                        onOpenChatFromProfessional(pro.id, chatId)
                    }
                )
                showProfessionalDetail = false
            }
        )
    }

    if (pendingDetailJobId != null && selectedJobDetail == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PolishBlue)
        }
    }

    if (showJobDetail && selectedJobDetail != null) {
        val job = selectedJobDetail!!
        val applications = remember(selectedJobDetail, allJobs) {
            if (job.parentJobId == null) {
                allJobs.filter {
                    it.parentJobId == job.id &&
                        it.status.uppercase() in listOf("NEGOTIATING", "NEGOCIANDO")
                }
            } else {
                emptyList()
            }
        }
        ClientJobDetailScreen(
            job = job,
            applications = applications,
            viewModel = viewModel,
            allMessages = allChatMessages,
            professionalPhotoUrl = professionals.find { it.id == job.professionalId }?.profilePhotoUrl,
            professionalWorkPhotos = professionals.find { it.id == job.professionalId }?.workPhotos,
            unreadCounts = unreadCounts,
            onBack = { showJobDetail = false },
            onCancel = {
                viewModel.cancelJob(job.id, "Cancelada por el cliente") {
                    showJobDetail = false
                }
            },
            onRate = {
                ratingJobId = job.id
                showRatingDialog = true
            },
            onRated = { returnToInicioAfterRating() },
            onOpenChat = { chatId -> onOpenChatFromDetail(job, chatId) }
        )
    }

    if (showJobPostForm) {
        JobPostForm(
            currentUser = currentUser,
            categories = categories,
            customCategories = customCategories,
            onCustomCategoryAdded = { category ->
                if (customCategories.none { it.equals(category, ignoreCase = true) }) {
                    customCategories = customCategories + category
                }
            },
            departmentsAndMunicipalities = departmentsAndMunicipalities,
            onDismiss = { showJobPostForm = false },
            onShowError = { message -> viewModel.showError(message) },
            onSubmit = { category, title, description, budget, address, department, municipality, suggestedPrice, photos, onError, onSuccess ->
                viewModel.createJobRequest(
                    category = category,
                    title = title,
                    description = description,
                    budget = budget,
                    address = address,
                    department = department,
                    municipality = municipality,
                    suggestedPrice = suggestedPrice,
                    photos = photos,
                    onError = onError,
                    onSuccess = onSuccess
                )
            }
        )
    }

    if (showRatingDialog && ratingJobId.isNotEmpty()) {
        val ratingProfessionalName = allJobs
            .firstOrNull { it.id == ratingJobId }
            ?.professionalName
            .orEmpty()
        RatingDialog(
            jobId = ratingJobId,
            professionalName = ratingProfessionalName,
            onDismiss = {
                showRatingDialog = false
                ratingJobId = ""
            },
            onSubmit = { rating, review ->
                viewModel.submitRating(
                    jobId = ratingJobId,
                    rating = rating.toFloat(),
                    review = review,
                    isClientRating = true
                )
                showRatingDialog = false
                ratingJobId = ""
                returnToInicioAfterRating()
            }
        )
    }

    if (showCancelJobDialog && cancelJobId.isNotEmpty()) {
        CancelJobDialog(
            onDismiss = {
                showCancelJobDialog = false
                cancelJobId = ""
            },
            onConfirm = { reason ->
                viewModel.cancelJob(
                    jobId = cancelJobId,
                    reason = reason,
                    onComplete = {
                        showCancelJobDialog = false
                        cancelJobId = ""
                        viewModel.showSuccess("Trabajo cancelado")
                    }
                )
            }
        )
    }

    if (showEditProfile) {
        EditProfileScreen(
            currentUser = currentUser,
            departmentsAndMunicipalities = departmentsAndMunicipalities,
            onDismiss = { if (!requireCompletion) showEditProfile = false },
            isForced = requireCompletion,
            onError = { message -> viewModel.showError(message) },
            onSave = { name, department, municipality, address, photo ->
                viewModel.updateProfile(
                    name = name,
                    workCategory = currentUser?.workCategory,
                    profilePhotoUrl = photo,
                    department = department,
                    municipality = municipality,
                    address = address
                )
                showEditProfile = false
                viewModel.showSnackbar("Información actualizada exitosamente")
            }
        )
    }

    // Cambiar contraseña: pantalla completa (homologada con el perfil profesional).
    if (showChangePassword) {
        ChangePasswordScreen(
            onDismiss = { showChangePassword = false },
            onError = { message -> viewModel.showError(message) },
            onSubmit = { current, newPassword, onResult ->
                viewModel.changePassword(current, newPassword) { errorMsg ->
                    if (errorMsg == null) {
                        showChangePassword = false
                        passwordSuccessMessage = "La contraseña ha sido cambiada exitosamente"
                    }
                    onResult(errorMsg)
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        GalibuAlertDialog(
            title = "¿Eliminar tu Cuenta de Bues App?",
            message = "Tu cuenta se desactivará durante 30 días. Si vuelves a iniciar sesión con tu correo y contraseña dentro de ese plazo, se reactivará y conservarás tu historial, calificaciones y saldo. Si no lo haces, eliminaremos tus datos personales y fotos; el historial de servicios compartido se conservará de forma anónima para la otra persona. ¿Deseas continuar?",
            type = GalibuAlertType.ERROR,
            confirmText = "Eliminar",
            dismissText = "Cancelar",
            confirmColor = Color(0xFFEF4444),
            onConfirm = {
                showDeleteAccountDialog = false
                viewModel.deleteAccount { error ->
                    if (error != null) {
                        viewModel.showAlert("No se pudo eliminar la cuenta", error, true)
                    }
                }
            },
            onDismissRequest = { showDeleteAccountDialog = false }
        )
    }

    // Cerrar sesión: confirmación previa (igual que en la app profesional).
    if (showLogoutDialog) {
        GalibuAlertDialog(
            title = "¿Cerrar Sesión?",
            message = "¿Estás seguro de que deseas cerrar tu sesión en Bues App?",
            type = GalibuAlertType.WARNING,
            confirmText = "Cerrar sesión",
            dismissText = "Cancelar",
            confirmColor = Color(0xFFEF4444),
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout()
            },
            onDismissRequest = { showLogoutDialog = false }
        )
    }

    // Upgrade explícito (Cliente): pantalla completa para activar la capacidad
    // profesional (categoría obligatoria, tarifa opcional y fotos de trabajos).
    if (showActivateProfessional) {
        com.galibu.core.ui.screens.ActivateProfessionalScreen(
            viewModel = viewModel,
            suggestions = categories,
            onBack = { showActivateProfessional = false },
            onActivated = {
                showActivateProfessional = false
                viewModel.showSuccess("¡Ya eres profesional! Completa tu perfil para recibir solicitudes.")
                onSwitchRole()
            }
        )
    }

}

@Composable
fun NavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    unreadMessages: Int = 0,
    navAnchor: CoachmarkAnchor? = null
) {
    // Ícono relleno cuando la pestaña está seleccionada y de contorno cuando no
    // (convención actual de Material 3). Pair = (seleccionado, no seleccionado).
    val tabs = listOf(
        Triple("Inicio", Icons.Default.Home to Icons.Outlined.Home, "home"),
        Triple("Profesionales", Icons.Default.Store to Icons.Outlined.Store, "professionals"),
        Triple("Mensajes", Icons.Default.ChatBubble to Icons.Outlined.ChatBubble, "messages"),
        Triple("Historial", Icons.Default.History to Icons.Outlined.History, "history"),
        Triple("Perfil", Icons.Default.Person to Icons.Outlined.Person, "profile")
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, PolishBorder, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .coachmarkAnchor(navAnchor ?: CoachmarkAnchor())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 80.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, (title, iconPair, _) ->
                val isSelected = selectedTab == index
                val color = if (isSelected) PolishBlue else PolishGrayText
                val weight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                val icon = if (isSelected) iconPair.first else iconPair.second

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTabSelected(index) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Línea superior azul del tab activo (se reserva el espacio siempre).
                    Box(
                        modifier = Modifier
                            .size(28.dp, 3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isSelected) PolishBlue else Color.Transparent)
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    // Icono homologado con profesional + contador legible dentro del tab.
                    Box(
                        modifier = Modifier.size(30.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = color,
                            modifier = Modifier.size(24.dp)
                        )
                        if (title == "Mensajes" && unreadMessages > 0) {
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
                                    text = if (unreadMessages > 9) "9+" else "$unreadMessages",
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
                        text = title,
                        color = color,
                        fontSize = 10.sp,
                        fontWeight = weight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun MensajesTab(
    viewModel: ClientViewModel,
    clientJobs: List<JobRequest>,
    currentUserId: String?,
    unreadCounts: Map<String, Int> = emptyMap(),
    peerPhotoUrls: Map<String, String?> = emptyMap(),
    onChatClick: (JobRequest) -> Unit,
    tabAnchor: CoachmarkAnchor? = null
) {
    val allMessages by viewModel.allChatMessages.collectAsState()

    // Conversaciones: solicitudes activas con profesional asignado, hilos directos
    // de chat, o solicitudes con mensajes (el pro puede escribir antes de ofertar).
    val jobsWithMessages = remember(allMessages) { allMessages.map { it.jobId }.toSet() }
    val chatJobs = remember(clientJobs, currentUserId, jobsWithMessages, unreadCounts) {
        clientJobs.filter { job ->
            job.clientId == currentUserId &&
                (!job.professionalId.isNullOrEmpty() || job.isDirectChat() ||
                    job.id in jobsWithMessages || (unreadCounts[job.id] ?: 0) > 0) &&
                job.status.uppercase() !in listOf("COMPLETED", "COMPLETADO", "CANCELLED", "CANCELADO")
        }
    }
    // La escucha en vivo la mantiene el dashboard (cubre también abiertas sin asignar).

    val sortedJobs = remember(chatJobs, allMessages) {
        chatJobs.sortedByDescending { job ->
            allMessages.filter { it.jobId == job.id }.maxOfOrNull { it.timestamp } ?: job.createdAt
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Mensajes",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = PolishDark,
            modifier = Modifier.coachmarkAnchor(tabAnchor ?: CoachmarkAnchor())
        )
        if (sortedJobs.isNotEmpty()) {
            Text(
                text = "${sortedJobs.size} ${if (sortedJobs.size == 1) "conversación activa" else "conversaciones activas"}",
                fontSize = 14.sp,
                color = PolishGrayText,
                modifier = Modifier.padding(top = 1.dp)
            )
        }

        if (sortedJobs.isEmpty()) {
            // Mismo estado vacío que la app profesional: sin tarjeta, con ícono azul.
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
                        .background(PolishBlue.copy(alpha = 0.05f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null,
                        tint = PolishBlue,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Sin conversaciones activas",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = PolishDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Aquí aparecerán tus chats presenciales con profesionales.",
                    fontSize = 13.sp,
                    color = PolishGrayText,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            sortedJobs.forEach { job ->
                val jobMessages = remember(allMessages, job.id) {
                    allMessages.filter { it.jobId == job.id }
                }
                val lastMsg = remember(jobMessages) { jobMessages.maxByOrNull { it.timestamp } }
                val unread = unreadCounts[job.id] ?: 0
                val peerName = job.professionalName?.takeIf { it.isNotBlank() }
                    ?: jobMessages.filter { it.senderId != currentUserId }
                        .maxByOrNull { it.timestamp }?.senderName?.takeIf { it.isNotBlank() }
                    ?: "Chat de servicio"
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, PolishBorder, RoundedCornerShape(16.dp))
                        .clickable { onChatClick(job) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val peerPhotoUrl = job.professionalId?.let { peerPhotoUrls[it] }
                        if (peerPhotoUrl != null) {
                            ZoomableImageUrl(
                                url = peerPhotoUrl,
                                contentDescription = peerName,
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
                                    .background(PolishBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = peerName.trim().take(2).uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = peerName,
                                    color = PolishDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (unread > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE53935)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (unread > 9) "9+" else "$unread",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Activo",
                                        color = PolishGreen,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            ChatRequestMetaRow(
                                category = job.category,
                                isDirect = job.isDirectChat() ||
                                    (job.source ?: "PUBLISH") == "DIRECTORY"
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = lastMsg?.text?.takeIf { it.isNotBlank() }
                                    ?: job.title.takeIf { it.isNotBlank() } ?: job.category,
                                color = if (unread > 0) PolishDark else PolishGrayText,
                                fontSize = 13.sp,
                                fontWeight = if (unread > 0) FontWeight.SemiBold else FontWeight.Normal,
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

@Composable
fun HistorialTab(
    ratings: List<RatingDto>,
    isLoading: Boolean = false,
    tabAnchor: CoachmarkAnchor? = null
) {
    val total = ratings.size
    val avg = if (ratings.isNotEmpty()) ratings.map { it.stars }.average() else 0.0
    val last20 = ratings.take(20)
    val dateFmt = remember { java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale("es", "CO")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Historial",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = PolishDark,
            modifier = Modifier.coachmarkAnchor(tabAnchor ?: CoachmarkAnchor())
        )
        if (isLoading) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Cargando calificaciones...",
                fontSize = 14.sp,
                color = PolishGrayText
            )
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PolishBlue)
            }
            return@Column
        }
        if (ratings.isEmpty()) {
            // Vacío: mismo estilo que Mensajes sin conversaciones, con ícono
            // de historial y sin contadores ni tarjetas de resumen.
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
                        .background(PolishBlue.copy(alpha = 0.05f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = PolishBlue,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Aún no tienes calificaciones",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = PolishDark,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tus calificaciones aparecerán aquí.",
                    fontSize = 13.sp,
                    color = PolishGrayText,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(80.dp))
            return@Column
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$total calificaciones recibidas",
            fontSize = 14.sp,
            color = PolishGrayText
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, PolishBorder),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Promedio", fontSize = 12.sp, color = PolishGrayText, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(String.format(Locale.US, "%.1f", avg), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PolishDark)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row {
                        (1..5).forEach { i ->
                            Icon(Icons.Default.Star, contentDescription = null, tint = if (i <= avg.toInt()) Color(0xFFF59E0B) else PolishBorder, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, PolishBorder),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Calificaciones", fontSize = 12.sp, color = PolishGrayText, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$total", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PolishDark)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("comentarios", fontSize = 12.sp, color = PolishGrayText)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "ÚLTIMAS CALIFICACIONES",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = PolishGrayText,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

            last20.forEach { rating ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, PolishBorder),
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
                                color = PolishGrayText
                            )
                        }
                        if (!rating.comment.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = rating.comment ?: "",
                                fontSize = 13.sp,
                                color = PolishDark
                            )
                        }
                    }
                }
            }
            if (ratings.size > 20) {
                Text(
                    text = "Mostrando las 20 más recientes de $total",
                    fontSize = 12.sp,
                    color = PolishGrayText,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        Spacer(modifier = Modifier.height(80.dp))
    }
}
@Composable
private fun HistorialStarsRow(stars: Float) {
    Row {
        (1..5).forEach { i ->
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = if (i <= stars.toInt()) Color(0xFFF59E0B) else PolishBorder,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}


/**
 * Una solicitud terminada sigue en Inicio mientras falte la finalización
 * (calificación) del cliente o del profesional. Solo desaparece cuando ambas
 * partes ya cerraron el servicio.
 */
private fun JobRequest.isVisibleOnClientHome(): Boolean {
    val normalized = status.uppercase()
    if (parentJobId != null) {
        // Postulaciones: solo la elegida se comporta como trabajo activo. Las
        // que siguen en negociación se ven dentro de "Ver postulaciones".
        return when (normalized) {
            "ACCEPTED", "ACEPTADO", "IN_PROGRESS", "EN_PROGRESO",
            "PENDING_RATING", "PENDIENTE_CALIFICACION" -> true
            "COMPLETED", "COMPLETADO" ->
                clientRatingOfPro == null || proRatingOfClient == null
            else -> false
        }
    }
    // La publicación padre desaparece cuando ya se eligió profesional o cerró.
    if (normalized in listOf("ASSIGNED", "CLOSED", "CANCELLED", "CANCELADO")) return false
    if (normalized in listOf("COMPLETED", "COMPLETADO")) {
        return clientRatingOfPro == null || proRatingOfClient == null
    }
    return true
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InicioTab(
    currentUser: UserProfile?,
    viewModel: SharedViewModel,
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    clientJobs: List<JobRequest>,
    unreadCounts: Map<String, Int> = emptyMap(),
    onJobClick: (JobRequest) -> Unit,
    onViewJobDetail: (JobRequest) -> Unit = {},
    onRateClick: (String) -> Unit = {},
    onNotificationsClick: () -> Unit,
    unreadNotifications: Int = 0,
    onPostJob: () -> Unit = {},
    professionalPhotoMap: Map<String, String?> = emptyMap(),
    postJobAnchor: CoachmarkAnchor? = null,
    categoriesAnchor: CoachmarkAnchor? = null
) {
    val greeting = remember { getGreeting() }
    val firstName = currentUser?.name?.split(" ")?.firstOrNull() ?: "Usuario"

    val applicationsByParent = remember(clientJobs) {
        clientJobs
            .filter {
                !it.parentJobId.isNullOrBlank() &&
                    it.status.uppercase() in listOf("NEGOTIATING", "NEGOCIANDO")
            }
            .groupBy { it.parentJobId!! }
    }

    val activeJobs = clientJobs.filter { it.isVisibleOnClientHome() }
    val totalJobs = activeJobs.size
    val inProgressJobs = activeJobs.count {
        it.status.uppercase() in listOf("IN_PROGRESS", "EN_PROGRESO")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "\u00A1Hola, $firstName!",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = PolishGrayText
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(PolishBlue.copy(alpha = 0.1f))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Clientes",
                                color = PolishBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Solicitudes",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PolishDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Gestiona tus solicitudes",
                        fontSize = 14.sp,
                        color = PolishGrayText,
                        lineHeight = 20.sp
                    )
                }
                Row(
                    modifier = Modifier.align(Alignment.Top),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF1F5F9))
                                .clickable { onNotificationsClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = "Notificaciones",
                                tint = PolishDark,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        if (unreadNotifications > 0) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE53935))
                                    .align(Alignment.TopEnd),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (unreadNotifications > 9) "9+" else "$unreadNotifications",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (totalJobs > 0) {
                Button(
                    onClick = onPostJob,
                    colors = ButtonDefaults.buttonColors(containerColor = PolishBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .coachmarkAnchor(postJobAnchor ?: CoachmarkAnchor())
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Solicitar servicio")
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // (Stat cards removidos por solicitud del usuario)
        }

        Spacer(modifier = Modifier.height(8.dp))

        val visibleJobs = remember(clientJobs) {
            clientJobs.filter { it.isVisibleOnClientHome() }
        }
        val filteredJobs = visibleJobs

        if (visibleJobs.isNotEmpty()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "Mis solicitudes",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )
        }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredJobs.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 50.dp, horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = PolishGrayText,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No tienes solicitudes activas",
                    color = PolishDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Cuando publiques una solicitud verás aquí las postulaciones de los profesionales",
                    color = PolishGrayText,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onPostJob,
                    colors = ButtonDefaults.buttonColors(containerColor = PolishBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .coachmarkAnchor(postJobAnchor ?: CoachmarkAnchor())
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Solicitar servicio", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        } else {
            filteredJobs.forEach { job ->
                val applications = applicationsByParent[job.id].orEmpty()
                val proPhotoUrl = professionalPhotoMap[job.professionalId]
                val cardUnread = (unreadCounts[job.id] ?: 0) +
                    applications.sumOf { unreadCounts[it.id] ?: 0 }
                HomeJobRequestCard(
                    job = job,
                    professionalPhotoUrl = proPhotoUrl,
                    clientPhotoUrl = currentUser?.profilePhotoUrl,
                    onClick = { onViewJobDetail(job) },
                    onRateClick = { onRateClick(job.id) },
                    applicationsCount = applications.size,
                    unreadCount = cardUnread,
                    onShowApplications = { onViewJobDetail(job) },
                    presenceContent = {
                        UserPresenceBadge(
                            userId = job.professionalId,
                            viewModel = viewModel,
                            testTag = "home_user_presence_${job.id}"
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }

}


@Composable
fun HomeStatCard(
    count: Int,
    label: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(84.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, PolishBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "$count",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PolishDark
                )
                Text(
                    text = label.replace("\n", " "),
                    fontSize = 11.sp,
                    color = PolishGrayText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun HomeJobRequestCard(
    job: JobRequest,
    onClick: () -> Unit,
    onRateClick: (String) -> Unit = {},
    applicationsCount: Int = 0,
    unreadCount: Int = 0,
    onShowApplications: () -> Unit = {},
    professionalPhotoUrl: String? = null,
    clientPhotoUrl: String? = null,
    presenceContent: (@Composable () -> Unit)? = null
) {
    val jobPhotos = job.photos
        ?.split("|")
        ?.map { it.trim() }
        ?.filter { it.isNotBlank() }
        ?: emptyList()

    val (statusLabel, statusBg, statusTint) = when (job.status.uppercase()) {
        "ACCEPTED", "ACEPTADO" -> Triple("Aceptado", Color(0xFFEFF6FF), Color(0xFF2563EB))
        "IN_PROGRESS", "EN_PROGRESO" -> Triple("En progreso", Color(0xFFDCFCE7), PolishGreen)
        "PENDING_RATING", "PENDIENTE_CALIFICACION" -> if (job.clientRatingOfPro == null) {
            Triple("Por calificar", Color(0xFFFFFBEB), Color(0xFFD97706))
        } else {
            Triple("Esperando cierre", Color(0xFFEFF6FF), Color(0xFF2563EB))
        }
        "COMPLETED", "COMPLETADO" -> if (job.clientRatingOfPro == null) {
            Triple("Por calificar", Color(0xFFFFFBEB), Color(0xFFD97706))
        } else {
            Triple("Esperando cierre", Color(0xFFEFF6FF), Color(0xFF2563EB))
        }
        "CANCELLED", "CANCELADO" -> Triple("Cancelado", Color(0xFFF1F5F9), PolishGrayText)
        "NEGOTIATING", "NEGOCIANDO" -> Triple(
            if (!job.professionalName.isNullOrBlank()) "Profesional interesado" else "En espera",
            Color(0xFFFFFBEB),
            Color(0xFFD97706)
        )
        "OPEN", "ABIERTA" -> Triple(
            when {
                applicationsCount > 1 -> "$applicationsCount postulaciones"
                applicationsCount == 1 -> "1 postulación"
                else -> "En espera"
            },
            Color(0xFFFFFBEB),
            Color(0xFFD97706)
        )
        else -> Triple("En espera", Color(0xFFFFFBEB), Color(0xFFD97706))
    }
    val timeAgo = formatTimestamp(job.createdAt)
    val cardPrice: Double? = job.suggestedPrice?.takeIf { it > 0 }
        ?: job.budgetMin.takeIf { it > 0 }
    val isDirect = (job.source ?: "PUBLISH") == "DIRECTORY"
    // El badge de categoría solo se muestra cuando aporta info distinta al título.
    val badgeCategory = job.category.takeIf {
        it.isNotBlank() && !job.title.equals(it, ignoreCase = true)
    }

    Column {
        RequestSummaryCard(
            timeAgo = timeAgo,
            category = badgeCategory,
            statusLabel = statusLabel,
            statusBackground = statusBg,
            statusContentColor = statusTint,
            isDirect = isDirect,
            title = job.title.ifEmpty { job.category },
            description = job.description,
            priceText = cardPrice?.let {
                "Presupuesto: $${java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(it.toLong())} COP"
            } ?: "Precio a convenir",
            address = job.address.ifEmpty { "${job.municipality ?: ""}, ${job.department ?: ""}" },
            onClick = onClick,
            infoContent = presenceContent,
            photoContent = {
                val photoUrl = if (job.isDirectChat()) professionalPhotoUrl else clientPhotoUrl
                Box {
                    if (photoUrl != null) {
                        ZoomableImageUrl(
                            url = photoUrl,
                            contentDescription = if (job.isDirectChat()) (job.professionalName ?: "Profesional") else "Cliente",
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
            }
        )
    }
}

@Composable
fun QuickServiceCard(
    category: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, PolishBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = category,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = PolishDark,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfessionalRowCard(
    professional: ProfessionalModel,
    viewModel: SharedViewModel,
    onClick: () -> Unit,
    cardAnchor: CoachmarkAnchor? = null
) {
    val initials = professional.name.trim().split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .border(1.dp, PolishBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .coachmarkAnchor(cardAnchor ?: CoachmarkAnchor()),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Foto con iniciales si no hay foto.
            if (professional.photoUrl != null) {
                ZoomableImageUrl(
                    url = professional.photoUrl,
                    contentDescription = professional.name,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .border(3.dp, PolishBlue, CircleShape),
                    viewerStyle = ImageViewerStyle.PROFILE
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(PolishIce)
                        .border(3.dp, PolishBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials.ifEmpty { "P" },
                        color = PolishBlue,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = professional.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                // Categorías (mismo estilo y colores que el perfil profesional).
                if (!professional.workCategory.isNullOrBlank()) {
                    val categories = professional.workCategory
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categories.take(3).forEach { category ->
                            ServiceCategoryTag(category = category)
                        }
                        if (categories.size > 3) {
                            ServiceCategoryTag(category = "+${categories.size - 3}")
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
                // Calificación.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = String.format("%.1f", professional.rating),
                        fontSize = 13.sp,
                        color = PolishDark,
                        fontWeight = FontWeight.Bold
                    )
                    if (professional.serviceCount > 0) {
                        Text(
                            text = if (professional.serviceCount == 1) " (1 reseña)"
                            else " (${professional.serviceCount} reseñas)",
                            fontSize = 12.sp,
                            color = PolishGrayText
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                // Ubicación.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = PolishGrayText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = professional.location.ifEmpty { "Ubicación no disponible" },
                        fontSize = 12.sp,
                        color = PolishGrayText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                // Estado del profesional (conectado/desconectado), igual que en Inicio.
                UserPresenceBadge(
                    userId = professional.id,
                    viewModel = viewModel,
                    testTag = "professionals_user_presence_${professional.id}"
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = PolishGrayText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun JobRequestCard(
    job: JobRequest,
    onClick: () -> Unit,
    onCancel: (() -> Unit)? = null
) {
    val statusColor = getStatusColor(job.status)
    val statusText = getStatusText(job.status)
    val isTerminal = job.status.uppercase() in listOf("CANCELLED", "CANCELADO", "COMPLETED", "COMPLETADO", "IN_PROGRESS", "EN_PROGRESO")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PolishCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = job.title ?: job.category,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishDark,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (job.description != null) {
                Text(
                    text = job.description,
                    fontSize = 14.sp,
                    color = PolishGrayText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (job.finalPrice != null || job.budgetMin != null) {
                    Text(
                        text = formatCurrency(job.finalPrice ?: job.budgetMin!!),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishBlue
                    )
                }
                if (job.professionalName != null) {
                    Text(
                        text = "con ${job.professionalName}",
                        fontSize = 13.sp,
                        color = PolishGrayText
                    )
                }
            }

            if (onCancel != null && !isTerminal) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFFE53935)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935))
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Cancelar solicitud",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfesionalesTab(
    viewModel: SharedViewModel,
    professionals: List<ProfessionalModel>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit,
    categories: List<String>,
    onProfessionalClick: (ProfessionalModel) -> Unit,
    filterAnchor: CoachmarkAnchor? = null,
    cardAnchor: CoachmarkAnchor? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Profesionales",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = PolishDark
        )

        Spacer(modifier = Modifier.height(12.dp))

        CategorySingleSelectField(
            selected = selectedCategory,
            options = categories,
            onSelected = onCategorySelected,
            label = "Categoría",
            placeholder = "Todas las categorías",
            allOptionLabel = "Todas las categorías",
            leadingIcon = Icons.Default.FilterList,
            accentColor = PolishBlue,
            borderColor = PolishBorder,
            containerColor = PolishCard,
            textColor = PolishDark,
            mutedTextColor = PolishGrayText,
            modifier = Modifier.coachmarkAnchor(filterAnchor ?: CoachmarkAnchor())
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "${professionals.size} profesionales encontrados",
            fontSize = 14.sp,
            color = PolishGrayText
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (professionals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = PolishGrayText,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No se encontraron profesionales",
                        color = PolishGrayText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Intenta con otra búsqueda o categoría",
                        color = PolishGrayText,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                itemsIndexed(professionals) { index, pro ->
                    ProfessionalRowCard(
                        professional = pro,
                        viewModel = viewModel,
                        onClick = { onProfessionalClick(pro) },
                        cardAnchor = if (index == 0) cardAnchor else null
                    )
                }
            }
        }
    }
}

@Composable
fun BilleteraTab(
    currentUser: UserProfile?,
    onRecharge: () -> Unit
) {
    val balance = currentUser?.balance ?: 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Billetera",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = PolishDark
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PolishBlue)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Saldo disponible",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = formatCurrency(balance),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onRecharge,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = PolishBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Recargar",
                        color = PolishBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Transacciones recientes",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = PolishDark
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Receipt,
                    contentDescription = null,
                    tint = PolishGrayText,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No hay transacciones recientes",
                    color = PolishGrayText,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilTab(
    currentUser: UserProfile?,
    onEditProfile: () -> Unit,
    onChangePassword: () -> Unit,
    onDeleteAccount: () -> Unit,
    onLogout: () -> Unit,
    onSupport: () -> Unit,
    onSwitchRole: () -> Unit,
    onActivateProfessional: () -> Unit = {},
    successMessage: String? = null,
    onDismissSuccess: () -> Unit = {},
    tabAnchor: CoachmarkAnchor? = null
) {
    Box(
        modifier = Modifier.coachmarkAnchor(tabAnchor ?: CoachmarkAnchor()).fillMaxWidth()
    ) {
        ProfileOverviewContent(
        currentUser = currentUser,
        isProfessional = false,
        logoResId = com.galibu.client.R.drawable.img_splash_logo,
        showTitle = true,
        successMessage = successMessage,
        onDismissSuccess = onDismissSuccess,
        onEditProfile = onEditProfile,
        onChangePassword = onChangePassword,
        onSupport = onSupport,
        onSwitchRole = onSwitchRole,
        versionText = "v${com.galibu.client.BuildConfig.VERSION_NAME}",
        onActivateProfessional = onActivateProfessional,
        onLogout = onLogout,
        onDeleteAccount = onDeleteAccount
    )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfessionalDetailScreen(
    professional: ProfessionalModel,
    viewModel: ClientViewModel,
    onBack: () -> Unit,
    onHire: (ProfessionalModel, Double) -> Unit,
    onChat: (ProfessionalModel) -> Unit
) {
    var showRatingsSheet by remember { mutableStateOf(false) }
    var showOfferSheet by remember { mutableStateOf(false) }
    var offerPriceInput by remember { mutableStateOf("") }
    var offerError by remember { mutableStateOf<String?>(null) }
    var proRatings by remember { mutableStateOf<List<com.galibu.core.data.remote.RatingDto>>(emptyList()) }

    LaunchedEffect(professional.id) {
        showRatingsSheet = false
        proRatings = try {
            viewModel.repository.getUserRatings(professional.id)
        } catch (e: Exception) {
            emptyList()
        }
    }

    val avgRating = if (proRatings.isNotEmpty()) {
        proRatings.map { it.stars }.average()
    } else {
        professional.rating.toDouble()
    }
    val reviewsCount = if (proRatings.isNotEmpty()) proRatings.size else professional.serviceCount

    BackHandler { onBack() }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF1F6FC)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = PolishDark,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Detalle del profesional",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishDark
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showRatingsSheet = true },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    if (professional.photoUrl != null) {
                        ZoomableImageUrl(
                            url = professional.photoUrl,
                            contentDescription = professional.name,
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .border(3.dp, PolishBlue, CircleShape),
                            viewerStyle = ImageViewerStyle.PROFILE
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(PolishIce)
                                .border(3.dp, PolishBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = PolishBlue,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                    if (professional.isOnline) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(PolishGreen)
                                .border(2.dp, Color.White, CircleShape)
                                .align(Alignment.BottomEnd)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    val nameParts = professional.name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                    val firstNameLine = if (nameParts.size >= 4) {
                        nameParts.take(2).joinToString(" ")
                    } else {
                        nameParts.firstOrNull() ?: professional.name
                    }
                    val lastNameLine = when {
                        nameParts.size >= 4 -> nameParts.drop(2).joinToString(" ")
                        nameParts.size >= 2 -> nameParts.drop(1).joinToString(" ")
                        else -> ""
                    }
                    Text(
                        text = firstNameLine,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = lastNameLine,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Ver reseñas",
                            tint = PolishGrayText,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f", avgRating),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishDark
                        )
                        Text(
                            text = " ($reviewsCount reseñas)",
                            color = PolishGrayText,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!professional.workCategory.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.BusinessCenter,
                        contentDescription = null,
                        tint = PolishBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = professional.workCategory,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = PolishBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = PolishGrayText,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = professional.location.ifEmpty { "Ubicación no disponible" },
                    fontSize = 14.sp,
                    color = PolishGrayText
                )
            }

            val proWorkDescription = professional.workDescription?.trim().orEmpty()
            val proPortfolioPhotos = professional.workPhotos
                ?.split("|")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?: emptyList()

            if (proWorkDescription.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = PolishBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Descripción del profesional",
                        color = PolishDark,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = proWorkDescription,
                    color = PolishGrayText,
                    fontSize = 13.sp
                )
            }

            if (proPortfolioPhotos.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        tint = PolishBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Portafolio de trabajos",
                        color = PolishDark,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    proPortfolioPhotos.forEachIndexed { index, photo ->
                        ZoomableImageUrl(
                            url = photo,
                            contentDescription = "Trabajo del portafolio",
                            modifier = Modifier
                                .size(116.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            gallery = proPortfolioPhotos,
                            galleryIndex = index
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val proHourlyRate = professional.hourlyRate
            if (proHourlyRate != null && proHourlyRate > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "$${java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(proHourlyRate)}",
                        fontWeight = FontWeight.Black,
                        color = PolishDark,
                        fontSize = 22.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "COP",
                        fontSize = 13.sp,
                        color = PolishGrayText,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
                Text(
                    text = "Tarifa base del profesional",
                    color = PolishGrayText,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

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
                                tint = PolishGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Profesional disponible",
                                color = PolishGreen,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Contacta al profesional para conversar y acordar el precio por el chat.",
                                color = PolishGrayText,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                    onClick = { onChat(professional) },
                    colors = ButtonDefaults.buttonColors(containerColor = PolishBlue),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Contactar profesional",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Hoja de calificaciones al dar tap (volver retorna al detalle).
    if (showRatingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showRatingsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showRatingsSheet = false },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = PolishDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Calificaciones y reseñas",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishDark
                        )
                        Text(
                            text = professional.name,
                            color = PolishGrayText,
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                if (proRatings.isEmpty()) {
                    Text(
                        text = "Aún no tiene reseñas.",
                        color = PolishGrayText,
                        fontSize = 14.sp
                    )
                } else {
                    val dateFmt = remember { java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale("es", "CO")) }
                    proRatings.forEach { rating ->
                        val sheetReview = rating.comment
                        Card(
                            colors = CardDefaults.cardColors(containerColor = PolishBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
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
                                        color = PolishGrayText
                                    )
                                }
                                if (!sheetReview.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "\"${sheetReview}\"",
                                        fontSize = 13.sp,
                                        color = PolishDark
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Hoja de oferta al dar tap en Contratar.
    if (showOfferSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showOfferSheet = false
                offerError = null
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Solicitar servicio",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Solicitud para ${professional.name}",
                    color = PolishGrayText,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Presupuesto estimado (opcional)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = PolishDark
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = formatThousandsInput(offerPriceInput),
                    onValueChange = { offerPriceInput = it.filter { c -> c.isDigit() }.take(9) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Ej: 80000 por el servicio") },
                    prefix = { Text("$ ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = offerError != null,
                    supportingText = {
                        if (offerError != null) {
                            Text(
                                text = offerError!!,
                                color = Color(0xFFDC2626)
                            )
                        } else {
                            Text(
                                text = "Déjalo vacío si prefieres que el profesional te cotice.",
                                color = PolishGrayText
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PolishBlue,
                        unfocusedBorderColor = PolishBorder
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        val offered = offerPriceInput.toDoubleOrNull() ?: 0.0
                        if (offerPriceInput.isNotBlank() && offered < MIN_SERVICE_BUDGET_COP) {
                            offerError = "El presupuesto debe ser de al menos $5.417 COP o déjalo vacío."
                        } else {
                            offerError = null
                            showOfferSheet = false
                            onHire(professional, offered)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PolishGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Solicitar servicio",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun AddressFieldWithGps(
    address: String,
    onAddressChange: (String) -> Unit,
    department: String,
    municipality: String,
    placeholder: String = "Dirección del servicio",
    onGpsFix: ((dept: String?, muni: String?) -> Unit)? = null,
    showLocationIcon: Boolean = true,
    fieldShape: Shape = RoundedCornerShape(12.dp),
    containerColor: Color = Color.Transparent
) {
    val context = LocalContext.current
    var isFetchingLocation by remember { mutableStateOf(false) }
    var showEnableGpsDialog by remember { mutableStateOf(false) }

    fun requestGpsAddress() {
        if (!isDeviceLocationEnabled(context)) {
            showEnableGpsDialog = true
            return
        }
        isFetchingLocation = true
        getCurrentGpsLocation(
            context,
            department,
            municipality,
            onLocationFetched = { result ->
                onAddressChange(result)
                isFetchingLocation = false
            },
            onGpsUnavailable = {
                isFetchingLocation = false
                showEnableGpsDialog = true
            },
            onDetailedFix = { fix ->
                onGpsFix?.invoke(fix.adminArea, fix.locality)
            }
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            requestGpsAddress()
        }
    }

    Column {
        OutlinedTextField(
            value = address,
            onValueChange = onAddressChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder) },
            leadingIcon = if (showLocationIcon) {
                {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = PolishGrayText)
                }
            } else null,
            trailingIcon = {
                IconButton(onClick = {
                    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (hasFine || hasCoarse) {
                        requestGpsAddress()
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        )
                    }
                }) {
                    if (isFetchingLocation) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = PolishBlue
                        )
                    } else {
                        Icon(
                            Icons.Default.MyLocation,
                            contentDescription = "Usar mi ubicación (GPS)",
                            tint = PolishBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = fieldShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = containerColor,
                unfocusedContainerColor = containerColor,
                focusedBorderColor = PolishBlue,
                unfocusedBorderColor = PolishBorder
            )
        )
        if (showEnableGpsDialog) {
            GalibuAlertDialog(
                title = "Activa tu ubicación",
                message = "La ubicación del dispositivo está desactivada. Actívala para usar el GPS o escribe la dirección manualmente.",
                type = GalibuAlertType.WARNING,
                confirmText = "Abrir ajustes",
                dismissText = "Escribir manual",
                onConfirm = {
                    showEnableGpsDialog = false
                    try {
                        context.startActivity(
                            android.content.Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                        )
                    } catch (e: Exception) {}
                },
                onDismissRequest = { showEnableGpsDialog = false }
            )
        }
    }
}

private fun formatThousandsInput(digits: String): String {
    if (digits.isEmpty()) return ""
    return digits.reversed().chunked(3).joinToString(".").reversed()
}

/**
 * Busca [wanted] (p. ej. del geocoder) dentro del catálogo y devuelve el nombre
 * canónico. Tolera mayúsculas y diferencias menores ("Bogotá D.C." vs "Bogotá").
 * Ahora vive en com.galibu.core.ui.utils.matchCatalogName.
 */
private const val MIN_SERVICE_BUDGET_COP = 5417.0

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun JobPostForm(
    currentUser: UserProfile?,
    categories: List<String>,
    customCategories: List<String>,
    onCustomCategoryAdded: (String) -> Unit,
    departmentsAndMunicipalities: List<Pair<String, List<String>>>,
    onDismiss: () -> Unit,
    onShowError: (String) -> Unit,
    onSubmit: (category: String, title: String, description: String, budget: Double, address: String, department: String, municipality: String, suggestedPrice: Double?, photos: List<String>, onError: (String) -> Unit, onSuccess: () -> Unit) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var municipality by remember { mutableStateOf("") }
    var suggestedPriceInput by remember { mutableStateOf("") }
    var showDeptDropdown by remember { mutableStateOf(false) }
    var showMuniDropdown by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    // División detectada por GPS (nombres tal como vienen del geocoder).
    var gpsDetectedDept by remember { mutableStateOf<String?>(null) }
    var gpsDetectedMuni by remember { mutableStateOf<String?>(null) }
    var showCustomCategoryDialog by remember { mutableStateOf(false) }
    var customCategoryInput by remember { mutableStateOf("") }

    val jobPhotos = remember { mutableStateListOf<String>() }
    val context = LocalContext.current
    var showJobPhotoSourceDialog by remember { mutableStateOf(false) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            for (uri in uris) {
                if (jobPhotos.size >= 6) {
                    onShowError("Puedes agregar hasta 6 fotos.")
                    break
                }
                val base64 = com.galibu.core.ui.utils.ImageUtils.uriToBase64(
                    context = context,
                    uri = uri,
                    // Se sube a Firebase Storage (Room solo guarda la URL):
                    // resolución suficiente para verla ampliada sin pixelarse.
                    maxDim = com.galibu.core.ui.utils.ImageUtils.JOB_PHOTO_MAX_DIM
                )
                if (base64 != null) jobPhotos.add(base64)
                else onShowError("No pudimos procesar esa imagen.")
            }
        }
    }

    val launchJobCamera = rememberCameraCaptureLauncher(
        maxDim = com.galibu.core.ui.utils.ImageUtils.JOB_PHOTO_MAX_DIM,
        onImageCaptured = { base64 ->
            if (jobPhotos.size >= 6) onShowError("Puedes agregar hasta 6 fotos.")
            else jobPhotos.add(base64)
        },
        onError = { message -> onShowError(message) }
    )

    if (showJobPhotoSourceDialog) {
        PhotoSourceBottomSheet(
            title = "Agregar foto de la solicitud",
            message = "Elige de dónde deseas obtener la foto:",
            onDismiss = { showJobPhotoSourceDialog = false },
            onGallerySelected = {
                showJobPhotoSourceDialog = false
                photoPickerLauncher.launch("image/*")
            },
            onCameraSelected = {
                showJobPhotoSourceDialog = false
                launchJobCamera()
            }
        )
    }

    // Departamentos con el detectado primero (si coincide con el catálogo).
    val orderedDepartments = remember(departmentsAndMunicipalities, gpsDetectedDept) {
        val matched = matchCatalogName(departmentsAndMunicipalities.map { it.first }, gpsDetectedDept)
        if (matched == null) {
            departmentsAndMunicipalities
        } else {
            val rest = departmentsAndMunicipalities.filter { it.first != matched }
            listOf(departmentsAndMunicipalities.first { it.first == matched }) + rest
        }
    }
    val gpsMatchedDept = remember(orderedDepartments, gpsDetectedDept) {
        matchCatalogName(orderedDepartments.map { it.first }, gpsDetectedDept)
    }
    val offeredPriceError = suggestedPriceInput.isNotEmpty() &&
        (suggestedPriceInput.toDoubleOrNull() ?: 0.0) < MIN_SERVICE_BUDGET_COP
    val trimmedDescription = description.trim()
    val trimmedAddress = address.trim()
    val requiredFieldsComplete =
        selectedCategory.isNotBlank() &&
            trimmedDescription.isNotEmpty() &&
            trimmedAddress.isNotEmpty() &&
            department.isNotBlank() &&
            municipality.isNotBlank() &&
            !offeredPriceError

    val customCategoryLabel = "Otro"
    val categoryOptions = remember(categories, customCategories) {
        (
            categories.filterNot {
                it.equals(customCategoryLabel, ignoreCase = true) ||
                    it.equals("Otro +", ignoreCase = true)
            } +
                customCategories.filterNot {
                    it.equals(customCategoryLabel, ignoreCase = true) ||
                        it.equals("Otro +", ignoreCase = true)
                } +
                customCategoryLabel
            ).distinct()
    }

    BackHandler(enabled = !isSubmitting) { onDismiss() }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { },
        color = PolishCard
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        enabled = !isSubmitting,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver al inicio",
                            tint = PolishDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = "Solicitar servicio",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishDark
                    )
                }

                HorizontalDivider(color = PolishBorder)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                ) {

                CategorySingleSelectField(
                    selected = selectedCategory.takeIf { it.isNotBlank() },
                    options = categoryOptions,
                    onSelected = { selectedCategory = it ?: "" },
                    label = "Categoría *",
                    placeholder = "Seleccionar categoría",
                    customOptionLabel = customCategoryLabel,
                    onAddCustom = {
                        customCategoryInput = ""
                        showCustomCategoryDialog = true
                    },
                    accentColor = PolishBlue,
                    borderColor = PolishBorder,
                    containerColor = Color.White,
                    textColor = PolishDark,
                    mutedTextColor = PolishGrayText
                )

                if (showCustomCategoryDialog) {
                    val trimmedCategory = customCategoryInput.trim()
                    val reservedCategory = trimmedCategory.equals(customCategoryLabel, ignoreCase = true) ||
                        trimmedCategory.equals("Otro +", ignoreCase = true)
                    AlertDialog(
                        onDismissRequest = {
                            showCustomCategoryDialog = false
                            customCategoryInput = ""
                        },
                        containerColor = PolishCard,
                        shape = RoundedCornerShape(16.dp),
                        title = {
                            Text(
                                text = "Agregar categoría",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = PolishDark
                            )
                        },
                        text = {
                            Column {
                                Text(
                                    text = "Escribe la categoría que necesitas para esta solicitud.",
                                    fontSize = 14.sp,
                                    color = PolishGrayText
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = customCategoryInput,
                                    onValueChange = { customCategoryInput = it.take(60).capitalizeFirstLetter() },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    label = { Text("Nueva categoría") },
                                    placeholder = { Text("Ej: Reparación de electrodomésticos") },
                                    isError = reservedCategory,
                                    supportingText = if (reservedCategory) {
                                        {
                                            Text(
                                                text = "Escribe un nombre diferente a Otro.",
                                                color = Color(0xFFDC2626)
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PolishBlue,
                                        unfocusedBorderColor = PolishBorder
                                    )
                                )
                            }
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    val existingCategory = (categories + customCategories)
                                        .firstOrNull { it.equals(trimmedCategory, ignoreCase = true) }
                                    if (existingCategory == null) {
                                        onCustomCategoryAdded(trimmedCategory)
                                        selectedCategory = trimmedCategory
                                    } else {
                                        selectedCategory = existingCategory
                                    }
                                    customCategoryInput = ""
                                    showCustomCategoryDialog = false
                                },
                                enabled = trimmedCategory.isNotEmpty() && !reservedCategory
                            ) {
                                Text(
                                    text = "Agregar",
                                    color = if (trimmedCategory.isNotEmpty() && !reservedCategory) {
                                        PolishBlue
                                    } else {
                                        PolishGrayText
                                    },
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    showCustomCategoryDialog = false
                                    customCategoryInput = ""
                                }
                            ) {
                                Text(text = "Cancelar", color = PolishGrayText)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Descripción *",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = PolishDark
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.capitalizeFirstLetter() },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 3,
                    placeholder = { Text("Describe el problema o servicio que necesitas...") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PolishBlue,
                        unfocusedBorderColor = PolishBorder
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Fotos (opcional)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = PolishDark
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Agrega hasta 6 fotos del problema o del área a intervenir.",
                    fontSize = 12.sp,
                    color = PolishGrayText
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (jobPhotos.size < 6) {
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(1.dp, PolishBorder, RoundedCornerShape(12.dp))
                                .clickable { showJobPhotoSourceDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Agregar foto",
                                    tint = PolishGrayText,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Agregar",
                                    color = PolishGrayText,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    jobPhotos.forEachIndexed { index, photo ->
                        Box(
                            modifier = Modifier.size(84.dp)
                        ) {
                            ZoomableImageUrl(
                                url = photo,
                                contentDescription = "Foto de la solicitud",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp)),
                                gallery = jobPhotos.toList(),
                                galleryIndex = index
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(22.dp)
                                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                    .clickable { jobPhotos.remove(photo) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Quitar foto",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Dirección *",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = PolishDark
                )
                Spacer(modifier = Modifier.height(8.dp))

                AddressFieldWithGps(
                    address = address,
                    onAddressChange = { address = it.capitalizeFirstLetter() },
                    department = department,
                    municipality = municipality,
                    onGpsFix = { dept, muni ->
                        gpsDetectedDept = dept
                        gpsDetectedMuni = muni
                        // Auto-selecciona lo detectado (el usuario puede cambiarlo después).
                        matchCatalogName(departmentsAndMunicipalities.map { it.first }, dept)?.let { matchedDept ->
                            department = matchedDept
                            val munis = departmentsAndMunicipalities.first { it.first == matchedDept }.second
                            matchCatalogName(munis, muni)?.let { municipality = it }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Departamento *",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = PolishDark
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = department,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showDeptDropdown = true },
                                placeholder = { Text("Seleccionar") },
                                trailingIcon = {
                                    IconButton(onClick = { showDeptDropdown = true }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Mostrar departamentos", tint = PolishBlue)
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PolishBlue,
                                    unfocusedBorderColor = PolishBorder
                                )
                            )
                            DropdownMenu(
                                expanded = showDeptDropdown,
                                onDismissRequest = { showDeptDropdown = false }
                            ) {
                                orderedDepartments.forEach { (dept, munis) ->
                                    DropdownMenuItem(
                                        text = { Text(dept) },
                                        onClick = {
                                            department = dept
                                            municipality = ""
                                            showDeptDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Municipio *",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = PolishDark
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val currentMunis = remember(department, orderedDepartments, gpsMatchedDept, gpsDetectedMuni) {
                            val base = orderedDepartments.firstOrNull { it.first == department }?.second ?: emptyList()
                            // Si el departamento elegido es el detectado por GPS, su municipio va primero.
                            if (department.isNotEmpty() && department == gpsMatchedDept) {
                                val matched = matchCatalogName(base, gpsDetectedMuni)
                                if (matched != null) {
                                    listOf(matched) + base.filter { it != matched }
                                } else {
                                    base
                                }
                            } else {
                                base
                            }
                        }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = municipality,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showMuniDropdown = true },
                                placeholder = { Text("Seleccionar") },
                                trailingIcon = {
                                    IconButton(onClick = { showMuniDropdown = true }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Mostrar municipios", tint = PolishBlue)
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PolishBlue,
                                    unfocusedBorderColor = PolishBorder
                                )
                            )
                            DropdownMenu(
                                expanded = showMuniDropdown,
                                onDismissRequest = { showMuniDropdown = false }
                            ) {
                                if (department.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("Primero selecciona un departamento") },
                                        onClick = { },
                                        enabled = false
                                    )
                                } else if (currentMunis.isEmpty()) {
                                    DropdownMenuItem(
                                        text = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (orderedDepartments.isEmpty()) {
                                                    // El catálogo aún no llegó del backend.
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(16.dp),
                                                        strokeWidth = 2.dp
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text("Cargando municipios...")
                                                } else {
                                                    // El departamento no tiene municipios en el
                                                    // catálogo: no es una carga pendiente.
                                                    Text("No hay municipios disponibles para este departamento")
                                                }
                                            }
                                        },
                                        onClick = { },
                                        enabled = false
                                    )
                                } else {
                                    currentMunis.forEach { muni ->
                                        DropdownMenuItem(
                                            text = { Text(muni) },
                                            onClick = {
                                                municipality = muni
                                                showMuniDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Presupuesto estimado (opcional)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = PolishDark
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = formatThousandsInput(suggestedPriceInput),
                    onValueChange = { suggestedPriceInput = it.filter { c -> c.isDigit() }.take(9) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Ej: 80000") },
                    prefix = { Text("$ ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = offeredPriceError,
                    supportingText = {
                        if (offeredPriceError) {
                            Text(
                                text = "El presupuesto debe ser de al menos $5.417 COP o déjalo vacío.",
                                color = Color(0xFFDC2626)
                            )
                        } else {
                            Text(
                                text = "Déjalo vacío si prefieres recibir cotizaciones y acordar el precio con el profesional.",
                                color = PolishGrayText
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PolishBlue,
                        unfocusedBorderColor = PolishBorder
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))
                }

                // Barra de acciones fija: solo Publicar.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp)
                        .background(PolishCard)
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = {
                            if (!isSubmitting) {
                                isSubmitting = true
                                onSubmit(
                                    selectedCategory,
                                    selectedCategory,
                                    trimmedDescription,
                                    suggestedPriceInput.toDoubleOrNull() ?: 0.0,
                                    trimmedAddress,
                                    department,
                                    municipality,
                                    suggestedPriceInput.toDoubleOrNull(),
                                    jobPhotos.toList(),
                                    { error ->
                                        isSubmitting = false
                                        onShowError(error)
                                    },
                                    {
                                        isSubmitting = false
                                        onDismiss()
                                    }
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        enabled = requiredFieldsComplete && !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = PolishBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Solicitar servicio",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RatingDialog(
    jobId: String,
    professionalName: String = "",
    onDismiss: () -> Unit,
    onSubmit: (rating: Int, review: String) -> Unit
) {
    // Mismo diseño homologado de calificación que el resto de pantallas.
    GalibuRatingSheet(
        title = "Calificar al profesional",
        targetRole = "profesional",
        targetName = professionalName,
        onDismissRequest = onDismiss,
        onSubmit = onSubmit
    )
}

@Composable
fun CancelJobDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PolishCard,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "Cancelar trabajo",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "¿Estás seguro de que deseas cancelar este trabajo?",
                    fontSize = 14.sp,
                    color = PolishGrayText
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Razón (opcional)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = PolishDark
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it.capitalizeFirstLetter() },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Motivo de la cancelación...") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE53935),
                        unfocusedBorderColor = PolishBorder
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reason) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Sí, cancelar",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "No, mantener",
                    color = PolishGrayText
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    currentUser: UserProfile?,
    departmentsAndMunicipalities: List<Pair<String, List<String>>>,
    onDismiss: () -> Unit,
    onSave: (name: String, department: String, municipality: String, address: String, photo: String?) -> Unit,
    onError: (String) -> Unit = {},
    isForced: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(currentUser?.name ?: "") }
    var department by remember { mutableStateOf(currentUser?.department ?: "") }
    var municipality by remember { mutableStateOf(currentUser?.municipality ?: "") }
    var address by remember { mutableStateOf(currentUser?.address ?: "") }
    var photoUri by remember { mutableStateOf(currentUser?.profilePhotoUrl) }
    var showDeptDropdown by remember { mutableStateOf(false) }
    var showMuniDropdown by remember { mutableStateOf(false) }
    var gpsDetectedDept by remember { mutableStateOf<String?>(null) }
    var gpsDetectedMuni by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            // Procesar en IO: 1024 px en el hilo principal congelaba la UI.
            scope.launch {
                photoUri = com.galibu.core.ui.utils.ImageUtils.uriToBase64Io(
                    context = context,
                    uri = uri,
                    maxDim = com.galibu.core.ui.utils.ImageUtils.PROFILE_PHOTO_MAX_DIM,
                    quality = com.galibu.core.ui.utils.ImageUtils.PROFILE_PHOTO_QUALITY
                ) ?: uri.toString()
            }
        }
    }

    // Selector de origen de foto (galería / cámara)
    var showPhotoSourceDialog by remember { mutableStateOf(false) }

    // Cámara a resolución completa (antes TakePicturePreview devolvía un
    // thumbnail diminuto que se veía estirado al maximizar la foto).
    val launchCamera = rememberCameraCaptureLauncher(
        maxDim = com.galibu.core.ui.utils.ImageUtils.PROFILE_PHOTO_MAX_DIM,
        quality = com.galibu.core.ui.utils.ImageUtils.PROFILE_PHOTO_QUALITY,
        onImageCaptured = { base64 -> photoUri = base64 },
        onError = { message ->
            android.util.Log.e("ClientDashboardScreen", message)
        }
    )

    val orderedDepartments = remember(departmentsAndMunicipalities, gpsDetectedDept) {
        val matched = matchCatalogName(departmentsAndMunicipalities.map { it.first }, gpsDetectedDept)
        if (matched == null) {
            departmentsAndMunicipalities
        } else {
            val rest = departmentsAndMunicipalities.filter { it.first != matched }
            listOf(departmentsAndMunicipalities.first { it.first == matched }) + rest
        }
    }
    val gpsMatchedDept = remember(orderedDepartments, gpsDetectedDept) {
        matchCatalogName(orderedDepartments.map { it.first }, gpsDetectedDept)
    }
    val currentMunis = remember(department, orderedDepartments, gpsMatchedDept, gpsDetectedMuni) {
        val base = orderedDepartments.firstOrNull { it.first == department }?.second ?: emptyList()
        if (department.isNotEmpty() && department == gpsMatchedDept) {
            val matched = matchCatalogName(base, gpsDetectedMuni)
            if (matched != null) {
                listOf(matched) + base.filter { it != matched }
            } else {
                base
            }
        } else {
            base
        }
    }

    // Pantalla completa (homologada con el perfil profesional): sin menú inferior.
    BackHandler(enabled = true) {
        if (!isForced) onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PolishBg)
    ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Barra de título con flecha atrás
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (!isForced) onDismiss() },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retroceder",
                            tint = PolishDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = "Editar perfil",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishDark,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }

                HorizontalDivider(color = Color(0xFFEFF2F5), thickness = 1.dp)

                if (isForced) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PolishBlue.copy(alpha = 0.1f))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Completa tu perfil para continuar usando la app.",
                            color = PolishBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Foto de perfil (obligatoria): vista previa + subir.
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.BottomEnd,
                        modifier = Modifier
                            .size(96.dp)
                            .clickable { showPhotoSourceDialog = true }
                    ) {
                        if (!photoUri.isNullOrBlank()) {
                            AsyncImage(
                                model = com.galibu.core.ui.utils.ImageUtils.getCoilModel(photoUri),
                                contentDescription = "Foto de perfil",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .border(3.dp, PolishBlue, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(PolishIce),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = PolishBlue,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        }
                        // Camera badge
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(PolishBlue)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Cambiar foto",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Nombre completo",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PolishDark
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { newValue ->
                            if (newValue.all { !it.isDigit() }) {
                                name = newValue.capitalizeFirstLetter()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = PolishBlue,
                            unfocusedBorderColor = PolishBorder
                        )
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Correo electrónico",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PolishDark
                    )
                    OutlinedTextField(
                        value = currentUser?.email ?: "",
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF1F5F9),
                            unfocusedContainerColor = Color(0xFFF1F5F9),
                            focusedBorderColor = PolishBorder,
                            unfocusedBorderColor = PolishBorder,
                            focusedTextColor = PolishGrayText,
                            unfocusedTextColor = PolishGrayText
                        )
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Ubicación",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PolishDark
                    )
                    AddressFieldWithGps(
                        address = address,
                        onAddressChange = { address = it.capitalizeFirstLetter() },
                        department = department,
                        municipality = municipality,
                        placeholder = "Calle 45 # 23-10",
                        showLocationIcon = true,
                        fieldShape = RoundedCornerShape(14.dp),
                        containerColor = Color.White,
                        onGpsFix = { dept, muni ->
                            gpsDetectedDept = dept
                            gpsDetectedMuni = muni
                            // Auto-selecciona lo detectado (el usuario puede cambiarlo después).
                            matchCatalogName(departmentsAndMunicipalities.map { it.first }, dept)?.let { matchedDept ->
                                department = matchedDept
                                val munis = departmentsAndMunicipalities.first { it.first == matchedDept }.second
                                matchCatalogName(munis, muni)?.let { municipality = it }
                            }
                        }
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Departamento",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PolishDark
                    )
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = department,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDeptDropdown = true },
                            placeholder = { Text("Seleccionar") },
                            trailingIcon = {
                                IconButton(onClick = { showDeptDropdown = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Mostrar departamentos", tint = PolishBlue)
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = PolishBlue,
                                unfocusedBorderColor = PolishBorder
                            )
                        )
                        DropdownMenu(
                            expanded = showDeptDropdown,
                            onDismissRequest = { showDeptDropdown = false }
                        ) {
                            orderedDepartments.forEach { (dept, munis) ->
                                DropdownMenuItem(
                                    text = { Text(dept) },
                                    onClick = {
                                        department = dept
                                        municipality = ""
                                        showDeptDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Municipio",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PolishDark
                    )
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = municipality,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showMuniDropdown = true },
                            placeholder = { Text("Seleccionar") },
                            trailingIcon = {
                                IconButton(onClick = { showMuniDropdown = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Mostrar municipios", tint = PolishBlue)
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = PolishBlue,
                                unfocusedBorderColor = PolishBorder
                            )
                        )
                        DropdownMenu(
                            expanded = showMuniDropdown,
                            onDismissRequest = { showMuniDropdown = false }
                        ) {
                            if (department.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Primero selecciona un departamento") },
                                    onClick = { },
                                    enabled = false
                                )
                            } else {
                                currentMunis.forEach { muni ->
                                    DropdownMenuItem(
                                        text = { Text(muni) },
                                        onClick = {
                                            municipality = muni
                                            showMuniDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Botón al final del contenido scrolleable (igual que el perfil profesional).
                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        val trimmedDept = department.trim()
                        val trimmedMuni = municipality.trim()
                        val trimmedAddress = address.trim()

                        if (trimmedName.isEmpty()) {
                            onError("Por favor complete todos los campos obligatorios.")
                            return@Button
                        }
                        if (photoUri.isNullOrBlank()) {
                            onError("Sube tu foto de perfil para continuar.")
                            return@Button
                        }
                        if (isForced && (trimmedDept.isEmpty() || trimmedMuni.isEmpty() || trimmedAddress.isEmpty())) {
                            onError("Completa departamento, municipio y dirección para continuar.")
                            return@Button
                        }
                        onSave(trimmedName, trimmedDept, trimmedMuni, trimmedAddress, photoUri)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PolishBlue),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Guardar cambios",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
            }
    }

    // Selector de origen de la foto de perfil (galería / cámara)
    if (showPhotoSourceDialog) {
        ProfilePhotoSourceBottomSheet(
            onDismiss = { showPhotoSourceDialog = false },
            onGallerySelected = { photoPickerLauncher.launch("image/*") },
            onCameraSelected = { launchCamera() }
        )
    }
}

@Composable
fun ChangePasswordScreen(
    onDismiss: () -> Unit,
    onError: (String) -> Unit = {},
    onSubmit: (currentPassword: String, newPassword: String, onResult: (String?) -> Unit) -> Unit
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showCurrentPassword by remember { mutableStateOf(false) }
    var showNewPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }

    // Pantalla completa (homologada con el perfil profesional): sin menú inferior.
    BackHandler(enabled = true) { onDismiss() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PolishBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Barra de título con flecha atrás
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onDismiss() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Retroceder",
                        tint = PolishDark,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = "Cambiar contraseña",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishDark,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }

            HorizontalDivider(color = Color(0xFFEFF2F5), thickness = 1.dp)

            PasswordField(
                value = currentPassword,
                onValueChange = { currentPassword = it },
                label = "Contraseña actual",
                visible = showCurrentPassword,
                onToggleVisibility = { showCurrentPassword = !showCurrentPassword }
            )

            PasswordField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = "Nueva contraseña",
                visible = showNewPassword,
                onToggleVisibility = { showNewPassword = !showNewPassword }
            )

            PasswordField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Confirmar contraseña",
                visible = showConfirmPassword,
                onToggleVisibility = { showConfirmPassword = !showConfirmPassword }
            )

            Button(
                onClick = {
                    if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                        onError("Por favor complete todos los campos")
                        return@Button
                    }
                    if (newPassword != confirmPassword) {
                        onError("La nueva contraseña y su confirmación no coinciden")
                        return@Button
                    }
                    if (newPassword.length < 8) {
                        onError("La nueva contraseña debe tener al menos 8 caracteres.")
                        return@Button
                    }
                    if (newPassword.length > 72) {
                        onError("La nueva contraseña no puede superar los 72 caracteres.")
                        return@Button
                    }
                    onSubmit(currentPassword, newPassword) { errorMsg ->
                        if (errorMsg == null) {
                            currentPassword = ""
                            newPassword = ""
                            confirmPassword = ""
                        } else {
                            onError(errorMsg)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PolishBlue),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Cambiar contraseña",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun DeleteAccountDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    var confirmText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PolishCard,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "Eliminar cuenta",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE53935)
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Esta acción es permanente y no se puede deshacer. Se eliminarán todos tus datos, incluyendo perfil, trabajos y calificaciones.",
                    fontSize = 14.sp,
                    color = PolishGrayText
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Escribe \"ELIMINAR\" para confirmar:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = PolishDark
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = confirmText,
                    onValueChange = { confirmText = it.capitalizeFirstLetter() },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("ELIMINAR") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE53935),
                        unfocusedBorderColor = PolishBorder
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = confirmText == "ELIMINAR",
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Eliminar cuenta",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    color = PolishGrayText
                )
            }
        }
    )
}

@Composable
fun RechargeDialog(
    onDismiss: () -> Unit,
    onSubmit: (Double) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    val presetAmounts = listOf(10000.0, 25000.0, 50000.0, 100000.0, 200000.0, 500000.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PolishCard,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "Recargar saldo",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Selecciona un monto rápido o ingresa uno personalizado",
                    fontSize = 14.sp,
                    color = PolishGrayText
                )

                Spacer(modifier = Modifier.height(16.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetAmounts.forEach { preset ->
                        FilterChip(
                            selected = amount == preset.toLong().toString(),
                            onClick = { amount = preset.toLong().toString() },
                            label = { Text(formatCurrency(preset)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PolishBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = amount,
                    onValueChange = { newValue ->
                        if (newValue.all { it.isDigit() || it == '.' }) {
                            amount = newValue
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Monto personalizado (COP)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = {
                        Icon(
                            Icons.Default.Money,
                            contentDescription = null,
                            tint = PolishGrayText
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PolishBlue,
                        unfocusedBorderColor = PolishBorder
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amountValue = amount.toDoubleOrNull() ?: 0.0
                    if (amountValue > 0) {
                        onSubmit(amountValue)
                    }
                },
                enabled = (amount.toDoubleOrNull() ?: 0.0) > 0,
                colors = ButtonDefaults.buttonColors(containerColor = PolishBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Recargar",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    color = PolishGrayText
                )
            }
        }
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun NotificationsPanel(
    notifications: List<AppNotification>,
    onDismiss: () -> Unit,
    onNotificationClick: (AppNotification) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val recentNotifications = notifications.filter { it.isWithinLastTwoWeeks() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PolishCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .padding(horizontal = 140.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(PolishBorder)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notificaciones",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishDark
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = PolishGrayText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (recentNotifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = null,
                            tint = PolishGrayText,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No hay notificaciones",
                            color = PolishGrayText,
                            fontSize = 16.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp)
                ) {
                    items(recentNotifications) { notification ->
                        NotificationItem(
                            notification = notification,
                            onClick = { onNotificationClick(notification) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItem(
    notification: AppNotification,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (notification.isRead) PolishCard else PolishIce
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (!notification.isRead) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(PolishBlue)
                        .padding(top = 4.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = notification.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Texto completo siempre visible: sin límite de líneas.
                Text(
                    text = notification.body,
                    fontSize = 13.sp,
                    color = PolishGrayText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatTimestamp(notification.timestamp),
                    fontSize = 11.sp,
                    color = PolishGrayText
                )
            }
        }
    }
}

@Composable
fun JobDetailCard(
    job: JobRequest,
    onChat: () -> Unit,
    onBids: () -> Unit,
    onCancel: () -> Unit,
    onRate: () -> Unit,
    onPay: () -> Unit
) {
    val statusColor = getStatusColor(job.status)
    val statusText = getStatusText(job.status)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PolishCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryBadge(category = job.category)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = job.title ?: job.category,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (job.description != null && job.description.isNotEmpty()) {
                Text(
                    text = job.description,
                    fontSize = 14.sp,
                    color = PolishGrayText,
                    lineHeight = 20.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = PolishBorder, thickness = 1.dp)

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Presupuesto",
                        fontSize = 12.sp,
                        color = PolishGrayText
                    )
                    Text(
                        text = formatCurrency(job.finalPrice ?: job.budgetMin ?: 0.0),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishBlue
                    )
                }
                if (job.professionalName != null) {
                    val proName = job.professionalName ?: ""
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Profesional",
                            fontSize = 12.sp,
                            color = PolishGrayText
                        )
                        Text(
                            text = proName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = PolishDark
                        )
                    }
                }
            }

            if (job.address != null && job.address.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = PolishGrayText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = job.address,
                        fontSize = 13.sp,
                        color = PolishGrayText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (job.department != null || job.municipality != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Home,
                        contentDescription = null,
                        tint = PolishGrayText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = listOfNotNull(job.municipality, job.department).joinToString(", "),
                        fontSize = 13.sp,
                        color = PolishGrayText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (job.status.uppercase()) {
                "OPEN", "ABIERTO" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBids,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                Icons.Default.Receipt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Ver ofertas")
                        }
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935)),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFE53935))
                            )
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Cancelar")
                        }
                    }
                }
                "ACCEPTED", "ACEPTADO", "IN_PROGRESS", "EN_PROGRESO" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onChat,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                Icons.Default.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Chat")
                        }
                        Button(
                            onClick = onPay,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = PolishGreen),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                Icons.Default.Payment,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pagar",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                "PENDING_RATING", "PENDIENTE_CALIFICACION" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onChat,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                Icons.Default.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Chat")
                        }
                        Button(
                            onClick = onRate,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Calificar",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                "COMPLETED", "COMPLETADO" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (job.clientRatingOfPro == null) {
                            Button(
                                onClick = onRate,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Calificar profesional",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Trabajo completado",
                                    fontSize = 14.sp,
                                    color = PolishGreen,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    repeat(5) { index ->
                                        Icon(
                                            if (index < (job.clientRatingOfPro ?: 0f).toInt()) Icons.Default.Star else Icons.Default.StarBorder,
                                            contentDescription = null,
                                            tint = Color(0xFFFFC107),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                "CANCELLED", "CANCELADO" -> {
                    Text(
                        text = "Trabajo cancelado",
                        fontSize = 14.sp,
                        color = Color(0xFFE53935),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (job.status.uppercase() == "CANCELLED" && job.counterOfferAmount != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Razón: ${job.completionReview ?: "No especificada"}",
                            fontSize = 13.sp,
                            color = PolishGrayText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                "NEGOTIATING", "NEGOCIANDO" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onChat,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                Icons.Default.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Chat")
                        }
                    }
                    if (job.counterOfferAmount != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFFF3E0)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Money,
                                    contentDescription = null,
                                    tint = Color(0xFFFF9800),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Contraoferta de ${job.counterOfferSender ?: "el profesional"}",
                                        fontSize = 13.sp,
                                        color = Color(0xFFE65100),
                                        fontWeight = FontWeight.Medium
                                    )
                                    val coAmount = job.counterOfferAmount ?: 0.0
                                    Text(
                                        text = formatCurrency(coAmount),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFE65100)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
fun ActiveJobsSection(
    jobs: List<JobRequest>,
    onJobClick: (JobRequest) -> Unit,
    onChatClick: (String) -> Unit,
    onCancelClick: (String) -> Unit,
    onRateClick: (String) -> Unit,
    onPayClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Trabajos activos",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PolishBlue.copy(alpha = 0.1f)
            ) {
                Text(
                    text = "${jobs.size}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (jobs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Work,
                        contentDescription = null,
                        tint = PolishGrayText,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No hay trabajos activos",
                        color = PolishGrayText,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            jobs.forEach { job ->
                JobDetailCard(
                    job = job,
                    onChat = {
                        job.professionalId?.let { onChatClick(job.id) }
                    },
                    onBids = { onJobClick(job) },
                    onCancel = { onCancelClick(job.id) },
                    onRate = { onRateClick(job.id) },
                    onPay = { onPayClick(job.id) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun PendingRatingSection(
    jobs: List<JobRequest>,
    onRateClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Por calificar",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFF9800).copy(alpha = 0.1f)
            ) {
                Text(
                    text = "${jobs.size}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF9800)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (jobs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Todos tus trabajos están calificados",
                    color = PolishGrayText,
                    fontSize = 14.sp
                )
            }
        } else {
            jobs.forEach { job ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRateClick(job.id) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFF9800),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = job.title ?: job.category,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PolishDark
                            )
                            Text(
                                text = "Califica a ${job.professionalName ?: "el profesional"}",
                                fontSize = 13.sp,
                                color = PolishGrayText
                            )
                        }
                        Icon(
                            Icons.Default.ArrowForwardIos,
                            contentDescription = null,
                            tint = Color(0xFFFF9800),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun CompletedJobsSection(
    jobs: List<JobRequest>
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Trabajos completados",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PolishGreen.copy(alpha = 0.1f)
            ) {
                Text(
                    text = "${jobs.size}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (jobs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = PolishGrayText,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Aún no has completado trabajos",
                        color = PolishGrayText,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            jobs.take(5).forEach { job ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = PolishCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = job.title ?: job.category,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PolishDark
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFC107),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = String.format("%.1f", job.clientRatingOfPro ?: 0f),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PolishDark
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "con ${job.professionalName ?: "Profesional"}",
                            fontSize = 13.sp,
                            color = PolishGrayText
                        )
                        val fp = job.finalPrice
                        if (fp != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatCurrency(fp),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PolishGreen
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun ChatScreen(
    jobId: String,
    messages: List<ChatMessage>,
    currentUserId: String?,
    onSendMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    var messageText by remember { mutableStateOf("") }
    val listState = rememberScrollState()

    LaunchedEffect(messages.size) {
        listState.animateScrollTo(listState.maxValue)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PolishBg)
    ) {
        Surface(
            color = PolishCard,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = PolishDark,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = "Chat",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishDark,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(listState)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            messages.forEach { message ->
                val isCurrentUser = message.senderId == currentUserId
                ChatBubble(
                    message = message,
                    isCurrentUser = isCurrentUser
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Chat,
                            contentDescription = null,
                            tint = PolishGrayText,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Inicia la conversación",
                            color = PolishGrayText,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }

        Surface(
            color = PolishCard,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it.capitalizeFirstLetter() },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Escribe un mensaje...") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PolishBlue,
                        unfocusedBorderColor = PolishBorder,
                        focusedContainerColor = PolishBg,
                        unfocusedContainerColor = PolishBg
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (messageText.isNotBlank()) {
                            onSendMessage(messageText)
                            messageText = ""
                        }
                    },
                    enabled = messageText.isNotBlank()
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = "Enviar",
                        tint = if (messageText.isNotBlank()) PolishBlue else PolishGrayText
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubble(
    message: ChatMessage,
    isCurrentUser: Boolean
) {
    val bubbleColor = if (isCurrentUser) PolishBlue else PolishCard
    val textColor = if (isCurrentUser) Color.White else PolishDark
    val alignment = if (isCurrentUser) Alignment.CenterEnd else Alignment.CenterStart

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 280.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isCurrentUser) 16.dp else 4.dp,
                bottomEnd = if (isCurrentUser) 4.dp else 16.dp
            ),
            color = bubbleColor,
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                if (!isCurrentUser) {
                    Text(
                        text = message.senderName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishBlue
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = message.text,
                    fontSize = 14.sp,
                    color = textColor,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatTimestamp(message.timestamp),
                    fontSize = 10.sp,
                    color = if (isCurrentUser) Color.White.copy(alpha = 0.7f) else PolishGrayText,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun CounterOfferDialog(
    currentAmount: Double?,
    onDismiss: () -> Unit,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onCounterOffer: (Double) -> Unit
) {
    var counterAmount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PolishCard,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "Contraoferta",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                if (currentAmount != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PolishIce
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Money,
                                contentDescription = null,
                                tint = PolishBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Monto propuesto",
                                    fontSize = 12.sp,
                                    color = PolishGrayText
                                )
                                Text(
                                    text = formatCurrency(currentAmount),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PolishBlue
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Tu contraoferta",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = PolishDark
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = counterAmount,
                    onValueChange = { newValue ->
                        if (newValue.all { it.isDigit() || it == '.' }) {
                            counterAmount = newValue
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Monto en COP") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PolishBlue,
                        unfocusedBorderColor = PolishBorder
                    )
                )
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val amount = counterAmount.toDoubleOrNull()
                        if (amount != null && amount > 0) {
                            onCounterOffer(amount)
                        }
                    },
                    enabled = (counterAmount.toDoubleOrNull() ?: 0.0) > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = PolishBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Enviar",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onReject,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935)),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFE53935))
                    )
                ) {
                    Text(text = "Rechazar")
                }
                OutlinedButton(
                    onClick = onAccept,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PolishGreen),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(PolishGreen)
                    )
                ) {
                    Text(text = "Aceptar")
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfessionalPortfolioSheet(
    professionalName: String,
    portfolioItems: List<Pair<String, String>>,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PolishCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .padding(horizontal = 140.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(PolishBorder)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Portafolio",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishDark
                    )
                    Text(
                        text = professionalName,
                        fontSize = 14.sp,
                        color = PolishGrayText
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = PolishGrayText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (portfolioItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            tint = PolishGrayText,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No hay trabajos en el portafolio",
                            color = PolishGrayText,
                            fontSize = 16.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp)
                ) {
                    items(portfolioItems) { (title, description) ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = PolishBg)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PolishDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = description,
                                    fontSize = 13.sp,
                                    color = PolishGrayText,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun JobHistorySection(
    jobs: List<JobRequest>,
    onJobClick: (JobRequest) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Historial de trabajos",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = PolishDark
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (jobs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Receipt,
                        contentDescription = null,
                        tint = PolishGrayText,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Sin historial de trabajos",
                        color = PolishGrayText,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            jobs.forEach { job ->
                JobHistoryItem(
                    job = job,
                    onClick = { onJobClick(job) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun JobHistoryItem(
    job: JobRequest,
    onClick: () -> Unit
) {
    val statusColor = getStatusColor(job.status)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PolishCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryIconCircle(
                category = job.category,
                size = 40.dp,
                iconSize = 20.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = job.title ?: job.category,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PolishDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = job.professionalName ?: "Sin asignar",
                    fontSize = 13.sp,
                    color = PolishGrayText
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = statusColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = getStatusText(job.status),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 11.sp,
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    )
                }
                val fp2 = job.finalPrice
                if (fp2 != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatCurrency(fp2),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishDark
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PolishGrayText.copy(alpha = 0.5f),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = PolishDark,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                fontSize = 14.sp,
                color = PolishGrayText,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
            if (actionText != null && onAction != null) {
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = PolishBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = actionText,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color = PolishBlue
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PolishCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )
            Text(
                text = label,
                fontSize = 12.sp,
                color = PolishGrayText
            )
        }
    }
}

@Composable
fun ErrorSnackBar(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFE53935),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                fontSize = 14.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Cerrar",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun SuccessSnackBar(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        color = PolishGreen,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                fontSize = 14.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Cerrar",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun ProfessionalSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            placeholder = {
                Text("Buscar profesionales...")
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Buscar",
                    tint = PolishGrayText
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Limpiar",
                            tint = PolishGrayText
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PolishBlue,
                unfocusedBorderColor = PolishBorder,
                focusedContainerColor = PolishCard,
                unfocusedContainerColor = PolishCard
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
            onClick = onFilterClick,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PolishCard)
        ) {
            Icon(
                Icons.Default.FilterList,
                contentDescription = "Filtros",
                tint = PolishBlue
            )
        }
    }
}

@Composable
fun CategoryFilterSection(
    categories: List<String>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Categorías",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = PolishDark
            )
            if (selectedCategory != null) {
                TextButton(onClick = { onCategorySelected(null) }) {
                    Text(
                        text = "Limpiar",
                        fontSize = 13.sp,
                        color = PolishBlue
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onCategorySelected(null) },
                    label = { Text("Todas") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PolishBlue,
                        selectedLabelColor = Color.White
                    )
                )
            }
            items(categories) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = {
                        onCategorySelected(if (selectedCategory == category) null else category)
                    },
                    label = { Text(category) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = getCategoryColor(category),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
    }
}

@Composable
fun ProfessionalGridCard(
    professional: ProfessionalModel,
    onClick: () -> Unit
) {
    val tagColor = getCategoryColor(professional.workCategory ?: "")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PolishCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box {
                if (professional.photoUrl != null) {
                    ZoomableImageUrl(
                        url = professional.photoUrl,
                        contentDescription = professional.name,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .border(3.dp, PolishBlue, CircleShape),
                        viewerStyle = ImageViewerStyle.PROFILE
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(PolishIce)
                            .border(3.dp, PolishBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = PolishBlue,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                if (professional.isOnline) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(PolishGreen)
                            .border(2.dp, PolishCard, CircleShape)
                            .align(Alignment.BottomEnd)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = professional.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (professional.workCategory != null) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = tagColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = professional.workCategory,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 11.sp,
                        color = tagColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = String.format("%.1f", professional.rating),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = PolishDark
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (professional.serviceCount == 1) "(1 reseña)"
                    else "(${professional.serviceCount} reseñas)",
                    fontSize = 12.sp,
                    color = PolishGrayText
                )
            }
        }
    }
}

@Composable
fun WeatherLocationHeader(
    location: String?
) {
    if (location != null && location.isNotEmpty()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.LocationOn,
                contentDescription = null,
                tint = PolishBlue,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = location,
                fontSize = 13.sp,
                color = PolishGrayText
            )
        }
    }
}

@Composable
fun JobStatsOverview(jobs: List<JobRequest>) {
    val activeCount = jobs.count {
        it.status.uppercase() in listOf("ACCEPTED", "ACEPTADO", "IN_PROGRESS", "EN_PROGRESO", "NEGOTIATING", "NEGOCIANDO")
    }
    val completedCount = jobs.count {
        it.status.uppercase() in listOf("COMPLETED", "COMPLETADO")
    }
    val pendingCount = jobs.count {
        it.status.uppercase() in listOf("OPEN", "ABIERTO", "PENDING", "PENDIENTE")
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(
            label = "Activos",
            value = "$activeCount",
            icon = Icons.Default.Work,
            color = PolishBlue
        )
        StatCard(
            label = "Completados",
            value = "$completedCount",
            icon = Icons.Default.Check,
            color = PolishGreen
        )
        StatCard(
            label = "Pendientes",
            value = "$pendingCount",
            icon = Icons.Default.Receipt,
            color = Color(0xFFFF9800)
        )
    }
}

@Composable
fun QuickActionsRow(
    onPostJob: () -> Unit,
    onSearchPro: () -> Unit,
    onWallet: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier
                .weight(1f)
                .clickable { onPostJob() },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PolishBlue)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Publicar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Card(
            modifier = Modifier
                .weight(1f)
                .clickable { onSearchPro() },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = PolishGreen)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Buscar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Card(
            modifier = Modifier
                .weight(1f)
                .clickable { onWallet() },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFF9800))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Payment,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Billetera",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun JobRequestFormStep(
    step: Int,
    totalSteps: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalSteps) { index ->
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        if (index <= step) PolishBlue else PolishBorder
                    )
            )
            if (index < totalSteps - 1) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(2.dp)
                        .background(
                            if (index < step) PolishBlue else PolishBorder
                        )
                )
            }
        }
    }
}

@Composable
fun ImageCaptureSection(
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    capturedImages: List<Uri>,
    onRemoveImage: (Uri) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Fotos del problema",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = PolishDark
        )
        Text(
            text = "Opcional - Ayuda al profesional a entender mejor",
            fontSize = 12.sp,
            color = PolishGrayText
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onCameraClick,
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Cámara", fontSize = 13.sp)
            }
            OutlinedButton(
                onClick = onGalleryClick,
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Galería", fontSize = 13.sp)
            }
        }

        if (capturedImages.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(capturedImages) { uri ->
                    Box(modifier = Modifier.size(80.dp)) {
                        AsyncImage(
                            model = uri,
                            contentDescription = "Imagen capturada",
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        IconButton(
                            onClick = { onRemoveImage(uri) },
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.TopEnd)
                                .background(
                                    Color.Black.copy(alpha = 0.5f),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Eliminar",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OnlineStatusDot(isOnline: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(if (isOnline) PolishGreen else PolishBorder)
            .border(2.dp, PolishCard, CircleShape)
    )
}

@Composable
fun CategoryTag(
    category: String,
    modifier: Modifier = Modifier
) {
    ServiceCategoryTag(category = category, modifier = modifier)
}

@Composable
fun RatingStars(
    rating: Float,
    modifier: Modifier = Modifier,
    starSize: Int = 16
) {
    Row(modifier = modifier) {
        repeat(5) { index ->
            Icon(
                imageVector = if (index < rating.toInt()) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = null,
                tint = Color(0xFFFFC107),
                modifier = Modifier.size(starSize.dp)
            )
        }
    }
}

@Composable
fun ReviewItem(
    rating: Float,
    text: String,
    reviewerName: String,
    timestamp: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RatingStars(rating = rating, starSize = 14)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = reviewerName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = PolishDark
                )
            }
            Text(
                text = timestamp,
                fontSize = 11.sp,
                color = PolishGrayText
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = text,
            fontSize = 13.sp,
            color = PolishGrayText,
            lineHeight = 18.sp
        )
    }
}

@Composable
fun PriceRangeDisplay(
    minPrice: Double,
    maxPrice: Double
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = PolishIce
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Money,
                contentDescription = null,
                tint = PolishBlue,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${formatCurrency(minPrice)} - ${formatCurrency(maxPrice)}",
                fontSize = 13.sp,
                color = PolishBlue,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    count: Int? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )
            if (count != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PolishBlue.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "$count",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishBlue
                    )
                }
            }
        }
        if (actionText != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionText,
                    fontSize = 14.sp,
                    color = PolishBlue
                )
            }
        }
    }
}

@Composable
fun ProfessionalAboutSection(
    description: String,
    specialties: List<String>,
    memberSince: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Sobre mí",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = PolishDark
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            fontSize = 14.sp,
            color = PolishGrayText,
            lineHeight = 20.sp
        )

        if (specialties.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Especialidades",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = PolishDark
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                specialties.forEach { specialty ->
                    CategoryTag(category = specialty)
                }
            }
        }

        if (memberSince.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Store,
                    contentDescription = null,
                    tint = PolishGrayText,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Miembro desde $memberSince",
                    fontSize = 13.sp,
                    color = PolishGrayText
                )
            }
        }
    }
}

@Composable
fun ProfessionalStatsRow(
    rating: Float,
    reviewCount: Int,
    completedJobs: Int,
    location: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = String.format("%.1f", rating),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishDark
                )
            }
            Text(
                text = "$reviewCount reseñas",
                fontSize = 12.sp,
                color = PolishGrayText
            )
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .height(40.dp)
                .background(PolishBorder)
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$completedJobs",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )
            Text(
                text = "Trabajos",
                fontSize = 12.sp,
                color = PolishGrayText
            )
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .height(40.dp)
                .background(PolishBorder)
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = PolishGrayText,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = location,
                    fontSize = 13.sp,
                    color = PolishDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "Ubicación",
                fontSize = 12.sp,
                color = PolishGrayText
            )
        }
    }
}

@Composable
fun ProfessionalPricingSection(
    hourlyRate: Double?,
    negotiable: Boolean = true
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Tarifas",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = PolishDark
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Money,
                    contentDescription = null,
                    tint = PolishBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Tarifa por hora",
                    fontSize = 14.sp,
                    color = PolishGrayText
                )
            }
            Text(
                text = if (hourlyRate != null) formatCurrency(hourlyRate) else "A convenir",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PolishBlue
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Balance,
                    contentDescription = null,
                    tint = PolishGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Negociación",
                    fontSize = 14.sp,
                    color = PolishGrayText
                )
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (negotiable) PolishGreen.copy(alpha = 0.1f) else Color(0xFFFFF3E0)
            ) {
                Text(
                    text = if (negotiable) "Disponible" else "No disponible",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (negotiable) PolishGreen else Color(0xFFE65100)
                )
            }
        }
    }
}

@Composable
fun ProfessionalReviewsSection(
    reviews: List<Pair<Float, String>>,
    totalRating: Float,
    totalReviews: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Reseñas",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = PolishDark
        )
        Spacer(modifier = Modifier.height(12.dp))

        val distribution = getRatingDistribution(reviews)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("%.1f", totalRating),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishDark
                )
                RatingStars(rating = totalRating, starSize = 18)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$totalReviews reseñas",
                    fontSize = 13.sp,
                    color = PolishGrayText
                )
            }

            Column(
                modifier = Modifier.width(180.dp)
            ) {
                for (i in 5 downTo 1) {
                    val count = distribution[i] ?: 0
                    val fraction = if (totalReviews > 0) count.toFloat() / totalReviews else 0f
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$i",
                            fontSize = 12.sp,
                            color = PolishGrayText,
                            modifier = Modifier.width(12.dp)
                        )
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = Color(0xFFFFC107),
                            trackColor = PolishBorder
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$count",
                            fontSize = 12.sp,
                            color = PolishGrayText,
                            modifier = Modifier.width(20.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val sampleReviews = listOf(
            Pair(5f, "Excelente trabajo, muy profesional y puntual. Lo recomiendo ampliamente."),
            Pair(4f, "Buen servicio, quedé satisfecho con el resultado. Volveré a contratarlo."),
            Pair(5f, "Muy recomendable, resolvería el problema rápidamente y con buena calidad.")
        )

        sampleReviews.forEach { (rating, text) ->
            ReviewItem(
                rating = rating,
                text = text,
                reviewerName = "Cliente verificado",
                timestamp = "Hace 2 días"
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun ProfessionalBottomActions(
    onHire: () -> Unit,
    onChat: () -> Unit,
    onViewPortfolio: () -> Unit
) {
    Surface(
        color = PolishCard,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onViewPortfolio,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Portafolio", fontSize = 13.sp)
                }

                OutlinedButton(
                    onClick = onChat,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Chatear", fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onHire,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PolishGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Contratar ahora",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientJobDetailScreen(
    job: JobRequest,
    applications: List<JobRequest>,
    viewModel: SharedViewModel,
    allMessages: List<ChatMessage> = emptyList(),
    onBack: () -> Unit,
    onCancel: () -> Unit = {},
    onRate: () -> Unit = {},
    /** Llamado cuando el cliente califica el servicio; vuelve al Inicio. */
    onRated: () -> Unit = {},
    /** Abre el chat como pantalla aparte (usado por solicitudes abiertas). */
    onOpenChat: (String) -> Unit = {},
    professionalPhotoUrl: String? = null,
    professionalWorkPhotos: String? = null,
    unreadCounts: Map<String, Int> = emptyMap()
) {
    // El detalle muestra el chat como hoja inferior solo cuando ya existe un
    // hilo propio de la solicitud: consulta directa, postulación aceptada o
    // trabajo en curso/finalizado. En una solicitud abierta el chat de cada
    // postulación se abre como pantalla aparte (`onOpenChat`), porque todavía
    // no hay una conversación única asociada a la solicitud.
    val jobStatus = job.status.uppercase()
    val canChat = job.isDirectChat() ||
        job.parentJobId != null ||
        jobStatus in listOf(
            "ACCEPTED", "ACEPTADO", "IN_PROGRESS", "EN_PROGRESO",
            "PENDING_RATING", "PENDIENTE_CALIFICACION",
            "COMPLETED", "COMPLETADO"
        )

    var chatTargetId by remember(job.id) { mutableStateOf(job.id) }
    var detailChatExpanded by remember(job.id) { mutableStateOf(false) }
    var showDetailRatingsSheet by remember { mutableStateOf(false) }
    val currentUser by viewModel.currentUser.collectAsState()
    // La tarjeta del detalle muestra al profesional si ya tomó el servicio o
    // es una consulta directa; sin profesional asignado, muestra el cliente.
    val showProfessionalCard = job.isDirectChat() || !job.professionalId.isNullOrBlank()
    val cardUserId = if (showProfessionalCard) job.professionalId else currentUser?.id
    var detailCardProfile by remember { mutableStateOf<UserProfile?>(null) }
    var detailCardRatings by remember { mutableStateOf<List<RatingDto>>(emptyList()) }
    LaunchedEffect(cardUserId) {
        val uid = cardUserId
        if (uid.isNullOrBlank()) {
            detailCardProfile = null
            detailCardRatings = emptyList()
            return@LaunchedEffect
        }
        detailCardProfile = try {
            viewModel.repository.getUserById(uid)
        } catch (e: Exception) {
            null
        }
        detailCardRatings = try {
            viewModel.repository.getUserRatings(uid)
        } catch (e: Exception) {
            emptyList()
        }
    }
    // Perfiles y calificaciones de quienes se postularon a esta solicitud.
    var applicantProfiles by remember { mutableStateOf<Map<String, UserProfile>>(emptyMap()) }
    var applicantRatings by remember { mutableStateOf<Map<String, List<RatingDto>>>(emptyMap()) }
    LaunchedEffect(applications.map { it.id }) {
        val profiles = mutableMapOf<String, UserProfile>()
        val ratings = mutableMapOf<String, List<RatingDto>>()
        applications.forEach { application ->
            val professionalId = application.professionalId
            if (!professionalId.isNullOrBlank()) {
                try {
                    viewModel.repository.getUserById(professionalId)?.let { profiles[application.id] = it }
                } catch (e: Exception) {
                    // Sin perfil disponible se usa el nombre de la postulación.
                }
                ratings[application.id] = try {
                    viewModel.repository.getUserRatings(professionalId)
                } catch (e: Exception) {
                    emptyList()
                }
            }
        }
        applicantProfiles = profiles
        applicantRatings = ratings
    }
    val presenceUserId = when {
        job.clientId == currentUser?.id -> job.professionalId
        job.professionalId == currentUser?.id -> job.clientId
        else -> job.professionalId ?: job.clientId
    }

    fun openDetailChat(targetId: String) {
        viewModel.selectJob(targetId)
        chatTargetId = targetId
        detailChatExpanded = true
    }

    // Regla de mensaje nuevo: si el cliente entra a la solicitud con mensajes
    // sin leer, la hoja se abre maximizada directamente. Se hace una sola vez
    // para no reabrirla si el usuario la cierra.
    var autoOpenedChat by remember(job.id) { mutableStateOf(false) }
    LaunchedEffect(job.id, unreadCounts) {
        if (autoOpenedChat || detailChatExpanded) return@LaunchedEffect
        if (canChat && (unreadCounts[job.id] ?: 0) > 0) {
            autoOpenedChat = true
            viewModel.selectJob(job.id)
            chatTargetId = job.id
            detailChatExpanded = true
        }
    }
    BackHandler(enabled = detailChatExpanded) { detailChatExpanded = false }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = if (canChat) 84.dp else 0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = PolishDark)
            }
            Text(
                text = "Detalle de la solicitud",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Solo en consulta directa se muestra la tarjeta del profesional.
        // En solicitudes publicadas, la información aparece en cada postulación.
        if (job.isDirectChat()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDetailRatingsSheet = true }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val cardName = if (showProfessionalCard) {
                    job.professionalName?.takeIf { it.isNotBlank() }
                        ?: detailCardProfile?.name?.takeIf { it.isNotBlank() }
                        ?: "Profesional"
                } else {
                    detailCardProfile?.name?.takeIf { it.isNotBlank() }
                        ?: currentUser?.name?.takeIf { it.isNotBlank() }
                        ?: "Cliente"
                }
                val cardPhoto = if (showProfessionalCard) {
                    professionalPhotoUrl?.takeIf { it.isNotBlank() }
                        ?: detailCardProfile?.profilePhotoUrl?.takeIf { it.isNotBlank() }
                } else {
                    detailCardProfile?.profilePhotoUrl?.takeIf { it.isNotBlank() }
                        ?: currentUser?.profilePhotoUrl?.takeIf { it.isNotBlank() }
                }
                val initials = cardName.trim().split(" ").take(2).map { it.take(1) }.joinToString("").uppercase()
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(3.dp, PolishBlue, CircleShape)
                        .background(PolishIce),
                    contentAlignment = Alignment.Center
                ) {
                    if (cardPhoto != null) {
                        ZoomableImageUrl(
                            url = cardPhoto,
                            contentDescription = "Foto de perfil",
                            modifier = Modifier.fillMaxSize(),
                            viewerStyle = ImageViewerStyle.PROFILE
                        )
                    } else {
                        Text(
                            text = initials.ifEmpty { "U" },
                            color = PolishBlue,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    val nameParts = cardName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                    val firstNameLine = if (nameParts.size >= 4) {
                        nameParts.take(2).joinToString(" ")
                    } else {
                        nameParts.firstOrNull() ?: cardName
                    }
                    val lastNameLine = when {
                        nameParts.size >= 4 -> nameParts.drop(2).joinToString(" ")
                        nameParts.size >= 2 -> nameParts.drop(1).joinToString(" ")
                        else -> ""
                    }
                    Text(
                        text = firstNameLine,
                        color = PolishDark,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = lastNameLine,
                            color = PolishDark,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Ver reseñas",
                            tint = PolishGrayText,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    val cardAvg = if (detailCardRatings.isNotEmpty()) {
                        detailCardRatings.map { it.stars }.average().toFloat()
                    } else {
                        detailCardProfile?.rating ?: currentUser?.rating ?: 0f
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f", cardAvg),
                            color = PolishDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (detailCardRatings.isNotEmpty()) " · ${detailCardRatings.size} reseñas" else " · Sin reseñas",
                            color = PolishGrayText,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    val cardLocation = listOfNotNull(
                        detailCardProfile?.municipality?.takeIf { it.isNotBlank() }
                            ?: if (!showProfessionalCard) currentUser?.municipality?.takeIf { it.isNotBlank() } else null,
                        detailCardProfile?.department?.takeIf { it.isNotBlank() }
                            ?: if (!showProfessionalCard) currentUser?.department?.takeIf { it.isNotBlank() } else null
                    ).distinct().joinToString(", ")
                    if (cardLocation.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = PolishGrayText,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = cardLocation,
                                color = PolishGrayText,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = PolishBg),
            border = BorderStroke(1.dp, PolishBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = job.title.ifEmpty { job.category },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                UserPresenceBadge(
                    userId = presenceUserId,
                    viewModel = viewModel,
                    testTag = "detail_user_presence"
                )
                if (job.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = job.description,
                        fontSize = 14.sp,
                        color = PolishGrayText
                    )
                }
                // La categoría ya se muestra en el encabezado; aquí solo el presupuesto.
                if (job.budgetMin > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Presupuesto: $${java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(job.budgetMin)}",
                        fontSize = 12.sp,
                        color = PolishGrayText
                    )
                }
                if (job.address.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = job.address,
                        fontSize = 12.sp,
                        color = PolishGrayText
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(getStatusColor(job.status))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = getStatusText(job.status),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                // Código de verificación para iniciar el servicio (solo lo ve el cliente).
                val verificationCode = job.verificationCode
                if (!verificationCode.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = PolishBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Código de verificación: $verificationCode",
                            fontSize = 13.sp,
                            color = PolishDark,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        val jobPhotos = job.photos
            ?.split("|")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?: emptyList()
        if (jobPhotos.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Fotos de la solicitud",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )
            Spacer(modifier = Modifier.height(8.dp))
            // El carrusel ya permite ampliar cada foto con un tap.
            PhotoCarousel(
                photos = jobPhotos,
                contentDescription = "Foto de la solicitud"
            )
        }

        val proPortfolioPhotos = professionalWorkPhotos
            ?.split("|")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?: emptyList()
        if (proPortfolioPhotos.isNotEmpty() && job.isDirectChat()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Portafolio del profesional",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )
            Spacer(modifier = Modifier.height(8.dp))
            PhotoCarousel(
                photos = proPortfolioPhotos,
                contentDescription = "Trabajo del portafolio"
            )
        }

        // Solicitudes publicadas: sin profesional asignado no se muestra la
        // tarjeta de perfil; aquí aparece cada profesional que se postuló.
        if (!job.isDirectChat() && job.parentJobId == null) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Profesionales postulados (${applications.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PolishDark
            )

            if (applications.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(PolishBlue.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = PolishBlue,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Aún no hay profesionales postulados",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishDark,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Cuando alguien se postule para este trabajo, verás su información aquí.",
                        fontSize = 13.sp,
                        color = PolishGrayText,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                applications.forEach { application ->
                    val applicantProfile = applicantProfiles[application.id]
                    val applicantReviews = applicantRatings[application.id].orEmpty()
                    val applicantName = applicantProfile?.name?.takeIf { it.isNotBlank() }
                        ?: application.professionalName
                        ?: "Profesional"
                    val applicantPhoto = applicantProfile?.profilePhotoUrl?.takeIf { it.isNotBlank() }
                    val nameParts = applicantName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                    val firstNameLine = if (nameParts.size >= 4) {
                        nameParts.take(2).joinToString(" ")
                    } else {
                        nameParts.firstOrNull() ?: applicantName
                    }
                    val lastNameLine = when {
                        nameParts.size >= 4 -> nameParts.drop(2).joinToString(" ")
                        nameParts.size >= 2 -> nameParts.drop(1).joinToString(" ")
                        else -> ""
                    }
                    val applicantAvg = if (applicantReviews.isNotEmpty()) {
                        applicantReviews.map { it.stars }.average().toFloat()
                    } else {
                        applicantProfile?.rating ?: 0f
                    }
                    val applicantLocation = listOfNotNull(
                        applicantProfile?.municipality?.takeIf { it.isNotBlank() },
                        applicantProfile?.department?.takeIf { it.isNotBlank() }
                    ).distinct().joinToString(", ")

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, PolishBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PolishGreen.copy(alpha = 0.14f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = PolishGreen,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Postulado",
                                        color = PolishGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.Top) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .border(3.dp, PolishBlue, CircleShape)
                                        .background(PolishIce),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (applicantPhoto != null) {
                                        ZoomableImageUrl(
                                            url = applicantPhoto,
                                            contentDescription = applicantName,
                                            modifier = Modifier.fillMaxSize(),
                                            viewerStyle = ImageViewerStyle.PROFILE
                                        )
                                    } else {
                                        Text(
                                            text = applicantName.trim().take(1).uppercase(),
                                            color = PolishBlue,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = firstNameLine,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PolishDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = lastNameLine,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PolishDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = Color(0xFFF59E0B),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = String.format(Locale.US, "%.1f", applicantAvg),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PolishDark
                                        )
                                        Text(
                                            text = if (applicantReviews.isNotEmpty()) " · ${applicantReviews.size} reseñas" else " · Sin reseñas",
                                            fontSize = 13.sp,
                                            color = PolishGrayText
                                        )
                                    }
                                    if (applicantLocation.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = PolishGrayText,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = applicantLocation,
                                                fontSize = 13.sp,
                                                color = PolishGrayText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = null,
                                            tint = PolishGrayText,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = formatApplicationAge(application.createdAt),
                                            fontSize = 13.sp,
                                            color = PolishGrayText
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = PolishBorder)
                            Spacer(modifier = Modifier.height(12.dp))
                            val appUnread = unreadCounts[application.id] ?: 0
                            Button(
                                onClick = { onOpenChat(application.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = PolishBlue),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    Icons.Default.Chat,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Chat con el profesional",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (appUnread > 0) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(ErrorRed)
                                            .border(1.5.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (appUnread > 9) "9+" else "$appUnread",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (job.status.uppercase() in listOf("PENDING_RATING", "PENDIENTE_CALIFICACION", "COMPLETED", "COMPLETADO") &&
            job.clientRatingOfPro == null
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onRate,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Calificar profesional", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }


        val canCancel = job.status.uppercase() !in listOf("COMPLETED", "COMPLETADO", "CANCELLED", "CANCELADO", "CLOSED", "CERRADO", "IN_PROGRESS", "EN_PROGRESO")
        if (canCancel) {
            Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = onCancel,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
            border = BorderStroke(1.5.dp, Color(0xFFDC2626)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Cancelar solicitud", color = Color(0xFFDC2626), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (canChat) {
        // Barra minimizada del chat: siempre visible en el detalle.
        val miniJobId = chatTargetId
        val miniUnread = unreadCounts[miniJobId] ?: 0
        val lastMsg = remember(allMessages, miniJobId) {
            allMessages.filter { it.jobId == miniJobId }.maxByOrNull { it.timestamp }
        }
        val preview = when {
            lastMsg == null -> "Toca para abrir la conversación"
            lastMsg.type == "image" -> "Foto"
            else -> lastMsg.text
        }
        val peerName = (
            applications.find { it.id == miniJobId }?.professionalName
                ?: job.professionalName
            )?.takeIf { it.isNotBlank() } ?: "el profesional"

        if (!detailChatExpanded) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                shape = RoundedCornerShape(Radius.Xl),
                color = PolishBlue,
                shadowElevation = 14.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { openDetailChat(miniJobId) }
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
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Abrir chat", tint = PolishBlue, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }

        // Hoja de chat maximizada dentro del detalle (no es pantalla aparte).
        AnimatedVisibility(
            visible = detailChatExpanded,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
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
                                onRated()
                            },
                            isDirectConsult = job.isDirectChat(),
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

    // Misma hoja de calificaciones y reseñas que el detalle del profesional.
    if (showDetailRatingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDetailRatingsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showDetailRatingsSheet = false },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = PolishDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Calificaciones y reseñas",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PolishDark
                        )
                        Text(
                            text = if (showProfessionalCard) {
                                job.professionalName?.takeIf { it.isNotBlank() } ?: "Profesional"
                            } else {
                                currentUser?.name?.takeIf { it.isNotBlank() } ?: "Cliente"
                            },
                            color = PolishGrayText,
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                if (detailCardRatings.isEmpty()) {
                    Text(
                        text = "Aún no tiene reseñas.",
                        color = PolishGrayText,
                        fontSize = 14.sp
                    )
                } else {
                    val dateFmt = remember { java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale("es", "CO")) }
                    detailCardRatings.forEach { rating ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = PolishBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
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
                                        color = PolishGrayText
                                    )
                                }
                                if (!rating.comment.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "\"${rating.comment}\"",
                                        fontSize = 13.sp,
                                        color = PolishDark
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
}
