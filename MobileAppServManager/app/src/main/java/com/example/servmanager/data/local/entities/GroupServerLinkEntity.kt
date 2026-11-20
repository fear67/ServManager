package com.example.servmanager.data.local.entities

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

@Entity(
    tableName = "group_server_links",
    primaryKeys = ["server", "group"],
    indices = [Index(value = ["group"]), Index(value = ["server"])],
    foreignKeys = [
        ForeignKey(
            entity = ServerEntity::class,
            parentColumns = ["id"],
            childColumns = ["server"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ServerGroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["group"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class GroupServerLinkEntity(
    @ColumnInfo(name = "created_at")
    val createdAt: String? = null,
    val server: String,
    val group: String
)