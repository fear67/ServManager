package com.example.servmanager.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CommandQueueDto(
    val id: Long? = null,
    val sender: String,
    val server: String,
    val command: String,
    val status: String = "In_queue",
    @SerialName("datetime_receipt")
    val datetimeReceipt: String? = null,
    @SerialName("datetime_execution")
    val datetimeExecution: String? = null,
    @SerialName("server_output")
    val serverOutput: String? = null
)

@Serializable
data class SendCommandRequestDto(
    val sender: String,
    val server: String,
    val command: String,
    val status: String = "In_queue"
)