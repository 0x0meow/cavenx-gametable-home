package com.cavenx.launcher.kiosk

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * On boot, bring the CheatCode Lounge launcher to the foreground. Because the activity enters lock task in
 * onResume (and the app is the HOME activity), this restores the kiosk automatically after a reboot.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_LOCKED_BOOT_COMPLETED) {
            val launch = Intent(context, com.cavenx.launcher.ui.MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(launch)
        }
    }
}
