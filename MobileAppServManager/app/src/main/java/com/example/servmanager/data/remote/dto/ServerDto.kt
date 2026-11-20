package com.example.servmanager.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ServerDto(
    val id: String,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("Name")
    val name: String,
    @SerialName("Owner")
    val owner: String,
    @SerialName("IP")
    val ip: String? = null,
    @SerialName("OC")
    val os: String? = null,
    @SerialName("OC_type")
    val osType: String,
    @SerialName("Token")
    val token: String,
    @SerialName("Status")
    val status: String? = "Offline"
)

@Serializable
data class CreateServerRequestDto(
    @SerialName("Name")
    val name: String,
    @SerialName("Owner")
    val owner: String,
    @SerialName("IP")
    val ip: String,
    @SerialName("OC")
    val os: String,
    @SerialName("OC_type")
    val osType: String
)

@Serializable
data class ServerParametersDto(
    val id: String,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("CPU_threshold")
    val cpuThreshold: Int = 90,
    @SerialName("RAM_threshold")
    val ramThreshold: Int = 90,
    @SerialName("disk_threshold")
    val diskThreshold: Int = 90,
    @SerialName("heartbeat_timeout")
    val heartbeatTimeout: Int = 60,
    @SerialName("maintenance_mode")
    val maintenanceMode: Boolean = false
)