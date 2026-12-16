package com.galibu.core.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galibu.core.data.remote.SupportConversationDto
import com.galibu.core.data.remote.SupportMessageDto
import com.galibu.core.ui.theme.PolishBg
import com.galibu.core.ui.theme.PolishBlue
import com.galibu.core.ui.theme.PolishBorder
import com.galibu.core.ui.theme.PolishDark
import com.galibu.core.ui.theme.PolishGrayText
import com.galibu.core.ui.viewmodels.SharedViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Pantalla de Ayuda y soporte: manual de uso de la app y chat directo con el
 * equipo de Bues App (el mismo que atiende el dashboard de monitoreo).
 */
@Composable
fun SupportScreen(
    viewModel: SharedViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PolishBg)
            // Teclado + navegación no tapan el input. Soporte no usa scroll externo:
            // el área de mensajes se contrae + el input queda fijo abajo.
            .imePadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = PolishDark
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ayuda y soporte",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PolishDark
                )
                Text(
                    text = "Manual de la app y chat con el equipo de Bues App",
                    fontSize = 12.sp,
                    color = PolishGrayText
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .border(1.dp, PolishBorder, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SupportTabButton(
                text = "Manual",
                selected = selectedTab == 0,
                modifier = Modifier.weight(1f)
            ) { selectedTab = 0 }
            SupportTabButton(
                text = "Chat de ayuda",
                selected = selectedTab == 1,
                modifier = Modifier.weight(1f)
            ) { selectedTab = 1 }
            SupportTabButton(
                text = "Sugerencias",
                selected = selectedTab == 2,
                modifier = Modifier.weight(1f)
            ) { selectedTab = 2 }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            0 -> ManualContent(modifier = Modifier.weight(1f))
            1 -> SupportChat(
                viewModel = viewModel,
                modifier = Modifier.weight(1f),
                loadConversation = { viewModel.repository.getSupportConversation() },
                sendMessage = { viewModel.repository.sendSupportMessage(it) },
                emptyTitle = "¿En qué podemos ayudarte?",
                emptyMessage = "Cuéntanos tu problema y el equipo de Bues App te responderá por aquí. " +
                    "También puedes empezar con un tema:",
                quickSuggestions = listOf(
                    "Tengo un problema con un servicio",
                    "Tengo una duda con mi pago o suscripción",
                    "No puedo entrar a mi cuenta"
                ),
                headerNote = "Este chat lo atiende el equipo de soporte de Bues App. " +
                    "No compartas contraseñas ni códigos.",
                placeholder = "Escribe tu mensaje…"
            )
            else -> SupportChat(
                viewModel = viewModel,
                modifier = Modifier.weight(1f),
                loadConversation = { viewModel.repository.getSuggestionConversation() },
                sendMessage = { viewModel.repository.sendSuggestionMessage(it) },
                emptyTitle = "Cuéntanos tu idea",
                emptyMessage = "Publica tu sugerencia y el equipo de Bues App te responderá por aquí. " +
                    "También puedes empezar con un tema:",
                quickSuggestions = listOf(
                    "Me gustaría que la app tuviera…",
                    "Sería útil poder…",
                    "Mi idea para mejorar Bues App es…"
                ),
                headerNote = "Este buzón lo atiende el equipo de Bues App. " +
                    "Gracias por ayudar a mejorar la app.",
                placeholder = "Escribe tu sugerencia…"
            )
        }
    }
}

@Composable
private fun SupportTabButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) PolishBlue else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else PolishGrayText
        )
    }
}

// ---------------------------------------------------------------------------
// Manual de uso
// ---------------------------------------------------------------------------

private data class ManualSection(
    val title: String,
    val icon: ImageVector,
    val intro: String,
    val bullets: List<String>
)

private fun manualSections(): List<ManualSection> = listOf(
    ManualSection(
        title = "Primeros pasos",
        icon = Icons.Default.Home,
        intro = "Bues App conecta clientes con profesionales de servicios del hogar y del día a día. " +
            "Todo se gestiona desde una sola cuenta.",
        bullets = listOf(
            "Regístrate con tu correo o con Google y verifica tu cuenta.",
            "Elige el modo Cliente o Profesional desde el perfil. Si usas ambos, la cuenta queda como BOTH.",
            "Completa tu nombre, teléfono, ubicación y foto para generar confianza.",
            "Activa las notificaciones para enterarte de mensajes, postulaciones y cambios de estado."
        )
    ),
    ManualSection(
        title = "Para clientes",
        icon = Icons.Default.Person,
        intro = "Publica lo que necesitas y elige al profesional que mejor se ajuste.",
        bullets = listOf(
            "Crea una solicitud con categoría, descripción, fotos y dirección.",
            "Recibe varias postulaciones y revisa el perfil, las calificaciones y el portafolio de cada profesional.",
            "Usa el chat para acordar el precio y los detalles. Bues App no fija ni cobra el precio del servicio.",
            "Cuando elijas, toca \"Contratar profesional\". Las demás postulaciones se cierran automáticamente.",
            "El día del servicio comparte el código de 6 dígitos que aparece en el detalle para que el profesional inicie.",
            "Al terminar, califica el servicio para ayudar a otros clientes."
        )
    ),
    ManualSection(
        title = "Para profesionales",
        icon = Icons.Default.Work,
        intro = "Muestra tu experiencia, postúlate a solicitudes y gestiona tus servicios.",
        bullets = listOf(
            "Completa categoría, descripción, tarifa y hasta 6 fotos de tu portafolio.",
            "Postúlate a solicitudes abiertas o atiende consultas directas de clientes.",
            "En una consulta directa, \"Contactar cliente\" abre el chat; la postulación se crea con tu primer mensaje.",
            "Al llegar al servicio, pide el código de 6 dígitos al cliente y escríbelo en \"Iniciar servicio\".",
            "Finaliza el servicio cuando termines; el cliente podrá calificarte.",
            "Los 3 primeros servicios son gratis. Después necesitas el plan Bues Pro."
        )
    ),
    ManualSection(
        title = "Chat, códigos y notificaciones",
        icon = Icons.Default.Notifications,
        intro = "Así funcionan la mensajería y la verificación de los servicios.",
        bullets = listOf(
            "Los mensajes sin leer muestran un número en Inicio y en el menú Mensajes.",
            "Dentro del detalle de una solicitud el chat se abre como hoja inferior; desde Mensajes se abre a pantalla completa.",
            "El código de verificación solo lo ve el cliente. El profesional lo solicita al iniciar el servicio.",
            "Si no recibes notificaciones, revisa los permisos de la app en los ajustes del teléfono.",
            "Puedes tocar una notificación para abrir directamente la solicitud relacionada."
        )
    ),
    ManualSection(
        title = "Pagos y suscripción",
        icon = Icons.Default.Star,
        intro = "Bues App no interviene en el pago del servicio: el acuerdo es entre cliente y profesional.",
        bullets = listOf(
            "El precio y la forma de pago se acuerdan por el chat.",
            "Bues App no cobra comisión ni retiene el dinero del servicio.",
            "El plan Pro se paga fuera de la app y se activa en tu cuenta.",
            "Puedes consultar el estado de tu plan en Perfil."
        )
    ),
    ManualSection(
        title = "Seguridad y privacidad",
        icon = Icons.Default.Lock,
        intro = "Protege tu cuenta y reporta cualquier situación extraña.",
        bullets = listOf(
            "No compartas tu contraseña ni tus códigos de verificación con nadie.",
            "Cambia tu contraseña desde Perfil → Cambiar contraseña.",
            "Para eliminar tu cuenta: Perfil → Eliminar cuenta. La cuenta se desactiva 30 días y puedes reactivarla iniciando sesión; después se eliminan tus datos personales y fotos.",
            "Si alguien incumple las normas, repórtalo por el chat de ayuda."
        )
    ),
    ManualSection(
        title = "Preguntas frecuentes",
        icon = Icons.Default.Help,
        intro = "Respuestas rápidas a las dudas más comunes.",
        bullets = listOf(
            "¿Puedo ser cliente y profesional? Sí, con una cuenta BOTH y un perfil completo en cada modo.",
            "¿Bues App cobra comisión? No. El precio se acuerda directamente en el chat.",
            "¿Qué pasa si nadie se postula? Puedes editar la solicitud o publicar una nueva.",
            "¿Qué pasa si el código de verificación falla? Pídele al cliente que revise el código en el detalle; si persiste, escribe a soporte.",
            "¿Cómo sé si un profesional es confiable? Revisa sus calificaciones, portafolio y verificación."
        )
    )
)

@Composable
private fun ManualContent(modifier: Modifier = Modifier) {
    val sections = remember { manualSections() }
    var expandedIndex by rememberSaveable { mutableStateOf(0) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PolishBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "¿Cómo podemos ayudarte?",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Este manual resume cómo usar Bues App. Si tu duda no está aquí, " +
                            "abre la pestaña \"Chat de ayuda\" y escríbenos.",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }
        itemsIndexed(sections) { index, section ->
            ManualSectionCard(
                section = section,
                expanded = expandedIndex == index,
                onToggle = {
                    expandedIndex = if (expandedIndex == index) -1 else index
                }
            )
        }
    }
}

@Composable
private fun ManualSectionCard(
    section: ManualSection,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, PolishBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PolishBlue.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = section.icon,
                        contentDescription = null,
                        tint = PolishBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = section.title,
                    color = PolishDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Contraer" else "Expandir",
                    tint = PolishGrayText
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = section.intro,
                        color = PolishGrayText,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    section.bullets.forEach { bullet ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = "•",
                                color = PolishBlue,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = bullet,
                                color = PolishDark,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Chat de ayuda
// ---------------------------------------------------------------------------

@Composable
private fun SupportChat(
    viewModel: SharedViewModel,
    modifier: Modifier = Modifier,
    loadConversation: suspend () -> SupportConversationDto,
    sendMessage: suspend (String) -> SupportMessageDto,
    emptyTitle: String,
    emptyMessage: String,
    quickSuggestions: List<String>,
    headerNote: String,
    placeholder: String
) {
    var conversation by remember { mutableStateOf<SupportConversationDto?>(null) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var sendError by remember { mutableStateOf<String?>(null) }
    var input by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val messages = conversation?.messages.orEmpty()

    // Sondeo mientras la pestaña está visible: el equipo de soporte responde
    // desde el dashboard y el usuario ve la respuesta sin salir del chat.
    LaunchedEffect(Unit) {
        while (isActive) {
            try {
                conversation = loadConversation()
                loadError = null
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                if (conversation == null) {
                    loadError = "No pudimos cargar el chat. Revisa tu conexión e inténtalo de nuevo."
                }
            } finally {
                loading = false
            }
            delay(4_000)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun send() {
        val text = input.trim()
        if (text.isEmpty() || sending) return
        sending = true
        sendError = null
        scope.launch {
            try {
                val sent = sendMessage(text)
                input = ""
                val current = conversation
                conversation = if (current == null) {
                    current
                } else {
                    current.copy(messages = current.messages + sent)
                }
            } catch (e: Exception) {
                sendError = "No se pudo enviar el mensaje. Inténtalo de nuevo."
            } finally {
                sending = false
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            when {
                loading && conversation == null -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PolishBlue)
                }

                conversation == null && loadError != null -> SupportEmptyState(
                    title = "Sin conexión",
                    message = loadError ?: "",
                    suggestions = emptyList(),
                    onSuggestion = {}
                )

                messages.isEmpty() -> SupportEmptyState(
                    title = emptyTitle,
                    message = emptyMessage,
                    suggestions = quickSuggestions,
                    onSuggestion = { input = it }
                )

                else -> LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text(
                            text = headerNote,
                            color = PolishGrayText,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp)
                        )
                    }
                    items(messages, key = { it.id }) { message ->
                        SupportBubble(message)
                    }
                }
            }
        }

        if (sendError != null) {
            Text(
                text = sendError ?: "",
                color = Color(0xFFDC2626),
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = {
                    input = it.take(2000)
                    sendError = null
                },
                modifier = Modifier.weight(1f),
                placeholder = { Text(placeholder, color = PolishGrayText, fontSize = 13.sp) },
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PolishBlue,
                    unfocusedBorderColor = PolishBorder,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { send() })
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { send() },
                enabled = input.isNotBlank() && !sending,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (input.isNotBlank() && !sending) PolishBlue else PolishBorder)
            ) {
                if (sending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun SupportEmptyState(
    title: String,
    message: String,
    suggestions: List<String>,
    onSuggestion: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(PolishBlue.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Chat,
                contentDescription = null,
                tint = PolishBlue,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            color = PolishDark,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = message,
            color = PolishGrayText,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            textAlign = TextAlign.Center
        )
        if (suggestions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            suggestions.forEach { suggestion ->
                Button(
                    onClick = { onSuggestion(suggestion) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = PolishDark
                    ),
                    border = BorderStroke(1.dp, PolishBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                ) {
                    Text(text = suggestion, fontSize = 12.sp, textAlign = TextAlign.Start)
                }
            }
        }
    }
}

@Composable
private fun SupportBubble(message: SupportMessageDto) {
    val fromSupport = message.senderType.equals("MONITOR", ignoreCase = true)
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale("es", "CO")) }
    val bubbleShape = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
        bottomStart = if (fromSupport) 4.dp else 16.dp,
        bottomEnd = if (fromSupport) 16.dp else 4.dp
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (fromSupport) Arrangement.Start else Arrangement.End
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(bubbleShape)
                .background(if (fromSupport) Color.White else PolishBlue)
                .border(
                    width = if (fromSupport) 1.dp else 0.dp,
                    color = if (fromSupport) PolishBorder else Color.Transparent,
                    shape = bubbleShape
                )
                .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            if (fromSupport) {
                Text(
                    text = message.senderName.takeIf { it.isNotBlank() } ?: "Soporte Bues App",
                    color = PolishBlue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = message.text,
                color = if (fromSupport) PolishDark else Color.White,
                fontSize = 14.sp,
                lineHeight = 19.sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = timeFormat.format(Date(message.createdAt)),
                color = if (fromSupport) PolishGrayText else Color.White.copy(alpha = 0.75f),
                fontSize = 9.sp,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}
