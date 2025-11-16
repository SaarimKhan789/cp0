package com.example.vautly.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Helper object for handling storage permissions.
 */
object PermissionHelper {
    
    /**
     * Storage read permission (for reading backup files from Downloads/Documents).
     */
    val STORAGE_READ_PERMISSION = Manifest.permission.READ_EXTERNAL_STORAGE
    
    /**
     * Checks if the app has permission to read external storage.
     * Returns TRUE only if permission is explicitly granted.
     * Returns FALSE if permission is not granted or needs to be requested.
     */
    fun hasStorageReadPermission(context: Context): Boolean {
        android.util.Log.d("PermissionHelper", "Checking storage read permission...")
        android.util.Log.d("PermissionHelper", "Android SDK: ${Build.VERSION.SDK_INT}")
        
        // For Android 10-12, check READ_EXTERNAL_STORAGE permission
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                STORAGE_READ_PERMISSION
            ) == PackageManager.PERMISSION_GRANTED
            
            android.util.Log.d("PermissionHelper", "Android 10-12: READ_EXTERNAL_STORAGE = $hasPermission")
            return hasPermission
        }
        
        // For Android 13+ (API 33+), READ_EXTERNAL_STORAGE is deprecated
        // We need to check READ_MEDIA_* permissions instead
        // However, for Downloads/Documents folders, we need a different approach
        // For now, return false to force permission request through UI
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            android.util.Log.d("PermissionHelper", "Android 13+: Testing actual file read access...")
            
            // Try to check if we can actually read from Downloads
            // This is a runtime check, not a permission check
            return try {
                val testFile = java.io.File(
                    android.os.Environment.getExternalStoragePublicDirectory(
                        android.os.Environment.DIRECTORY_DOWNLOADS
                    ),
                    "Vautly/vautly_backup.enc"
                )
                
                android.util.Log.d("PermissionHelper", "Test file path: ${testFile.absolutePath}")
                android.util.Log.d("PermissionHelper", "Test file exists: ${testFile.exists()}")
                
                if (testFile.exists()) {
                    // Try to read the first byte to verify we have actual read access
                    android.util.Log.d("PermissionHelper", "Attempting to read test file...")
                    testFile.inputStream().use { it.read() }
                    android.util.Log.d("PermissionHelper", "✅ Successfully read file - permission GRANTED")
                    true
                } else {
                    // File doesn't exist, so we can't verify permission
                    // Return false to be safe
                    android.util.Log.d("PermissionHelper", "⚠️ Test file doesn't exist - cannot verify permission")
                    false
                }
            } catch (e: Exception) {
                // Cannot read, permission not granted
                android.util.Log.d("PermissionHelper", "❌ Cannot read file - permission DENIED")
                android.util.Log.d("PermissionHelper", "   Error: ${e.message}")
                false
            }
        }
        
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            STORAGE_READ_PERMISSION
        ) == PackageManager.PERMISSION_GRANTED
        
        android.util.Log.d("PermissionHelper", "Default check: $hasPermission")
        return hasPermission
    }
    
    /**
     * Checks if we should show permission rationale.
     * Returns false on Android 13+ since permission model changed.
     */
    fun shouldShowPermissionRationale(activity: android.app.Activity): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return false
        }
        
        return activity.shouldShowRequestPermissionRationale(STORAGE_READ_PERMISSION)
    }
}
