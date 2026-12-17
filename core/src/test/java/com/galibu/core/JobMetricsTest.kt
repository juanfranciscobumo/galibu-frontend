package com.galibu.core

import com.galibu.core.data.model.JobRequest
import com.galibu.core.data.model.lastActivityAt
import com.galibu.core.data.model.serviceAmount
import org.junit.Assert.assertEquals
import org.junit.Test

/** Métricas de un servicio usadas en la pantalla Mi Plan. */
class JobMetricsTest {

    @Test
    fun `lastActivityAt prefers server updatedAt`() {
        val job = JobRequest(
            id = "j1",
            createdAt = 1_700_000_000_000L,
            updatedAt = 1_700_000_500_000L
        )

        assertEquals(1_700_000_500_000L, job.lastActivityAt())
    }

    @Test
    fun `lastActivityAt falls back to createdAt for legacy rows`() {
        val job = JobRequest(id = "j1", createdAt = 1_700_000_000_000L, updatedAt = 0L)

        assertEquals(1_700_000_000_000L, job.lastActivityAt())
    }

    @Test
    fun `lastActivityAt normalizes seconds to millis`() {
        // Backend defensivo: epoch en segundos se interpreta como ms.
        val job = JobRequest(id = "j1", createdAt = 1L, updatedAt = 1_700_000_000L)

        assertEquals(1_700_000_000_000L, job.lastActivityAt())
    }

    @Test
    fun `serviceAmount uses finalPrice when present`() {
        val job = JobRequest(id = "j1", budgetMin = 50_000.0, finalPrice = 80_000.0)

        assertEquals(80_000.0, job.serviceAmount(), 0.0)
    }

    @Test
    fun `serviceAmount falls back to budget when finalPrice is missing`() {
        // finalPrice nunca lo escribe el backend hoy: sin fallback los ingresos
        // de Mi Plan quedaban siempre en $0.
        val job = JobRequest(id = "j1", budgetMin = 50_000.0, finalPrice = null)

        assertEquals(50_000.0, job.serviceAmount(), 0.0)
    }
}
