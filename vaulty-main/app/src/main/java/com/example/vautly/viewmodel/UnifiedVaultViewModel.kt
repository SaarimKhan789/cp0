package com.example.vautly.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vautly.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.crypto.SecretKey

class UnifiedVaultViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: UnifiedVaultRepository
    
    private val _vaultState = MutableStateFlow<VaultState>(VaultState.Idle)
    val vaultState: StateFlow<VaultState> = _vaultState.asStateFlow()
    
    private val _allEntries = MutableStateFlow<List<DecryptedVaultEntry>>(emptyList())
    val allEntries: StateFlow<List<DecryptedVaultEntry>> = _allEntries.asStateFlow()
    
    private val _decryptedEntries = MutableStateFlow<List<DecryptedVaultEntry>>(emptyList())
    val decryptedEntries: StateFlow<List<DecryptedVaultEntry>> = _decryptedEntries.asStateFlow()
    
    private val _entryStats = MutableStateFlow(EntryStats(0, 0, 0, 0))
    val entryStats: StateFlow<EntryStats> = _entryStats.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private var encryptionKey: SecretKey? = null
    private var currentUserId: Long? = null
    
    init {
        val database = AppDatabase.getDatabase(application)
        repository = UnifiedVaultRepository(
            database.vaultEntryDao(), 
            database.userDao(),
            application.applicationContext,
            database
        )
    }
    
    /**
     * Initialize vault with user credentials
     */
    fun initializeVault(userId: Long, masterPassword: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _vaultState.value = VaultState.Loading
            
            val keyResult = repository.getEncryptionKey(userId, masterPassword)
            
            keyResult.onSuccess { key ->
                encryptionKey = key
                currentUserId = userId
                loadAllEntries()
                loadEntryStats()
                _vaultState.value = VaultState.Success
                _isLoading.value = false
            }.onFailure { exception ->
                val error = exception.message ?: "Failed to initialize vault"
                _vaultState.value = VaultState.Error(error)
                _errorMessage.value = error
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Load all entries
     */
    private fun loadAllEntries() {
        val userId = currentUserId ?: return
        val key = encryptionKey ?: return
        
        viewModelScope.launch {
            repository.getAllEntries(userId, key).collect { entries ->
                _allEntries.value = entries
                _decryptedEntries.value = entries
            }
        }
    }
    
    /**
     * Load entry statistics
     */
    private fun loadEntryStats() {
        val userId = currentUserId ?: return
        
        viewModelScope.launch {
            val stats = repository.getEntryCounts(userId)
            _entryStats.value = stats
        }
    }
    
    /**
     * Add password entry
     */
    fun addPasswordEntry(
        title: String,
        username: String,
        password: String,
        website: String?,
        email: String?,
        category: String?,
        notes: String?
    ) {
        val userId = currentUserId ?: return
        val key = encryptionKey ?: return
        
        viewModelScope.launch {
            _vaultState.value = VaultState.Loading
            
            val data = PasswordData(
                username = username,
                password = password,
                website = website,
                email = email
            )
            
            val result = repository.addPasswordEntry(userId, title, data, category, notes, key)
            
            result.onSuccess {
                loadEntryStats()
                _vaultState.value = VaultState.Success
            }.onFailure { exception ->
                _vaultState.value = VaultState.Error(exception.message ?: "Failed to add entry")
            }
        }
    }
    
    /**
     * Add credit card entry
     */
    fun addCreditCardEntry(
        title: String,
        cardholderName: String,
        cardNumber: String,
        expiryMonth: String,
        expiryYear: String,
        cvv: String,
        cardType: String?,
        billingAddress: String?,
        category: String?,
        notes: String?
    ) {
        val userId = currentUserId ?: return
        val key = encryptionKey ?: return
        
        viewModelScope.launch {
            _vaultState.value = VaultState.Loading
            
            val data = CreditCardData(
                cardholderName = cardholderName,
                cardNumber = cardNumber,
                expiryMonth = expiryMonth,
                expiryYear = expiryYear,
                cvv = cvv,
                cardType = cardType,
                billingAddress = billingAddress
            )
            
            val result = repository.addCreditCardEntry(userId, title, data, category, notes, key)
            
            result.onSuccess {
                loadEntryStats()
                _vaultState.value = VaultState.Success
            }.onFailure { exception ->
                _vaultState.value = VaultState.Error(exception.message ?: "Failed to add credit card")
            }
        }
    }
    
    /**
     * Add ID document entry
     */
    fun addIdDocumentEntry(
        title: String,
        documentType: String,
        documentNumber: String,
        fullName: String,
        dateOfBirth: String?,
        issueDate: String?,
        expiryDate: String?,
        issuingCountry: String?,
        issuingAuthority: String?,
        category: String?,
        notes: String?
    ) {
        val userId = currentUserId ?: return
        val key = encryptionKey ?: return
        
        viewModelScope.launch {
            _vaultState.value = VaultState.Loading
            
            val data = IdDocumentData(
                documentType = documentType,
                documentNumber = documentNumber,
                fullName = fullName,
                dateOfBirth = dateOfBirth,
                issueDate = issueDate,
                expiryDate = expiryDate,
                issuingCountry = issuingCountry,
                issuingAuthority = issuingAuthority
            )
            
            val result = repository.addIdDocumentEntry(userId, title, data, category, notes, key)
            
            result.onSuccess {
                loadEntryStats()
                _vaultState.value = VaultState.Success
            }.onFailure { exception ->
                _vaultState.value = VaultState.Error(exception.message ?: "Failed to add ID document")
            }
        }
    }
    
    /**
     * Delete entry
     */
    fun deleteEntry(entryId: Long) {
        viewModelScope.launch {
            _vaultState.value = VaultState.Loading
            
            val result = repository.deleteEntry(entryId)
            
            result.onSuccess {
                loadEntryStats()
                _vaultState.value = VaultState.Success
            }.onFailure { exception ->
                _vaultState.value = VaultState.Error(exception.message ?: "Failed to delete entry")
            }
        }
    }
    
    /**
     * Toggle favorite
     */
    fun toggleFavorite(entryId: Long) {
        viewModelScope.launch {
            repository.toggleFavorite(entryId)
        }
    }
    
    /**
     * Get single entry
     */
    suspend fun getEntry(entryId: Long): Result<DecryptedVaultEntry> {
        val key = encryptionKey ?: return Result.failure(Exception("Vault not initialized"))
        return repository.getEntryById(entryId, key)
    }
    
    /**
     * Update password entry
     */
    suspend fun updatePasswordEntry(
        entryId: Long,
        title: String,
        username: String,
        password: String,
        website: String?,
        email: String?,
        notes: String?
    ) {
        val userId = currentUserId ?: return
        val key = encryptionKey ?: return
        
        viewModelScope.launch {
            _vaultState.value = VaultState.Loading
            
            val data = PasswordData(
                username = username,
                password = password,
                website = website,
                email = email
            )
            
            val result = repository.updatePasswordEntry(entryId, userId, title, data, null, notes, key)
            
            result.onSuccess {
                loadEntryStats()
                _vaultState.value = VaultState.Success
            }.onFailure { exception ->
                _vaultState.value = VaultState.Error(exception.message ?: "Failed to update entry")
            }
        }
    }
    
    /**
     * Update credit card entry
     */
    suspend fun updateCreditCardEntry(
        entryId: Long,
        title: String,
        cardholderName: String,
        cardNumber: String,
        expiryMonth: String,
        expiryYear: String,
        cvv: String,
        cardType: String?,
        billingAddress: String?,
        notes: String?
    ) {
        val userId = currentUserId ?: return
        val key = encryptionKey ?: return
        
        viewModelScope.launch {
            _vaultState.value = VaultState.Loading
            
            val data = CreditCardData(
                cardholderName = cardholderName,
                cardNumber = cardNumber,
                expiryMonth = expiryMonth,
                expiryYear = expiryYear,
                cvv = cvv,
                cardType = cardType,
                billingAddress = billingAddress
            )
            
            val result = repository.updateCreditCardEntry(entryId, userId, title, data, null, notes, key)
            
            result.onSuccess {
                loadEntryStats()
                _vaultState.value = VaultState.Success
            }.onFailure { exception ->
                _vaultState.value = VaultState.Error(exception.message ?: "Failed to update credit card")
            }
        }
    }
    
    /**
     * Update ID document entry
     */
    suspend fun updateIdDocumentEntry(
        entryId: Long,
        title: String,
        documentType: String,
        documentNumber: String,
        fullName: String,
        dateOfBirth: String?,
        issueDate: String?,
        expiryDate: String?,
        issuingAuthority: String?,
        issuingCountry: String?,
        notes: String?
    ) {
        val userId = currentUserId ?: return
        val key = encryptionKey ?: return
        
        viewModelScope.launch {
            _vaultState.value = VaultState.Loading
            
            val data = IdDocumentData(
                documentType = documentType,
                documentNumber = documentNumber,
                fullName = fullName,
                dateOfBirth = dateOfBirth,
                issueDate = issueDate,
                expiryDate = expiryDate,
                issuingCountry = issuingCountry,
                issuingAuthority = issuingAuthority
            )
            
            val result = repository.updateIdDocumentEntry(entryId, userId, title, data, null, notes, key)
            
            result.onSuccess {
                loadEntryStats()
                _vaultState.value = VaultState.Success
            }.onFailure { exception ->
                _vaultState.value = VaultState.Error(exception.message ?: "Failed to update ID document")
            }
        }
    }
    
    /**
     * Clear vault data (on logout)
     */
    fun clearVault() {
        encryptionKey = null
        currentUserId = null
        _allEntries.value = emptyList()
        _decryptedEntries.value = emptyList()
        _entryStats.value = EntryStats(0, 0, 0, 0)
        _vaultState.value = VaultState.Idle
        _isLoading.value = false
        _errorMessage.value = null
    }
    
    fun resetVaultState() {
        _vaultState.value = VaultState.Idle
        _errorMessage.value = null
    }
}
