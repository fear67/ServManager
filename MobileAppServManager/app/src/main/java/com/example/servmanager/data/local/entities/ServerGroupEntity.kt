package com.example.servmanager.data.local.entities

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "server_groups")
data class ServerGroupEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "created_at")
    val createdAt: String? = null,
    val name: String,
    @ColumnInfo(name = "user_id")
    val userId: String? = null
)