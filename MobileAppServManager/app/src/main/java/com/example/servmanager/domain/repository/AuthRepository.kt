package com.example.servmanager.domain.repository

import com.example.servmanager.data.remote.dto.EnrollTotpResponseDto
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Profile

interface AuthRepository {
    suspend fun login(email: String, password: String): DomainResult<Profile>
    suspend fun verifyTotp(code: String): DomainResult<Unit>
    suspend fun loginWithQrToken(qrToken: String): DomainResult<Profile>
    suspend fun getCurrentUser(): DomainResult<Profile?>
    suspend fun updatePushSettings(enabled: Boolean): DomainResult<Unit>
    suspend fun logout(): DomainResult<Unit>
    suspend fun register(email: String, password: String, login: String): DomainResult<String>
    suspend fun generateQrSessionToken(): DomainResult<String>
    suspend fun startTotpEnrollment(): Result<EnrollTotpResponseDto>
    suspend fun confirmTotpEnrollment(factorId: String, code: String): Result<Unit>
    suspend fun isTotpEnabled(): Result<Boolean>
    suspend fun getVerifiedTotpFactorId(): Result<String?>
    suspend fun getCachedUser(): Profile?
    fun getCachedTotpEnabled(): Boolean
    fun markSessionComplete()
}