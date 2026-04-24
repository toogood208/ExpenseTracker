package com.example.expensetracker.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.example.expensetracker.domain.repository.BiometricSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BiometricSettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : BiometricSettingsRepository {
    override fun observeBiometricEnabled(): Flow<Boolean> =
        dataStore.data.map { preferences -> preferences[BIOMETRIC_ENABLED] ?: false }

    override suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[BIOMETRIC_ENABLED] = enabled
        }
    }

    private companion object {
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
    }
}
