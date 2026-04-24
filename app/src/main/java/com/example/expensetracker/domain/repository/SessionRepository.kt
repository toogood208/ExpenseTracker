package com.example.expensetracker.domain.repository

import com.example.expensetracker.domain.model.AuthSession
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun observeSession(): Flow<AuthSession>
    suspend fun setLoggedInUser(userId: Long)
    suspend fun setPendingVerificationUser(userId: Long?)
    suspend fun clearSession()
}
