package com.example.servmanager.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequestDto(
    val email: String,
    val password: String,
    val data: Map<String, String> = emptyMap()
)

@Serializable
data class AuthResponseDto(
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("refresh_token") val refreshToken: String? = null,
    val user: AuthUserDto? = null,
    // Поля верхнего уровня, которые возвращает Supabase при включенном Confirm Email:
    val id: String? = null,
    val email: String? = null
)

@Serializable
data class AuthUserDto(
    val id: String,
    val email: String? = null
)
@Serializable
data class ProfileDto(
    val id: String,
    @SerialName("enable_push")
    val enablePush: Boolean = false,
    val login: String
)

@Serializable
data class UserServerResponseDto(
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("Server")
    val server: String,
    @SerialName("User")
    val user: String
)
@Serializable
data class EnrollTotpResponseDto(
    val id: String,
    val totp: TotpDetailsDto
)

@Serializable
data class TotpDetailsDto(
    val secret: String,
    val uri: String
)

@Serializable
data class TotpChallengeResponseDto(
    val id: String
)

@Serializable
data class VerifyTotpRequestDto(
    @SerialName("challenge_id") val challengeId: String,
    val code: String
)

@Serializable
data class UserFactorsResponseDto(
    val factors: List<FactorItemDto> = emptyList()
)

@Serializable
data class FactorItemDto(
    val id: String,
    val status: String,
    @SerialName("factor_type") val factorType: String = ""
)