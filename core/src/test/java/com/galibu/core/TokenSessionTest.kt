package com.galibu.core

import com.galibu.core.data.remote.InMemoryTokenStorage
import com.galibu.core.data.remote.SessionRejectedException
import com.galibu.core.data.remote.TokenAuthenticator
import com.galibu.core.data.remote.TokenStore
import com.galibu.core.data.remote.parseSessionError
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import java.io.IOException

class TokenSessionTest {

    private fun request(url: String = "http://localhost:8080/api/jobs"): Request {
        return Request.Builder().url(url).build()
    }

    private fun denied(request: Request, prior: Response? = null): Response {
        val builder = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
        if (prior != null) {
            builder.priorResponse(prior)
        }
        return builder.build()
    }

    @Test
    fun `TokenStore roundtrip and clear`() {
        val store = TokenStore(InMemoryTokenStorage())

        assertTrue(!store.hasTokens())
        store.saveTokens("a1", "r1")
        assertTrue(store.hasTokens())
        assertEquals("a1", store.accessToken())
        assertEquals("r1", store.refreshToken())
        store.clear()
        assertTrue(!store.hasTokens())
        assertNull(store.accessToken())
    }

    @Test
    fun `authenticator returns null without refresh token`() {
        val store = TokenStore(InMemoryTokenStorage())
        val auth = TokenAuthenticator(store) { null }

        assertNull(auth.authenticate(null, denied(request())))
    }

    @Test
    fun `authenticator refreshes once and retries with new token`() {
        val store = TokenStore(InMemoryTokenStorage())
        store.saveTokens("old-access", "good-refresh")
        val auth = TokenAuthenticator(store) { refresh ->
            if (refresh == "good-refresh") {
                com.galibu.core.data.remote.AuthResponseDto(
                    accessToken = "new-access",
                    refreshToken = "new-refresh"
                )
            } else {
                null
            }
        }

        val retry = auth.authenticate(null, denied(request()))

        assertTrue(retry != null)
        assertEquals("Bearer new-access", retry!!.header("Authorization"))
        assertEquals("new-access", store.accessToken())
        assertEquals("new-refresh", store.refreshToken())
    }

    @Test
    fun `authenticator gives up when refresh fails and clears tokens`() {
        val store = TokenStore(InMemoryTokenStorage())
        store.saveTokens("old-access", "bad-refresh")
        val auth = TokenAuthenticator(store) { null }

        assertNull(auth.authenticate(null, denied(request())))
        assertTrue(!store.hasTokens())
    }

    @Test
    fun `authenticator keeps session on transient network failure`() {
        val store = TokenStore(InMemoryTokenStorage())
        store.saveTokens("old-access", "good-refresh")
        val auth = TokenAuthenticator(store) { throw IOException("sin conexión") }

        assertNull(auth.authenticate(null, denied(request())))
        assertEquals("old-access", store.accessToken())
        assertEquals("good-refresh", store.refreshToken())
    }

    @Test
    fun `authenticator keeps session on server error during refresh`() {
        val store = TokenStore(InMemoryTokenStorage())
        store.saveTokens("old-access", "good-refresh")
        val auth = TokenAuthenticator(store) {
            throw HttpException(retrofit2.Response.error<Any>(500, "".toResponseBody()))
        }

        assertNull(auth.authenticate(null, denied(request())))
        assertEquals("old-access", store.accessToken())
        assertEquals("good-refresh", store.refreshToken())
    }

    @Test
    fun `authenticator clears session when refresh is rejected with 401`() {
        val store = TokenStore(InMemoryTokenStorage())
        store.saveTokens("old-access", "revoked-refresh")
        val auth = TokenAuthenticator(store) {
            throw HttpException(retrofit2.Response.error<Any>(401, "".toResponseBody()))
        }

        assertNull(auth.authenticate(null, denied(request())))
        assertTrue(!store.hasTokens())
    }

    @Test
    fun `authenticator reports session replaced reason and clears tokens`() {
        val store = TokenStore(InMemoryTokenStorage())
        store.saveTokens("old-access", "revoked-refresh")
        var endedCode: String? = "unset"
        var endedMessage: String? = "unset"
        val auth = TokenAuthenticator(
            store = store,
            refreshCall = {
                throw SessionRejectedException("SESSION_REPLACED", "Tu sesión se cerró.")
            },
            onSessionEnded = { code, message ->
                endedCode = code
                endedMessage = message
            }
        )

        assertNull(auth.authenticate(null, denied(request())))
        assertTrue(!store.hasTokens())
        assertEquals("SESSION_REPLACED", endedCode)
        assertEquals("Tu sesión se cerró.", endedMessage)
    }

    @Test
    fun `authenticator reports backend reason from 401 refresh body`() {
        val store = TokenStore(InMemoryTokenStorage())
        store.saveTokens("old-access", "revoked-refresh")
        var endedCode: String? = null
        var endedMessage: String? = null
        val body = """{"status":401,"code":"SESSION_REPLACED","message":"Sesión reemplazada."}"""
        val auth = TokenAuthenticator(
            store = store,
            refreshCall = {
                throw HttpException(
                    retrofit2.Response.error<Any>(401, body.toResponseBody())
                )
            },
            onSessionEnded = { code, message ->
                endedCode = code
                endedMessage = message
            }
        )

        assertNull(auth.authenticate(null, denied(request())))
        assertTrue(!store.hasTokens())
        assertEquals("SESSION_REPLACED", endedCode)
        assertEquals("Sesión reemplazada.", endedMessage)
    }

    @Test
    fun `parseSessionError extracts code and message from backend body`() {
        val (code, message) = parseSessionError(
            """{"status":401,"code":"SESSION_REPLACED","message":"Tu sesión se cerró."}"""
        )

        assertEquals("SESSION_REPLACED", code)
        assertEquals("Tu sesión se cerró.", message)
    }

    @Test
    fun `authenticator reuses tokens refreshed by a concurrent request`() {
        val store = TokenStore(InMemoryTokenStorage())
        store.saveTokens("old-access", "good-refresh")
        var calls = 0
        val auth = TokenAuthenticator(store) { refresh ->
            calls++
            if (refresh == "good-refresh") {
                com.galibu.core.data.remote.AuthResponseDto(
                    accessToken = "new-access",
                    refreshToken = "new-refresh"
                )
            } else {
                null
            }
        }
        val staleRequest = Request.Builder()
            .url("http://localhost:8080/api/jobs")
            .header("Authorization", "Bearer old-access")
            .build()

        val first = auth.authenticate(null, denied(staleRequest))
        val second = auth.authenticate(null, denied(staleRequest))

        assertEquals("Bearer new-access", first!!.header("Authorization"))
        assertEquals("Bearer new-access", second!!.header("Authorization"))
        assertEquals(1, calls)
    }

    @Test
    fun `authenticator does not loop on repeated 401`() {
        val store = TokenStore(InMemoryTokenStorage())
        store.saveTokens("a", "r")
        var calls = 0
        val auth = TokenAuthenticator(store) {
            calls++
            com.galibu.core.data.remote.AuthResponseDto(accessToken = "n", refreshToken = "n2")
        }

        val first = denied(request())
        val second = denied(request(), first)

        assertNull(auth.authenticate(null, second))
        assertEquals(0, calls)
    }
}
