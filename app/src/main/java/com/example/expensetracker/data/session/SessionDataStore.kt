package com.example.expensetracker.data.session

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

private const val SESSION_DATASTORE_NAME = "session.preferences_pb"

val Context.sessionDataStore by preferencesDataStore(name = SESSION_DATASTORE_NAME)
