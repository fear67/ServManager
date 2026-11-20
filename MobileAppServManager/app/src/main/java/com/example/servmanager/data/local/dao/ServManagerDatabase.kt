package com.example.servmanager.data.local.dao

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.servmanager.data.local.entities.CommandQueueEntity
import com.example.servmanager.data.local.entities.GroupServerLinkEntity
import com.example.servmanager.data.local.entities.ProfileEntity
import com.example.servmanager.data.local.entities.ServerEntity
import com.example.servmanager.data.local.entities.ServerEventEntity
import com.example.servmanager.data.local.entities.ServerGroupEntity
import com.example.servmanager.data.local.entities.ServerLogEntity
import com.example.servmanager.data.local.entities.ServerParametersEntity
import com.example.servmanager.data.local.entities.UserServerEntity

@Database(
    entities = [
        ProfileEntity::class,
        UserServerEntity::class,
        ServerEntity::class,
        ServerParametersEntity::class,
        ServerGroupEntity::class,
        GroupServerLinkEntity::class,
        CommandQueueEntity::class,
        ServerLogEntity::class,
        ServerEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun serverDao(): ServerDao
    abstract fun groupDao(): GroupDao
    abstract fun commandDao(): CommandDao
    abstract fun telemetryDao(): TelemetryDao
}