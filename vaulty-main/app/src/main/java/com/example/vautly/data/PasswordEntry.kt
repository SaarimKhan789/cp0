package com.example.vautly.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "password_entries",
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
data class PasswordEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val title: String,
    val username: String,
    val encryptedPassword: String, // AES encrypted password
    val website: String? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Decrypted version of PasswordEntry for UI display
 */
data class DecryptedPasswordEntry(
    val id: Long,
    val userId: Long,
    val title: String,
    val username: String,
    val password: String, // Decrypted password (in memory only)
    val website: String?,
    val notes: String?,
    val createdAt: Long,
    val updatedAt: Long
)
