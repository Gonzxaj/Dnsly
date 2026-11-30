package app.dnsly.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Reinitializes the network callback if Android reclaimed the Dnsly process while offline. */
class WifiReconnectReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        EngineDriver.ensure(context)
    }
}
