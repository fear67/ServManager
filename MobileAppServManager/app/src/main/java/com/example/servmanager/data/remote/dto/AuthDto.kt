package com.example.servmanager.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String
)

@Serializable
data class AuthResponseDto(
    @SerialName("access_token")
    val accessToken: String,
    @SerialName("refresh_token")
    val refreshToken: String,
    val user: AuthUserDto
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