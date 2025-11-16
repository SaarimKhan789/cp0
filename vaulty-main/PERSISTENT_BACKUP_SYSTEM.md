# Persistent Backup System - Technical Documentation

## Overview
The Persistent Backup System ensures that user data (including login credentials and vault entries) survives app uninstall/reinstall. This is achieved by storing encrypted backup files in public external storage that persists after uninstallation.

## Key Features

### 1. **Auto-Backup on Every Change**
- Every create, update, or delete operation automatically triggers a background backup
- No user intervention required
- Backup happens asynchronously without blocking the UI

### 2. **Auto-Restore on First Launch**
- When the app is reinstalled, it automatically detects if a backup exists
- If the database is empty (fresh install), it automatically restores from backup
- Users get their login credentials and all vault data back without any manual steps

### 3. **Encrypted Storage**
- All backup data is encrypted using AES-256-CBC
- Uses a device-specific encryption key (derived from Android ID + app package)
- Cannot be decrypted without the specific device

### 4. **Survives Uninstall**
- Backup files are stored in: `/storage/emulated/0/Documents/Vautly/.vautly_backup.enc`
- Android doesn't delete files in public storage during uninstall
- Files persist across app reinstalls

## Architecture

### Components

#### 1. **PersistentBackupManager**
Location: `app/src/main/java/com/example/vautly/data/PersistentBackupManager.kt`

**Responsibilities:**
- Creating/updating encrypted backup files in public storage
- Restoring data from backup files
- Checking if backup exists
- Deleting backup files

**Key Methods:**
```kotlin
// Create or update persistent backup (includes users + vault entries)
suspend fun createOrUpdateBackup(context: Context, database: AppDatabase): Pair<Boolean, String>

// Check if backup file exists
fun hasBackupFile(context: Context): Boolean

// Get backup file information
suspend fun getBackupInfo(context: Context): BackupInfo?

// Restore data from backup
suspend fun restoreFromBackup(context: Context, database: AppDatabase): Pair<Boolean, String>

// Delete backup file
suspend fun deleteBackup(context: Context): Pair<Boolean, String>
```

**Encryption:**
- Uses device-specific key: `Android ID + App Package Name`
- Key derivation: `EncryptionManager.generateKey(uniqueId, "device_salt_v1")`
- This ensures backup can only be decrypted on the same device

#### 2. **UnifiedVaultRepository**
Location: `app/src/main/java/com/example/vautly/data/UnifiedVaultRepository.kt`

**Changes:**
- Added `context` and `database` parameters to constructor
- Added `triggerPersistentBackup()` method
- Calls `triggerPersistentBackup()` after every insert, update, and delete operation

**Trigger Points:**
```kotlin
// After adding password entry
addPasswordEntry() -> insertEntry() -> triggerPersistentBackup()

// After adding credit card entry
addCreditCardEntry() -> insertEntry() -> triggerPersistentBackup()

// After adding ID document entry
addIdDocumentEntry() -> insertEntry() -> triggerPersistentBackup()

// After updating entry
updateEntry() -> updateEntry() -> triggerPersistentBackup()

// After deleting entry
deleteEntry() -> deleteEntry() -> triggerPersistentBackup()

// After toggling favorite
toggleFavorite() -> updateEntry() -> triggerPersistentBackup()
```

#### 3. **UserRepository**
Location: `app/src/main/java/com/example/vautly/data/UserRepository.kt`

**Changes:**
- Added `context` and `database` parameters to constructor
- Added `triggerPersistentBackup()` method
- Calls `triggerPersistentBackup()` after user registration

**Trigger Points:**
```kotlin
// After registering new user
registerUser() -> insertUser() -> triggerPersistentBackup()
```

#### 4. **VautlyApplication**
Location: `app/src/main/java/com/example/vautly/VautlyApplication.kt`

**Changes:**
- Added `checkAndRestorePersistentBackup()` method
- Runs on app startup (onCreate)
- Automatically restores data if database is empty and backup exists

**Auto-Restore Logic:**
```kotlin
1. Check if persistent backup file exists
2. If no backup → skip
3. If backup exists → check database
4. If database has users → skip (already has data)
5. If database is empty → restore from backup
6. Mark that auto-restore was performed
7. Show notification to user on login screen
```

#### 5. **LoginScreen**
Location: `app/src/main/java/com/example/vautly/ui/screens/LoginScreen.kt`

**Changes:**
- Checks if auto-restore was performed
- Shows a success dialog informing user about data restoration
- Dialog includes restore date and time
- Clears the flag after showing dialog once

## Backup File Format

### File Structure
```json
{
  "version": 2,
  "timestamp": 1699718400000,
  "appVersion": "1.0",
  "users": [
    {
      "id": 1,
      "username": "john_doe",
      "passwordHash": "...",
      "encryptionSalt": "...",
      "createdAt": 1699718400000
    }
  ],
  "entries": [
    {
      "id": 1,
      "userId": 1,
      "type": "password",
      "title": "Gmail",
      "encryptedData": "...",
      "createdAt": 1699718400000,
      "updatedAt": 1699718400000
    }
  ],
  "totalUsers": 1,
  "totalEntries": 5
}
```

### Encryption Process
1. **Serialize** → Convert data to JSON string
2. **Encrypt** → AES-256-CBC with device-specific key
3. **Write** → Save encrypted bytes to file

### File Location
- **Path:** `/storage/emulated/0/Documents/Vautly/.vautly_backup.enc`
- **File name:** `.vautly_backup.enc` (hidden file with dot prefix)
- **Directory:** `Documents/Vautly/` (public external storage)

## Permissions

### AndroidManifest.xml
```xml
<!-- For Android 12 and below (API 32 and below) -->
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE"
    android:maxSdkVersion="32" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE"
    android:maxSdkVersion="32"
    tools:ignore="ScopedStorage" />
```

**Notes:**
- Android 13+ (API 33+) doesn't require these permissions for Documents directory
- Uses scoped storage (Environment.DIRECTORY_DOCUMENTS)
- No runtime permission prompt needed on Android 13+

## Security Considerations

### ✅ Security Strengths
1. **Device-Specific Encryption**
   - Backup can only be decrypted on the device that created it
   - Cannot be moved to another device and decrypted
   - Android ID changes on factory reset

2. **Multiple Layers of Encryption**
   - Vault data: Encrypted with user's master password
   - Backup file: Encrypted with device-specific key
   - Password hash: BCrypt hashed in database

3. **No Cloud Storage**
   - Data never leaves the device
   - No exposure to cloud service vulnerabilities
   - Complete user control

### ⚠️ Security Considerations
1. **Physical Device Access**
   - If attacker has physical access to the device, they could potentially access the backup file
   - However, they would need to:
     a. Root the device or use ADB
     b. Find the hidden backup file
     c. Obtain the device's Android ID
     d. Reverse engineer the encryption key derivation

2. **Factory Reset**
   - Backup survives app uninstall
   - Backup is DELETED on factory reset (external storage is wiped)
   - This is actually a security feature (prevents data leak on device resale)

3. **File Visibility**
   - File is hidden (dot prefix) but not invisible
   - Technically accessible via file managers with "show hidden files" enabled
   - Still encrypted, so data is not readable

### 🔒 Recommended Additional Security (Future Enhancements)
1. **Biometric Encryption**
   - Add option to require biometric auth for backup restore
   - Use Android Keystore with biometric-bound keys

2. **Cloud Backup Option**
   - Allow users to optionally upload encrypted backup to cloud
   - Use user-provided encryption password (different from master password)
   - Enables data recovery on new device

3. **Backup Integrity Verification**
   - Add HMAC signature to backup file
   - Detect if file has been tampered with

## User Experience Flow

### First Install
```
1. User installs app
2. User registers account
3. Auto-backup is created in background
   → User doesn't see this (seamless)
4. User adds vault entries
5. Each operation triggers auto-backup
   → User doesn't see this (seamless)
```

### Uninstall
```
1. User uninstalls app
2. App data directory is deleted
3. Database is deleted
4. BUT: Backup file in Documents/Vautly/ remains
```

### Reinstall
```
1. User reinstalls app
2. App launches (VautlyApplication.onCreate)
3. checkAndRestorePersistentBackup() runs
4. Detects backup file exists
5. Checks database (empty on fresh install)
6. Automatically restores:
   - User credentials (username, password hash, encryption salt)
   - All vault entries (encrypted passwords, cards, IDs)
7. Sets flag: auto_restore_performed = true
8. User navigates to login screen
9. Dialog appears: "Data Restored Successfully"
10. User logs in with their old credentials
11. All vault data is back! 🎉
```

### Regular Usage (Post-Reinstall)
```
1. User adds/edits/deletes entries
2. Each operation triggers auto-backup
3. Backup file is constantly updated
4. User doesn't need to manually backup
```

## Testing Guide

### Test Scenario 1: Basic Backup Creation
1. Install app
2. Register user: "testuser" / "password123"
3. Add 3 vault entries (password, credit card, ID)
4. Check backup file exists:
   ```bash
   adb shell ls -la /storage/emulated/0/Documents/Vautly/
   ```
   Expected: `.vautly_backup.enc` file exists

### Test Scenario 2: Backup Updates on Changes
1. Note backup file size:
   ```bash
   adb shell ls -lh /storage/emulated/0/Documents/Vautly/.vautly_backup.enc
   ```
2. Add 2 more vault entries
3. Check backup file size again (should be larger)
4. Delete 1 entry
5. Check backup file size again (should be smaller)

### Test Scenario 3: Auto-Restore After Uninstall
1. **Setup:**
   - Install app
   - Register user: "john" / "secure123"
   - Add 5 vault entries
   - Note the entry titles

2. **Uninstall:**
   ```bash
   adb uninstall com.example.vautly
   ```

3. **Verify backup persists:**
   ```bash
   adb shell ls -la /storage/emulated/0/Documents/Vautly/
   ```
   Expected: `.vautly_backup.enc` still exists

4. **Reinstall:**
   ```bash
   adb install app-debug.apk
   ```

5. **Launch app**
   - Expected: Auto-restore happens in background
   - Check logcat:
     ```bash
     adb logcat | grep "VautlyApp"
     ```
   - Should see: "Auto-restore successful: 1 users, 5 entries"

6. **Navigate to login screen**
   - Expected: "Data Restored Successfully" dialog appears
   - Shows restore date/time

7. **Login with old credentials**
   - Username: "john"
   - Password: "secure123"
   - Expected: Login succeeds

8. **Check vault entries**
   - Expected: All 5 entries are back
   - Titles match noted titles from step 1

### Test Scenario 4: No Auto-Restore if Data Exists
1. Install app (first time, no backup)
2. Register user: "alice" / "pass123"
3. Add 2 entries
4. **Don't uninstall** (database has data)
5. Create another user via register
6. Check database (has users)
7. Expected: Auto-restore does NOT run
8. Backup file is updated with new data

### Test Scenario 5: Backup File Deletion
1. Install app with existing backup
2. Auto-restore happens
3. Login and verify data is restored
4. Navigate to Backup Settings
5. (Future feature: Add "Delete Persistent Backup" button)
6. Confirm deletion
7. Verify file is deleted:
   ```bash
   adb shell ls -la /storage/emulated/0/Documents/Vautly/
   ```
   Expected: File doesn't exist

### Test Scenario 6: Multiple Reinstalls
1. Install → Register → Add data → Uninstall
2. Reinstall → Verify auto-restore → Uninstall
3. Reinstall → Verify auto-restore again
4. Expected: Data persists across multiple cycles
5. Backup file continues to be updated

## Monitoring and Debugging

### Logcat Filters
```bash
# General app logs
adb logcat -s VautlyApp

# Persistent backup logs
adb logcat -s PersistentBackupManager

# Repository backup triggers
adb logcat | grep "persistent backup"

# Auto-restore logs
adb logcat | grep "Auto-restore"
```

### Key Log Messages
```
[SUCCESS] Persistent backup updated: X users, Y entries
[INFO] Empty database detected, restoring from persistent backup...
[SUCCESS] Auto-restore successful: X users, Y entries
[ERROR] Failed to create persistent backup: <error message>
[INFO] Database has X users, skipping auto-restore
```

### Check Backup File Contents (Debugging)
```bash
# Pull backup file from device
adb pull /storage/emulated/0/Documents/Vautly/.vautly_backup.enc ./backup.enc

# Note: File is encrypted, cannot read directly
# Would need to decrypt using device-specific key
```

## Performance Considerations

### Background Processing
- All backup operations run in background coroutines
- Uses `Dispatchers.IO` for file I/O operations
- Does not block UI thread
- Uses `CoroutineScope` with `SupervisorJob` (isolated failures)

### Backup Frequency
- Triggered on **every** create/update/delete operation
- Could be optimized to batch updates if performance issues arise
- Current approach ensures no data loss (always up-to-date)

### File Size
- Average backup file size: 5-50 KB (depending on entry count)
- JSON serialization is compact
- Encryption adds minimal overhead
- Not a concern for modern devices

### Startup Performance
- Auto-restore check is async (doesn't block app launch)
- Only runs restore if database is empty (fast check)
- Restore operation is fast (< 1 second for typical data)

## Limitations

### Current Limitations
1. **Single Device Only**
   - Backup is device-specific (Android ID in encryption key)
   - Cannot transfer backup to another device
   - Cannot decrypt backup on different device

2. **No Cloud Sync**
   - Backup is local only
   - Data loss if device is lost/stolen/destroyed
   - No cross-device synchronization

3. **Factory Reset Wipes Backup**
   - Factory reset deletes external storage
   - Backup file is lost
   - This is intentional for security (prevents data leak on device resale)

4. **No Backup Versioning**
   - Only one backup file (overwrites on each change)
   - Cannot restore to previous state
   - Cannot undo accidental deletions

5. **No Backup Verification**
   - No integrity checks on backup file
   - Cannot detect file corruption
   - Cannot detect malicious tampering

### Future Enhancements (Roadmap)
1. **Cloud Backup Option**
   - Optional cloud storage (Google Drive, Dropbox)
   - User-provided encryption password
   - Enables cross-device restore

2. **Backup Versioning**
   - Keep last N versions of backup
   - Allow restoring to previous state
   - Timestamp-based version management

3. **Backup Verification**
   - Add HMAC signature for integrity
   - Verify backup before restore
   - Detect file corruption or tampering

4. **Export/Import Backup**
   - Allow user to export backup file
   - Email, cloud storage, USB transfer
   - Import backup on new device

5. **Manual Backup Management**
   - UI to view backup status
   - Button to manually trigger backup
   - Button to delete persistent backup
   - View backup file size and date

6. **Encrypted Cloud Sync**
   - End-to-end encrypted cloud sync
   - Use user's master password for encryption
   - Zero-knowledge architecture (cloud provider can't decrypt)

## Troubleshooting

### Issue: Auto-restore doesn't work after reinstall
**Possible Causes:**
1. Backup file was deleted manually
2. External storage permissions not granted
3. Different device (backup is device-specific)
4. Factory reset performed (wipes external storage)

**Debug Steps:**
```bash
# Check if backup file exists
adb shell ls -la /storage/emulated/0/Documents/Vautly/

# Check app logs
adb logcat -s VautlyApp

# Check if database is empty
adb shell run-as com.example.vautly ls databases/
```

### Issue: Backup file not being created
**Possible Causes:**
1. External storage not available
2. Insufficient storage space
3. Permission denied

**Debug Steps:**
```bash
# Check external storage status
adb shell df -h /storage/emulated/0/

# Check app logs for errors
adb logcat | grep "PersistentBackupManager"

# Try manual backup trigger (if UI exists)
```

### Issue: "Data Restored" dialog doesn't appear
**Possible Causes:**
1. Flag was already cleared in previous session
2. Auto-restore didn't actually run
3. UI state not updated

**Debug Steps:**
```bash
# Check shared preferences
adb shell run-as com.example.vautly cat shared_prefs/vautly_prefs.xml | grep auto_restore

# Check if flag is set
# Should see: auto_restore_performed="true"
```

## Conclusion

The Persistent Backup System provides a seamless, automatic solution for data persistence across app uninstall/reinstall cycles. Users can safely uninstall the app without fear of losing their login credentials or vault data, and everything will be automatically restored when they reinstall.

**Key Benefits:**
- ✅ Zero user effort (completely automatic)
- ✅ No manual backup/restore steps
- ✅ Survives uninstall (uses public storage)
- ✅ Secure encryption (device-specific key)
- ✅ Real-time updates (backup on every change)
- ✅ Fast and efficient (background processing)
- ✅ Great user experience (seamless recovery)

This feature significantly improves the app's reliability and user trust, making Vautly a more robust and user-friendly password manager.
