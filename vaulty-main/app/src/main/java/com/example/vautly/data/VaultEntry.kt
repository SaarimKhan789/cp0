package com.example.vautly.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

enum class EntryType {
    PASSWORD,
    CREDIT_CARD,
    ID_DOCUMENT
}

@Entity(
    tableName = "vault_entries",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)
data class VaultEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val type: EntryType,
    val title: String,
    
    // Encrypted JSON data containing type-specific fields
    val encryptedData: String,
    
    val category: String? = null,
    val notes: String? = null,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// Decrypted models for different entry types

data class PasswordData(
    val username: String,
    val password: String,
    val website: String? = null,
    val email: String? = null
)

data class CreditCardData(
    val cardholderName: String,
    val cardNumber: String,
    val expiryMonth: String,
    val expiryYear: String,
    val cvv: String,
    val cardType: String? = null, // Visa, MasterCard, etc.
    val billingAddress: String? = null
)

data class IdDocumentData(
    val documentType: String, // Passport, Driver's License, National ID, etc.
    val documentNumber: String,
    val fullName: String,
    val dateOfBirth: String? = null,
    val issueDate: String? = null,
    val expiryDate: String? = null,
    val issuingCountry: String? = null,
    val issuingAuthority: String? = null
)

// Decrypted version for UI display
sealed class DecryptedVaultEntry {
    abstract val id: Long
    abstract val userId: Long
    abstract val type: EntryType
    abstract val title: String
    abstract val category: String?
    abstract val notes: String?
    abstract val isFavorite: Boolean
    abstract val createdAt: Long
    abstract val updatedAt: Long
    
    data class Password(
        override val id: Long,
        override val userId: Long,
        override val type: EntryType = EntryType.PASSWORD,
        override val title: String,
        override val category: String?,
        override val notes: String?,
        override val isFavorite: Boolean,
        override val createdAt: Long,
        override val updatedAt: Long,
        val data: PasswordData
    ) : DecryptedVaultEntry()
    
    data class CreditCard(
        override val id: Long,
        override val userId: Long,
        override val type: EntryType = EntryType.CREDIT_CARD,
        override val title: String,
        override val category: String?,
        override val notes: String?,
        override val isFavorite: Boolean,
        override val createdAt: Long,
        override val updatedAt: Long,
        val data: CreditCardData
    ) : DecryptedVaultEntry()
    
    data class IdDocument(
        override val id: Long,
        override val userId: Long,
        override val type: EntryType = EntryType.ID_DOCUMENT,
        override val title: String,
        override val category: String?,
        override val notes: String?,
        override val isFavorite: Boolean,
        override val createdAt: Long,
        override val updatedAt: Long,
        val data: IdDocumentData
    ) : DecryptedVaultEntry()
}
