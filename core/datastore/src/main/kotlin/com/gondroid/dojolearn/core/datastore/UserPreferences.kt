package com.gondroid.dojolearn.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    val userId: Flow<Int?> = dataStore.data.map { prefs -> prefs[USER_ID] }
    val userEmail: Flow<String?> = dataStore.data.map { prefs -> prefs[USER_EMAIL] }
    val userName: Flow<String?> = dataStore.data.map { prefs -> prefs[USER_NAME] }
    val userAvatar: Flow<String?> = dataStore.data.map { prefs -> prefs[USER_AVATAR] }

    suspend fun saveUser(id: Int, email: String, name: String, avatar: String?) {
        dataStore.edit { prefs ->
            prefs[USER_ID] = id
            prefs[USER_EMAIL] = email
            prefs[USER_NAME] = name
            if (avatar != null) prefs[USER_AVATAR] = avatar
        }
    }

    suspend fun clearUser() {
        dataStore.edit { prefs ->
            prefs.remove(USER_ID)
            prefs.remove(USER_EMAIL)
            prefs.remove(USER_NAME)
            prefs.remove(USER_AVATAR)
        }
    }

    companion object {
        private val USER_ID = intPreferencesKey("user_id")
        private val USER_EMAIL = stringPreferencesKey("user_email")
        private val USER_NAME = stringPreferencesKey("user_name")
        private val USER_AVATAR = stringPreferencesKey("user_avatar")
    }
}
