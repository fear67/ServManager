package com.example.servmanager.domain.repository

interface SessionStorage {
    fun saveSession(accessToken: String?, refreshToken: String?, userId: String?)
    fun updateTokens(accessToken: String?, refreshToken: String?)
    fun setTwoFactorVerified(verified: Boolean)
    fun isSessionComplete(): Boolean
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun getUserId(): String?
    fun clearSession()
    fun setTotpEnabledCached(enabled: Boolean)
    fun isTotpEnabledCached(): Boolean
    fun setAppLanguage(langCode: String) // "system", "en", "ru"
    fun getAppLanguage(): String
}