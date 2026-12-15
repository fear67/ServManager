package com.example.servmanager.usecasetests

import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerGroup
import com.example.servmanager.domain.models.ServerParameters
import com.example.servmanager.domain.repository.ServerRepository
import com.example.servmanager.domain.usecase.ObserveServersUseCase
import com.example.servmanager.domain.usecase.RegisterNewServerUseCase
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ServerUseCaseTest {

    private class FakeServerRepository(
        private val servers: List<Server> = emptyList(),
        var shouldFailOnRegister: Boolean = false
    ) : ServerRepository {
        override fun observeServers(): Flow<List<Server>> = flowOf(servers)
        override fun observeServerById(serverId: String): Flow<Server?> =
            flowOf(servers.firstOrNull { it.id == serverId })

        override suspend fun registerServer(
            name: String,
            ip: String,
            os: String,
            osType: String
        ): DomainResult<Server> {
            if (shouldFailOnRegister) return DomainResult.Error(DomainError.NetworkUnavailable)
            return DomainResult.Success(
                Server(
                    id = "srv-new-01",
                    Name = name,
                    Owner = "usr-1",
                    IP = ip,
                    OC = os,
                    OC_type = osType,
                    Token = "secret-agent-token-123"
                )
            )
        }

        override suspend fun getServerById(serverId: String): DomainResult<Server> =
            DomainResult.Success(servers.first())
        override suspend fun deleteServer(serverId: String): DomainResult<Unit> = DomainResult.Success(Unit)
        override suspend fun getServerParameters(serverId: String): DomainResult<ServerParameters> =
            DomainResult.Success(ServerParameters(id = serverId))
        override suspend fun getCachedServerParameters(serverId: String): ServerParameters? = null
        override suspend fun updateServerParameters(parameters: ServerParameters): DomainResult<Unit> =
            DomainResult.Success(Unit)
        override suspend fun getGroups(): DomainResult<List<ServerGroup>> = DomainResult.Success(emptyList())
        override suspend fun createGroup(name: String): DomainResult<ServerGroup> =
            DomainResult.Success(ServerGroup(id = "g1", name = name))
        override suspend fun assignServerToGroup(serverId: String, groupId: String): DomainResult<Unit> =
            DomainResult.Success(Unit)
        override suspend fun getServersByGroup(groupId: String): DomainResult<List<Server>> =
            DomainResult.Success(emptyList())
    }

    @Test
    fun `observeServers returns list of user servers`() = runTest {
        val mockServers = listOf(
            Server(id = "1", Name = "Prod", Owner = "u1", OC_type = "Linux", Token = "t1"),
            Server(id = "2", Name = "Stage", Owner = "u1", OC_type = "Windows", Token = "t2")
        )
        val useCase = ObserveServersUseCase(FakeServerRepository(servers = mockServers))

        val result = useCase().first()

        assertEquals(2, result.size)
        assertEquals("Prod", result[0].Name)
    }

    @Test
    fun `registerServer returns ValidationError when IP is invalid`() = runTest {
        val useCase = RegisterNewServerUseCase(FakeServerRepository())

        val result = useCase(
            name = "Main Server",
            ip = "999.168.1.1",
            os = "Ubuntu 24.04",
            osType = "Linux"
        )

        assertTrue(result is DomainResult.Error)
        assertTrue((result as DomainResult.Error).error is DomainError.ValidationError)
    }

    @Test
    fun `registerServer allows empty IP and substitutes Auto`() = runTest {
        val useCase = RegisterNewServerUseCase(FakeServerRepository())

        val result = useCase(
            name = "Cloud Node",
            ip = "",
            os = "Debian 12",
            osType = "Linux"
        )

        assertTrue(result is DomainResult.Success)
        assertEquals("Auto", (result as DomainResult.Success).data.IP)
    }
}
