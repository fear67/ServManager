package com.example.servmanager.data.remote.remotedatasourse


import com.example.servmanager.data.remote.dto.AuthResponseDto
import com.example.servmanager.data.remote.dto.EnrollTotpResponseDto
import com.example.servmanager.data.remote.dto.LoginRequestDto
import com.example.servmanager.data.remote.dto.ProfileDto
import com.example.servmanager.data.remote.dto.RegisterRequestDto
import com.example.servmanager.data.remote.dto.VerifyTotpRequestDto
import com.example.servmanager.data.remote.servmanagerapi.AuthApi
import retrofit2.HttpException
import javax.inject.Inject

class AuthRemoteDataSource @Inject constructor(
    private val api: AuthApi
) {

    suspend fun register(email: String, password: String, login: String): AuthResponseDto {
        return api.register(
            request = RegisterRequestDto(
                email = email,
                password = password,
                data = mapOf("login" to login)
            )
        )
    }

    suspend fun enrollTotp(): EnrollTotpResponseDto {
        val unverifiedFactors = api.getCurrentUser().factors
            .filter { it.factorType == "totp" && it.status == "unverified" }

        for (factor in unverifiedFactors) {
            runCatching { api.deleteTotpFactor(factor.id) }
        }

        return api.enrollTotpFactor()
    }
    suspend fun getVerifiedTotpFactorId(): String? {
        return api.getCurrentUser().factors
            .firstOrNull { it.factorType == "totp" && it.status == "verified" }
            ?.id
    }
    suspend fun verifyTotp(factorId: String, code: String): AuthResponseDto {
        val challenge = api.challengeTotpFactor(factorId)
        return api.verifyTotpFactor(
            factorId = factorId,
            request = VerifyTotpRequestDto(
                challengeId = challenge.id,
                code = code
            )
        )
    }

    suspend fun login(email: String, password: String): AuthResponseDto {
        return api.login(request = LoginRequestDto(email = email, password = password))
    }

    suspend fun getProfile(userId: String?): ProfileDto? {
        return api.getProfile(idFilter = "eq.$userId").firstOrNull()
    }

    suspend fun updatePushSettings(userId: String, enabled: Boolean) {
        val response = api.updatePushSettings(
            idFilter = "eq.$userId",
            body = mapOf("enable_push" to enabled)
        )
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun createProfile(userId: String, login: String) {
        val response = api.createProfile(
            ProfileDto(id = userId, enablePush = false, login = login)
        )
        if (!response.isSuccessful) throw HttpException(response)
    }


}