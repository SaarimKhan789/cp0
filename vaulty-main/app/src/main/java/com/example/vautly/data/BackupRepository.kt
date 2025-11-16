package com.example.vautly.data

import android.content.Context
import com.example.vautly.util.BackupHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.crypto.SecretKey

/**
 * Repository for backup operations.
 * Manages local encrypted backups for vault data.
 */
class BackupRepository(
    private val context: Context,
    private val vaultEntryDao: VaultEntryDao,
    private val userId: Long,
    private val secretKey: SecretKey
) {
    private val backupManager = BackupManager(context, vaultEntryDao, userId, secretKey)

    /**
     * Performs a manual backup to local storage.
     * @return Flow<BackupResult> - Progress and result of the backup operation
     */
    fun performManualBackup(): Flow<BackupResult> = flow {
        emit(BackupResult.InProgress("Creating encrypted backup..."))

        // Create local encrypted backup
        val (localSuccess, localMessage) = backupManager.createLocalBackup()
        
        if (localSuccess) {
            emit(BackupResult.Success("Backup created successfully"))
        } else {
            emit(BackupResult.Error("Backup failed: $localMessage"))
        }
    }

    /**
     * Restores data from a backup source.
     * @param backupFilePath Optional path to specific backup file (null = use latest)
     * @return Flow<RestoreResult> - Progress and result of the restore operation
     */
    fun restoreFromBackup(backupFilePath: String? = null): Flow<RestoreResult> = flow {
        emit(RestoreResult.InProgress("Searching for backup..."))

        val (success, message) = backupManager.restoreFromLocalBackup(backupFilePath)
        
        if (success) {
            emit(RestoreResult.Success(message))
        } else {
            emit(RestoreResult.Error("Restore failed: $message"))
        }
    }

    /**
     * Gets all available local backup files.
     */
    suspend fun getAvailableBackups(): List<BackupManager.BackupInfo> = withContext(Dispatchers.IO) {
        backupManager.getAvailableBackups()
    }

    /**
     * Gets the backup metadata (last backup info).
     */
    suspend fun getBackupMetadata(): BackupManager.BackupMetadata? = withContext(Dispatchers.IO) {
        backupManager.getBackupMetadata()
    }

    /**
     * Deletes a specific backup file.
     */
    suspend fun deleteBackup(filePath: String): Boolean = withContext(Dispatchers.IO) {
        backupManager.deleteBackup(filePath)
    }

    /**
     * Deletes all backup files.
     */
    suspend fun deleteAllBackups(): Boolean = withContext(Dispatchers.IO) {
        backupManager.deleteAllBackups()
    }

    /**
     * Enables or disables automatic weekly backups.
     */
    fun setAutoBackupEnabled(enabled: Boolean) {
        BackupHelper.scheduleAutoBackup(context, enabled)
        
        // Store preference
        val prefs = context.getSharedPreferences("vautly_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("auto_backup_enabled", enabled).apply()
    }

    /**
     * Checks if auto-backup is enabled.
     */
    fun isAutoBackupEnabled(): Boolean {
        val prefs = context.getSharedPreferences("vautly_prefs", Context.MODE_PRIVATE)
        return prefs.getBoolean("auto_backup_enabled", false)
    }

    /**
     * Checks if auto-backup is currently scheduled.
     */
    fun isAutoBackupScheduled(): Boolean {
        return BackupHelper.isAutoBackupScheduled(context)
    }

    /**
     * Gets the next scheduled backup time.
     */
    fun getNextBackupTime(): Long? {
        return BackupHelper.getNextBackupTime(context)
    }

    /**
     * Sealed class representing backup operation results.
     */
    sealed class BackupResult {
        data class InProgress(val message: String) : BackupResult()
        data class Success(val message: String) : BackupResult()
        data class PartialSuccess(val message: String) : BackupResult()
        data class Error(val message: String) : BackupResult()
    }

    /**
     * Sealed class representing restore operation results.
     */
    sealed class RestoreResult {
        data class InProgress(val message: String) : RestoreResult()
        data class Success(val message: String) : RestoreResult()
        data class Error(val message: String) : RestoreResult()
    }
}
