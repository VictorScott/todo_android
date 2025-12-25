package dcs.todoapp.preference

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Define the DataStore at the top level (outside any class)
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "todo_prefs")

class LocalPreferences(private val context: Context) {
    companion object {
        // Define all preference keys
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val IS_LOGGED_IN_KEY = booleanPreferencesKey("is_logged_in")
        private val LAST_LOGIN_TIME_KEY = longPreferencesKey("last_login_time")
    }

    suspend fun saveUserData(
        accessToken: String,
        refreshToken: String,
        name: String,
        email: String,
        userId: String,
        isLoggedIn: Boolean = true
    ) {
        context.dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = accessToken
            preferences[REFRESH_TOKEN_KEY] = refreshToken
            preferences[USER_NAME_KEY] = name
            preferences[USER_EMAIL_KEY] = email
            preferences[USER_ID_KEY] = userId
            preferences[IS_LOGGED_IN_KEY] = isLoggedIn
            if (isLoggedIn) {
                preferences[LAST_LOGIN_TIME_KEY] = System.currentTimeMillis()
            }
        }
    }

    suspend fun clearUserData() {
        context.dataStore.edit { preferences ->
            // Clear specific keys instead of all preferences
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
            preferences.remove(USER_NAME_KEY)
            preferences.remove(USER_EMAIL_KEY)
            preferences.remove(USER_ID_KEY)
            preferences[IS_LOGGED_IN_KEY] = false
        }
    }

    val accessToken: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[ACCESS_TOKEN_KEY]
        }

    val refreshToken: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[REFRESH_TOKEN_KEY]
        }

    val userName: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[USER_NAME_KEY]
        }

    val userEmail: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[USER_EMAIL_KEY]
        }

    val userId: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[USER_ID_KEY]
        }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[IS_LOGGED_IN_KEY] ?: false
        }

    suspend fun getAccessToken(): String? {
        return accessToken.first()
    }

    suspend fun hasToken(): Boolean {
        return !getAccessToken().isNullOrEmpty()
    }

    suspend fun isUserLoggedIn(): Boolean {
        val hasToken = hasToken()
        val loggedIn = isLoggedIn.first()
        return hasToken && loggedIn
    }

    // You can delete UserSession class after this
}