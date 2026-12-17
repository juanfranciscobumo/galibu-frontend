package com.galibu.core

import com.galibu.core.data.model.AppNotification
import com.galibu.core.data.model.UserProfile
import com.galibu.core.data.remote.SendSupportMessageRequest
import com.galibu.core.data.remote.SupportConversationDto
import com.galibu.core.data.remote.SupportMessageDto
import com.galibu.core.data.repository.GalibuRepository
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GalibuRepositoryTest : BaseRepositoryTest() {

    private fun setCurrentUser(user: UserProfile) {
        val currentUserField = GalibuRepository::class.java.getDeclaredField("_currentUser")
        currentUserField.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val currentUserFlow = currentUserField.get(repository) as MutableStateFlow<UserProfile?>
        currentUserFlow.value = user
    }

    @Test
    fun `public config delegates to backend`() = runTest {
        coEvery { mockApi.publicConfig() } returns mapOf("feature.coachmarks" to "false")

        val config = repository.getPublicConfig()

        assertEquals(mapOf("feature.coachmarks" to "false"), config)
    }

    @Test
    fun `suggestion conversation and send delegate to suggestions endpoints`() = runTest {
        val conversation = SupportConversationDto(
            id = "sug-1", userId = "u1", kind = "SUGGESTION",
            messages = listOf(SupportMessageDto("m1", "USER", "Ana", "Mi idea", 1L))
        )
        coEvery { mockApi.suggestionConversation() } returns conversation
        val slot = io.mockk.slot<SendSupportMessageRequest>()
        coEvery { mockApi.sendSuggestionMessage(capture(slot)) } returns
            SupportMessageDto("m2", "USER", "Ana", "Otra idea", 2L)

        val loaded = repository.getSuggestionConversation()
        val sent = repository.sendSuggestionMessage("Otra idea")

        assertEquals("SUGGESTION", loaded.kind)
        assertEquals("m2", sent.id)
        assertEquals("Otra idea", slot.captured.text)
        // El buzón de sugerencias usa sus propios endpoints, no los de soporte.
        coVerify(exactly = 0) { mockApi.supportConversation() }
        coVerify(exactly = 0) { mockApi.sendSupportMessage(any()) }
    }

    @Test
    fun `cancelJobRequest deletes local job`() = runTest {
        fakeJobDao.insertJob(createJob(id = "job_1"))

        repository.cancelJobRequest("job_1")

        assertNull(fakeJobDao.getJobByIdSync("job_1"))
        coVerify { mockApi.deleteJob("job_1") }
    }

    @Test
    fun `marking notification as read decreases unread count in flow`() = runTest {
        setCurrentUser(createUser(id = "client_1", email = "c@t.com", role = "CLIENT"))
        val now = System.currentTimeMillis()
        fakeNotificationDao.insertNotification(
            AppNotification(userId = "client_1", title = "A", body = "a", timestamp = now, isRead = false)
        )
        fakeNotificationDao.insertNotification(
            AppNotification(userId = "client_1", title = "B", body = "b", timestamp = now - 1_000, isRead = false)
        )
        fakeNotificationDao.insertNotification(
            AppNotification(
                userId = "client_1", title = "Vieja", body = "v",
                timestamp = now - 20L * 24 * 3600 * 1000, isRead = false
            )
        )

        val before = repository.getNotificationsFlow().first()
        assertEquals(2, before.size) // la de 20 días queda fuera de la ventana
        assertEquals(2, before.count { !it.isRead })

        val targetId = before.first { it.title == "A" }.id
        repository.markNotificationAsRead(targetId)

        val after = repository.getNotificationsFlow().first()
        assertEquals(1, after.count { !it.isRead })
    }

    @Test
    fun `hireProfessional reuses active job instead of creating`() = runTest {
        val active = createJob(
            id = "job_active",
            status = "NEGOTIATING",
            clientId = "client_1",
            professionalId = "pro_1"
        )
        coEvery { mockApi.jobs(any(), any(), any()) } returns listOf(active)
        setCurrentUser(createUser(id = "client_1", email = "c@t.com", role = "CLIENT"))

        val result = repository.hireProfessional("pro_1", "Pro", "Plomería", 40000.0, null)

        assertEquals("job_active", result)
        assertEquals("job_active", fakeJobDao.getJobByIdSync("job_active")?.id)
    }
}
