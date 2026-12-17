package com.galibu.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import com.galibu.core.ui.utils.ImageUtils

class ImageUtilsTest {

    @Test
    fun `upgradeGoogleAvatarUrl pide 1024 px en vez de la miniatura de 96`() {
        val url = "https://lh3.googleusercontent.com/a-/ALV-UjXyz=s96-c"
        assertEquals(
            "https://lh3.googleusercontent.com/a-/ALV-UjXyz=s1024-c",
            ImageUtils.upgradeGoogleAvatarUrl(url)
        )
    }

    @Test
    fun `upgradeGoogleAvatarUrl agrega tamano cuando la URL no trae parametro`() {
        val url = "https://lh3.googleusercontent.com/a/ALV-UjXyz"
        assertEquals(
            "https://lh3.googleusercontent.com/a/ALV-UjXyz=s1024-c",
            ImageUtils.upgradeGoogleAvatarUrl(url)
        )
    }

    @Test
    fun `upgradeGoogleAvatarUrl no modifica URLs ajenas a Google`() {
        val url = "https://firebasestorage.googleapis.com/v0/b/bucket/o/profiles%2Fuid_avatar.jpg?alt=media&token=abc"
        assertEquals(url, ImageUtils.upgradeGoogleAvatarUrl(url))
    }

    @Test
    fun `upgradeGoogleAvatarUrl devuelve null para valores vacios`() {
        assertNull(ImageUtils.upgradeGoogleAvatarUrl(null))
        assertNull(ImageUtils.upgradeGoogleAvatarUrl(""))
        assertNull(ImageUtils.upgradeGoogleAvatarUrl("   "))
    }
}
