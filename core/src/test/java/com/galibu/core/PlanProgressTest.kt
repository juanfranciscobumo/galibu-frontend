package com.galibu.core

import com.galibu.core.ui.utils.PlanProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Barra y colores del plan en "Mi Plan". */
class PlanProgressTest {

    private val day = 24L * 60 * 60 * 1000

    @Test
    fun `free plan fraction reflects used services`() {
        assertEquals(0f, PlanProgress.freeUsedFraction(0, 3), 0.001f)
        assertEquals(1f / 3f, PlanProgress.freeUsedFraction(1, 3), 0.001f)
        assertEquals(2f / 3f, PlanProgress.freeUsedFraction(2, 3), 0.001f)
        assertEquals(1f, PlanProgress.freeUsedFraction(3, 3), 0.001f)
        assertEquals(0f, PlanProgress.freeUsedFraction(0, 0), 0.001f)
    }

    @Test
    fun `pro elapsed fraction grows toward expiration`() {
        val start = 1_000_000_000_000L
        val end = start + 30 * day

        assertEquals(0f, PlanProgress.proElapsedFraction(start, end, start), 0.001f)
        assertEquals(0.5f, PlanProgress.proElapsedFraction(start + 15 * day, end, start), 0.001f)
        assertEquals(1f, PlanProgress.proElapsedFraction(end + day, end, start), 0.001f)
        // Sin periodStart (backend antiguo) se aproxima con 30 dias.
        assertEquals(0.5f, PlanProgress.proElapsedFraction(end - 15 * day, end, null), 0.001f)
        assertEquals(0f, PlanProgress.proElapsedFraction(start, null, null), 0.001f)
    }

    @Test
    fun `bar color goes from green through orange to red`() {
        val green = PlanProgress.colorFor(0f)
        val third = PlanProgress.colorFor(1f / 3f)
        val orange = PlanProgress.colorFor(2f / 3f)
        val red = PlanProgress.colorFor(1f)

        // Verde: canal verde dominante.
        assertTrue(green.green > green.red && green.green > green.blue)
        // 1/3: menos intenso que el verde inicial y ya tendiendo a naranja.
        assertTrue(third.red > green.red)
        assertTrue(third.green < green.green)
        // 2/3: naranja (rojo alto, verde medio, azul bajo).
        assertTrue(orange.red > 0.9f && orange.green in 0.3f..0.6f && orange.blue < 0.2f)
        // Rojo al llegar al limite.
        assertTrue(red.red > 0.9f && red.green < 0.35f && red.blue < 0.35f)
    }
}
