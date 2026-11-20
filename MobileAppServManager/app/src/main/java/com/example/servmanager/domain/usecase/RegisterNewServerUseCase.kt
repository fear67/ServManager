package com.example.servmanager.domain.usecase

import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.repository.ServerRepository
import jakarta.inject.Inject

class RegisterNewServerUseCase@Inject constructor(
    private val serverRepository: ServerRepository
) {
    private val ipv4Regex = Regex(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    )

    suspend operator fun invoke(
        name: String,
        ip: String,
        os: String,
        osType: String
    ): DomainResult<Server> {
        val cleanName = name.trim()
        val cleanIp = ip.trim()
        val cleanOs = os.trim()
        val cleanOsType = osType.trim()

        if (cleanName.isEmpty()) {
            return DomainResult.Error(DomainError.ValidationError("Укажите название сервера"))
        }
        if (cleanIp.isEmpty() || !ipv4Regex.matches(cleanIp)) {
            return DomainResult.Error(DomainError.ValidationError("Некорректный IPv4-адрес"))
        }
        if (cleanOsType.isEmpty()) {
            return DomainResult.Error(DomainError.ValidationError("Выберите тип ОС (Linux/Windows)"))
        }

        return try {
            val createdServer = serverRepository.registerServer(
                name = cleanName,
                ip = cleanIp,
                os = cleanOs,
                osType = cleanOsType
            )
            DomainResult.Success(createdServer)
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }
}