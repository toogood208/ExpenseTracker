package com.example.expensetracker.data.repository

import com.example.expensetracker.data.local.dao.OtpCodeDao
import com.example.expensetracker.data.local.entity.OtpCodeEntity
import com.example.expensetracker.domain.model.OtpPurpose
import com.example.expensetracker.domain.repository.OtpRepository

class OtpRepositoryImpl(
    private val otpCodeDao: OtpCodeDao
) : OtpRepository {
    override suspend fun createOtp(
        userId: Long,
        code: String,
        purpose: OtpPurpose,
        expiresAt: Long,
        createdAt: Long
    ): Long {
        return otpCodeDao.insert(
            OtpCodeEntity(
                userId = userId,
                code = code,
                purpose = purpose,
                expiresAt = expiresAt,
                createdAt = createdAt
            )
        )
    }

    override suspend fun invalidatePendingOtps(userId: Long, purpose: OtpPurpose, consumedAt: Long) {
        otpCodeDao.invalidatePendingOtps(userId, purpose, consumedAt)
    }

    override suspend fun findActiveOtp(userId: Long, code: String, purpose: OtpPurpose, now: Long): Long? {
        return otpCodeDao.findActiveOtpId(userId, code, purpose, now)
    }

    override suspend fun consumeOtp(otpId: Long, consumedAt: Long) {
        otpCodeDao.consumeOtp(otpId, consumedAt)
    }
}
