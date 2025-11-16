package com.example.vautly.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.vautly.viewmodel.VaultState
import com.example.vautly.viewmodel.VaultViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditEntryScreen(
    vaultViewModel: VaultViewModel,
    entryId: Long? = null,
    onNavigateBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoaded by remember { mutableStateOf(entryId == null) } // true for add mode, false for edit mode until loaded
    var hasNavigated by remember { mutableStateOf(false) }
    
    val vaultState by vaultViewModel.vaultState.collectAsState()
    val isEditMode = entryId != null
    
    // Load existing entry if editing
    LaunchedEffect(entryId) {
        if (entryId != null && !isLoaded) {
            val result = vaultViewModel.getPasswordEntry(entryId)
            result.onSuccess { entry ->
                title = entry.title
                username = entry.username
                password = entry.password
                website = entry.website ?: ""
                notes = entry.notes ?: ""
                isLoaded = true
            }
        }
    }
    
    // Handle successful save - navigate back to vault list
    LaunchedEffect(vaultState) {
        if (vaultState is VaultState.Success && !hasNavigated) {
            hasNavigated = true
            vaultViewModel.resetVaultState()
            onNavigateBack()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Password" else "Add Password") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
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
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = vaultState !is VaultState.Loading
            )
            
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username/Email *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = vaultState !is VaultState.Loading
            )
            
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password *") },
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
                    .padding(bottom = 16.dp),
                enabled = vaultState !is VaultState.Loading
            )
            
            OutlinedTextField(
                value = website,
                onValueChange = { website = it },
                label = { Text("Website/URL") },
                singleLine = true,
                placeholder = { Text("https://example.com") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = vaultState !is VaultState.Loading
            )
            
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                minLines = 3,
                maxLines = 5,
                placeholder = { Text("Additional information...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                enabled = vaultState !is VaultState.Loading
            )
            
            if (vaultState is VaultState.Error) {
                Text(
                    text = (vaultState as VaultState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
            
            Button(
                onClick = {
                    if (isEditMode && entryId != null) {
                        vaultViewModel.updatePasswordEntry(
                            entryId = entryId,
                            title = title,
                            username = username,
                            password = password,
                            website = website.ifBlank { null },
                            notes = notes.ifBlank { null }
                        )
                    } else {
                        vaultViewModel.addPasswordEntry(
                            title = title,
                            username = username,
                            password = password,
                            website = website.ifBlank { null },
                            notes = notes.ifBlank { null }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = vaultState !is VaultState.Loading &&
                        title.isNotBlank() &&
                        username.isNotBlank() &&
                        password.isNotBlank()
            ) {
                if (vaultState is VaultState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (isEditMode) "Update Password" else "Save Password")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "* Required fields",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
