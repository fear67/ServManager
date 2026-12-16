package com.example.servmanager.data.local.di

import com.example.servmanager.domain.repository.SessionStorage
import com.example.servmanager.data.repository.AuthRepositoryImpl
import com.example.servmanager.data.repository.CommandRepositoryImpl
import com.example.servmanager.data.repository.ServerRepositoryImpl
import com.example.servmanager.data.repository.SessionStorageImpl
import com.example.servmanager.data.repository.TelemetryRepositoryImpl
import com.example.servmanager.domain.hardware.BiometricAuthenticator
import com.example.servmanager.domain.hardware.BiometricAuthenticatorImpl
import com.example.servmanager.domain.repository.AuthRepository
import com.example.servmanager.domain.repository.CommandRepository
import com.example.servmanager.domain.repository.ServerRepository
import com.example.servmanager.domain.repository.TelemetryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSessionStorage(impl: SessionStorageImpl): SessionStorage

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindServerRepository(impl: ServerRepositoryImpl): ServerRepository

    @Binds
    @Singleton
    abstract fun bindCommandRepository(impl: CommandRepositoryImpl): CommandRepository

    @Binds
    @Singleton
    abstract fun bindTelemetryRepository(impl: TelemetryRepositoryImpl): TelemetryRepository

    @Binds
    @Singleton
    abstract fun bindBiometricAuthenticator(impl: BiometricAuthenticatorImpl): BiometricAuthenticator
}
