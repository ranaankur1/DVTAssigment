package com.test.authloginappui.state

/**
 * Represents the UI state of the authentication screen.
 *
 * This state is immutable and contains all information required to render
 * the login screen including validation errors, loading state,
 * failed attempt tracking, and temporary lockout information.
 *
 * Derived properties such as [canSubmit] and [isBlocked] encapsulate
 * UI logic to keep the ViewModel clean and focused on business rules.
 */
data class AuthUiState(
    val username: String = "",
    val password: String = "",
    val rememberUser: Boolean = false,
    val isLoading: Boolean = false,
    val failedAttempts: Int = 0,
    val errorMessage: String? = null,
    val blockExpiresAt: Long? = null
) {

    /**
     * User is blocked if the current time is before block expiration
     */
    val isBlocked: Boolean
        get() = blockExpiresAt?.let { it > System.currentTimeMillis() } ?: false

    /**
     * Submit button enabled only when inputs are valid and not loading
     */
    val canSubmit: Boolean
        get() = isUsernameValid() &&
                isPasswordValid() &&
                !isLoading &&
                !isBlocked

    /**
     * Username validation error
     */
    val usernameError: String?
        get() = when {
            username.isNotEmpty() && username.length < 3 ->
                "Username must be at least 3 characters"
            username.contains(" ") ->
                "Username cannot contain spaces"
            else -> null
        }

    /**
     * Password validation error
     */
    val passwordError: String?
        get() = when {
            password.isEmpty() -> null
            password.length < 8 -> "Password must be at least 8 characters"
            !password.any { it.isUpperCase() } -> "Password must contain uppercase letter"
            !password.any { it.isLowerCase() } -> "Password must contain lowercase letter"
            !password.any { it.isDigit() } -> "Password must contain a number"
            !password.any { !it.isLetterOrDigit() } -> "Password must contain special character"
            else -> null
        }

    private fun isUsernameValid(): Boolean =
        username.length >= 3 && !username.contains(" ")

    private fun isPasswordValid(): Boolean =
        password.length >= 8
}
