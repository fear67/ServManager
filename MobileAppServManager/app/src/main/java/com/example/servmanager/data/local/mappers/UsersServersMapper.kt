package com.example.servmanager.data.local.mappers

import com.example.servmanager.data.local.entities.ProfileEntity
import com.example.servmanager.data.local.entities.UserServerEntity
import com.example.servmanager.domain.models.Profile
import com.example.servmanager.domain.models.UserServerDto

fun ProfileEntity.toDomain(): Profile = Profile(
    id = id,
    enable_push = enablePush,
    login = login
)

fun Profile.toEntity(): ProfileEntity = ProfileEntity(
    id = id,
    enablePush = enable_push,
    login = login
)

fun UserServerEntity.toDomain(): UserServerDto = UserServerDto(
    created_at = createdAt,
    Server = server,
    User = user
)

fun UserServerDto.toEntity(): UserServerEntity = UserServerEntity(
    createdAt = created_at,
    server = Server,
    user = User
)