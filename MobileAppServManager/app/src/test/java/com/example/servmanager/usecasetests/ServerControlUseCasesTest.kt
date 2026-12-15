package com.example.servmanager.usecasetests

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

    private class FakeCommandRepository : CommandRepository {
        override suspend fun sendCommand(serverId: String, command: String): DomainResult<CommandQueue> {
            return DomainResult.Success(
                CommandQueue(
                    id = 1L,
                    sender = "usr-1",
                    server = serverId,
                    command = command
                )
            )
        }

        override fun observeCommandsQueue(serverId: String): Flow<List<CommandQueue>> = flowOf(emptyList())
    }

    private class FakeTelemetryRepository(private val log: ServerLog?) : TelemetryRepository {
        override fun observeLatestTelemetry(serverId: String): Flow<ServerLog?> = flowOf(log)
        override suspend fun getTelemetryHistory(serverId: String, period: TelemetryPeriod): DomainResult<List<ServerLog>> =
            DomainResult.Success(emptyList())
        override suspend fun getServerEvents(serverId: String): DomainResult<List<ServerEvent>> =
            DomainResult.Success(emptyList())
        override suspend fun getCachedTelemetryHistory(serverId: String, period: TelemetryPeriod): List<ServerLog> =
            emptyList()
        override suspend fun getCachedServerEvents(serverId: String): List<ServerEvent> = emptyList()
    }

    private class FakeParametersRepository : ServerRepository {
        var savedParameters: ServerParameters? = null

        override suspend fun updateServerParameters(parameters: ServerParameters): DomainResult<Unit> {
            savedParameters = parameters
            return DomainResult.Success(Unit)
        }

        override fun observeServers(): Flow<List<Server>> = flowOf(emptyList())
        override fun observeServerById(serverId: String): Flow<Server?> = flowOf(null)
        override suspend fun getServerById(serverId: String): DomainResult<Server> =
            DomainResult.Error(DomainError.UnknownError("Not mocked"))
        override suspend fun registerServer(name: String, ip: String, os: String, osType: String): DomainResult<Server> =
            DomainResult.Error(DomainError.UnknownError("Not mocked"))
        override suspend fun deleteServer(serverId: String): DomainResult<Unit> = DomainResult.Success(Unit)
        override suspend fun getServerParameters(serverId: String): DomainResult<ServerParameters> =
            DomainResult.Success(ServerParameters(id = serverId))
        override suspend fun getCachedServerParameters(serverId: String): ServerParameters? = null
        override suspend fun getGroups(): DomainResult<List<ServerGroup>> = DomainResult.Success(emptyList())
        override suspend fun createGroup(name: String): DomainResult<ServerGroup> =
            DomainResult.Success(ServerGroup(id = "g1", name = name))
        override suspend fun assignServerToGroup(serverId: String, groupId: String): DomainResult<Unit> =
            DomainResult.Success(Unit)
        override suspend fun getServersByGroup(groupId: String): DomainResult<List<Server>> =
            DomainResult.Success(emptyList())
    }

    @Test
    fun `executeCommand returns DangerousCommandDetected for unsafe command`() = runTest {
        val useCase = ExecuteTerminalCommandUseCase(
            FakeCommandRepository(),
            TerminalCommandValidator()
        )

        val result = useCase(serverId = "srv-1", command = "ls -la && rm -rf /", isBiometricVerified = true)

        assertEquals(DomainResult.Error(DomainError.DangerousCommandDetected), result)
    }

    @Test
    fun `executeCommand returns BiometricNotVerified when biometric check fails`() = runTest {
        val useCase = ExecuteTerminalCommandUseCase(
            FakeCommandRepository(),
            TerminalCommandValidator()
        )

        val result = useCase(serverId = "srv-1", command = "ls -la", isBiometricVerified = false)

        assertEquals(DomainResult.Error(DomainError.BiometricNotVerified), result)
    }

    @Test
    fun `observeTelemetry emits latest server log`() = runTest {
        val expectedLog = ServerLog(
            datetime = "2026-11-20T09:00:00Z",
            Server = "srv-1",
            CPU_usage = 45,
            RAM_usage = 60
        )
        val useCase = ObserveServerTelemetryUseCase(FakeTelemetryRepository(expectedLog))

        val result = useCase("srv-1").first()

        assertEquals(expectedLog, result)
    }

    @Test
    fun `configureThresholds returns ValidationError when CPU threshold is out of range`() = runTest {
        val useCase = ConfigureAlertThresholdsUseCase(FakeParametersRepository())
        val invalidParams = ServerParameters(id = "srv-1", CPU_threshold = 150)

        val result = useCase(invalidParams)

        assertTrue(result is DomainResult.Error)
        assertTrue((result as DomainResult.Error).error is DomainError.ValidationError)
    }
}