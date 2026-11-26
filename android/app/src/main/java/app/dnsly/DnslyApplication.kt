package app.dnsly

import android.app.Application
import android.app.PendingIntent
import android.content.Intent
import android.util.Log
import app.dnsly.core.EngineDriver
import app.dnsly.core.VpnControl
import app.dnsly.geo.GeofenceTransitionListener
import app.dnsly.notify.NotificationContentIntent
import app.dnsly.service.DnslyVpnService

internal class DnslyApplication : Application(), VpnControl, GeofenceTransitionListener, NotificationContentIntent {
    override fun startVpn() {
        startForegroundService(Intent(this, DnslyVpnService::class.java))
    }

    override fun stopVpn() {
        val service = Intent(this, DnslyVpnService::class.java)
        try {
            // The worker closes the TUN so Android unbinds the service.
            startService(service.setAction(DnslyVpnService.ACTION_STOP))
        } catch (e: Exception) {
            Log.w("Dnsly", "ACTION_STOP startService failed, falling back to stopService", e)
            stopService(service)
        }
    }

    override fun onGeofenceTransition(inside: Boolean) {
        EngineDriver.onGeofenceInside(this, inside)
    }

    override fun openAppFromNotification(): PendingIntent =
        PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
}
