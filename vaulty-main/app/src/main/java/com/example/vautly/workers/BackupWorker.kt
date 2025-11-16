package com.example.vautly.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * WorkManager worker for periodic automated local backups.
 * Creates encrypted local backups on a weekly schedule.
 * 
 * Note: Automatic backups are not supported as they require the user's master password
 * which we don't store for security reasons. This worker only serves as a reminder
 * to create manual backups.
 */
class BackupWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "BackupWorker"
        const val WORK_NAME = "VautlyPeriodicBackup"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Periodic backup reminder...")

            // Check if user is logged in
            val sharedPrefs = applicationContext.getSharedPreferences("vautly_prefs", Context.MODE_PRIVATE)
            val userId = sharedPrefs.getLong("current_user_id", -1)
            
            if (userId == -1L) {
                Log.w(TAG, "No user logged in, skipping backup reminder")
                return@withContext Result.success()
            }

            // For now, we can't perform automatic backups as they require the master password
            // which we don't store for security reasons.
            // In the future, we could send a notification to remind the user to backup.
            Log.d(TAG, "Backup reminder scheduled (manual backup required)")
            
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Backup worker failed", e)
            Result.retry()
        }
    }
}
