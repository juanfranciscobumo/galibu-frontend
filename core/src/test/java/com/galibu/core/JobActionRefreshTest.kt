package com.galibu.core

import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Tras contratar o rechazar una postulación desde el detalle de la solicitud,
 * Room debe quedar actualizado antes de que la acción termine para que la
 * pantalla cambie de inmediato sin salir y volver a entrar.
 */
class JobActionRefreshTest : BaseRepositoryTest() {

    @Test
    fun `clientAcceptJob updates parent to ASSIGNED and refreshes it from backend`() = runTest {
        val parent = createJob(id = "job_parent", status = "OPEN", clientId = "client_1")
        val application = createJob(
            id = "app_1", status = "NEGOTIATING", clientId = "client_1",
            professionalId = "pro_1", professionalName = "Carlos García"
        ).copy(parentJobId = parent.id)
        fakeJobDao.insertJob(parent)
        fakeJobDao.insertJob(application)
        val accepted = application.copy(status = "ACCEPTED")
        val serverParent = parent.copy(
            status = "ASSIGNED", professionalId = "pro_1", professionalName = "Carlos García"
        )
        coEvery { mockApi.clientAcceptJob(application.id) } returns accepted
        coEvery { mockApi.getJob(parent.id) } returns serverParent

        val result = repository.clientAcceptJob(application.id)

        assertEquals(application.id, result.id)
        assertEquals("ACCEPTED", fakeJobDao.getJobByIdSync(application.id)?.status)
        val updatedParent = fakeJobDao.getJobByIdSync(parent.id)
        assertEquals("ASSIGNED", updatedParent?.status)
        assertEquals("pro_1", updatedParent?.professionalId)
        assertEquals("Carlos García", updatedParent?.professionalName)
        coVerify { mockApi.getJob(parent.id) }
    }

    @Test
    fun `clientAcceptJob still updates parent locally when parent refresh fails`() = runTest {
        val parent = createJob(id = "job_parent", status = "OPEN", clientId = "client_1")
        val application = createJob(
            id = "app_1", status = "NEGOTIATING", clientId = "client_1",
            professionalId = "pro_1", professionalName = "Carlos García"
        ).copy(parentJobId = parent.id)
        fakeJobDao.insertJob(parent)
        fakeJobDao.insertJob(application)
        coEvery { mockApi.clientAcceptJob(application.id) } returns application.copy(status = "ACCEPTED")
        coEvery { mockApi.getJob(parent.id) } throws RuntimeException("sin red")

        repository.clientAcceptJob(application.id)

        val updatedParent = fakeJobDao.getJobByIdSync(parent.id)
        assertEquals("ASSIGNED", updatedParent?.status)
        assertEquals("pro_1", updatedParent?.professionalId)
        assertEquals("Carlos García", updatedParent?.professionalName)
        assertEquals("ACCEPTED", fakeJobDao.getJobByIdSync(application.id)?.status)
    }

    @Test
    fun `rejectApplication updates application to CANCELLED immediately`() = runTest {
        val parent = createJob(id = "job_parent", status = "OPEN", clientId = "client_1")
        val application = createJob(
            id = "app_1", status = "NEGOTIATING", clientId = "client_1",
            professionalId = "pro_1", professionalName = "Carlos García"
        ).copy(parentJobId = parent.id)
        fakeJobDao.insertJob(parent)
        fakeJobDao.insertJob(application)
        val rejected = application.copy(status = "CANCELLED")
        coEvery { mockApi.rejectApplication(application.id) } returns rejected
        coEvery { mockApi.getJob(application.id) } returns rejected

        repository.rejectApplication(application.id)

        assertEquals("CANCELLED", fakeJobDao.getJobByIdSync(application.id)?.status)
        assertEquals("OPEN", fakeJobDao.getJobByIdSync(parent.id)?.status)
        assertNull(fakeJobDao.getJobByIdSync(parent.id)?.professionalId)
    }
}
