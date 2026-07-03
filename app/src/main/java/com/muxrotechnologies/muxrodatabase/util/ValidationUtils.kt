package com.muxrotechnologies.muxrodatabase.util

object ValidationUtils {

    fun validatePort(port: String): ValidationResult {
        val portInt = port.toIntOrNull() ?: return ValidationResult.Invalid("Port must be a number")
        return when {
            portInt < 1 -> ValidationResult.Invalid("Port must be greater than 0")
            portInt > 65535 -> ValidationResult.Invalid("Port must be less than 65536")
            else -> ValidationResult.Valid
        }
    }

    fun validatePassword(password: String): ValidationResult {
        if (password.length < 8) return ValidationResult.Invalid("Password must be at least 8 characters")
        if (!password.any { it.isUpperCase() }) return ValidationResult.Invalid("Password must contain uppercase letter")
        if (!password.any { it.isLowerCase() }) return ValidationResult.Invalid("Password must contain lowercase letter")
        if (!password.any { it.isDigit() }) return ValidationResult.Invalid("Password must contain digit")
        return ValidationResult.Valid
    }

    fun validateUsername(username: String): ValidationResult {
        if (username.isBlank()) return ValidationResult.Invalid("Username cannot be empty")
        if (username.length < 3) return ValidationResult.Invalid("Username must be at least 3 characters")
        if (!username.all { it.isLetterOrDigit() || it == '_' }) {
            return ValidationResult.Invalid("Username can only contain letters, digits, and underscores")
        }
        return ValidationResult.Valid
    }

    fun validateDatabaseName(name: String): ValidationResult {
        if (name.isBlank()) return ValidationResult.Invalid("Database name cannot be empty")
        if (name.length < 3) return ValidationResult.Invalid("Database name must be at least 3 characters")
        if (!name.all { it.isLetterOrDigit() || it == '_' || it == '-' }) {
            return ValidationResult.Invalid("Database name can only contain letters, digits, underscores, and hyphens")
        }
        val reservedWords = listOf("admin", "test", "null", "true", "false")
        if (name.lowercase() in reservedWords) return ValidationResult.Invalid("Database name cannot be a reserved word")
        return ValidationResult.Valid
    }

    fun validateApiKey(apiKey: String): ValidationResult {
        if (apiKey.isBlank()) return ValidationResult.Invalid("API key cannot be empty")
        if (apiKey.length < 16) return ValidationResult.Invalid("API key must be at least 16 characters")
        return ValidationResult.Valid
    }

    fun validateIpAddress(ip: String): ValidationResult {
        val parts = ip.split(".")
        if (parts.size != 4) return ValidationResult.Invalid("Invalid IP address format")
        for (part in parts) {
            val num = part.toIntOrNull() ?: return ValidationResult.Invalid("IP address must contain only numbers")
            if (num < 0 || num > 255) return ValidationResult.Invalid("IP address octets must be between 0 and 255")
        }
        return ValidationResult.Valid
    }

    fun validateConnectionString(url: String): ValidationResult {
        if (url.isBlank()) return ValidationResult.Invalid("Connection string cannot be empty")
        if (!url.startsWith("postgresql://") && !url.startsWith("mongodb://") && !url.startsWith("http://") && !url.startsWith("https://")) {
            return ValidationResult.Invalid("Invalid connection string format")
        }
        return ValidationResult.Valid
    }
}

sealed class ValidationResult {
    data object Valid : ValidationResult()
    data class Invalid(val message: String) : ValidationResult()
}

val ValidationResult.isValid: Boolean
    get() = this is ValidationResult.Valid

val ValidationResult.errorMessage: String?
    get() = (this as? ValidationResult.Invalid)?.message
