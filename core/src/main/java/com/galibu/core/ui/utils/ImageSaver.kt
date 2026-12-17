package com.galibu.core.ui.utils

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Guarda en la galería del dispositivo la foto que se está viendo en el visor
 * ampliado (botón de descarga). Soporta URLs http(s), data-URI base64 y
 * content:// o file:// (por ejemplo las fotos recién elegidas en un formulario).
 */
object ImageSaver {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .callTimeout(90, TimeUnit.SECONDS)
            .build()
    }

    suspend fun saveToGallery(context: Context, model: String): Result<Uri> =
        withContext(Dispatchers.IO) {
            runCatching {
                val (bytes, mime) = loadBytes(context, model)
                val fileName = "BuesApp_${System.currentTimeMillis()}.${extensionFor(mime)}"
                val resolver = context.contentResolver

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                        put(MediaStore.Images.Media.MIME_TYPE, mime)
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            Environment.DIRECTORY_PICTURES + "/Bues App"
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val collection = MediaStore.Images.Media.getContentUri(
                        MediaStore.VOLUME_EXTERNAL_PRIMARY
                    )
                    val uri = resolver.insert(collection, values)
                        ?: error("No se pudo crear el archivo en la galería")
                    try {
                        resolver.openOutputStream(uri)?.use { out ->
                            out.write(bytes)
                            out.flush()
                        } ?: error("No se pudo abrir el archivo de destino")
                        values.clear()
                        values.put(MediaStore.Images.Media.IS_PENDING, 0)
                        resolver.update(uri, values, null, null)
                        uri
                    } catch (e: Exception) {
                        runCatching { resolver.delete(uri, null, null) }
                        throw e
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val pictures = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_PICTURES
                    )
                    val dir = File(pictures, "Bues App")
                    if (!dir.exists() && !dir.mkdirs()) {
                        error("No se pudo crear la carpeta de fotos")
                    }
                    val file = File(dir, fileName)
                    file.outputStream().use { it.write(bytes) }
                    MediaScannerConnection.scanFile(
                        context,
                        arrayOf(file.absolutePath),
                        arrayOf(mime),
                        null
                    )
                    Uri.fromFile(file)
                }
            }
        }

    private fun loadBytes(context: Context, model: String): Pair<ByteArray, String> {
        return when {
            model.startsWith("data:", ignoreCase = true) -> {
                val header = model.substringAfter("data:").substringBefore(",")
                val payload = model.substringAfter(",", "")
                val declaredMime = header.substringBefore(";").ifBlank { "image/jpeg" }
                val bytes = if (header.contains("base64", ignoreCase = true)) {
                    Base64.decode(payload.trim(), Base64.DEFAULT)
                } else {
                    payload.toByteArray(Charsets.UTF_8)
                }
                bytes to normalizeMime(declaredMime, bytes)
            }
            model.startsWith("http://", ignoreCase = true) ||
                model.startsWith("https://", ignoreCase = true) -> {
                val request = Request.Builder().url(model).build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("HTTP ${response.code}")
                    val bytes = response.body.bytes()
                    val declared = response.header("Content-Type")
                    bytes to normalizeMime(declared, bytes)
                }
            }
            else -> {
                val uri = Uri.parse(model)
                val stream = context.contentResolver.openInputStream(uri)
                    ?: error("No se pudo leer la imagen")
                val bytes = stream.use { it.readBytes() }
                val declared = context.contentResolver.getType(uri)
                bytes to normalizeMime(declared, bytes)
            }
        }
    }

    private fun normalizeMime(declared: String?, bytes: ByteArray): String {
        // Los bytes reales mandan sobre un Content-Type genérico (octet-stream)
        // o ausente.
        detectMime(bytes)?.let { return it }
        val clean = declared?.substringBefore(";")?.trim()?.lowercase()
        return if (!clean.isNullOrBlank() && clean.startsWith("image/")) clean else "image/jpeg"
    }

    private fun detectMime(bytes: ByteArray): String? {
        if (bytes.size >= 3 &&
            bytes[0] == 0xFF.toByte() &&
            bytes[1] == 0xD8.toByte() &&
            bytes[2] == 0xFF.toByte()
        ) return "image/jpeg"
        if (bytes.size >= 8 &&
            bytes[0] == 0x89.toByte() && bytes[1] == 0x50.toByte() &&
            bytes[2] == 0x4E.toByte() && bytes[3] == 0x47.toByte()
        ) return "image/png"
        if (bytes.size >= 12 &&
            bytes[0] == 'R'.code.toByte() && bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() && bytes[3] == 'F'.code.toByte() &&
            bytes[8] == 'W'.code.toByte() && bytes[9] == 'E'.code.toByte() &&
            bytes[10] == 'B'.code.toByte() && bytes[11] == 'P'.code.toByte()
        ) return "image/webp"
        if (bytes.size >= 4 &&
            bytes[0] == 'G'.code.toByte() && bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte()
        ) return "image/gif"
        return null
    }

    private fun extensionFor(mime: String): String = when (mime.lowercase()) {
        "image/png" -> "png"
        "image/webp" -> "webp"
        "image/gif" -> "gif"
        else -> "jpg"
    }
}
