package com.example.servmanager.domain.usecase

import com.example.servmanager.domain.models.Server
import com.example.servmanager.domain.repository.ServerRepository
import javax.inject.Inject

class GetServerInServerGroup @Inject constructor(
    private val rep: ServerRepository
){

}