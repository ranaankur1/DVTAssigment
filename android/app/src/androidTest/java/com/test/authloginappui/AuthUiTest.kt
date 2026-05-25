package com.test.authloginappui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class AuthUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun login_button_disabled_when_inputs_are_empty() {
        composeRule
            .onNodeWithTag("loginButton")
            .assertIsNotEnabled()
    }

    @Test
    fun shows_error_on_invalid_login() {
        composeRule
            .onNodeWithTag("usernameField")
            .performTextInput("cbanka")

        composeRule
            .onNodeWithTag("passwordField")
            .performTextInput("wrongpass")

        composeRule
            .onNodeWithTag("loginButton")
            .performClick()

        composeRule
            .onNodeWithTag("errorText")
            .assertIsDisplayed()
    }

    @Test
    fun successful_login_navigates_to_welcome_screen() {
        composeRule
            .onNodeWithTag("usernameField")
            .performTextInput("cbanka")

        composeRule
            .onNodeWithTag("passwordField")
            .performTextInput("banka123")

        composeRule
            .onNodeWithTag("loginButton")
            .performClick()

        composeRule
            .onNodeWithText("Welcome")
            .assertIsDisplayed()
    }

    @Test
    fun remember_me_toggle_can_be_checked() {
        composeRule
            .onNodeWithTag("rememberToggle")
            .performClick()

        composeRule
            .onNodeWithTag("rememberToggle")
            .assertIsOn()
    }

    @Test
    fun offline_error_message_is_shown() {
        composeRule
            .onNodeWithTag("usernameField")
            .performTextInput("cbanka")

        composeRule
            .onNodeWithTag("passwordField")
            .performTextInput("banka123")

        composeRule
            .onNodeWithTag("loginButton")
            .performClick()

        composeRule
            .onNodeWithTag("errorText")
            .assertIsDisplayed()
    }

}