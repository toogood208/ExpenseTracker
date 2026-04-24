package com.example.expensetracker.data.security

import java.security.MessageDigest

class PasswordHasher {
    fun hash(rawValue: String): String {
        val bytes = MessageDigest
            .getInstance(ALGORITHM)
            .digest(rawValue.toByteArray())

        return bytes.joinToString(separator = "") { byte ->
            "%02x".format(byte)
        }
    }

    fun matches(rawValue: String, hashedValue: String): Boolean {
        return hash(rawValue) == hashedValue
    }

    private companion object {
        private const val ALGORITHM = "SHA-256"
    }
}
