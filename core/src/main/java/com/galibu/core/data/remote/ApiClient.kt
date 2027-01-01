package com.galibu.core.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.create
import java.util.concurrent.TimeUnit

object ApiClient {

    private fun baseClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .callTimeout(90, TimeUnit.SECONDS)
        .build()

    fun moshi(): Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    // Sin body/headers en logcat. Authorization siempre redirigida como defensa extra.
    private fun networkLogging(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.NONE
            redactHeader("Authorization")
        }

    private fun bareService(): AuthRefreshApi {
        val client = baseClient().newBuilder()
            .addInterceptor(networkLogging())
            .build()
        return Retrofit.Builder()
            .baseUrl(ApiConfig.baseUrl)
            .callFactory(RequestIdCallFactory(client))
            .addConverterFactory(MoshiConverterFactory.create(moshi()))
            .build()
            .create()
    }

    /** Cliente sin JWT para que las apps envíen logs incluso antes de autenticarse. */
    fun telemetryService(): TelemetryApi {
        val client = baseClient().newBuilder()
            .addInterceptor(networkLogging())
            .build()
        return Retrofit.Builder()
            .baseUrl(ApiConfig.baseUrl)
            .callFactory(RequestIdCallFactory(client))
            .addConverterFactory(MoshiConverterFactory.create(moshi()))
            .build()
            .create()
    }

    fun authedService(
        store: TokenStore,
        onSessionEnded: (String?, String?) -> Unit = { code, message ->
            SessionEvents.notifyEnded(code, message)
        }
    ): ApiService {
        val bare = bareService()
        val client = baseClient().newBuilder()
            .addInterceptor(networkLogging())
            .addInterceptor { chain ->
                val original = chain.request()
                val token = store.accessToken()
                val request = if (token != null) {
                    original.newBuilder()
                        .header("Authorization", "Bearer $token")
                        .build()
                } else {
                    original
                }
                chain.proceed(request)
            }
            .authenticator(TokenAuthenticator(
                store = store,
                refreshCall = { refreshToken ->
                    // Solo un rechazo definitivo (401/403) termina la sesión;
                    // el resto se lanza para que TokenAuthenticator conserve la
                    // sesión en fallos transitorios (red, timeouts, 5xx).
                    val res = bare.refresh(RefreshRequestDto(refreshToken)).execute()
                    when {
                        res.isSuccessful -> res.body()
                            ?: throw java.io.IOException("Respuesta de refresh vacía")
                        res.code() == 401 || res.code() == 403 -> {
                            val errorBody = try {
                                res.errorBody()?.string()
                            } catch (ignored: Exception) {
                                null
                            }
                            val (code, message) = parseSessionError(errorBody)
                            throw SessionRejectedException(code, message)
                        }
                        else -> throw retrofit2.HttpException(res)
                    }
                },
                onSessionEnded = onSessionEnded
            ))
            .build()
        return Retrofit.Builder()
            .baseUrl(ApiConfig.baseUrl)
            .callFactory(RequestIdCallFactory(client))
            .addConverterFactory(MoshiConverterFactory.create(moshi()))
            .build()
            .create()
    }
}
