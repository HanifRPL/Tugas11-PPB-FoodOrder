package com.foodorder.app.util

import java.security.MessageDigest

object PasswordHasher {
    private const val SALT = "foodorder_local_salt"

    fun hash(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest((SALT + password).toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
