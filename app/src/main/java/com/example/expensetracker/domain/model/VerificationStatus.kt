package com.example.expensetracker.domain.model

enum class VerificationStatus {
    PENDING_EMAIL,
    EMAIL_VERIFIED,
    LIVENESS_PENDING,
    VERIFIED,
    FAILED
}
