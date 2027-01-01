package com.galibu.core

import com.galibu.core.data.remote.SessionEvents
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class SessionEndedTest : BaseRepositoryTest() {

    @After
    fun resetSessionEvents() {
        SessionEvents.unmute()
        SessionEvents.consumeEnded()
    }

    @Test
    fun `endSessionLocally purges every local trace without calling backend logout`() = runTest {
        val user = createUser(id = "u1", email = "u1@test.com")
        tokenStore.saveTokens("access-1", "refresh-1")
        coEvery { mockApi.getMe() } returns user
        fakeJobDao.insertJob(createJob(id = "job_1", clientId = "u1"))
        repository.restoreSession()
        assertEquals("u1", repository.currentUser.value?.id)

        repository.endSessionLocally()

        assertNull(repository.currentUser.value)
        assertFalse(tokenStore.hasTokens())
        assertNull(fakeJobDao.getJobByIdSync("job_1"))
        assertNull(fakeUserDao.getUserByIdSync("u1"))
        coVerify(exactly = 0) { mockApi.logout() }
        verify { mockFirebase.firebaseSignOut() }
        assertNull(SessionEvents.ended.value)
    }

    @Test
    fun `explicit logout suppresses session replaced notice from in-flight refresh`() = runTest {
        tokenStore.saveTokens("access-1", "refresh-1")
        coEvery { mockApi.logout() } coAnswers {
            SessionEvents.notifyEnded(SessionEvents.REASON_SESSION_REPLACED, "Sesión reemplazada.")
        }

        repository.logout()

        assertNull(SessionEvents.ended.value)

        SessionEvents.notifyEnded("OTHER", "motivo")
        assertEquals("OTHER", SessionEvents.ended.value?.code)
    }

    @Test
    fun `failed deleteAccount leaves session events unmuted`() = runTest {
        val body = """{"status":409,"message":"Tienes solicitudes activas"}"""
        coEvery { mockApi.deleteMe() } throws HttpException(
            Response.error<Any>(409, body.toResponseBody())
        )

        assertEquals(
            "No puedes eliminar tu cuenta mientras tengas solicitudes activas.",
            repository.deleteAccount()
        )

        SessionEvents.notifyEnded("OTHER", null)
        assertEquals("OTHER", SessionEvents.ended.value?.code)
    }
}
