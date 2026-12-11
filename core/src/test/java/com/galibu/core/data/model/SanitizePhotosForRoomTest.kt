package com.galibu.core.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SanitizePhotosForRoomTest {

    @Test
    fun `keeps small Firebase Storage urls + blank skipped + invalid originals removed`() {
        val firebase = "https://firebasestorage.googleapis.com/v0/b/bucket/o/work_photos%2Fu1_p1.jpg?alt=media&token=x"
        val input = listOf(
            firebase,
            "",
            "data:image/jpeg;base64,AAAA",
            "content://media/1",
            "file:///tmp/a.jpg",
            "http://evil.example/a.jpg",
            "base64,AAAA"
        ).joinToString("|")

        assertEquals(firebase, sanitizePhotosForRoom(input))
    }

    @Test
    fun `keeps safe photos within size + skips individual huge value + caps total`() {
        val huge = "x".repeat(900_001)
        val one = "https://firebasestorage.googleapis.com/a"
        val two = "https://firebasestorage.googleapis.com/b"

        assertEquals(one, sanitizePhotosForRoom("$huge|$one"))
        assertEquals(one, sanitizePhotosForRoom("$one|$two", maxChars = one.length + 1))
        assertNull(sanitizePhotosForRoom("data:image/png;base64,AAAA"))
    }

    @Test
    fun `blank returns null`() {
        assertNull(sanitizePhotosForRoom(null))
        assertNull(sanitizePhotosForRoom(""))
        assertNull(sanitizePhotosForRoom("| |"))
    }
}
