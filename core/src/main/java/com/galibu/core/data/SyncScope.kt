package com.galibu.core.data

/**
 * Dominios que pueden cambiar en el backend y que las pantallas observan para
 * refrescarse al instante. Cada pantalla escucha solo los que muestra.
 */
enum class SyncScope {
    /** Solicitudes, postulaciones y estados de servicio. */
    JOBS,

    /** Mensajes de chat (conteos y conversaciones). */
    CHATS,

    /** Directorio de profesionales. */
    PROFESSIONALS,

    /** Perfil y plan del usuario. */
    PROFILE
}
