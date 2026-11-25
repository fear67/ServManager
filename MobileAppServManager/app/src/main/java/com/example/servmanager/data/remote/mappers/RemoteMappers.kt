package com.example.servmanager.data.remote.mappers

import com.example.servmanager.data.local.entities.*
import com.example.servmanager.data.remote.dto.*
import com.example.servmanager.domain.models.ServerParameters

fun ProfileDto.toEntity() = ProfileEntity(
    id = id,
    enablePush = enablePush,
    login = login
)

fun ServerDto.toEntity() = ServerEntity(
    id = id,
    createdAt = createdAt,
    name = name,
    owner = owner,
    ip = ip,
    os = os,
    osType = osType,
    token = token,
    status = status ?: "Offline"
)

fun ServerParametersDto.toEntity() = ServerParametersEntity(
    id = id,
    createdAt = createdAt,
    cpuThreshold = cpuThreshold,
    ramThreshold = ramThreshold,
    diskThreshold = diskThreshold,
    heartbeatTimeout = heartbeatTimeout,
    maintenanceMode = maintenanceMode
)

fun ServerParameters.toDto() = ServerParametersDto(
    id = id,
    createdAt = created_at,
    cpuThreshold = CPU_threshold,
    ramThreshold = RAM_threshold,
    diskThreshold = disk_threshold,
    heartbeatTimeout = heartbeat_timeout,
    maintenanceMode = maintenance_mode
)

fun ServerGroupDto.toEntity() = ServerGroupEntity(
    id = id,
    createdAt = createdAt,
    name = name,
    userId = user
)

fun GroupServerLinkDto.toEntity() = GroupServerLinkEntity(
    createdAt = createdAt,
    server = server,
    group = group
)

fun CommandQueueDto.toEntity() = CommandQueueEntity(
    id = id ?: 0L,
    sender = sender,
    server = server,
    command = command,
    status = status,
    datetimeReceipt = datetimeReceipt,
    datetimeExecution = datetimeExecution,
    serverOutput = serverOutput
)

fun ServerLogDto.toEntity() = ServerLogEntity(
    id = id ?: "${server}_$datetime",
    createdAt = createdAt,
    datetime = datetime,
    server = server,
    cpuUsage = cpuUsage,
    ramUsage = ramUsage,
    uptime = uptime,
    diskUsage = diskUsage,
    diskUsagePercentage = diskUsagePercentage
)

fun ServerEventDto.toEntity() = ServerEventEntity(
    id = id ?: "${server}_${datetimeStart.orEmpty()}",
    createdAt = createdAt,
    datetimeStart = datetimeStart,
    datetimeEnd = datetimeEnd,
    server = server,
    type = type,
    status = status
)
