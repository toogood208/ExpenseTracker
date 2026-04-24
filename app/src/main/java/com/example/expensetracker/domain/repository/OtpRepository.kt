package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.OtpPurpose

interface OtpRepository {
    suspend fun createOtp(
        userId: Long,
        code: String,
        purpose: OtpPurpose,
        expiresAt: Long,
        createdAt: Long
    ): Long

    suspend fun invalidatePendingOtps(userId: Long, purpose: OtpPurpose, consumedAt: Long)
    suspend fun findActiveOtp(userId: Long, code: String, purpose: OtpPurpose, now: Long): Long?
    suspend fun consumeOtp(otpId: Long, consumedAt: Long)
}
