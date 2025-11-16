package com.example.vautly

import android.app.Application
import android.content.Context
import android.os.Build
import android.util.Log
import com.example.vautly.data.AppDatabase
import com.example.vautly.data.PersistentBackupManager
import com.example.vautly.util.BackupHelper
import com.example.vautly.util.MediaStoreBackupHelper
import com.example.vautly.util.PermissionHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class VautlyApplication : Application() {
    
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    
    override fun onCreate() {
        super.onCreate()
        
        // Log app initialization
        Log.d("VautlyApp", "Application initialized")
        Log.d("VautlyApp", "Database location: ${getDatabasePath("vautly_database").absolutePath}")
        
        // Check for persistent backup and auto-restore
        checkAndRestorePersistentBackup()
        
        // Initialize backup system
        initializeBackupSystem()
    }
    
    /**
     * Checks if a persistent backup exists and restores it if the database is empty.
     * This allows users to recover their data after uninstall/reinstall.
     * 
     * Android 10-12: Uses file-based approach, requires READ_EXTERNAL_STORAGE permission
     * Android 13+: Uses MediaStore (SAF), no permission needed but user must configure location first
     */
    private fun checkAndRestorePersistentBackup() {
        applicationScope.launch {
            try {
                Log.d("VautlyApp", "============================================")
                Log.d("VautlyApp", "Checking for persistent backup restore...")
                Log.d("VautlyApp", "Android SDK: ${Build.VERSION.SDK_INT}")
                Log.d("VautlyApp", "============================================")
                
                // Check database status first
                val database = AppDatabase.getDatabase(this@VautlyApplication)
                val userCount = database.userDao().getAllUsers().size
                
                Log.d("VautlyApp", "Database user count: $userCount")
                
                if (userCount > 0) {
                    Log.d("VautlyApp", "Database has users, skipping restore")
                    Log.d("VautlyApp", "============================================")
                    return@launch
                }
                
                Log.d("VautlyApp", "Empty database detected, checking for backups...")
                
                // Android 13+: Check MediaStore location (no old permission needed)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val mediaStoreHelper = MediaStoreBackupHelper(this@VautlyApplication)
                    
                    if (mediaStoreHelper.isLocationConfigured() && mediaStoreHelper.backupExists()) {
                        Log.d("VautlyApp", "✅ MediaStore backup found! Attempting restore...")
                        
                        val (success, message) = PersistentBackupManager.restoreFromBackup(
                            this@VautlyApplication,
                            database
                        )
                        
                        if (success) {
                            Log.d("VautlyApp", "✅ Auto-restore successful: $message")
                        } else {
                            Log.d("VautlyApp", "❌ Auto-restore failed: $message")
                        }
                    } else {
                        Log.d("VautlyApp", "ℹ️ No MediaStore backup configured")
                        Log.d("VautlyApp", "   User needs to configure backup location in Settings")
                        Log.d("VautlyApp", "   Checking PRIMARY location (app-specific storage)...")
                        
                        // Still check PRIMARY location (always accessible)
                        if (PersistentBackupManager.hasBackupFile(this@VautlyApplication)) {
                            Log.d("VautlyApp", "✅ PRIMARY backup found! Attempting restore...")
                            
                            val (success, message) = PersistentBackupManager.restoreFromBackup(
                                this@VautlyApplication,
                                database
                            )
                            
                            if (success) {
                                Log.d("VautlyApp", "✅ Auto-restore successful: $message")
                            } else {
                                Log.d("VautlyApp", "❌ Auto-restore failed: $message")
                            }
                        } else {
                            Log.d("VautlyApp", "❌ No backup found in PRIMARY location either")
                        }
                    }
                } else {
                    // Android 10-12: Use old file-based approach
                    val hasPermission = PermissionHelper.hasStorageReadPermission(this@VautlyApplication)
                    Log.d("VautlyApp", "Storage read permission check: $hasPermission")
                    
                    if (!hasPermission) {
                        Log.d("VautlyApp", "❌ Storage read permission NOT granted")
                        Log.d("VautlyApp", "   LoginScreen will request permission if backup is found")
                        Log.d("VautlyApp", "============================================")
                        return@launch
                    }
                    
                    Log.d("VautlyApp", "✅ Storage read permission is granted")
                    
                    if (PersistentBackupManager.hasBackupFile(this@VautlyApplication)) {
                        Log.d("VautlyApp", "✅ Backup found! Attempting restore...")
                        
                        val (success, message) = PersistentBackupManager.restoreFromBackup(
                            this@VautlyApplication,
                            database
                        )
                        
                        if (success) {
                            Log.d("VautlyApp", "✅ Auto-restore successful: $message")
                        } else {
                            Log.d("VautlyApp", "❌ Auto-restore failed: $message")
                        }
                    } else {
                        Log.d("VautlyApp", "❌ No backup found")
                    }
                }
                
                Log.d("VautlyApp", "============================================")
                
            } catch (e: Exception) {
                Log.e("VautlyApp", "Error checking persistent backup", e)
                Log.d("VautlyApp", "============================================")
            }
        }
    }
    
    /**
     * Initializes the backup system on app startup.
     * - Checks if auto-backup is enabled and reschedules if needed
     */
    private fun initializeBackupSystem() {
        applicationScope.launch {
            try {
                val prefs = getSharedPreferences("vautly_prefs", Context.MODE_PRIVATE)
                val autoBackupEnabled = prefs.getBoolean("auto_backup_enabled", false)
                
                if (autoBackupEnabled) {
                    // Reschedule auto-backup reminder if it's not already scheduled
                    // This ensures backups continue after app updates or device restarts
                    if (!BackupHelper.isAutoBackupScheduled(this@VautlyApplication)) {
                        Log.d("VautlyApp", "Rescheduling auto-backup reminder")
                        BackupHelper.scheduleAutoBackup(this@VautlyApplication, true)
                    } else {
                        Log.d("VautlyApp", "Auto-backup reminder already scheduled")
                    }
                } else {
                    Log.d("VautlyApp", "Auto-backup is disabled")
                }
                
            } catch (e: Exception) {
                Log.e("VautlyApp", "Error initializing backup system", e)
            }
        }
    }
}
