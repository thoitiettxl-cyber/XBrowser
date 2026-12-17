package com.xbrowser.turbo

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.CookieManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class GoogleSyncProfile(
    val isSignedIn: Boolean = false,
    val displayName: String = "",
    val email: String = "",
    val avatarUrl: String = "",
    val lastSyncAtMs: Long = 0L,
    val linkedSyncUri: String = "",
    val linkedSyncLabel: String = "",
    val autoSyncEnabled: Boolean = true,
    val syncBookmarks: Boolean = true,
    val syncSpeedDials: Boolean = true,
    val syncHistory: Boolean = true,
    val syncAddons: Boolean = true,
    val syncSettings: Boolean = true,
    val geminiAiEnabled: Boolean = true
)

data class GoogleSyncRestoreReport(
    val bookmarksCount: Int = 0,
    val speedDialsCount: Int = 0,
    val historyCount: Int = 0,
    val addonsCount: Int = 0,
    val settingsRestored: Boolean = false,
    val sourceEmail: String = ""
)

/**
 * Quản lý Đăng nhập & Đồng bộ Tài khoản Google cho XBrowser Turbo:
 * - Tự động gỡ dấu hiệu WebView ("; wv") trên các miền Google để đăng nhập mượt, không bị lỗi 403 disallowed_useragent.
 * - Nhận diện hồ sơ tài khoản Google đang đăng nhập (tên, email) chuẩn TrustedHTML.
 * - Đồng bộ Dấu trang, Lối tắt, Lịch sử, Add-on Chrome & Cài đặt Kính Lỏng sang tệp Google Drive / thiết bị (SAF persistable URI).
 * - Nhập trực tiếp tệp Dấu trang xuất từ Google Chrome (bookmarks.html).
 */
object GoogleAccountSyncManager {

    private const val PREFS_NAME = "xb_google_sync_v1"

    const val GOOGLE_SIGNIN_URL =
        "https://accounts.google.com/ServiceLogin?hl=vi&continue=https%3A%2F%2Fmyaccount.google.com%2F"
    const val GOOGLE_ACCOUNT_URL = "https://myaccount.google.com/"
    const val GOOGLE_PASSWORDS_URL = "https://passwords.google.com/"
    const val GOOGLE_DRIVE_URL = "https://drive.google.com/"
    const val GOOGLE_ACTIVITY_URL = "https://myactivity.google.com/"
    const val GOOGLE_BOOKMARKS_URL = "https://www.google.com/bookmarks/"
    const val GOOGLE_GEMINI_URL = "https://gemini.google.com/app"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProfile(context: Context): GoogleSyncProfile {
        val p = prefs(context)
        return GoogleSyncProfile(
            isSignedIn = p.getBoolean("signed_in", false),
            displayName = p.getString("display_name", "").orEmpty(),
            email = p.getString("email", "").orEmpty(),
            avatarUrl = p.getString("avatar_url", "").orEmpty(),
            lastSyncAtMs = p.getLong("last_sync_ms", 0L),
            linkedSyncUri = p.getString("linked_uri", "").orEmpty(),
            linkedSyncLabel = p.getString("linked_label", "").orEmpty(),
            autoSyncEnabled = p.getBoolean("auto_sync", true),
            syncBookmarks = p.getBoolean("sync_bookmarks", true),
            syncSpeedDials = p.getBoolean("sync_speed_dials", true),
            syncHistory = p.getBoolean("sync_history", true),
            syncAddons = p.getBoolean("sync_addons", true),
            syncSettings = p.getBoolean("sync_settings", true),
            geminiAiEnabled = p.getBoolean("gemini_ai_enabled", true)
        )
    }

    fun saveProfile(context: Context, profile: GoogleSyncProfile) {
        prefs(context).edit()
            .putBoolean("signed_in", profile.isSignedIn)
            .putString("display_name", profile.displayName)
            .putString("email", profile.email)
            .putString("avatar_url", profile.avatarUrl)
            .putLong("last_sync_ms", profile.lastSyncAtMs)
            .putString("linked_uri", profile.linkedSyncUri)
            .putString("linked_label", profile.linkedSyncLabel)
            .putBoolean("auto_sync", profile.autoSyncEnabled)
            .putBoolean("sync_bookmarks", profile.syncBookmarks)
            .putBoolean("sync_speed_dials", profile.syncSpeedDials)
            .putBoolean("sync_history", profile.syncHistory)
            .putBoolean("sync_addons", profile.syncAddons)
            .putBoolean("sync_settings", profile.syncSettings)
            .putBoolean("gemini_ai_enabled", profile.geminiAiEnabled)
            .apply()
    }

    fun updateDetectedAccount(
        context: Context,
        name: String,
        email: String,
        avatarUrl: String
    ): GoogleSyncProfile {
        val current = loadProfile(context)
        val cleanEmail = email.trim()
        val cleanName = name.trim().ifBlank { current.displayName }
        val cleanAvatar = avatarUrl.trim().ifBlank { current.avatarUrl }
        if (cleanEmail.isBlank() && cleanName.isBlank()) return current
        val next = current.copy(
            isSignedIn = true,
            displayName = cleanName.ifBlank { cleanEmail.substringBefore("@") },
            email = cleanEmail.ifBlank { current.email },
            avatarUrl = cleanAvatar
        )
        saveProfile(context, next)
        return next
    }

    fun hasGoogleAuthCookie(): Boolean {
        return runCatching {
            val cm = CookieManager.getInstance()
            val c1 = cm.getCookie("https://accounts.google.com").orEmpty()
            val c2 = cm.getCookie("https://myaccount.google.com").orEmpty()
            val c3 = cm.getCookie("https://www.google.com").orEmpty()
            val all = "$c1;$c2;$c3"
            all.contains("SID=") || all.contains("SAPISID=") || all.contains("__Secure-1PSID=") || all.contains("__Secure-3PSID=")
        }.getOrDefault(false)
    }

    fun isGoogleAuthOrAccountUrl(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        val low = rawUrl.lowercase()
        return low.contains("accounts.google.") ||
            low.contains("myaccount.google.") ||
            low.contains("passwords.google.") ||
            low.contains("myactivity.google.") ||
            low.contains("takeout.google.") ||
            low.contains("drive.google.") ||
            low.contains("mail.google.") ||
            low.contains("gemini.google.") ||
            low.contains("aistudio.google.") ||
            low.contains("accounts.youtube.com")
    }

    /**
     * Loại bỏ dấu hiệu WebView ("; wv" & "Version/4.0") khỏi User-Agent để Google cho phép đăng nhập an toàn
     * mà không gặp lỗi 403 disallowed_useragent.
     */
    fun toGoogleSafeMobileUserAgent(rawDefaultUa: String): String {
        val cleaned = rawDefaultUa
            .replace("; wv", "", ignoreCase = true)
            .replace(Regex("Version/\\d+\\.\\d+\\s*"), "")
            .replace(Regex("\\s{2,}"), " ")
            .trim()
        return if (cleaned.contains("Chrome/", ignoreCase = true)) {
            cleaned
        } else {
            "Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.200 Mobile Safari/537.36"
        }
    }

    fun formatSyncTime(ts: Long): String {
        if (ts <= 0L) return "Chưa đồng bộ"
        return runCatching {
            SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault()).format(Date(ts))
        }.getOrDefault("Vừa xong")
    }

    fun defaultSyncFileName(profile: GoogleSyncProfile): String {
        val tag = profile.email.substringBefore("@").replace(Regex("[^a-zA-Z0-9_-]"), "")
        return if (tag.isNotBlank()) "xbrowser-google-sync-$tag.json" else "xbrowser-google-sync.json"
    }

    fun linkSyncUri(context: Context, uri: Uri, label: String): GoogleSyncProfile {
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags)
        }
        val current = loadProfile(context)
        val next = current.copy(
            linkedSyncUri = uri.toString(),
            linkedSyncLabel = label.ifBlank { "Google Drive / Tệp đồng bộ" }
        )
        saveProfile(context, next)
        return next
    }

    fun signOutGoogleAccount(context: Context): GoogleSyncProfile {
        runCatching {
            val cm = CookieManager.getInstance()
            val domains = listOf(
                "https://accounts.google.com",
                "https://myaccount.google.com",
                "https://www.google.com",
                "https://google.com",
                "https://drive.google.com",
                "https://mail.google.com"
            )
            domains.forEach { domain ->
                val cookieStr = cm.getCookie(domain).orEmpty()
                cookieStr.split(";").forEach { pair ->
                    val key = pair.substringBefore("=").trim()
                    if (key.isNotBlank()) {
                        cm.setCookie(domain, "$key=; Max-Age=0; Path=/")
                    }
                }
            }
            cm.flush()
        }
        val current = loadProfile(context)
        val next = current.copy(
            isSignedIn = false,
            displayName = "",
            email = "",
            avatarUrl = ""
        )
        saveProfile(context, next)
        return next
    }

    fun buildSyncPayloadJson(
        context: Context,
        profile: GoogleSyncProfile
    ): String {
        val root = JSONObject()
        root.put("format", "xbrowser_google_sync_v1")
        root.put("exportedAt", System.currentTimeMillis())
        root.put("accountEmail", profile.email)
        root.put("accountName", profile.displayName)

        if (profile.syncBookmarks) {
            val bmArr = JSONArray()
            BrowserDataStore.listBookmarks(context).forEach { b ->
                bmArr.put(JSONObject().apply {
                    put("id", b.id)
                    put("title", b.title)
                    put("url", b.url)
                    put("createdAt", b.createdAt)
                })
            }
            root.put("bookmarks", bmArr)
        }

        if (profile.syncSpeedDials) {
            val sdArr = JSONArray()
            BrowserDataStore.loadSpeedDials(context).forEach { s ->
                sdArr.put(JSONObject().apply {
                    put("id", s.id)
                    put("title", s.title)
                    put("url", s.url)
                    put("accentHex", s.accentHex)
                })
            }
            root.put("speedDials", sdArr)
        }

        if (profile.syncHistory) {
            val hArr = JSONArray()
            BrowserDataStore.listHistory(context).take(250).forEach { h ->
                hArr.put(JSONObject().apply {
                    put("id", h.id)
                    put("title", h.title)
                    put("url", h.url)
                    put("visitedAt", h.visitedAt)
                })
            }
            root.put("history", hArr)
        }

        if (profile.syncAddons) {
            runCatching {
                root.put("addonsBundle", JSONObject(ChromeAddonManager.exportAddonsBundleJson(context)))
            }
        }

        if (profile.syncSettings) {
            val uiPrefs = context.getSharedPreferences("xb_ui_prefs", Context.MODE_PRIVATE)
            val settingsObj = JSONObject().apply {
                put("theme_code", uiPrefs.getString("theme_code", AppThemePreset.LIQUID_GLASS_DARK.code))
                put("liquid_glass_on", uiPrefs.getBoolean("liquid_glass_on", true))
                put("glass_opacity", uiPrefs.getFloat("glass_opacity", 0.68f).toDouble())
                put("glass_border_glow", uiPrefs.getFloat("glass_border_glow", 0.45f).toDouble())
                put("glass_corner_dp", uiPrefs.getInt("glass_corner_dp", 22))
                put("glass_tint_hex", uiPrefs.getLong("glass_tint_hex", 0xFF4285F4L))
                put("bottom_address_bar", uiPrefs.getBoolean("bottom_address_bar", false))
                put("pinned_download_bar", uiPrefs.getBoolean("pinned_download_bar", false))
                put("video_pin", uiPrefs.getBoolean("video_pin", true))
                put("web_night", uiPrefs.getBoolean("web_night", false))
                put("auto_https", uiPrefs.getBoolean("auto_https", true))
                put("restore_tabs", uiPrefs.getBoolean("restore_tabs", true))
                put("save_history", uiPrefs.getBoolean("save_history", true))
                put("web_text_zoom", uiPrefs.getInt("web_text_zoom", 100))
                put("voice_lang", uiPrefs.getString("voice_lang", "vi-VN"))
                put("yt_adblock", uiPrefs.getBoolean("yt_adblock", true))
                put("desktop_global", uiPrefs.getBoolean("desktop_global", false))
                put("vi_ime_mode", uiPrefs.getString("vi_ime_mode", VietnameseImeMode.TELEX.code))
            }
            root.put("uiSettings", settingsObj)
        }

        return root.toString(2)
    }

    suspend fun writeSyncToUri(
        context: Context,
        uri: Uri,
        profile: GoogleSyncProfile
    ): GoogleSyncProfile = withContext(Dispatchers.IO) {
        val payload = buildSyncPayloadJson(context, profile)
        context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
            out.write(payload.toByteArray(Charsets.UTF_8))
            out.flush()
        } ?: error("Không thể ghi tệp đồng bộ (hãy chọn lại vị trí Google Drive / máy)")

        val updated = profile.copy(lastSyncAtMs = System.currentTimeMillis())
        saveProfile(context, updated)
        updated
    }

    suspend fun restoreSyncFromUri(
        context: Context,
        uri: Uri,
        desktopUserAgent: String
    ): Pair<GoogleSyncProfile, GoogleSyncRestoreReport> = withContext(Dispatchers.IO) {
        val text = context.contentResolver.openInputStream(uri)?.use {
            it.readBytes().toString(Charsets.UTF_8)
        } ?: error("Không thể đọc tệp đồng bộ đã chọn")

        val trimmed = text.trim()
        // Tự động nhận diện tệp Dấu trang HTML xuất từ Google Chrome (bookmarks.html)
        if (trimmed.contains("<!DOCTYPE NETSCAPE-Bookmark-file", ignoreCase = true) ||
            trimmed.contains("<A HREF=", ignoreCase = true)
        ) {
            val count = importChromeBookmarksHtml(context, trimmed)
            val updated = loadProfile(context).copy(lastSyncAtMs = System.currentTimeMillis())
            saveProfile(context, updated)
            return@withContext updated to GoogleSyncRestoreReport(bookmarksCount = count)
        }

        val root = runCatching { JSONObject(trimmed) }.getOrNull()
            ?: error("Tệp không phải định dạng đồng bộ XBrowser (.json) hoặc Dấu trang Chrome (.html)")

        val profile = loadProfile(context)
        var bmCount = 0
        var sdCount = 0
        var histCount = 0
        var addonsCount = 0
        var settingsRestored = false

        root.optJSONArray("bookmarks")?.let { arr ->
            if (profile.syncBookmarks) {
                val incoming = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val url = o.optString("url")
                        if (url.isNotBlank()) {
                            add(
                                BookmarkItem(
                                    title = o.optString("title").ifBlank { url },
                                    url = url,
                                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                                )
                            )
                        }
                    }
                }
                bmCount = BrowserDataStore.mergeBookmarks(context, incoming)
            }
        }

        root.optJSONArray("speedDials")?.let { arr ->
            if (profile.syncSpeedDials && arr.length() > 0) {
                val dials = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val url = o.optString("url")
                        if (url.isNotBlank()) {
                            add(
                                SpeedDialItem(
                                    title = o.optString("title").ifBlank { url },
                                    url = url,
                                    accentHex = o.optLong("accentHex", 0xFF00E5FF)
                                )
                            )
                        }
                    }
                }
                if (dials.isNotEmpty()) {
                    BrowserDataStore.saveSpeedDials(context, dials)
                    sdCount = dials.size
                }
            }
        }

        root.optJSONArray("history")?.let { arr ->
            if (profile.syncHistory) {
                val incoming = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val url = o.optString("url")
                        if (url.isNotBlank()) {
                            add(
                                HistoryItem(
                                    title = o.optString("title").ifBlank { url },
                                    url = url,
                                    visitedAt = o.optLong("visitedAt", System.currentTimeMillis())
                                )
                            )
                        }
                    }
                }
                histCount = BrowserDataStore.mergeHistory(context, incoming)
            }
        }

        root.optJSONObject("addonsBundle")?.let { bundle ->
            if (profile.syncAddons) {
                runCatching {
                    val (ok, _) = ChromeAddonManager.importAddonsBundle(context, bundle.toString(), desktopUserAgent)
                    addonsCount = ok
                }
            }
        }

        root.optJSONObject("uiSettings")?.let { s ->
            if (profile.syncSettings) {
                context.getSharedPreferences("xb_ui_prefs", Context.MODE_PRIVATE).edit()
                    .putString("theme_code", s.optString("theme_code", AppThemePreset.LIQUID_GLASS_DARK.code))
                    .putBoolean("liquid_glass_on", s.optBoolean("liquid_glass_on", true))
                    .putFloat("glass_opacity", s.optDouble("glass_opacity", 0.68).toFloat().coerceIn(0.35f, 0.95f))
                    .putFloat("glass_border_glow", s.optDouble("glass_border_glow", 0.45).toFloat().coerceIn(0.15f, 1.0f))
                    .putInt("glass_corner_dp", s.optInt("glass_corner_dp", 22).coerceIn(12, 28))
                    .putLong("glass_tint_hex", s.optLong("glass_tint_hex", 0xFF4285F4L))
                    .putBoolean("bottom_address_bar", s.optBoolean("bottom_address_bar", false))
                    .putBoolean("pinned_download_bar", s.optBoolean("pinned_download_bar", false))
                    .putBoolean("video_pin", s.optBoolean("video_pin", true))
                    .putBoolean("web_night", s.optBoolean("web_night", false))
                    .putBoolean("auto_https", s.optBoolean("auto_https", true))
                    .putBoolean("restore_tabs", s.optBoolean("restore_tabs", true))
                    .putBoolean("save_history", s.optBoolean("save_history", true))
                    .putInt("web_text_zoom", s.optInt("web_text_zoom", 100).coerceIn(80, 150))
                    .putString("voice_lang", s.optString("voice_lang", "vi-VN"))
                    .putBoolean("yt_adblock", s.optBoolean("yt_adblock", true))
                    .putBoolean("desktop_global", s.optBoolean("desktop_global", false))
                    .putString("vi_ime_mode", s.optString("vi_ime_mode", VietnameseImeMode.TELEX.code))
                    .apply()
                settingsRestored = true
            }
        }

        val srcEmail = root.optString("accountEmail").trim()
        val srcName = root.optString("accountName").trim()
        val updated = profile.copy(
            isSignedIn = profile.isSignedIn || srcEmail.isNotBlank(),
            email = profile.email.ifBlank { srcEmail },
            displayName = profile.displayName.ifBlank { srcName },
            lastSyncAtMs = System.currentTimeMillis()
        )
        saveProfile(context, updated)

        updated to GoogleSyncRestoreReport(
            bookmarksCount = bmCount,
            speedDialsCount = sdCount,
            historyCount = histCount,
            addonsCount = addonsCount,
            settingsRestored = settingsRestored,
            sourceEmail = srcEmail
        )
    }

    fun importChromeBookmarksHtml(context: Context, html: String): Int {
        val regex = Regex("<a\\s+[^>]*href\\s*=\\s*\"(https?://[^\"]+)\"[^>]*>(.*?)</a>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        val parsed = regex.findAll(html).mapNotNull { m ->
            val url = m.groupValues[1].trim()
            val title = m.groupValues[2]
                .replace(Regex("<[^>]+>"), "")
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .trim()
            if (url.isBlank()) null else BookmarkItem(title = title.ifBlank { url }, url = url)
        }.toList()
        if (parsed.isEmpty()) error("Không tìm thấy liên kết Dấu trang nào trong tệp HTML")
        return BrowserDataStore.mergeBookmarks(context, parsed)
    }

    /**
     * Script nhận diện tên & email Tài khoản Google đang đăng nhập (chỉ đọc DOM, 100% TrustedHTML-safe).
     */
    fun buildGoogleProfileDetectorJs(): String = """
        (function() {
            try {
                var host = (location.hostname || '').toLowerCase();
                if (host.indexOf('google.') === -1 && host.indexOf('youtube.com') === -1) return;
                var emailRe = /[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}/;
                var foundEmail = '';
                var foundName = '';
                var foundAvatar = '';

                // 1. Quét nhãn nút Tài khoản Google (aria-label / title)
                var acctNodes = document.querySelectorAll('a[aria-label*="@"], button[aria-label*="@"], [aria-label*="Google"][aria-label*="@"], [data-email*="@"]');
                for (var i = 0; i < acctNodes.length; i++) {
                    var el = acctNodes[i];
                    var label = (el.getAttribute('aria-label') || el.getAttribute('title') || el.getAttribute('data-email') || '').trim();
                    var m = label.match(emailRe);
                    if (m) {
                        foundEmail = m[0];
                        var cleaned = label
                            .replace(/^Tài khoản Google\s*:\s*/i, '')
                            .replace(/^Google Account\s*:\s*/i, '')
                            .replace(foundEmail, '')
                            .replace(/[()]/g, '')
                            .replace(/\s+/g, ' ')
                            .trim();
                        if (cleaned && cleaned.length <= 64) foundName = cleaned;
                        var img = el.querySelector('img');
                        if (img && img.src && img.src.indexOf('http') === 0) foundAvatar = img.src;
                        break;
                    }
                }

                // 2. Dự phòng trên trang myaccount.google.com
                if (!foundEmail && host.indexOf('myaccount.google.') !== -1) {
                    var bodyTxt = (document.body && document.body.innerText) ? document.body.innerText.slice(0, 1800) : '';
                    var bm = bodyTxt.match(emailRe);
                    if (bm) foundEmail = bm[0];
                    var h1 = document.querySelector('h1');
                    if (h1 && h1.textContent) {
                        var hTxt = h1.textContent.replace(/^Chào mừng,?\s*/i, '').replace(/^Welcome,?\s*/i, '').trim();
                        if (hTxt && hTxt.length <= 60) foundName = hTxt;
                    }
                }

                if (foundEmail && window.AndroidVideoBridge && window.AndroidVideoBridge.onGoogleProfileDetected) {
                    window.AndroidVideoBridge.onGoogleProfileDetected(foundName || '', foundEmail, foundAvatar || '');
                }
            } catch (e) {}
        })();
    """.trimIndent()

    /**
     * Trích xuất tiêu đề, URL và nội dung chữ trang hiện tại để gửi nhanh sang AI Gemini (chỉ đọc DOM).
     */
    fun buildExtractPageContextJs(): String = """
        (function() {
            try {
                var title = (document.title || '').trim();
                var url = location.href || '';
                var rawText = (document.body && document.body.innerText) ? document.body.innerText : '';
                var cleanText = rawText.replace(/\s+/g, ' ').trim().slice(0, 3200);
                return JSON.stringify({ title: title, url: url, text: cleanText });
            } catch (e) {
                return JSON.stringify({ title: '', url: location.href || '', text: '' });
            }
        })();
    """.trimIndent()

    /**
     * Điền câu hỏi/ngữ cảnh vào ô nhập của Gemini Web và tự động gửi (100% TrustedHTML-safe, không dùng innerHTML).
     */
    fun buildGeminiPromptInjectJs(prompt: String, autoSubmit: Boolean = true): String {
        val escaped = JSONObject.quote(prompt)
        val submitFlag = if (autoSubmit) "true" else "false"
        return """
            (function() {
                try {
                    var promptText = $escaped;
                    var shouldSend = $submitFlag;
                    var attempts = 0;
                    function tryFill() {
                        attempts++;
                        var editor = document.querySelector('rich-textarea .ql-editor[contenteditable="true"], .ql-editor[contenteditable="true"], div[contenteditable="true"][role="textbox"], textarea[aria-label*="Gemini"], textarea');
                        if (!editor) {
                            if (attempts < 24) setTimeout(tryFill, 350);
                            return;
                        }
                        editor.focus();
                        if (editor.tagName === 'TEXTAREA' || editor.tagName === 'INPUT') {
                            editor.value = promptText;
                        } else {
                            while (editor.firstChild) editor.removeChild(editor.firstChild);
                            var p = document.createElement('p');
                            p.textContent = promptText;
                            editor.appendChild(p);
                        }
                        editor.dispatchEvent(new Event('input', { bubbles: true }));
                        editor.dispatchEvent(new Event('change', { bubbles: true }));
                        if (shouldSend) {
                            setTimeout(function() {
                                var sendBtn = document.querySelector('button[aria-label*="Send"], button[aria-label*="Gửi"], button.send-button, button[mattooltip*="Send"], button[mattooltip*="Gửi"]');
                                if (sendBtn && !sendBtn.disabled) {
                                    sendBtn.click();
                                }
                            }, 320);
                        }
                    }
                    tryFill();
                } catch (e) {}
            })();
        """.trimIndent()
    }
}
