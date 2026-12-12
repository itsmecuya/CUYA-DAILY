package com.example.connectivity

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import java.util.concurrent.atomic.AtomicReference

private const val TAG = "CUYA_CONNECTIVITY"

enum class ConnectivityStatus {
    OFFLINE,
    CHECKING,
    LIMITED,
    CONNECTED,
}

enum class NetworkTransport {
    NONE,
    WIFI,
    CELLULAR,
    ETHERNET,
    VPN,
    OTHER,
}

data class ConnectivityDiagnostics(
    val transport: NetworkTransport = NetworkTransport.NONE,
    val hasInternetCapability: Boolean = false,
    val isValidated: Boolean = false,
    val isCaptivePortal: Boolean = false,
    val isMetered: Boolean = false,
    val sdkInt: Int = Build.VERSION.SDK_INT,
    val lastError: String? = null,
)

data class ConnectivityState(
    val status: ConnectivityStatus = ConnectivityStatus.CHECKING,
    val isMetered: Boolean = false,
    val diagnostics: ConnectivityDiagnostics = ConnectivityDiagnostics(),
    val lastConnectedAtEpochMs: Long? = null,
) {
    val isOnline: Boolean
        get() = status == ConnectivityStatus.CONNECTED
}

fun mapNetworkCapabilities(
    hasActiveNetwork: Boolean,
    hasInternetCapability: Boolean,
    isValidated: Boolean,
    isMetered: Boolean,
    transport: NetworkTransport = NetworkTransport.NONE,
    isCaptivePortal: Boolean = false,
    sdkInt: Int = Build.VERSION.SDK_INT,
    lastError: String? = null,
    lastConnectedAtEpochMs: Long? = null,
): ConnectivityState {
    val diag = ConnectivityDiagnostics(
        transport = if (hasActiveNetwork) transport else NetworkTransport.NONE,
        hasInternetCapability = hasActiveNetwork && hasInternetCapability,
        isValidated = hasActiveNetwork && isValidated,
        isCaptivePortal = hasActiveNetwork && isCaptivePortal,
        isMetered = hasActiveNetwork && isMetered,
        sdkInt = sdkInt,
        lastError = lastError,
    )
    if (!hasActiveNetwork) {
        return ConnectivityState(
            status = ConnectivityStatus.OFFLINE,
            isMetered = false,
            diagnostics = diag,
            lastConnectedAtEpochMs = lastConnectedAtEpochMs,
        )
    }
    if (!hasInternetCapability || isCaptivePortal) {
        return ConnectivityState(
            status = ConnectivityStatus.LIMITED,
            isMetered = isMetered,
            diagnostics = diag,
            lastConnectedAtEpochMs = lastConnectedAtEpochMs,
        )
    }
    val status = if (isValidated) ConnectivityStatus.CONNECTED else ConnectivityStatus.LIMITED
    return ConnectivityState(
        status = status,
        isMetered = isMetered,
        diagnostics = diag,
        lastConnectedAtEpochMs = lastConnectedAtEpochMs,
    )
}

private fun resolveTransport(caps: NetworkCapabilities): NetworkTransport = when {
    caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> NetworkTransport.VPN
    caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkTransport.WIFI
    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkTransport.CELLULAR
    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkTransport.ETHERNET
    else -> NetworkTransport.OTHER
}

/**
 * Thread-safe, lifecycle-aware Android connectivity monitor.
 *
 * Forensic hardening:
 * - Uses AtomicReference for trackedNetwork across ConnectivityThread callbacks.
 * - Reads capabilities from the specific callback Network handle.
 * - Never silently swallows callback registration errors (records error type in diagnostics + logs).
 * - Logs non-sensitive transitions under tag CUYA_CONNECTIVITY for real-device ADB diagnosis.
 * - Preserves lastConnectedAtEpochMs across temporary drops.
 */
class NetworkMonitor(context: Context) {
    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    @Volatile
    private var lastConnectedMs: Long? = null

    fun currentState(): ConnectivityState {
        val cm = connectivityManager
            ?: return ConnectivityState(
                status = ConnectivityStatus.OFFLINE,
                diagnostics = ConnectivityDiagnostics(lastError = "ConnectivityManagerUnavailable"),
                lastConnectedAtEpochMs = lastConnectedMs,
            )
        val activeNetwork = runCatching { cm.activeNetwork }.getOrElse { err ->
            Log.w(TAG, "activeNetwork lookup failed: ${err.javaClass.simpleName}")
            return ConnectivityState(
                status = ConnectivityStatus.OFFLINE,
                diagnostics = ConnectivityDiagnostics(lastError = err.javaClass.simpleName),
                lastConnectedAtEpochMs = lastConnectedMs,
            )
        } ?: return ConnectivityState(
            status = ConnectivityStatus.OFFLINE,
            lastConnectedAtEpochMs = lastConnectedMs,
        )

        val caps = runCatching { cm.getNetworkCapabilities(activeNetwork) }.getOrNull()
            ?: return ConnectivityState(
                status = ConnectivityStatus.CHECKING,
                lastConnectedAtEpochMs = lastConnectedMs,
            )
        return stateFromCapabilities(caps)
    }

    private fun stateFromCapabilities(caps: NetworkCapabilities): ConnectivityState {
        val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val internet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val captive = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL)
        if (internet && validated && !captive) {
            lastConnectedMs = System.currentTimeMillis()
        }
        return mapNetworkCapabilities(
            hasActiveNetwork = true,
            hasInternetCapability = internet,
            isValidated = validated,
            isMetered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED),
            transport = resolveTransport(caps),
            isCaptivePortal = captive,
            lastConnectedAtEpochMs = lastConnectedMs,
        )
    }

    val stateFlow: Flow<ConnectivityState> = callbackFlow {
        val cm = connectivityManager
        if (cm == null) {
            Log.w(TAG, "ConnectivityManager is null")
            trySend(
                ConnectivityState(
                    status = ConnectivityStatus.OFFLINE,
                    diagnostics = ConnectivityDiagnostics(lastError = "ConnectivityManagerNull"),
                )
            )
            close()
            return@callbackFlow
        }

        val trackedNetwork = AtomicReference<Network?>(runCatching { cm.activeNetwork }.getOrNull())
        val initial = currentState()
        Log.d(TAG, "initial status=${initial.status} transport=${initial.diagnostics.transport} internet=${initial.diagnostics.hasInternetCapability} validated=${initial.diagnostics.isValidated}")
        trySend(initial)

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trackedNetwork.set(network)
                val caps = runCatching { cm.getNetworkCapabilities(network) }.getOrNull()
                val next = if (caps != null) {
                    stateFromCapabilities(caps)
                } else {
                    ConnectivityState(ConnectivityStatus.CHECKING, lastConnectedAtEpochMs = lastConnectedMs)
                }
                Log.d(TAG, "onAvailable status=${next.status} transport=${next.diagnostics.transport} validated=${next.diagnostics.isValidated}")
                trySend(next)
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities,
            ) {
                trackedNetwork.set(network)
                val next = stateFromCapabilities(networkCapabilities)
                Log.d(TAG, "onCapabilitiesChanged status=${next.status} transport=${next.diagnostics.transport} internet=${next.diagnostics.hasInternetCapability} validated=${next.diagnostics.isValidated} captive=${next.diagnostics.isCaptivePortal}")
                trySend(next)
            }

            override fun onLost(network: Network) {
                val current = trackedNetwork.get()
                if (current == null || current == network) {
                    val replacement = runCatching { cm.activeNetwork }.getOrNull()
                    if (replacement != null && replacement != network) {
                        trackedNetwork.set(replacement)
                        val caps = runCatching { cm.getNetworkCapabilities(replacement) }.getOrNull()
                        val next = if (caps != null) {
                            stateFromCapabilities(caps)
                        } else {
                            ConnectivityState(ConnectivityStatus.CHECKING, lastConnectedAtEpochMs = lastConnectedMs)
                        }
                        Log.d(TAG, "onLost handover status=${next.status}")
                        trySend(next)
                    } else {
                        trackedNetwork.set(null)
                        Log.d(TAG, "onLost -> OFFLINE")
                        trySend(ConnectivityState(ConnectivityStatus.OFFLINE, lastConnectedAtEpochMs = lastConnectedMs))
                    }
                }
            }

            override fun onUnavailable() {
                trackedNetwork.set(null)
                Log.d(TAG, "onUnavailable -> OFFLINE")
                trySend(ConnectivityState(ConnectivityStatus.OFFLINE, lastConnectedAtEpochMs = lastConnectedMs))
            }
        }

        runCatching {
            cm.registerDefaultNetworkCallback(callback)
        }.onFailure { err ->
            Log.e(TAG, "registerDefaultNetworkCallback failed: ${err.javaClass.simpleName}")
            trySend(
                ConnectivityState(
                    status = ConnectivityStatus.OFFLINE,
                    diagnostics = ConnectivityDiagnostics(lastError = err.javaClass.simpleName),
                    lastConnectedAtEpochMs = lastConnectedMs,
                )
            )
        }

        awaitClose {
            Log.d(TAG, "unregisterDefaultNetworkCallback")
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }.distinctUntilChanged()
}
