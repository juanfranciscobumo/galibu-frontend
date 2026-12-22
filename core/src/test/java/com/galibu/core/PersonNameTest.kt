package com.galibu.core

import com.galibu.core.ui.components.splitPersonName
import org.junit.Assert.assertEquals
import org.junit.Test

class PersonNameTest {

    @Test
    fun `splits two word name into first name and last name`() {
        assertEquals("Juan" to "Pérez", splitPersonName("Juan Pérez"))
    }

    @Test
    fun `splits three word name keeping rest on second line`() {
        assertEquals("Juan" to "Pérez Gómez", splitPersonName("Juan Pérez Gómez"))
    }

    @Test
    fun `splits four word name into two lines of two words`() {
        assertEquals("Juan Carlos" to "Pérez Gómez", splitPersonName("Juan Carlos Pérez Gómez"))
    }

    @Test
    fun `handles single word and blank names`() {
        assertEquals("Madonna" to "", splitPersonName("Madonna"))
        assertEquals("" to "", splitPersonName("   "))
    }
}
