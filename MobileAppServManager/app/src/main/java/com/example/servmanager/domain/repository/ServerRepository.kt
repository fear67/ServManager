package com.example.servmanager.domain.repository

import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerGroup
import com.example.servmanager.domain.models.ServerParameters
import kotlinx.coroutines.flow.Flow

interface ServerRepository {
    fun observeServers(): Flow<List<Server>>
    suspend fun getServerById(serverId: String): Result<Server>
    suspend fun registerServer(name: String, ip: String, os: String, osType: String): Result<Server>
    suspend fun deleteServer(serverId: String): Result<Unit>
    suspend fun getServerParameters(serverId: String): Result<ServerParameters>
    suspend fun updateServerParameters(parameters: ServerParameters): Result<Unit>
    suspend fun getGroups(): Result<List<ServerGroup>>
    suspend fun createGroup(name: String): Result<ServerGroup>
    suspend fun assignServerToGroup(serverId: String, groupId: String): Result<Unit>
}