package com.example.core

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

object NetworkMonitor {
    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
        val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val isValidated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val hasTransport = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        return hasInternet && (isValidated || hasTransport)
    }
}

@Composable
fun rememberNetworkStatus(): Pair<Boolean, () -> Boolean> {
    val context = LocalContext.current.applicationContext
    val isOnlineState = remember(context) { mutableStateOf(NetworkMonitor.isOnline(context)) }

    DisposableEffect(context) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
            onDispose {}
        } else {
            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    isOnlineState.value = NetworkMonitor.isOnline(context)
                }

                override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                    isOnlineState.value = NetworkMonitor.isOnline(context)
                }

                override fun onLost(network: Network) {
                    isOnlineState.value = NetworkMonitor.isOnline(context)
                }

                override fun onUnavailable() {
                    isOnlineState.value = false
                }
            }

            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()

            runCatching {
                cm.registerNetworkCallback(request, callback)
            }.onFailure {
                isOnlineState.value = NetworkMonitor.isOnline(context)
            }

            onDispose {
                runCatching { cm.unregisterNetworkCallback(callback) }
            }
        }
    }

    val refreshCheck: () -> Boolean = {
        val fresh = NetworkMonitor.isOnline(context)
        isOnlineState.value = fresh
        fresh
    }

    return isOnlineState.value to refreshCheck
}
