package app.dnsly.notify

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.graphics.drawable.Icon
import app.dnsly.R

internal interface NotificationContentIntent {
    fun openAppFromNotification(): PendingIntent
}

/** Notification channels and builders. Channels are created once, lazily, on first engine start. */
object Notifier {
    private const val CHANNEL_VPN = "vpn"
    private const val CHANNEL_EVENTS = "events"
    const val VPN_NOTIFICATION_ID = 1
    private const val EVENT_NOTIFICATION_ID = 2

    fun ensureChannels(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_VPN, "VPN de DNS", NotificationManager.IMPORTANCE_LOW),
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_EVENTS, "Estado de Dnsly", NotificationManager.IMPORTANCE_DEFAULT),
        )
    }

    /** Ongoing notification the foreground VPN service must show. */
    fun vpnNotification(ctx: Context, stop: PendingIntent): Notification {
        val action = Notification.Action.Builder(
            Icon.createWithResource(ctx, R.drawable.ic_stat_dnsly), "Detener", stop,
        ).build()
        return base(ctx, CHANNEL_VPN)
            .setSmallIcon(R.drawable.ic_stat_dnsly)
            .setLargeIcon(Icon.createWithResource(ctx, R.mipmap.ic_launcher))
            .addAction(action)
            .setContentTitle("Dnsly")
            .setContentText("VPN local de DNS activa")
            .setOngoing(true)
            .build()
    }

    /** Replaces the previous event notification; used for state changes that need attention. */
    fun postEvent(ctx: Context, title: String, text: String) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.notify(EVENT_NOTIFICATION_ID, base(ctx, CHANNEL_EVENTS).setContentTitle(title).setContentText(text).build())
    }

    fun clearEvent(ctx: Context) {
        ctx.getSystemService(NotificationManager::class.java).cancel(EVENT_NOTIFICATION_ID)
    }

    private fun base(ctx: Context, channel: String): Notification.Builder {
        val app = ctx.applicationContext
        check(app is NotificationContentIntent) { "Application must implement NotificationContentIntent" }
        return Notification.Builder(ctx, channel)
            .setSmallIcon(R.drawable.ic_stat_dnsly)
            .setContentIntent(app.openAppFromNotification())
    }
}
