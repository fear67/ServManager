package com.example.servmanager.data.local.entities

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "commands_queue",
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
data class CommandQueueEntity(
    @PrimaryKey
    val id: Long,
    val sender: String,
    val server: String,
    val command: String,
    val status: String = "In_queue",
    @ColumnInfo(name = "datetime_receipt")
    val datetimeReceipt: String? = null,
    @ColumnInfo(name = "datetime_execution")
    val datetimeExecution: String? = null,
    @ColumnInfo(name = "server_output")
    val serverOutput: String? = null
)