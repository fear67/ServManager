package com.example.servmanager.domain.repository

import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerGroup
import com.example.servmanager.domain.models.ServerParameters
import kotlinx.coroutines.flow.Flow

interface ServerRepository {
    fun observeServers(): Flow<List<Server>>
    suspend fun getServerById(serverId: String): Server
    suspend fun registerServer(name: String, ip: String, os: String, osType: String): Server
    suspend fun deleteServer(serverId: String): Unit
    suspend fun getServerParameters(serverId: String): ServerParameters
    suspend fun updateServerParameters(parameters: ServerParameters): Unit
    suspend fun getGroups(): List<ServerGroup>
    suspend fun getServersByGroup(groupId: String): List<Server>
    suspend fun createGroup(name: String): ServerGroup
    suspend fun assignServerToGroup(serverId: String, groupId: String): Unit
}