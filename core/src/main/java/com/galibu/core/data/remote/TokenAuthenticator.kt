package com.galibu.core.data.remote

import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException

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
 */
class TokenAuthenticator(
    private val store: TokenStore,
    private val refreshCall: (String) -> AuthResponseDto?
) : Authenticator {

    private val refreshLock = Any()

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
            } catch (e: HttpException) {
                // 401/403 al refrescar: rechazo definitivo, se limpia la sesión.
                // Otros códigos (5xx): transitorio, se conserva.
                if (e.code() == 401 || e.code() == 403) {
                    store.clear()
                }
                return null
            } catch (e: Exception) {
                // Fallo transitorio (red, timeout): conservar la sesión.
                return null
            }
            if (fresh == null) {
                store.clear()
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
