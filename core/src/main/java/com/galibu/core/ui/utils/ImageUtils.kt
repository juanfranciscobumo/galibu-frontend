package com.galibu.core.ui.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.graphics.scale
import android.net.Uri
import android.util.Base64
import android.util.Log
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ImageUtils {

    /**
     * Decodifica muestreando: primero lee solo los límites y luego decodifica
     * reducida a ~2× [maxDim], para no inflar bitmaps completos (una foto de
     * 12 MP ocupaba cientos de MB y podía tumbar la app, sobre todo en el
     * hilo principal). El escalado final a [maxDim] lo hace [encodeScaled].
     */
    private fun decodeSampled(bytes: ByteArray, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val srcWidth = bounds.outWidth
        val srcHeight = bounds.outHeight
        if (srcWidth <= 0 || srcHeight <= 0) {
            // Sin límites legibles: último recurso a resolución completa.
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }
        var sample = 1
        while (srcWidth / (sample * 2) >= maxDim && srcHeight / (sample * 2) >= maxDim) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    }

    private fun encodeScaled(bitmap: Bitmap, maxDim: Int): String {
        val width = bitmap.width
        val height = bitmap.height
        val (newWidth, newHeight) = if (width > height) {
            val ratio = height.toFloat() / width
            (maxDim to (maxDim * ratio).toInt().coerceAtLeast(1))
        } else {
            val ratio = width.toFloat() / height
            (((maxDim * ratio).toInt().coerceAtLeast(1)) to maxDim)
        }
        val scaledBitmap = bitmap.scale(newWidth, newHeight)
        val out = ByteArrayOutputStream()
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 75, out)
        val compressedBytes = out.toByteArray()
        val base64Str = Base64.encodeToString(compressedBytes, Base64.NO_WRAP)
        return "data:image/jpeg;base64,$base64Str"
    }

    fun uriToBase64(context: Context, uri: Uri, maxDim: Int = 300): String? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val photoBytes = inputStream.readBytes()
                val bitmap = decodeSampled(photoBytes, maxDim)
                bitmap?.let { encodeScaled(it, maxDim) }
            }
        } catch (e: Exception) {
            Log.e("ImageUtils", "Error converting uri to base64: ${e.localizedMessage}")
            null
        }
    }

    /** Igual que [uriToBase64] pero en Dispatchers.IO: úsala desde callbacks de UI. */
    suspend fun uriToBase64Io(context: Context, uri: Uri, maxDim: Int = 300): String? =
        withContext(Dispatchers.IO) { uriToBase64(context, uri, maxDim) }

    fun filePathToBase64(filePath: String, maxDim: Int = 300): String? {
        return try {
            val file = File(filePath)
            if (file.exists()) {
                val photoBytes = file.readBytes()
                val bitmap = decodeSampled(photoBytes, maxDim)
                bitmap?.let { encodeScaled(it, maxDim) }
            } else null
        } catch (e: Exception) {
            Log.e("ImageUtils", "Error converting filePath to base64: ${e.localizedMessage}")
            null
        }
    }

    fun downloadUrlToBase64(urlStr: String, maxDim: Int = 150): String? {
        return try {
            val url = java.net.URL(urlStr)
            val connection = url.openConnection() as java.net.HttpURLConnection
            connection.doInput = true
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.connect()
            val input = connection.inputStream
            val photoBytes = input.readBytes()
            val bitmap = decodeSampled(photoBytes, maxDim)
            bitmap?.let { encodeScaled(it, maxDim) }
        } catch (e: Exception) {
            Log.e("ImageUtils", "Error downloading URL to base64: ${e.localizedMessage}")
            null
        }
    }

    fun getCoilModel(photoUri: String?): Any? {
        if (photoUri.isNullOrBlank()) return null
        if (photoUri.startsWith("data:image/")) {
            val commaIndex = photoUri.indexOf(",")
            if (commaIndex != -1) {
                val base64Part = photoUri.substring(commaIndex + 1)
                try {
                    val cleanedBase64 = base64Part.trim().replace(" ", "+").replace("\n", "").replace("\r", "")
                    return Base64.decode(cleanedBase64, Base64.DEFAULT)
                } catch (e: Exception) {
                    Log.e("ImageUtils", "Failed to decode base64 for Coil: ${e.localizedMessage}")
                }
            }
        }
        return photoUri
    }
}
