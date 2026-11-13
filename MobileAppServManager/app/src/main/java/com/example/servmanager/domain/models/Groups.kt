package com.example.servmanager.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class ServerGroup(
    val id: String,
    val created_at: String? = null,
    val name: String,
    val User: String? = null
)

@Serializable
data class GroupServerLink(
    val created_at: String? = null,
    val server: String,
    val group: String
)