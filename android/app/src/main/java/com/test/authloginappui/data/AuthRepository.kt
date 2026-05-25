package com.test.authloginappui.data

import android.content.Context
import com.test.authloginappui.util.LoginErrorMessages

/**
 * Repository responsible for authentication-related data operations.
 *
 * In this sample implementation:
 * - Login is simulated with hardcoded credentials.
 * - Authentication token and lockout timestamps
 *   are stored using SharedPreferences.
 *
 * This class abstracts data persistence from the ViewModel.
 */
open class AuthRepository(context: Context) {

    companion object {
        private const val PREFS_NAME = "auth_prefs"
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_BLOCK_TIME = "block_time"
    }

    private val preferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Simulates authentication request.
     */
    open suspend fun login(username: String, password: String): Result<String> {

        return if (username == "cbanka" && password == "banka123") {
            Result.success("jwt_token_123")
        } else {
            Result.failure(Exception(LoginErrorMessages.AUTHENTICATION_FAILED))
        }
    }

    /**
     * Persist auth token when remember-me is enabled.
     */
    open fun saveToken(token: String) {
        preferences.edit()
            .putString(KEY_TOKEN, token)
            .apply()
    }

    open fun getSavedToken(): String? =
        preferences.getString(KEY_TOKEN, null)

    open fun clearSavedToken() {
        preferences.edit()
            .remove(KEY_TOKEN)
            .apply()
    }

    /**
     * Lockout handling
     */
    open fun saveBlockTimestamp(timestamp: Long) {
        preferences.edit()
            .putLong(KEY_BLOCK_TIME, timestamp)
            .apply()
    }

    open fun getBlockTimestamp(): Long? {
        val value = preferences.getLong(KEY_BLOCK_TIME, 0L)
        return if (value == 0L) null else value
    }

    open fun clearBlockTimestamp() {
        preferences.edit()
            .remove(KEY_BLOCK_TIME)
            .apply()
    }
}
