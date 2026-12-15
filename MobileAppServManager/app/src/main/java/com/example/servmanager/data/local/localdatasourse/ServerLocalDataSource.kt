package com.example.servmanager.data.local.localdatasourse

import com.example.servmanager.data.local.dao.GroupDao
import com.example.servmanager.data.local.dao.ServerDao
import com.example.servmanager.data.local.entities.GroupServerLinkEntity
import com.example.servmanager.data.local.entities.ServerEntity
import com.example.servmanager.data.local.entities.ServerGroupEntity
import com.example.servmanager.data.local.entities.ServerParametersEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ServerLocalDataSource @Inject constructor(
    private val serverDao: ServerDao,
    private val groupDao: GroupDao
) {
    //Серверы
    fun observeServers(): Flow<List<ServerEntity>> = serverDao.observeServers()

    suspend fun getServerById(serverId: String): ServerEntity? = serverDao.getServerById(serverId)

    suspend fun saveServers(servers: List<ServerEntity>) = serverDao.insertServers(servers)

    suspend fun saveServer(server: ServerEntity) = serverDao.insertServer(server)

    suspend fun deleteServer(serverId: String) = serverDao.deleteServerById(serverId)

    //Параметры
    suspend fun getServerParameters(serverId: String): ServerParametersEntity? {
        return serverDao.getServerParameters(serverId)
    }

    suspend fun saveServerParameters(parameters: ServerParametersEntity) {
        serverDao.insertServerParameters(parameters)
    }

    //Группы и связи
    suspend fun getGroups(): List<ServerGroupEntity> = groupDao.getGroups()

    suspend fun saveGroups(groups: List<ServerGroupEntity>) = groupDao.insertGroups(groups)

    suspend fun saveGroup(group: ServerGroupEntity) = groupDao.insertGroup(group)

    suspend fun saveGroupLinks(links: List<GroupServerLinkEntity>) = groupDao.insertGroupLinks(links)

    suspend fun assignServerToGroup(link: GroupServerLinkEntity) = groupDao.insertGroupLink(link)

    suspend fun getServersByGroup(groupId: String): List<ServerEntity> {
        return groupDao.getServersByGroup(groupId)
    }

    fun observeServerById(serverId: String): Flow<ServerEntity?> = serverDao.observeServerById(serverId)

    suspend fun deleteGroup(groupId: String) {
        groupDao.deleteLinksByGroup(groupId)
        groupDao.deleteGroupById(groupId)
    }

    suspend fun replaceGroupLinks(groupId: String, links: List<GroupServerLinkEntity>) {
        groupDao.deleteLinksByGroup(groupId)
        groupDao.insertGroupLinks(links)
    }


}