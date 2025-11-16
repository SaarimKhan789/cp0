package com.example.vautly.ui.screens

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.vautly.data.AppDatabase
import com.example.vautly.data.PersistentBackupManager
import com.example.vautly.util.PermissionHelper
import com.example.vautly.viewmodel.AuthState
import com.example.vautly.viewmodel.AuthViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    
    val authState by viewModel.authState.collectAsState()
    
    // Check if auto-restore happened
    val prefs = context.getSharedPreferences("vautly_prefs", Context.MODE_PRIVATE)
    val autoRestorePerformed = prefs.getBoolean("auto_restore_performed", false)
    val autoRestoreTimestamp = prefs.getLong("auto_restore_timestamp", 0)
    
    var showRestoreDialog by remember { mutableStateOf(autoRestorePerformed) }
    var showPermissionDialog by remember { mutableStateOf(false) }
    var backupCheckDone by remember { mutableStateOf(false) }
    
    // Permission launcher for storage read
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        android.util.Log.d("LoginScreen", "============================================")
        android.util.Log.d("LoginScreen", "Permission callback received!")
        android.util.Log.d("LoginScreen", "Permission granted: $isGranted")
        
        if (isGranted) {
            android.util.Log.d("LoginScreen", "✅ User GRANTED storage permission")
            
            // Verify we can actually read now
            val canReadNow = PermissionHelper.hasStorageReadPermission(context)
            android.util.Log.d("LoginScreen", "Permission check after grant: $canReadNow")
            
            if (canReadNow) {
                android.util.Log.d("LoginScreen", "✅ Permission verified, attempting restore...")
                
                // Permission granted, attempt restore
                scope.launch {
                    attemptBackupRestore(context, prefs) { success, message ->
                        android.util.Log.d("LoginScreen", "Restore result: success=$success, message=$message")
                        if (success) {
                            android.util.Log.d("LoginScreen", "✅ Backup restored successfully!")
                            showRestoreDialog = true
                        } else {
                            android.util.Log.e("LoginScreen", "❌ Backup restore failed: $message")
                        }
                    }
                }
            } else {
                android.util.Log.e("LoginScreen", "❌ Permission granted but still can't read!")
            }
        } else {
            android.util.Log.d("LoginScreen", "❌ User DENIED storage permission")
            android.util.Log.d("LoginScreen", "   Backup won't be restored, user can still use app")
        }
        
        android.util.Log.d("LoginScreen", "============================================")
    }
    
    // Check for backup on first launch
    LaunchedEffect(Unit) {
        if (!backupCheckDone && !autoRestorePerformed) {
            // Check if we need to request permission for backup restore
            if (!PermissionHelper.hasStorageReadPermission(context)) {
                // Check if backup exists WITHOUT reading it (just check file existence)
                val hasBackup = checkBackupExistsWithoutReading(context)
                
                if (hasBackup) {
                    // Check if database is empty
                    val database = AppDatabase.getDatabase(context)
                    val userCount = database.userDao().getAllUsers().size
                    
                    if (userCount == 0) {
                        // Show permission request dialog
                        showPermissionDialog = true
                    }
                }
            }
            backupCheckDone = true
        }
    }
    
    // Handle successful login
    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            onLoginSuccess()
            viewModel.resetAuthState()
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to Vautly",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            enabled = authState !is AuthState.Loading
        )
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            enabled = authState !is AuthState.Loading
        )
        
        if (authState is AuthState.Error) {
            Text(
                text = (authState as AuthState.Error).message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
        
        Button(
            onClick = {
                viewModel.login(username, password)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = authState !is AuthState.Loading && username.isNotBlank() && password.isNotBlank()
        ) {
            if (authState is AuthState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Login")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        TextButton(
            onClick = onNavigateToRegister,
            enabled = authState !is AuthState.Loading
        ) {
            Text("Don't have an account? Register")
        }
    }
    
    // Auto-restore notification dialog
    if (showRestoreDialog) {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault())
        val restoreDate = dateFormat.format(Date(autoRestoreTimestamp))
        
        AlertDialog(
            onDismissRequest = {
                showRestoreDialog = false
                // Clear the flag so dialog doesn't show again
                prefs.edit().putBoolean("auto_restore_performed", false).apply()
            },
            icon = {
                Icon(
                    Icons.Default.CloudDone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text("Data Restored Successfully")
            },
            text = {
                Column {
                    Text(
                        "Your vault data has been automatically restored from a previous backup.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Backup date: $restoreDate",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Your login credentials and all vault entries have been recovered.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showRestoreDialog = false
                    prefs.edit().putBoolean("auto_restore_performed", false).apply()
                }) {
                    Text("Got it")
                }
            }
        )
    }
    
    // Permission request dialog
    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = {
                showPermissionDialog = false
            },
            icon = {
                Icon(
                    Icons.Default.CloudDone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text("Restore Your Data?")
            },
            text = {
                Column {
                    Text(
                        "We found a backup of your previous data!",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "To restore your vault entries and login credentials, we need permission to read the backup file.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Your backup is encrypted and securely stored on your device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showPermissionDialog = false
                    permissionLauncher.launch(PermissionHelper.STORAGE_READ_PERMISSION)
                }) {
                    Text("Grant Permission")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPermissionDialog = false
                }) {
                    Text("Skip")
                }
            }
        )
    }
}

/**
 * Checks if backup files exist WITHOUT trying to read them.
 * This avoids permission errors when we haven't requested permission yet.
 */
private fun checkBackupExistsWithoutReading(context: Context): Boolean {
    return try {
        // Check fallback locations (Downloads and Documents)
        // We can check if files exist without reading them
        val fallback1 = java.io.File(
            android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_DOWNLOADS
            ),
            "Vautly/vautly_backup.enc"
        )
        
        val fallback2 = java.io.File(
            android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_DOCUMENTS
            ),
            "Vautly/vautly_backup.enc"
        )
        
        val exists = fallback1.exists() || fallback2.exists()
        
        android.util.Log.d("LoginScreen", "Backup check: fallback1=${fallback1.exists()}, fallback2=${fallback2.exists()}")
        
        exists
    } catch (e: Exception) {
        android.util.Log.e("LoginScreen", "Error checking backup existence", e)
        false
    }
}

/**
 * Attempts to restore from persistent backup.
 */
private suspend fun attemptBackupRestore(
    context: Context,
    prefs: android.content.SharedPreferences,
    onResult: (success: Boolean, message: String) -> Unit
) {
    try {
        val database = AppDatabase.getDatabase(context)
        val userCount = database.userDao().getAllUsers().size
        
        if (userCount == 0) {
            val (success, message) = PersistentBackupManager.restoreFromBackup(
                context,
                database
            )
            
            if (success) {
                // Mark that auto-restore happened
                prefs.edit()
                    .putBoolean("auto_restore_performed", true)
                    .putLong("auto_restore_timestamp", System.currentTimeMillis())
                    .apply()
            }
            
            onResult(success, message)
        }
    } catch (e: Exception) {
        onResult(false, "Error: ${e.message}")
    }
}
