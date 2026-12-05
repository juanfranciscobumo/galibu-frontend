package com.galibu.core.data.remote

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
