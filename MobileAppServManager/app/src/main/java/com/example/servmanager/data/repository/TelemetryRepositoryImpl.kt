package com.example.servmanager.data.repository

import com.example.servmanager.data.local.localdatasourse.TelemetryLocalDataSource
import com.example.servmanager.data.local.mappers.toDomain
import com.example.servmanager.data.remote.mappers.toEntity
import com.example.servmanager.data.remote.remotedatasourse.TelemetryRemoteDataSource
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.ServerEvent
import com.example.servmanager.domain.models.ServerLog
import com.example.servmanager.domain.models.TelemetryPeriod
import com.example.servmanager.domain.repository.TelemetryRepository
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.isActive
import javax.inject.Inject

class TelemetryRepositoryImpl @Inject constructor(
    private val remoteDataSource: TelemetryRemoteDataSource,
    private val localDataSource: TelemetryLocalDataSource
) : TelemetryRepository {

    override fun observeLatestTelemetry(serverId: String): Flow<ServerLog?> {
        val localFlow = localDataSource.observeLatestTelemetry(serverId)
            .map { it?.toDomain() }

        val pollingFlow = flow<ServerLog?> {
            while (currentCoroutineContext().isActive) {
                runCatching {
                    val remote = remoteDataSource.getServerLogs(serverId, period = TelemetryPeriod.ONE_HOUR)
                    if (remote.isNotEmpty()) {
                        localDataSource.saveLogs(remote.map { it.toEntity() })
                    }
                }
                delay(15000L)
            }
        }

        return merge(localFlow, pollingFlow)
    }

    override suspend fun getTelemetryHistory(
        serverId: String,
        period: TelemetryPeriod
    ): DomainResult<List<ServerLog>> {
        return try {
            val remote = runCatching {
                remoteDataSource.getServerLogs(serverId, period = period)
            }.getOrNull()

            if (!remote.isNullOrEmpty()) {
                val entities = remote.map { it.toEntity() }
                localDataSource.saveLogs(entities)
                DomainResult.Success(entities.map { it.toDomain() }.reversed())
            } else {
                val local = localDataSource.getTelemetryHistory(serverId, limit = period.hours * 240)
                    .map { it.toDomain() }
                    .reversed()
                DomainResult.Success(local)
            }
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun getServerEvents(serverId: String): DomainResult<List<ServerEvent>> {
        return try {
            val remote = runCatching {
                remoteDataSource.getServerEvents(serverId)
            }.getOrNull()

            if (remote != null) {
                val entities = remote.map { it.toEntity() }
                if (entities.isEmpty()) {
                    localDataSource.clearEventsForServer(serverId)
                } else {
                    localDataSource.deleteEventsNotIn(serverId, entities.map { it.id })
                    localDataSource.saveEvents(entities)
                }
                DomainResult.Success(entities.map { it.toDomain() })
            } else {
                DomainResult.Success(localDataSource.getServerEvents(serverId).map { it.toDomain() })
            }
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }

    override suspend fun getCachedTelemetryHistory(serverId: String, period: TelemetryPeriod): List<ServerLog> {
        return localDataSource.getTelemetryHistory(serverId, limit = period.hours * 240)
            .map { it.toDomain() }
            .reversed()
    }

    override suspend fun getCachedServerEvents(serverId: String): List<ServerEvent> {
        return localDataSource.getServerEvents(serverId).map { it.toDomain() }
    }
}
