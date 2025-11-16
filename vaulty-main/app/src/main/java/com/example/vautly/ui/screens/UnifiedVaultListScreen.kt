package com.example.vautly.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.vautly.data.DecryptedVaultEntry
import com.example.vautly.data.EntryType
import com.example.vautly.viewmodel.UnifiedVaultViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedVaultListScreen(
    unifiedVaultViewModel: UnifiedVaultViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToAddPassword: () -> Unit,
    onNavigateToAddCreditCard: () -> Unit,
    onNavigateToAddIdDocument: () -> Unit,
    onNavigateToDetail: (Long, EntryType) -> Unit
) {
    val decryptedEntries by unifiedVaultViewModel.decryptedEntries.collectAsState()
    val isLoading by unifiedVaultViewModel.isLoading.collectAsState()
    val errorMessage by unifiedVaultViewModel.errorMessage.collectAsState()
    
    var selectedFilter by remember { mutableStateOf<EntryType?>(null) }
    var showAddMenu by remember { mutableStateOf(false) }
    
    // Filter entries based on selected type
    val filteredEntries = if (selectedFilter == null) {
        decryptedEntries
    } else {
        decryptedEntries.filter { entry ->
            when (selectedFilter) {
                EntryType.PASSWORD -> entry is DecryptedVaultEntry.Password
                EntryType.CREDIT_CARD -> entry is DecryptedVaultEntry.CreditCard
                EntryType.ID_DOCUMENT -> entry is DecryptedVaultEntry.IdDocument
                null -> true
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Secure Vault") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddMenu = true }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Entry")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Filter chips - horizontally scrollable
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null },
                    label = { Text("All (${decryptedEntries.size})") }
                )
                
                FilterChip(
                    selected = selectedFilter == EntryType.PASSWORD,
                    onClick = { selectedFilter = EntryType.PASSWORD },
                    label = { 
                        Text("🔑 Passwords (${decryptedEntries.count { it is DecryptedVaultEntry.Password }})")
                    }
                )
                
                FilterChip(
                    selected = selectedFilter == EntryType.CREDIT_CARD,
                    onClick = { selectedFilter = EntryType.CREDIT_CARD },
                    label = { 
                        Text("💳 Cards (${decryptedEntries.count { it is DecryptedVaultEntry.CreditCard }})")
                    }
                )
                
                FilterChip(
                    selected = selectedFilter == EntryType.ID_DOCUMENT,
                    onClick = { selectedFilter = EntryType.ID_DOCUMENT },
                    label = { 
                        Text("🪪 IDs (${decryptedEntries.count { it is DecryptedVaultEntry.IdDocument }})")
                    }
                )
            }
            
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                errorMessage != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = errorMessage ?: "Unknown error",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                filteredEntries.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (selectedFilter == null) "No entries yet" else "No entries",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap + to add",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredEntries, key = { it.id }) { entry ->
                            VaultEntryCard(
                                entry = entry,
                                onClick = { onNavigateToDetail(entry.id, entry.type) }
                            )
                        }
                    }
                }
            }
        }
        
        // Add menu dropdown
        DropdownMenu(
            expanded = showAddMenu,
            onDismissRequest = { showAddMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text("🔑 Add Password") },
                onClick = {
                    showAddMenu = false
                    onNavigateToAddPassword()
                }
            )
            DropdownMenuItem(
                text = { Text("💳 Add Credit Card") },
                onClick = {
                    showAddMenu = false
                    onNavigateToAddCreditCard()
                }
            )
            DropdownMenuItem(
                text = { Text("🪪 Add ID Document") },
                onClick = {
                    showAddMenu = false
                    onNavigateToAddIdDocument()
                }
            )
        }
    }
}

@Composable
fun VaultEntryCard(entry: DecryptedVaultEntry, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            when (entry) {
                is DecryptedVaultEntry.Password -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔑",
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        Column {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = entry.data.username,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            entry.data.website?.let { website ->
                                Text(
                                    text = website,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                is DecryptedVaultEntry.CreditCard -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "💳",
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        Column {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = entry.data.cardholderName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "•••• ${entry.data.cardNumber.takeLast(4)} • ${entry.data.cardType}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                is DecryptedVaultEntry.IdDocument -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🪪",
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        Column {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = entry.data.documentType,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = entry.data.fullName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
