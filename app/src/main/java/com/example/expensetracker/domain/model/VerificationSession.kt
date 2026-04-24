package com.example.expensetracker.domain.model

data class VerificationSession(
    val id: Long,
    val userId: Long,
    val type: VerificationType,
    val provider: String? = null,
    val providerSessionId: String? = null,
    val status: VerificationStatus,
    val createdAt: Long,
    val completedAt: Long? = null
)
