package com.munawar.missavstream.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/** Favorit disimpan lokal di SharedPreferences (tanpa database). */
class FavoritesStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("favorites", Context.MODE_PRIVATE)

    fun all(): List<VideoItem> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                VideoItem(
                    id = o.getString("id"),
                    title = o.optString("title"),
                    thumb = o.optString("thumb")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun contains(id: String): Boolean = all().any { it.id == id }

    fun toggle(item: VideoItem): Boolean {
        val list = all().toMutableList()
        val existing = list.firstOrNull { it.id == item.id }
        val added = existing == null
        if (added) list.add(0, item) else list.remove(existing)
        save(list)
        return added
    }

    private fun save(list: List<VideoItem>) {
        val arr = JSONArray()
        list.forEach { v ->
            arr.put(JSONObject().put("id", v.id).put("title", v.title).put("thumb", v.thumb))
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    private companion object {
        const val KEY = "items"
    }
}
