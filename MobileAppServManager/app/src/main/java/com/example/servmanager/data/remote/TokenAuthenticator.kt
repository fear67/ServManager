package com.example.servmanager.data.remote

import com.example.servmanager.domain.repository.SessionStorage
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject

class TokenAuthenticator @Inject constructor(
    private val sessionStorage: SessionStorage
) : Authenticator {

    private val refreshClient = OkHttpClient()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Не пытаемся обновлять токен, если упал сам запрос логина или рефреша
        val path = response.request.url.encodedPath
        if (path.contains("auth/v1/token")) return null

        // Защита от бесконечного цикла, если сервер продолжает отдавать 401
        if (responseCount(response) >= 2) return null

        val currentAccessToken = sessionStorage.getAccessToken()

        synchronized(this) {
            val latestAccessToken = sessionStorage.getAccessToken()

            // Если другой поток уже успел обновить токен пока мы ждали — просто берем новый
            if (!latestAccessToken.isNullOrBlank() && latestAccessToken != currentAccessToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $latestAccessToken")
                    .build()
            }

            val refreshToken = sessionStorage.getRefreshToken()
            if (refreshToken.isNullOrBlank()) return null

            val bodyJson = """{"refresh_token":"$refreshToken"}"""
            val refreshRequest = Request.Builder()
                .url("${AuthInterceptor.SUPABASE_URL}auth/v1/token?grant_type=refresh_token")
                .header("apikey", AuthInterceptor.SUPABASE_ANON_KEY)
                .header("Content-Type", "application/json")
                .post(bodyJson.toRequestBody("application/json".toMediaType()))
                .build()

            return try {
                refreshClient.newCall(refreshRequest).execute().use { refreshResponse ->
                    if (!refreshResponse.isSuccessful) return null

                    val responseString = refreshResponse.body?.string() ?: return null
                    val jsonObj = Json.parseToJsonElement(responseString).jsonObject
                    val newAccess = jsonObj["access_token"]?.jsonPrimitive?.content
                    val newRefresh = jsonObj["refresh_token"]?.jsonPrimitive?.content

                    if (newAccess.isNullOrBlank()) return null

                    sessionStorage.updateTokens(newAccess, newRefresh)

                    response.request.newBuilder()
                        .header("Authorization", "Bearer $newAccess")
                        .build()
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}