package com.example.servmanager.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.example.servmanager.data.local.entities.ProfileEntity
import com.example.servmanager.data.local.entities.UserServerEntity

@Dao
interface ProfileDao {

    @Query("SELECT * FROM profiles LIMIT 1")
    suspend fun getCurrentProfile(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity)

    @Query("UPDATE profiles SET enable_push = :enabled WHERE id = :userId")
    suspend fun updatePushSettings(userId: String, enabled: Boolean)

    @Query("DELETE FROM profiles")
    suspend fun clearProfiles()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserServers(links: List<UserServerEntity>)
}