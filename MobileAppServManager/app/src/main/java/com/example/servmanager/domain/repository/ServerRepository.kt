package com.example.servmanager.domain.repository

import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerGroup
import com.example.servmanager.domain.models.ServerParameters
import kotlinx.coroutines.flow.Flow

interface ServerRepository {
    fun observeServers(): Flow<List<Server>>
    suspend fun getServerById(serverId: String): DomainResult<Server>
    suspend fun registerServer(name: String, ip: String, os: String, osType: String): DomainResult<Server>
    suspend fun deleteServer(serverId: String): DomainResult<Unit>
    suspend fun getServerParameters(serverId: String): DomainResult<ServerParameters>
    suspend fun updateServerParameters(parameters: ServerParameters): DomainResult<Unit>
    suspend fun getGroups(): DomainResult<List<ServerGroup>>
    suspend fun getServersByGroup(groupId: String): DomainResult<List<Server>>
    suspend fun createGroup(name: String): DomainResult<ServerGroup>
    suspend fun assignServerToGroup(serverId: String, groupId: String): DomainResult<Unit>
    suspend fun getCachedServerParameters(serverId: String): ServerParameters?
    fun observeServerById(serverId: String): Flow<Server?>
}