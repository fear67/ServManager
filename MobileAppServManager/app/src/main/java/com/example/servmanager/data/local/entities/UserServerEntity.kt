package com.example.servmanager.data.local.entities

import androidx.room3.ColumnInfo
import androidx.room3.Entity

@Entity(
    tableName = "user_servers",
    primaryKeys = ["server", "user"]
)
data class UserServerEntity(
    @ColumnInfo(name = "created_at")
    val createdAt: String? = null,
    val server: String,
    val user: String
)