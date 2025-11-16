package com.example.vautly.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PasswordEntryDao {
    @Insert
    suspend fun insertPasswordEntry(entry: PasswordEntry): Long
    
    @Update
    suspend fun updatePasswordEntry(entry: PasswordEntry)
    
    @Delete
    suspend fun deletePasswordEntry(entry: PasswordEntry)
    
    @Query("SELECT * FROM password_entries WHERE userId = :userId ORDER BY updatedAt DESC")
    fun getPasswordEntriesForUser(userId: Long): Flow<List<PasswordEntry>>
    
    @Query("SELECT * FROM password_entries WHERE id = :entryId LIMIT 1")
    suspend fun getPasswordEntryById(entryId: Long): PasswordEntry?
    
    @Query("SELECT * FROM password_entries WHERE userId = :userId AND title LIKE '%' || :searchQuery || '%' ORDER BY updatedAt DESC")
    fun searchPasswordEntries(userId: Long, searchQuery: String): Flow<List<PasswordEntry>>
    
    @Query("DELETE FROM password_entries WHERE userId = :userId")
    suspend fun deleteAllEntriesForUser(userId: Long)
    
    @Query("SELECT COUNT(*) FROM password_entries WHERE userId = :userId")
    suspend fun getEntryCountForUser(userId: Long): Int
}
