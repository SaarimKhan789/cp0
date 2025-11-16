package com.example.vautly.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import java.io.InputStream
import java.io.OutputStream

/**
 * Helper for managing backups using MediaStore/Storage Access Framework (SAF).
 * This enables backups to survive app uninstall on Android 13+.
 */
class MediaStoreBackupHelper(private val context: Context) {
    
    companion object {
        private const val TAG = "MediaStoreBackupHelper"
        private const val BACKUP_FILENAME = "vautly_backup.enc"
        private const val PREFS_NAME = "backup_prefs"
        private const val KEY_BACKUP_URI = "backup_location_uri"
    }
    
    /**
     * Creates an Intent to let user pick a backup location.
     * Should be launched with ActivityResultLauncher.
     */
    fun createFolderPickerIntent(): Intent {
        return Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            // Suggest Downloads folder as default
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                putExtra(DocumentsContract.EXTRA_INITIAL_URI, 
                    Uri.parse("content://com.android.externalstorage.documents/document/primary:Download"))
            }
        }
    }
    
    /**
     * Saves the selected backup location URI and takes persistent permission.
     */
    fun saveBackupLocation(uri: Uri): Boolean {
        return try {
            Log.d(TAG, "Saving backup location: $uri")
            
            // Take persistent permission so we can access it after app restart
            val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or 
                           Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, takeFlags)
            
            // Save URI to SharedPreferences
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_BACKUP_URI, uri.toString())
                .apply()
            
            Log.d(TAG, "✅ Backup location saved successfully")
            true
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to save backup location: ${e.message}", e)
            false
        }
    }
    
    /**
     * Gets the saved backup location URI.
     */
    fun getSavedBackupLocation(): Uri? {
        val uriString = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_BACKUP_URI, null)
        
        return uriString?.let { Uri.parse(it) }
    }
    
    /**
     * Checks if a backup location has been configured.
     */
    fun isLocationConfigured(): Boolean {
        return getSavedBackupLocation() != null
    }
    
    /**
     * Clears the saved backup location.
     */
    fun clearBackupLocation() {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_BACKUP_URI)
            .apply()
    }
    
    /**
     * Writes backup data to the user-selected location.
     * Creates or overwrites the backup file.
     */
    fun writeBackup(backupData: ByteArray): Boolean {
        return try {
            val folderUri = getSavedBackupLocation() ?: run {
                Log.e(TAG, "No backup location configured")
                return false
            }
            
            Log.d(TAG, "Writing backup to MediaStore location...")
            
            val folder = DocumentFile.fromTreeUri(context, folderUri) ?: run {
                Log.e(TAG, "Cannot access backup folder")
                return false
            }
            
            // Check if backup file already exists
            var backupFile = folder.findFile(BACKUP_FILENAME)
            
            if (backupFile == null) {
                // Create new file
                Log.d(TAG, "Creating new backup file: $BACKUP_FILENAME")
                backupFile = folder.createFile("application/octet-stream", BACKUP_FILENAME)
            } else {
                Log.d(TAG, "Overwriting existing backup file")
            }
            
            if (backupFile == null) {
                Log.e(TAG, "Failed to create backup file")
                return false
            }
            
            // Write data
            context.contentResolver.openOutputStream(backupFile.uri, "wt")?.use { output ->
                output.write(backupData)
                output.flush()
            }
            
            // Verify
            val fileSize = backupFile.length()
            Log.d(TAG, "✅ Backup written successfully")
            Log.d(TAG, "   URI: ${backupFile.uri}")
            Log.d(TAG, "   Size: $fileSize bytes")
            
            true
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to write backup: ${e.message}", e)
            false
        }
    }
    
    /**
     * Reads backup data from the user-selected location.
     */
    fun readBackup(): ByteArray? {
        return try {
            val folderUri = getSavedBackupLocation() ?: run {
                Log.e(TAG, "No backup location configured")
                return null
            }
            
            Log.d(TAG, "Reading backup from MediaStore location...")
            
            val folder = DocumentFile.fromTreeUri(context, folderUri) ?: run {
                Log.e(TAG, "Cannot access backup folder")
                return null
            }
            
            val backupFile = folder.findFile(BACKUP_FILENAME) ?: run {
                Log.d(TAG, "Backup file not found: $BACKUP_FILENAME")
                return null
            }
            
            Log.d(TAG, "Found backup file: ${backupFile.uri}")
            Log.d(TAG, "   Size: ${backupFile.length()} bytes")
            
            // Read data
            context.contentResolver.openInputStream(backupFile.uri)?.use { input ->
                val data = input.readBytes()
                Log.d(TAG, "✅ Backup read successfully (${data.size} bytes)")
                data
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to read backup: ${e.message}", e)
            null
        }
    }
    
    /**
     * Checks if backup file exists in the user-selected location.
     */
    fun backupExists(): Boolean {
        return try {
            val folderUri = getSavedBackupLocation() ?: return false
            val folder = DocumentFile.fromTreeUri(context, folderUri) ?: return false
            val backupFile = folder.findFile(BACKUP_FILENAME)
            backupFile != null && backupFile.exists()
        } catch (e: Exception) {
            Log.e(TAG, "Error checking backup existence: ${e.message}")
            false
        }
    }
    
    /**
     * Gets the display path of the backup location for showing to user.
     */
    fun getBackupLocationPath(): String? {
        return try {
            val uri = getSavedBackupLocation() ?: return null
            val folder = DocumentFile.fromTreeUri(context, uri) ?: return null
            folder.name ?: "Unknown location"
        } catch (e: Exception) {
            Log.e(TAG, "Error getting backup location path: ${e.message}")
            null
        }
    }
    
    /**
     * Gets backup file info (timestamp, size).
     */
    fun getBackupInfo(): BackupFileInfo? {
        return try {
            val folderUri = getSavedBackupLocation() ?: return null
            val folder = DocumentFile.fromTreeUri(context, folderUri) ?: return null
            val backupFile = folder.findFile(BACKUP_FILENAME) ?: return null
            
            BackupFileInfo(
                uri = backupFile.uri,
                displayPath = folder.name ?: "Unknown location",
                size = backupFile.length(),
                lastModified = backupFile.lastModified(),
                exists = backupFile.exists()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error getting backup info: ${e.message}")
            null
        }
    }
    
    data class BackupFileInfo(
        val uri: Uri,
        val displayPath: String,
        val size: Long,
        val lastModified: Long,
        val exists: Boolean
    )
}
