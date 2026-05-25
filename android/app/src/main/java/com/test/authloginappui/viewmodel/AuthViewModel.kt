package com.test.authloginappui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.test.authloginappui.network.ConnectivityObserver
import com.test.authloginappui.data.AuthRepository
import com.test.authloginappui.state.AuthUiState
import com.test.authloginappui.util.LoginErrorMessages
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

private const val BLOCK_DURATION_MS = 1 * 60 * 1000L // 1 minute

/**
 * ViewModel responsible for handling authentication logic.
 *
 * Responsibilities:
 * - Managing login form state
 * - Handling validation and submission
 * - Enforcing lockout after multiple failed attempts
 * - Persisting remember-me tokens
 * - Handling offline scenarios
 * - Emitting navigation events on successful login
 *
 * Business Rules:
 * - User is blocked after 3 failed login attempts
 * - Block duration is time-based
 * - Login is prevented when offline
 */
class AuthViewModel(
    private val authDataSource: AuthRepository,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val navigationEventsChannel = Channel<Unit>(Channel.BUFFERED)
    val navigationEvents = navigationEventsChannel.receiveAsFlow()

    init {
        restoreSessionIfAvailable()
        restoreLockoutIfActive()
    }

    private fun restoreSessionIfAvailable() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val token = authDataSource.getSavedToken()
            if (!token.isNullOrEmpty()) {
                _uiState.update {
                    it.copy(
                        rememberUser = true,
                        isLoading = false
                    )
                }
                navigationEventsChannel.trySend(Unit)
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun restoreLockoutIfActive() {
        viewModelScope.launch {
            val storedBlockTime = authDataSource.getBlockTimestamp()
            if (storedBlockTime != null && storedBlockTime > System.currentTimeMillis()) {
                _uiState.update { it.copy(blockExpiresAt = storedBlockTime) }
            } else {
                authDataSource.clearBlockTimestamp()
            }
        }
    }

    fun onUsernameChanged(value: String) {
        val sanitized = value
            .trim()
            .replace(Regex("[^a-zA-Z0-9._@-]"), "")
            .take(50)

        _uiState.update {
            it.copy(
                username = sanitized,
                errorMessage = null
            )
        }
    }

    fun onPasswordChanged(value: String) {
        val sanitized = value
            .trim()
            .take(100)

        _uiState.update {
            it.copy(
                password = sanitized,
                errorMessage = null
            )
        }
    }

    fun onRememberUserChanged(value: Boolean) {
        _uiState.update { it.copy(rememberUser = value) }
    }

    fun submitLogin() {
        if (uiState.value.isLoading) return
        viewModelScope.launch {
            val state = _uiState.value

            if (uiState.value.username.isBlank() && uiState.value.password.isBlank()) {
                updateError(LoginErrorMessages.EMPTY_CREDENTIALS)
                return@launch
            }

            if (uiState.value.username.isBlank()) {
                updateError(LoginErrorMessages.EMPTY_USERNAME)
                return@launch
            }

            if (uiState.value.password.isBlank()) {
                updateError(LoginErrorMessages.EMPTY_PASSWORD)
                return@launch
            }

            if (state.isBlocked) {
                showBlockMessage(state.blockExpiresAt!!)
                return@launch
            }

            if (!connectivityObserver.isConnected()) {
                _uiState.update { it.copy(errorMessage = LoginErrorMessages.NO_NETWORK) }
                return@launch
            }

            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authDataSource.login(state.username, state.password)

            result.fold(
                onSuccess = { token ->
                    onLoginSuccess(token, state.rememberUser)
                },
                onFailure = { exception ->
                    handleLoginError(exception)
                }
            )
        }
    }

    private fun onLoginSuccess(token: String, rememberUser: Boolean) {
        if (uiState.value.rememberUser) authDataSource.saveToken(token)

        authDataSource.clearBlockTimestamp()

        _uiState.update {
            it.copy(
                isLoading = false,
                failedAttempts = 0,
                blockExpiresAt = null
            )
        }

        navigationEventsChannel.trySend(Unit)
    }

    private fun onLoginFailure() {
        val attempts = _uiState.value.failedAttempts + 1
        val blockTime =
            if (attempts >= 3) System.currentTimeMillis() + BLOCK_DURATION_MS else null

        if (blockTime != null) authDataSource.saveBlockTimestamp(blockTime)

        _uiState.update {
            it.copy(
                failedAttempts = it.failedAttempts+1,
                blockExpiresAt = blockTime,
                isLoading = false,
                errorMessage = LoginErrorMessages.AUTHENTICATION_FAILED
            )
        }
    }

    private fun showBlockMessage(blockUntil: Long) {
        val remainingMinutes =
            ((blockUntil - System.currentTimeMillis()) / 60000) + 1

        _uiState.update {
            it.copy(
                errorMessage = "Account locked. Try again in $remainingMinutes minute(s)."
            )
        }
    }

    fun resetState() {
        viewModelScope.launch {
            authDataSource.clearSavedToken()
            authDataSource.clearBlockTimestamp()
            _uiState.value = AuthUiState()
        }
    }


    private fun handleLoginError(exception: Throwable) {
        if (exception.message == LoginErrorMessages.AUTHENTICATION_FAILED || exception.message == null) {
            onLoginFailure()
        } else {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Unexpected error occurred. Please try again."
                )
            }
        }
    }

    private fun updateError(message: String) {
        _uiState.update {
            it.copy(
                errorMessage = message,
                isLoading = false
            )
        }
    }
}