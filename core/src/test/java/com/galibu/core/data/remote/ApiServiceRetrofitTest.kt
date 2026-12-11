package com.galibu.core.data.remote

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class ApiServiceRetrofitTest {

    @Test
    fun `removeDeviceToken DELETE with body can create + parse method`() = runTest {
        val retrofit = Retrofit.Builder()
            .baseUrl("http://localhost/")
            .addConverterFactory(MoshiConverterFactory.create(ApiClient.moshi()))
            .build()
        val service = retrofit.create(ApiService::class.java)
        assertNotNull(service)

        try {
            // Retrofit parses annotations before attempting localhost connection.
            service.removeDeviceToken(DeviceTokenRequestDto(fcmToken = "test", platform = "ANDROID"))
        } catch (e: IllegalArgumentException) {
            throw AssertionError("Retrofit rejected DELETE + body annotation: ${e.message}", e)
        } catch (e: Exception) {
            // Connection refused / HTTP error means annotations + @Body were accepted.
        }
    }
}
