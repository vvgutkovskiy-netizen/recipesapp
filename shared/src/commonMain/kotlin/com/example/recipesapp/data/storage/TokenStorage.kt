package com.example.recipesapp.data.storage

import eu.anifantakis.lib.ksafe.KSafe

interface TokenStorage {
    fun saveTokens(accessToken: String, refreshToken: String, username: String? = null)
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun getSavedUsername(): String?
    fun hasTokens(): Boolean
    fun clearTokens()
}

class KSafeTokenStorage(
    private val ksafe: KSafe
) : TokenStorage {

    override fun saveTokens(accessToken: String, refreshToken: String, username: String?) {
        ksafe.putDirect(KEY_ACCESS_TOKEN, accessToken)
        ksafe.putDirect(KEY_REFRESH_TOKEN, refreshToken)
        if (username != null) {
            ksafe.putDirect(KEY_USERNAME, username)
        }
    }

    override fun getAccessToken(): String? {
        return ksafe.getDirect(KEY_ACCESS_TOKEN, "").ifBlank { null }
    }

    override fun getRefreshToken(): String? {
        return ksafe.getDirect(KEY_REFRESH_TOKEN, "").ifBlank { null }
    }

    override fun getSavedUsername(): String? {
        return ksafe.getDirect(KEY_USERNAME, "").ifBlank { null }
    }

    override fun hasTokens(): Boolean {
        return !getAccessToken().isNullOrBlank() && !getRefreshToken().isNullOrBlank()
    }

    override fun clearTokens() {
        ksafe.deleteDirect(KEY_ACCESS_TOKEN)
        ksafe.deleteDirect(KEY_REFRESH_TOKEN)
        ksafe.deleteDirect(KEY_USERNAME)
    }

    companion object {
        private const val KEY_ACCESS_TOKEN = "auth_access_token"
        private const val KEY_REFRESH_TOKEN = "auth_refresh_token"
        private const val KEY_USERNAME = "auth_username"
    }
}