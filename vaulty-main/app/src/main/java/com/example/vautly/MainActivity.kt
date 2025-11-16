package com.example.vautly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.vautly.navigation.NavGraph
import com.example.vautly.ui.theme.VautlyTheme
import com.example.vautly.viewmodel.AuthViewModel
import com.example.vautly.viewmodel.BackupViewModel
import com.example.vautly.viewmodel.VaultViewModel
import com.example.vautly.viewmodel.UnifiedVaultViewModel

class MainActivity : ComponentActivity() {
    private val authViewModel: AuthViewModel by viewModels()
    private val vaultViewModel: VaultViewModel by viewModels()
    private val unifiedVaultViewModel: UnifiedVaultViewModel by viewModels()
    private val backupViewModel: BackupViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VautlyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavGraph(
                        navController = navController,
                        authViewModel = authViewModel,
                        vaultViewModel = vaultViewModel,
                        unifiedVaultViewModel = unifiedVaultViewModel,
                        backupViewModel = backupViewModel
                    )
                }
            }
        }
    }
}