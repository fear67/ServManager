package com.example.servmanager.data.remote.remotedatasourse

import com.example.servmanager.domain.models.GroupServerLink
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerGroup
import com.example.servmanager.domain.models.ServerParameters
import javax.inject.Inject

class ServerRemoteDataSource @Inject constructor(
    private val api: SupabaseApi
) {
    // --- Серверы ---
    suspend fun getServers(): List<Server> = api.getServers()

    suspend fun getServerById(serverId: String): Server? {
        return api.getServerById(idFilter = "eq.$serverId").firstOrNull()
    }

    suspend fun registerServer(
        name: String,
        ownerId: String,
        ip: String,
        os: String,
        osType: String
    ): Server {
        val request = CreateServerRequestDto(
            Name = name,
            Owner = ownerId,
            IP = ip,
            OC = os,
            OC_type = osType
        )
        return api.registerServer(request).first()
    }

    suspend fun deleteServer(serverId: String) {
        api.deleteServer(idFilter = "eq.$serverId")
    }

    // --- Параметры ---
    suspend fun getServerParameters(serverId: String): ServerParameters? {
        return api.getServerParameters(idFilter = "eq.$serverId").firstOrNull()
    }

    suspend fun updateServerParameters(parameters: ServerParameters) {
        api.updateServerParameters(
            idFilter = "eq.${parameters.id}",
            parameters = parameters
        )
    }

    // --- Группы и связи ---
    suspend fun getGroups(): List<ServerGroup> = api.getGroups()

    suspend fun createGroup(name: String, userId: String): ServerGroup {
        val request = CreateGroupRequestDto(name = name, User = userId)
        return api.createGroup(request).first()
    }

    suspend fun assignServerToGroup(serverId: String, groupId: String) {
        api.assignServerToGroup(GroupServerLink(server = serverId, group = groupId))
    }

    suspend fun getGroupLinks(groupId: String): List<GroupServerLink> {
        return api.getGroupLinks(groupFilter = "eq.$groupId")
    }
}