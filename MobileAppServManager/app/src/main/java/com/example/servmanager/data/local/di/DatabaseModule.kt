package com.example.servmanager.data.local.di

import android.content.Context
import androidx.room3.Room
import com.example.servmanager.data.local.dao.AppDatabase
import com.example.servmanager.data.local.dao.CommandDao
import com.example.servmanager.data.local.dao.GroupDao
import com.example.servmanager.data.local.dao.ProfileDao
import com.example.servmanager.data.local.dao.ServerDao
import com.example.servmanager.data.local.dao.TelemetryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "servmanager.db"
        ).build()
    }

    @Provides
    fun provideProfileDao(db: AppDatabase): ProfileDao = db.profileDao()

    @Provides
    fun provideServerDao(db: AppDatabase): ServerDao = db.serverDao()

    @Provides
    fun provideGroupDao(db: AppDatabase): GroupDao = db.groupDao()

    @Provides
    fun provideCommandDao(db: AppDatabase): CommandDao = db.commandDao()

    @Provides
    fun provideTelemetryDao(db: AppDatabase): TelemetryDao = db.telemetryDao()
}
