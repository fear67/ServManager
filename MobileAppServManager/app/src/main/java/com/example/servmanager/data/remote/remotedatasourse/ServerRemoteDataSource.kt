package com.example.servmanager.data.remote.remotedatasourse

import com.example.servmanager.data.remote.dto.CreateGroupRequestDto
import com.example.servmanager.data.remote.dto.CreateServerRequestDto
import com.example.servmanager.data.remote.dto.GroupServerLinkDto
import com.example.servmanager.data.remote.dto.ServerDto
import com.example.servmanager.data.remote.dto.ServerGroupDto
import com.example.servmanager.data.remote.dto.ServerParametersDto
import com.example.servmanager.data.remote.servmanagerapi.ServerApi
import retrofit2.HttpException
import javax.inject.Inject

class ServerRemoteDataSource @Inject constructor(
    private val api: ServerApi
) {
    //Серверы
    suspend fun getServers(): List<ServerDto> = api.getServers()

    suspend fun getServerById(serverId: String): ServerDto? {
        return api.getServerById(idFilter = "eq.$serverId").firstOrNull()
    }

    suspend fun registerServer(
        name: String,
        ownerId: String,
        ip: String,
        os: String,
        osType: String
    ): ServerDto {
        val request = CreateServerRequestDto(
            name = name,
            owner = ownerId,
            ip = ip,
            os = os,
            osType = osType
        )
        return api.registerServer(request).firstOrNull()
            ?: throw IllegalStateException("Сервер создан, но БД вернула пустой ответ")
    }

    suspend fun deleteServer(serverId: String) {
        val response = api.deleteServer(idFilter = "eq.$serverId")
        if (!response.isSuccessful) throw HttpException(response)
    }

    //Параметры
    suspend fun getServerParameters(serverId: String): ServerParametersDto? {
        return api.getServerParameters(idFilter = "eq.$serverId").firstOrNull()
    }

    suspend fun updateServerParameters(parameters: ServerParametersDto) {
        api.updateServerParameters(
            idFilter = "eq.${parameters.id}",
            parameters = parameters
        )
    }

    //Группы и связи
    suspend fun getGroups(): List<ServerGroupDto> = api.getGroups()

    suspend fun createGroup(name: String, userId: String): ServerGroupDto {
        val request = CreateGroupRequestDto(name = name, user = userId)
        return api.createGroup(request).firstOrNull()
            ?: throw IllegalStateException("Группа создана, но БД вернула пустой ответ")
    }

    suspend fun assignServerToGroup(serverId: String, groupId: String) {
        val nowIso = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }.format(java.util.Date())

        val response = api.assignServerToGroup(
            GroupServerLinkDto(
                createdAt = nowIso,
                server = serverId,
                group = groupId
            )
        )
        if (!response.isSuccessful) {
            val errorBody = response.errorBody()?.string()
            throw IllegalStateException("Ошибка привязки к группе (${response.code()}): $errorBody")
        }
    }

    suspend fun getGroupLinks(groupId: String): List<GroupServerLinkDto> {
        return api.getGroupLinks(groupFilter = "eq.$groupId")
    }
}