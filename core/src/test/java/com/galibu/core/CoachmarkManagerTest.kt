package com.galibu.core

import com.galibu.core.ui.components.CoachmarkManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** El interruptor global del monitor apaga o enciende todos los coachmarks. */
class CoachmarkManagerTest {

    @Test
    fun `remote config toggles coachmarks`() {
        try {
            CoachmarkManager.applyRemoteConfig(null, mapOf("feature.coachmarks" to "false"))
            assertFalse(CoachmarkManager.isEnabled())

            CoachmarkManager.applyRemoteConfig(null, mapOf("feature.coachmarks" to "true"))
            assertTrue(CoachmarkManager.isEnabled())

            // Clave ausente o vacía no cambia el estado actual.
            CoachmarkManager.applyRemoteConfig(null, emptyMap())
            assertTrue(CoachmarkManager.isEnabled())
            CoachmarkManager.applyRemoteConfig(null, null)
            assertTrue(CoachmarkManager.isEnabled())
        } finally {
            CoachmarkManager.applyRemoteConfig(null, mapOf("feature.coachmarks" to "true"))
        }
    }
}
