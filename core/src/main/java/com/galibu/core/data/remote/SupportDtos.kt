package com.galibu.core.data.remote

/** Mensaje del chat de soporte (usuario o equipo de Bues App). */
data class SupportMessageDto(
    val id: String,
    val senderType: String,
    val senderName: String,
    val text: String,
    val createdAt: Long
)

/** Conversación de soporte del usuario con sus mensajes. */
data class SupportConversationDto(
    val id: String,
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val userRole: String = "",
    val kind: String = "SUPPORT",
    val status: String = "OPEN",
    val lastMessage: String = "",
    val lastMessageAt: Long = 0L,
    val unreadForUser: Int = 0,
    val unreadForMonitor: Int = 0,
    val messages: List<SupportMessageDto> = emptyList()
)

data class SendSupportMessageRequest(val text: String)
