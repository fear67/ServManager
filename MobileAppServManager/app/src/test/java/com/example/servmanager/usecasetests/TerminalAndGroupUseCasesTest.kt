package com.example.servmanager.usecasetests

import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.models.ServerParameters
import com.example.servmanager.domain.repository.ServerRepository
import com.example.servmanager.domain.usecase.ConfigureAlertThresholdsUseCase
import com.example.servmanager.domain.usecase.GetServersByGroupUseCase
import com.example.servmanager.domain.usecase.RegisterNewServerUseCase
import com.example.servmanager.domain.usecase.TerminalCommandValidator
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TerminalAndGroupUseCasesTest {

    // --- 1. TerminalCommandValidator ---
    @Test
    fun `валидатор разрешает безопасные системные команды`() {
        val validator = TerminalCommandValidator()

        assertTrue(validator.isSafe("ls -la"))
        assertTrue(validator.isSafe("df -h"))
        assertTrue(validator.isSafe("systemctl status nginx"))
        assertTrue(validator.isSafe("dir C:\\ServManager"))
    }

    @Test
    fun `валидатор отклоняет пустую строку или строку из пробелов`() {
        val validator = TerminalCommandValidator()

        assertFalse(validator.isSafe(""))
        assertFalse(validator.isSafe("   "))
    }

    @Test
    fun `валидатор блокирует цепочки команд и деструктивные шаблоны`() {
        val validator = TerminalCommandValidator()

        assertFalse(validator.isSafe("ls; rm -rf /"))
        assertFalse(validator.isSafe("echo 1 && reboot"))
        assertFalse(validator.isSafe("cat /etc/passwd | grep root"))
        assertFalse(validator.isSafe("mkfs.ext4 /dev/sda1"))
        assertFalse(validator.isSafe(":(){ :|:& };:"))
    }

    // --- 2. GetServersByGroupUseCase ---
    @Test
    fun `получение серверов по группе возвращает список серверов из репозитория`() = runTest {
        val repo = mockk<ServerRepository>()
        val expectedServers = listOf(
            Server(id = "s1", Name = "Web-1", Owner = "u1", OC_type = "Linux", Token = "t1"),
            Server(id = "s2", Name = "Web-2", Owner = "u1", OC_type = "Linux", Token = "t2")
        )
        coEvery { repo.getServersByGroup("grp-prod") } returns DomainResult.Success(expectedServers)

        val useCase = GetServersByGroupUseCase(repo)
        val result = useCase("grp-prod")

        assertEquals(DomainResult.Success(expectedServers), result)
        coVerify(exactly = 1) { repo.getServersByGroup("grp-prod") }
    }

    @Test
    fun `получение серверов по группе пробрасывает ошибку сети из репозитория`() = runTest {
        val repo = mockk<ServerRepository>()
        coEvery { repo.getServersByGroup("grp-prod") } returns DomainResult.Error(DomainError.NetworkUnavailable)

        val useCase = GetServersByGroupUseCase(repo)
        val result = useCase("grp-prod")

        assertEquals(DomainResult.Error(DomainError.NetworkUnavailable), result)
    }

    // --- 3. RegisterNewServerUseCase ---
    @Test
    fun `регистрация сервера возвращает ошибку валидации при пустом имени или типе ОС`() = runTest {
        val repo = mockk<ServerRepository>()
        val useCase = RegisterNewServerUseCase(repo)

        val blankNameRes = useCase(name = "  ", ip = "10.0.0.1", os = "Ubuntu", osType = "Linux")
        val blankOsRes = useCase(name = "Node-1", ip = "10.0.0.1", os = "Ubuntu", osType = "")

        assertTrue((blankNameRes as DomainResult.Error).error is DomainError.ValidationError)
        assertTrue((blankOsRes as DomainResult.Error).error is DomainError.ValidationError)
    }

    // --- 4. ConfigureAlertThresholdsUseCase ---
    @Test
    fun `настройка порогов успешно сохраняет граничные значения 1, 100 и 15`() = runTest {
        val repo = mockk<ServerRepository>()
        val boundaryParams = ServerParameters(
            id = "s1",
            CPU_threshold = 1,
            RAM_threshold = 100,
            disk_threshold = 50,
            heartbeat_timeout = 15,
            maintenance_mode = true
        )
        coEvery { repo.updateServerParameters(boundaryParams) } returns DomainResult.Success(Unit)

        val useCase = ConfigureAlertThresholdsUseCase(repo)
        val result = useCase(boundaryParams)

        assertEquals(DomainResult.Success(Unit), result)
        coVerify(exactly = 1) { repo.updateServerParameters(boundaryParams) }
    }
}