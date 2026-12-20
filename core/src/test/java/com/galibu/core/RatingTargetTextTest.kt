package com.galibu.core

import com.galibu.core.ui.components.ratingTargetText
import org.junit.Assert.assertEquals
import org.junit.Test

/** Texto "Comparte tu experiencia con el <rol> <nombre>." de la hoja de calificación. */
class RatingTargetTextTest {

    @Test
    fun `cliente califica al profesional con su nombre`() {
        assertEquals("el profesional Ana Pérez", ratingTargetText("profesional", "Ana Pérez"))
    }

    @Test
    fun `profesional califica al cliente con su nombre`() {
        assertEquals("el cliente Luis Gómez", ratingTargetText("cliente", "Luis Gómez"))
    }

    @Test
    fun `sin nombre muestra solo el rol`() {
        assertEquals("el profesional", ratingTargetText("profesional", ""))
        assertEquals("el cliente", ratingTargetText("cliente", "  "))
    }

    @Test
    fun `no duplica el rol si el nombre ya lo trae`() {
        assertEquals("el cliente", ratingTargetText("cliente", "el cliente"))
    }
}
