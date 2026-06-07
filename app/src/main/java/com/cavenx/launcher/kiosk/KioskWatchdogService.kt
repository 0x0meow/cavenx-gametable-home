package com.cavenx.launcher.kiosk

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder

/**
 * Lightweight foreground service that keeps the kiosk process alive and resilient. It does not
 * busy-poll; the launcher activity re-asserts lock task in onResume. The service mainly raises the
 * process priority so the system is less likely to kill the launcher on a long-running bar tablet.
 */
class KioskWatchdogService : Service() {

    override fun onCreate() {
        super.onCreate()
        startForeground(NOTIF_ID, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(): Notification {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID, "CheatCode Lounge Kiosk", NotificationManager.IMPORTANCE_MIN,
        ).apply { description = "Keeps the arcade kiosk running" }
        nm.createNotificationChannel(channel)

        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("CheatCode Lounge Arcade")
            .setContentText("Kiosk active")
            .setSmallIcon(com.cavenx.launcher.R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "cavenx_kiosk"
        private const val NOTIF_ID = 1001

        fun start(context: Context) {
            val intent = Intent(context, KioskWatchdogService::class.java)
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, KioskWatchdogService::class.java))
        }
    }
}
