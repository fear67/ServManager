package com.example.servmanager.data.local.entities

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "server_logs",
    indices = [Index(value = ["server"])],
    foreignKeys = [
        ForeignKey(
            entity = ServerEntity::class,
            parentColumns = ["id"],
            childColumns = ["server"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ServerLogEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "created_at")
    val createdAt: String? = null,
    val datetime: String,
    val server: String,
    @ColumnInfo(name = "cpu_usage")
    val cpuUsage: Int? = null,
    @ColumnInfo(name = "ram_usage")
    val ramUsage: Int? = null,
    val uptime: Long? = null,
    @ColumnInfo(name = "disk_usage")
    val diskUsage: Int? = null,
    @ColumnInfo(name = "disk_usage_percentage")
    val diskUsagePercentage: Int? = null
)