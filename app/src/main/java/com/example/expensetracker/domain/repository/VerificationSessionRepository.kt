package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.VerificationSession
import com.example.expensetracker.domain.model.VerificationStatus
import com.example.expensetracker.domain.model.VerificationType
import kotlinx.coroutines.flow.Flow

interface VerificationSessionRepository {
    suspend fun createSession(
        userId: Long,
        type: VerificationType,
        provider: String?,
        providerSessionId: String?,
        status: VerificationStatus,
        createdAt: Long
    ): Long

    suspend fun completeSession(sessionId: Long, status: VerificationStatus, completedAt: Long)
    fun observeSessionsForUser(userId: Long): Flow<List<VerificationSession>>
}
