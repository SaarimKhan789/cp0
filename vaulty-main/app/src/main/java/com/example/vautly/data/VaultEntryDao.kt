package com.example.vautly.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultEntryDao {
    @Insert
    suspend fun insertEntry(entry: VaultEntry): Long
    
    @Update
    suspend fun updateEntry(entry: VaultEntry)
    
    @Delete
    suspend fun deleteEntry(entry: VaultEntry)
    
    @Query("SELECT * FROM vault_entries WHERE userId = :userId ORDER BY updatedAt DESC")
    fun getAllEntriesForUser(userId: Long): Flow<List<VaultEntry>>
    
    @Query("SELECT * FROM vault_entries WHERE userId = :userId ORDER BY updatedAt DESC")
    suspend fun getAllEntriesForUserOnce(userId: Long): List<VaultEntry>
    
    @Query("SELECT * FROM vault_entries WHERE userId = :userId AND type = :type ORDER BY updatedAt DESC")
    fun getEntriesByType(userId: Long, type: EntryType): Flow<List<VaultEntry>>
    
    @Query("SELECT * FROM vault_entries WHERE id = :entryId LIMIT 1")
    suspend fun getEntryById(entryId: Long): VaultEntry?
    
    @Query("SELECT * FROM vault_entries WHERE userId = :userId AND isFavorite = 1 ORDER BY updatedAt DESC")
    fun getFavoriteEntries(userId: Long): Flow<List<VaultEntry>>
    
    @Query("SELECT * FROM vault_entries WHERE userId = :userId AND title LIKE '%' || :searchQuery || '%' ORDER BY updatedAt DESC")
    fun searchEntries(userId: Long, searchQuery: String): Flow<List<VaultEntry>>
    
    @Query("DELETE FROM vault_entries WHERE userId = :userId")
    suspend fun deleteAllEntriesForUser(userId: Long)
    
    @Query("SELECT COUNT(*) FROM vault_entries WHERE userId = :userId")
    suspend fun getEntryCountForUser(userId: Long): Int
    
    @Query("SELECT COUNT(*) FROM vault_entries WHERE userId = :userId AND type = :type")
    suspend fun getEntryCountByType(userId: Long, type: EntryType): Int
}
