package com.example.servmanager.data.repository

import com.example.servmanager.domain.repository.SessionStorage
import com.example.servmanager.data.local.localdatasourse.CommandLocalDataSource
import com.example.servmanager.data.local.mappers.toDomain
import com.example.servmanager.data.remote.mappers.toEntity
import com.example.servmanager.data.remote.remotedatasourse.CommandRemoteDataSource
import com.example.servmanager.domain.models.CommandQueue
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.repository.CommandRepository
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.isActive
import java.io.IOException
import javax.inject.Inject

class CommandRepositoryImpl @Inject constructor(
    private val remoteDataSource: CommandRemoteDataSource,
    private val localDataSource: CommandLocalDataSource,
    private val sessionStorage: SessionStorage
) : CommandRepository {

    override suspend fun sendCommand(serverId: String, command: String): DomainResult<CommandQueue> {
        return try {
            val senderId = sessionStorage.getUserId()
                ?: return DomainResult.Error(DomainError.Unauthorized)
            val createdDto = remoteDataSource.sendCommand(senderId, serverId, command)
            val entity = createdDto.toEntity()
            localDataSource.saveCommand(entity)
            DomainResult.Success(entity.toDomain())
        } catch (_: IOException) {
            DomainResult.Error(DomainError.NetworkUnavailable)
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override fun observeCommandsQueue(serverId: String): Flow<List<CommandQueue>> {
        val localFlow = localDataSource.observeCommandsQueue(serverId)
            .map { list -> list.map { it.toDomain() } }

        val pollingFlow = flow<List<CommandQueue>> {
            while (currentCoroutineContext().isActive) {
                runCatching {
                    val remote = remoteDataSource.getCommandsQueue(serverId)
                    localDataSource.saveCommands(remote.map { it.toEntity() })
                }
                delay(5000L)
            }
        }

        return merge(localFlow, pollingFlow)
    }
}
