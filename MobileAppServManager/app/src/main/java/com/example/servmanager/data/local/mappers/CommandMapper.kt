package com.example.servmanager.data.local.mappers

import com.example.servmanager.data.local.entities.CommandQueueEntity
import com.example.servmanager.domain.models.CommandQueue

fun CommandQueueEntity.toDomain(): CommandQueue = CommandQueue(
    id = id,
    sender = sender,
    server = server,
    command = command,
    status = status,
    datetime_receipt = datetimeReceipt,
    datetime_execution = datetimeExecution,
    server_output = serverOutput
)

fun CommandQueue.toEntity(): CommandQueueEntity = CommandQueueEntity(
    id = id ?: 0L,
    sender = sender,
    server = server,
    command = command,
    status = status,
    datetimeReceipt = datetime_receipt,
    datetimeExecution = datetime_execution,
    serverOutput = server_output
)