package com.example.pdfstudio.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

data class RecentFile(val uri: Uri, val name: String, val openedAt: Long)

/** Tiny on-device store. Will move to Room once we add bookmarks/last-page memory. */
class RecentFilesRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("recent_files", Context.MODE_PRIVATE)

    fun load(): List<RecentFile> = runCatching {
        val arr = JSONArray(prefs.getString(KEY, "[]"))
        (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            RecentFile(Uri.parse(o.getString("uri")), o.getString("name"), o.getLong("t"))
        }
    }.getOrDefault(emptyList())

    fun add(uri: Uri, name: String) {
        val updated = (listOf(RecentFile(uri, name, System.currentTimeMillis())) +
            load().filterNot { it.uri == uri }).take(MAX)
        val arr = JSONArray()
        updated.forEach {
            arr.put(JSONObject().put("uri", it.uri.toString()).put("name", it.name).put("t", it.openedAt))
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    private companion object {
        const val KEY = "items"
        const val MAX = 30
    }
}
