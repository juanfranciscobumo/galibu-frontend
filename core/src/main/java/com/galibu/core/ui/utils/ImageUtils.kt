package com.galibu.core.ui.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import android.util.Log
import androidx.core.graphics.scale
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ImageUtils {

    /**
     * Lado máximo de las imágenes que se suben. Las fotos se ven a pantalla
     * completa en el visor ampliado, así que deben guardarse con resolución
     * suficiente. La foto de perfil se muestra en un círculo que ocupa todo el
     * ancho de la pantalla: 1024 px quedaba justo o corto en pantallas FHD/QHD
     * y al maximizarla se notaba el reescalado; 2048 px la mantiene nítida.
     */
    const val PROFILE_PHOTO_MAX_DIM = 2048
    const val WORK_PHOTO_MAX_DIM = 1600
    const val JOB_PHOTO_MAX_DIM = 1280
    const val CHAT_IMAGE_MAX_DIM = 1600

    /** Calidad JPEG de las imágenes que se suben (antes 75 %, se veía borroso). */
    const val JPEG_QUALITY = 85

    /**
     * Calidad JPEG de la foto de perfil: se ve en el avatar y se maximiza en un
     * círculo grande, así que se guarda con menos compresión que el resto.
     */
    const val PROFILE_PHOTO_QUALITY = 92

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
                ?.let { applyExifOrientation(bytes, it) }
        }
        var sample = 1
        while (srcWidth / (sample * 2) >= maxDim && srcHeight / (sample * 2) >= maxDim) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) ?: return null
        return applyExifOrientation(bytes, bitmap)
    }

    /**
     * BitmapFactory ignora el tag EXIF de orientación. Sin esto, una foto de
     * cámara/galería podía guardarse girada 90° o reflejada.
     */
    private fun applyExifOrientation(bytes: ByteArray, bitmap: Bitmap): Bitmap {
        return try {
            val orientation = ExifInterface(ByteArrayInputStream(bytes))
                .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    matrix.postRotate(90f)
                    matrix.postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    matrix.postRotate(270f)
                    matrix.postScale(-1f, 1f)
                }
                else -> return bitmap
            }
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (rotated !== bitmap) bitmap.recycle()
            rotated
        } catch (e: Exception) {
            bitmap
        }
    }

    private fun encodeScaled(
        bitmap: Bitmap,
        maxDim: Int,
        quality: Int = JPEG_QUALITY
    ): String {
        val width = bitmap.width
        val height = bitmap.height
        val longest = maxOf(width, height)
        // Nunca agrandar una imagen pequeña: solo perdería calidad y pesaría más.
        val scaledBitmap = if (longest <= maxDim) {
            bitmap
        } else {
            val ratio = maxDim.toFloat() / longest
            val newWidth = (width * ratio).toInt().coerceAtLeast(1)
            val newHeight = (height * ratio).toInt().coerceAtLeast(1)
            bitmap.scale(newWidth, newHeight)
        }
        val out = ByteArrayOutputStream()
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        if (scaledBitmap !== bitmap) scaledBitmap.recycle()
        val compressedBytes = out.toByteArray()
        val base64Str = Base64.encodeToString(compressedBytes, Base64.NO_WRAP)
        return "data:image/jpeg;base64,$base64Str"
    }

    fun uriToBase64(
        context: Context,
        uri: Uri,
        maxDim: Int = PROFILE_PHOTO_MAX_DIM,
        quality: Int = JPEG_QUALITY
    ): String? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val photoBytes = inputStream.readBytes()
                val bitmap = decodeSampled(photoBytes, maxDim)
                bitmap?.let { encodeScaled(it, maxDim, quality) }
            }
        } catch (e: Exception) {
            Log.e("ImageUtils", "Error converting uri to base64: ${e.localizedMessage}")
            null
        }
    }

    /** Igual que [uriToBase64] pero en Dispatchers.IO: úsala desde callbacks de UI. */
    suspend fun uriToBase64Io(
        context: Context,
        uri: Uri,
        maxDim: Int = PROFILE_PHOTO_MAX_DIM,
        quality: Int = JPEG_QUALITY
    ): String? = withContext(Dispatchers.IO) { uriToBase64(context, uri, maxDim, quality) }

    fun filePathToBase64(
        filePath: String,
        maxDim: Int = PROFILE_PHOTO_MAX_DIM,
        quality: Int = JPEG_QUALITY
    ): String? {
        return try {
            val file = File(filePath)
            if (file.exists()) {
                val photoBytes = file.readBytes()
                val bitmap = decodeSampled(photoBytes, maxDim)
                bitmap?.let { encodeScaled(it, maxDim, quality) }
            } else null
        } catch (e: Exception) {
            Log.e("ImageUtils", "Error converting filePath to base64: ${e.localizedMessage}")
            null
        }
    }

    fun downloadUrlToBase64(
        urlStr: String,
        maxDim: Int = PROFILE_PHOTO_MAX_DIM,
        quality: Int = JPEG_QUALITY
    ): String? {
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
            bitmap?.let { encodeScaled(it, maxDim, quality) }
        } catch (e: Exception) {
            Log.e("ImageUtils", "Error downloading URL to base64: ${e.localizedMessage}")
            null
        }
    }

    /**
     * Los avatares que entrega Google Sign-In apuntan a una miniatura de ~96 px
     * (`=s96-c`). Al subirlos a Firebase y maximizarlos en el visor circular se
     * veían muy pixelados. Se pide a Google la versión de 1024 px (el límite
     * práctico de los avatares de cuenta) antes de descargarla y subirla.
     */
    fun upgradeGoogleAvatarUrl(url: String?): String? {
        val raw = url?.trim().orEmpty()
        if (raw.isEmpty()) return null
        if (!raw.contains("googleusercontent.com", ignoreCase = true)) return raw
        val sized = Regex("=[swh]\\d+(?:-[a-z0-9-]+)*$")
        return if (sized.containsMatchIn(raw)) {
            sized.replace(raw, "=s1024-c")
        } else {
            "$raw=s1024-c"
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
