package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "safecheck_user_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val MOBILE_NUMBER = stringPreferencesKey("mobile_number")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val IS_ONBOARDED = booleanPreferencesKey("is_onboarded")
    }

    val userProfile: Flow<UserProfile> = context.userPrefsDataStore.data.map { prefs ->
        UserProfile(
            name = prefs[Keys.USER_NAME].orEmpty(),
            mobileNumber = prefs[Keys.MOBILE_NUMBER].orEmpty(),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE]),
            isOnboarded = prefs[Keys.IS_ONBOARDED] ?: false
        )
    }

    suspend fun saveUserProfile(name: String, mobileNumber: String) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name.trim()
            prefs[Keys.MOBILE_NUMBER] = mobileNumber.trim()
            prefs[Keys.IS_ONBOARDED] = true
        }
    }

    suspend fun updateLanguage(language: AppLanguage) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = language.code
        }
    }
}
