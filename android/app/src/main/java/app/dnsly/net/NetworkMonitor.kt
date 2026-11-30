package app.dnsly.net

import android.app.PendingIntent
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log

/** Routes the native probe and forwarder through Wi-Fi, with optional mobile fallback. */
class NetworkMonitor(
    context: Context,
    private var allowMobile: Boolean,
    private val onChange: (Boolean) -> Unit,
) {
    private val cm = context.getSystemService(ConnectivityManager::class.java)
    private val wifiNetworks = linkedSetOf<Network>()
    private val mobileNetworks = linkedSetOf<Network>()
    private var boundNetwork: Network? = null

    private val wifiCallback = callbackFor(wifiNetworks)
    private val mobileCallback = callbackFor(mobileNetworks)

    private fun callbackFor(networks: MutableSet<Network>) = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = updateNetworks(networks, network, available = true)

        override fun onLost(network: Network) = updateNetworks(networks, network, available = false)
    }

    @Synchronized
    private fun updateNetworks(networks: MutableSet<Network>, network: Network, available: Boolean) {
        if (available) networks.add(network) else networks.remove(network)
        selectNetwork()
    }

    @Synchronized
    fun setAllowMobile(allowed: Boolean) {
        allowMobile = allowed
        selectNetwork()
    }

    private fun selectNetwork() {
        val previous = boundNetwork
        boundNetwork = selectDnsNetwork(previous, wifiNetworks, mobileNetworks, allowMobile, cm::bindProcessToNetwork)
        if (boundNetwork == previous) return
        if (boundNetwork == null) cm.bindProcessToNetwork(null)
        onChange(boundNetwork != null)
    }

    private fun requestFor(transport: Int): NetworkRequest = NetworkRequest.Builder()
        .addTransportType(transport)
        .build()

    fun start() {
        cm.registerNetworkCallback(requestFor(NetworkCapabilities.TRANSPORT_WIFI), wifiCallback)
        cm.registerNetworkCallback(requestFor(NetworkCapabilities.TRANSPORT_CELLULAR), mobileCallback)
    }

    fun setReconnectEvent(event: PendingIntent, enabled: Boolean, includeMobile: Boolean) {
        try {
            if (enabled) {
                val request = NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                if (includeMobile) request.addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
                cm.registerNetworkCallback(request.build(), event)
            } else {
                cm.unregisterNetworkCallback(event)
            }
        } catch (e: RuntimeException) {
            Log.w("Dnsly", "Could not update the network reconnect event", e)
        }
    }
}

internal fun <NetworkId : Any> selectDnsNetwork(
    current: NetworkId?,
    wifi: Set<NetworkId>,
    mobile: Set<NetworkId>,
    allowMobile: Boolean,
    bind: (NetworkId) -> Boolean,
): NetworkId? {
    fun select(networks: Set<NetworkId>): NetworkId? =
        current?.takeIf(networks::contains) ?: networks.firstOrNull(bind)

    return select(wifi) ?: if (allowMobile) select(mobile) else null
}
