package com.example.servmanager.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.example.servmanager.data.local.entities.ServerEventEntity
import com.example.servmanager.data.local.entities.ServerLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TelemetryDao {

    //Логи телеметрии
    @Query("SELECT * FROM server_logs WHERE server = :serverId ORDER BY datetime DESC LIMIT 1")
    fun observeLatestTelemetry(serverId: String): Flow<ServerLogEntity?>

    @Query("SELECT * FROM server_logs WHERE server = :serverId ORDER BY datetime DESC LIMIT :limit")
    suspend fun getTelemetryHistory(serverId: String, limit: Int = 100): List<ServerLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<ServerLogEntity>)

    //События и сбои
    @Query("SELECT * FROM server_events WHERE server = :serverId ORDER BY datetime_start DESC")
    suspend fun getServerEvents(serverId: String): List<ServerEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<ServerEventEntity>)

    @Query("DELETE FROM server_events WHERE server = :serverId AND id NOT IN (:activeIds)")
    suspend fun deleteEventsNotIn(serverId: String, activeIds: List<String>)

    @Query("DELETE FROM server_events WHERE server = :serverId")
    suspend fun clearEventsForServer(serverId: String)
}