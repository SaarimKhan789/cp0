package com.example.vautly.util

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

object PasswordHasher {
    private val encoder = BCryptPasswordEncoder()
    
    /**
     * Hash a plain text password using BCrypt
     */
    fun hashPassword(password: String): String {
        return encoder.encode(password)
    }
    
    /**
     * Verify if the plain text password matches the hashed password
     */
    fun verifyPassword(plainPassword: String, hashedPassword: String): Boolean {
        return encoder.matches(plainPassword, hashedPassword)
    }
}
