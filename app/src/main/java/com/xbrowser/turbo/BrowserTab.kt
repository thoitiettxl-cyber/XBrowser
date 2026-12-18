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
    GOOGLE("Google", "Google", "https://www.google.com/search?q=")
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

enum class StreamQualityMode(
    val code: String,
    val label: String
) {
    MAX_HD("max", "Cao nhất"),
    MIN_FAST("min", "Thấp nhất (Siêu mượt)"),
    AUTO_OPT("auto", "Tự động tối ưu");

    fun next(): StreamQualityMode = when (this) {
        MAX_HD -> MIN_FAST
        MIN_FAST -> AUTO_OPT
        AUTO_OPT -> MAX_HD
    }
}

enum class VideoFitMode(
    val code: String,
    val label: String
) {
    CONTAIN("contain", "📐 Chuẩn"),
    COVER("cover", "📐 Tràn viền"),
    FILL("fill", "📐 Đầy khung");

    fun next(): VideoFitMode = when (this) {
        CONTAIN -> COVER
        COVER -> FILL
        FILL -> CONTAIN
    }
}

enum class DnsBoostProvider(
    val label: String,
    val endpoint: String
) {
    OFF("Mặc định mạng", ""),
    CLOUDFLARE("Cloudflare 1.1.1.1", "https://cloudflare-dns.com/dns-query"),
    ADGUARD("AdGuard DNS (Chặn quảng cáo)", "https://dns.adguard-dns.com/resolve"),
    GOOGLE("Google DoH 8.8.8.8", "https://dns.google/resolve"),
    QUAD9("Quad9 Bảo Mật", "https://dns.quad9.net:5053/dns-query");

    fun next(): DnsBoostProvider = when (this) {
        OFF -> CLOUDFLARE
        CLOUDFLARE -> ADGUARD
        ADGUARD -> GOOGLE
        GOOGLE -> QUAD9
        QUAD9 -> OFF
    }
}

enum class DownloadThreadProfile(
    val threads: Int,
    val label: String,
    val shortBadge: String
) {
    THREADS_32(32, "32 Luồng (Chuẩn Turbo)", "⚡ 32 Luồng"),
    THREADS_64(64, "64 Luồng (Siêu Tốc)", "🚀 64 Luồng"),
    THREADS_128(128, "128 Luồng (Cực Đại)", "🔥 128 Luồng");

    fun next(): DownloadThreadProfile = when (this) {
        THREADS_32 -> THREADS_64
        THREADS_64 -> THREADS_128
        THREADS_128 -> THREADS_32
    }
}

enum class AppThemePreset(
    val code: String,
    val label: String,
    val shortBadge: String
) {
    LIQUID_GLASS_DARK("liquid_dark", "Kính lỏng tối", "Kính tối"),
    LIQUID_GLASS_LIGHT("liquid_light", "Kính lỏng sáng", "Kính sáng"),
    AMOLED_CYBER("amoled", "Đen AMOLED", "AMOLED"),
    CRIMSON_PRO("crimson", "Đỏ cam neon", "Cam neon"),
    EMERALD_PRO("emerald", "Xanh ngọc lục bảo", "Ngọc lục"),
    OCEAN_GLASS("ocean", "Đại dương kính", "Đại dương"),
    DAYLIGHT_PRO("light", "Sáng tiêu chuẩn", "Sáng");

    companion object {
        fun fromCode(code: String?): AppThemePreset {
            return entries.firstOrNull { it.code == code } ?: LIQUID_GLASS_DARK
        }
    }
}

enum class SleepTimerOption(
    val minutes: Int,
    val label: String
) {
    OFF(0, "Tắt hẹn giờ"),
    MIN_15(15, "15 phút"),
    MIN_30(30, "30 phút"),
    MIN_60(60, "60 phút");

    fun next(): SleepTimerOption = when (this) {
        OFF -> MIN_15
        MIN_15 -> MIN_30
        MIN_30 -> MIN_60
        MIN_60 -> OFF
    }
}

enum class UserAgentProfile(
    val label: String,
    val shortBadge: String
) {
    ANDROID_MOBILE("Android Di động", "📱 Android"),
    DESKTOP_PC("Máy tính (Desktop PC)", "🖥 PC"),
    IOS_SAFARI("iPhone Safari (HLS Gốc)", "🍎 iOS");

    fun next(): UserAgentProfile = when (this) {
        ANDROID_MOBILE -> DESKTOP_PC
        DESKTOP_PC -> IOS_SAFARI
        IOS_SAFARI -> ANDROID_MOBILE
    }
}

enum class VideoColorPreset(
    val code: String,
    val label: String,
    val shortBadge: String
) {
    NATURAL("natural", "Màu Tự Nhiên", "🎨 Chuẩn"),
    VIVID_HDR("vivid", "Sống Động HDR", "🎨 Vivid"),
    WARM_CINEMA("warm", "Ấm Áp Điện Ảnh", "🎨 Ấm"),
    NIGHT_SOFT("night", "Dịu Mắt Ban Đêm", "🎨 Đêm"),
    TRUE_BW("bw", "Đen Trắng Cổ Điển", "🎨 ĐenTrắng");

    fun next(): VideoColorPreset = when (this) {
        NATURAL -> VIVID_HDR
        VIVID_HDR -> WARM_CINEMA
        WARM_CINEMA -> NIGHT_SOFT
        NIGHT_SOFT -> TRUE_BW
        TRUE_BW -> NATURAL
    }
}

data class HyperDownloadState(
    val active: Boolean = false,
    val fileName: String = "",
    val progressPercent: Int = 0,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val speedBytesPerSec: Long = 0L,
    val activeThreads: Int = 0,
    val targetLabel: String = "",
    val canCancel: Boolean = true
)

data class SpeedDialItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val accentHex: Long
)

data class PageLoadError(
    val title: String,
    val detail: String,
    val url: String,
    val code: Int = 0,
    val isSsl: Boolean = false,
    val blockedByFilter: Boolean = false
)

data class DetectedStream(
    val url: String,
    val type: String,
    val referer: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class TabGroupColor(
    val code: String,
    val label: String,
    val icon: String,
    val colorHex: Long
) {
    NONE("none", "Chung", "⚪", 0xFF64748B),
    WORK("work", "Công việc", "💼", 0xFF00E5FF),
    VIDEO("video", "Video", "🎬", 0xFFFF6D3A),
    NEWS("news", "Đọc báo", "📰", 0xFF00E676),
    SHOP("shop", "Mua sắm", "🛒", 0xFFFFD54F),
    PRIVATE("private", "Riêng tư", "💜", 0xFFA78BFA);

    fun next(): TabGroupColor = when (this) {
        NONE -> WORK
        WORK -> VIDEO
        VIDEO -> NEWS
        NEWS -> SHOP
        SHOP -> PRIVATE
        PRIVATE -> NONE
    }

    companion object {
        fun fromCode(code: String?): TabGroupColor =
            entries.firstOrNull { it.code == code } ?: NONE
    }
}

class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    initialUrl: String = "",
    val isIncognito: Boolean = false
) {
    var url by mutableStateOf(initialUrl)
    var title by mutableStateOf(if (isIncognito) "Tab Ẩn Danh Mới" else "Tab Mới")
    var groupColor by mutableStateOf(if (isIncognito) TabGroupColor.PRIVATE else TabGroupColor.NONE)
    var lastActiveMs by mutableStateOf(System.currentTimeMillis())
    var isFrozen by mutableStateOf(false)
    var isDesktopSite by mutableStateOf(false)
    var isLoading by mutableStateOf(false)
    var progress by mutableIntStateOf(0)
    var canGoBack by mutableStateOf(false)
    var canGoForward by mutableStateOf(false)
    var loadError by mutableStateOf<PageLoadError?>(null)
    var httpsVerified by mutableStateOf(false)

    var hasVideo by mutableStateOf(false)
    var isPlaying by mutableStateOf(false)
    var playbackSpeed by mutableFloatStateOf(1.0f)
    var isMuted by mutableStateOf(false)
    var videoPositionSec by mutableIntStateOf(0)
    var videoDurationSec by mutableIntStateOf(0)
    var sharpMode by mutableStateOf(VideoSharpMode.OFF)
    var videoZoomScale by mutableFloatStateOf(1.0f)
    var audioBoostPercent by mutableIntStateOf(100)
    var backgroundPlayEnabled by mutableStateOf(true)
    var directMp4Url by mutableStateOf("")
    var isXVideosPlayer by mutableStateOf(false)
    var qualityMode by mutableStateOf(StreamQualityMode.MAX_HD)
    var activeResolution by mutableStateOf("")
    var maxResolution by mutableStateOf("")
    var minResolution by mutableStateOf("")
    var highestStreamUrl by mutableStateOf("")
    var lowestStreamUrl by mutableStateOf("")
    var fitMode by mutableStateOf(VideoFitMode.CONTAIN)
    var colorPreset by mutableStateOf(VideoColorPreset.NATURAL)
    var isMirrored by mutableStateOf(false)
    var loopStartSec by mutableIntStateOf(-1)
    var loopEndSec by mutableIntStateOf(-1)
    val detectedStreams = mutableStateListOf<DetectedStream>()
    val detectedSubtitles = mutableStateListOf<DetectedSubtitleTrack>()

    var webView: WebView? = null
    var documentStartHandler: androidx.webkit.ScriptHandler? = null

    val isHomePage: Boolean
        get() = url.isBlank() || url == "about:blank"

    fun addDetectedStream(streamUrl: String, type: String, referer: String) {
        if (type == "MP4" && (directMp4Url.isBlank() || streamUrl.contains("high", ignoreCase = true))) {
            directMp4Url = streamUrl
        }
        if (detectedStreams.any { it.url == streamUrl }) return
        detectedStreams.add(0, DetectedStream(url = streamUrl, type = type, referer = referer))
        if (detectedStreams.size > 15) {
            detectedStreams.removeAt(detectedStreams.lastIndex)
        }
        hasVideo = true
    }

    fun addDetectedSubtitle(subUrl: String, label: String, referer: String) {
        if (detectedSubtitles.any { it.url == subUrl }) return
        detectedSubtitles.add(0, DetectedSubtitleTrack(url = subUrl, label = label, referer = referer))
        if (detectedSubtitles.size > 10) {
            detectedSubtitles.removeAt(detectedSubtitles.lastIndex)
        }
    }

    fun resetToHome() {
        url = ""
        title = if (isIncognito) "Tab Ẩn Danh Mới" else "Tab Mới"
        isLoading = false
        progress = 0
        canGoBack = false
        canGoForward = false
        loadError = null
        httpsVerified = false
        hasVideo = false
        isPlaying = false
        playbackSpeed = 1.0f
        isMuted = false
        videoPositionSec = 0
        videoDurationSec = 0
        videoZoomScale = 1.0f
        audioBoostPercent = 100
        directMp4Url = ""
        isXVideosPlayer = false
        qualityMode = StreamQualityMode.MAX_HD
        activeResolution = ""
        maxResolution = ""
        minResolution = ""
        highestStreamUrl = ""
        lowestStreamUrl = ""
        fitMode = VideoFitMode.CONTAIN
        colorPreset = VideoColorPreset.NATURAL
        isMirrored = false
        loopStartSec = -1
        loopEndSec = -1
        detectedStreams.clear()
        detectedSubtitles.clear()
    }
}

object BrowserDefaults {
    val defaultSpeedDials = listOf(
        SpeedDialItem(title = "Google", url = "https://www.google.com", accentHex = 0xFF4285F4),
        SpeedDialItem(title = "Google Video", url = "https://www.google.com/videohp", accentHex = 0xFF00E5FF),
        SpeedDialItem(title = "YouTube", url = "https://m.youtube.com", accentHex = 0xFFFF2E54),
        SpeedDialItem(title = "Chrome Web Store", url = "https://chromewebstore.google.com", accentHex = 0xFF00E676)
    )
}
