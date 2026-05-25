package com.test.authloginappui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.test.authloginappui.data.AuthRepository
import com.test.authloginappui.network.ConnectivityObserver

class AuthViewModelFactory(
    private val authDataSource: AuthRepository,
    private val connectivityObserver: ConnectivityObserver
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(
                authDataSource,
                connectivityObserver
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
