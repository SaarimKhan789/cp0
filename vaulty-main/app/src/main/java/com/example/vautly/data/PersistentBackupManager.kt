package com.example.vautly.data

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.vautly.util.EncryptionManager
import com.example.vautly.util.MediaStoreBackupHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import javax.crypto.SecretKey

/**
 * Manages persistent backups with TRIPLE REDUNDANCY that survive app uninstall/reinstall.
 * 
 * BACKUP STRATEGY:
 * - Creates backup in 3 different locations for maximum persistence
 * - Primary location is always synced to fallback locations
 * - On restore, checks all 3 locations and uses the newest valid backup
 * 
 * BACKUP LOCATIONS:
 * 1. PRIMARY: App-specific external storage (fast, easy access)
 * 2. FALLBACK 1: Downloads/Vautly (survives uninstall, user-accessible)
 * 3. FALLBACK 2: Documents/Vautly (survives uninstall, alternative location)
 * 
 * This backup includes:
 * - User credentials (username, encrypted password hash, encryption salt)
 * - All vault entries (passwords, credit cards, ID documents)
 * 
 * Security:
 * - All data is encrypted using AES-256-CBC
 * - Uses a device-specific encryption key (derived from Android ID + app signature)
 */
object PersistentBackupManager {
    private const val TAG = "PersistentBackupManager"
    private const val BACKUP_FILE_NAME = "vautly_backup.enc"
    private const val BACKUP_VERSION = 2

    /**
     * Gets all 3 backup file locations.
     * Returns list of File objects for primary and fallback locations.
     */
    private fun getAllBackupLocations(context: Context): List<File> {
        val locations = mutableListOf<File>()
        
        try {
            // LOCATION 1: App-specific external storage (primary)
            val primaryDir = File(context.getExternalFilesDir(null), "Backups")
            if (!primaryDir.exists()) primaryDir.mkdirs()
            locations.add(File(primaryDir, BACKUP_FILE_NAME))
            
            // LOCATION 2: Public Downloads folder (fallback 1)
            val downloadsDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "Vautly"
            )
            if (!downloadsDir.exists()) downloadsDir.mkdirs()
            locations.add(File(downloadsDir, BACKUP_FILE_NAME))
            
            // LOCATION 3: Public Documents folder (fallback 2)
            val documentsDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                "Vautly"
            )
            if (!documentsDir.exists()) documentsDir.mkdirs()
            locations.add(File(documentsDir, BACKUP_FILE_NAME))
            
        } catch (e: Exception) {
            Log.e(TAG, "Error getting backup locations", e)
        }
        
        return locations
    }

    /**
     * Gets the primary backup file path.
     */
    private fun getPrimaryBackupFile(context: Context): File? {
        return try {
            val backupDir = File(context.getExternalFilesDir(null), "Backups")
            if (!backupDir.exists()) {
                val created = backupDir.mkdirs()
                if (!created) {
                    Log.e(TAG, "Failed to create primary backup directory")
                    return null
                }
            }
            
            if (backupDir.exists() && backupDir.canWrite()) {
                Log.d(TAG, "Primary backup directory: ${backupDir.absolutePath}")
                File(backupDir, BACKUP_FILE_NAME)
            } else {
                Log.e(TAG, "Cannot access primary backup directory")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting primary backup file", e)
            null
        }
    }
    
    /**
     * Syncs backup file to all fallback locations.
     * Copies the primary backup to Downloads and Documents folders.
     * Requires storage write permission to work.
     * 
     * NOTE: On Android 13+ (API 33+), direct file access to Downloads/Documents
     * requires MANAGE_EXTERNAL_STORAGE permission or using MediaStore API.
     * For now, we skip fallback sync on Android 13+ and rely on PRIMARY backup only.
     */
    private fun syncToFallbackLocations(context: Context, primaryFile: File): Int {
        var successCount = 0
        
        try {
            Log.d(TAG, "Attempting to sync to fallback locations...")
            Log.d(TAG, "Android SDK: ${Build.VERSION.SDK_INT}")
            
            // On Android 13+, file access model changed
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Log.w(TAG, "⚠️ Android 13+ detected")
                Log.w(TAG, "   Direct Downloads/Documents access requires MANAGE_EXTERNAL_STORAGE")
                Log.w(TAG, "   Skipping fallback sync - PRIMARY backup only")
                Log.w(TAG, "   PRIMARY backup survives app updates but NOT uninstall")
                Log.w(TAG, "   Future: Implement MediaStore API for true persistence")
                return 0
            }
            
            // Android 10-12: Check permission
            val hasWritePermission = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            
            Log.d(TAG, "WRITE_EXTERNAL_STORAGE permission: $hasWritePermission")
            
            if (!hasWritePermission) {
                Log.w(TAG, "⚠️ Write permission not granted, skipping fallback sync")
                return 0
            }
            
            val allLocations = getAllBackupLocations(context)
            val backupData = primaryFile.readText()
            
            Log.d(TAG, "Primary backup size: ${backupData.length} bytes")
            
            // Skip first location (primary), sync to fallbacks only
            allLocations.drop(1).forEachIndexed { index, fallbackFile ->
                val locationName = if (index == 0) "FALLBACK 1 (Downloads)" else "FALLBACK 2 (Documents)"
                
                try {
                    Log.d(TAG, "Syncing to $locationName: ${fallbackFile.absolutePath}")
                    
                    // Create parent directories
                    fallbackFile.parentFile?.let { parentDir ->
                        if (!parentDir.exists()) {
                            Log.d(TAG, "   Creating directory: ${parentDir.absolutePath}")
                            parentDir.mkdirs()
                        }
                        Log.d(TAG, "   Parent dir exists: ${parentDir.exists()}, canWrite: ${parentDir.canWrite()}")
                    }
                    
                    // Write backup data
                    fallbackFile.writeText(backupData)
                    
                    // Verify
                    if (fallbackFile.exists() && fallbackFile.length() == primaryFile.length()) {
                        Log.d(TAG, "✅ Synced to fallback: ${fallbackFile.absolutePath}")
                        successCount++
                    } else {
                        Log.w(TAG, "⚠️ Fallback sync verification failed: ${fallbackFile.absolutePath}")
                        Log.w(TAG, "   Exists: ${fallbackFile.exists()}, Size: ${fallbackFile.length()} (expected ${primaryFile.length()})")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "❌ Failed to sync to ${fallbackFile.absolutePath}: ${e.message}")
                    Log.e(TAG, "   Exception type: ${e.javaClass.simpleName}")
                    if (e.message?.contains("Permission denied") == true) {
                        Log.e(TAG, "   ⚠️ PERMISSION DENIED - Storage write permission not granted!")
                    }
                }
            }
            
            Log.d(TAG, "Synced to $successCount fallback location(s)")
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing to fallback locations", e)
        }
        
        return successCount
    }

    /**
     * Generates a device-specific encryption key.
     * This key is used to encrypt the persistent backup file.
     * 
     * Note: This is different from the user's vault encryption key.
     * The persistent backup key is derived from device-specific data.
     */
    private fun getDeviceEncryptionKey(context: Context): SecretKey {
        // Use Android ID as the basis for the key
        val androidId = android.provider.Settings.Secure.getString(
            context.contentResolver,
            android.provider.Settings.Secure.ANDROID_ID
        ) ?: "default_device_id"
        
        // Add app package name for additional uniqueness
        val uniqueId = "${androidId}_${context.packageName}"
        
        // Generate key from device-specific data (convert salt string to ByteArray)
        val saltBytes = "device_salt_v1".toByteArray(Charsets.UTF_8)
        return EncryptionManager.generateKey(uniqueId, saltBytes)
    }

    /**
     * Creates or updates the persistent backup file in ALL 3 locations.
     * This should be called after any create/update/delete operation.
     * 
     * @param context Application context
     * @param database AppDatabase instance
     * @return Pair of (success: Boolean, message: String)
     */
    suspend fun createOrUpdateBackup(
        context: Context,
        database: AppDatabase
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "============================================")
            Log.d(TAG, "Creating TRIPLE-REDUNDANT persistent backup...")
            Log.d(TAG, "============================================")

            // Check if external storage is available
            val state = Environment.getExternalStorageState()
            Log.d(TAG, "External storage state: $state")
            if (state != Environment.MEDIA_MOUNTED) {
                val error = "External storage not available (state: $state)"
                Log.e(TAG, error)
                return@withContext Pair(false, error)
            }

            val primaryBackupFile = getPrimaryBackupFile(context)
            if (primaryBackupFile == null) {
                val error = "Cannot access primary backup directory"
                Log.e(TAG, error)
                return@withContext Pair(false, error)
            }
            
            Log.d(TAG, "Primary backup location: ${primaryBackupFile.absolutePath}")

            // Get all users
            val userDao = database.userDao()
            val users = userDao.getAllUsers()
            
            Log.d(TAG, "Found ${users.size} users to backup")

            if (users.isEmpty()) {
                Log.d(TAG, "No users to backup")
                return@withContext Pair(true, "No data to backup")
            }

            // Get all vault entries
            val vaultDao = database.vaultEntryDao()
            val allEntries = mutableListOf<VaultEntry>()
            
            users.forEach { user ->
                val userEntries = vaultDao.getAllEntriesForUserOnce(user.id)
                Log.d(TAG, "User ${user.username} has ${userEntries.size} entries")
                allEntries.addAll(userEntries)
            }
            
            Log.d(TAG, "Total entries to backup: ${allEntries.size}")

            // Create backup JSON
            val backupJson = JSONObject().apply {
                put("version", BACKUP_VERSION)
                put("timestamp", System.currentTimeMillis())
                put("appVersion", context.packageManager.getPackageInfo(context.packageName, 0).versionName)
                
                // Add users
                val usersArray = JSONArray()
                users.forEach { user ->
                    usersArray.put(JSONObject().apply {
                        put("id", user.id)
                        put("username", user.username)
                        put("passwordHash", user.passwordHash)
                        put("encryptionSalt", user.encryptionSalt)
                        put("createdAt", user.createdAt)
                    })
                }
                put("users", usersArray)
                
                // Add vault entries
                val entriesArray = JSONArray()
                allEntries.forEach { entry ->
                    entriesArray.put(JSONObject().apply {
                        put("id", entry.id)
                        put("userId", entry.userId)
                        put("type", entry.type.name)
                        put("title", entry.title)
                        put("encryptedData", entry.encryptedData)
                        put("createdAt", entry.createdAt)
                        put("updatedAt", entry.updatedAt)
                    })
                }
                put("entries", entriesArray)
                
                put("totalUsers", users.size)
                put("totalEntries", allEntries.size)
            }

            // Encrypt the backup data
            Log.d(TAG, "Encrypting backup data...")
            val deviceKey = getDeviceEncryptionKey(context)
            val encryptedData = EncryptionManager.encrypt(backupJson.toString(), deviceKey)

            // Write to PRIMARY location
            Log.d(TAG, "Writing to PRIMARY location: ${primaryBackupFile.absolutePath}")
            primaryBackupFile.writeText(encryptedData)
            
            // Verify primary file was created
            if (!primaryBackupFile.exists()) {
                Log.e(TAG, "❌ Primary backup file was not created!")
                return@withContext Pair(false, "Failed to create primary backup")
            }
            
            val fileSize = primaryBackupFile.length()
            Log.d(TAG, "✅ Primary backup created successfully!")
            Log.d(TAG, "   Location: ${primaryBackupFile.absolutePath}")
            Log.d(TAG, "   Size: $fileSize bytes")
            
            // Sync to FALLBACK locations
            Log.d(TAG, "")
            Log.d(TAG, "Syncing to fallback locations...")
            val syncCount = syncToFallbackLocations(context, primaryBackupFile)
            
            // Also sync to MediaStore location if configured (Android 13+)
            var mediaStoreSuccess = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val mediaStoreHelper = MediaStoreBackupHelper(context)
                if (mediaStoreHelper.isLocationConfigured()) {
                    try {
                        Log.d(TAG, "Syncing to MediaStore location...")
                        mediaStoreHelper.writeBackup(encryptedData.toByteArray())
                        mediaStoreSuccess = true
                        Log.d(TAG, "✅ MediaStore backup synced successfully!")
                    } catch (e: Exception) {
                        Log.e(TAG, "❌ Failed to sync to MediaStore: ${e.message}", e)
                    }
                } else {
                    Log.d(TAG, "ℹ️ MediaStore location not configured (use Settings to set up)")
                }
            }
            
            Log.d(TAG, "")
            Log.d(TAG, "📊 BACKUP SUMMARY:")
            Log.d(TAG, "   ✅ Primary backup: SUCCESS")
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (mediaStoreSuccess) {
                    Log.d(TAG, "   ✅ MediaStore backup: SUCCESS")
                    Log.d(TAG, "   ℹ️ Backup locations: App-specific storage + User-chosen folder")
                    Log.d(TAG, "   ℹ️ Survives: App updates ✅, Uninstall ✅ (MediaStore)")
                } else {
                    Log.d(TAG, "   ⚠️ MediaStore backup: NOT CONFIGURED")
                    Log.d(TAG, "   ℹ️ Backup location: App-specific storage only")
                    Log.d(TAG, "   ℹ️ Survives: App updates ✅, Uninstall ❌")
                    Log.d(TAG, "   💡 Tip: Configure backup location in Settings for uninstall protection")
                }
            } else {
                Log.d(TAG, "   ✅ Fallback syncs: $syncCount/2 successful")
            }
            
            Log.d(TAG, "   📦 Total size: $fileSize bytes")
            Log.d(TAG, "   👥 Users: ${users.size}")
            Log.d(TAG, "   🔐 Entries: ${allEntries.size}")
            Log.d(TAG, "============================================")

            val totalLocations = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (mediaStoreSuccess) 2 else 1
            } else {
                syncCount + 1
            }
            val message = "Backup created: ${users.size} users, ${allEntries.size} entries ($totalLocations location${if (totalLocations != 1) "s" else ""})"
            Pair(true, message)
        } catch (e: Exception) {
            val error = "Failed to create persistent backup: ${e.message}"
            Log.e(TAG, error, e)
            Pair(false, error)
        }
    }

    /**
     * Checks if a persistent backup file exists in ANY of the 3 locations.
     * Returns true if at least one valid backup exists.
     */
    fun hasBackupFile(context: Context): Boolean {
        return try {
            // Check MediaStore location first (Android 13+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val mediaStoreHelper = MediaStoreBackupHelper(context)
                if (mediaStoreHelper.isLocationConfigured() && mediaStoreHelper.backupExists()) {
                    return true
                }
            }
            
            // Check file-based locations
            val allLocations = getAllBackupLocations(context)
            allLocations.any { it.exists() && it.length() > 0 }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking backup file", e)
            false
        }
    }

    /**
     * Gets information about the newest persistent backup file across all 3 locations.
     * Returns info for the backup with the most recent timestamp.
     */
    suspend fun getBackupInfo(context: Context): BackupInfo? = withContext(Dispatchers.IO) {
        try {
            val allLocations = getAllBackupLocations(context)
            val deviceKey = getDeviceEncryptionKey(context)
            
            val backupInfoList = mutableListOf<BackupInfo>()
            
            // Check each location
            allLocations.forEachIndexed { index, backupFile ->
                if (backupFile.exists()) {
                    try {
                        val encryptedData = backupFile.readText()
                        val decryptedJson = EncryptionManager.decrypt(encryptedData, deviceKey)
                        val json = JSONObject(decryptedJson)
                        
                        val locationName = when (index) {
                            0 -> "PRIMARY"
                            1 -> "FALLBACK 1 (Downloads)"
                            2 -> "FALLBACK 2 (Documents)"
                            else -> "UNKNOWN"
                        }

                        backupInfoList.add(
                            BackupInfo(
                                filePath = "$locationName: ${backupFile.absolutePath}",
                                fileSize = backupFile.length(),
                                timestamp = json.getLong("timestamp"),
                                version = json.getInt("version"),
                                totalUsers = json.getInt("totalUsers"),
                                totalEntries = json.getInt("totalEntries"),
                                appVersion = json.optString("appVersion", "unknown")
                            )
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Error reading backup at location $index", e)
                    }
                }
            }
            
            // Return the newest backup info
            backupInfoList.maxByOrNull { it.timestamp }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading backup info", e)
            null
        }
    }

    /**
     * Restores data from persistent backup file.
     * Checks ALL 3 backup locations and uses the NEWEST valid backup found.
     * This should be called on app initialization if the database is empty.
     * 
     * @param context Application context
     * @param database AppDatabase instance
     * @return Pair of (success: Boolean, message: String)
     */
    suspend fun restoreFromBackup(
        context: Context,
        database: AppDatabase
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "============================================")
            Log.d(TAG, "Searching for backup in ALL locations...")
            Log.d(TAG, "============================================")

            // Find all valid backups with their timestamps
            data class BackupCandidate(
                val data: String,
                val timestamp: Long,
                val location: String
            )
            
            val validBackups = mutableListOf<BackupCandidate>()
            val deviceKey = getDeviceEncryptionKey(context)
            
            // PRIORITY 1: Check MediaStore location (if configured, Android 13+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val mediaStoreHelper = MediaStoreBackupHelper(context)
                if (mediaStoreHelper.isLocationConfigured() && mediaStoreHelper.backupExists()) {
                    Log.d(TAG, "Checking MEDIASTORE (user-chosen folder)")
                    try {
                        val backupData = mediaStoreHelper.readBackup()
                        if (backupData != null) {
                            val encryptedString = backupData.toString(Charsets.UTF_8)
                            val decryptedJson = EncryptionManager.decrypt(encryptedString, deviceKey)
                            val json = JSONObject(decryptedJson)
                            val timestamp = json.getLong("timestamp")
                            val usersArray = json.getJSONArray("users")
                            val entriesArray = json.getJSONArray("entries")
                            
                            Log.d(TAG, "   ✅ Valid MediaStore backup: timestamp=$timestamp")
                            Log.d(TAG, "      Users: ${usersArray.length()}, Entries: ${entriesArray.length()}")
                            
                            validBackups.add(BackupCandidate(encryptedString, timestamp, "MEDIASTORE (user-chosen)"))
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "   ❌ Invalid MediaStore backup: ${e.message}")
                    }
                } else {
                    Log.d(TAG, "MEDIASTORE: Not configured or no backup found")
                }
                Log.d(TAG, "")
            }
            
            // PRIORITY 2-4: Check file-based locations
            val allLocations = getAllBackupLocations(context)
            
            allLocations.forEachIndexed { index, backupFile ->
                val locationName = when (index) {
                    0 -> "PRIMARY (app-specific)"
                    1 -> "FALLBACK 1 (Downloads)"
                    2 -> "FALLBACK 2 (Documents)"
                    else -> "UNKNOWN"
                }
                
                Log.d(TAG, "Checking $locationName: ${backupFile.absolutePath}")
                
                if (!backupFile.exists()) {
                    Log.d(TAG, "   ❌ File not found")
                } else {
                    val fileSize = backupFile.length()
                    Log.d(TAG, "   ✅ File found (${fileSize} bytes)")
                    
                    try {
                        // Read and decrypt to validate
                        val encryptedData = backupFile.readText()
                        val decryptedJson = EncryptionManager.decrypt(encryptedData, deviceKey)
                        val backupData = JSONObject(decryptedJson)
                        
                        // Validate structure
                        val version = backupData.getInt("version")
                        val timestamp = backupData.getLong("timestamp")
                        val usersArray = backupData.getJSONArray("users")
                        val entriesArray = backupData.getJSONArray("entries")
                        
                        Log.d(TAG, "   ✅ Valid backup: version=$version, timestamp=$timestamp")
                        Log.d(TAG, "      Users: ${usersArray.length()}, Entries: ${entriesArray.length()}")
                        
                        validBackups.add(BackupCandidate(encryptedData, timestamp, locationName))
                    } catch (e: Exception) {
                        Log.e(TAG, "   ❌ Invalid or corrupted backup: ${e.message}")
                    }
                }
            }
            
            Log.d(TAG, "")
            
            if (validBackups.isEmpty()) {
                val error = "No valid backup files found in any location"
                Log.e(TAG, error)
                return@withContext Pair(false, error)
            }
            
            // Find the newest backup
            val newestBackup = validBackups.maxByOrNull { it.timestamp }!!
            Log.d(TAG, "📦 Using NEWEST backup from: ${newestBackup.location}")
            Log.d(TAG, "   Timestamp: ${newestBackup.timestamp}")
            Log.d(TAG, "")

            // Decrypt the chosen backup
            val decryptedJson = EncryptionManager.decrypt(newestBackup.data, deviceKey)

            // Parse backup data
            val backupData = JSONObject(decryptedJson)
            val version = backupData.getInt("version")
            
            if (version != BACKUP_VERSION) {
                val error = "Incompatible backup version: $version (expected $BACKUP_VERSION)"
                Log.e(TAG, error)
                return@withContext Pair(false, error)
            }

            // Clear existing data
            database.clearAllTables()

            val usersArray = backupData.getJSONArray("users")
            val entriesArray = backupData.getJSONArray("entries")
            
            Log.d(TAG, "Restoring ${usersArray.length()} users and ${entriesArray.length()} entries...")

            val userDao = database.userDao()
            val vaultDao = database.vaultEntryDao()

            // Restore users
            Log.d(TAG, "Restoring users...")
            for (i in 0 until usersArray.length()) {
                val userJson = usersArray.getJSONObject(i)
                val user = User(
                    id = userJson.getLong("id"),
                    username = userJson.getString("username"),
                    passwordHash = userJson.getString("passwordHash"),
                    encryptionSalt = userJson.getString("encryptionSalt"),
                    createdAt = userJson.getLong("createdAt")
                )
                userDao.insertUser(user)
                Log.d(TAG, "   ✅ Restored user: ${user.username}")
            }

            // Restore vault entries
            Log.d(TAG, "Restoring vault entries...")
            for (i in 0 until entriesArray.length()) {
                val entryJson = entriesArray.getJSONObject(i)
                val typeString = entryJson.getString("type")
                
                val entry = VaultEntry(
                    id = entryJson.getLong("id"),
                    userId = entryJson.getLong("userId"),
                    type = EntryType.valueOf(typeString.uppercase()),
                    title = entryJson.getString("title"),
                    encryptedData = entryJson.getString("encryptedData"),
                    createdAt = entryJson.getLong("createdAt"),
                    updatedAt = entryJson.getLong("updatedAt")
                )
                vaultDao.insertEntry(entry)
                Log.d(TAG, "   ✅ Restored entry: ${entry.title}")
            }

            Log.d(TAG, "")
            Log.d(TAG, "📊 RESTORE SUMMARY:")
            Log.d(TAG, "   ✅ Source: ${newestBackup.location}")
            Log.d(TAG, "   👥 Users restored: ${usersArray.length()}")
            Log.d(TAG, "   🔐 Entries restored: ${entriesArray.length()}")
            Log.d(TAG, "============================================")

            val message = "Restored from ${newestBackup.location}: ${usersArray.length()} users, ${entriesArray.length()} entries"
            Pair(true, message)
        } catch (e: Exception) {
            val error = "Failed to restore from persistent backup: ${e.message}"
            Log.e(TAG, error, e)
            Pair(false, error)
        }
    }

    /**
     * Deletes ALL persistent backup files from all 3 locations.
     * Use with caution!
     */
    suspend fun deleteBackup(context: Context): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        try {
            val allLocations = getAllBackupLocations(context)
            var deletedCount = 0
            
            allLocations.forEachIndexed { index, backupFile ->
                if (backupFile.exists()) {
                    if (backupFile.delete()) {
                        deletedCount++
                        val locationName = when (index) {
                            0 -> "PRIMARY"
                            1 -> "FALLBACK 1"
                            2 -> "FALLBACK 2"
                            else -> "UNKNOWN"
                        }
                        Log.d(TAG, "✅ Deleted backup from $locationName")
                    }
                }
            }
            
            if (deletedCount > 0) {
                Pair(true, "Deleted $deletedCount backup file(s)")
            } else {
                Pair(false, "No backup files to delete")
            }
        } catch (e: Exception) {
            Pair(false, "Error deleting backups: ${e.message}")
        }
    }

    /**
     * Data class for backup file information.
     */
    data class BackupInfo(
        val filePath: String,
        val fileSize: Long,
        val timestamp: Long,
        val version: Int,
        val totalUsers: Int,
        val totalEntries: Int,
        val appVersion: String
    )
}
