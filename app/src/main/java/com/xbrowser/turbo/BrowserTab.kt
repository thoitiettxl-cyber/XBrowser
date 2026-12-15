package com.xbrowser.turbo

import android.webkit.WebView
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.UUID

enum class SearchEngine(
    val label: String,
    val badge: String,
    val searchUrlPrefix: String
) {
    DUCKDUCKGO("DuckDuckGo Ẩn danh", "DDG", "https://duckduckgo.com/?q="),
    GOOGLE("Google", "GG", "https://www.google.com/search?q="),
    BING_VIDEO("Bing Video", "BING", "https://www.bing.com/videos/search?q=")
}

enum class VideoSharpMode(
    val level: Int,
    val label: String,
    val shortBadge: String
) {
    OFF(0, "Gốc", "Nét: Gốc"),
    HD_PLUS(1, "Siêu Nét HD+", "✨ HD+"),
    ULTRA_4K(2, "Siêu Nét 4K HDR", "✨ 4K HDR");

    fun next(): VideoSharpMode = when (this) {
        HD_PLUS -> ULTRA_4K
        ULTRA_4K -> OFF
        OFF -> HD_PLUS
    }
}

data class SpeedDialItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val accentHex: Long
)

data class DetectedStream(
    val url: String,
    val type: String,
    val referer: String,
    val timestamp: Long = System.currentTimeMillis()
)

class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    initialUrl: String = ""
) {
    var url by mutableStateOf(initialUrl)
    var title by mutableStateOf("Tab Ẩn Danh Mới")
    var isLoading by mutableStateOf(false)
    var progress by mutableIntStateOf(0)
    var canGoBack by mutableStateOf(false)
    var canGoForward by mutableStateOf(false)

    var hasVideo by mutableStateOf(false)
    var isPlaying by mutableStateOf(false)
    var playbackSpeed by mutableFloatStateOf(1.0f)
    var isMuted by mutableStateOf(false)
    var videoPositionSec by mutableIntStateOf(0)
    var videoDurationSec by mutableIntStateOf(0)
    var sharpMode by mutableStateOf(VideoSharpMode.HD_PLUS)
    var videoZoomScale by mutableFloatStateOf(1.0f)
    var audioBoostPercent by mutableIntStateOf(100)
    var backgroundPlayEnabled by mutableStateOf(true)
    val detectedStreams = mutableStateListOf<DetectedStream>()

    var webView: WebView? = null

    val isHomePage: Boolean
        get() = url.isBlank() || url == "about:blank"

    fun addDetectedStream(streamUrl: String, type: String, referer: String) {
        if (detectedStreams.any { it.url == streamUrl }) return
        detectedStreams.add(0, DetectedStream(url = streamUrl, type = type, referer = referer))
        if (detectedStreams.size > 15) {
            detectedStreams.removeAt(detectedStreams.lastIndex)
        }
        hasVideo = true
    }

    fun resetToHome() {
        url = ""
        title = "Tab Ẩn Danh Mới"
        isLoading = false
        progress = 0
        canGoBack = false
        canGoForward = false
        hasVideo = false
        isPlaying = false
        playbackSpeed = 1.0f
        isMuted = false
        videoPositionSec = 0
        videoDurationSec = 0
        videoZoomScale = 1.0f
        audioBoostPercent = 100
        detectedStreams.clear()
    }
}

object BrowserDefaults {
    val defaultSpeedDials = listOf(
        SpeedDialItem(title = "DuckDuckGo", url = "https://duckduckgo.com", accentHex = 0xFFFF6B35),
        SpeedDialItem(title = "Bing Videos", url = "https://www.bing.com/videos", accentHex = 0xFF00E5FF),
        SpeedDialItem(title = "Google", url = "https://www.google.com", accentHex = 0xFF4285F4),
        SpeedDialItem(title = "Test Video MP4", url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4", accentHex = 0xFFFF2E54)
    )
}
