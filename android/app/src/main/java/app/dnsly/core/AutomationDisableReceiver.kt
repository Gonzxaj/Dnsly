package app.dnsly.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Turns off automation from the ongoing VPN notification. */
class AutomationDisableReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        EngineDriver.ensure(context)
        EngineDriver.setEnabled(false)
    }
}
