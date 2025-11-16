package com.example.vautly.data

import com.example.vautly.util.EncryptionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.crypto.SecretKey

class VaultRepository(
    private val passwordEntryDao: PasswordEntryDao,
    private val userDao: UserDao
) {
    
    /**
     * Generate encryption key for the user from their password
     */
    suspend fun getEncryptionKey(userId: Long, masterPassword: String): Result<SecretKey> = withContext(Dispatchers.IO) {
        try {
            val user = userDao.getUserById(userId)
                ?: return@withContext Result.failure(Exception("User not found"))
            
            val salt = EncryptionManager.decodeFromBase64(user.encryptionSalt)
            val key = EncryptionManager.generateKey(masterPassword, salt)
            
            Result.success(key)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Add a new password entry (encrypted)
     */
    suspend fun addPasswordEntry(
        userId: Long,
        title: String,
        username: String,
        password: String,
        website: String?,
        notes: String?,
        encryptionKey: SecretKey
    ): Result<Long> = withContext(Dispatchers.IO) {
        try {
            // Validate input
            if (title.isBlank()) {
                return@withContext Result.failure(Exception("Title cannot be empty"))
            }
            if (username.isBlank()) {
                return@withContext Result.failure(Exception("Username cannot be empty"))
            }
            if (password.isBlank()) {
                return@withContext Result.failure(Exception("Password cannot be empty"))
            }
            
            // Encrypt password
            val encryptedPassword = EncryptionManager.encrypt(password, encryptionKey)
            
            // Create entry
            val entry = PasswordEntry(
                userId = userId,
                title = title,
                username = username,
                encryptedPassword = encryptedPassword,
                website = website,
                notes = notes
            )
            
            val entryId = passwordEntryDao.insertPasswordEntry(entry)
            Result.success(entryId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update an existing password entry
     */
    suspend fun updatePasswordEntry(
        entryId: Long,
        title: String,
        username: String,
        password: String,
        website: String?,
        notes: String?,
        encryptionKey: SecretKey
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val existingEntry = passwordEntryDao.getPasswordEntryById(entryId)
                ?: return@withContext Result.failure(Exception("Entry not found"))
            
            // Encrypt new password
            val encryptedPassword = EncryptionManager.encrypt(password, encryptionKey)
            
            // Update entry
            val updatedEntry = existingEntry.copy(
                title = title,
                username = username,
                encryptedPassword = encryptedPassword,
                website = website,
                notes = notes,
                updatedAt = System.currentTimeMillis()
            )
            
            passwordEntryDao.updatePasswordEntry(updatedEntry)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Delete a password entry
     */
    suspend fun deletePasswordEntry(entryId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val entry = passwordEntryDao.getPasswordEntryById(entryId)
                ?: return@withContext Result.failure(Exception("Entry not found"))
            
            passwordEntryDao.deletePasswordEntry(entry)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get all password entries for a user (decrypted)
     */
    fun getPasswordEntries(userId: Long, encryptionKey: SecretKey): Flow<List<DecryptedPasswordEntry>> {
        return passwordEntryDao.getPasswordEntriesForUser(userId).map { entries ->
            entries.map { entry ->
                try {
                    val decryptedPassword = EncryptionManager.decrypt(entry.encryptedPassword, encryptionKey)
                    DecryptedPasswordEntry(
                        id = entry.id,
                        userId = entry.userId,
                        title = entry.title,
                        username = entry.username,
                        password = decryptedPassword,
                        website = entry.website,
                        notes = entry.notes,
                        createdAt = entry.createdAt,
                        updatedAt = entry.updatedAt
                    )
                } catch (e: Exception) {
                    // If decryption fails, return with error indicator
                    DecryptedPasswordEntry(
                        id = entry.id,
                        userId = entry.userId,
                        title = entry.title,
                        username = entry.username,
                        password = "[Decryption Error]",
                        website = entry.website,
                        notes = entry.notes,
                        createdAt = entry.createdAt,
                        updatedAt = entry.updatedAt
                    )
                }
            }
        }
    }
    
    /**
     * Get a single password entry by ID (decrypted)
     */
    suspend fun getPasswordEntryById(entryId: Long, encryptionKey: SecretKey): Result<DecryptedPasswordEntry> = withContext(Dispatchers.IO) {
        try {
            val entry = passwordEntryDao.getPasswordEntryById(entryId)
                ?: return@withContext Result.failure(Exception("Entry not found"))
            
            val decryptedPassword = EncryptionManager.decrypt(entry.encryptedPassword, encryptionKey)
            
            val decryptedEntry = DecryptedPasswordEntry(
                id = entry.id,
                userId = entry.userId,
                title = entry.title,
                username = entry.username,
                password = decryptedPassword,
                website = entry.website,
                notes = entry.notes,
                createdAt = entry.createdAt,
                updatedAt = entry.updatedAt
            )
            
            Result.success(decryptedEntry)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get entry count for user
     */
    suspend fun getEntryCount(userId: Long): Int = withContext(Dispatchers.IO) {
        passwordEntryDao.getEntryCountForUser(userId)
    }
}
