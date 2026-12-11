package com.galibu.core

import com.galibu.core.data.remote.AuthResponseDto
import com.galibu.core.data.remote.LoginRequestDto
import com.galibu.core.data.model.UserProfile
import io.mockk.coEvery
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class SessionSwitchTest : BaseRepositoryTest() {

    private fun auth(user: UserProfile) = AuthResponseDto(
        accessToken = "access-${user.id}",
        refreshToken = "refresh-${user.id}",
        tokenType = "Bearer",
        expiresInSeconds = 3600,
        user = user
    )

    @Test
    fun `user A professional logout then user B client login resets session`() = runTest {
        val userA = createUser(id = "user-a", email = "a@test.com", role = "BOTH", name = "User A")
        val userB = createUser(id = "user-b", email = "b@test.com", role = "CLIENT", name = "User B")

        coEvery { mockApi.login(any()) } coAnswers {
            val req = firstArg<LoginRequestDto>()
            if (req.email == userA.email) auth(userA) else auth(userB)
        }
        coEvery { mockApi.jobs(any(), any(), any()) } returns emptyList()

        assertNull(repository.login(userA.email, "secreto123", "CLIENT"))
        testDispatcher.scheduler.runCurrent()
        assertEquals(userA.id, repository.currentUser.value?.id)

        repository.logout()
        testDispatcher.scheduler.runCurrent()
        assertNull(repository.currentUser.value)
        assertFalse(tokenStore.hasTokens())

        assertNull(repository.login(userB.email, "secreto123", "CLIENT"))
        testDispatcher.scheduler.runCurrent()

        assertEquals(userB.id, repository.currentUser.value?.id)
        assertEquals(userB.email, repository.currentUser.value?.email)
        assertEquals("CLIENT", repository.currentUser.value?.role)
        assertEquals("access-user-b", tokenStore.accessToken())
        assertEquals("refresh-user-b", tokenStore.refreshToken())
    }
}
