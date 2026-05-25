package com.example.studentaccomodationfinder.utils



import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore("settings")

class PreferenceManager(private val context: Context) {
    companion object {
        val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        val USER_ROLE_KEY = stringPreferencesKey("user_role")
        val USER_ID_KEY = stringPreferencesKey("user_id")
    }

    suspend fun saveUserData(email: String, role: String, userId: Int) {
        context.dataStore.edit { prefs ->
            prefs[USER_EMAIL_KEY] = email
            prefs[USER_ROLE_KEY] = role
            prefs[USER_ID_KEY] = userId.toString()
        }
    }

    fun getUserEmail(): Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[USER_EMAIL_KEY]
    }

    fun getUserRole(): Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[USER_ROLE_KEY]
    }

    fun getUserId(): Flow<Int?> = context.dataStore.data.map { prefs ->
        prefs[USER_ID_KEY]?.toIntOrNull()
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}