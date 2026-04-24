package com.example.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.expensetracker.data.local.entity.OtpCodeEntity
import com.example.expensetracker.domain.model.OtpPurpose

@Dao
interface OtpCodeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(otpCode: OtpCodeEntity): Long

    @Query(
        """
        UPDATE otp_codes
        SET consumedAt = :consumedAt
        WHERE userId = :userId AND purpose = :purpose AND consumedAt IS NULL
        """
    )
    suspend fun invalidatePendingOtps(userId: Long, purpose: OtpPurpose, consumedAt: Long)

    @Query(
        """
        SELECT id
        FROM otp_codes
        WHERE userId = :userId
          AND code = :code
          AND purpose = :purpose
          AND consumedAt IS NULL
          AND expiresAt > :now
        ORDER BY createdAt DESC
        LIMIT 1
        """
    )
    suspend fun findActiveOtpId(userId: Long, code: String, purpose: OtpPurpose, now: Long): Long?

    @Query("UPDATE otp_codes SET consumedAt = :consumedAt WHERE id = :otpId")
    suspend fun consumeOtp(otpId: Long, consumedAt: Long)
}
