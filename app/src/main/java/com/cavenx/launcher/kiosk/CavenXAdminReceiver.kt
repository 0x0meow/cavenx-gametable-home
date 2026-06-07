package com.cavenx.launcher.kiosk

import android.app.admin.DeviceAdminReceiver
import android.content.ComponentName
import android.content.Context

/**
 * Device administration component for CheatCode Lounge. This same component is what `dpm set-device-owner`
 * targets to provision the tablet as a fully locked-down dedicated device (COSU).
 */
class CavenXAdminReceiver : DeviceAdminReceiver() {
    companion object {
        fun componentName(context: Context): ComponentName =
            ComponentName(context.applicationContext, CavenXAdminReceiver::class.java)
    }
}
