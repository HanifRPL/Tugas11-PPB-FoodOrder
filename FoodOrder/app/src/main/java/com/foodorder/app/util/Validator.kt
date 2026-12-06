package com.foodorder.app.util

object Validator {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val PHONE_REGEX = Regex("^\\+?[0-9 ]{9,16}$")
    private val POSTAL_REGEX = Regex("^\\d{5}$")

    fun name(value: String): String? = when {
        value.isBlank() -> "Full name is required"
        value.trim().length < 3 -> "Name must be at least 3 characters"
        else -> null
    }

    fun email(value: String): String? = when {
        value.isBlank() -> "Email is required"
        !EMAIL_REGEX.matches(value.trim()) -> "Enter a valid email address"
        else -> null
    }

    fun password(value: String): String? = when {
        value.isBlank() -> "Password is required"
        value.length < 6 -> "Password must be at least 6 characters"
        !value.any { it.isLetter() } || !value.any { it.isDigit() } ->
            "Password must contain letters and numbers"
        else -> null
    }

    fun loginPassword(value: String): String? =
        if (value.isBlank()) "Password is required" else null

    fun confirmPassword(password: String, confirm: String): String? = when {
        confirm.isBlank() -> "Please confirm your password"
        password != confirm -> "Passwords do not match"
        else -> null
    }

    fun required(value: String, label: String, minLength: Int = 1): String? = when {
        value.isBlank() -> "$label is required"
        value.trim().length < minLength -> "$label must be at least $minLength characters"
        else -> null
    }

    fun phone(value: String): String? = when {
        value.isBlank() -> "Phone number is required"
        !PHONE_REGEX.matches(value.trim()) -> "Enter a valid phone number"
        else -> null
    }

    fun postalCode(value: String): String? = when {
        value.isBlank() -> "Postal code is required"
        !POSTAL_REGEX.matches(value.trim()) -> "Postal code must be 5 digits"
        else -> null
    }
}
