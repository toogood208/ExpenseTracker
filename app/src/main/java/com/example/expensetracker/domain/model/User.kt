package com.example.expensetracker.domain.model

data class User(
    val id: Long,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val verificationStatus: VerificationStatus,
    val livenessVendor: String? = null,
    val livenessReferenceId: String? = null,
    val facialImagePath: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)
