package com.example.vautly.util

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.vautly.workers.BackupWorker
import java.util.concurrent.TimeUnit

/**
 * Utility class for managing local backup operations.
 */
object BackupHelper {
    private const val TAG = "BackupHelper"

    /**
     * Schedules weekly automatic backup reminders using WorkManager.
     * Note: Automatic backups require the user's master password which we don't store.
     * This serves as a reminder system for users to create manual backups.
     * 
     * @param enableAutoBackup If true, schedules weekly backup reminders. If false, cancels scheduled work.
     */
    fun scheduleAutoBackup(context: Context, enableAutoBackup: Boolean) {
        val workManager = WorkManager.getInstance(context)

        if (enableAutoBackup) {
            // Define constraints for backup work
            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(true) // Only run when battery is not low
                .setRequiresStorageNotLow(true) // Only run when storage is sufficient
                .setRequiresDeviceIdle(false) // Can run even when device is in use
                .setRequiresCharging(false) // Don't require charging
                .build()

            // Create weekly periodic work request
            val backupWorkRequest = PeriodicWorkRequestBuilder<BackupWorker>(
                repeatInterval = 7,
                repeatIntervalTimeUnit = TimeUnit.DAYS,
                flexTimeInterval = 1, // Allow 1 day of flexibility
                flexTimeIntervalUnit = TimeUnit.DAYS
            )
                .setConstraints(constraints)
                .addTag(BackupWorker.WORK_NAME)
                .build()

            // Schedule the work (replace existing if any)
            workManager.enqueueUniquePeriodicWork(
                BackupWorker.WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                backupWorkRequest
            )

            Log.d(TAG, "Weekly auto-backup reminder scheduled")
        } else {
            // Cancel scheduled backup work
            workManager.cancelUniqueWork(BackupWorker.WORK_NAME)
            Log.d(TAG, "Auto-backup reminder cancelled")
        }
    }

    /**
     * Checks if auto-backup is currently scheduled.
     */
    fun isAutoBackupScheduled(context: Context): Boolean {
        return try {
            val workManager = WorkManager.getInstance(context)
            val workInfos = workManager.getWorkInfosForUniqueWork(BackupWorker.WORK_NAME).get()
            workInfos.any { !it.state.isFinished }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking auto-backup status", e)
            false
        }
    }

    /**
     * Gets the next scheduled backup time in milliseconds.
     * Returns null if no backup is scheduled.
     */
    fun getNextBackupTime(context: Context): Long? {
        return try {
            val workManager = WorkManager.getInstance(context)
            val workInfos = workManager.getWorkInfosForUniqueWork(BackupWorker.WORK_NAME).get()
            val activeWork = workInfos.firstOrNull { !it.state.isFinished }
            activeWork?.nextScheduleTimeMillis
        } catch (e: Exception) {
            Log.e(TAG, "Error getting next backup time", e)
            null
        }
    }

    /**
     * Formats file size in bytes to human-readable format.
     */
    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
            else -> "${bytes / (1024 * 1024 * 1024)} GB"
        }
    }

    /**
     * Formats timestamp to relative time string.
     */
    fun formatRelativeTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        return when {
            diff < TimeUnit.MINUTES.toMillis(1) -> "Just now"
            diff < TimeUnit.HOURS.toMillis(1) -> "${diff / TimeUnit.MINUTES.toMillis(1)} minutes ago"
            diff < TimeUnit.DAYS.toMillis(1) -> "${diff / TimeUnit.HOURS.toMillis(1)} hours ago"
            diff < TimeUnit.DAYS.toMillis(7) -> "${diff / TimeUnit.DAYS.toMillis(1)} days ago"
            else -> "${diff / TimeUnit.DAYS.toMillis(7)} weeks ago"
        }
    }
}
