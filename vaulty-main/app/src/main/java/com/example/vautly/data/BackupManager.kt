package com.example.vautly.data

import android.content.Context
import android.util.Log
import com.example.vautly.util.EncryptionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import javax.crypto.SecretKey

/**
 * Manages local encrypted backups for vault data.
 * Backups are stored as encrypted JSON files in the app's external files directory.
 */
class BackupManager(
    private val context: Context,
    private val vaultEntryDao: VaultEntryDao,
    private val userId: Long,
    private val secretKey: SecretKey
) {
    companion object {
        private const val TAG = "BackupManager"
        private const val BACKUP_DIRECTORY = "backups"
        private const val BACKUP_FILE_PREFIX = "vautly_backup"
        private const val BACKUP_FILE_EXTENSION = ".enc"
        private const val METADATA_FILE_NAME = "backup_metadata.json"
        
        // Backup file version for future compatibility
        private const val BACKUP_VERSION = 1
    }

    /**
     * Creates an encrypted backup of all vault entries
     * @return Pair<Boolean, String> - Success status and message/file path
     */
    suspend fun createLocalBackup(): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        try {
            // Ensure backup directory exists
            val backupDir = getBackupDirectory()
            if (!backupDir.exists()) {
                backupDir.mkdirs()
            }

            // Get all vault entries for the user
            val passwordEntries = vaultEntryDao.getAllEntriesForUserOnce(userId)
            
            if (passwordEntries.isEmpty()) {
                return@withContext Pair(false, "No data to backup")
            }

            // Create JSON structure
            val backupData = JSONObject().apply {
                put("version", BACKUP_VERSION)
                put("timestamp", System.currentTimeMillis())
                put("userId", userId)
                put("entryCount", passwordEntries.size)
                
                val entriesArray = JSONArray()
                passwordEntries.forEach { entry ->
                    entriesArray.put(JSONObject().apply {
                        put("id", entry.id)
                        put("userId", entry.userId)
                        put("title", entry.title)
                        put("type", entry.type.name)
                        put("encryptedData", entry.encryptedData)
                        put("category", entry.category ?: "")
                        put("notes", entry.notes ?: "")
                        put("isFavorite", entry.isFavorite)
                        put("createdAt", entry.createdAt)
                        put("updatedAt", entry.updatedAt)
                    })
                }
                put("entries", entriesArray)
            }

            // Convert to string and encrypt
            val jsonString = backupData.toString()
            val encryptedData = EncryptionManager.encrypt(jsonString, secretKey)

            // Create backup file with timestamp
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(Date())
            val backupFile = File(backupDir, "${BACKUP_FILE_PREFIX}_${timestamp}${BACKUP_FILE_EXTENSION}")

            // Write encrypted data to file
            backupFile.writeBytes(encryptedData.toByteArray())

            // Update metadata
            updateBackupMetadata(backupFile.name, passwordEntries.size, backupFile.length())

            // Clean up old backups (keep only last 5)
            cleanupOldBackups(backupDir, maxBackups = 5)

            Log.d(TAG, "Backup created successfully: ${backupFile.absolutePath}")
            Pair(true, backupFile.absolutePath)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating backup", e)
            Pair(false, "Backup failed: ${e.message}")
        }
    }

    /**
     * Restores vault data from a local encrypted backup
     * @param backupFilePath Path to the backup file (null = use latest)
     * @return Pair<Boolean, String> - Success status and message
     */
    suspend fun restoreFromLocalBackup(backupFilePath: String? = null): Pair<Boolean, String> = 
        withContext(Dispatchers.IO) {
        try {
            val backupFile = if (backupFilePath != null) {
                File(backupFilePath)
            } else {
                // Get the latest backup file
                getLatestBackupFile() ?: return@withContext Pair(false, "No backup found")
            }

            if (!backupFile.exists()) {
                return@withContext Pair(false, "Backup file not found")
            }

            // Read and decrypt the backup file
            val encryptedData = String(backupFile.readBytes())
            val decryptedJson = EncryptionManager.decrypt(encryptedData, secretKey)

            // Parse JSON
            val backupData = JSONObject(decryptedJson)
            val version = backupData.getInt("version")
            
            if (version != BACKUP_VERSION) {
                return@withContext Pair(false, "Incompatible backup version")
            }

            val entriesArray = backupData.getJSONArray("entries")
            val entriesToRestore = mutableListOf<VaultEntry>()

            // Parse all entries
            for (i in 0 until entriesArray.length()) {
                val entryJson = entriesArray.getJSONObject(i)
                entriesToRestore.add(VaultEntry(
                    id = 0, // Let Room auto-generate new IDs
                    userId = userId,
                    title = entryJson.getString("title"),
                    type = EntryType.valueOf(entryJson.getString("type")),
                    encryptedData = entryJson.getString("encryptedData"),
                    category = entryJson.optString("category", null),
                    notes = entryJson.optString("notes", null),
                    isFavorite = entryJson.optBoolean("isFavorite", false),
                    createdAt = entryJson.getLong("createdAt"),
                    updatedAt = entryJson.getLong("updatedAt")
                ))
            }

            // Clear existing data and insert restored entries
            vaultEntryDao.deleteAllEntriesForUser(userId)
            entriesToRestore.forEach { entry ->
                vaultEntryDao.insertEntry(entry)
            }

            Log.d(TAG, "Restored ${entriesToRestore.size} entries from backup")
            Pair(true, "Restored ${entriesToRestore.size} entries successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error restoring backup", e)
            Pair(false, "Restore failed: ${e.message}")
        }
    }

    /**
     * Gets a list of all available backup files
     */
    fun getAvailableBackups(): List<BackupInfo> {
        val backupDir = getBackupDirectory()
        if (!backupDir.exists()) {
            return emptyList()
        }

        return backupDir.listFiles { file ->
            file.name.startsWith(BACKUP_FILE_PREFIX) && file.name.endsWith(BACKUP_FILE_EXTENSION)
        }?.map { file ->
            BackupInfo(
                fileName = file.name,
                filePath = file.absolutePath,
                fileSize = file.length(),
                lastModified = file.lastModified()
            )
        }?.sortedByDescending { it.lastModified } ?: emptyList()
    }

    /**
     * Gets the latest backup file
     */
    private fun getLatestBackupFile(): File? {
        return getAvailableBackups().firstOrNull()?.let { File(it.filePath) }
    }

    /**
     * Gets backup metadata
     */
    fun getBackupMetadata(): BackupMetadata? {
        return try {
            val metadataFile = File(getBackupDirectory(), METADATA_FILE_NAME)
            if (metadataFile.exists()) {
                val json = JSONObject(metadataFile.readText())
                BackupMetadata(
                    lastBackupFileName = json.getString("lastBackupFileName"),
                    lastBackupTimestamp = json.getLong("lastBackupTimestamp"),
                    entryCount = json.getInt("entryCount"),
                    fileSize = json.getLong("fileSize")
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading backup metadata", e)
            null
        }
    }

    /**
     * Deletes a specific backup file
     */
    fun deleteBackup(filePath: String): Boolean {
        return try {
            val file = File(filePath)
            if (file.exists()) {
                file.delete()
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting backup", e)
            false
        }
    }

    /**
     * Deletes all backup files
     */
    fun deleteAllBackups(): Boolean {
        return try {
            val backupDir = getBackupDirectory()
            if (backupDir.exists()) {
                backupDir.listFiles()?.forEach { it.delete() }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting all backups", e)
            false
        }
    }

    /**
     * Gets the backup directory
     */
    private fun getBackupDirectory(): File {
        return File(context.getExternalFilesDir(null), BACKUP_DIRECTORY)
    }

    /**
     * Updates backup metadata file
     */
    private fun updateBackupMetadata(fileName: String, entryCount: Int, fileSize: Long) {
        try {
            val metadataFile = File(getBackupDirectory(), METADATA_FILE_NAME)
            val metadata = JSONObject().apply {
                put("lastBackupFileName", fileName)
                put("lastBackupTimestamp", System.currentTimeMillis())
                put("entryCount", entryCount)
                put("fileSize", fileSize)
            }
            metadataFile.writeText(metadata.toString())
        } catch (e: Exception) {
            Log.e(TAG, "Error updating backup metadata", e)
        }
    }

    /**
     * Cleans up old backup files, keeping only the specified number
     */
    private fun cleanupOldBackups(backupDir: File, maxBackups: Int) {
        try {
            val backupFiles = backupDir.listFiles { file ->
                file.name.startsWith(BACKUP_FILE_PREFIX) && file.name.endsWith(BACKUP_FILE_EXTENSION)
            }?.sortedByDescending { it.lastModified() } ?: return

            if (backupFiles.size > maxBackups) {
                backupFiles.drop(maxBackups).forEach { file ->
                    file.delete()
                    Log.d(TAG, "Deleted old backup: ${file.name}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error cleaning up old backups", e)
        }
    }

    /**
     * Data class for backup information
     */
    data class BackupInfo(
        val fileName: String,
        val filePath: String,
        val fileSize: Long,
        val lastModified: Long
    )

    /**
     * Data class for backup metadata
     */
    data class BackupMetadata(
        val lastBackupFileName: String,
        val lastBackupTimestamp: Long,
        val entryCount: Int,
        val fileSize: Long
    )
}
