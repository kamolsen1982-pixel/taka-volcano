package com.example.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists the opaque server-issued session token and active user id across app launches.
 * Passwords are never stored locally.
 */
class SessionManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _activeUserId = MutableStateFlow(readValidUserId())
    val activeUserId: StateFlow<String?> = _activeUserId.asStateFlow()

    private val _activeUserRole = MutableStateFlow(prefs.getString(KEY_ACTIVE_USER_ROLE, "user") ?: "user")
    val activeUserRole: StateFlow<String> = _activeUserRole.asStateFlow()

    private fun readValidUserId(): String? {
        val uid = prefs.getString(KEY_ACTIVE_USER_ID, null)?.takeIf { it.isNotBlank() }
        val token = prefs.getString(KEY_SESSION_TOKEN, null)?.takeIf { it.isNotBlank() }
        return if (uid != null && token != null) uid else null
    }

    fun getCurrentUserId(): String? = readValidUserId()

    fun getSessionToken(): String? =
        prefs.getString(KEY_SESSION_TOKEN, null)?.takeIf { it.isNotBlank() }

    fun setSession(userId: String, sessionToken: String, role: String = "user") {
        prefs.edit()
            .putString(KEY_ACTIVE_USER_ID, userId)
            .putString(KEY_SESSION_TOKEN, sessionToken)
            .putString(KEY_ACTIVE_USER_ROLE, role)
            .apply()
        _activeUserId.value = userId
        _activeUserRole.value = role
    }

    fun updateRole(role: String) {
        prefs.edit().putString(KEY_ACTIVE_USER_ROLE, role).apply()
        _activeUserRole.value = role
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_ACTIVE_USER_ID)
            .remove(KEY_SESSION_TOKEN)
            .remove(KEY_ACTIVE_USER_ROLE)
            .apply()
        _activeUserId.value = null
        _activeUserRole.value = "user"
    }

    companion object {
        private const val PREFS_NAME = "taka_volcano_session"
        private const val KEY_ACTIVE_USER_ID = "active_user_id"
        private const val KEY_SESSION_TOKEN = "session_token"
        private const val KEY_ACTIVE_USER_ROLE = "active_user_role"
    }
}
