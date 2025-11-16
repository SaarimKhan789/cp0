package com.example.vautly.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.vautly.ui.screens.*
import com.example.vautly.viewmodel.AuthViewModel
import com.example.vautly.viewmodel.BackupViewModel
import com.example.vautly.viewmodel.VaultViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    vaultViewModel: VaultViewModel,
    unifiedVaultViewModel: com.example.vautly.viewmodel.UnifiedVaultViewModel,
    backupViewModel: BackupViewModel
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val masterPassword by authViewModel.masterPassword.collectAsState()
    
    val startDestination = if (isLoggedIn) Screen.Home.route else Screen.Login.route
    
    // Initialize both vaults when user logs in
    LaunchedEffect(isLoggedIn, currentUser, masterPassword) {
        if (isLoggedIn && currentUser != null && masterPassword != null) {
            vaultViewModel.initializeVault(currentUser!!.id, masterPassword!!)
            unifiedVaultViewModel.initializeVault(currentUser!!.id, masterPassword!!)
            backupViewModel.initializeBackup(currentUser!!.id, masterPassword!!)
        }
    }
    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route) {
                        launchSingleTop = true
                    }
                },
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        
        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        
        composable(Screen.Home.route) {
            HomeScreen(
                authViewModel = authViewModel,
                vaultViewModel = vaultViewModel,
                unifiedVaultViewModel = unifiedVaultViewModel,
                onNavigateToVault = {
                    navController.navigate(Screen.VaultList.route)
                },
                onNavigateToUnifiedVault = {
                    navController.navigate(Screen.UnifiedVaultList.route)
                },
                onNavigateToPasswordGenerator = {
                    navController.navigate(Screen.PasswordGenerator.route)
                },
                onNavigateToBackupSettings = {
                    navController.navigate(Screen.BackupSettings.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        
        composable(Screen.VaultList.route) {
            VaultListScreen(
                vaultViewModel = vaultViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToAddEntry = {
                    navController.navigate(Screen.AddEntry.route)
                },
                onNavigateToEntryDetail = { entryId ->
                    navController.navigate(Screen.EntryDetail.createRoute(entryId))
                }
            )
        }
        
        composable(Screen.AddEntry.route) {
            AddEditEntryScreen(
                vaultViewModel = vaultViewModel,
                entryId = null,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.EditEntry.route,
            arguments = listOf(navArgument("entryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getLong("entryId") ?: return@composable
            AddEditEntryScreen(
                vaultViewModel = vaultViewModel,
                entryId = entryId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.EntryDetail.route,
            arguments = listOf(navArgument("entryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getLong("entryId") ?: return@composable
            EntryDetailScreen(
                vaultViewModel = vaultViewModel,
                entryId = entryId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.EditEntry.createRoute(id))
                }
            )
        }
        
        composable(Screen.AddCreditCard.route) {
            AddCreditCardScreen(
                navController = navController,
                unifiedVaultViewModel = unifiedVaultViewModel
            )
        }
        
        composable(Screen.AddIdDocument.route) {
            AddIdDocumentScreen(
                navController = navController,
                unifiedVaultViewModel = unifiedVaultViewModel
            )
        }
        
        composable(Screen.AddPassword.route) {
            AddPasswordScreen(
                navController = navController,
                unifiedVaultViewModel = unifiedVaultViewModel
            )
        }
        
        composable(Screen.UnifiedVaultList.route) {
            UnifiedVaultListScreen(
                unifiedVaultViewModel = unifiedVaultViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToAddPassword = {
                    navController.navigate(Screen.AddPassword.route)
                },
                onNavigateToAddCreditCard = {
                    navController.navigate(Screen.AddCreditCard.route)
                },
                onNavigateToAddIdDocument = {
                    navController.navigate(Screen.AddIdDocument.route)
                },
                onNavigateToDetail = { entryId, entryType ->
                    when (entryType) {
                        com.example.vautly.data.EntryType.PASSWORD -> 
                            navController.navigate(Screen.PasswordDetail.createRoute(entryId))
                        com.example.vautly.data.EntryType.CREDIT_CARD -> 
                            navController.navigate(Screen.CreditCardDetail.createRoute(entryId))
                        com.example.vautly.data.EntryType.ID_DOCUMENT -> 
                            navController.navigate(Screen.IdDocumentDetail.createRoute(entryId))
                    }
                }
            )
        }
        
        composable(
            route = Screen.PasswordDetail.route,
            arguments = listOf(navArgument("entryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getLong("entryId") ?: return@composable
            PasswordDetailScreen(
                navController = navController,
                unifiedVaultViewModel = unifiedVaultViewModel,
                entryId = entryId
            )
        }
        
        composable(
            route = Screen.CreditCardDetail.route,
            arguments = listOf(navArgument("entryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getLong("entryId") ?: return@composable
            CreditCardDetailScreen(
                navController = navController,
                unifiedVaultViewModel = unifiedVaultViewModel,
                entryId = entryId
            )
        }
        
        composable(
            route = Screen.IdDocumentDetail.route,
            arguments = listOf(navArgument("entryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getLong("entryId") ?: return@composable
            IdDocumentDetailScreen(
                navController = navController,
                unifiedVaultViewModel = unifiedVaultViewModel,
                entryId = entryId
            )
        }
        
        composable(
            route = Screen.EditPassword.route,
            arguments = listOf(navArgument("entryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getLong("entryId") ?: return@composable
            EditPasswordScreen(
                navController = navController,
                unifiedVaultViewModel = unifiedVaultViewModel,
                entryId = entryId
            )
        }
        
        composable(
            route = Screen.EditCreditCard.route,
            arguments = listOf(navArgument("entryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getLong("entryId") ?: return@composable
            EditCreditCardScreen(
                navController = navController,
                unifiedVaultViewModel = unifiedVaultViewModel,
                entryId = entryId
            )
        }
        
        composable(
            route = Screen.EditIdDocument.route,
            arguments = listOf(navArgument("entryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getLong("entryId") ?: return@composable
            EditIdDocumentScreen(
                navController = navController,
                unifiedVaultViewModel = unifiedVaultViewModel,
                entryId = entryId
            )
        }
        
        composable(Screen.PasswordGenerator.route) {
            PasswordGeneratorScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.BackupSettings.route) {
            BackupSettingsScreen(
                navController = navController,
                viewModel = backupViewModel
            )
        }
    }
}
