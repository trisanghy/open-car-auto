package com.trisanghy.opencarauto.shell

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AdbEndpoint(
    val host: String,
    val port: Int,
    val serviceName: String
)

/**
 * Discovers local Android 11+ Wireless Debugging mDNS endpoints:
 * - `_adb-tls-pairing._tcp.` (one-time 6-digit pairing port)
 * - `_adb-tls-connect._tcp.` (ephemeral ADB session port)
 */
class WirelessAdbDiscovery(context: Context) {

    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as? NsdManager
    private var pairingListener: NsdManager.DiscoveryListener? = null
    private var connectListener: NsdManager.DiscoveryListener? = null

    private val _pairingEndpoint = MutableStateFlow<AdbEndpoint?>(null)
    val pairingEndpoint: StateFlow<AdbEndpoint?> = _pairingEndpoint.asStateFlow()

    private val _connectEndpoint = MutableStateFlow<AdbEndpoint?>(null)
    val connectEndpoint: StateFlow<AdbEndpoint?> = _connectEndpoint.asStateFlow()

    fun start() {
        val manager = nsdManager ?: return
        stop()

        pairingListener = createListener(PAIRING_SERVICE_TYPE) { endpoint ->
            _pairingEndpoint.value = endpoint
        }
        connectListener = createListener(CONNECT_SERVICE_TYPE) { endpoint ->
            _connectEndpoint.value = endpoint
        }

        runCatching {
            manager.discoverServices(PAIRING_SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, pairingListener)
        }
        runCatching {
            manager.discoverServices(CONNECT_SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, connectListener)
        }
    }

    fun stop() {
        val manager = nsdManager ?: return
        pairingListener?.let { runCatching { manager.stopServiceDiscovery(it) } }
        connectListener?.let { runCatching { manager.stopServiceDiscovery(it) } }
        pairingListener = null
        connectListener = null
    }

    private fun createListener(
        serviceType: String,
        onResolved: (AdbEndpoint?) -> Unit
    ): NsdManager.DiscoveryListener = object : NsdManager.DiscoveryListener {
        override fun onDiscoveryStarted(regType: String) = Unit
        override fun onStartDiscoveryFailed(type: String, errorCode: Int) = Unit
        override fun onStopDiscoveryFailed(type: String, errorCode: Int) = Unit
        override fun onDiscoveryStopped(serviceType: String) = Unit

        override fun onServiceFound(serviceInfo: NsdServiceInfo) {
            if (!serviceInfo.serviceType.contains(serviceType.removeSuffix("."))) return
            nsdManager?.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) = Unit
                override fun onServiceResolved(resolved: NsdServiceInfo) {
                    val host = resolved.host?.hostAddress ?: return
                    onResolved(AdbEndpoint(host, resolved.port, resolved.serviceName))
                }
            })
        }

        override fun onServiceLost(serviceInfo: NsdServiceInfo) {
            onResolved(null)
        }
    }

    companion object {
        const val PAIRING_SERVICE_TYPE = "_adb-tls-pairing._tcp."
        const val CONNECT_SERVICE_TYPE = "_adb-tls-connect._tcp."
    }
}
