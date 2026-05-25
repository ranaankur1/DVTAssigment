package com.test.authloginappui.network

import android.Manifest
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.annotation.RequiresPermission

/**
 * Utility class used to determine current network connectivity state.
 *
 * Provides a simple method to check whether the device
 * currently has an active internet connection.
 */
open class ConnectivityObserver(
    private val context: Context
) {

    /**
     * Returns true if device has an active internet connection.
     */
    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    open fun isConnected(): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val network = connectivityManager.activeNetwork ?: return false
        val capabilities =
            connectivityManager.getNetworkCapabilities(network) ?: return false

        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
    }
}
