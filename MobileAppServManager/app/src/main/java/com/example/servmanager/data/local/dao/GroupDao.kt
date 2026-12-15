package com.example.servmanager.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Upsert // FIX
import com.example.servmanager.data.local.entities.GroupServerLinkEntity
import com.example.servmanager.data.local.entities.ServerEntity
import com.example.servmanager.data.local.entities.ServerGroupEntity

@Dao
interface GroupDao {

    @Query("SELECT * FROM server_groups ORDER BY name ASC")
    suspend fun getGroups(): List<ServerGroupEntity>

    @Upsert
    suspend fun insertGroups(groups: List<ServerGroupEntity>)

    @Upsert
    suspend fun insertGroup(group: ServerGroupEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupLinks(links: List<GroupServerLinkEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupLink(link: GroupServerLinkEntity)

    @Query("""
        SELECT servers.* FROM servers
        INNER JOIN group_server_links ON servers.id = group_server_links.server
        WHERE group_server_links.`group` = :groupId
        ORDER BY servers.name ASC
    """)
    suspend fun getServersByGroup(groupId: String): List<ServerEntity>

    @Query("DELETE FROM server_groups WHERE id = :groupId")
    suspend fun deleteGroupById(groupId: String)

    @Query("DELETE FROM group_server_links WHERE `group` = :groupId")
    suspend fun deleteLinksByGroup(groupId: String)
}