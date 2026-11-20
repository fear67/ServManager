package com.example.servmanager.data.local.mappers

import com.example.servmanager.data.local.entities.GroupServerLinkEntity
import com.example.servmanager.data.local.entities.ServerGroupEntity
import com.example.servmanager.domain.models.GroupServerLink
import com.example.servmanager.domain.models.ServerGroup

fun ServerGroupEntity.toDomain(): ServerGroup = ServerGroup(
    id = id,
    created_at = createdAt,
    name = name,
    User = userId
)

fun ServerGroup.toEntity(): ServerGroupEntity = ServerGroupEntity(
    id = id,
    createdAt = created_at,
    name = name,
    userId = User
)

fun GroupServerLinkEntity.toDomain(): GroupServerLink = GroupServerLink(
    created_at = createdAt,
    server = server,
    group = group
)

fun GroupServerLink.toEntity(): GroupServerLinkEntity = GroupServerLinkEntity(
    createdAt = created_at,
    server = server,
    group = group
)