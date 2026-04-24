package com.example.expensetracker.domain.model

data class AuthSession(
    val currentUserId: Long? = null,
    val pendingVerificationUserId: Long? = null,
    val isLoggedIn: Boolean = false
)
