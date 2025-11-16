package com.example.vautly.ui.screens

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.vautly.util.MediaStoreBackupHelper
import com.example.vautly.viewmodel.AuthViewModel
import com.example.vautly.viewmodel.VaultViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    vaultViewModel: VaultViewModel,
    unifiedVaultViewModel: com.example.vautly.viewmodel.UnifiedVaultViewModel,
    onNavigateToVault: () -> Unit,
    onNavigateToUnifiedVault: () -> Unit,
    onNavigateToPasswordGenerator: () -> Unit,
    onNavigateToBackupSettings: () -> Unit = {},
    onLogout: () -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val entryCount by vaultViewModel.entryCount.collectAsState()
    val entryStats by unifiedVaultViewModel.entryStats.collectAsState()
    
    val context = LocalContext.current
    var showBackupLocationDialog by remember { mutableStateOf(false) }
    
    // Check if we should show backup location setup on Android 13+
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val prefs = context.getSharedPreferences("vautly_prefs", android.content.Context.MODE_PRIVATE)
            val hasShownDialog = prefs.getBoolean("backup_location_dialog_shown", false)
            val mediaStoreHelper = MediaStoreBackupHelper(context)
            
            // Show dialog if not shown before AND location not configured
            if (!hasShownDialog && !mediaStoreHelper.isLocationConfigured()) {
                showBackupLocationDialog = true
                prefs.edit().putBoolean("backup_location_dialog_shown", true).apply()
            }
        }
    }
    
    // Folder picker launcher
    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            try {
                val mediaStoreHelper = MediaStoreBackupHelper(context)
                mediaStoreHelper.saveBackupLocation(it)
                showBackupLocationDialog = false
            } catch (e: Exception) {
                // Handle error silently, user can configure later in Settings
            }
        }
    }
    
    // Backup location setup dialog
    if (showBackupLocationDialog) {
        AlertDialog(
            onDismissRequest = { showBackupLocationDialog = false },
            icon = {
                Icon(Icons.Default.FolderOpen, contentDescription = null)
            },
            title = {
                Text("Protect Your Data")
            },
            text = {
                Column {
                    Text(
                        text = "Would you like to configure a backup location that survives app uninstall?",
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Text(
                        text = "✅ Backups survive uninstall\n" +
                               "✅ Choose any folder (Downloads, Documents, etc.)\n" +
                               "✅ No cloud upload - stays on your device",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mediaStoreHelper = MediaStoreBackupHelper(context)
                        val intent = mediaStoreHelper.createFolderPickerIntent()
                        folderPickerLauncher.launch(null)
                    }
                ) {
                    Text("Choose Location")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBackupLocationDialog = false }) {
                    Text("Skip")
                }
            }
        )
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "Welcome!",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        currentUser?.let { user ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "User Information",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Divider(modifier = Modifier.padding(bottom = 8.dp))
                    
                    Text(
                        text = "Username: ${user.username}",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    
                    Text(
                        text = "User ID: ${user.id}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    
                    val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                    Text(
                        text = "Account Created: ${dateFormat.format(Date(user.createdAt))}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Secure Vault",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Divider(modifier = Modifier.padding(bottom = 12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        VaultStatItem("🔑", "Passwords", entryStats.passwords)
                        VaultStatItem("💳", "Cards", entryStats.creditCards)
                        VaultStatItem("🪪", "IDs", entryStats.ids)
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Total: ${entryStats.total} items",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    Button(
                        onClick = onNavigateToUnifiedVault,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Open Vault",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Secure Vault")
                    }
                }
            }
            
            // Backup Status Card (Android 13+ only)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val mediaStoreHelper = remember { MediaStoreBackupHelper(context) }
                val isConfigured = remember { mutableStateOf(mediaStoreHelper.isLocationConfigured()) }
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isConfigured.value) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isConfigured.value) "✅" else "⚠️",
                                    style = MaterialTheme.typography.headlineSmall,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Column {
                                    Text(
                                        text = "Backup Protection",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isConfigured.value) "Configured" else "Not configured",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(onClick = onNavigateToBackupSettings) {
                                Icon(Icons.Default.Backup, "Backup Settings")
                            }
                        }
                        
                        if (!isConfigured.value) {
                            Divider(modifier = Modifier.padding(vertical = 12.dp))
                            Text(
                                text = "⚠️ Backups won't survive uninstall without configuration",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Button(
                                onClick = {
                                    val intent = mediaStoreHelper.createFolderPickerIntent()
                                    folderPickerLauncher.launch(null)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Configure Now")
                            }
                        }
                    }
                }
            }
            
            // Password Generator Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = "🔐",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "Password Generator",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    
                    Text(
                        text = "Create strong, random passwords with customizable options",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    Button(
                        onClick = onNavigateToPasswordGenerator,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Password Generator",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate Password")
                    }
                }
            }
            
            // Backup & Restore Card
            Card(
                onClick = onNavigateToBackupSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = "💾",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "Backup & Restore",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    
                    Text(
                        text = "Keep your data safe with local and cloud backups",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Backup,
                            contentDescription = "Backup Settings",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Manage Backups",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "🔒 Your password is securely stored as a hash!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = {
                authViewModel.logout()
                vaultViewModel.clearVault()
                unifiedVaultViewModel.clearVault()
                onLogout()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Logout")
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun VaultStatItem(icon: String, label: String, count: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = icon,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}
