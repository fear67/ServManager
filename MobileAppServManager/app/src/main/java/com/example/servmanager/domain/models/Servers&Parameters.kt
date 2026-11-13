package com.example.servmanager.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class Server(
    val id: String, // uuid
    val created_at: String? = null,
    val Name: String,
    val Owner: String, // uuid
    val IP: String? = null,
    val OC: String? = null,
    val OC_type: String,
    val Token: String, // uuid
    val Status: String? = "Offline"
)

enum class ServerStatus { Online, Offline, Alert, Error }

@Serializable
data class ServerParameters(
    val id: String,
    val created_at: String? = null,
    val CPU_threshold: Int = 90,
    val RAM_threshold: Int = 90,
    val disk_threshold: Int = 90,
    val heartbeat_timeout: Int = 60,
    val maintenance_mode: Boolean = false
)