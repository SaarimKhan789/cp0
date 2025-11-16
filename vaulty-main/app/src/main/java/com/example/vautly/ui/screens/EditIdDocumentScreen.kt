package com.example.vautly.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.vautly.data.DecryptedVaultEntry
import com.example.vautly.viewmodel.UnifiedVaultViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditIdDocumentScreen(
    navController: NavController,
    unifiedVaultViewModel: UnifiedVaultViewModel,
    entryId: Long
) {
    var title by remember { mutableStateOf("") }
    var documentType by remember { mutableStateOf("Passport") }
    var documentNumber by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("") }
    var issueDate by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var issuingAuthority by remember { mutableStateOf("") }
    var issuingCountry by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var isLoaded by remember { mutableStateOf(false) }
    
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    val documentTypes = listOf(
        "Passport",
        "Driver's License",
        "National ID",
        "Social Security Card",
        "Birth Certificate",
        "Other"
    )
    var expandedDocType by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    
    // Load existing entry
    LaunchedEffect(entryId) {
        val result = unifiedVaultViewModel.getEntry(entryId)
        result.onSuccess { decryptedEntry ->
            if (decryptedEntry is DecryptedVaultEntry.IdDocument) {
                title = decryptedEntry.title
                documentType = decryptedEntry.data.documentType
                documentNumber = decryptedEntry.data.documentNumber
                fullName = decryptedEntry.data.fullName
                dateOfBirth = decryptedEntry.data.dateOfBirth ?: ""
                issueDate = decryptedEntry.data.issueDate ?: ""
                expiryDate = decryptedEntry.data.expiryDate ?: ""
                issuingAuthority = decryptedEntry.data.issuingAuthority ?: ""
                issuingCountry = decryptedEntry.data.issuingCountry ?: ""
                notes = decryptedEntry.notes ?: ""
                isLoaded = true
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit ID Document") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (!isLoaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                ExposedDropdownMenuBox(
                    expanded = expandedDocType,
                    onExpandedChange = { expandedDocType = !expandedDocType }
                ) {
                    OutlinedTextField(
                        value = documentType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Document Type *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDocType) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    
                    ExposedDropdownMenu(
                        expanded = expandedDocType,
                        onDismissRequest = { expandedDocType = false }
                    ) {
                        documentTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    documentType = type
                                    expandedDocType = false
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = documentNumber,
                    onValueChange = { documentNumber = it },
                    label = { Text("Document Number *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = dateOfBirth,
                    onValueChange = { dateOfBirth = it },
                    label = { Text("Date of Birth") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("DD/MM/YYYY or MM/DD/YYYY") }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = issueDate,
                    onValueChange = { issueDate = it },
                    label = { Text("Issue Date") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("DD/MM/YYYY or MM/DD/YYYY") }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = expiryDate,
                    onValueChange = { expiryDate = it },
                    label = { Text("Expiry Date") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("DD/MM/YYYY or MM/DD/YYYY") }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = issuingAuthority,
                    onValueChange = { issuingAuthority = it },
                    label = { Text("Issuing Authority") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = issuingCountry,
                    onValueChange = { issuingCountry = it },
                    label = { Text("Country") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4
                )
                
                if (showError) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = {
                        when {
                            title.isBlank() -> {
                                errorMessage = "Please enter a title"
                                showError = true
                            }
                            documentNumber.isBlank() -> {
                                errorMessage = "Please enter document number"
                                showError = true
                            }
                            fullName.isBlank() -> {
                                errorMessage = "Please enter full name"
                                showError = true
                            }
                            else -> {
                                showError = false
                                scope.launch {
                                    unifiedVaultViewModel.updateIdDocumentEntry(
                                        entryId = entryId,
                                        title = title,
                                        documentType = documentType,
                                        documentNumber = documentNumber,
                                        fullName = fullName,
                                        dateOfBirth = dateOfBirth.ifBlank { null },
                                        issueDate = issueDate.ifBlank { null },
                                        expiryDate = expiryDate.ifBlank { null },
                                        issuingAuthority = issuingAuthority.ifBlank { null },
                                        issuingCountry = issuingCountry.ifBlank { null },
                                        notes = notes.ifBlank { null }
                                    )
                                    navController.popBackStack()
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Update ID Document")
                }
            }
        }
    }
}
