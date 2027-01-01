package com.galibu.core.data.remote

import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException

/**
 * Rechazo definitivo del refresh token. [code] y [message] provienen del
 * cuerpo de error del backend (p. ej. `SESSION_REPLACED`), si venía.
 */
class SessionRejectedException(
    val code: String?,
    override val message: String?
) : java.io.IOException(message ?: "Sesión rechazada")

/** Extrae `code` y `message` del JSON de error del backend, si existen. */
internal fun parseSessionError(body: String?): Pair<String?, String?> {
    if (body.isNullOrBlank()) return null to null

    fun extract(field: String): String? {
        val pattern = "\"" + field + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
        val raw = Regex(pattern).find(body)?.groupValues?.getOrNull(1) ?: return null
        return raw
            .replace("\\n", "\n")
            .replace("\\\"", "\"")
            .replace("\\\\", "\\")
            .ifBlank { null }
    }

    return extract("code") to extract("message")
}

/**
 * On 401, tries a single synchronous refresh-token exchange and retries the
 * failed request once with the new access token.
 *
 * Session data is only cleared on a definitive rejection (refresh returns
 * null, or the server answers 401/403 to the refresh itself). Transient
 * failures (network errors, timeouts, 5xx) keep the stored tokens so the
 * session survives a brief outage and can refresh on a later request.
 * Concurrent 401s are single-flight: only one thread refreshes, the others
 * retry with the tokens it just stored.
 *
 * The [refreshCall] receives the stored refresh token. It must return fresh
 * tokens on success, null when the server definitively rejects the refresh
 * token, and throw on transient failures. It runs on OkHttp's background
 * thread, so blocking calls are allowed.
 *
 * When the session is definitively rejected, [onSessionEnded] receives the
 * backend error code/message (may be null). It runs outside the refresh lock
 * path on the OkHttp thread and must be thread-safe.
 */
class TokenAuthenticator(
    private val store: TokenStore,
    private val onSessionEnded: (String?, String?) -> Unit = { _, _ -> },
    private val refreshCall: (String) -> AuthResponseDto?
) : Authenticator {

    // El mismo TokenStore puede ser usado por varias instancias de ApiClient
    // (repositorio y ViewModels): compartir el candado evita refresh paralelos
    // con el mismo refresh token, que el backend interpretaría como reúso.
    private val refreshLock: Any = lockFor(store)

    private companion object {
        private val locks = java.util.concurrent.ConcurrentHashMap<TokenStore, Any>()

        fun lockFor(store: TokenStore): Any = locks.computeIfAbsent(store) { Any() }
    }

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) {
            return null
        }
        // Don't try to refresh the refresh call itself.
        if (response.request.url.encodedPath.endsWith("/auth/refresh")) {
            return null
        }
        val failedAccess = response.request.header("Authorization")
            ?.removePrefix("Bearer")?.trim()
        synchronized(refreshLock) {
            // Another thread already refreshed since this request was sent:
            // retry with the tokens it stored instead of refreshing again.
            val currentAccess = store.accessToken()
            if (!failedAccess.isNullOrEmpty() && currentAccess != null && currentAccess != failedAccess) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccess")
                    .build()
            }
            val refreshToken = store.refreshToken() ?: return null
            val fresh = try {
                refreshCall(refreshToken)
            } catch (e: SessionRejectedException) {
                // Rechazo definitivo con motivo del backend (p. ej. la sesión
                // fue reemplazada por un login en otro dispositivo).
                store.clear()
                onSessionEnded(e.code, e.message)
                return null
            } catch (e: HttpException) {
                // 401/403 al refrescar: rechazo definitivo, se limpia la sesión.
                // Otros códigos (5xx): transitorio, se conserva.
                if (e.code() == 401 || e.code() == 403) {
                    store.clear()
                    val body = try {
                        e.response()?.errorBody()?.string()
                    } catch (ignored: Exception) {
                        null
                    }
                    val (code, message) = parseSessionError(body)
                    onSessionEnded(code, message)
                }
                return null
            } catch (e: Exception) {
                // Fallo transitorio (red, timeout): conservar la sesión.
                return null
            }
            if (fresh == null) {
                store.clear()
                onSessionEnded(null, null)
                return null
            }
            store.saveTokens(fresh.accessToken, fresh.refreshToken)
            return response.request.newBuilder()
                .header("Authorization", "Bearer ${fresh.accessToken}")
                .build()
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
