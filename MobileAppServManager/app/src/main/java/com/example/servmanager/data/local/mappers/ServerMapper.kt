package com.example.servmanager.data.local.mappers

import com.example.servmanager.data.local.entities.ServerEntity
import com.example.servmanager.data.local.entities.ServerParametersEntity
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerParameters

fun ServerEntity.toDomain(): Server = Server(
    id = id,
    created_at = createdAt,
    Name = name,
    Owner = owner,
    IP = ip,
    OC = os,
    OC_type = osType,
    Token = token,
    Status = status
)

fun Server.toEntity(): ServerEntity = ServerEntity(
    id = id,
    createdAt = created_at,
    name = Name,
    owner = Owner,
    ip = IP,
    os = OC,
    osType = OC_type,
    token = Token,
    status = Status ?: "Offline"
)

fun ServerParametersEntity.toDomain(): ServerParameters = ServerParameters(
    id = id,
    created_at = createdAt,
    CPU_threshold = cpuThreshold,
    RAM_threshold = ramThreshold,
    disk_threshold = diskThreshold,
    heartbeat_timeout = heartbeatTimeout,
    maintenance_mode = maintenanceMode
)

fun ServerParameters.toEntity(): ServerParametersEntity = ServerParametersEntity(
    id = id,
    createdAt = created_at,
    cpuThreshold = CPU_threshold,
    ramThreshold = RAM_threshold,
    diskThreshold = disk_threshold,
    heartbeatTimeout = heartbeat_timeout,
    maintenanceMode = maintenance_mode
)