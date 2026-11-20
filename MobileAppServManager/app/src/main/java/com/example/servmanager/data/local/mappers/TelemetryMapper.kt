package com.example.servmanager.data.local.mappers

import com.example.servmanager.data.local.entities.ServerEventEntity
import com.example.servmanager.data.local.entities.ServerLogEntity
import com.example.servmanager.domain.models.ServerEvent
import com.example.servmanager.domain.models.ServerLog
import java.util.UUID

fun ServerLogEntity.toDomain(): ServerLog = ServerLog(
    id = id,
    created_at = createdAt,
    datetime = datetime,
    Server = server,
    CPU_usage = cpuUsage,
    RAM_usage = ramUsage,
    UPtime = uptime,
    Disk_usage = diskUsage,
    Disk_usage_percantage = diskUsagePercentage
)

fun ServerLog.toEntity(): ServerLogEntity = ServerLogEntity(
    id = id ?: UUID.randomUUID().toString(),
    createdAt = created_at,
    datetime = datetime,
    server = Server,
    cpuUsage = CPU_usage,
    ramUsage = RAM_usage,
    uptime = UPtime,
    diskUsage = Disk_usage,
    diskUsagePercentage = Disk_usage_percantage
)

fun ServerEventEntity.toDomain(): ServerEvent = ServerEvent(
    id = id,
    created_at = createdAt,
    datetime_start = datetimeStart,
    datetime_end = datetimeEnd,
    server = server,
    type = type,
    status = status
)

fun ServerEvent.toEntity(): ServerEventEntity = ServerEventEntity(
    id = id ?: UUID.randomUUID().toString(),
    createdAt = created_at,
    datetimeStart = datetime_start,
    datetimeEnd = datetime_end,
    server = server,
    type = type,
    status = status
)