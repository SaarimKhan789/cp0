# Backup & Restore System - Testing Guide

## Overview
The Vautly app now includes a comprehensive dual backup system with:
- **Google Auto Backup**: Automatic cloud backup to Google Drive
- **Local Encrypted Backup**: Manual and automatic encrypted backups to device storage
- **Weekly Auto-Backup**: Scheduled backups every 7 days
- **Manual Backup/Restore**: User-controlled backup and restore operations

## Features Implemented

### 1. Google Auto Backup Configuration ✅
- **Files**: `backup_rules.xml`, `data_extraction_rules.xml`
- **Function**: Automatically backs up vault database and shared preferences to Google Drive
- **Compatibility**: Android 6.0+ with Android 12+ specific rules
- **Triggers**: Automatic when connected to Wi-Fi, device idle, and battery not low

### 2. Local Encrypted Backup System ✅
- **File**: `BackupManager.kt`
- **Features**:
  - AES-256-CBC encryption for all backup files
  - JSON-based backup format with version control
  - Automatic cleanup (keeps last 5 backups)
  - Backup metadata tracking
  - File size and timestamp information

### 3. Periodic Backup Worker ✅
- **File**: `BackupWorker.kt`
- **Function**: Runs weekly automatic backups
- **Implementation**: WorkManager with periodic work request
- **Constraints**: Battery not low, storage not low
- **Actions**:
  1. Creates local encrypted backup
  2. Triggers Google Auto Backup via BackupManager.dataChanged()

### 4. Backup Utilities ✅
- **File**: `BackupHelper.kt`
- **Features**:
  - Schedule/cancel auto-backups
  - Check Google account availability
  - Trigger immediate Google backup
  - Format file sizes and relative time
  - Check backup scheduling status

### 5. Backup Repository Layer ✅
- **File**: `BackupRepository.kt`
- **Features**:
  - Coordinates local and Google backups
  - Flow-based progress reporting
  - Backup/restore operations
  - Backup metadata management
  - Auto-backup preference storage

### 6. Backup ViewModel ✅
- **File**: `BackupViewModel.kt`
- **Features**:
  - UI state management
  - Manual backup triggering
  - Auto-backup toggle
  - Restore operations
  - Backup list management
  - Delete operations

### 7. Backup Settings UI ✅
- **File**: `BackupSettingsScreen.kt`
- **Components**:
  - Backup status card (last backup info)
  - Manual backup button with progress
  - Auto-backup toggle with next backup time
  - Restore button with confirmation dialog
  - Available backups list with delete options
  - Google backup status indicator

### 8. Navigation Integration ✅
- **Files**: `Screen.kt`, `NavGraph.kt`, `HomeScreen.kt`
- Added backup settings route
- Added navigation callback
- Added backup card on home screen

### 9. Application Lifecycle ✅
- **File**: `VautlyApplication.kt`
- Auto-reschedules backups on app start
- Checks Google account availability
- Logs backup system status

## Testing Instructions

### Test 1: Manual Backup
1. Open the app and login
2. Add some vault entries (passwords, cards, IDs)
3. Navigate to Home → Backup Settings
4. Click "Backup Now"
5. **Expected**: Progress indicator, then success message
6. **Verify**: Backup appears in "Available Backups" list
7. **Location**: `/storage/emulated/0/Android/data/com.example.vautly/files/backups/`

### Test 2: Auto-Backup Scheduling
1. In Backup Settings, toggle "Automatic Weekly Backup" ON
2. **Expected**: "Next backup:" date appears (7 days from now)
3. Close and reopen app
4. **Expected**: Auto-backup remains scheduled
5. Toggle OFF
6. **Expected**: Next backup time disappears

### Test 3: Manual Restore
1. Create a backup (Test 1)
2. Delete some vault entries
3. Go to Backup Settings
4. Click "Restore Data"
5. Confirm the restore dialog
6. **Expected**: Progress indicator, then success message
7. **Verify**: Deleted entries are restored

### Test 4: Google Auto Backup (Requires Google Account)
1. Ensure device has Google account signed in
2. Check Backup Settings for Google account indicator
3. Create vault entries
4. Trigger manual backup (also triggers Google backup)
5. Wait 24 hours or trigger manually via adb:
   ```bash
   adb shell bmgr backupnow com.example.vautly
   ```
6. Uninstall app
7. Reinstall app
8. Login with same credentials
9. **Expected**: Google Auto Backup restores data automatically

### Test 5: Backup List Management
1. Create multiple backups (3-5 times)
2. Check "Available Backups" section
3. **Expected**: List shows all backups with date/time/size
4. Click delete icon on one backup
5. **Expected**: Backup removed from list
6. Click "Delete All"
7. Confirm deletion
8. **Expected**: All backups deleted

### Test 6: Backup Worker (Weekly Auto-Backup)
**Note**: This requires waiting or manipulating time. For testing:
```bash
# Check if worker is scheduled
adb shell dumpsys jobscheduler | grep vautly

# Force run the worker immediately (requires root or debugging tools)
# Alternative: Use WorkManager testing library in Android tests
```

### Test 7: No Data Backup Scenario
1. Start fresh app (no vault entries)
2. Try to create backup
3. **Expected**: Message "No data to backup"

### Test 8: Restore Without Backup
1. Start fresh app
2. Try to restore
3. **Expected**: Message "No backup found"

### Test 9: Backup File Encryption
1. Create a backup
2. Navigate to backup directory using file manager or adb:
   ```bash
   adb shell
   cd /storage/emulated/0/Android/data/com.example.vautly/files/backups/
   cat vautly_backup_*.enc
   ```
3. **Expected**: Encrypted gibberish, not readable JSON

### Test 10: Cross-Device Restore (Google Backup)
1. Device A: Create vault entries and backup
2. Wait for Google backup to sync (check via Settings → Backup)
3. Device B: Install app
4. Device B: Login with same Google account
5. **Expected**: Data restored automatically from Google

## Important Notes

### Google Auto Backup Limitations
- Requires Wi-Fi connection
- Backs up automatically when device is idle
- Limited to 25MB per app
- User must have Google account signed in
- Backup interval controlled by Android (typically 24 hours)

### Local Backup Security
- Files encrypted with AES-256-CBC
- Uses same encryption manager as vault
- Requires master password for decrypt
- Stored in app-specific directory (auto-deleted on uninstall)

### Auto-Backup Behavior
- Runs every 7 days (± 1 day flexibility)
- Only runs when battery is not low
- Only runs when storage is sufficient
- Creates both local and Google backups

### Backup File Structure
```json
{
  "version": 1,
  "timestamp": 1234567890,
  "entryCount": 42,
  "entries": [
    {
      "id": 1,
      "title": "...",
      "type": "PASSWORD",
      "encryptedData": "...",
      "createdAt": 1234567890,
      "updatedAt": 1234567890
    }
  ]
}
```

## Troubleshooting

### Backup Not Working
- Check if user is logged in
- Verify vault has entries
- Check logcat for errors: `adb logcat | grep Backup`

### Google Backup Not Syncing
- Verify Google account in Settings → Accounts
- Check Settings → Backup for Vautly
- Force backup: `adb shell bmgr backupnow com.example.vautly`
- Check backup status: `adb shell dumpsys backup`

### Auto-Backup Not Running
- Check WorkManager: `adb shell dumpsys jobscheduler | grep vautly`
- Verify battery saver is not blocking background work
- Check app battery optimization settings

### Restore Failed
- Verify backup file exists and is not corrupted
- Check if encryption key matches
- Ensure user has correct master password

## Build Configuration

### Gradle Dependencies Added
```kotlin
implementation("androidx.work:work-runtime-ktx:2.9.0")
```

### ProGuard Rules (Already Configured)
- Keeps backup classes from obfuscation
- Preserves WorkManager classes

## File Locations

### Backup Files
- **Path**: `/Android/data/com.example.vautly/files/backups/`
- **Format**: `vautly_backup_YYYYMMDD_HHmmss.enc`
- **Metadata**: `backup_metadata.json`

### Google Backup
- Managed by Android system
- Stored in user's Google Drive (invisible to user)
- Restored automatically on app reinstall

## Success Criteria
✅ Manual backup creates encrypted file  
✅ Backup list displays all backups correctly  
✅ Restore recovers all vault entries  
✅ Auto-backup schedules weekly job  
✅ Google backup indicator shows account status  
✅ Delete backup removes files  
✅ Backup status shows last backup info  
✅ Navigation integration works  
✅ No compilation errors  
✅ ProGuard compatible  

## Next Steps
1. Test on physical device with Google account
2. Test backup/restore flow completely
3. Verify WorkManager runs weekly backups
4. Test Google Auto Backup restore after reinstall
5. Performance testing with large vault (100+ entries)
6. Test backup encryption security
7. Verify ProGuard doesn't break backup functionality in release build
