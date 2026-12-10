package com.galibu.core.data.firebase

import com.galibu.core.data.remote.ApiService
import com.galibu.core.data.remote.StorageUploadResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import okhttp3.MultipartBody
import okio.Buffer
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FirebaseServiceStorageTest {

    @Test
    fun `work photo bytes are sent to authenticated backend not Firebase Storage`() = runTest {
        val api = mockk<ApiService>()
        val service = FirebaseService(api)
        val original = byteArrayOf(1, 2, 3, 4, 5)
        val kind = slot<String>()
        val photoId = slot<String>()
        val part = slot<MultipartBody.Part>()
        val uploadedUrl = "https://firebasestorage.googleapis.com/v0/b/test/o/x?alt=media&token=x"

        coEvery {
            api.uploadStorageImage(
                kind = capture(kind),
                photoId = capture(photoId),
                imageId = null,
                jobId = null,
                file = capture(part)
            )
        } returns StorageUploadResponse(url = uploadedUrl, contentType = "image/png")

        val result = service.uploadWorkPhoto(userId = "must-not-choose-path", photoId = "work_1", photoBytes = original)

        assertEquals(uploadedUrl, result)
        assertEquals("work", kind.captured)
        assertEquals("work_1", photoId.captured)
        val body = Buffer()
        part.captured.body.writeTo(body)
        assertArrayEquals(original, body.readByteArray())
        assertEquals("application/octet-stream", part.captured.body.contentType().toString())
    }

    @Test
    fun `profile photo uses backend profile kind`() = runTest {
        val api = mockk<ApiService>()
        val service = FirebaseService(api)
        val uploadedUrl = "https://firebasestorage.googleapis.com/v0/b/test/o/x?alt=media&token=x"
        coEvery {
            api.uploadStorageImage(
                kind = "profile",
                photoId = null,
                imageId = null,
                jobId = null,
                file = any()
            )
        } returns StorageUploadResponse(url = uploadedUrl)

        assertEquals(uploadedUrl, service.uploadProfilePhoto("ignored", byteArrayOf(1)))
    }

    @Test
    fun `chat image uses authenticated job participation not local user id`() = runTest {
        val api = mockk<ApiService>()
        val service = FirebaseService(api)
        val uploadedUrl = "https://firebasestorage.googleapis.com/v0/b/test/o/x?alt=media&token=x"
        coEvery {
            api.uploadStorageImage(
                kind = "chat",
                photoId = null,
                imageId = "message-1",
                jobId = "job-1",
                file = any()
            )
        } returns StorageUploadResponse(url = uploadedUrl)

        assertEquals(uploadedUrl, service.uploadChatImage("job-1", "message-1", byteArrayOf(1)))
        coVerify(exactly = 1) { api.uploadStorageImage(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `fails closed for external urls empty input or missing backend`() = runTest {
        val api = mockk<ApiService>()
        val service = FirebaseService(api)
        coEvery { api.uploadStorageImage(any(), any(), any(), any(), any()) } returns
            StorageUploadResponse(url = "http://evil.example/image.jpg")

        val nonHttps = runCatching { service.uploadProfilePhoto("u", byteArrayOf(1)) }
        val empty = runCatching { service.uploadProfilePhoto("u", byteArrayOf()) }
        val noBackend = runCatching { FirebaseService().uploadProfilePhoto("u", byteArrayOf(1)) }

        assertTrue(nonHttps.isFailure)
        assertTrue(empty.isFailure)
        assertTrue(noBackend.isFailure)
    }
}
