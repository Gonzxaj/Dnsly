package app.dnsly.core

/** Executes VPN lifecycle commands in the Android host. */
internal interface VpnControl {
    fun startVpn()
    fun stopVpn()
}
