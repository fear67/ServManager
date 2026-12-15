package com.example.servmanager.data.repository

import android.content.Context
import com.example.servmanager.domain.repository.SessionStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionStorageImpl @Inject constructor(
    @ApplicationContext context: Context
) : SessionStorage {

    private val prefs = context.getSharedPreferences("servmanager_session", Context.MODE_PRIVATE)

    override fun saveSession(accessToken: String?, refreshToken: String?, userId: String?) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putString(KEY_USER_ID, userId)
            .putBoolean(KEY_2FA_VERIFIED, false)
            .apply()
    }

    override fun updateTokens(accessToken: String?, refreshToken: String?) {
        val editor = prefs.edit()
        if (!accessToken.isNullOrBlank()) {
            editor.putString(KEY_ACCESS_TOKEN, accessToken)
        }
        if (!refreshToken.isNullOrBlank()) {
            editor.putString(KEY_REFRESH_TOKEN, refreshToken)
        }
        editor.apply()
    }

    override fun setTwoFactorVerified(verified: Boolean) {
        prefs.edit().putBoolean(KEY_2FA_VERIFIED, verified).apply()
    }

    override fun isSessionComplete(): Boolean {
        val token = getAccessToken()
        val userId = getUserId()
        val twoFa = prefs.getBoolean(KEY_2FA_VERIFIED, false)
        return !token.isNullOrBlank() && !userId.isNullOrBlank() && twoFa
    }

    override fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    override fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    override fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)

    override fun clearSession() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_USER_ID = "user_id"
        const val KEY_2FA_VERIFIED = "two_factor_verified"
        const val KEY_TOTP_ENABLED_CACHED = "totp_enabled_cached"
        const val KEY_APP_LANGUAGE = "app_language"
    }

    override fun setTotpEnabledCached(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TOTP_ENABLED_CACHED, enabled).apply()
    }

    override fun isTotpEnabledCached(): Boolean {
        return prefs.getBoolean(KEY_TOTP_ENABLED_CACHED, false)
    }

    override fun setAppLanguage(langCode: String) {
        prefs.edit().putString(KEY_APP_LANGUAGE, langCode).apply()
    }

    override fun getAppLanguage(): String {
        return prefs.getString(KEY_APP_LANGUAGE, "system") ?: "system"
    }
}