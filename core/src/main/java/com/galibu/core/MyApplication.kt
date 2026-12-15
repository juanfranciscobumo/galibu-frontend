package com.galibu.core

import android.app.Application
import android.util.Log
import com.galibu.core.data.remote.ApiConfig
import com.google.firebase.FirebaseApp

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // URL real del backend desde el arranque del proceso, sin depender de
        // que la primera pantalla sea la Activity principal (p. ej. FCM).
        ApiConfig.baseUrl = BuildConfig.API_URL
        try {
            FirebaseApp.initializeApp(this)
            Log.d("MyApplication", "Firebase inicializado desde MyApplication")
        } catch (e: Exception) {
            Log.e("MyApplication", "Error inicializando Firebase en MyApplication: ${e.javaClass.simpleName}")
        }
    }
}

