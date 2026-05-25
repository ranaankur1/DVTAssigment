package com.test.authloginappui.util

/**
 * Centralized definition of authentication-related error messages.
 *
 * Keeping error messages in a single object:
 * - Improves maintainability
 * - Avoids duplication
 * - Makes future localization easier
 */
object  LoginErrorMessages {

    const val NO_NETWORK =
        "You are offline. Please check your internet connection."

    const val AUTHENTICATION_FAILED =
        "The username or password you entered is incorrect."

    const val ACCOUNT_TEMP_LOCKED =
        "Your account has been temporarily locked due to multiple failed attempts."

    const val EMPTY_PASSWORD =
        "Empty password is not allowed."

    const val EMPTY_CREDENTIALS =
        "Empty username and password are not allowed."

    const val EMPTY_USERNAME =
        "Empty username is not allowed."
}


