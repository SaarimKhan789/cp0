package com.example.vautly.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.vautly.data.DecryptedVaultEntry
import com.example.vautly.viewmodel.UnifiedVaultViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCreditCardScreen(
    navController: NavController,
    unifiedVaultViewModel: UnifiedVaultViewModel,
    entryId: Long
) {
    var title by remember { mutableStateOf("") }
    var cardholderName by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var expiryMonth by remember { mutableStateOf("") }
    var expiryYear by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var cardType by remember { mutableStateOf("Visa") }
    var billingAddress by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var isLoaded by remember { mutableStateOf(false) }
    
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    val cardTypes = listOf("Visa", "MasterCard", "American Express", "Discover", "Other")
    var expandedCardType by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    
    // Load existing entry
    LaunchedEffect(entryId) {
        val result = unifiedVaultViewModel.getEntry(entryId)
        result.onSuccess { decryptedEntry ->
            if (decryptedEntry is DecryptedVaultEntry.CreditCard) {
                title = decryptedEntry.title
                cardholderName = decryptedEntry.data.cardholderName
                cardNumber = decryptedEntry.data.cardNumber
                expiryMonth = decryptedEntry.data.expiryMonth
                expiryYear = decryptedEntry.data.expiryYear
                cvv = decryptedEntry.data.cvv
                cardType = decryptedEntry.data.cardType ?: "Visa"
                billingAddress = decryptedEntry.data.billingAddress ?: ""
                notes = decryptedEntry.notes ?: ""
                isLoaded = true
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Credit Card") },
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
                
                OutlinedTextField(
                    value = cardholderName,
                    onValueChange = { cardholderName = it },
                    label = { Text("Cardholder Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = cardNumber,
                    onValueChange = { 
                        if (it.replace(" ", "").all { char -> char.isDigit() } && it.length <= 19) {
                            cardNumber = it
                        }
                    },
                    label = { Text("Card Number *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = expiryMonth,
                        onValueChange = { 
                            if (it.all { char -> char.isDigit() } && it.length <= 2) {
                                val month = it.toIntOrNull()
                                if (month == null || month in 1..12) {
                                    expiryMonth = it
                                }
                            }
                        },
                        label = { Text("Month *") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("MM") }
                    )
                    
                    OutlinedTextField(
                        value = expiryYear,
                        onValueChange = { 
                            if (it.all { char -> char.isDigit() } && it.length <= 4) {
                                expiryYear = it
                            }
                        },
                        label = { Text("Year *") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("YYYY") }
                    )
                    
                    OutlinedTextField(
                        value = cvv,
                        onValueChange = { 
                            if (it.all { char -> char.isDigit() } && it.length <= 4) {
                                cvv = it
                            }
                        },
                        label = { Text("CVV *") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                ExposedDropdownMenuBox(
                    expanded = expandedCardType,
                    onExpandedChange = { expandedCardType = !expandedCardType }
                ) {
                    OutlinedTextField(
                        value = cardType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Card Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCardType) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    
                    ExposedDropdownMenu(
                        expanded = expandedCardType,
                        onDismissRequest = { expandedCardType = false }
                    ) {
                        cardTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    cardType = type
                                    expandedCardType = false
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = billingAddress,
                    onValueChange = { billingAddress = it },
                    label = { Text("Billing Address") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3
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
                            cardholderName.isBlank() -> {
                                errorMessage = "Please enter cardholder name"
                                showError = true
                            }
                            cardNumber.isBlank() -> {
                                errorMessage = "Please enter card number"
                                showError = true
                            }
                            expiryMonth.isBlank() || expiryYear.isBlank() -> {
                                errorMessage = "Please enter expiry date"
                                showError = true
                            }
                            cvv.isBlank() -> {
                                errorMessage = "Please enter CVV"
                                showError = true
                            }
                            else -> {
                                showError = false
                                scope.launch {
                                    unifiedVaultViewModel.updateCreditCardEntry(
                                        entryId = entryId,
                                        title = title,
                                        cardholderName = cardholderName,
                                        cardNumber = cardNumber.replace(" ", ""),
                                        expiryMonth = expiryMonth,
                                        expiryYear = expiryYear,
                                        cvv = cvv,
                                        cardType = cardType,
                                        billingAddress = billingAddress.ifBlank { null },
                                        notes = notes.ifBlank { null }
                                    )
                                    navController.popBackStack()
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Update Credit Card")
                }
            }
        }
    }
}
