package com.galibu.core

import com.galibu.core.data.remote.AuthResponseDto
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException

class AuthFlowTest : BaseRepositoryTest() {

    private fun tokens(user: com.galibu.core.data.model.UserProfile) =
        AuthResponseDto("access-1", "refresh-1", "Bearer", 3600L, user)

    private fun http409(): HttpException {
        val ex = mockk<HttpException>()
        every { ex.code() } returns 409
        return ex
    }

    @Test
    fun `loginWithGoogle stores tokens and sets user`() = runTest {
        val user = createUser(id = "g1", email = "g@test.com", role = "PROFESSIONAL")
        coEvery { mockApi.google(any()) } returns tokens(user)
        coEvery { mockApi.updateMe(any()) } returns user

        val error = repository.loginWithGoogle(
            idToken = "google-token",
            email = "g@test.com",
            name = "G",
            avatarUrl = null,
            role = "PROFESSIONAL"
        )

        assertNull(error)
        assertEquals("g1", repository.currentUser.value?.id)
        assertTrue(tokenStore.hasTokens())
    }

    @Test
    fun `loginWithGoogle keeps stored Firebase avatar instead of reuploading Google photo`() = runTest {
        val storedAvatar =
            "https://firebasestorage.googleapis.com/v0/b/test/o/profiles%2Fg1_avatar_x.jpg?alt=media&token=stored-token"
        val user = createUser(id = "g1", email = "g@test.com", role = "CLIENT").copy(profilePhotoUrl = storedAvatar)
        coEvery { mockApi.google(any()) } returns tokens(user)
        coEvery { mockApi.updateMe(any()) } returns user

        val error = repository.loginWithGoogle(
            idToken = "google-token",
            email = "g@test.com",
            name = "G",
            avatarUrl = "https://lh3.googleusercontent.com/a/ACg8oc-test=s96-c",
            role = "CLIENT"
        )

        assertNull(error)
        // La foto ya alojada se conserva tal cual y no se vuelve a subir la de
        // Google: re-subir rotaba el token y dejaba la URL guardada en 403.
        assertEquals(storedAvatar, repository.currentUser.value?.profilePhotoUrl)
        io.mockk.coVerify(exactly = 0) { mockFirebase.uploadProfilePhoto(any(), any()) }
    }

    @Test
    fun `loginWithGoogle refuses blank token`() = runTest {
        val error = repository.loginWithGoogle(
            idToken = null,
            email = "g@test.com",
            name = "G",
            avatarUrl = null,
            role = "PROFESSIONAL"
        )

        assertNotNull(error)
        assertNull(repository.currentUser.value)
    }

    @Test
    fun `login maps 401 to credentials message`() = runTest {
        val ex = mockk<HttpException>()
        every { ex.code() } returns 401
        coEvery { mockApi.login(any()) } throws ex

        val msg = repository.login("a@test.com", "wrong", "CLIENT")

        assertTrue(msg != null && msg.contains("incorrectos"))
        assertTrue(!tokenStore.hasTokens())
    }

    @Test
    fun `login with opposite role keeps existing role`() = runTest {
        val existing = createUser(id = "u1", email = "a@test.com", role = "PROFESSIONAL")
        coEvery { mockApi.login(any()) } returns tokens(existing)
        tokenStore.saveTokens("a", "r")

        val msg = repository.login("a@test.com", "secreto123", "CLIENT")

        assertNull(msg)
        assertEquals("PROFESSIONAL", repository.currentUser.value?.role)
        assertTrue(tokenStore.hasTokens())
    }

    @Test
    fun `register with google token creates session`() = runTest {
        val user = createUser(id = "g2", email = "n@test.com", role = "PROFESSIONAL")
        coEvery { mockApi.google(any()) } returns tokens(user)
        coEvery { mockApi.updateMe(any()) } returns user

        repository.registerUser(
            context = mockk(relaxed = true),
            name = "Nuevo",
            email = "n@test.com",
            phone = "+57300111",
            password = "",
            role = "PROFESSIONAL",
            profilePhotoUrl = "data:image/png;base64,AAA",
            googleIdToken = "google-token"
        )

        assertEquals("g2", repository.currentUser.value?.id)
        assertTrue(tokenStore.hasTokens())
    }

    @Test
    fun `register conflict with opposite role fails with EMAIL_EXISTS`() = runTest {
        val existing = createUser(id = "e1", email = "e@test.com", role = "CLIENT")
        coEvery { mockApi.register(any()) } throws http409()
        coEvery { mockApi.login(any()) } returns tokens(existing)

        var message: String? = null
        try {
            repository.registerUser(
                context = mockk(relaxed = true),
                name = "E",
                email = "e@test.com",
                phone = "+57300222",
                password = "secreto123",
                role = "PROFESSIONAL",
                profilePhotoUrl = "data:image/png;base64,AAA"
            )
        } catch (e: IllegalStateException) {
            message = e.message
        }

        assertTrue(message != null && message.contains("EMAIL_EXISTS"))
        assertNull(repository.currentUser.value)
        assertFalse(tokenStore.hasTokens())
    }

    @Test
    fun `register conflict with same role fails with EMAIL_EXISTS`() = runTest {
        val existing = createUser(id = "e1", email = "e@test.com", role = "CLIENT")
        coEvery { mockApi.register(any()) } throws http409()
        coEvery { mockApi.login(any()) } returns tokens(existing)

        var message: String? = null
        try {
            repository.registerUser(
                context = mockk(relaxed = true),
                name = "E",
                email = "e@test.com",
                phone = "+57300333",
                password = "secreto123",
                role = "CLIENT"
            )
        } catch (e: IllegalStateException) {
            message = e.message
        }

        assertTrue(message != null && message.contains("EMAIL_EXISTS"))
        assertNull(repository.currentUser.value)
    }
}
