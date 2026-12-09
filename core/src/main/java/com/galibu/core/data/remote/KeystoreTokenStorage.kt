package com.galibu.core.data.remote

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * JWT access + refresh cifrados con una clave AES-GCM que no sale del
 * Android Keystore. Las instalaciones antiguas con SharedPreferences plain
 * se migran al leer y reescribir valores.
 */
class KeystoreTokenStorage(context: Context) : TokenStorage {
    private val prefs = context.applicationContext
        .getSharedPreferences("galibu_auth", Context.MODE_PRIVATE)

    private val keyAlias = "galibu_token_aes_v1"

    override fun save(accessToken: String, refreshToken: String) {
        prefs.edit()
            .putString("access_token", encrypt(accessToken))
            .putString("refresh_token", encrypt(refreshToken))
            .apply()
    }

    override fun accessToken(): String? = read("access_token")
    override fun refreshToken(): String? = read("refresh_token")

    override fun clear() {
        prefs.edit().clear().apply()
    }

    private fun read(key: String): String? {
        val raw = prefs.getString(key, null) ?: return null
        decrypt(raw)?.let { return it }

        // Migración transparente desde SharedPreferences plaintext.
        runCatching { prefs.edit().putString(key, encrypt(raw)).apply() }
        return raw
    }

    private fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        val iv = cipher.iv
        val combined = iv + encrypted
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(raw: String): String? = runCatching {
        val combined = Base64.decode(raw, Base64.NO_WRAP)
        if (combined.size <= 12) return@runCatching null
        val iv = combined.copyOfRange(0, 12)
        val encrypted = combined.copyOfRange(12, combined.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
        String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }.getOrNull()

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(keyAlias, null) as? SecretKey)?.let { return it }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val purposes = KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        val builder = KeyGenParameterSpec.Builder(keyAlias, purposes)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)

        // Android Keystore AES-GCM requiere generar IV; no fijamos uno.
        keyGenerator.init(builder.build())
        return keyGenerator.generateKey()
    }
}
