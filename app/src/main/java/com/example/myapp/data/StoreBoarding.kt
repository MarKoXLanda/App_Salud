package com.example.myapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Guarda si el usuario ya vio el onboarding
class StoreBoarding(private val context: Context) {

    companion object {
        private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("SaludBoarding")
        val STORE_BOARD = booleanPreferencesKey("salud_board")
    }

    // false la primera vez que se abre la app
    val getStoreBoarding: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[STORE_BOARD] ?: false
    }

    suspend fun saveBoarding(value: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[STORE_BOARD] = value
        }
    }
}
