package com.cavenx.launcher

import android.app.Application
import com.cavenx.launcher.data.ConfigRepository
import com.cavenx.launcher.data.SecurePrefs
import com.cavenx.launcher.kiosk.KioskManager

/**
 * App entry point + tiny service locator. With a single Activity and a handful of singletons,
 * a DI framework would be overkill — these are created once and read from the ViewModel.
 */
class CavenXApp : Application() {
    lateinit var config: ConfigRepository
        private set
    lateinit var securePrefs: SecurePrefs
        private set
    lateinit var kiosk: KioskManager
        private set

    override fun onCreate() {
        super.onCreate()
        config = ConfigRepository(this)
        securePrefs = SecurePrefs(this)
        kiosk = KioskManager(this)
    }
}
