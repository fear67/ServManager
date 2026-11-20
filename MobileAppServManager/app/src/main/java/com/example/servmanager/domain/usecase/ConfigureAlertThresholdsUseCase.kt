package com.example.servmanager.domain.usecase

import com.example.servmanager.domain.models.DomainError
import com.example.servmanager.domain.models.DomainResult
import com.example.servmanager.domain.models.ServerParameters
import com.example.servmanager.domain.repository.ServerRepository
import javax.inject.Inject

class ConfigureAlertThresholdsUseCase @Inject constructor(
    private val serverRepository: ServerRepository
) {
    suspend operator fun invoke(parameters: ServerParameters): DomainResult<Unit> {
        val validPercentRange = 1..100

        if (parameters.CPU_threshold !in validPercentRange ||
            parameters.RAM_threshold !in validPercentRange ||
            parameters.disk_threshold !in validPercentRange
        ) {
            return DomainResult.Error(
                DomainError.ValidationError("Пороги нагрузки должны быть от 1% до 100%")
            )
        }

        if (parameters.heartbeat_timeout < 15) {
            return DomainResult.Error(
                DomainError.ValidationError("Таймаут проверки связи не может быть меньше 15 секунд")
            )
        }

        return try {
            serverRepository.updateServerParameters(parameters)
            DomainResult.Success(Unit)
        } catch (e: Exception) {
            DomainResult.Error(DomainError.UnknownError(e.message))
        }
    }
}