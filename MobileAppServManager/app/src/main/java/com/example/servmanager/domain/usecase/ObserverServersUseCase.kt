package com.example.servmanager.domain.usecase

import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.repository.ServerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveServersUseCase @Inject constructor(
    private val serverRepository: ServerRepository
) {
    operator fun invoke(): Flow<List<Server>> {
        return serverRepository.observeServers()
    }
}