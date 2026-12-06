package com.example.makanyuk.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "makanyuk_token_storage"
)

class TokenStorage(private val context: Context) {

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_PERAN = stringPreferencesKey("peran")
    }

    val accessTokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_ACCESS_TOKEN]
    }

    val refreshTokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_REFRESH_TOKEN]
    }

    val peranFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_PERAN]
    }

    suspend fun simpanToken(
        accessToken: String,
        refreshToken: String,
        peran: String
    ) {
        context.dataStore.edit { preferences ->
            preferences[KEY_ACCESS_TOKEN] = accessToken
            preferences[KEY_REFRESH_TOKEN] = refreshToken
            preferences[KEY_PERAN] = peran
        }
    }

    suspend fun ambilAccessToken(): String? {
        return accessTokenFlow.first()
    }

    suspend fun ambilRefreshToken(): String? {
        return refreshTokenFlow.first()
    }

    suspend fun ambilPeran(): String? {
        return peranFlow.first()
    }

    suspend fun hapusSemua() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}