package com.example.servmanager.data.local.entities

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey

@Entity(
    tableName = "server_parameters",
    foreignKeys = [
        ForeignKey(
            entity = ServerEntity::class,
            parentColumns = ["id"],
            childColumns = ["id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ServerParametersEntity(
    @PrimaryKey
    val id: String, // Совпадает с serverId (связь 1-к-1)
    @ColumnInfo(name = "created_at")
    val createdAt: String? = null,
    @ColumnInfo(name = "cpu_threshold")
    val cpuThreshold: Int = 90,
    @ColumnInfo(name = "ram_threshold")
    val ramThreshold: Int = 90,
    @ColumnInfo(name = "disk_threshold")
    val diskThreshold: Int = 90,
    @ColumnInfo(name = "heartbeat_timeout")
    val heartbeatTimeout: Int = 60,
    @ColumnInfo(name = "maintenance_mode")
    val maintenanceMode: Boolean = false
)