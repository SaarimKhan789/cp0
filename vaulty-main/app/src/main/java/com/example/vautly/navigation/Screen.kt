package com.example.vautly.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object VaultList : Screen("vault_list")
    object AddEntry : Screen("add_entry")
    object EditEntry : Screen("edit_entry/{entryId}") {
        fun createRoute(entryId: Long) = "edit_entry/$entryId"
    }
    object EntryDetail : Screen("entry_detail/{entryId}") {
        fun createRoute(entryId: Long) = "entry_detail/$entryId"
    }
    object AddCreditCard : Screen("add_credit_card")
    object AddIdDocument : Screen("add_id_document")
    object UnifiedVaultList : Screen("unified_vault_list")
    object AddPassword : Screen("add_password")
    object PasswordDetail : Screen("password_detail/{entryId}") {
        fun createRoute(entryId: Long) = "password_detail/$entryId"
    }
    object CreditCardDetail : Screen("credit_card_detail/{entryId}") {
        fun createRoute(entryId: Long) = "credit_card_detail/$entryId"
    }
    object IdDocumentDetail : Screen("id_document_detail/{entryId}") {
        fun createRoute(entryId: Long) = "id_document_detail/$entryId"
    }
    object EditPassword : Screen("edit_password/{entryId}") {
        fun createRoute(entryId: Long) = "edit_password/$entryId"
    }
    object EditCreditCard : Screen("edit_credit_card/{entryId}") {
        fun createRoute(entryId: Long) = "edit_credit_card/$entryId"
    }
    object EditIdDocument : Screen("edit_id_document/{entryId}") {
        fun createRoute(entryId: Long) = "edit_id_document/$entryId"
    }
    object PasswordGenerator : Screen("password_generator")
    object BackupSettings : Screen("backup_settings")
}
