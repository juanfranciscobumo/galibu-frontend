package com.galibu.core.data.remote

/** Estado de presencia del otro participante en un chat. */
data class PresenceDto(
    val userId: String = "",
    val online: Boolean = false
)

/**
 * Versiones de los datos del usuario, calculadas por el backend.
 *
 * La app las consulta mientras está en primer plano y solo refresca la
 * pantalla visible cuando cambia la versión del dominio correspondiente.
 * Los valores son opacos: basta con compararlos con la lectura anterior.
 */
data class SyncStateDto(
    val jobs: Long = 0L,
    val chats: Long = 0L,
    val professionals: Long = 0L,
    val profile: Long = 0L
)
