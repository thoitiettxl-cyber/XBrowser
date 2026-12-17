package com.xbrowser.turbo

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

enum class SpeedTestPhase(val label: String) {
    IDLE("Sẵn sàng đo"),
    PING("Đang đo Ping & Jitter..."),
    DOWNLOAD("Đang đo tốc độ Tải xuống..."),
    UPLOAD("Đang đo tốc độ Tải lên..."),
    DONE("Hoàn tất đo tốc độ")
}

data class SpeedTestSnapshot(
    val phase: SpeedTestPhase = SpeedTestPhase.IDLE,
    val progress: Float = 0f,
    val liveMbps: Double = 0.0,
    val pingMs: Int = 0,
    val jitterMs: Int = 0,
    val downloadMbps: Double = 0.0,
    val uploadMbps: Double = 0.0,
    val serverLabel: String = "Cloudflare Edge",
    val error: String? = null,
    val timestampMs: Long = 0L
)

/**
 * Công cụ đo tốc độ mạng thực tế (Ping, Jitter, Tải xuống đa luồng, Tải lên).
 */
object NetworkSpeedTester {

    private const val PREFS_NAME = "xb_speedtest_prefs"
    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 15; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

    private val pingUrls = listOf(
        "https://speed.cloudflare.com/__down?bytes=0",
        "https://www.google.com/generate_204",
        "https://1.1.1.1/cdn-cgi/trace"
    )

    private val downloadUrls = listOf(
        "https://speed.cloudflare.com/__down?bytes=12000000",
        "https://speed.cloudflare.com/__down?bytes=6000000",
        "https://cdn.jsdelivr.net/npm/three@0.160.0/build/three.min.js"
    )

    private const val UPLOAD_URL = "https://speed.cloudflare.com/__up"

    fun loadLastResult(context: Context): SpeedTestSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ts = prefs.getLong("ts", 0L)
        if (ts <= 0L) return SpeedTestSnapshot()
        return SpeedTestSnapshot(
            phase = SpeedTestPhase.DONE,
            progress = 1f,
            liveMbps = prefs.getFloat("dl", 0f).toDouble(),
            pingMs = prefs.getInt("ping", 0),
            jitterMs = prefs.getInt("jitter", 0),
            downloadMbps = prefs.getFloat("dl", 0f).toDouble(),
            uploadMbps = prefs.getFloat("ul", 0f).toDouble(),
            serverLabel = prefs.getString("server", "Cloudflare Edge") ?: "Cloudflare Edge",
            timestampMs = ts
        )
    }

    private fun saveLastResult(context: Context, snapshot: SpeedTestSnapshot) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putInt("ping", snapshot.pingMs)
            .putInt("jitter", snapshot.jitterMs)
            .putFloat("dl", snapshot.downloadMbps.toFloat())
            .putFloat("ul", snapshot.uploadMbps.toFloat())
            .putString("server", snapshot.serverLabel)
            .putLong("ts", snapshot.timestampMs)
            .apply()
    }

    fun qualityRating(downloadMbps: Double, pingMs: Int): String = when {
        downloadMbps >= 80.0 && pingMs in 1..60 -> "🚀 Siêu tốc 4K HDR / Tải 128 luồng cực nhanh"
        downloadMbps >= 35.0 -> "🎬 Rất mạnh — Xem 4K & phát trực tuyến mượt mà"
        downloadMbps >= 15.0 -> "✅ Tốt — Xem Full HD 1080p ổn định"
        downloadMbps >= 5.0 -> "⚡ Khá — Xem 720p & lướt web mượt"
        downloadMbps > 0.0 -> "🐢 Mạng yếu — Nên giảm độ phân giải video"
        else -> "Sẵn sàng kiểm tra đường truyền"
    }

    fun formatMbps(value: Double): String = String.format(Locale.US, "%.1f", value)

    suspend fun runFullTest(
        context: Context,
        onUpdate: (SpeedTestSnapshot) -> Unit
    ): SpeedTestSnapshot = withContext(Dispatchers.IO) {
        var state = SpeedTestSnapshot(
            phase = SpeedTestPhase.PING,
            progress = 0.05f,
            serverLabel = "Cloudflare Edge"
        )
        onUpdate(state)

        // 1. Ping & Jitter (1 warm-up + 5 probes)
        val (pingMs, jitterMs, usedServer) = measurePingAndJitter { step ->
            state = state.copy(progress = 0.05f + step * 0.15f)
            onUpdate(state)
        }
        if (pingMs <= 0) {
            val failed = state.copy(
                phase = SpeedTestPhase.IDLE,
                progress = 0f,
                error = "Không thể kết nối máy chủ đo tốc độ. Hãy kiểm tra Wi-Fi / 4G."
            )
            onUpdate(failed)
            return@withContext failed
        }

        state = state.copy(
            phase = SpeedTestPhase.DOWNLOAD,
            progress = 0.22f,
            pingMs = pingMs,
            jitterMs = jitterMs,
            serverLabel = usedServer
        )
        onUpdate(state)

        // 2. Multi-stream Download (4 parallel streams, ~5.5s window)
        val dlMbps = measureDownloadMbps { frac, currentMbps ->
            state = state.copy(
                phase = SpeedTestPhase.DOWNLOAD,
                progress = 0.22f + frac * 0.43f,
                liveMbps = currentMbps,
                downloadMbps = currentMbps
            )
            onUpdate(state)
        }

        state = state.copy(
            phase = SpeedTestPhase.UPLOAD,
            progress = 0.67f,
            downloadMbps = dlMbps,
            liveMbps = 0.0
        )
        onUpdate(state)

        // 3. Multi-stream Upload (2 parallel streams, ~4.0s window)
        val ulMbps = measureUploadMbps { frac, currentMbps ->
            state = state.copy(
                phase = SpeedTestPhase.UPLOAD,
                progress = 0.67f + frac * 0.31f,
                liveMbps = currentMbps,
                uploadMbps = currentMbps
            )
            onUpdate(state)
        }

        val finalState = state.copy(
            phase = SpeedTestPhase.DONE,
            progress = 1f,
            liveMbps = dlMbps,
            downloadMbps = dlMbps,
            uploadMbps = ulMbps,
            timestampMs = System.currentTimeMillis(),
            error = null
        )
        saveLastResult(context, finalState)
        onUpdate(finalState)
        finalState
    }

    private suspend fun measurePingAndJitter(
        onStep: (Float) -> Unit
    ): Triple<Int, Int, String> {
        var activeUrl = pingUrls.first()
        var label = "Cloudflare Edge"

        // Find fastest reachable probe endpoint
        for (candidate in pingUrls) {
            if (!currentCoroutineContext().isActive) throw CancellationException()
            val probe = singlePingMs(candidate)
            if (probe > 0) {
                activeUrl = candidate
                label = if (candidate.contains("google")) "Google Edge" else "Cloudflare Edge"
                break
            }
        }

        val samples = mutableListOf<Long>()
        val rounds = 5
        for (i in 0 until rounds) {
            if (!currentCoroutineContext().isActive) throw CancellationException()
            val ms = singlePingMs(activeUrl)
            if (ms > 0) samples.add(ms)
            onStep((i + 1).toFloat() / rounds)
        }
        if (samples.isEmpty()) return Triple(0, 0, label)

        val sorted = samples.sorted()
        val medianPing = sorted[sorted.size / 2].toInt()
        val jitter = if (samples.size >= 2) {
            var diffSum = 0L
            for (i in 1 until samples.size) {
                diffSum += abs(samples[i] - samples[i - 1])
            }
            (diffSum.toDouble() / (samples.size - 1)).roundToInt()
        } else 0

        return Triple(max(1, medianPing), max(0, jitter), label)
    }

    private fun singlePingMs(rawUrl: String): Long {
        var conn: HttpURLConnection? = null
        return try {
            val t0 = System.nanoTime()
            val sep = if (rawUrl.contains("?")) "&" else "?"
            conn = (URL("${rawUrl}${sep}cb=${System.nanoTime()}").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4_000
                readTimeout = 4_000
                useCaches = false
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Cache-Control", "no-store")
            }
            val code = conn.responseCode
            runCatching { conn.inputStream?.close() }
            if (code in 200..399) {
                max(1L, (System.nanoTime() - t0) / 1_000_000L)
            } else -1L
        } catch (_: Exception) {
            -1L
        } finally {
            conn?.disconnect()
        }
    }

    private suspend fun measureDownloadMbps(
        onProgress: (Float, Double) -> Unit
    ): Double = coroutineScope {
        val durationMs = 5_000L
        val startMs = System.currentTimeMillis()
        val totalBytes = java.util.concurrent.atomic.AtomicLong(0L)
        val lastReportMs = java.util.concurrent.atomic.AtomicLong(startMs)

        val workers = (0 until 4).map { idx ->
            async(Dispatchers.IO) {
                val buf = ByteArray(64 * 1024)
                var urlIdx = 0
                while (isActive && (System.currentTimeMillis() - startMs) < durationMs) {
                    val baseUrl = downloadUrls[urlIdx % downloadUrls.size]
                    val sep = if (baseUrl.contains("?")) "&" else "?"
                    var conn: HttpURLConnection? = null
                    try {
                        conn = (URL("${baseUrl}${sep}s=${idx}_${System.nanoTime()}").openConnection() as HttpURLConnection).apply {
                            requestMethod = "GET"
                            connectTimeout = 5_000
                            readTimeout = 6_000
                            useCaches = false
                            setRequestProperty("User-Agent", USER_AGENT)
                            setRequestProperty("Cache-Control", "no-store")
                        }
                        if (conn.responseCode !in 200..299) {
                            urlIdx++
                            continue
                        }
                        conn.inputStream.use { input ->
                            while (isActive && (System.currentTimeMillis() - startMs) < durationMs) {
                                val read = input.read(buf)
                                if (read <= 0) break
                                val got = totalBytes.addAndGet(read.toLong())
                                val now = System.currentTimeMillis()
                                val prev = lastReportMs.get()
                                if (now - prev >= 140L && lastReportMs.compareAndSet(prev, now)) {
                                    val elapsedSec = max(0.15, (now - startMs) / 1000.0)
                                    val mbps = (got * 8.0) / (elapsedSec * 1_000_000.0)
                                    val frac = ((now - startMs).toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                                    onProgress(frac, mbps)
                                }
                            }
                        }
                    } catch (_: Exception) {
                        urlIdx++
                        if (urlIdx >= downloadUrls.size * 2) break
                    } finally {
                        conn?.disconnect()
                    }
                }
            }
        }
        workers.awaitAll()
        val elapsedSec = max(0.2, (System.currentTimeMillis() - startMs) / 1000.0)
        val finalMbps = (totalBytes.get() * 8.0) / (elapsedSec * 1_000_000.0)
        onProgress(1f, finalMbps)
        finalMbps
    }

    private suspend fun measureUploadMbps(
        onProgress: (Float, Double) -> Unit
    ): Double = coroutineScope {
        val durationMs = 4_000L
        val startMs = System.currentTimeMillis()
        val totalBytes = java.util.concurrent.atomic.AtomicLong(0L)
        val lastReportMs = java.util.concurrent.atomic.AtomicLong(startMs)
        val chunk = ByteArray(32 * 1024) { ((it * 31) and 0xFF).toByte() }
        val payloadSize = 1_024 * 1_024 // 1 MB per POST

        val workers = (0 until 2).map { idx ->
            async(Dispatchers.IO) {
                var failCount = 0
                while (isActive && (System.currentTimeMillis() - startMs) < durationMs && failCount < 2) {
                    var conn: HttpURLConnection? = null
                    try {
                        conn = (URL("$UPLOAD_URL?u=${idx}_${System.nanoTime()}").openConnection() as HttpURLConnection).apply {
                            requestMethod = "POST"
                            doOutput = true
                            connectTimeout = 5_000
                            readTimeout = 6_000
                            useCaches = false
                            setFixedLengthStreamingMode(payloadSize)
                            setRequestProperty("User-Agent", USER_AGENT)
                            setRequestProperty("Content-Type", "application/octet-stream")
                        }
                        conn.outputStream.use { out ->
                            var sent = 0
                            while (sent < payloadSize && isActive && (System.currentTimeMillis() - startMs) < durationMs) {
                                val toWrite = minOf(chunk.size, payloadSize - sent)
                                out.write(chunk, 0, toWrite)
                                sent += toWrite
                                val got = totalBytes.addAndGet(toWrite.toLong())
                                val now = System.currentTimeMillis()
                                val prev = lastReportMs.get()
                                if (now - prev >= 140L && lastReportMs.compareAndSet(prev, now)) {
                                    val elapsedSec = max(0.15, (now - startMs) / 1000.0)
                                    val mbps = (got * 8.0) / (elapsedSec * 1_000_000.0)
                                    val frac = ((now - startMs).toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                                    onProgress(frac, mbps)
                                }
                            }
                            out.flush()
                        }
                        runCatching { conn.responseCode }
                    } catch (_: Exception) {
                        failCount++
                    } finally {
                        conn?.disconnect()
                    }
                }
            }
        }
        workers.awaitAll()
        val elapsedSec = max(0.2, (System.currentTimeMillis() - startMs) / 1000.0)
        val finalMbps = (totalBytes.get() * 8.0) / (elapsedSec * 1_000_000.0)
        onProgress(1f, finalMbps)
        finalMbps
    }
}
