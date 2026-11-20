package com.example.servmanager.data.remote.remotedatasourse

import com.example.servmanager.data.remote.dto.AuthResponseDto
import com.example.servmanager.data.remote.dto.LoginRequestDto
import com.example.servmanager.data.remote.dto.ProfileDto
import com.example.servmanager.data.remote.servmanagerapi.AuthApi
import javax.inject.Inject

class AuthRemoteDataSource @Inject constructor(
    private val api: AuthApi
) {
    suspend fun login(email: String, password: String): AuthResponseDto {
        return api.login(request = LoginRequestDto(email = email, password = password))
    }

    suspend fun getProfile(userId: String): ProfileDto? {
        return api.getProfile(idFilter = "eq.$userId").firstOrNull()
    }

    suspend fun updatePushSettings(userId: String, enabled: Boolean) {
        api.updatePushSettings(
            idFilter = "eq.$userId",
            body = mapOf("enable_push" to enabled)
        )
    }
}