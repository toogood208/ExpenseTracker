package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.User
import com.example.expensetracker.domain.model.VerificationStatus
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun createUser(
        fullName: String,
        email: String,
        passwordHash: String,
        createdAt: Long
    ): Long

    suspend fun findUserByEmail(email: String): User?
    suspend fun getUserById(userId: Long): User?
    fun observeUsers(): Flow<List<User>>
    suspend fun updateVerificationStatus(userId: Long, status: VerificationStatus, updatedAt: Long)
    suspend fun updatePasswordHash(userId: Long, passwordHash: String, updatedAt: Long)
    suspend fun saveLivenessMetadata(
        userId: Long,
        livenessVendor: String?,
        livenessReferenceId: String?,
        facialImagePath: String?,
        updatedAt: Long
    )
}
