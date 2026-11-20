package com.example.servmanager.data.local.entities

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "server_events",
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
data class ServerEventEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "created_at")
    val createdAt: String? = null,
    @ColumnInfo(name = "datetime_start")
    val datetimeStart: String? = null,
    @ColumnInfo(name = "datetime_end")
    val datetimeEnd: String? = null,
    val server: String,
    val type: String = "info",
    val status: String? = "active"
)