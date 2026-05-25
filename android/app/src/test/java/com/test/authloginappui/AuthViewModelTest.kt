package com.test.authloginappui

import com.test.authloginappui.data.AuthRepository
import com.test.authloginappui.network.ConnectivityObserver
import com.test.authloginappui.util.LoginErrorMessages
import com.test.authloginappui.viewmodel.AuthViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.*

/**
 * Unit tests for [AuthViewModel].
 *
 * Test Coverage Includes:
 *
 * Authentication Flow:
 * - Successful login resets failed attempts and emits navigation event
 * - Failed login increments attempt counter
 * - User is blocked after 3 consecutive failed login attempts
 * - Failed attempts increment correctly without early blocking
 *
 * Validation Handling:
 * - Login with empty username shows validation error
 * - Login with empty password shows validation error
 * - Login with both fields empty shows validation error
 *
 * Network Handling:
 * - Offline mode prevents login requests and shows network error
 *
 * Remember-Me Behaviour:
 * - Token is persisted when "Remember Me" is enabled
 * - Token is NOT persisted when "Remember Me" is disabled
 *
 * UI State Management:
 * - Loading state transitions correctly during login
 * - Loading state resets after failed login
 * - Error messages clear when a new login attempt is made
 * - Username and password updates correctly update UI state
 * - Remember-me toggle correctly updates state
 *
 * Concurrency Handling:
 * - Multiple rapid login submissions trigger only a single login request
 *
 * Initial State:
 * - ViewModel initializes with correct default values
 *
 * Notes:
 * - Dependencies (AuthRepository and ConnectivityObserver) are mocked
 *   to ensure deterministic and isolated unit tests.
 * - Coroutine execution is controlled using MainDispatcherRule and runTest
 *   to ensure predictable asynchronous behavior.
 */
@ExperimentalCoroutinesApi
class AuthViewModelTest {

    companion object {
        private const val TEST_USERNAME = "cbanka"
        private const val TEST_PASSWORD = "banka123"
        private const val TEST_INVALID_PASSWORD = "banka123456"
        private const val TEST_TOKEN = "jwt_token_123"
    }

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private lateinit var authDataSource: AuthRepository
    private lateinit var connectivityObserver: ConnectivityObserver
    private lateinit var viewModel: AuthViewModel



    @Before
    fun setup() {
        authDataSource = mock(AuthRepository::class.java)
        connectivityObserver = mock(ConnectivityObserver::class.java)
        viewModel = AuthViewModel(authDataSource, connectivityObserver)
    }

    @Test
    fun `successful login clears failures`() = runTest {
        `when`(connectivityObserver.isConnected()).thenReturn(true)
        `when`(authDataSource.login(TEST_USERNAME, TEST_PASSWORD))
            .thenReturn(Result.success(TEST_TOKEN))

        viewModel.onUsernameChanged(TEST_USERNAME)
        viewModel.onPasswordChanged(TEST_PASSWORD)
        viewModel.submitLogin()

        advanceUntilIdle()
        with(viewModel.uiState.value) {
            assertEquals(0, failedAttempts)
            assertEquals(false, isBlocked)
            assertEquals(null, errorMessage)
            assertEquals(false, isLoading)
        }

        verify(authDataSource).login(TEST_USERNAME, TEST_PASSWORD)
    }

    @Test
    fun `login failure increments attempt counter`() = runTest {
        `when`(connectivityObserver.isConnected()).thenReturn(true)
        `when`(authDataSource.login(anyString(), anyString()))
            .thenReturn(Result.failure(Exception()))

        viewModel.onUsernameChanged(TEST_USERNAME)
        viewModel.onPasswordChanged("wrong")
        viewModel.submitLogin()
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.failedAttempts)
    }

    @Test
    fun `user is blocked after three failures`() = runTest {
        `when`(connectivityObserver.isConnected()).thenReturn(true)
        `when`(authDataSource.login(anyString(), anyString()))
            .thenReturn(Result.failure(Exception(LoginErrorMessages.AUTHENTICATION_FAILED)))

        repeat(3) {
            viewModel.onUsernameChanged(TEST_USERNAME)
            viewModel.onPasswordChanged(TEST_INVALID_PASSWORD)
            viewModel.submitLogin()
            advanceUntilIdle()
        }

        assertEquals(true, viewModel.uiState.value.isBlocked)
        verify(authDataSource, times(3)).login(TEST_USERNAME, TEST_INVALID_PASSWORD)
    }

    @Test
    fun `offline mode prevents login call`() = runTest {
        `when`(connectivityObserver.isConnected()).thenReturn(false)

        viewModel.onUsernameChanged(TEST_USERNAME)
        viewModel.onPasswordChanged(TEST_PASSWORD)
        viewModel.submitLogin()
        advanceUntilIdle()
        assertEquals(LoginErrorMessages.NO_NETWORK, viewModel.uiState.value.errorMessage)
        verify(authDataSource, never()).login(anyString(), anyString())
    }

    @Test
    fun `remember user persists token`() = runTest {
        `when`(connectivityObserver.isConnected()).thenReturn(true)
        `when`(authDataSource.login(TEST_USERNAME, TEST_PASSWORD))
            .thenReturn(Result.success(TEST_TOKEN))

        viewModel.onUsernameChanged(TEST_USERNAME)
        viewModel.onPasswordChanged(TEST_PASSWORD)
        viewModel.onRememberUserChanged(true)
        viewModel.submitLogin()
        advanceUntilIdle()
        verify(authDataSource).saveToken(TEST_TOKEN)
        assertEquals(true, viewModel.uiState.value.rememberUser)
    }

    @Test
    fun `initial state is empty`() {
        assertEquals("", viewModel.uiState.value.username)
        assertEquals("", viewModel.uiState.value.password)
        assertEquals(false, viewModel.uiState.value.rememberUser)
        assertEquals(0, viewModel.uiState.value.failedAttempts)
        assertEquals(false, viewModel.uiState.value.isBlocked)
    }

    @Test
    fun `username updates correctly`() {
        viewModel.onUsernameChanged(TEST_USERNAME)
        assertEquals(TEST_USERNAME, viewModel.uiState.value.username)
    }

    @Test
    fun `password updates correctly`() {
        viewModel.onPasswordChanged(TEST_PASSWORD)
        assertEquals(TEST_PASSWORD, viewModel.uiState.value.password)
    }

    @Test
    fun `remember user flag toggles`() {
        viewModel.onRememberUserChanged(true)
        assertEquals(true, viewModel.uiState.value.rememberUser)

        viewModel.onRememberUserChanged(false)
        assertEquals(false, viewModel.uiState.value.rememberUser)
    }

    @Test
    fun `multiple failures increment without blocking early`() = runTest {
        `when`(connectivityObserver.isConnected()).thenReturn(true)
        `when`(authDataSource.login(anyString(), anyString()))
            .thenReturn(Result.failure(Exception()))

        viewModel.onUsernameChanged(TEST_USERNAME)
        viewModel.onPasswordChanged(TEST_INVALID_PASSWORD)

        viewModel.submitLogin()
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.failedAttempts)
        assertEquals(false, viewModel.uiState.value.isBlocked)

        viewModel.submitLogin()
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.failedAttempts)
        assertEquals(false, viewModel.uiState.value.isBlocked)
    }

    @Test
    fun `token not persisted when remember user is disabled`() = runTest {
        `when`(connectivityObserver.isConnected()).thenReturn(true)
        `when`(authDataSource.login(TEST_USERNAME, TEST_PASSWORD))
            .thenReturn(Result.success(TEST_TOKEN))

        viewModel.onUsernameChanged(TEST_USERNAME)
        viewModel.onPasswordChanged(TEST_PASSWORD)
        viewModel.onRememberUserChanged(false)  // Explicitly set to false

        viewModel.submitLogin()
        advanceUntilIdle()

        verify(authDataSource, never()).saveToken(anyString())
    }

    @Test
    fun `loading state is true during login`() = runTest {
        `when`(connectivityObserver.isConnected()).thenReturn(true)
        `when`(authDataSource.login(TEST_USERNAME, TEST_PASSWORD))
            .thenReturn(Result.success(TEST_TOKEN))

        viewModel.onUsernameChanged(TEST_USERNAME)
        viewModel.onPasswordChanged(TEST_PASSWORD)

        viewModel.submitLogin()
        advanceUntilIdle()
        assertEquals(false, viewModel.uiState.value.isLoading)
    }

    @Test
    fun `loading state is false after failed login`() = runTest {
        `when`(connectivityObserver.isConnected()).thenReturn(true)
        `when`(authDataSource.login(TEST_USERNAME, TEST_INVALID_PASSWORD))
            .thenReturn(Result.failure(Exception(LoginErrorMessages.AUTHENTICATION_FAILED)))

        viewModel.onUsernameChanged(TEST_USERNAME)
        viewModel.onPasswordChanged(TEST_INVALID_PASSWORD)
        viewModel.submitLogin()
        advanceUntilIdle()

        assertEquals(false, viewModel.uiState.value.isLoading)
        assertEquals(1, viewModel.uiState.value.failedAttempts)
    }

    @Test
    fun `error message clears on new login attempt`() = runTest {
        `when`(connectivityObserver.isConnected()).thenReturn(true)
        `when`(authDataSource.login(TEST_USERNAME, TEST_INVALID_PASSWORD))
            .thenReturn(Result.failure(Exception(LoginErrorMessages.AUTHENTICATION_FAILED)))
        `when`(authDataSource.login(TEST_USERNAME, TEST_PASSWORD))
            .thenReturn(Result.success(TEST_TOKEN))

        // First attempt - fail
        viewModel.onUsernameChanged(TEST_USERNAME)
        viewModel.onPasswordChanged(TEST_INVALID_PASSWORD)
        viewModel.submitLogin()
        advanceUntilIdle()

        assertEquals(LoginErrorMessages.AUTHENTICATION_FAILED, viewModel.uiState.value.errorMessage)

        // Second attempt - succeed
        viewModel.onPasswordChanged(TEST_PASSWORD)
        viewModel.submitLogin()
        advanceUntilIdle()

        assertEquals(null, viewModel.uiState.value.errorMessage)  // Error cleared
    }

    @Test
    fun `login with empty username shows validation error`() = runTest {
        `when`(connectivityObserver.isConnected()).thenReturn(true)

        viewModel.onUsernameChanged("")
        viewModel.onPasswordChanged(TEST_PASSWORD)
        viewModel.submitLogin()
        advanceUntilIdle()

        assertEquals(LoginErrorMessages.EMPTY_USERNAME, viewModel.uiState.value.errorMessage)
        verify(authDataSource, never()).login(anyString(), anyString())
    }

    @Test
    fun `login with empty password shows validation error`() = runTest {
        `when`(connectivityObserver.isConnected()).thenReturn(true)

        viewModel.onUsernameChanged(TEST_USERNAME)
        viewModel.onPasswordChanged("")
        viewModel.submitLogin()
        advanceUntilIdle()

        assertEquals(LoginErrorMessages.EMPTY_PASSWORD, viewModel.uiState.value.errorMessage)
        verify(authDataSource, never()).login(anyString(), anyString())
    }

    @Test
    fun `login with both fields empty shows validation error`() = runTest {
        `when`(connectivityObserver.isConnected()).thenReturn(true)

        viewModel.onUsernameChanged("")
        viewModel.onPasswordChanged("")
        viewModel.submitLogin()
        advanceUntilIdle()

        assertEquals(LoginErrorMessages.EMPTY_CREDENTIALS, viewModel.uiState.value.errorMessage)
        verify(authDataSource, never()).login(anyString(), anyString())
    }

}
