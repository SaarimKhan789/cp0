package com.example.vautly.data

import android.content.Context
import android.util.Log
import com.example.vautly.util.EncryptionManager
import com.example.vautly.util.JsonConverter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.crypto.SecretKey

class UnifiedVaultRepository(
    private val vaultEntryDao: VaultEntryDao,
    private val userDao: UserDao,
    private val context: Context,
    private val database: AppDatabase
) {
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    /**
     * Triggers a persistent backup in the background.
     * This is called after every create/update/delete operation.
     */
    private fun triggerPersistentBackup() {
        repositoryScope.launch {
            try {
                PersistentBackupManager.createOrUpdateBackup(context, database)
            } catch (e: Exception) {
                Log.e("UnifiedVaultRepository", "Failed to update persistent backup", e)
            }
        }
    }
    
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
     * Add a password entry
     */
    suspend fun addPasswordEntry(
        userId: Long,
        title: String,
        data: PasswordData,
        category: String?,
        notes: String?,
        encryptionKey: SecretKey
    ): Result<Long> = withContext(Dispatchers.IO) {
        try {
            if (title.isBlank()) {
                return@withContext Result.failure(Exception("Title cannot be empty"))
            }
            
            val jsonData = JsonConverter.passwordDataToJson(data)
            val encryptedData = EncryptionManager.encrypt(jsonData, encryptionKey)
            
            val entry = VaultEntry(
                userId = userId,
                type = EntryType.PASSWORD,
                title = title,
                encryptedData = encryptedData,
                category = category,
                notes = notes
            )
            
            val entryId = vaultEntryDao.insertEntry(entry)
            
            // Trigger persistent backup
            triggerPersistentBackup()
            
            Result.success(entryId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Add a credit card entry
     */
    suspend fun addCreditCardEntry(
        userId: Long,
        title: String,
        data: CreditCardData,
        category: String?,
        notes: String?,
        encryptionKey: SecretKey
    ): Result<Long> = withContext(Dispatchers.IO) {
        try {
            if (title.isBlank()) {
                return@withContext Result.failure(Exception("Title cannot be empty"))
            }
            
            val jsonData = JsonConverter.creditCardDataToJson(data)
            val encryptedData = EncryptionManager.encrypt(jsonData, encryptionKey)
            
            val entry = VaultEntry(
                userId = userId,
                type = EntryType.CREDIT_CARD,
                title = title,
                encryptedData = encryptedData,
                category = category,
                notes = notes
            )
            
            val entryId = vaultEntryDao.insertEntry(entry)
            
            // Trigger persistent backup
            triggerPersistentBackup()
            
            Result.success(entryId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Add an ID document entry
     */
    suspend fun addIdDocumentEntry(
        userId: Long,
        title: String,
        data: IdDocumentData,
        category: String?,
        notes: String?,
        encryptionKey: SecretKey
    ): Result<Long> = withContext(Dispatchers.IO) {
        try {
            if (title.isBlank()) {
                return@withContext Result.failure(Exception("Title cannot be empty"))
            }
            
            val jsonData = JsonConverter.idDocumentDataToJson(data)
            val encryptedData = EncryptionManager.encrypt(jsonData, encryptionKey)
            
            val entry = VaultEntry(
                userId = userId,
                type = EntryType.ID_DOCUMENT,
                title = title,
                encryptedData = encryptedData,
                category = category,
                notes = notes
            )
            
            val entryId = vaultEntryDao.insertEntry(entry)
            
            // Trigger persistent backup
            triggerPersistentBackup()
            
            Result.success(entryId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update an entry
     */
    suspend fun updateEntry(
        entryId: Long,
        title: String,
        encryptedDataJson: String,
        category: String?,
        notes: String?,
        encryptionKey: SecretKey
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val existingEntry = vaultEntryDao.getEntryById(entryId)
                ?: return@withContext Result.failure(Exception("Entry not found"))
            
            val encryptedData = EncryptionManager.encrypt(encryptedDataJson, encryptionKey)
            
            val updatedEntry = existingEntry.copy(
                title = title,
                encryptedData = encryptedData,
                category = category,
                notes = notes,
                updatedAt = System.currentTimeMillis()
            )
            
            vaultEntryDao.updateEntry(updatedEntry)
            
            // Trigger persistent backup
            triggerPersistentBackup()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Delete an entry
     */
    suspend fun deleteEntry(entryId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val entry = vaultEntryDao.getEntryById(entryId)
                ?: return@withContext Result.failure(Exception("Entry not found"))
            
            vaultEntryDao.deleteEntry(entry)
            
            // Trigger persistent backup
            triggerPersistentBackup()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Toggle favorite status
     */
    suspend fun toggleFavorite(entryId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val entry = vaultEntryDao.getEntryById(entryId)
                ?: return@withContext Result.failure(Exception("Entry not found"))
            
            val updatedEntry = entry.copy(
                isFavorite = !entry.isFavorite,
                updatedAt = System.currentTimeMillis()
            )
            
            vaultEntryDao.updateEntry(updatedEntry)
            
            // Trigger persistent backup
            triggerPersistentBackup()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update password entry
     */
    suspend fun updatePasswordEntry(
        entryId: Long,
        userId: Long,
        title: String,
        data: PasswordData,
        category: String?,
        notes: String?,
        encryptionKey: SecretKey
    ): Result<Unit> {
        val jsonData = JsonConverter.passwordDataToJson(data)
        return updateEntry(entryId, title, jsonData, category, notes, encryptionKey)
    }
    
    /**
     * Update credit card entry
     */
    suspend fun updateCreditCardEntry(
        entryId: Long,
        userId: Long,
        title: String,
        data: CreditCardData,
        category: String?,
        notes: String?,
        encryptionKey: SecretKey
    ): Result<Unit> {
        val jsonData = JsonConverter.creditCardDataToJson(data)
        return updateEntry(entryId, title, jsonData, category, notes, encryptionKey)
    }
    
    /**
     * Update ID document entry
     */
    suspend fun updateIdDocumentEntry(
        entryId: Long,
        userId: Long,
        title: String,
        data: IdDocumentData,
        category: String?,
        notes: String?,
        encryptionKey: SecretKey
    ): Result<Unit> {
        val jsonData = JsonConverter.idDocumentDataToJson(data)
        return updateEntry(entryId, title, jsonData, category, notes, encryptionKey)
    }
    
    /**
     * Get all entries for user (decrypted)
     */
    fun getAllEntries(userId: Long, encryptionKey: SecretKey): Flow<List<DecryptedVaultEntry>> {
        return vaultEntryDao.getAllEntriesForUser(userId).map { entries ->
            entries.mapNotNull { entry -> decryptEntry(entry, encryptionKey) }
        }
    }
    
    /**
     * Get entries by type
     */
    fun getEntriesByType(userId: Long, type: EntryType, encryptionKey: SecretKey): Flow<List<DecryptedVaultEntry>> {
        return vaultEntryDao.getEntriesByType(userId, type).map { entries ->
            entries.mapNotNull { entry -> decryptEntry(entry, encryptionKey) }
        }
    }
    
    /**
     * Get single entry by ID (decrypted)
     */
    suspend fun getEntryById(entryId: Long, encryptionKey: SecretKey): Result<DecryptedVaultEntry> = withContext(Dispatchers.IO) {
        try {
            val entry = vaultEntryDao.getEntryById(entryId)
                ?: return@withContext Result.failure(Exception("Entry not found"))
            
            val decrypted = decryptEntry(entry, encryptionKey)
                ?: return@withContext Result.failure(Exception("Failed to decrypt entry"))
            
            Result.success(decrypted)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get entry counts
     */
    suspend fun getEntryCounts(userId: Long): EntryStats = withContext(Dispatchers.IO) {
        EntryStats(
            total = vaultEntryDao.getEntryCountForUser(userId),
            passwords = vaultEntryDao.getEntryCountByType(userId, EntryType.PASSWORD),
            creditCards = vaultEntryDao.getEntryCountByType(userId, EntryType.CREDIT_CARD),
            ids = vaultEntryDao.getEntryCountByType(userId, EntryType.ID_DOCUMENT)
        )
    }
    
    /**
     * Decrypt a vault entry based on its type
     */
    private fun decryptEntry(entry: VaultEntry, encryptionKey: SecretKey): DecryptedVaultEntry? {
        return try {
            val decryptedJson = EncryptionManager.decrypt(entry.encryptedData, encryptionKey)
            
            when (entry.type) {
                EntryType.PASSWORD -> {
                    val data = JsonConverter.jsonToPasswordData(decryptedJson)
                    DecryptedVaultEntry.Password(
                        id = entry.id,
                        userId = entry.userId,
                        title = entry.title,
                        category = entry.category,
                        notes = entry.notes,
                        isFavorite = entry.isFavorite,
                        createdAt = entry.createdAt,
                        updatedAt = entry.updatedAt,
                        data = data
                    )
                }
                
                EntryType.CREDIT_CARD -> {
                    val data = JsonConverter.jsonToCreditCardData(decryptedJson)
                    DecryptedVaultEntry.CreditCard(
                        id = entry.id,
                        userId = entry.userId,
                        title = entry.title,
                        category = entry.category,
                        notes = entry.notes,
                        isFavorite = entry.isFavorite,
                        createdAt = entry.createdAt,
                        updatedAt = entry.updatedAt,
                        data = data
                    )
                }
                
                EntryType.ID_DOCUMENT -> {
                    val data = JsonConverter.jsonToIdDocumentData(decryptedJson)
                    DecryptedVaultEntry.IdDocument(
                        id = entry.id,
                        userId = entry.userId,
                        title = entry.title,
                        category = entry.category,
                        notes = entry.notes,
                        isFavorite = entry.isFavorite,
                        createdAt = entry.createdAt,
                        updatedAt = entry.updatedAt,
                        data = data
                    )
                }
            }
        } catch (e: Exception) {
            null
        }
    }
}

data class EntryStats(
    val total: Int,
    val passwords: Int,
    val creditCards: Int,
    val ids: Int
)
