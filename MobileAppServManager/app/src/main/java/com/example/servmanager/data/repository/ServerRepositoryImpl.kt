package com.example.servmanager.data.repository

import androidx.room.util.copy
import com.example.servmanager.data.local.SessionStorage
import com.example.servmanager.data.local.entities.GroupServerLinkEntity
import com.example.servmanager.data.local.entities.ServerEntity
import com.example.servmanager.data.local.localdatasourse.ServerLocalDataSource
import com.example.servmanager.data.local.mappers.toDomain
import com.example.servmanager.data.remote.mappers.toDto
import com.example.servmanager.data.remote.mappers.toEntity
import com.example.servmanager.data.remote.remotedatasourse.ServerRemoteDataSource
import com.example.servmanager.data.remote.remotedatasourse.TelemetryRemoteDataSource
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerGroup
import com.example.servmanager.domain.models.ServerParameters
import com.example.servmanager.domain.repository.ServerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.isActive
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class ServerRepositoryImpl @Inject constructor(
    private val remoteDataSource: ServerRemoteDataSource,
    private val telemetryRemoteDataSource: TelemetryRemoteDataSource,
    private val localDataSource: ServerLocalDataSource,
    private val sessionStorage: SessionStorage
) : ServerRepository {

    override fun observeServers(): Flow<List<Server>> {
        val localFlow = localDataSource.observeServers()
            .map { entities -> entities.map { it.toDomain() } }

        val pollingFlow = kotlinx.coroutines.flow.flow<List<Server>> {
            while (kotlinx.coroutines.currentCoroutineContext().isActive) {
                runCatching {
                    val remote = remoteDataSource.getServers()
                    val remoteIds = remote.map { it.id }.toSet()
                    val localServers = localDataSource.observeServers().firstOrNull().orEmpty()

                    localServers.filter { it.id !in remoteIds }.forEach { deleted ->
                        localDataSource.deleteServer(deleted.id)
                    }

                    val updatedEntities = remote.map { applyHeartbeatTimeout(it.toEntity()) }
                    localDataSource.saveServers(updatedEntities)
                }
                kotlinx.coroutines.delay(10000L)
            }
        }

        return kotlinx.coroutines.flow.merge(localFlow, pollingFlow)
    }

    override suspend fun getServerById(serverId: String): DomainResult<Server> {
        return try {
            val remote = runCatching { remoteDataSource.getServerById(serverId) }.getOrNull()
            if (remote != null) {
                val entity = applyHeartbeatTimeout(remote.toEntity())
                localDataSource.saveServer(entity)
                return DomainResult.Success(entity.toDomain())
            }
            val local = localDataSource.getServerById(serverId)?.toDomain()
            if (local != null) {
                DomainResult.Success(local)
            } else {
                DomainResult.Error(DomainError.ServerNotFound)
            }
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun registerServer(
        name: String,
        ip: String,
        os: String,
        osType: String
    ): DomainResult<Server> {
        return try {
            val ownerId = sessionStorage.getUserId()
                ?: return DomainResult.Error(DomainError.Unauthorized)
            val createdDto = remoteDataSource.registerServer(name, ownerId, ip, os, osType)
            val entity = createdDto.toEntity()
            localDataSource.saveServer(entity)
            DomainResult.Success(entity.toDomain())
        } catch (_: IOException) {
            DomainResult.Error(DomainError.NetworkUnavailable)
        } catch (e: HttpException) {
            DomainResult.Error(DomainError.UnknownError(e.message()))
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun deleteServer(serverId: String): DomainResult<Unit> {
        return try {
            remoteDataSource.deleteServer(serverId)
            localDataSource.deleteServer(serverId)
            DomainResult.Success(Unit)
        } catch (_: IOException) {
            DomainResult.Error(DomainError.NetworkUnavailable)
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun getServerParameters(serverId: String): DomainResult<ServerParameters> {
        return try {
            val remote = runCatching { remoteDataSource.getServerParameters(serverId) }.getOrNull()
            if (remote != null) {
                val entity = remote.toEntity()
                localDataSource.saveServerParameters(entity)
                return DomainResult.Success(entity.toDomain())
            }
            val local = localDataSource.getServerParameters(serverId)?.toDomain()
                ?: ServerParameters(id = serverId)
            DomainResult.Success(local)
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun updateServerParameters(parameters: ServerParameters): DomainResult<Unit> {
        return try {
            val dto = parameters.toDto()
            remoteDataSource.updateServerParameters(dto)
            localDataSource.saveServerParameters(dto.toEntity())
            DomainResult.Success(Unit)
        } catch (_: IOException) {
            DomainResult.Error(DomainError.NetworkUnavailable)
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun getGroups(): DomainResult<List<ServerGroup>> {
        return try {
            runCatching {
                val remote = remoteDataSource.getGroups()
                val remoteIds = remote.map { it.id }.toSet()
                localDataSource.getGroups()
                    .filter { it.id !in remoteIds }
                    .forEach { localDataSource.deleteGroup(it.id) }
                localDataSource.saveGroups(remote.map { it.toEntity() })
            }
            DomainResult.Success(localDataSource.getGroups().map { it.toDomain() })
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun getServersByGroup(groupId: String): DomainResult<List<Server>> {
        return try {
            runCatching {
                val links = remoteDataSource.getGroupLinks(groupId)
                localDataSource.saveGroupLinks(links.map { it.toEntity() })
            }
            DomainResult.Success(localDataSource.getServersByGroup(groupId).map { it.toDomain() })
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun createGroup(name: String): DomainResult<ServerGroup> {
        return try {
            val userId = sessionStorage.getUserId()
                ?: return DomainResult.Error(DomainError.Unauthorized)
            val createdDto = remoteDataSource.createGroup(name, userId)
            val entity = createdDto.toEntity()
            localDataSource.saveGroup(entity)
            DomainResult.Success(entity.toDomain())
        } catch (_: IOException) {
            DomainResult.Error(DomainError.NetworkUnavailable)
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun assignServerToGroup(serverId: String, groupId: String): DomainResult<Unit> {
        return try {
            remoteDataSource.assignServerToGroup(serverId, groupId)
            localDataSource.assignServerToGroup(
                GroupServerLinkEntity(server = serverId, group = groupId)
            )
            DomainResult.Success(Unit)
        } catch (_: IOException) {
            DomainResult.Error(DomainError.NetworkUnavailable)
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    private suspend fun applyHeartbeatTimeout(entity: ServerEntity): com.example.servmanager.data.local.entities.ServerEntity {
        val params = runCatching { remoteDataSource.getServerParameters(entity.id) }.getOrNull()
        val timeoutSec = (params?.heartbeatTimeout ?: 60).coerceAtLeast(15)

        val latestLog = runCatching { telemetryRemoteDataSource.getLatestServerLog(entity.id) }.getOrNull()
        val lastTimestampStr = latestLog?.datetime ?: latestLog?.createdAt

        if (lastTimestampStr.isNullOrBlank()) {
            return entity.copy(status = "Offline")
        }

        val lastMillis = parseIsoToMillis(lastTimestampStr)
        val isTimedOut = lastMillis == null || (System.currentTimeMillis() - lastMillis) > timeoutSec * 1000L

        return if (isTimedOut) {
            entity.copy(status = "Offline")
        } else {
            entity
        }
    }

    private fun parseIsoToMillis(isoString: String): Long? {
        val normalized = isoString.trim()
            .replace(Regex("\\.(\\d{3})\\d+"), ".$1")
            .replace(Regex("([+-]00:?00)$"), "Z")

        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd HH:mm:ss'Z'"
        )
        for (pattern in formats) {
            try {
                val sdf = java.text.SimpleDateFormat(pattern, java.util.Locale.US).apply {
                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                }
                val date = sdf.parse(normalized)
                if (date != null) return date.time
            } catch (_: Exception) {
            }
        }
        return null
    }

    override suspend fun getCachedServerParameters(serverId: String): ServerParameters? {
        return localDataSource.getServerParameters(serverId)?.toDomain()
    }

    override fun observeServerById(serverId: String): Flow<Server?> {
        return localDataSource.observeServerById(serverId).map { it?.toDomain() }
    }
}
