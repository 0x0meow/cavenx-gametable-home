package com.cavenx.launcher.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cavenx.launcher.CavenXApp
import com.cavenx.launcher.data.ConfigRepository
import com.cavenx.launcher.data.GameTile
import com.cavenx.launcher.data.InstalledApp
import com.cavenx.launcher.data.InstalledApps
import com.cavenx.launcher.data.KioskSettings
import com.cavenx.launcher.data.SecurePrefs
import com.cavenx.launcher.kiosk.KioskManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LauncherViewModel(app: Application) : AndroidViewModel(app) {

    private val appCtx = app as CavenXApp
    private val config: ConfigRepository = appCtx.config
    val securePrefs: SecurePrefs = appCtx.securePrefs
    val kiosk: KioskManager = appCtx.kiosk

    val games: StateFlow<List<GameTile>> =
        config.gamesFlow.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val settings: StateFlow<KioskSettings> =
        config.settingsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, KioskSettings())

    init {
        viewModelScope.launch { config.seedDefaultsIfNeeded() }
    }

    /** Enabled games whose package is actually installed — what patrons should see. */
    fun visibleGames(): List<GameTile> = games.value
        .filter { it.enabled && InstalledApps.isInstalled(getApplication(), it.packageName) }

    fun installedApps(): List<InstalledApp> = InstalledApps.queryLaunchable(getApplication())

    // --- Mutations -----------------------------------------------------------------------------

    fun setGames(updated: List<GameTile>) = viewModelScope.launch {
        config.setGames(updated)
        pushWhitelist(updated)
    }

    fun toggleGame(pkg: String, enabled: Boolean) {
        setGames(games.value.map { if (it.packageName == pkg) it.copy(enabled = enabled) else it })
    }

    fun addGame(app: InstalledApp) {
        if (games.value.any { it.packageName == app.packageName }) return
        setGames(games.value + GameTile(app.packageName, app.label, games.value.size))
    }

    fun removeGame(pkg: String) = setGames(games.value.filterNot { it.packageName == pkg })

    fun rename(pkg: String, label: String) =
        setGames(games.value.map { if (it.packageName == pkg) it.copy(label = label) else it })

    fun setBanner(pkg: String, uri: String?) =
        setGames(games.value.map { if (it.packageName == pkg) it.copy(bannerUri = uri) else it })

    fun move(from: Int, to: Int) {
        val list = games.value.toMutableList()
        if (from !in list.indices || to !in list.indices) return
        list.add(to, list.removeAt(from))
        setGames(list)
    }

    fun setKeepScreenOn(v: Boolean) = viewModelScope.launch { config.setKeepScreenOn(v) }
    fun setAttractMode(v: Boolean) = viewModelScope.launch { config.setAttractMode(v) }

    fun changePin(newPin: String) = securePrefs.setPin(newPin)

    private fun pushWhitelist(list: List<GameTile>) {
        kiosk.updateWhitelist(
            list.filter { it.enabled }.map { it.packageName },
            settings.value.extraAllowedPackages,
        )
    }
}
