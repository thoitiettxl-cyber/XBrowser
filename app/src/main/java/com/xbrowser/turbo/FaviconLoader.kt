package com.xbrowser.turbo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/**
 * Loads and caches real site favicons on disk. Falls back to a deterministic
 * domain-coloured initial in the UI when no favicon can be fetched.
 */
object FaviconLoader {
    private val memory = ConcurrentHashMap<String, Bitmap?>()
    private val failed = ConcurrentHashMap.newKeySet<String>()
    private val fallbackPalette = listOf(
        Color(0xFF5B8CFF),
        Color(0xFF45D6A0),
        Color(0xFFA18CFF),
        Color(0xFFFF9F6A),
        Color(0xFFFFC857),
        Color(0xFF62B6FF),
        Color(0xFFF472B6)
    )

    fun hostOf(url: String): String {
        return runCatching {
            val parsed = Uri.parse(url)
            parsed.host?.removePrefix("www.")?.lowercase().orEmpty()
        }.getOrDefault("").ifBlank {
            url.removePrefix("https://").removePrefix("http://")
                .substringBefore('/').removePrefix("www.").lowercase()
        }
    }

    fun fallbackColor(domain: String): Color {
        val h = domain.hashCode()
        val index = (h and 0x7fffffff) % fallbackPalette.size
        return fallbackPalette[index]
    }

    fun cached(context: Context, domain: String): Bitmap? {
        if (domain.isBlank()) return null
        if (memory.containsKey(domain)) return memory[domain]
        val file = cacheFile(context, domain)
        if (!file.isFile) return null
        val bmp = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
        memory[domain] = bmp
        return bmp
    }

    suspend fun load(context: Context, urlOrDomain: String): Bitmap? {
        val domain = if (urlOrDomain.contains("://")) hostOf(urlOrDomain) else urlOrDomain.removePrefix("www.").lowercase()
        if (domain.isBlank()) return null
        cached(context, domain)?.let { return it }
        if (failed.contains(domain)) return null
        return withContext(Dispatchers.IO) {
            val candidates = listOf(
                "https://$domain/favicon.ico",
                "https://www.google.com/s2/favicons?domain=$domain&sz=64"
            )
            var bitmap: Bitmap? = null
            for (candidate in candidates) {
                bitmap = fetchBitmap(candidate)
                if (bitmap != null) break
            }
            if (bitmap != null) {
                runCatching {
                    val file = cacheFile(context, domain)
                    file.outputStream().use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
                }
                memory[domain] = bitmap
            } else {
                failed.add(domain)
                memory[domain] = null
            }
            bitmap
        }
    }

    private fun cacheFile(context: Context, domain: String): File {
        val dir = File(context.filesDir, "favicons").apply { mkdirs() }
        val digest = MessageDigest.getInstance("SHA-256").digest(domain.toByteArray())
        val name = digest.joinToString("") { "%02x".format(it) }.take(24) + ".png"
        return File(dir, name)
    }

    private fun fetchBitmap(urlStr: String): Bitmap? {
        var conn: HttpURLConnection? = null
        return runCatching {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 3500
                readTimeout = 3500
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/131 Mobile Safari/537.36")
                setRequestProperty("Accept", "image/*,*/*;q=0.8")
            }
            val response = conn!!.responseCode
            if (response !in 200..299) return@runCatching null
            val bytes = conn!!.inputStream.use { it.readBytes() }
            if (bytes.isEmpty() || bytes.size > 512 * 1024) return@runCatching null
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.let { bmp ->
                if (bmp.width <= 0 || bmp.height <= 0) null else bmp
            }
        }.getOrNull().also { runCatching { conn?.disconnect() } }
    }
}
