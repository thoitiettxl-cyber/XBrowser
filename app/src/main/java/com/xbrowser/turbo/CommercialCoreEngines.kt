package com.xbrowser.turbo

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * #2 Crash Guard & Quản lý Dung lượng Bộ nhớ (Storage & Cache Manager).
 */
object CrashGuardManager {
    private const val CRASH_FILE = "xb_last_crash.txt"

    fun install(context: Context) {
        val appCtx = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val sw = StringWriter()
                throwable.printStackTrace(PrintWriter(sw))
                val ts = SimpleDateFormat("HH:mm:ss dd/MM/yyyy", Locale.getDefault()).format(Date())
                val summary = "[$ts] Thread=${thread.name}\n${throwable.javaClass.simpleName}: ${throwable.message}\n${sw.toString().take(1800)}"
                File(appCtx.filesDir, CRASH_FILE).writeText(summary, Charsets.UTF_8)
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    fun readLastCrashSummary(context: Context): String {
        val f = File(context.filesDir, CRASH_FILE)
        return if (f.isFile) runCatching { f.readText(Charsets.UTF_8) }.getOrDefault("") else ""
    }

    fun clearCrashLog(context: Context) {
        runCatching { File(context.filesDir, CRASH_FILE).delete() }
    }
}

data class StorageUsageSnapshot(
    val webCacheBytes: Long = 0L,
    val vaultBytes: Long = 0L,
    val addonsBytes: Long = 0L,
    val dynamicFilterBytes: Long = 0L
)

object StorageManagerHelper {
    private fun dirSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var total = 0L
        dir.walkTopDown().forEach { f ->
            if (f.isFile) total += f.length()
        }
        return total
    }

    fun inspect(context: Context): StorageUsageSnapshot {
        val cacheBytes = dirSize(context.cacheDir) + dirSize(File(context.dataDir, "app_webview/Default/Cache"))
        val vaultBytes = PrivateVaultManager.totalVaultSizeBytes(context)
        val addonsBytes = dirSize(File(context.filesDir, "chrome_addons"))
        val filterBytes = File(context.filesDir, "dynamic_ad_hosts.txt").takeIf { it.isFile }?.length() ?: 0L
        return StorageUsageSnapshot(
            webCacheBytes = cacheBytes,
            vaultBytes = vaultBytes,
            addonsBytes = addonsBytes,
            dynamicFilterBytes = filterBytes
        )
    }

    fun clearCacheKeepLoginAndVault(context: Context): Long {
        val before = inspect(context).webCacheBytes
        runCatching {
            context.cacheDir.listFiles()?.forEach { f ->
                if (f.name != "updates") f.deleteRecursively()
            }
            File(context.dataDir, "app_webview/Default/Cache").deleteRecursively()
            File(context.dataDir, "app_webview/Default/Code Cache").deleteRecursively()
        }
        val after = inspect(context).webCacheBytes
        return (before - after).coerceAtLeast(0L)
    }
}

/**
 * #5 Bảng Thống Kê Quyền Riêng Tư (Privacy Dashboard Stats).
 */
data class PrivacyStatsSnapshot(
    val adsBlocked: Long = 0L,
    val popupsBlocked: Long = 0L,
    val trackersStripped: Long = 0L,
    val linksRepaired: Long = 0L,
    val phishingBlocked: Long = 0L
) {
    val estimatedDataSavedMb: Double
        get() = adsBlocked * 0.16 + popupsBlocked * 0.22 + trackersStripped * 0.02

    val estimatedTimeSavedSec: Long
        get() = (adsBlocked * 0.32 + popupsBlocked * 0.8).toLong()

    /** Sum of every numeric tile shown in the privacy dashboard. */
    val totalBlockedCount: Long
        get() = adsBlocked + popupsBlocked + trackersStripped + linksRepaired + phishingBlocked
}

object PrivacyStatsManager {
    private const val PREFS = "xb_privacy_stats_v1"

    fun load(context: Context): PrivacyStatsSnapshot {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return PrivacyStatsSnapshot(
            adsBlocked = p.getLong("ads", 0L),
            popupsBlocked = p.getLong("popups", 0L),
            trackersStripped = p.getLong("trackers", 0L),
            linksRepaired = p.getLong("links_repaired", 0L),
            phishingBlocked = p.getLong("phishing", 0L)
        )
    }

    fun increment(
        context: Context,
        ads: Long = 0L,
        popups: Long = 0L,
        trackers: Long = 0L,
        linksRepaired: Long = 0L,
        phishing: Long = 0L
    ) {
        if (ads == 0L && popups == 0L && trackers == 0L && linksRepaired == 0L && phishing == 0L) return
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        p.edit()
            .putLong("ads", p.getLong("ads", 0L) + ads)
            .putLong("popups", p.getLong("popups", 0L) + popups)
            .putLong("trackers", p.getLong("trackers", 0L) + trackers)
            .putLong("links_repaired", p.getLong("links_repaired", 0L) + linksRepaired)
            .putLong("phishing", p.getLong("phishing", 0L) + phishing)
            .apply()
    }

    fun reset(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}

/**
 * #6 Cập nhật Bộ lọc Chặn Quảng Cáo Động (ABPVN Việt Nam + Peter Lowe / EasyList Hosts).
 */
object DynamicAdFilterManager {
    private const val PREFS = "xb_dynamic_filter_v1"
    private const val HOSTS_FILE = "dynamic_ad_hosts.txt"
    private val dynamicHosts = ConcurrentHashMap.newKeySet<String>()

    private val filterSources = listOf(
        "https://pgl.yoyo.org/adservers/serverlist.php?hostformat=nohtml&showintro=0&mimetype=plaintext",
        "https://raw.githubusercontent.com/abpvn/abpvn/master/filter/abpvn_hosts.txt"
    )

    fun domainCount(): Int = dynamicHosts.size

    fun lastUpdatedMs(context: Context): Long =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong("updated_ms", 0L)

    fun loadCachedFromDisk(context: Context): Int {
        val f = File(context.filesDir, HOSTS_FILE)
        if (!f.isFile) return 0
        return runCatching {
            val loaded = HashSet<String>()
            f.forEachLine(Charsets.UTF_8) { line ->
                val host = line.trim().lowercase()
                if (host.length in 4..120 && host.contains('.')) loaded.add(host)
            }
            dynamicHosts.clear()
            dynamicHosts.addAll(loaded)
            loaded.size
        }.getOrDefault(0)
    }

    fun isBlockedHost(host: String): Boolean {
        if (dynamicHosts.isEmpty() || host.isBlank()) return false
        var cur = host.lowercase().trim()
        while (cur.contains('.')) {
            if (dynamicHosts.contains(cur)) return true
            val dot = cur.indexOf('.')
            if (dot < 0 || dot >= cur.length - 1) break
            cur = cur.substring(dot + 1)
        }
        return false
    }

    suspend fun refreshFromCloud(context: Context): Int = withContext(Dispatchers.IO) {
        val collected = HashSet<String>(16_000)
        for (srcUrl in filterSources) {
            runCatching {
                val conn = (URL(srcUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    setRequestProperty("User-Agent", "XBrowser")
                }
                try {
                    if (conn.responseCode in 200..299) {
                        conn.inputStream.bufferedReader(Charsets.UTF_8).useLines { lines ->
                            lines.forEach { rawLine ->
                                val line = rawLine.trim()
                                if (line.isEmpty() || line.startsWith("#") || line.startsWith("!")) return@forEach
                                val token = if (line.startsWith("0.0.0.0") || line.startsWith("127.0.0.1")) {
                                    line.split(Regex("\\s+")).getOrNull(1).orEmpty()
                                } else {
                                    line.substringBefore('#').trim()
                                }.lowercase()
                                if (token.length in 4..120 &&
                                    token.contains('.') &&
                                    !token.contains(' ') &&
                                    token != "localhost" &&
                                    !token.endsWith("google.com") &&
                                    !token.endsWith("youtube.com") &&
                                    !token.endsWith("googlevideo.com")
                                ) {
                                    collected.add(token)
                                }
                            }
                        }
                    }
                } finally {
                    conn.disconnect()
                }
            }
        }
        if (collected.isEmpty()) error("Không tải được danh sách bộ lọc (kiểm tra kết nối mạng)")

        val outFile = File(context.filesDir, HOSTS_FILE)
        outFile.bufferedWriter(Charsets.UTF_8).use { w ->
            collected.forEach { host ->
                w.write(host)
                w.newLine()
            }
        }
        dynamicHosts.clear()
        dynamicHosts.addAll(collected)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putLong("updated_ms", System.currentTimeMillis())
            .putInt("count", collected.size)
            .apply()
        collected.size
    }
}

/**
 * #7 Lá chắn Chống Lừa Đảo & Tên Miền Giả Mạo (Anti-Phishing Shield).
 */
data class PhishingAlert(
    val url: String,
    val host: String,
    val reason: String
)

object AntiPhishingEngine {
    private val trustedOfficialDomains = setOf(
        "vietcombank.com.vn", "techcombank.com", "techcombank.com.vn", "mbbank.com.vn",
        "bidv.com.vn", "vietinbank.vn", "acb.com.vn", "vpbank.com.vn", "tpb.vn",
        "sacombank.com.vn", "agribank.com.vn", "momo.vn", "zalopay.vn", "vnpay.vn",
        "facebook.com", "google.com", "youtube.com", "apple.com", "icloud.com",
        "paypal.com", "shopee.vn", "lazada.vn", "tiki.vn", "zalo.me", "telegram.org"
    )

    private val brandKeywords = listOf(
        "vietcombank", "techcombank", "mbbank", "vietinbank", "bidv", "vpbank",
        "sacombank", "agribank", "momo", "zalopay", "vnpay", "paypal", "appleid",
        "icloud", "faceb00k", "g00gle", "paypa1", "vcbdigibank"
    )

    private val riskyTlds = setOf("xyz", "top", "club", "click", "tk", "ml", "ga", "cf", "gq", "icu", "cfd", "buzz", "shop", "vip")
    private val sessionAllowedHosts = ConcurrentHashMap.newKeySet<String>()

    fun allowHostForSession(host: String) {
        if (host.isNotBlank()) sessionAllowedHosts.add(host.lowercase())
    }

    fun inspectUrl(rawUrl: String): PhishingAlert? {
        if (!rawUrl.startsWith("http://", true) && !rawUrl.startsWith("https://", true)) return null
        val host = runCatching { URI(rawUrl).host?.lowercase().orEmpty() }.getOrDefault("")
        if (host.isBlank() || sessionAllowedHosts.contains(host)) return null

        // Cho phép nếu đúng tên miền chính thức
        if (trustedOfficialDomains.any { host == it || host.endsWith(".$it") }) return null

        // 1. Tấn công giả mạo ký tự quốc tế Punycode (xn--)
        if (host.contains("xn--")) {
            return PhishingAlert(
                url = rawUrl,
                host = host,
                reason = "Tên miền dùng mã Punycode (xn--) có nguy cơ giả mạo ký tự thương hiệu"
            )
        }

        // 2. Tên miền nhái thương hiệu ngân hàng / ví điện tử / mạng xã hội
        val matchedBrand = brandKeywords.firstOrNull { host.contains(it) }
        if (matchedBrand != null) {
            val tld = host.substringAfterLast('.', "")
            val hasDeceptiveWord = host.contains("login") || host.contains("verify") ||
                host.contains("secure") || host.contains("update") || host.contains("support") ||
                host.contains("gift") || host.contains("nhanqua") || host.contains("xacthuc") ||
                host.contains("0") || host.contains("-") || tld in riskyTlds
            if (hasDeceptiveWord) {
                return PhishingAlert(
                    url = rawUrl,
                    host = host,
                    reason = "Cảnh báo giả mạo thương hiệu \"$matchedBrand\" trên tên miền không chính thức ($host)"
                )
            }
        }

        // 3. Trang đăng nhập ngân hàng/tài khoản chạy trực tiếp bằng địa chỉ IP công cộng
        if (Regex("^\\d{1,3}(\\.\\d{1,3}){3}$").matches(host) &&
            !host.startsWith("192.168.") && !host.startsWith("10.") && !host.startsWith("127.")
        ) {
            val low = rawUrl.lowercase()
            if (low.contains("login") || low.contains("bank") || low.contains("signin") || low.contains("verify")) {
                return PhishingAlert(
                    url = rawUrl,
                    host = host,
                    reason = "Trang yêu cầu đăng nhập chạy trực tiếp trên địa chỉ IP lạ ($host)"
                )
            }
        }

        return null
    }
}

/**
 * #8 Clean URL Engine — Tự động xóa các tham số theo dõi (fbclid, gclid, utm_*, si, igshid...).
 */
data class CleanUrlResult(
    val cleanedUrl: String,
    val strippedCount: Int
)

object CleanUrlEngine {
    private val TRACKING_KEYS = setOf(
        "fbclid", "gclid", "dclid", "gbraid", "wbraid", "msclkid", "yclid",
        "mc_cid", "mc_eid", "igshid", "igsh", "si", "spm", "ref_src", "ref_url",
        "_hsenc", "_hsmi", "mkt_tok", "vero_id", "oly_enc_id", "oly_anon_id",
        "tt_medium", "tt_content", "mibextid", "sxsrf", "ei", "ved", "uact",
        "feature", "pp"
    )

    fun clean(rawUrl: String): CleanUrlResult {
        if (!rawUrl.startsWith("http://", true) && !rawUrl.startsWith("https://", true)) {
            return CleanUrlResult(rawUrl, 0)
        }
        val qIdx = rawUrl.indexOf('?')
        if (qIdx < 0) return CleanUrlResult(rawUrl, 0)

        val hashIdx = rawUrl.indexOf('#', qIdx)
        val base = rawUrl.substring(0, qIdx)
        val query = if (hashIdx >= 0) rawUrl.substring(qIdx + 1, hashIdx) else rawUrl.substring(qIdx + 1)
        val fragment = if (hashIdx >= 0) rawUrl.substring(hashIdx) else ""
        if (query.isBlank()) return CleanUrlResult(rawUrl, 0)

        val kept = mutableListOf<String>()
        var stripped = 0
        for (pair in query.split('&')) {
            if (pair.isBlank()) continue
            val key = pair.substringBefore('=').lowercase()
            if (key.startsWith("utm_") || TRACKING_KEYS.contains(key)) {
                stripped++
            } else {
                kept.add(pair)
            }
        }
        if (stripped == 0) return CleanUrlResult(rawUrl, 0)
        val rebuilt = if (kept.isEmpty()) "$base$fragment" else "$base?${kept.joinToString("&")}$fragment"
        return CleanUrlResult(rebuilt, stripped)
    }
}

/**
 * #9 Két Mật Khẩu Cục Bộ Mã Hóa AES-256-GCM & Tự Động Điền Website.
 */
data class SavedCredential(
    val id: String = UUID.randomUUID().toString(),
    val host: String,
    val username: String,
    val password: String,
    val updatedAt: Long = System.currentTimeMillis()
)

object PasswordVaultManager {
    private const val VAULT_FILE_NAME = "xb_pwd_vault_aes.dat"

    private fun vaultFile(context: Context): File = File(context.filesDir, VAULT_FILE_NAME)

    fun listCredentials(context: Context): List<SavedCredential> {
        val f = vaultFile(context)
        if (!f.isFile) return emptyList()
        var tmp: File? = null
        return try {
            val readable = if (VaultCryptoEngine.isEncryptedFile(f)) {
                VaultCryptoEngine.decryptToTempFile(context, f).also { tmp = it }
            } else f
            val arr = JSONArray(readable.readText(Charsets.UTF_8))
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val host = o.optString("host")
                    val user = o.optString("username")
                    val pass = o.optString("password")
                    if (host.isNotBlank() && user.isNotBlank()) {
                        add(
                            SavedCredential(
                                id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                                host = host,
                                username = user,
                                password = pass,
                                updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                            )
                        )
                    }
                }
            }.sortedByDescending { it.updatedAt }
        } catch (_: Throwable) {
            emptyList()
        } finally {
            if (tmp != null && tmp?.absolutePath != f.absolutePath) {
                runCatching { tmp?.delete() }
            }
        }
    }

    private fun saveAll(context: Context, list: List<SavedCredential>) {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(JSONObject().apply {
                put("id", c.id)
                put("host", c.host)
                put("username", c.username)
                put("password", c.password)
                put("updatedAt", c.updatedAt)
            })
        }
        val f = vaultFile(context)
        f.writeText(arr.toString(), Charsets.UTF_8)
        VaultCryptoEngine.encryptFileInPlace(context, f)
    }

    fun upsertCredential(context: Context, host: String, username: String, password: String) {
        val cleanHost = SiteSettingsManager.normalizeHost(host).ifBlank { host.trim().lowercase() }
        val cleanUser = username.trim()
        if (cleanHost.isBlank() || cleanUser.isBlank() || password.isEmpty()) return
        val current = listCredentials(context).filterNot {
            it.host.equals(cleanHost, true) && it.username.equals(cleanUser, true)
        }.toMutableList()
        current.add(0, SavedCredential(host = cleanHost, username = cleanUser, password = password))
        saveAll(context, current)
    }

    fun deleteCredential(context: Context, id: String) {
        saveAll(context, listCredentials(context).filterNot { it.id == id })
    }

    fun generateStrongPassword(length: Int = 16): String {
        val upper = "ABCDEFGHJKLMNPQRSTUVWXYZ"
        val lower = "abcdefghijkmnopqrstuvwxyz"
        val digits = "23456789"
        val symbols = "@#\$%&*!?"
        val all = upper + lower + digits + symbols
        val rng = SecureRandom()
        val chars = mutableListOf(
            upper[rng.nextInt(upper.length)],
            lower[rng.nextInt(lower.length)],
            digits[rng.nextInt(digits.length)],
            symbols[rng.nextInt(symbols.length)]
        )
        while (chars.size < length.coerceAtLeast(12)) {
            chars.add(all[rng.nextInt(all.length)])
        }
        chars.shuffle(rng)
        return chars.joinToString("")
    }

    /**
     * Tự điền tài khoản & mật khẩu vào form đăng nhập trên trang web (100% TrustedHTML-safe).
     */
    fun buildAutofillJs(username: String, password: String): String {
        val uq = JSONObject.quote(username)
        val pq = JSONObject.quote(password)
        return """
            (function() {
                try {
                    var uVal = $uq;
                    var pVal = $pq;
                    function setNative(el, val) {
                        if (!el) return;
                        el.focus();
                        var desc = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value');
                        if (desc && desc.set) desc.set.call(el, val);
                        else el.value = val;
                        el.dispatchEvent(new Event('input', { bubbles: true }));
                        el.dispatchEvent(new Event('change', { bubbles: true }));
                    }
                    var passInput = document.querySelector('input[type="password"]:not([disabled])');
                    var userInput = document.querySelector('input[type="email"]:not([disabled]), input[name*="user"]:not([disabled]), input[name*="email"]:not([disabled]), input[name*="login"]:not([disabled]), input[autocomplete="username"]:not([disabled]), input[type="text"]:not([disabled])');
                    if (userInput) setNative(userInput, uVal);
                    if (passInput) setNative(passInput, pVal);
                } catch (e) {}
            })();
        """.trimIndent()
    }
}
