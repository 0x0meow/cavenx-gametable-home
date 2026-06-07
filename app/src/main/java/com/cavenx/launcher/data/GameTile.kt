package com.cavenx.launcher.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * A game configured to appear on the CheatCode Lounge home grid.
 *
 * @param packageName  the target app's package; tapping the tile launches its main activity.
 * @param label        display name shown on the tile (manager-editable).
 * @param order        sort position on the grid (ascending).
 * @param bannerUri    optional content/file URI for custom Arcade1Up-style banner art.
 * @param enabled      whether the tile is shown to patrons and whitelisted for lock task.
 */
data class GameTile(
    val packageName: String,
    val label: String,
    val order: Int = 0,
    val bannerUri: String? = null,
    val enabled: Boolean = true,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("pkg", packageName)
        put("label", label)
        put("order", order)
        put("banner", bannerUri ?: JSONObject.NULL)
        put("enabled", enabled)
    }

    companion object {
        fun fromJson(o: JSONObject): GameTile = GameTile(
            packageName = o.getString("pkg"),
            label = o.optString("label", o.getString("pkg")),
            order = o.optInt("order", 0),
            bannerUri = if (o.isNull("banner")) null else o.getString("banner"),
            enabled = o.optBoolean("enabled", true),
        )

        fun listToJson(games: List<GameTile>): String {
            val arr = JSONArray()
            games.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }

        fun listFromJson(json: String?): List<GameTile> {
            if (json.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(json)
                (0 until arr.length()).map { fromJson(arr.getJSONObject(it)) }
            }.getOrDefault(emptyList())
        }
    }
}
