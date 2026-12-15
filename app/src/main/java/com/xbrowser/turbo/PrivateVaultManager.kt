package com.xbrowser.turbo

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class VaultMediaItem(
    val file: File,
    val name: String,
    val isVideo: Boolean,
    val sizeBytes: Long,
    val modifiedMs: Long
)

object PrivateVaultManager {

    private fun vaultDir(context: Context): File {
        val dir = File(context.filesDir, "private_vault")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val nomedia = File(dir, ".nomedia")
        if (!nomedia.exists()) {
            runCatching { nomedia.createNewFile() }
        }
        return dir
    }

    fun listItems(context: Context): List<VaultMediaItem> {
        val dir = vaultDir(context)
        return dir.listFiles()
            ?.filter { file ->
                file.isFile && !file.name.startsWith(".") && !file.name.endsWith(".part")
            }
            ?.sortedByDescending { it.lastModified() }
            ?.map { file ->
                val lower = file.name.lowercase()
                VaultMediaItem(
                    file = file,
                    name = file.name,
                    isVideo = lower.endsWith(".mp4") || lower.endsWith(".webm") || lower.endsWith(".mkv"),
                    sizeBytes = file.length(),
                    modifiedMs = file.lastModified()
                )
            }
            .orEmpty()
    }

    fun saveSnapshotToVault(context: Context, pngBytes: ByteArray): File {
        val dir = vaultDir(context)
        val outFile = File(dir, "Snap_${System.currentTimeMillis()}.png")
        FileOutputStream(outFile).use { it.write(pngBytes) }
        return outFile
    }

    suspend fun downloadMp4ToVault(
        context: Context,
        mp4Url: String,
        titleHint: String,
        referer: String,
        userAgent: String,
        cookie: String?,
        onProgress: (Long, Long) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val dir = vaultDir(context)
        val cleanTitle = titleHint
            .ifBlank { "Video" }
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .take(36)
            .trim('_')
            .ifBlank { "Video" }
        val fileName = "${cleanTitle}_${System.currentTimeMillis() % 100000}.mp4"
        val outFile = File(dir, fileName)
        val tmpFile = File(dir, "$fileName.part")
        if (tmpFile.exists()) tmpFile.delete()

        var currentUrl = mp4Url
        var activeConn: HttpURLConnection? = null
        repeat(6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 60_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", userAgent)
                if (referer.isNotBlank()) setRequestProperty("Referer", referer)
                if (!cookie.isNullOrBlank()) setRequestProperty("Cookie", cookie)
            }
            val code = conn.responseCode
            if (code in 301..308) {
                val loc = conn.getHeaderField("Location") ?: error("Thiếu chuyển hướng")
                conn.disconnect()
                currentUrl = URL(URL(currentUrl), loc).toString()
            } else {
                activeConn = conn
                return@repeat
            }
        }

        val conn = activeConn ?: error("Quá nhiều chuyển hướng")
        try {
            if (conn.responseCode !in 200..299) {
                error("HTTP ${conn.responseCode}")
            }
            val total = conn.contentLengthLong
            conn.inputStream.use { inp ->
                FileOutputStream(tmpFile).use { fos ->
                    val buf = ByteArray(16 * 1024)
                    var got = 0L
                    var lastEmit = 0L
                    while (true) {
                        val n = inp.read(buf)
                        if (n <= 0) break
                        fos.write(buf, 0, n)
                        got += n
                        val now = System.currentTimeMillis()
                        if (now - lastEmit > 150L || (total > 0L && got >= total)) {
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

    fun exportToDownloads(context: Context, item: VaultMediaItem): Boolean {
        return runCatching {
            val mime = if (item.isVideo) "video/mp4" else "image/png"
            val collection = if (item.isVideo) {
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, item.name)
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val rel = if (item.isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "$rel/XBrowserTurbo")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(collection, values) ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                item.file.inputStream().use { inp -> inp.copyTo(out) }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        }.getOrDefault(false)
    }

    fun deleteItem(item: VaultMediaItem): Boolean {
        return runCatching { item.file.delete() }.getOrDefault(false)
    }

    fun wipeVault(context: Context) {
        runCatching {
            val dir = vaultDir(context)
            dir.listFiles()?.forEach { file ->
                if (file.name != ".nomedia") file.deleteRecursively()
            }
        }
    }
}
