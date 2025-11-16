package com.example.vautly.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordGeneratorScreen(
    onNavigateBack: () -> Unit
) {
    var generatedPassword by remember { mutableStateOf("") }
    var passwordLength by remember { mutableFloatStateOf(16f) }
    var includeUppercase by remember { mutableStateOf(true) }
    var includeLowercase by remember { mutableStateOf(true) }
    var includeNumbers by remember { mutableStateOf(true) }
    var includeSymbols by remember { mutableStateOf(true) }
    var excludeSimilar by remember { mutableStateOf(false) }
    var excludeAmbiguous by remember { mutableStateOf(false) }
    
    val clipboardManager = LocalClipboardManager.current
    var showCopiedMessage by remember { mutableStateOf(false) }
    
    // Generate initial password
    LaunchedEffect(Unit) {
        generatedPassword = generatePassword(
            length = passwordLength.toInt(),
            uppercase = includeUppercase,
            lowercase = includeLowercase,
            numbers = includeNumbers,
            symbols = includeSymbols,
            excludeSimilar = excludeSimilar,
            excludeAmbiguous = excludeAmbiguous
        )
    }
    
    // Helper function to regenerate password
    fun regenerateIfValid() {
        if (includeUppercase || includeLowercase || includeNumbers || includeSymbols) {
            generatedPassword = generatePassword(
                length = passwordLength.toInt(),
                uppercase = includeUppercase,
                lowercase = includeLowercase,
                numbers = includeNumbers,
                symbols = includeSymbols,
                excludeSimilar = excludeSimilar,
                excludeAmbiguous = excludeAmbiguous
            )
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Password Generator") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Generated Password Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Generated Password",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    if (generatedPassword.isNotEmpty()) {
                        Text(
                            text = generatedPassword,
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        
                        // Password Strength Indicator
                        val strength = calculatePasswordStrength(generatedPassword)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Strength: ",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = strength.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = strength.color
                            )
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Copy Button
                            Button(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(generatedPassword))
                                    showCopiedMessage = true
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Copy")
                            }
                            
                            // Regenerate Button
                            FilledTonalButton(
                                onClick = {
                                    generatedPassword = generatePassword(
                                        length = passwordLength.toInt(),
                                        uppercase = includeUppercase,
                                        lowercase = includeLowercase,
                                        numbers = includeNumbers,
                                        symbols = includeSymbols,
                                        excludeSimilar = excludeSimilar,
                                        excludeAmbiguous = excludeAmbiguous
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = "Regenerate",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("New")
                            }
                        }
                    } else {
                        Text(
                            text = "Configure options below",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            
            // Copied Message
            AnimatedVisibility(visible = showCopiedMessage) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Password copied to clipboard!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
                
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(3000)
                    showCopiedMessage = false
                }
            }
            
            // Customization Options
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
                        text = "Customize Password",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    // Password Length Slider
                    Text(
                        text = "Length: ${passwordLength.toInt()} characters",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Slider(
                        value = passwordLength,
                        onValueChange = { passwordLength = it },
                        valueRange = 8f..32f,
                        steps = 23,
                        modifier = Modifier.padding(bottom = 16.dp),
                        onValueChangeFinished = {
                            generatedPassword = generatePassword(
                                length = passwordLength.toInt(),
                                uppercase = includeUppercase,
                                lowercase = includeLowercase,
                                numbers = includeNumbers,
                                symbols = includeSymbols,
                                excludeSimilar = excludeSimilar,
                                excludeAmbiguous = excludeAmbiguous
                            )
                        }
                    )
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    // Character Type Checkboxes
                    Text(
                        text = "Include Characters",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    CheckboxOption(
                        label = "Uppercase (A-Z)",
                        checked = includeUppercase,
                        onCheckedChange = {
                            includeUppercase = it
                            regenerateIfValid()
                        }
                    )
                    
                    CheckboxOption(
                        label = "Lowercase (a-z)",
                        checked = includeLowercase,
                        onCheckedChange = {
                            includeLowercase = it
                            regenerateIfValid()
                        }
                    )
                    
                    CheckboxOption(
                        label = "Numbers (0-9)",
                        checked = includeNumbers,
                        onCheckedChange = {
                            includeNumbers = it
                            regenerateIfValid()
                        }
                    )
                    
                    CheckboxOption(
                        label = "Symbols (!@#$%^&*)",
                        checked = includeSymbols,
                        onCheckedChange = {
                            includeSymbols = it
                            regenerateIfValid()
                        }
                    )
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    
                    // Advanced Options
                    Text(
                        text = "Advanced Options",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    CheckboxOption(
                        label = "Exclude Similar (i, l, 1, L, o, 0, O)",
                        checked = excludeSimilar,
                        onCheckedChange = {
                            excludeSimilar = it
                            regenerateIfValid()
                        }
                    )
                    
                    CheckboxOption(
                        label = "Exclude Ambiguous ({ } [ ] ( ) / \\ ' \" ` ~ , ; : . < >)",
                        checked = excludeAmbiguous,
                        onCheckedChange = {
                            excludeAmbiguous = it
                            regenerateIfValid()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CheckboxOption(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

data class PasswordStrength(val label: String, val color: androidx.compose.ui.graphics.Color)

@Composable
fun calculatePasswordStrength(password: String): PasswordStrength {
    var score = 0
    
    if (password.length >= 12) score++
    if (password.length >= 16) score++
    if (password.any { it.isUpperCase() }) score++
    if (password.any { it.isLowerCase() }) score++
    if (password.any { it.isDigit() }) score++
    if (password.any { !it.isLetterOrDigit() }) score++
    
    return when {
        score <= 2 -> PasswordStrength("Weak", MaterialTheme.colorScheme.error)
        score <= 4 -> PasswordStrength("Medium", MaterialTheme.colorScheme.tertiary)
        else -> PasswordStrength("Strong", MaterialTheme.colorScheme.primary)
    }
}

fun generatePassword(
    length: Int,
    uppercase: Boolean,
    lowercase: Boolean,
    numbers: Boolean,
    symbols: Boolean,
    excludeSimilar: Boolean,
    excludeAmbiguous: Boolean
): String {
    var uppercaseChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    var lowercaseChars = "abcdefghijklmnopqrstuvwxyz"
    var numberChars = "0123456789"
    var symbolChars = "!@#$%^&*()-_=+[]{}|;:,.<>?/~"
    
    if (excludeSimilar) {
        uppercaseChars = uppercaseChars.replace(Regex("[ILO]"), "")
        lowercaseChars = lowercaseChars.replace(Regex("[ilo]"), "")
        numberChars = numberChars.replace(Regex("[01]"), "")
    }
    
    if (excludeAmbiguous) {
        symbolChars = symbolChars.replace(Regex("[{}\\[\\]()/\\\\'\"`~,;:.<>]"), "")
    }
    
    val charPool = buildString {
        if (uppercase) append(uppercaseChars)
        if (lowercase) append(lowercaseChars)
        if (numbers) append(numberChars)
        if (symbols) append(symbolChars)
    }
    
    if (charPool.isEmpty()) return ""
    
    return (1..length)
        .map { charPool[Random.nextInt(charPool.length)] }
        .joinToString("")
}
