package com.example.expensetracker.data.repository

import com.example.expensetracker.data.local.dao.UserDao
import com.example.expensetracker.data.local.entity.UserEntity
import com.example.expensetracker.data.mapper.toDomain
import com.example.expensetracker.domain.model.User
import com.example.expensetracker.domain.model.VerificationStatus
import com.example.expensetracker.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl(
    private val userDao: UserDao
) : AuthRepository {
    override suspend fun createUser(
        fullName: String,
        email: String,
        passwordHash: String,
        createdAt: Long
    ): Long {
        return userDao.insert(
            UserEntity(
                fullName = fullName,
                email = email,
                passwordHash = passwordHash,
                verificationStatus = VerificationStatus.PENDING_EMAIL,
                createdAt = createdAt,
                updatedAt = createdAt
            )
        )
    }

    override suspend fun findUserByEmail(email: String): User? = userDao.findByEmail(email)?.toDomain()

    override suspend fun getUserById(userId: Long): User? = userDao.findById(userId)?.toDomain()

    override fun observeUsers(): Flow<List<User>> = userDao.observeUsers().map { users ->
        users.map(UserEntity::toDomain)
    }

    override suspend fun updateVerificationStatus(userId: Long, status: VerificationStatus, updatedAt: Long) {
        userDao.updateVerificationStatus(userId, status, updatedAt)
    }

    override suspend fun updatePasswordHash(userId: Long, passwordHash: String, updatedAt: Long) {
        userDao.updatePasswordHash(userId, passwordHash, updatedAt)
    }

    override suspend fun saveLivenessMetadata(
        userId: Long,
        livenessVendor: String?,
        livenessReferenceId: String?,
        facialImagePath: String?,
        updatedAt: Long
    ) {
        userDao.updateLivenessMetadata(
            userId = userId,
            livenessVendor = livenessVendor,
            livenessReferenceId = livenessReferenceId,
            facialImagePath = facialImagePath,
            updatedAt = updatedAt
        )
    }
}
