package com.example.vautly.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.vautly.data.DecryptedVaultEntry
import com.example.vautly.viewmodel.UnifiedVaultViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdDocumentDetailScreen(
    navController: NavController,
    unifiedVaultViewModel: UnifiedVaultViewModel,
    entryId: Long
) {
    var entry by remember { mutableStateOf<DecryptedVaultEntry.IdDocument?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // Load entry
    LaunchedEffect(entryId) {
        val result = unifiedVaultViewModel.getEntry(entryId)
        result.onSuccess { decryptedEntry ->
            if (decryptedEntry is DecryptedVaultEntry.IdDocument) {
                entry = decryptedEntry
                isLoading = false
            }
        }.onFailure {
            isLoading = false
            navController.popBackStack()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ID Document Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        navController.navigate(
                            com.example.vautly.navigation.Screen.EditIdDocument.createRoute(entryId)
                        )
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            entry?.let { idEntry ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "🪪",
                                style = MaterialTheme.typography.displaySmall
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = idEntry.title,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = idEntry.data.documentType,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Document Number
                    DetailField(
                        label = "Document Number",
                        value = idEntry.data.documentNumber,
                        onCopy = {
                            clipboardManager.setText(AnnotatedString(idEntry.data.documentNumber))
                            scope.launch {
                                snackbarHostState.showSnackbar("Document number copied")
                            }
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Full Name
                    DetailField(
                        label = "Full Name",
                        value = idEntry.data.fullName,
                        onCopy = {
                            clipboardManager.setText(AnnotatedString(idEntry.data.fullName))
                            scope.launch {
                                snackbarHostState.showSnackbar("Name copied")
                            }
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Date of Birth
                    idEntry.data.dateOfBirth?.let { dob ->
                        DetailField(
                            label = "Date of Birth",
                            value = dob,
                            onCopy = {
                                clipboardManager.setText(AnnotatedString(dob))
                                scope.launch {
                                    snackbarHostState.showSnackbar("Date of birth copied")
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    
                    // Issue Date
                    idEntry.data.issueDate?.let { issueDate ->
                        DetailField(
                            label = "Issue Date",
                            value = issueDate,
                            onCopy = {
                                clipboardManager.setText(AnnotatedString(issueDate))
                                scope.launch {
                                    snackbarHostState.showSnackbar("Issue date copied")
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    
                    // Expiry Date
                    idEntry.data.expiryDate?.let { expiryDate ->
                        DetailField(
                            label = "Expiry Date",
                            value = expiryDate,
                            onCopy = {
                                clipboardManager.setText(AnnotatedString(expiryDate))
                                scope.launch {
                                    snackbarHostState.showSnackbar("Expiry date copied")
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    
                    // Issuing Country
                    idEntry.data.issuingCountry?.let { country ->
                        DetailField(
                            label = "Issuing Country",
                            value = country,
                            onCopy = {
                                clipboardManager.setText(AnnotatedString(country))
                                scope.launch {
                                    snackbarHostState.showSnackbar("Country copied")
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    
                    // Issuing Authority
                    idEntry.data.issuingAuthority?.let { authority ->
                        DetailField(
                            label = "Issuing Authority",
                            value = authority,
                            onCopy = {
                                clipboardManager.setText(AnnotatedString(authority))
                                scope.launch {
                                    snackbarHostState.showSnackbar("Authority copied")
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    
                    // Notes
                    idEntry.notes?.let { notes ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "Notes",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = notes,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    
                    // Metadata
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Created: ${java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(idEntry.createdAt))}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (idEntry.updatedAt != idEntry.createdAt) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Updated: ${java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(idEntry.updatedAt))}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // Delete confirmation dialog
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete ID Document?") },
                text = { Text("Are you sure you want to delete this ID document? This action cannot be undone.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            unifiedVaultViewModel.deleteEntry(entryId)
                            showDeleteDialog = false
                            navController.popBackStack()
                        }
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
