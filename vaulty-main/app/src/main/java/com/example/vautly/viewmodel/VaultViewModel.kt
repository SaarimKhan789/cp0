package com.example.vautly.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vautly.data.AppDatabase
import com.example.vautly.data.DecryptedPasswordEntry
import com.example.vautly.data.VaultRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.crypto.SecretKey

sealed class VaultState {
    object Idle : VaultState()
    object Loading : VaultState()
    object Success : VaultState()
    data class Error(val message: String) : VaultState()
}

class VaultViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: VaultRepository
    
    private val _vaultState = MutableStateFlow<VaultState>(VaultState.Idle)
    val vaultState: StateFlow<VaultState> = _vaultState.asStateFlow()
    
    private val _passwordEntries = MutableStateFlow<List<DecryptedPasswordEntry>>(emptyList())
    val passwordEntries: StateFlow<List<DecryptedPasswordEntry>> = _passwordEntries.asStateFlow()
    
    private val _entryCount = MutableStateFlow(0)
    val entryCount: StateFlow<Int> = _entryCount.asStateFlow()
    
    private var encryptionKey: SecretKey? = null
    private var currentUserId: Long? = null
    
    init {
        val database = AppDatabase.getDatabase(application)
        repository = VaultRepository(database.passwordEntryDao(), database.userDao())
    }
    
    /**
     * Initialize vault with user credentials
     */
    fun initializeVault(userId: Long, masterPassword: String) {
        viewModelScope.launch {
            _vaultState.value = VaultState.Loading
            
            val keyResult = repository.getEncryptionKey(userId, masterPassword)
            
            keyResult.onSuccess { key ->
                encryptionKey = key
                currentUserId = userId
                loadPasswordEntries()
                loadEntryCount()
                _vaultState.value = VaultState.Success
            }.onFailure { exception ->
                _vaultState.value = VaultState.Error(exception.message ?: "Failed to initialize vault")
            }
        }
    }
    
    /**
     * Load all password entries
     */
    private fun loadPasswordEntries() {
        val userId = currentUserId ?: return
        val key = encryptionKey ?: return
        
        viewModelScope.launch {
            repository.getPasswordEntries(userId, key).collect { entries ->
                _passwordEntries.value = entries
            }
        }
    }
    
    /**
     * Load entry count
     */
    private fun loadEntryCount() {
        val userId = currentUserId ?: return
        
        viewModelScope.launch {
            val count = repository.getEntryCount(userId)
            _entryCount.value = count
        }
    }
    
    /**
     * Add new password entry
     */
    fun addPasswordEntry(
        title: String,
        username: String,
        password: String,
        website: String?,
        notes: String?
    ) {
        val userId = currentUserId ?: return
        val key = encryptionKey ?: return
        
        viewModelScope.launch {
            _vaultState.value = VaultState.Loading
            
            val result = repository.addPasswordEntry(
                userId = userId,
                title = title,
                username = username,
                password = password,
                website = website,
                notes = notes,
                encryptionKey = key
            )
            
            result.onSuccess {
                loadEntryCount()
                _vaultState.value = VaultState.Success
            }.onFailure { exception ->
                _vaultState.value = VaultState.Error(exception.message ?: "Failed to add entry")
            }
        }
    }
    
    /**
     * Update existing password entry
     */
    fun updatePasswordEntry(
        entryId: Long,
        title: String,
        username: String,
        password: String,
        website: String?,
        notes: String?
    ) {
        val key = encryptionKey ?: return
        
        viewModelScope.launch {
            _vaultState.value = VaultState.Loading
            
            val result = repository.updatePasswordEntry(
                entryId = entryId,
                title = title,
                username = username,
                password = password,
                website = website,
                notes = notes,
                encryptionKey = key
            )
            
            result.onSuccess {
                _vaultState.value = VaultState.Success
            }.onFailure { exception ->
                _vaultState.value = VaultState.Error(exception.message ?: "Failed to update entry")
            }
        }
    }
    
    /**
     * Delete password entry
     */
    fun deletePasswordEntry(entryId: Long) {
        viewModelScope.launch {
            _vaultState.value = VaultState.Loading
            
            val result = repository.deletePasswordEntry(entryId)
            
            result.onSuccess {
                loadEntryCount()
                _vaultState.value = VaultState.Success
            }.onFailure { exception ->
                _vaultState.value = VaultState.Error(exception.message ?: "Failed to delete entry")
            }
        }
    }
    
    /**
     * Get a single entry by ID
     */
    suspend fun getPasswordEntry(entryId: Long): Result<DecryptedPasswordEntry> {
        val key = encryptionKey ?: return Result.failure(Exception("Vault not initialized"))
        return repository.getPasswordEntryById(entryId, key)
    }
    
    /**
     * Clear vault data (on logout)
     */
    fun clearVault() {
        encryptionKey = null
        currentUserId = null
        _passwordEntries.value = emptyList()
        _entryCount.value = 0
        _vaultState.value = VaultState.Idle
    }
    
    fun resetVaultState() {
        _vaultState.value = VaultState.Idle
    }
}
