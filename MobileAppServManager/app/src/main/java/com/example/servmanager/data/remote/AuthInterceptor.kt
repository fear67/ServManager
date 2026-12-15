package com.example.servmanager.data.remote

import com.example.servmanager.domain.repository.SessionStorage
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val sessionStorage: SessionStorage
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = sessionStorage.getAccessToken()

        val requestBuilder = original.newBuilder()
            .header("apikey", SUPABASE_ANON_KEY)
            .header("Content-Type", "application/json")

        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }

    companion object {
        const val SUPABASE_URL = "https://zoxldqjdavoznjkfeqmx.supabase.co/"
        const val SUPABASE_ANON_KEY = "sb_publishable_rJCNPe3VpOOLy9_cnm87PQ_euys3Kj2"
    }
}