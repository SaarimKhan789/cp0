package com.example.vautly.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vautly.data.AppDatabase
import com.example.vautly.data.BackupManager
import com.example.vautly.data.BackupRepository
import com.example.vautly.util.BackupHelper
import com.example.vautly.util.EncryptionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.crypto.SecretKey

/**
 * ViewModel for managing backup operations and UI state.
 */
class BackupViewModel(application: Application) : AndroidViewModel(application) {

    private var backupRepository: BackupRepository? = null
    private var initialized = false

    // UI State
    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()
    
    /**
     * Initialize the backup system with user credentials
     */
    fun initializeBackup(userId: Long, masterPassword: String) {
        if (!initialized) {
            viewModelScope.launch {
                try {
                    val database = AppDatabase.getDatabase(getApplication())
                    
                    // Get the encryption key
                    val user = database.userDao().getUserById(userId)
                    if (user == null) {
                        _uiState.value = _uiState.value.copy(error = "User not found")
                        return@launch
                    }
                    
                    val salt = EncryptionManager.decodeFromBase64(user.encryptionSalt)
                    val secretKey = EncryptionManager.generateKey(masterPassword, salt)
                    
                    backupRepository = BackupRepository(
                        getApplication(),
                        database.vaultEntryDao(),
                        userId,
                        secretKey
                    )
                    initialized = true
                    loadBackupStatus()
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(error = "Failed to initialize backup: ${e.message}")
                }
            }
        }
    }

    /**
     * Loads current backup status and metadata.
     */
    fun loadBackupStatus() {
        viewModelScope.launch {
            if (!initialized || backupRepository == null) {
                _uiState.value = BackupUiState(
                    isLoading = false,
                    error = "Backup not initialized. Please log in first."
                )
                return@launch
            }
            
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val repo = backupRepository!!
                val metadata = repo.getBackupMetadata()
                val availableBackups = repo.getAvailableBackups()
                val isAutoBackupEnabled = repo.isAutoBackupEnabled()
                val isAutoBackupScheduled = repo.isAutoBackupScheduled()
                val nextBackupTime = repo.getNextBackupTime()

                _uiState.value = BackupUiState(
                    isLoading = false,
                    lastBackupMetadata = metadata,
                    availableBackups = availableBackups,
                    isAutoBackupEnabled = isAutoBackupEnabled,
                    isAutoBackupScheduled = isAutoBackupScheduled,
                    nextBackupTime = nextBackupTime
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load backup status: ${e.message}"
                )
            }
        }
    }

    /**
     * Triggers a manual backup to local encrypted storage.
     */
    fun triggerManualBackup() {
        viewModelScope.launch {
            val repo = backupRepository
            if (repo == null) {
                _uiState.value = _uiState.value.copy(error = "Backup not initialized")
                return@launch
            }
            
            repo.performManualBackup().collect { result ->
                when (result) {
                    is BackupRepository.BackupResult.InProgress -> {
                        _uiState.value = _uiState.value.copy(
                            isBackingUp = true,
                            backupProgress = result.message
                        )
                    }
                    is BackupRepository.BackupResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isBackingUp = false,
                            backupProgress = null,
                            successMessage = result.message
                        )
                        loadBackupStatus() // Refresh status
                    }
                    is BackupRepository.BackupResult.PartialSuccess -> {
                        _uiState.value = _uiState.value.copy(
                            isBackingUp = false,
                            backupProgress = null,
                            successMessage = result.message
                        )
                        loadBackupStatus()
                    }
                    is BackupRepository.BackupResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isBackingUp = false,
                            backupProgress = null,
                            error = result.message
                        )
                    }
                }
            }
        }
    }

    /**
     * Restores data from a backup.
     */
    fun restoreFromBackup(backupFilePath: String? = null) {
        viewModelScope.launch {
            val repo = backupRepository
            if (repo == null) {
                _uiState.value = _uiState.value.copy(error = "Backup not initialized")
                return@launch
            }
            
            repo.restoreFromBackup(backupFilePath).collect { result ->
                when (result) {
                    is BackupRepository.RestoreResult.InProgress -> {
                        _uiState.value = _uiState.value.copy(
                            isRestoring = true,
                            restoreProgress = result.message
                        )
                    }
                    is BackupRepository.RestoreResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isRestoring = false,
                            restoreProgress = null,
                            successMessage = result.message
                        )
                    }
                    is BackupRepository.RestoreResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isRestoring = false,
                            restoreProgress = null,
                            error = result.message
                        )
                    }
                }
            }
        }
    }

    /**
     * Toggles automatic weekly backup on/off.
     */
    fun toggleAutoBackup(enabled: Boolean) {
        viewModelScope.launch {
            val repo = backupRepository
            if (repo == null) {
                _uiState.value = _uiState.value.copy(error = "Backup not initialized")
                return@launch
            }
            
            try {
                repo.setAutoBackupEnabled(enabled)
                loadBackupStatus() // Refresh to show updated schedule
                
                val message = if (enabled) {
                    "Automatic weekly backups enabled"
                } else {
                    "Automatic backups disabled"
                }
                _uiState.value = _uiState.value.copy(successMessage = message)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to update auto-backup: ${e.message}"
                )
            }
        }
    }

    /**
     * Deletes a specific backup file.
     */
    fun deleteBackup(filePath: String) {
        viewModelScope.launch {
            val repo = backupRepository
            if (repo == null) {
                _uiState.value = _uiState.value.copy(error = "Backup not initialized")
                return@launch
            }
            
            try {
                val success = repo.deleteBackup(filePath)
                if (success) {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Backup deleted successfully"
                    )
                    loadBackupStatus()
                } else {
                    _uiState.value = _uiState.value.copy(
                        error = "Failed to delete backup"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error deleting backup: ${e.message}"
                )
            }
        }
    }

    /**
     * Deletes all backup files.
     */
    fun deleteAllBackups() {
        viewModelScope.launch {
            val repo = backupRepository
            if (repo == null) {
                _uiState.value = _uiState.value.copy(error = "Backup not initialized")
                return@launch
            }
            
            try {
                val success = repo.deleteAllBackups()
                if (success) {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "All backups deleted"
                    )
                    loadBackupStatus()
                } else {
                    _uiState.value = _uiState.value.copy(
                        error = "Failed to delete backups"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error deleting backups: ${e.message}"
                )
            }
        }
    }

    /**
     * Clears the current success or error message.
     */
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            successMessage = null,
            error = null
        )
    }

    /**
     * Shows a message to the user.
     */
    fun showMessage(message: String) {
        _uiState.value = _uiState.value.copy(
            successMessage = message
        )
    }

    /**
     * Data class representing the backup UI state.
     */
    data class BackupUiState(
        val isLoading: Boolean = false,
        val isBackingUp: Boolean = false,
        val isRestoring: Boolean = false,
        val backupProgress: String? = null,
        val restoreProgress: String? = null,
        val lastBackupMetadata: BackupManager.BackupMetadata? = null,
        val availableBackups: List<BackupManager.BackupInfo> = emptyList(),
        val isAutoBackupEnabled: Boolean = false,
        val isAutoBackupScheduled: Boolean = false,
        val nextBackupTime: Long? = null,
        val successMessage: String? = null,
        val error: String? = null
    )
}
