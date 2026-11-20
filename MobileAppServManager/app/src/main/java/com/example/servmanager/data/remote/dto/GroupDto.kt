package com.example.servmanager.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ServerGroupDto(
    val id: String,
    @SerialName("created_at")
    val createdAt: String? = null,
    val name: String,
    @SerialName("User")
    val user: String? = null
)

@Serializable
data class CreateGroupRequestDto(
    val name: String,
    @SerialName("User")
    val user: String
)

@Serializable
data class GroupServerLinkDto(
    @SerialName("created_at")
    val createdAt: String? = null,
    val server: String,
    val group: String
)