package com.example.player

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap

fun isCurrentlyOnline(context: Context): Boolean {
    val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return true
    return runCatching {
        val active = cm.activeNetwork ?: return@runCatching false
        val caps = cm.getNetworkCapabilities(active) ?: return@runCatching false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(true)
}

fun observeIsOnline(context: Context): Flow<Boolean> = callbackFlow {
    val appContext = context.applicationContext
    val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    if (cm == null) {
        trySend(true)
        awaitClose {}
        return@callbackFlow
    }

    val validNetworks: MutableSet<Network> = Collections.newSetFromMap(ConcurrentHashMap())

    fun emitCurrent() {
        val online = validNetworks.isNotEmpty() || isCurrentlyOnline(appContext)
        trySend(online)
    }

    val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            val caps = runCatching { cm.getNetworkCapabilities(network) }.getOrNull()
            if (caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) != false) {
                validNetworks.add(network)
            }
            emitCurrent()
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            if (networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                validNetworks.add(network)
            } else {
                validNetworks.remove(network)
            }
            emitCurrent()
        }

        override fun onLost(network: Network) {
            validNetworks.remove(network)
            val anyActive = runCatching {
                val active = cm.activeNetwork
                active != null && active != network &&
                    (cm.getNetworkCapabilities(active)
                        ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true)
            }.getOrDefault(false)
            trySend(validNetworks.isNotEmpty() || anyActive)
        }

        override fun onUnavailable() {
            validNetworks.clear()
            trySend(false)
        }
    }

    trySend(isCurrentlyOnline(appContext))
    val registered = runCatching {
        cm.registerDefaultNetworkCallback(callback)
        true
    }.getOrDefault(false)

    awaitClose {
        if (registered) {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }
}.distinctUntilChanged()
