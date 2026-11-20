package com.example.servmanager.data.local.entities

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "enable_push")
    val enablePush: Boolean = false,
    val login: String
)