package com.example.expensetracker.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import com.example.expensetracker.domain.model.AuthSession
import com.example.expensetracker.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : SessionRepository {
    override fun observeSession(): Flow<AuthSession> = dataStore.data.map { preferences ->
        val currentUserId = preferences[CURRENT_USER_ID]
        val pendingVerificationUserId = preferences[PENDING_VERIFICATION_USER_ID]
        AuthSession(
            currentUserId = currentUserId,
            pendingVerificationUserId = pendingVerificationUserId,
            isLoggedIn = currentUserId != null
        )
    }

    override suspend fun setLoggedInUser(userId: Long) {
        dataStore.edit { preferences ->
            preferences[CURRENT_USER_ID] = userId
            preferences.remove(PENDING_VERIFICATION_USER_ID)
        }
    }

    override suspend fun setPendingVerificationUser(userId: Long?) {
        dataStore.edit { preferences ->
            if (userId == null) {
                preferences.remove(PENDING_VERIFICATION_USER_ID)
            } else {
                preferences[PENDING_VERIFICATION_USER_ID] = userId
            }
        }
    }

    override suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(CURRENT_USER_ID)
            preferences.remove(PENDING_VERIFICATION_USER_ID)
        }
    }

    companion object {
        private val CURRENT_USER_ID = longPreferencesKey("current_user_id")
        private val PENDING_VERIFICATION_USER_ID = longPreferencesKey("pending_verification_user_id")
    }
}
