package com.example.vautly.data

import android.content.Context
import android.util.Log
import com.example.vautly.util.PasswordHasher
import com.example.vautly.util.EncryptionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserRepository(
    private val userDao: UserDao,
    private val context: Context,
    private val database: AppDatabase
) {
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    /**
     * Triggers a persistent backup in the background.
     */
    private fun triggerPersistentBackup() {
        repositoryScope.launch {
            try {
                PersistentBackupManager.createOrUpdateBackup(context, database)
            } catch (e: Exception) {
                Log.e("UserRepository", "Failed to update persistent backup", e)
            }
        }
    }
    
    /**
     * Register a new user with hashed password
     * Returns: Result with user ID on success, error message on failure
     */
    suspend fun registerUser(username: String, password: String): Result<Long> = withContext(Dispatchers.IO) {
        try {
            // Validate username
            if (username.isBlank()) {
                return@withContext Result.failure(Exception("Username cannot be empty"))
            }
            if (username.length < 3) {
                return@withContext Result.failure(Exception("Username must be at least 3 characters"))
            }
            
            // Validate password
            if (password.isBlank()) {
                return@withContext Result.failure(Exception("Password cannot be empty"))
            }
            if (password.length < 6) {
                return@withContext Result.failure(Exception("Password must be at least 6 characters"))
            }
            
            // Check if username already exists
            if (userDao.usernameExists(username) > 0) {
                return@withContext Result.failure(Exception("Username already exists"))
            }
            
            // Hash the password
            val hashedPassword = PasswordHasher.hashPassword(password)
            
            // Generate encryption salt for AES
            val encryptionSalt = EncryptionManager.generateSalt()
            val encodedSalt = EncryptionManager.encodeToBase64(encryptionSalt)
            
            // Create and insert user
            val user = User(
                username = username,
                passwordHash = hashedPassword,
                encryptionSalt = encodedSalt
            )
            
            val userId = userDao.insertUser(user)
            
            // Trigger persistent backup after user creation
            triggerPersistentBackup()
            
            Result.success(userId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Login user by verifying username and password
     * Returns: Result with User on success, error message on failure
     */
    suspend fun loginUser(username: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            // Validate input
            if (username.isBlank() || password.isBlank()) {
                return@withContext Result.failure(Exception("Username and password cannot be empty"))
            }
            
            // Find user by username
            val user = userDao.getUserByUsername(username)
                ?: return@withContext Result.failure(Exception("Invalid username or password"))
            
            // Verify password
            if (!PasswordHasher.verifyPassword(password, user.passwordHash)) {
                return@withContext Result.failure(Exception("Invalid username or password"))
            }
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Check if username exists
     */
    suspend fun usernameExists(username: String): Boolean = withContext(Dispatchers.IO) {
        userDao.usernameExists(username) > 0
    }
}
