package com.test.authloginappui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.test.authloginappui.data.AuthRepository
import com.test.authloginappui.network.ConnectivityObserver
import com.test.authloginappui.ui.screen.AuthScreen
import com.test.authloginappui.ui.screen.WelcomeScreen
import com.test.authloginappui.viewmodel.AuthViewModel
import com.test.authloginappui.viewmodel.AuthViewModelFactory
import kotlinx.coroutines.flow.collectLatest

/**
 * Entry point of the application.
 *
 * Sets up ViewModel and manages simple in-memory navigation
 * between authentication and welcome screens.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val viewModel: AuthViewModel = viewModel(
                factory = AuthViewModelFactory(
                    authDataSource = AuthRepository(applicationContext),
                    connectivityObserver = ConnectivityObserver(applicationContext)
                )
            )

            var isLoggedIn by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                viewModel.navigationEvents.collect {
                    isLoggedIn = true
                }
            }

            if (isLoggedIn) {
                WelcomeScreen()
            } else {
                AuthScreen(
                    viewModel = viewModel,
                    onLoginSuccess = { isLoggedIn = true }
                )
            }
        }
    }
}
