package com.example.servmanager.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class CommandQueue (
    val id: Long? = null,
    val sender: String,
    val server: String,
    val command: String,
    val status: String = "In_queue",
    val datetime_receipt: String? = null,
    val datetime_execution: String? = null,
    val server_output: String? = null
)