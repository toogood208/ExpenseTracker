package com.example.expensetracker.data.repository

import com.example.expensetracker.data.local.dao.VerificationSessionDao
import com.example.expensetracker.data.local.entity.VerificationSessionEntity
import com.example.expensetracker.data.mapper.toDomain
import com.example.expensetracker.domain.model.VerificationSession
import com.example.expensetracker.domain.model.VerificationStatus
import com.example.expensetracker.domain.model.VerificationType
import com.example.expensetracker.domain.repository.VerificationSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class VerificationSessionRepositoryImpl(
    private val verificationSessionDao: VerificationSessionDao
) : VerificationSessionRepository {
    override suspend fun createSession(
        userId: Long,
        type: VerificationType,
        provider: String?,
        providerSessionId: String?,
        status: VerificationStatus,
        createdAt: Long
    ): Long {
        return verificationSessionDao.insert(
            VerificationSessionEntity(
                userId = userId,
                type = type,
                provider = provider,
                providerSessionId = providerSessionId,
                status = status,
                createdAt = createdAt
            )
        )
    }

    override suspend fun completeSession(sessionId: Long, status: VerificationStatus, completedAt: Long) {
        verificationSessionDao.completeSession(sessionId, status, completedAt)
    }

    override fun observeSessionsForUser(userId: Long): Flow<List<VerificationSession>> {
        return verificationSessionDao.observeSessionsForUser(userId).map { sessions ->
            sessions.map(VerificationSessionEntity::toDomain)
        }
    }
}
