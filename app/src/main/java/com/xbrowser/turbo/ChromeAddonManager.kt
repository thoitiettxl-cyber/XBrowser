package com.xbrowser.turbo

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream

data class InstalledChromeAddon(
    val id: String,
    val name: String,
    val version: String,
    val description: String,
    val enabled: Boolean,
    val isBuiltIn: Boolean,
    val matches: List<String>,
    val jsFiles: List<String>,
    val cssFiles: List<String>,
    val runAt: String = "document_end"
)

object ChromeAddonManager {

    private const val PREFS_NAME = "xb_addons_prefs"
    private const val KEY_USER_ADDONS = "user_addons_json"
    private const val KEY_BUILTIN_DISABLED = "builtin_disabled_ids"
    private const val KEY_BUILTIN_DEFAULTS_V2 = "builtin_defaults_migrated_v2"
    private const val MAX_CRX_BYTES = 25 * 1024 * 1024 // 25 MB safety limit

    private val builtInCatalog = listOf(
        InstalledChromeAddon(
            id = "builtin_ublock",
            name = "uBlock Shield Filter Pro",
            version = "1.61.0",
            description = "Bộ lọc bổ sung chặn banner nổi, script theo dõi và overlay chuyển trang",
            enabled = true,
            isBuiltIn = true,
            matches = listOf("<all_urls>"),
            jsFiles = emptyList(),
            cssFiles = emptyList()
        ),
        InstalledChromeAddon(
            id = "builtin_sponsor",
            name = "SponsorBlock Auto-Skip",
            version = "5.9.2",
            description = "Tự động nhận diện và bỏ qua quảng cáo tài trợ, đoạn giới thiệu dài dòng",
            enabled = true,
            isBuiltIn = true,
            matches = listOf("<all_urls>"),
            jsFiles = emptyList(),
            cssFiles = emptyList()
        ),
        InstalledChromeAddon(
            id = "builtin_copy",
            name = "Copy & Right-Click Unlocker",
            version = "2.4.0",
            description = "Mở khóa chọn chữ, sao chép văn bản và menu chuột phải bị web khóa",
            enabled = true,
            isBuiltIn = true,
            matches = listOf("<all_urls>"),
            jsFiles = emptyList(),
            cssFiles = emptyList()
        ),
        InstalledChromeAddon(
            id = "builtin_speed",
            name = "Video Speed Controller HUD",
            version = "0.8.3",
            description = "Hiển thị nhãn tốc độ phát gọn nhẹ khi xem video trên nền web",
            enabled = false,
            isBuiltIn = true,
            matches = listOf("<all_urls>"),
            jsFiles = emptyList(),
            cssFiles = emptyList()
        ),
        InstalledChromeAddon(
            id = "builtin_dark",
            name = "Dark Reader Web",
            version = "4.9.92",
            description = "Làm dịu nền sáng ban đêm trên các trang đọc tin tức & diễn đàn",
            enabled = false,
            isBuiltIn = true,
            matches = listOf("<all_urls>"),
            jsFiles = emptyList(),
            cssFiles = emptyList()
        ),
        InstalledChromeAddon(
            id = "builtin_bypass",
            name = "Bypass Shortlinks",
            version = "3.2.1",
            description = "Tự động tăng tốc đếm ngược và mở khóa nút tải trang chia sẻ file",
            enabled = true,
            isBuiltIn = true,
            matches = listOf("<all_urls>"),
            jsFiles = emptyList(),
            cssFiles = emptyList()
        )
    )

    private fun addonsRootDir(context: Context): File {
        return File(context.filesDir, "chrome_addons").apply {
            if (!exists()) mkdirs()
        }
    }

    private fun readDisabledBuiltIns(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val defaultDisabled = builtInCatalog.filterNot { it.enabled }.map { it.id }.toSet()
        if (!prefs.contains(KEY_BUILTIN_DISABLED) || !prefs.getBoolean(KEY_BUILTIN_DEFAULTS_V2, false)) {
            val migrated = prefs.getStringSet(KEY_BUILTIN_DISABLED, emptySet()).orEmpty().toMutableSet()
            migrated.addAll(defaultDisabled)
            prefs.edit()
                .putStringSet(KEY_BUILTIN_DISABLED, HashSet(migrated))
                .putBoolean(KEY_BUILTIN_DEFAULTS_V2, true)
                .apply()
            return migrated
        }
        return prefs.getStringSet(KEY_BUILTIN_DISABLED, defaultDisabled).orEmpty().toSet()
    }

    fun listAddons(context: Context): List<InstalledChromeAddon> {
        val disabledBuiltIns = readDisabledBuiltIns(context)
        val builtIns = builtInCatalog.map { it.copy(enabled = !disabledBuiltIns.contains(it.id)) }
        val userAddons = loadUserAddons(context)
        return userAddons + builtIns
    }

    fun toggleAddon(context: Context, addonId: String, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (addonId.startsWith("builtin_")) {
            val nextSet = readDisabledBuiltIns(context).toMutableSet()
            if (enabled) nextSet.remove(addonId) else nextSet.add(addonId)
            prefs.edit()
                .putStringSet(KEY_BUILTIN_DISABLED, HashSet(nextSet))
                .putBoolean(KEY_BUILTIN_DEFAULTS_V2, true)
                .apply()
            return
        }
        val list = loadUserAddons(context).map { addon ->
            if (addon.id == addonId) addon.copy(enabled = enabled) else addon
        }
        saveUserAddons(context, list)
    }

    fun removeAddon(context: Context, addonId: String) {
        if (addonId.startsWith("builtin_")) return
        val nextList = loadUserAddons(context).filterNot { it.id == addonId }
        saveUserAddons(context, nextList)
        runCatching { File(addonsRootDir(context), addonId).deleteRecursively() }
    }

    fun isChromeWebStoreUrl(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        val low = rawUrl.lowercase()
        return low.contains("chromewebstore.google.com") ||
            (low.contains("chrome.google.com") && low.contains("/webstore"))
    }

    fun extractChromeExtensionId(rawInput: String): String? {
        val trimmed = rawInput.trim()
        val pureIdRegex = Regex("^[a-p]{32}$")
        if (pureIdRegex.matches(trimmed)) return trimmed

        val storeMatch = Regex(
            "(?:chromewebstore\\.google\\.com|chrome\\.google\\.com/webstore)/detail/(?:[^/]+/)?([a-p]{32})",
            RegexOption.IGNORE_CASE
        ).find(trimmed)
        return storeMatch?.groupValues?.getOrNull(1)?.lowercase()
    }

    suspend fun installFromInput(
        context: Context,
        rawInput: String,
        userAgent: String
    ): InstalledChromeAddon = withContext(Dispatchers.IO) {
        val input = rawInput.trim()
        if (input.isBlank()) error("Vui lòng nhập link Chrome Web Store, ID tiện ích hoặc URL .crx/.user.js")

        val extId = extractChromeExtensionId(input)
        val isUserScript = input.contains(".user.js", ignoreCase = true)

        if (extId != null) {
            val crxUrl =
                "https://clients2.google.com/service/update2/crx?response=redirect&prodversion=131.0.6778.200&acceptformat=crx2,crx3&x=id%3D$extId%26uc"
            val bytes = downloadBytesWithRedirects(crxUrl, userAgent)
            return@withContext installCrxOrZipBytes(context, extId, bytes)
        }

        if (!input.startsWith("http://", ignoreCase = true) && !input.startsWith("https://", ignoreCase = true)) {
            error("Không nhận diện được ID Chrome Add-on (32 ký tự a-p) hoặc URL hợp lệ")
        }

        val bytes = downloadBytesWithRedirects(input, userAgent)
        if (isUserScript) {
            val text = bytes.toString(Charsets.UTF_8)
            return@withContext installUserScript(context, input, text)
        }

        // Check if ZIP or CRX binary
        val zipStart = findZipHeaderOffset(bytes)
        if (zipStart >= 0) {
            val id = "crx_${System.currentTimeMillis()}"
            return@withContext installCrxOrZipBytes(context, id, bytes)
        }

        val asText = bytes.toString(Charsets.UTF_8)
        if (asText.contains("==UserScript==") || input.endsWith(".js", ignoreCase = true)) {
            return@withContext installUserScript(context, input, asText)
        }

        error("Tệp không phải gói Chrome Add-on (.crx/.zip) hoặc UserScript hợp lệ")
    }

    suspend fun installFromLocalUri(
        context: Context,
        uri: Uri,
        displayName: String?
    ): InstalledChromeAddon = withContext(Dispatchers.IO) {
        val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
            val data = stream.readBytes()
            if (data.size > MAX_CRX_BYTES) error("Gói tiện ích vượt quá giới hạn 25 MB")
            data
        } ?: error("Không thể đọc tệp đã chọn")

        val safeName = displayName?.trim().orEmpty()
        val zipStart = findZipHeaderOffset(bytes)
        if (zipStart >= 0) {
            val stem = safeName.substringBeforeLast('.').replace(Regex("[^a-zA-Z0-9_-]"), "")
            val id = if (stem.length == 32 && Regex("^[a-p]{32}$").matches(stem.lowercase())) {
                stem.lowercase()
            } else {
                "local_${System.currentTimeMillis()}"
            }
            return@withContext installCrxOrZipBytes(context, id, bytes)
        }

        val text = bytes.toString(Charsets.UTF_8)
        if (text.contains("==UserScript==") || safeName.endsWith(".js", ignoreCase = true)) {
            return@withContext installUserScript(context, safeName.ifBlank { uri.toString() }, text)
        }

        error("Tệp không phải gói Add-on Chrome (.crx/.zip) hoặc .user.js hợp lệ")
    }

    fun exportAddonsBundleJson(context: Context): String {
        val all = listAddons(context)
        val root = JSONObject()
        root.put("format", "xbrowser_chrome_addons_v1")
        val chromeIds = JSONArray()
        all.filter { !it.isBuiltIn && Regex("^[a-p]{32}$").matches(it.id) }.forEach { addon ->
            chromeIds.put(JSONObject().apply {
                put("id", addon.id)
                put("name", addon.name)
                put("enabled", addon.enabled)
            })
        }
        val builtIns = JSONObject()
        all.filter { it.isBuiltIn }.forEach { addon ->
            builtIns.put(addon.id, addon.enabled)
        }
        root.put("chrome_extensions", chromeIds)
        root.put("builtin_states", builtIns)
        return root.toString()
    }

    suspend fun importAddonsBundle(
        context: Context,
        rawText: String,
        userAgent: String
    ): Pair<Int, Int> = withContext(Dispatchers.IO) {
        val trimmed = rawText.trim()
        if (trimmed.isBlank()) error("Clipboard trống — hãy sao chép mã đồng bộ hoặc danh sách ID/link Chrome Add-on trước")

        var installedCount = 0
        var failedCount = 0

        if (trimmed.startsWith("{")) {
            val root = runCatching { JSONObject(trimmed) }.getOrNull()
            if (root != null) {
                val builtIns = root.optJSONObject("builtin_states")
                if (builtIns != null) {
                    val keys = builtIns.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        if (k.startsWith("builtin_")) {
                            toggleAddon(context, k, builtIns.optBoolean(k, true))
                        }
                    }
                }
                val exts = root.optJSONArray("chrome_extensions")
                if (exts != null) {
                    for (i in 0 until exts.length()) {
                        val obj = exts.optJSONObject(i) ?: continue
                        val id = obj.optString("id").trim()
                        val wantEnabled = obj.optBoolean("enabled", true)
                        if (id.isNotBlank()) {
                            runCatching {
                                val addon = installFromInput(context, id, userAgent)
                                if (!wantEnabled) toggleAddon(context, addon.id, false)
                                installedCount++
                            }.onFailure { failedCount++ }
                        }
                    }
                }
                return@withContext installedCount to failedCount
            }
        }

        // Fallback: parse multiple Chrome Web Store URLs or 32-char IDs separated by whitespace/newlines/commas
        val tokens = trimmed.split(Regex("[\\s,;]+")).map { it.trim() }.filter { it.isNotBlank() }.distinct()
        val idsOrUrls = tokens.filter { extractChromeExtensionId(it) != null || it.endsWith(".crx", true) || it.endsWith(".user.js", true) }
        if (idsOrUrls.isEmpty()) error("Không tìm thấy ID Chrome Add-on (32 ký tự) hoặc mã đồng bộ hợp lệ")
        for (item in idsOrUrls.take(12)) {
            runCatching {
                installFromInput(context, item, userAgent)
                installedCount++
            }.onFailure { failedCount++ }
        }
        installedCount to failedCount
    }

    private fun downloadBytesWithRedirects(rawUrl: String, userAgent: String): ByteArray {
        var currentUrl = rawUrl
        repeat(6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 45_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", userAgent)
                setRequestProperty("Accept", "*/*")
            }
            val code = conn.responseCode
            if (code in 301..308) {
                val loc = conn.getHeaderField("Location") ?: run {
                    conn.disconnect()
                    error("Thiếu chuyển hướng khi tải Add-on")
                }
                conn.disconnect()
                currentUrl = URL(URL(currentUrl), loc).toString()
            } else {
                try {
                    if (code !in 200..299) {
                        error("Máy chủ trả về HTTP $code (Hãy thử link Chrome Web Store khác hoặc file .crx/.user.js)")
                    }
                    val len = conn.contentLengthLong
                    if (len > MAX_CRX_BYTES) {
                        error("Gói tiện ích vượt quá giới hạn 25 MB")
                    }
                    return conn.inputStream.use { it.readBytes() }
                } finally {
                    conn.disconnect()
                }
            }
        }
        error("Quá nhiều chuyển hướng khi tải Add-on")
    }

    private fun findZipHeaderOffset(bytes: ByteArray): Int {
        if (bytes.size >= 16 &&
            bytes[0] == 'C'.code.toByte() &&
            bytes[1] == 'r'.code.toByte() &&
            bytes[2] == '2'.code.toByte() &&
            bytes[3] == '4'.code.toByte()
        ) {
            val version = readUint32Le(bytes, 4)
            if (version == 2) {
                val pubKeyLen = readUint32Le(bytes, 8)
                val sigLen = readUint32Le(bytes, 12)
                val offset = 16 + pubKeyLen + sigLen
                if (offset in 16 until bytes.size - 4) return offset
            } else if (version == 3) {
                val headerLen = readUint32Le(bytes, 8)
                val offset = 12 + headerLen
                if (offset in 12 until bytes.size - 4) return offset
            }
        }

        val scanLimit = minOf(bytes.size - 4, 64 * 1024)
        for (i in 0..scanLimit) {
            if (bytes[i] == 0x50.toByte() &&
                bytes[i + 1] == 0x4B.toByte() &&
                bytes[i + 2] == 0x03.toByte() &&
                bytes[i + 3] == 0x04.toByte()
            ) {
                return i
            }
        }
        return -1
    }

    private fun readUint32Le(bytes: ByteArray, offset: Int): Int {
        return (bytes[offset].toInt() and 0xFF) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 3].toInt() and 0xFF) shl 24)
    }

    private fun installCrxOrZipBytes(
        context: Context,
        addonId: String,
        rawBytes: ByteArray
    ): InstalledChromeAddon {
        val zipOffset = findZipHeaderOffset(rawBytes)
        if (zipOffset < 0) {
            error("Không tìm thấy dữ liệu ZIP bên trong gói .crx")
        }

        val addonDir = File(addonsRootDir(context), addonId)
        if (addonDir.exists()) addonDir.deleteRecursively()
        addonDir.mkdirs()

        ZipInputStream(ByteArrayInputStream(rawBytes, zipOffset, rawBytes.size - zipOffset)).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                if (entry.isDirectory) {
                    zis.closeEntry()
                    continue
                }
                val cleanPath = entry.name.replace('\\', '/').trimStart('/')
                if (cleanPath.contains("..") || cleanPath.isBlank()) {
                    zis.closeEntry()
                    continue
                }
                val outFile = File(addonDir, cleanPath)
                if (!outFile.canonicalPath.startsWith(addonDir.canonicalPath)) {
                    zis.closeEntry()
                    continue
                }
                outFile.parentFile?.mkdirs()
                FileOutputStream(outFile).use { fos ->
                    zis.copyTo(fos)
                }
                zis.closeEntry()
            }
        }

        val manifestFile = File(addonDir, "manifest.json")
        if (!manifestFile.exists()) {
            addonDir.deleteRecursively()
            error("Gói Add-on thiếu manifest.json")
        }

        val manifest = JSONObject(manifestFile.readText(Charsets.UTF_8))
        val rawName = manifest.optString("name", addonId)
        val rawDesc = manifest.optString("description", "")
        val resolvedName = resolveLocaleMessage(addonDir, rawName).ifBlank { addonId }
        val resolvedDesc = resolveLocaleMessage(addonDir, rawDesc).ifBlank { "Tiện ích mở rộng Chrome (.crx)" }
        val version = manifest.optString("version", "1.0")

        val matches = LinkedHashSet<String>()
        val jsFiles = LinkedHashSet<String>()
        val cssFiles = LinkedHashSet<String>()
        var runAt = "document_end"

        val contentScripts = manifest.optJSONArray("content_scripts")
        if (contentScripts != null) {
            for (i in 0 until contentScripts.length()) {
                val csObj = contentScripts.optJSONObject(i) ?: continue
                if (csObj.optString("run_at", "").equals("document_start", ignoreCase = true)) {
                    runAt = "document_start"
                }
                csObj.optJSONArray("matches")?.let { mArr ->
                    for (j in 0 until mArr.length()) {
                        mArr.optString(j).takeIf { it.isNotBlank() }?.let { matches.add(it) }
                    }
                }
                csObj.optJSONArray("js")?.let { jArr ->
                    for (j in 0 until jArr.length()) {
                        val rel = jArr.optString(j).trimStart('/')
                        if (rel.isNotBlank() && File(addonDir, rel).isFile) jsFiles.add(rel)
                    }
                }
                csObj.optJSONArray("css")?.let { cArr ->
                    for (j in 0 until cArr.length()) {
                        val rel = cArr.optString(j).trimStart('/')
                        if (rel.isNotBlank() && File(addonDir, rel).isFile) cssFiles.add(rel)
                    }
                }
            }
        }

        if (jsFiles.isEmpty() && cssFiles.isEmpty()) {
            // Scan common unpacked content script JS files as fallback for Action/Popup utilities
            addonDir.walkTopDown()
                .filter { it.isFile && it.extension.equals("js", ignoreCase = true) }
                .take(3)
                .forEach { file ->
                    val rel = file.relativeTo(addonDir).path.replace('\\', '/')
                    if (!rel.contains("background", ignoreCase = true)) {
                        jsFiles.add(rel)
                    }
                }
        }

        if (matches.isEmpty()) {
            matches.add("<all_urls>")
        }

        val addon = InstalledChromeAddon(
            id = addonId,
            name = resolvedName,
            version = version,
            description = resolvedDesc,
            enabled = true,
            isBuiltIn = false,
            matches = matches.toList(),
            jsFiles = jsFiles.toList(),
            cssFiles = cssFiles.toList(),
            runAt = runAt
        )
        upsertUserAddon(context, addon)
        return addon
    }

    private fun installUserScript(
        context: Context,
        sourceUrl: String,
        scriptText: String
    ): InstalledChromeAddon {
        val addonId = "us_${Math.abs(sourceUrl.hashCode())}"
        val addonDir = File(addonsRootDir(context), addonId)
        if (addonDir.exists()) addonDir.deleteRecursively()
        addonDir.mkdirs()

        val nameMatch = Regex("//\\s*@name\\s+(.+)").find(scriptText)?.groupValues?.getOrNull(1)?.trim()
        val versionMatch = Regex("//\\s*@version\\s+(.+)").find(scriptText)?.groupValues?.getOrNull(1)?.trim()
        val descMatch = Regex("//\\s*@description\\s+(.+)").find(scriptText)?.groupValues?.getOrNull(1)?.trim()
        val runAt = parseUserScriptRunAt(scriptText)

        val matches = Regex("//\\s*@(?:match|include)\\s+(.+)")
            .findAll(scriptText)
            .map { it.groupValues[1].trim() }
            .filter { it.isNotBlank() }
            .toList()
            .ifEmpty { listOf("<all_urls>") }

        // Download & locally cache @require dependencies (Engine+ Add-on v2)
        val requireUrls = parseUserScriptRequires(scriptText)
        val bundledJsFiles = mutableListOf<String>()
        requireUrls.take(5).forEachIndexed { idx, reqUrl ->
            runCatching {
                val conn = (URL(reqUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8_000
                    readTimeout = 10_000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "XBrowser-EnginePlus/7.0")
                }
                if (conn.responseCode in 200..299) {
                    val libText = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    if (libText.isNotBlank() && libText.length <= 2 * 1024 * 1024) {
                        val fileName = "require_$idx.js"
                        File(addonDir, fileName).writeText(libText, Charsets.UTF_8)
                        bundledJsFiles.add(fileName)
                    }
                }
                conn.disconnect()
            }
        }

        File(addonDir, "userscript.js").writeText(scriptText, Charsets.UTF_8)
        bundledJsFiles.add("userscript.js")

        val addon = InstalledChromeAddon(
            id = addonId,
            name = nameMatch ?: "Chrome Script",
            version = versionMatch ?: "1.0",
            description = descMatch ?: "Tiện ích UserScript",
            enabled = true,
            isBuiltIn = false,
            matches = matches,
            jsFiles = bundledJsFiles,
            cssFiles = emptyList(),
            runAt = runAt
        )
        upsertUserAddon(context, addon)
        return addon
    }

    private fun resolveLocaleMessage(addonDir: File, rawValue: String): String {
        if (!rawValue.startsWith("__MSG_") || !rawValue.endsWith("__")) return rawValue
        val msgKey = rawValue.removePrefix("__MSG_").removeSuffix("__")
        val localeDirs = listOf("en", "en_US", "vi")
        for (loc in localeDirs) {
            val file = File(addonDir, "_locales/$loc/messages.json")
            if (!file.exists()) continue
            runCatching {
                val json = JSONObject(file.readText(Charsets.UTF_8))
                val entry = json.optJSONObject(msgKey) ?: json.keys().asSequence()
                    .firstOrNull { it.equals(msgKey, ignoreCase = true) }
                    ?.let { json.optJSONObject(it) }
                val message = entry?.optString("message").orEmpty()
                if (message.isNotBlank()) return message
            }
        }
        return rawValue
    }

    private fun upsertUserAddon(context: Context, addon: InstalledChromeAddon) {
        val current = loadUserAddons(context).filterNot { it.id == addon.id }.toMutableList()
        current.add(0, addon)
        saveUserAddons(context, current)
    }

    private fun loadUserAddons(context: Context): List<InstalledChromeAddon> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_USER_ADDONS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        InstalledChromeAddon(
                            id = obj.optString("id"),
                            name = obj.optString("name"),
                            version = obj.optString("version", "1.0"),
                            description = obj.optString("description"),
                            enabled = obj.optBoolean("enabled", true),
                            isBuiltIn = false,
                            matches = jsonArrayToList(obj.optJSONArray("matches")).ifEmpty { listOf("<all_urls>") },
                            jsFiles = jsonArrayToList(obj.optJSONArray("jsFiles")),
                            cssFiles = jsonArrayToList(obj.optJSONArray("cssFiles")),
                            runAt = obj.optString("runAt", "document_end")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveUserAddons(context: Context, addons: List<InstalledChromeAddon>) {
        val arr = JSONArray()
        addons.forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id)
                put("name", a.name)
                put("version", a.version)
                put("description", a.description)
                put("enabled", a.enabled)
                put("matches", JSONArray(a.matches))
                put("jsFiles", JSONArray(a.jsFiles))
                put("cssFiles", JSONArray(a.cssFiles))
                put("runAt", a.runAt)
            })
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USER_ADDONS, arr.toString())
            .apply()
    }

    private fun jsonArrayToList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                arr.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
            }
        }
    }

    fun parseUserScriptRequires(scriptText: String): List<String> {
        return Regex("//\\s*@require\\s+(https?://\\S+)")
            .findAll(scriptText)
            .map { it.groupValues[1].trim() }
            .distinct()
            .toList()
    }

    fun parseUserScriptRunAt(scriptText: String): String {
        val raw = Regex("//\\s*@run-at\\s+(\\S+)").find(scriptText)?.groupValues?.getOrNull(1)?.trim().orEmpty()
        return if (raw.equals("document-start", ignoreCase = true) || raw.equals("document_start", ignoreCase = true)) {
            "document_start"
        } else {
            "document_end"
        }
    }

    /**
     * Builds early JS payload for all enabled user addons marked runAt == "document_start".
     * Executed BEFORE any webpage JS via WebViewCompat.addDocumentStartJavaScript.
     */
    fun buildDocumentStartAddonsPayload(context: Context): String {
        val startAddons = listAddons(context).filter { !it.isBuiltIn && it.enabled && it.runAt == "document_start" }
        if (startAddons.isEmpty()) return ""
        val rootDir = addonsRootDir(context)
        val sb = StringBuilder()
        startAddons.forEach { addon ->
            val addonDir = File(rootDir, addon.id)
            val patternsJson = JSONArray(addon.matches).toString()
            val codeSb = StringBuilder()
            addon.jsFiles.forEach { relJs ->
                val f = File(addonDir, relJs)
                if (f.isFile) {
                    val jsContent = runCatching { f.readText(Charsets.UTF_8) }.getOrNull().orEmpty()
                    if (jsContent.isNotBlank()) codeSb.append(jsContent).append("\n")
                }
            }
            if (codeSb.isNotEmpty()) {
                val guardFlag = "__xb_ds_${addon.id}".replace(Regex("[^a-zA-Z0-9_]"), "_")
                sb.append(
                    """
                    try {
                        var __pats = $patternsJson;
                        var __href = String(location.href || '');
                        var __ok = __pats.some(function(p) {
                            if (p === '<all_urls>' || p === '*' || p === '*://*/*') return true;
                            var rx = '^' + p.replace(/[.+?^{}${'$'}( )|[\\]\\\\]/g, '\\\\${'$'}&').replace(/\\*/g, '.*') + '${'$'}';
                            try { return new RegExp(rx, 'i').test(__href); } catch (e) { return false; }
                        });
                        if (__ok && !window['$guardFlag']) {
                            window['$guardFlag'] = true;
                            (function() {
                                $codeSb
                            })();
                        }
                    } catch (e) {}
                    """.trimIndent()
                ).append("\n")
            }
        }
        return sb.toString()
    }

    private fun matchesPageUrl(pageUrl: String, patterns: List<String>): Boolean {
        if (pageUrl.isBlank() || patterns.isEmpty()) return true
        return patterns.any { pat ->
            val p = pat.trim()
            if (p == "<all_urls>" || p == "*" || p == "*://*/*") return@any true
            val regexStr = buildString {
                append('^')
                for (ch in p) {
                    when (ch) {
                        '*' -> append(".*")
                        '?' -> append('.')
                        '.', '/', '+', '(', ')', '[', ']', '{', '}', '^', '$', '|', '\\' -> append('\\').append(ch)
                        else -> append(ch)
                    }
                }
                append('$')
            }
            runCatching { Regex(regexStr, RegexOption.IGNORE_CASE).containsMatchIn(pageUrl) }.getOrDefault(false)
        }
    }

    fun buildAddonInjectionScript(
        context: Context,
        pageUrl: String,
        floatingVideoPinEnabled: Boolean,
        nightModeEnabled: Boolean
    ): String {
        val allAddons = listAddons(context)
        val enabledIds = allAddons.filter { it.enabled }.map { it.id }.toSet()
        val isDarkActive = nightModeEnabled || enabledIds.contains("builtin_dark")
        val floatingPinFlag = if (floatingVideoPinEnabled) "true" else "false"

        val sb = StringBuilder()
        sb.append(
            """
            (function() {
                try {
                    // 1. Google Chrome Extension & UserScript API Polyfill (Dùng chung Add-on mọi tab)
                    if (!window.chrome) window.chrome = {};
                    if (!window.chrome.runtime) {
                        window.chrome.runtime = {
                            id: 'xbrowser-crx-runtime',
                            getURL: function(p) { return p || ''; },
                            getManifest: function() { return { manifest_version: 3, name: 'XBrowser Chrome Runtime', version: '4.4.0' }; },
                            onMessage: { addListener: function() {}, removeListener: function() {} },
                            sendMessage: function(msg, cb) { if (typeof cb === 'function') try { cb({}); } catch(e) {} }
                        };
                    }
                    if (!window.chrome.i18n) {
                        window.chrome.i18n = {
                            getMessage: function(name) { return name || ''; },
                            getUILanguage: function() { return navigator.language || 'vi'; }
                        };
                    }
                    if (!window.chrome.tabs) {
                        window.chrome.tabs = {
                            query: function(q, cb) {
                                var cur = [{ id: 1, active: true, url: location.href, title: document.title || '' }];
                                if (typeof cb === 'function') try { cb(cur); } catch(e) {}
                                return Promise.resolve(cur);
                            }
                        };
                    }
                    if (!window.chrome.storage) {
                        var mkStorageArea = function(prefix) {
                            return {
                                get: function(keys, cb) {
                                    var out = {};
                                    try {
                                        if (keys === null || keys === undefined) {
                                            for (var si = 0; si < localStorage.length; si++) {
                                                var sk = localStorage.key(si);
                                                if (sk && sk.indexOf(prefix) === 0) {
                                                    out[sk.slice(prefix.length)] = JSON.parse(localStorage.getItem(sk));
                                                }
                                            }
                                        } else {
                                            var arr = Array.isArray(keys) ? keys : (typeof keys === 'string' ? [keys] : Object.keys(keys || {}));
                                            arr.forEach(function(k) {
                                                var v = localStorage.getItem(prefix + k);
                                                if (v !== null) out[k] = JSON.parse(v);
                                                else if (keys && typeof keys === 'object' && !Array.isArray(keys) && keys.hasOwnProperty(k)) out[k] = keys[k];
                                            });
                                        }
                                    } catch (e) {}
                                    if (typeof cb === 'function') cb(out);
                                    return Promise.resolve(out);
                                },
                                set: function(items, cb) {
                                    try {
                                        Object.keys(items || {}).forEach(function(k) {
                                            localStorage.setItem(prefix + k, JSON.stringify(items[k]));
                                        });
                                    } catch (e) {}
                                    if (typeof cb === 'function') cb();
                                    return Promise.resolve();
                                },
                                remove: function(keys, cb) {
                                    try {
                                        var arr = Array.isArray(keys) ? keys : [keys];
                                        arr.forEach(function(k) { localStorage.removeItem(prefix + k); });
                                    } catch (e) {}
                                    if (typeof cb === 'function') cb();
                                    return Promise.resolve();
                                },
                                clear: function(cb) {
                                    try {
                                        var toDel = [];
                                        for (var ci = 0; ci < localStorage.length; ci++) {
                                            var ck = localStorage.key(ci);
                                            if (ck && ck.indexOf(prefix) === 0) toDel.push(ck);
                                        }
                                        toDel.forEach(function(k) { localStorage.removeItem(k); });
                                    } catch (e) {}
                                    if (typeof cb === 'function') cb();
                                    return Promise.resolve();
                                }
                            };
                        };
                        var sharedArea = mkStorageArea('__xb_crx_');
                        window.chrome.storage = {
                            local: sharedArea,
                            sync: sharedArea,
                            onChanged: { addListener: function() {}, removeListener: function() {} }
                        };
                    }
                    if (!window.browser) window.browser = window.chrome;
                    if (!window.GM_addStyle) {
                        window.GM_addStyle = function(css) {
                            var st = document.createElement('style');
                            st.textContent = css;
                            (document.head || document.documentElement).appendChild(st);
                            return st;
                        };
                    }
                    if (!window.GM_getValue) {
                        window.GM_getValue = function(k, def) {
                            try {
                                var v = localStorage.getItem('__xb_gm_' + k);
                                return v !== null ? JSON.parse(v) : def;
                            } catch (e) { return def; }
                        };
                    }
                    if (!window.GM_setValue) {
                        window.GM_setValue = function(k, val) {
                            try { localStorage.setItem('__xb_gm_' + k, JSON.stringify(val)); } catch (e) {}
                        };
                    }
                    if (!window.GM_deleteValue) {
                        window.GM_deleteValue = function(k) {
                            try { localStorage.removeItem('__xb_gm_' + k); } catch (e) {}
                        };
                    }
                    if (!window.GM_info) {
                        window.GM_info = { scriptHandler: 'XBrowser Engine+ Runtime', version: '7.0.0' };
                    }
                    if (!window.GM_xmlhttpRequest) {
                        window.GM_xmlhttpRequest = function(details) {
                            if (!details || !details.url) return { abort: function() {} };
                            if (window.AndroidVideoBridge && window.AndroidVideoBridge.gmXhr) {
                                window.__xbGmXhrCbs = window.__xbGmXhrCbs || {};
                                window.__xbGmXhrSeq = window.__xbGmXhrSeq || 1;
                                var id = 'xhr_' + (window.__xbGmXhrSeq++);
                                window.__xbGmXhrCbs[id] = details;
                                window.AndroidVideoBridge.gmXhr(
                                    id,
                                    String(details.method || 'GET'),
                                    String(details.url),
                                    JSON.stringify(details.headers || {}),
                                    details.data != null ? String(details.data) : ''
                                );
                                return { abort: function() { delete window.__xbGmXhrCbs[id]; } };
                            }
                            fetch(details.url, {
                                method: details.method || 'GET',
                                headers: details.headers || {},
                                body: details.data
                            }).then(function(res) {
                                return res.text().then(function(txt) {
                                    if (typeof details.onload === 'function') {
                                        details.onload({ status: res.status, statusText: res.statusText, responseText: txt, finalUrl: res.url });
                                    }
                                });
                            }).catch(function(err) {
                                if (typeof details.onerror === 'function') details.onerror(err);
                            });
                            return { abort: function() {} };
                        };
                    }
                    window.unsafeWindow = window;

                    // 2. Chrome Web Store 1-Tap Install Button
                    var hostLow = (location.hostname || '').toLowerCase();
                    if ((hostLow.indexOf('chromewebstore.google.com') !== -1 || (hostLow.indexOf('chrome.google.com') !== -1 && location.pathname.indexOf('/webstore') !== -1)) && !document.getElementById('__xb_cws_install')) {
                        if (location.pathname.indexOf('/detail/') !== -1) {
                            var cwsBtn = document.createElement('button');
                            cwsBtn.id = '__xb_cws_install';
                            cwsBtn.textContent = '🧩 Cài Add-on này vào XBrowser';
                            cwsBtn.style.cssText = 'position:fixed;bottom:18px;right:16px;z-index:2147483647;background:linear-gradient(135deg,#00E5FF,#00E676);color:#05060A;border:none;border-radius:16px;padding:11px 16px;font-family:sans-serif;font-size:13px;font-weight:800;box-shadow:0 6px 22px rgba(0,229,255,0.4);';
                            cwsBtn.onclick = function() {
                                if (window.AndroidVideoBridge && window.AndroidVideoBridge.onInstallChromeStoreAddon) {
                                    window.AndroidVideoBridge.onInstallChromeStoreAddon(location.href);
                                }
                            };
                            (document.body || document.documentElement).appendChild(cwsBtn);
                        }
                    }

                    // 3. Night Mode CSS (exact counter-inversion so video never turns into X-ray negative)
                    var nightStyle = document.getElementById('__xb_night_mode_css');
                    window.__xbNightInvertActive = $isDarkActive;
                    if ($isDarkActive) {
                        if (!nightStyle) {
                            nightStyle = document.createElement('style');
                            nightStyle.id = '__xb_night_mode_css';
                            nightStyle.textContent = 'html { filter: invert(1) hue-rotate(180deg) !important; background: #0B0E17 !important; } img, picture, canvas, iframe { filter: invert(1) hue-rotate(180deg) !important; } video { filter: invert(1) hue-rotate(180deg); }';
                            (document.head || document.documentElement).appendChild(nightStyle);
                        }
                    } else if (nightStyle) {
                        nightStyle.remove();
                    }
                    if (window.__xbCollectVideos && window.__xbApplySharpness) {
                        window.__xbCollectVideos().forEach(window.__xbApplySharpness);
                    }

                    // 4. Built-in Add-on: Copy & Right-Click Unlocker
                    if (${enabledIds.contains("builtin_copy")} && !window.__xbCopyUnlocked) {
                        window.__xbCopyUnlocked = true;
                        var unlockCss = document.createElement('style');
                        unlockCss.textContent = '*, *::before, *::after { -webkit-user-select: text !important; user-select: text !important; }';
                        (document.head || document.documentElement).appendChild(unlockCss);
                        ['contextmenu', 'selectstart', 'copy', 'cut'].forEach(function(evt) {
                            document.addEventListener(evt, function(e) { e.stopPropagation(); }, true);
                        });
                    }

                    // 5. Built-in Add-on: SponsorBlock / Bypass Shortlinks helper
                    if (${enabledIds.contains("builtin_sponsor")}) {
                        document.querySelectorAll('.ytp-ad-skip-button, .ytp-skip-ad-button, [class*="skip-intro"], [class*="skipIntro"]').forEach(function(b) {
                            if (b && typeof b.click === 'function' && b.offsetParent !== null) b.click();
                        });
                    }
                    if (${enabledIds.contains("builtin_bypass")}) {
                        document.querySelectorAll('[id*="wait"], [class*="wait"], .countdown-timer').forEach(function(el) {
                            if ((el.innerText || '').length < 40 && el.querySelectorAll('video').length === 0) {
                                el.style.setProperty('pointer-events', 'none', 'important');
                            }
                        });
                    }

                    // 6. Built-in Add-on: Video Speed Controller HUD badge
                    if (${enabledIds.contains("builtin_speed")}) {
                        document.querySelectorAll('video').forEach(function(v) {
                            var p = v.parentElement;
                            if (!p || p.querySelector('.__xb_vsc_badge')) return;
                            var badge = document.createElement('div');
                            badge.className = '__xb_vsc_badge';
                            badge.style.cssText = 'position:absolute;top:10px;left:10px;z-index:2147483645;background:rgba(5,6,10,0.75);color:#00E5FF;border:1px solid rgba(0,229,255,0.45);border-radius:8px;padding:3px 8px;font-family:sans-serif;font-size:11px;font-weight:700;cursor:pointer;';
                            badge.textContent = (v.playbackRate || 1.0).toFixed(1) + 'x';
                            badge.onclick = function(e) {
                                e.stopPropagation();
                                var r = v.playbackRate || 1.0;
                                v.playbackRate = r >= 2.0 ? 1.0 : Number((r + 0.25).toFixed(2));
                                badge.textContent = v.playbackRate.toFixed(1) + 'x';
                            };
                            if (getComputedStyle(p).position === 'static') p.style.position = 'relative';
                            p.appendChild(badge);
                        });
                    }

                    // 7. Floating Video Pin Bar (Tải nhanh | PiP | 2x)
                    if ($floatingPinFlag) {
                        document.querySelectorAll('video').forEach(function(v) {
                            var vr = v.getBoundingClientRect();
                            if (vr.width < 220 || vr.height < 120) return;
                            var p = (v.closest && v.closest('#movie_player, .html5-video-player, #video-player-bg, #html5video, .video-player, .player-wrapper')) || v.parentElement;
                            if (!p || p.querySelector('.__xb_video_pin')) return;
                            if (getComputedStyle(p).position === 'static') p.style.position = 'relative';
                            var bar = document.createElement('div');
                            bar.className = '__xb_video_pin';
                            bar.style.cssText = 'position:absolute;top:8px;right:8px;z-index:2147483645;display:flex;gap:5px;background:rgba(8,11,20,0.86);border:1px solid rgba(0,230,118,0.48);border-radius:12px;padding:4px 7px;backdrop-filter:blur(6px);';
                            function mk(txt, color, onClk) {
                                var btn = document.createElement('button');
                                btn.textContent = txt;
                                btn.style.cssText = 'background:rgba(255,255,255,0.08);color:' + color + ';border:none;border-radius:8px;padding:4px 7px;font-family:sans-serif;font-size:10px;font-weight:800;';
                                btn.onclick = function(ev) { ev.preventDefault(); ev.stopPropagation(); onClk(); };
                                bar.appendChild(btn);
                            }
                            mk('⬇️ Tải', '#FF783B', function() {
                                var src = v.currentSrc || v.src || '';
                                if (window.AndroidVideoBridge && window.AndroidVideoBridge.onQuickDownloadVideo) {
                                    window.AndroidVideoBridge.onQuickDownloadVideo(src);
                                }
                            });
                            mk('🖼 PiP', '#00E5FF', function() {
                                if (window.AndroidVideoBridge && window.AndroidVideoBridge.onEnterPipMode) {
                                    window.AndroidVideoBridge.onEnterPipMode();
                                }
                            });
                            mk('⚡ 2x', '#00E676', function() {
                                v.playbackRate = (v.playbackRate >= 1.9) ? 1.0 : 2.0;
                            });
                            p.appendChild(bar);
                        });
                    } else {
                        document.querySelectorAll('.__xb_video_pin').forEach(function(el) { el.remove(); });
                    }
            """.trimIndent()
        )

        // 8. Execute Installed Chrome Add-ons (.crx / .user.js content scripts & CSS)
        val rootDir = addonsRootDir(context)
        allAddons.filter { !it.isBuiltIn && it.enabled }.forEach { addon ->
            if (!matchesPageUrl(pageUrl, addon.matches)) return@forEach
            val addonDir = File(rootDir, addon.id)

            addon.cssFiles.forEach { relCss ->
                val f = File(addonDir, relCss)
                if (f.isFile) {
                    val cssContent = runCatching { f.readText(Charsets.UTF_8) }.getOrNull().orEmpty()
                    if (cssContent.isNotBlank()) {
                        val b64 = android.util.Base64.encodeToString(cssContent.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
                        val domId = "__xb_crx_css_${addon.id}_${relCss.hashCode()}"
                        sb.append(
                            """
                            try {
                                if (!document.getElementById('$domId')) {
                                    var st = document.createElement('style');
                                    st.id = '$domId';
                                    st.textContent = decodeURIComponent(escape(atob('$b64')));
                                    (document.head || document.documentElement).appendChild(st);
                                }
                            } catch (e) {}
                            """.trimIndent()
                        )
                    }
                }
            }

            addon.jsFiles.forEach { relJs ->
                val f = File(addonDir, relJs)
                if (f.isFile) {
                    val jsContent = runCatching { f.readText(Charsets.UTF_8) }.getOrNull().orEmpty()
                    if (jsContent.isNotBlank()) {
                        val guardFlag = "__xb_ran_${addon.id}_${relJs.hashCode()}".replace(Regex("[^a-zA-Z0-9_]"), "_")
                        sb.append(
                            """
                            try {
                                if (!window['$guardFlag']) {
                                    window['$guardFlag'] = true;
                                    (function() {
                                        $jsContent
                                    })();
                                }
                            } catch (e) {}
                            """.trimIndent()
                        )
                    }
                }
            }
        }

        sb.append(
            """
                } catch (e) {}
            })();
            """.trimIndent()
        )
        return sb.toString()
    }
}
