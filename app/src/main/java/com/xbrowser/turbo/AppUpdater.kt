package com.xbrowser.turbo

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val tag: String,
    val version: String,
    val name: String,
    val notes: String,
    val apkUrl: String,
    val apkSize: Long,
    val htmlUrl: String
)

object AppUpdater {
    const val DEFAULT_REPO = "nguyenthanhmrt/XBrowser"
    private const val CHECK_INTERVAL_MS = 6L * 3600L * 1000L

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences("xbrowser_updater", Context.MODE_PRIVATE)

    fun repo(ctx: Context): String =
        prefs(ctx).getString("update_repo", DEFAULT_REPO)?.trim().orEmpty().ifEmpty { DEFAULT_REPO }

    fun setRepo(ctx: Context, rawRepo: String) {
        val cleaned = rawRepo.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .trim('/')
            .ifEmpty { DEFAULT_REPO }
        prefs(ctx).edit().putString("update_repo", cleaned).apply()
    }

    fun autoCheck(ctx: Context): Boolean =
        prefs(ctx).getBoolean("auto_update", true)

    fun setAutoCheck(ctx: Context, enabled: Boolean) {
        prefs(ctx).edit().putBoolean("auto_update", enabled).apply()
    }

    fun currentVersion(ctx: Context): String =
        runCatching {
            ctx.packageManager.getPackageInfo(contextPackageName(ctx), 0).versionName ?: "1.1.0"
        }.getOrDefault("1.1.0")

    private fun contextPackageName(ctx: Context): String = ctx.packageName

    fun isNewer(remote: String, local: String): Boolean {
        fun parseParts(s: String): List<Int> =
            s.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore('-')
                .split('.')
                .map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }

        val r = parseParts(remote)
        val l = parseParts(local)
        val count = maxOf(r.size, l.size)
        for (i in 0 until count) {
            val rv = r.getOrElse(i) { 0 }
            val lv = l.getOrElse(i) { 0 }
            if (rv != lv) return rv > lv
        }
        return false
    }

    sealed class CheckResult {
        data class UpdateAvailable(val info: ReleaseInfo) : CheckResult()
        data class UpToDate(val current: String, val latest: String) : CheckResult()
        data class Error(val message: String, val releasesUrl: String) : CheckResult()
    }

    suspend fun check(ctx: Context, force: Boolean = false): CheckResult? = withContext(Dispatchers.IO) {
        val p = prefs(ctx)
        val now = System.currentTimeMillis()
        if (!force && now - p.getLong("last_check_ms", 0L) < CHECK_INTERVAL_MS) {
            return@withContext null
        }

        val r = repo(ctx)
        val releasesPage = "https://github.com/$r/releases"
        val apiUrl = "https://api.github.com/repos/$r/releases/latest"
        val conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12_000
            readTimeout = 15_000
            setRequestProperty("User-Agent", "XBrowser-Turbo-Android")
            setRequestProperty("Accept", "application/vnd.github+json")
        }

        try {
            val code = conn.responseCode
            if (code == 404) {
                return@withContext CheckResult.Error(
                    "Chưa có bản phát hành (Release) nào trên $r.",
                    releasesPage
                )
            }
            if (code == 403 || code == 429) {
                return@withContext CheckResult.Error(
                    "GitHub API đang giới hạn lượt truy cập. Thử lại sau.",
                    releasesPage
                )
            }
            if (code !in 200..299) {
                return@withContext CheckResult.Error("Lỗi máy chủ HTTP $code", releasesPage)
            }

            p.edit().putLong("last_check_ms", now).apply()
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name").trim()
            val remoteVer = tag.removePrefix("v").removePrefix("V")
            val localVer = currentVersion(ctx)

            if (remoteVer.isEmpty() || !isNewer(remoteVer, localVer)) {
                return@withContext CheckResult.UpToDate(
                    current = localVer,
                    latest = remoteVer.ifEmpty { localVer }
                )
            }

            val assets = json.optJSONArray("assets")
            var apkUrl = ""
            var apkSize = 0L
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val assetName = asset.optString("name").lowercase()
                    if (assetName.endsWith(".apk")) {
                        apkUrl = asset.optString("browser_download_url")
                        apkSize = asset.optLong("size")
                        if ("arm64" in assetName) break
                    }
                }
            }

            val info = ReleaseInfo(
                tag = tag,
                version = remoteVer,
                name = json.optString("name").ifBlank { "XBrowser Turbo $tag" },
                notes = json.optString("body").trim().ifBlank { "Cải thiện tốc độ, chặn quảng cáo và trải nghiệm phát video." },
                apkUrl = apkUrl,
                apkSize = apkSize,
                htmlUrl = json.optString("html_url").ifBlank { releasesPage }
            )
            CheckResult.UpdateAvailable(info)
        } catch (e: Exception) {
            CheckResult.Error(
                e.message ?: "Không thể kết nối máy chủ kiểm tra cập nhật.",
                releasesPage
            )
        } finally {
            conn.disconnect()
        }
    }

    suspend fun downloadApk(
        ctx: Context,
        url: String,
        onProgress: (Long, Long) -> Unit
    ): File = withContext(Dispatchers.IO) {
        var currentUrl = url
        var activeConn: HttpURLConnection? = null
        repeat(6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 60_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "XBrowser-Turbo-Updater")
            }
            val code = conn.responseCode
            if (code in 301..308) {
                val loc = conn.getHeaderField("Location") ?: error("Thiếu địa chỉ chuyển hướng")
                conn.disconnect()
                currentUrl = URL(URL(currentUrl), loc).toString()
            } else {
                activeConn = conn
                return@repeat
            }
        }

        val conn = activeConn ?: error("Quá nhiều chuyển hướng khi tải APK")
        try {
            if (conn.responseCode !in 200..299) {
                error("Tải thất bại (HTTP ${conn.responseCode})")
            }
            val total = conn.contentLengthLong
            val updatesDir = File(ctx.cacheDir, "updates").apply { mkdirs() }
            val outFile = File(updatesDir, "XBrowser-Turbo-update.apk")
            val tmpFile = File(updatesDir, "XBrowser-Turbo-update.apk.part")
            if (tmpFile.exists()) tmpFile.delete()

            conn.inputStream.use { input ->
                FileOutputStream(tmpFile).use { output ->
                    val buf = ByteArray(16 * 1024)
                    var got = 0L
                    var lastEmit = 0L
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        output.write(buf, 0, read)
                        got += read
                        val now = System.currentTimeMillis()
                        if (now - lastEmit > 100L || (total > 0L && got >= total)) {
                            lastEmit = now
                            withContext(Dispatchers.Main) {
                                onProgress(got, total)
                            }
                        }
                    }
                }
            }
            if (outFile.exists()) outFile.delete()
            tmpFile.renameTo(outFile)
            outFile
        } finally {
            conn.disconnect()
        }
    }

    fun installApk(ctx: Context, apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !ctx.packageManager.canRequestPackageInstalls()) {
            Toast.makeText(
                ctx,
                "Hãy bật cho phép cài ứng dụng từ XBrowser Turbo rồi quay lại cài đặt",
                Toast.LENGTH_LONG
            ).show()
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${ctx.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(intent)
            return false
        }

        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", apkFile)
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(installIntent)
        return true
    }
}
