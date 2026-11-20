package com.example.servmanager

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
        var shouldThrowOnRegister: Boolean = false
    ) : ServerRepository {
        override fun observeServers(): Flow<List<Server>> = flowOf(servers)

        override suspend fun registerServer(
            name: String,
            ip: String,
            os: String,
            osType: String
        ): Server {
            if (shouldThrowOnRegister) throw RuntimeException("Ошибка сети")
            return Server(
                id = "srv-new-01",
                Name = name,
                Owner = "usr-1",
                IP = ip,
                OC = os,
                OC_type = osType,
                Token = "secret-agent-token-123"
            )
        }

        // Заглушки для остальных методов интерфейса
        override suspend fun getServerById(serverId: String) = servers.first()
        override suspend fun deleteServer(serverId: String) {}
        override suspend fun getServerParameters(serverId: String) = ServerParameters(id = serverId)
        override suspend fun updateServerParameters(parameters: ServerParameters) {}
        override suspend fun getGroups(): List<ServerGroup> = emptyList()
        override suspend fun createGroup(name: String) = ServerGroup(id = "g1", name = name)
        override suspend fun assignServerToGroup(serverId: String, groupId: String) {}
        override suspend fun getServersByGroup(groupId: String): List<Server> = emptyList()
    }

    @Test
    fun `observeServers выдает список пользовательских серверов`() = runTest {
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
    fun `egisterServer возвращает ValidationError, если IP некорректный`() = runTest {
        val useCase = RegisterNewServerUseCase(FakeServerRepository())

        val result = useCase(
            name = "Main Server",
            ip = "999.168.1.1", // Невалидный IP
            os = "Ubuntu 24.04",
            osType = "Linux"
        )

        assertTrue(result is DomainResult.Error)
        assertTrue((result as DomainResult.Error).error is DomainError.ValidationError)
    }
}