package com.test.authloginappui.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.test.authloginappui.viewmodel.AuthViewModel
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * Composable login screen.
 *
 * Displays:
 * - Username and password inputs
 * - Remember-me option
 * - Login button with loading indicator
 * - Validation and error messages
 *
 * Observes [AuthViewModel.uiState] to render UI reactively.
 */
@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    // Navigate on success
    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collect {
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {

        TextField(
            value = state.username,
            onValueChange = viewModel::onUsernameChanged,
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
                .testTag("usernameField")
                .semantics {
                    contentDescription = "Username input field"
                }


        )

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChanged,
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth()
                .testTag("passwordField")
                .semantics {
                    contentDescription = "Password input field"
                },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { viewModel.submitLogin() }
            )

        )

        Spacer(modifier = Modifier.height(8.dp))

        Row {
            Checkbox(
                checked = state.rememberUser,
                onCheckedChange = viewModel::onRememberUserChanged,
                modifier = Modifier.testTag("rememberToggle")
                    .semantics {
                        contentDescription = "Remember me checkbox"
                    }
            )
            Text("Remember me")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { viewModel.submitLogin() },
            enabled = state.canSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("loginButton")
                .semantics {
                    contentDescription = if (state.canSubmit) {
                        "Login button"
                    } else {
                        "Login button disabled. Fill all required fields"
                    }
                }
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Login")
            }
        }

        state.errorMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("errorText"))
        }
    }
}
