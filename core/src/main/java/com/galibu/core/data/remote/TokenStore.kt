package com.galibu.core.data.remote


interface TokenStorage {
    fun save(accessToken: String, refreshToken: String)
    fun accessToken(): String?
    fun refreshToken(): String?
    fun clear()
}

class InMemoryTokenStorage : TokenStorage {
    private var access: String? = null
    private var refresh: String? = null

    override fun save(accessToken: String, refreshToken: String) {
        access = accessToken
        refresh = refreshToken
    }

    override fun accessToken(): String? = access

    override fun refreshToken(): String? = refresh

    override fun clear() {
        access = null
        refresh = null
    }
}

class TokenStore(private val storage: TokenStorage) {
    fun saveTokens(accessToken: String, refreshToken: String) =
        storage.save(accessToken, refreshToken)

    fun accessToken(): String? = storage.accessToken()

    fun refreshToken(): String? = storage.refreshToken()

    fun hasTokens(): Boolean = storage.accessToken() != null

    fun clear() = storage.clear()
}
