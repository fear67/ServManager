package com.example.servmanager.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class ServerLog(
    val id: String? = null,
    val created_at: String? = null,
    val datetime: String,
    val Server: String,
    val CPU_usage: Int? = null,
    val RAM_usage: Int? = null,
    val UPtime: Long? = null,
    val Disk_usage: Int? = null,
    val Disk_usage_percantage: Int? = null
)

@Serializable
data class ServerEvent(
    val id: String? = null,
    val created_at: String? = null,
    val datetime_start: String? = null,
    val datetime_end: String? = null,
    val server: String,
    val type: String = "info",
    val status: String? = "active"
)

enum class TelemetryPeriod(val hours: Int) {
    ONE_HOUR(1),
    TWELVE_HOURS(12),
    TWENTY_FOUR_HOURS(24)
}
