package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rakazo_prefs")

data class UserSessionState(
    val signedIn: Boolean = false,
    val isDemo: Boolean = false,
    val serverUrl: String = "https://app.rakazo.com",
    val userName: String = "Marek",
    val userEmail: String = "marek@rakazo.local",
    val activeSpaceId: String = "space_personal",
    val themeScheme: String = "dark",
    val approvalMode: String = "ask",
    val showToolActivity: Boolean = true,
    val sendWithEnter: Boolean = true,
    val showBoard: Boolean = true,
    val monthlySpendingLimitUsd: Double = 50.0,
    val collapsedSections: Set<String> = emptySet()
)

class SessionPreferences(private val context: Context) {
    private object Keys {
        val SIGNED_IN = booleanPreferencesKey("signed_in")
        val IS_DEMO = booleanPreferencesKey("is_demo")
        val SERVER_URL = stringPreferencesKey("server_url")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val ACTIVE_SPACE_ID = stringPreferencesKey("active_space_id")
        val THEME_SCHEME = stringPreferencesKey("theme_scheme")
        val APPROVAL_MODE = stringPreferencesKey("approval_mode")
        val SHOW_TOOL_ACTIVITY = booleanPreferencesKey("show_tool_activity")
        val SEND_WITH_ENTER = booleanPreferencesKey("send_with_enter")
        val SHOW_BOARD = booleanPreferencesKey("show_board")
        val SPENDING_LIMIT = doublePreferencesKey("spending_limit")
        val COLLAPSED_SECTIONS = stringSetPreferencesKey("collapsed_sections")
    }

    val session: Flow<UserSessionState> = context.dataStore.data.map { prefs ->
        UserSessionState(
            signedIn = prefs[Keys.SIGNED_IN] ?: false,
            isDemo = prefs[Keys.IS_DEMO] ?: false,
            serverUrl = prefs[Keys.SERVER_URL] ?: "https://app.rakazo.com",
            userName = prefs[Keys.USER_NAME] ?: "Marek",
            userEmail = prefs[Keys.USER_EMAIL] ?: "marek@rakazo.local",
            activeSpaceId = prefs[Keys.ACTIVE_SPACE_ID] ?: "space_personal",
            themeScheme = prefs[Keys.THEME_SCHEME] ?: "dark",
            approvalMode = prefs[Keys.APPROVAL_MODE] ?: "ask",
            showToolActivity = prefs[Keys.SHOW_TOOL_ACTIVITY] ?: true,
            sendWithEnter = prefs[Keys.SEND_WITH_ENTER] ?: true,
            showBoard = prefs[Keys.SHOW_BOARD] ?: true,
            monthlySpendingLimitUsd = prefs[Keys.SPENDING_LIMIT] ?: 50.0,
            collapsedSections = prefs[Keys.COLLAPSED_SECTIONS] ?: emptySet()
        )
    }

    suspend fun signIn(
        serverUrl: String,
        userName: String,
        userEmail: String,
        isDemo: Boolean,
        activeSpaceId: String = "space_personal"
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SIGNED_IN] = true
            prefs[Keys.IS_DEMO] = isDemo
            prefs[Keys.SERVER_URL] = serverUrl
            prefs[Keys.USER_NAME] = userName
            prefs[Keys.USER_EMAIL] = userEmail
            if (!prefs.contains(Keys.ACTIVE_SPACE_ID)) {
                prefs[Keys.ACTIVE_SPACE_ID] = activeSpaceId
            }
        }
    }

    suspend fun signOut() {
        context.dataStore.edit { prefs ->
            prefs[Keys.SIGNED_IN] = false
        }
    }

    suspend fun setActiveSpace(spaceId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_SPACE_ID] = spaceId }
    }

    suspend fun setThemeScheme(scheme: String) {
        context.dataStore.edit { it[Keys.THEME_SCHEME] = scheme }
    }

    suspend fun setApprovalMode(mode: String) {
        context.dataStore.edit { it[Keys.APPROVAL_MODE] = mode }
    }

    suspend fun setShowToolActivity(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TOOL_ACTIVITY] = enabled }
    }

    suspend fun setSendWithEnter(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SEND_WITH_ENTER] = enabled }
    }

    suspend fun setShowBoard(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_BOARD] = enabled }
    }

    suspend fun setSpendingLimit(limitUsd: Double) {
        context.dataStore.edit { it[Keys.SPENDING_LIMIT] = limitUsd }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name }
    }

    suspend fun toggleCollapsedSection(sectionKey: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COLLAPSED_SECTIONS] ?: emptySet()
            prefs[Keys.COLLAPSED_SECTIONS] = if (sectionKey in current) {
                current - sectionKey
            } else {
                current + sectionKey
            }
        }
    }
}
