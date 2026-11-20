package com.example.servmanager

import com.example.servmanager.domain.models.CommandQueue
import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerEvent
import com.example.servmanager.domain.models.ServerGroup
import com.example.servmanager.domain.models.ServerLog
import com.example.servmanager.domain.models.ServerParameters
import com.example.servmanager.domain.models.TelemetryPeriod
import com.example.servmanager.domain.repository.CommandRepository
import com.example.servmanager.domain.repository.ServerRepository
import com.example.servmanager.domain.repository.TelemetryRepository
import com.example.servmanager.domain.usecase.ConfigureAlertThresholdsUseCase
import com.example.servmanager.domain.usecase.ExecuteTerminalCommandUseCase
import com.example.servmanager.domain.usecase.ObserveServerTelemetryUseCase
import com.example.servmanager.domain.usecase.TerminalCommandValidator
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ServerControlUseCasesTest {
    // Фейковый CommandRepository
    private class FakeCommandRepository : CommandRepository {
        override suspend fun sendCommand(serverId: String, command: String): Result<CommandQueue> {
            return Result.success(
                CommandQueue(id = 1L, sender = "usr-1", server = serverId, command = command)
            )
        }
        override fun observeCommandsQueue(serverId: String): Flow<List<CommandQueue>> = flowOf(emptyList())
    }

    // Фейковый TelemetryRepository
    private class FakeTelemetryRepository(private val log: ServerLog?) : TelemetryRepository {
        override fun observeLatestTelemetry(serverId: String): Flow<ServerLog?> = flowOf(log)
        override suspend fun getTelemetryHistory(serverId: String, period: TelemetryPeriod) = Result.success(emptyList<ServerLog>())
        override suspend fun getServerEvents(serverId: String) = Result.success(emptyList<ServerEvent>())
    }

    // Фейковый ServerRepository для параметров
    private class FakeParametersRepository : ServerRepository {
        var savedParameters: ServerParameters? = null
        override suspend fun updateServerParameters(parameters: ServerParameters) {
            savedParameters = parameters
        }
        override fun observeServers(): Flow<List<Server>> = flowOf(emptyList())
        override suspend fun getServerById(serverId: String) = throw NotImplementedError()
        override suspend fun registerServer(name: String, ip: String, os: String, osType: String) = throw NotImplementedError()
        override suspend fun deleteServer(serverId: String) {}
        override suspend fun getServerParameters(serverId: String) = ServerParameters(id = serverId)
        override suspend fun getGroups(): List<ServerGroup> = emptyList()
        override suspend fun createGroup(name: String) = ServerGroup("g1", name = name)
        override suspend fun assignServerToGroup(serverId: String, groupId: String) {}
        override suspend fun getServersByGroup(groupId: String): List<Server> = emptyList()
    }

    @Test
    fun `Если обнаружена опасная команда возврат DangerousCommandDetected`() = runTest {
        val useCase = ExecuteTerminalCommandUseCase(
            FakeCommandRepository(),
            TerminalCommandValidator()
        )

        val result = useCase(serverId = "srv-1", command = "ls -la && rm -rf /", isBiometricVerified = true)

        assertEquals(DomainResult.Error(DomainError.DangerousCommandDetected), result)
    }

    @Test
    fun `observeTelemetry выводит последний лог сервера`() = runTest {
        val expectedLog = ServerLog(datetime = "2026-11-20T09:00:00Z", Server = "srv-1", CPU_usage = 45, RAM_usage = 60)
        val useCase = ObserveServerTelemetryUseCase(FakeTelemetryRepository(expectedLog))

        val result = useCase("srv-1").first()

        assertEquals(expectedLog, result)
    }

    @Test
    fun `configureThresholds возвращает ValidationError когда предельное значение для CPU больше 100 или меньше 1`() = runTest {
        val useCase = ConfigureAlertThresholdsUseCase(FakeParametersRepository())
        val invalidParams = ServerParameters(id = "srv-1", CPU_threshold = 150)

        val result = useCase(invalidParams)

        assertTrue(result is DomainResult.Error)
        assertTrue((result as DomainResult.Error).error is DomainError.ValidationError)
    }
}