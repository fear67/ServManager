package com.example.servmanager.domain.repository

import com.example.servmanager.domain.models.Profile

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<Profile>
    suspend fun verifyTotp(code: String): Result<Unit>
    suspend fun loginWithQrToken(qrToken: String): Result<Profile>
    suspend fun getCurrentUser(): Result<Profile?>
    suspend fun updatePushSettings(enabled: Boolean): Result<Unit>
    suspend fun logout(): Result<Unit>
}