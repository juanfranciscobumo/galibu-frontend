package com.galibu.core.data.remote

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Eventos de sesión terminada por el servidor (refresh rechazado de forma
 * definitiva). El autenticador de OkHttp corre en un hilo de red, así que
 * publica aquí el motivo y AppGraph se encarga de limpiar la sesión local y
 * avisar a la UI en el hilo principal.
 *
 * No se usa para cierres de sesión intencionales: [mute] silencia los avisos
 * mientras el repositorio hace logout o elimina la cuenta.
 */
object SessionEvents {

    const val REASON_SESSION_REPLACED = "SESSION_REPLACED"

    const val DEFAULT_SESSION_REPLACED_MESSAGE =
        "Tu sesión se cerró porque alguien inició sesión con tu cuenta en otro dispositivo o cambió el acceso a tu cuenta. Vuelve a iniciar sesión."

    const val GENERIC_SESSION_ENDED_MESSAGE =
        "Tu sesión terminó. Vuelve a iniciar sesión."

    data class Ended(val code: String?, val message: String?)

    private val _ended = MutableStateFlow<Ended?>(null)
    val ended: StateFlow<Ended?> = _ended.asStateFlow()

    @Volatile
    private var muted = false

    fun mute() {
        muted = true
    }

    fun unmute() {
        muted = false
    }

    fun notifyEnded(code: String?, message: String?) {
        if (muted) return
        _ended.value = Ended(code, message)
    }

    fun consumeEnded() {
        _ended.value = null
    }
}
