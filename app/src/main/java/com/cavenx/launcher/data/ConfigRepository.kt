package com.cavenx.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "cavenx_config")

/** Immutable snapshot of kiosk settings. */
data class KioskSettings(
    val keepScreenOn: Boolean = true,
    val attractMode: Boolean = true,
    /** Extra non-game packages a manager explicitly allows inside lock task (rare). */
    val extraAllowedPackages: Set<String> = emptySet(),
    /** Whether first-run seeding of the default game set has happened. */
    val seeded: Boolean = false,
)

/**
 * Single source of truth for the game list and kiosk settings, backed by Preferences DataStore.
 * Game tiles are serialized to a JSON string (see [GameTile]).
 */
class ConfigRepository(private val context: Context) {

    private object Keys {
        val GAMES = stringPreferencesKey("games_json")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val ATTRACT_MODE = booleanPreferencesKey("attract_mode")
        val EXTRA_ALLOWED = stringSetPreferencesKey("extra_allowed_packages")
        val SEEDED = booleanPreferencesKey("seeded")
    }

    val gamesFlow: Flow<List<GameTile>> = context.dataStore.data.map { prefs ->
        GameTile.listFromJson(prefs[Keys.GAMES]).sortedBy { it.order }
    }

    val settingsFlow: Flow<KioskSettings> = context.dataStore.data.map { prefs ->
        KioskSettings(
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            attractMode = prefs[Keys.ATTRACT_MODE] ?: true,
            extraAllowedPackages = prefs[Keys.EXTRA_ALLOWED] ?: emptySet(),
            seeded = prefs[Keys.SEEDED] ?: false,
        )
    }

    suspend fun setGames(games: List<GameTile>) {
        val normalized = games.mapIndexed { i, g -> g.copy(order = i) }
        context.dataStore.edit { it[Keys.GAMES] = GameTile.listToJson(normalized) }
    }

    suspend fun setKeepScreenOn(value: Boolean) =
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = value }.let {}

    suspend fun setAttractMode(value: Boolean) =
        context.dataStore.edit { it[Keys.ATTRACT_MODE] = value }.let {}

    suspend fun setExtraAllowed(packages: Set<String>) =
        context.dataStore.edit { it[Keys.EXTRA_ALLOWED] = packages }.let {}

    /**
     * One-time seeding of the default arcade lineup on first launch. Entries for apps that are not
     * installed are kept but simply won't render on the grid (the home screen filters to installed
     * packages), so managers can pre-stage a lineup before sideloading the games.
     */
    suspend fun seedDefaultsIfNeeded() {
        context.dataStore.edit { prefs ->
            if (prefs[Keys.SEEDED] == true) return@edit
            if (prefs[Keys.GAMES].isNullOrBlank()) {
                val defaults = DEFAULT_GAME_PACKAGES.mapIndexed { i, (pkg, name) ->
                    GameTile(packageName = pkg, label = name, order = i)
                }
                prefs[Keys.GAMES] = GameTile.listToJson(defaults)
            }
            prefs[Keys.SEEDED] = true
        }
    }

    companion object {
        /**
         * Representative default lineup. These are placeholders — managers should replace them with
         * the actual game packages sideloaded onto the bar's tablets via Manager Mode → Manage Games.
         */
        val DEFAULT_GAME_PACKAGES: List<Pair<String, String>> = listOf(
            "com.namco.pacman" to "Pac-Man",
            "com.atari.asteroids" to "Asteroids",
            "com.midway.mortalkombat" to "Mortal Kombat",
            "com.capcom.streetfighter" to "Street Fighter",
            "com.taito.spaceinvaders" to "Space Invaders",
            "com.nintendo.donkeykong" to "Donkey Kong",
        )
    }
}
