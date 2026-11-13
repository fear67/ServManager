package com.example.servmanager.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String,
    val enable_push: Boolean = false,
    val login: String
)

@Serializable
data class UserServerDto(
    val created_at: String? = null,
    val Server: String, // uuid
    val User: String // uuid
)