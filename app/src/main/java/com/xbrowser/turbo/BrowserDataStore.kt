package com.xbrowser.turbo

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class BookmarkItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class HistoryItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val visitedAt: Long = System.currentTimeMillis()
)

data class DownloadRecord(
    val id: String = UUID.randomUUID().toString(),
    val fileName: String,
    val url: String,
    val location: String,
    val inVault: Boolean,
    val completedAt: Long = System.currentTimeMillis()
)

data class SavedTabEntry(
    val url: String,
    val title: String
)

enum class SuggestionKind {
    BOOKMARK,
    HISTORY,
    GOOGLE
}

data class OmniboxSuggestion(
    val text: String,
    val subtitle: String,
    val targetInput: String,
    val kind: SuggestionKind
)

object BrowserDataStore {
    private const val PREFS_NAME = "xb_browser_datastore_v1"
    private const val KEY_BOOKMARKS = "bookmarks_json"
    private const val KEY_HISTORY = "history_json"
    private const val KEY_DOWNLOADS = "downloads_json"
    private const val KEY_SPEED_DIALS = "speed_dials_json"
    private const val KEY_SAVED_TABS = "saved_tabs_json"
    private const val KEY_ACTIVE_TAB_INDEX = "saved_active_tab_index"

    private const val MAX_HISTORY = 350
    private const val MAX_DOWNLOADS = 150

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // --- Bookmarks ---

    fun listBookmarks(context: Context): List<BookmarkItem> {
        val raw = prefs(context).getString(KEY_BOOKMARKS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val url = o.optString("url")
                    if (url.isNotBlank()) {
                        add(
                            BookmarkItem(
                                id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                                title = o.optString("title").ifBlank { url },
                                url = url,
                                createdAt = o.optLong("createdAt", System.currentTimeMillis())
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveBookmarks(context: Context, items: List<BookmarkItem>) {
        val arr = JSONArray()
        items.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("title", b.title)
                    put("url", b.url)
                    put("createdAt", b.createdAt)
                }
            )
        }
        prefs(context).edit().putString(KEY_BOOKMARKS, arr.toString()).apply()
    }

    fun isBookmarked(context: Context, url: String): Boolean {
        if (url.isBlank()) return false
        return listBookmarks(context).any { it.url.equals(url, ignoreCase = true) }
    }

    fun toggleBookmark(context: Context, title: String, url: String): Boolean {
        if (url.isBlank() || url == "about:blank") return false
        val current = listBookmarks(context).toMutableList()
        val idx = current.indexOfFirst { it.url.equals(url, ignoreCase = true) }
        return if (idx >= 0) {
            current.removeAt(idx)
            saveBookmarks(context, current)
            false
        } else {
            val cleanTitle = title.ifBlank { AdBlockEngine.extractBaseDomain(url).ifBlank { url } }
            current.add(0, BookmarkItem(title = cleanTitle, url = url))
            saveBookmarks(context, current)
            true
        }
    }

    fun removeBookmark(context: Context, id: String) {
        val next = listBookmarks(context).filterNot { it.id == id }
        saveBookmarks(context, next)
    }

    fun mergeBookmarks(context: Context, incoming: List<BookmarkItem>): Int {
        if (incoming.isEmpty()) return 0
        val current = listBookmarks(context).toMutableList()
        val existingUrls = current.map { it.url.lowercase() }.toMutableSet()
        var added = 0
        incoming.forEach { item ->
            val key = item.url.lowercase()
            if (item.url.isNotBlank() && existingUrls.add(key)) {
                current.add(0, item)
                added++
            }
        }
        if (added > 0) saveBookmarks(context, current)
        return added
    }

    // --- History ---

    fun listHistory(context: Context): List<HistoryItem> {
        val raw = prefs(context).getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val url = o.optString("url")
                    if (url.isNotBlank()) {
                        add(
                            HistoryItem(
                                id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                                title = o.optString("title").ifBlank { url },
                                url = url,
                                visitedAt = o.optLong("visitedAt", System.currentTimeMillis())
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveHistory(context: Context, items: List<HistoryItem>) {
        val arr = JSONArray()
        items.take(MAX_HISTORY).forEach { h ->
            arr.put(
                JSONObject().apply {
                    put("id", h.id)
                    put("title", h.title)
                    put("url", h.url)
                    put("visitedAt", h.visitedAt)
                }
            )
        }
        prefs(context).edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun recordVisit(context: Context, title: String, url: String) {
        if (url.isBlank() || url == "about:blank" || !url.startsWith("http", ignoreCase = true)) return
        val current = listHistory(context).toMutableList()
        current.removeAll { it.url.equals(url, ignoreCase = true) }
        val cleanTitle = title.ifBlank { AdBlockEngine.extractBaseDomain(url).ifBlank { url } }
        current.add(0, HistoryItem(title = cleanTitle, url = url, visitedAt = System.currentTimeMillis()))
        saveHistory(context, current)
    }

    fun removeHistoryItem(context: Context, id: String) {
        saveHistory(context, listHistory(context).filterNot { it.id == id })
    }

    fun clearHistory(context: Context) {
        prefs(context).edit().remove(KEY_HISTORY).apply()
    }

    fun mergeHistory(context: Context, incoming: List<HistoryItem>): Int {
        if (incoming.isEmpty()) return 0
        val current = listHistory(context).toMutableList()
        val existingUrls = current.map { it.url.lowercase() }.toMutableSet()
        var added = 0
        incoming.forEach { item ->
            val key = item.url.lowercase()
            if (item.url.isNotBlank() && existingUrls.add(key)) {
                current.add(item)
                added++
            }
        }
        if (added > 0) {
            current.sortByDescending { it.visitedAt }
            saveHistory(context, current)
        }
        return added
    }

    // --- Downloads ---

    fun listDownloads(context: Context): List<DownloadRecord> {
        val raw = prefs(context).getString(KEY_DOWNLOADS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val name = o.optString("fileName")
                    if (name.isNotBlank()) {
                        add(
                            DownloadRecord(
                                id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                                fileName = name,
                                url = o.optString("url"),
                                location = o.optString("location"),
                                inVault = o.optBoolean("inVault", false),
                                completedAt = o.optLong("completedAt", System.currentTimeMillis())
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveDownloads(context: Context, items: List<DownloadRecord>) {
        val arr = JSONArray()
        items.take(MAX_DOWNLOADS).forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("fileName", d.fileName)
                    put("url", d.url)
                    put("location", d.location)
                    put("inVault", d.inVault)
                    put("completedAt", d.completedAt)
                }
            )
        }
        prefs(context).edit().putString(KEY_DOWNLOADS, arr.toString()).apply()
    }

    fun recordDownload(
        context: Context,
        fileName: String,
        url: String,
        location: String,
        inVault: Boolean
    ) {
        val current = listDownloads(context).toMutableList()
        current.add(
            0,
            DownloadRecord(
                fileName = fileName,
                url = url,
                location = location,
                inVault = inVault
            )
        )
        saveDownloads(context, current)
    }

    fun removeDownloadRecord(context: Context, id: String) {
        saveDownloads(context, listDownloads(context).filterNot { it.id == id })
    }

    fun clearDownloads(context: Context) {
        prefs(context).edit().remove(KEY_DOWNLOADS).apply()
    }

    // --- Persistent Speed Dials ---

    fun loadSpeedDials(context: Context): List<SpeedDialItem> {
        val raw = prefs(context).getString(KEY_SPEED_DIALS, null) ?: return BrowserDefaults.defaultSpeedDials
        val parsed = runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val url = o.optString("url")
                    if (url.isNotBlank()) {
                        add(
                            SpeedDialItem(
                                id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                                title = o.optString("title").ifBlank { url },
                                url = url,
                                accentHex = o.optLong("accentHex", 0xFF00E5FF)
                            )
                        )
                    }
                }
            }
        }.getOrNull()
        return if (parsed.isNullOrEmpty()) BrowserDefaults.defaultSpeedDials else parsed
    }

    fun saveSpeedDials(context: Context, items: List<SpeedDialItem>) {
        val arr = JSONArray()
        items.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("title", d.title)
                    put("url", d.url)
                    put("accentHex", d.accentHex)
                }
            )
        }
        prefs(context).edit().putString(KEY_SPEED_DIALS, arr.toString()).apply()
    }

    // --- Session Tabs Restore (Non-incognito only) ---

    fun saveSessionTabs(context: Context, tabs: List<BrowserTab>, activeTabId: String) {
        val normalTabs = tabs.filter { !it.isIncognito }
        val arr = JSONArray()
        var activeIdx = 0
        normalTabs.forEachIndexed { idx, tab ->
            if (tab.id == activeTabId) activeIdx = idx
            arr.put(
                JSONObject().apply {
                    put("url", tab.url)
                    put("title", tab.title)
                }
            )
        }
        prefs(context).edit()
            .putString(KEY_SAVED_TABS, arr.toString())
            .putInt(KEY_ACTIVE_TAB_INDEX, activeIdx)
            .apply()
    }

    fun loadSessionTabs(context: Context): Pair<List<SavedTabEntry>, Int> {
        val p = prefs(context)
        val raw = p.getString(KEY_SAVED_TABS, null) ?: return emptyList<SavedTabEntry>() to 0
        val activeIdx = p.getInt(KEY_ACTIVE_TAB_INDEX, 0)
        val entries = runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(SavedTabEntry(url = o.optString("url"), title = o.optString("title")))
                }
            }
        }.getOrDefault(emptyList())
        return entries to activeIdx
    }

    fun clearSessionTabs(context: Context) {
        prefs(context).edit().remove(KEY_SAVED_TABS).remove(KEY_ACTIVE_TAB_INDEX).apply()
    }

    // --- Live Google Omnibox Autocomplete + Local Bookmark/History Suggestions ---

    suspend fun fetchOmniboxSuggestions(
        context: Context,
        query: String
    ): List<OmniboxSuggestion> = withContext(Dispatchers.IO) {
        val q = query.trim()
        if (q.length < 2) return@withContext emptyList()
        val results = mutableListOf<OmniboxSuggestion>()
        val seen = HashSet<String>()

        // 1. Local Bookmarks match
        listBookmarks(context)
            .filter { it.title.contains(q, ignoreCase = true) || it.url.contains(q, ignoreCase = true) }
            .take(2)
            .forEach { b ->
                if (seen.add(b.url.lowercase())) {
                    results.add(
                        OmniboxSuggestion(
                            text = b.title,
                            subtitle = b.url,
                            targetInput = b.url,
                            kind = SuggestionKind.BOOKMARK
                        )
                    )
                }
            }

        // 2. Local History match
        listHistory(context)
            .filter { it.title.contains(q, ignoreCase = true) || it.url.contains(q, ignoreCase = true) }
            .take(2)
            .forEach { h ->
                if (seen.add(h.url.lowercase())) {
                    results.add(
                        OmniboxSuggestion(
                            text = h.title,
                            subtitle = h.url,
                            targetInput = h.url,
                            kind = SuggestionKind.HISTORY
                        )
                    )
                }
            }

        // 3. Live Google Autocomplete
        runCatching {
            val encoded = URLEncoder.encode(q, "UTF-8")
            val url = URL("https://suggestqueries.google.com/complete/search?client=firefox&hl=vi&q=$encoded")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 2200
                readTimeout = 2200
                requestMethod = "GET"
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/131.0.0.0 Mobile Safari/537.36")
            }
            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val root = JSONArray(body)
                if (root.length() >= 2) {
                    val suggestions = root.getJSONArray(1)
                    for (i in 0 until suggestions.length().coerceAtMost(6)) {
                        val s = suggestions.optString(i).trim()
                        if (s.isNotBlank() && seen.add(s.lowercase())) {
                            results.add(
                                OmniboxSuggestion(
                                    text = s,
                                    subtitle = "Tìm trên Google",
                                    targetInput = s,
                                    kind = SuggestionKind.GOOGLE
                                )
                            )
                        }
                    }
                }
            }
            conn.disconnect()
        }

        results.take(7)
    }

    fun formatTimestamp(ms: Long): String {
        val fmt = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
        return fmt.format(Date(ms))
    }
}
