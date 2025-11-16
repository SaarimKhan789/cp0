package com.example.vautly.util

import org.json.JSONObject

object JsonConverter {
    
    // Password Data
    fun passwordDataToJson(data: com.example.vautly.data.PasswordData): String {
        return JSONObject().apply {
            put("username", data.username)
            put("password", data.password)
            put("website", data.website ?: "")
            put("email", data.email ?: "")
        }.toString()
    }
    
    fun jsonToPasswordData(json: String): com.example.vautly.data.PasswordData {
        val obj = JSONObject(json)
        return com.example.vautly.data.PasswordData(
            username = obj.getString("username"),
            password = obj.getString("password"),
            website = obj.optString("website").ifEmpty { null },
            email = obj.optString("email").ifEmpty { null }
        )
    }
    
    // Credit Card Data
    fun creditCardDataToJson(data: com.example.vautly.data.CreditCardData): String {
        return JSONObject().apply {
            put("cardholderName", data.cardholderName)
            put("cardNumber", data.cardNumber)
            put("expiryMonth", data.expiryMonth)
            put("expiryYear", data.expiryYear)
            put("cvv", data.cvv)
            put("cardType", data.cardType ?: "")
            put("billingAddress", data.billingAddress ?: "")
        }.toString()
    }
    
    fun jsonToCreditCardData(json: String): com.example.vautly.data.CreditCardData {
        val obj = JSONObject(json)
        return com.example.vautly.data.CreditCardData(
            cardholderName = obj.getString("cardholderName"),
            cardNumber = obj.getString("cardNumber"),
            expiryMonth = obj.getString("expiryMonth"),
            expiryYear = obj.getString("expiryYear"),
            cvv = obj.getString("cvv"),
            cardType = obj.optString("cardType").ifEmpty { null },
            billingAddress = obj.optString("billingAddress").ifEmpty { null }
        )
    }
    
    // ID Document Data
    fun idDocumentDataToJson(data: com.example.vautly.data.IdDocumentData): String {
        return JSONObject().apply {
            put("documentType", data.documentType)
            put("documentNumber", data.documentNumber)
            put("fullName", data.fullName)
            put("dateOfBirth", data.dateOfBirth ?: "")
            put("issueDate", data.issueDate ?: "")
            put("expiryDate", data.expiryDate ?: "")
            put("issuingCountry", data.issuingCountry ?: "")
            put("issuingAuthority", data.issuingAuthority ?: "")
        }.toString()
    }
    
    fun jsonToIdDocumentData(json: String): com.example.vautly.data.IdDocumentData {
        val obj = JSONObject(json)
        return com.example.vautly.data.IdDocumentData(
            documentType = obj.getString("documentType"),
            documentNumber = obj.getString("documentNumber"),
            fullName = obj.getString("fullName"),
            dateOfBirth = obj.optString("dateOfBirth").ifEmpty { null },
            issueDate = obj.optString("issueDate").ifEmpty { null },
            expiryDate = obj.optString("expiryDate").ifEmpty { null },
            issuingCountry = obj.optString("issuingCountry").ifEmpty { null },
            issuingAuthority = obj.optString("issuingAuthority").ifEmpty { null }
        )
    }
}
