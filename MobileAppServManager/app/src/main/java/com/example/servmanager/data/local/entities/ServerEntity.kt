package com.example.servmanager.data.local.entities

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey

@Entity(tableName = "servers")
data class ServerEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "created_at")
    val createdAt: String? = null,
    val name: String,
    val owner: String,
    val ip: String? = null,
    val os: String? = null,
    @ColumnInfo(name = "os_type")
    val osType: String,
    val token: String,
    val status: String = "Offline"
)

