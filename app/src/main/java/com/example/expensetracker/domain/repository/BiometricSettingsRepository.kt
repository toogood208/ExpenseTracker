package com.example.expensetracker.domain.repository

import kotlinx.coroutines.flow.Flow

interface BiometricSettingsRepository {
    fun observeBiometricEnabled(): Flow<Boolean>
    suspend fun setBiometricEnabled(enabled: Boolean)
}
