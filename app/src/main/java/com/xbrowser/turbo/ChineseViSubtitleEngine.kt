package com.xbrowser.turbo

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * XBrowser Turbo v7.1 — Chinese-Vietnamese (Trung - Việt) Bilingual Subtitle Pro Engine
 * Supports:
 * - Accurate CJK Simplified/Traditional auto-detection (zh-CN / zh-TW) + tone-marked Pinyin (dt=rm)
 * - 2,000-cue thread-safe LRU translation cache (0ms rewind/seek)
 * - Multi-platform DOM + TextTrack + Fullscreen capture (YouTube, Bilibili, iQIYI, WeTV, Video.js, JWPlayer, HTML5)
 * - External .srt / .vtt / .ass file parser & timing offset sync for BOTH WebView & Media3 ExoPlayer
 * - 100% CSP TrustedHTML compliant (ZERO innerHTML / outerHTML / document.write)
 */

enum class SubtitleDisplayMode(
    val code: String,
    val label: String,
    val shortLabel: String
) {
    ZH_VI_PINYIN("zh_vi_py", "🇨🇳 Trung + Pinyin + Việt", "Trung·PY·Việt"),
    ZH_VI("zh_vi", "🇨🇳 Trung – Việt", "Trung–Việt"),
    VI_ONLY("vi_only", "🇻🇳 Chỉ Tiếng Việt", "Chỉ Việt");

    fun next(): SubtitleDisplayMode = when (this) {
        ZH_VI_PINYIN -> ZH_VI
        ZH_VI -> VI_ONLY
        VI_ONLY -> ZH_VI_PINYIN
    }

    companion object {
        fun fromCode(code: String?): SubtitleDisplayMode {
            return entries.firstOrNull { it.code == code } ?: ZH_VI_PINYIN
        }
    }
}

data class SubtitleCue(
    val startMs: Long,
    val endMs: Long,
    val originalText: String
)

data class TranslatedSubtitleLine(
    val original: String,
    val vietnamese: String,
    val pinyin: String = "",
    val isChinese: Boolean = false
)

data class DetectedSubtitleTrack(
    val url: String,
    val label: String,
    val referer: String
)

object ChineseViTranslator {
    private const val MAX_CACHE_ENTRIES = 2000

    private val cacheLock = Any()
    private val translationCache = object : LinkedHashMap<String, TranslatedSubtitleLine>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, TranslatedSubtitleLine>?): Boolean {
            return size > MAX_CACHE_ENTRIES
        }
    }

    private val traditionalHintChars = setOf(
        '這', '們', '為', '個', '國', '說', '時', '來', '學', '體',
        '機', '會', '愛', '電', '車', '書', '門', '開', '關', '見',
        '對', '還', '讓', '從', '點', '經', '頭', '發', '現', '後'
    )

    private val vietnameseDiacriticsRegex = Regex(
        "[àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ]"
    )

    fun containsChinese(text: String): Boolean {
        for (ch in text) {
            val code = ch.code
            if (code in 0x4E00..0x9FFF || code in 0x3400..0x4DBF || code in 0xF900..0xFAFF) {
                return true
            }
        }
        return false
    }

    fun detectSourceLang(text: String): String {
        if (!containsChinese(text)) return "auto"
        var tradHits = 0
        for (ch in text) {
            if (ch in traditionalHintChars) tradHits++
        }
        return if (tradHits >= 2) "zh-TW" else "zh-CN"
    }

    fun isLikelyAlreadyVietnamese(text: String): Boolean {
        if (containsChinese(text)) return false
        return vietnameseDiacriticsRegex.containsMatchIn(text)
    }

    fun parseGoogleTranslateJson(
        body: String,
        original: String,
        isChinese: Boolean
    ): TranslatedSubtitleLine {
        val outer = JSONArray(body)
        val segments = outer.optJSONArray(0)
            ?: return TranslatedSubtitleLine(original = original, vietnamese = original, pinyin = "", isChinese = isChinese)

        val viSb = StringBuilder()
        val pySb = StringBuilder()
        for (i in 0 until segments.length()) {
            val seg = segments.optJSONArray(i) ?: continue
            val translatedPart = seg.optString(0, "")
            if (translatedPart.isNotBlank() && translatedPart != "null") {
                viSb.append(translatedPart)
            }
            // Google Translate returns source transliteration (Pinyin for zh-CN/zh-TW) in seg[3] when dt=rm is requested
            val translitPart = seg.optString(3, "")
            if (translitPart.isNotBlank() && translitPart != "null") {
                if (pySb.isNotEmpty()) pySb.append(' ')
                pySb.append(translitPart.trim())
            }
        }
        val vi = viSb.toString().trim().ifBlank { original }
        val pinyin = if (isChinese) pySb.toString().trim() else ""
        return TranslatedSubtitleLine(
            original = original,
            vietnamese = vi,
            pinyin = pinyin,
            isChinese = isChinese
        )
    }

    fun getCached(rawText: String): TranslatedSubtitleLine? {
        val key = rawText.trim()
        if (key.isBlank()) return null
        synchronized(cacheLock) {
            return translationCache[key]
        }
    }

    fun cacheSize(): Int = synchronized(cacheLock) { translationCache.size }

    fun clearCache() = synchronized(cacheLock) { translationCache.clear() }

    suspend fun translateCue(rawText: String, includePinyin: Boolean = true): TranslatedSubtitleLine = withContext(Dispatchers.IO) {
        val input = rawText.replace(Regex("\\s+"), " ").trim().take(900)
        if (input.isBlank()) {
            return@withContext TranslatedSubtitleLine("", "", "", false)
        }
        val isZh = containsChinese(input)
        if (!isZh && isLikelyAlreadyVietnamese(input)) {
            return@withContext TranslatedSubtitleLine(input, input, "", false)
        }

        val cacheKey = if (isZh && includePinyin) "py::$input" else "vi::$input"
        synchronized(cacheLock) {
            translationCache[cacheKey]?.let { return@withContext it }
        }

        val sl = detectSourceLang(input)
        val encoded = URLEncoder.encode(input, "UTF-8")
        val rmParam = if (isZh && includePinyin) "&dt=rm" else ""
        val endpoint = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=$sl&tl=vi&dt=t$rmParam&q=$encoded"
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5_000
                readTimeout = 7_000
                setRequestProperty(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/134.0.0.0 Mobile Safari/537.36"
                )
            }
            if (conn.responseCode !in 200..299) {
                return@withContext TranslatedSubtitleLine(input, "", "", isZh)
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val parsed = parseGoogleTranslateJson(body, input, isZh)
            if (parsed.vietnamese.isNotBlank()) {
                synchronized(cacheLock) {
                    translationCache[cacheKey] = parsed
                }
            }
            parsed
        } catch (_: Exception) {
            TranslatedSubtitleLine(input, "", "", isZh)
        } finally {
            conn?.disconnect()
        }
    }
}

object SubtitleFileParser {
    private val timeRangeRegex = Regex(
        "(\\d{1,2}:)?(\\d{2}):(\\d{2})[.,](\\d{1,3})\\s*-->\\s*(\\d{1,2}:)?(\\d{2}):(\\d{2})[.,](\\d{1,3})"
    )
    private val assTimeRegex = Regex("(\\d+):(\\d{2}):(\\d{2})\\.(\\d{2})")
    private val htmlTagRegex = Regex("<[^>]+>")
    private val assTagRegex = Regex("\\{[^}]*\\}")

    fun isSubtitleUrl(url: String): Boolean {
        val lower = url.lowercase()
        val pathOnly = lower.substringBefore('?').substringBefore('#')
        if (pathOnly.endsWith(".vtt") || pathOnly.endsWith(".srt") || pathOnly.endsWith(".ass") || pathOnly.endsWith(".ssa")) {
            return true
        }
        if (lower.contains("timedtext") && (lower.contains("lang=") || lower.contains("v="))) {
            return true
        }
        return false
    }

    fun inferTrackLabel(url: String): String {
        val lower = url.lowercase()
        val langTag = when {
            lower.contains("zh-tw") || lower.contains("zh-hant") || lower.contains("cht") -> "🇨🇳 Phồn thể"
            lower.contains("zh-cn") || lower.contains("zh-hans") || lower.contains("chs") || lower.contains("lang=zh") -> "🇨🇳 Giản thể"
            lower.contains("vi") -> "🇻🇳 Tiếng Việt"
            lower.contains("en") -> "🇺🇸 Tiếng Anh"
            else -> "🌐 Phụ đề"
        }
        val ext = when {
            lower.contains(".srt") -> "SRT"
            lower.contains(".ass") || lower.contains(".ssa") -> "ASS"
            else -> "VTT"
        }
        return "$langTag ($ext)"
    }

    private fun parseTimestampMs(hPart: String?, mStr: String, sStr: String, msStr: String): Long {
        val h = hPart?.trimEnd(':')?.toLongOrNull() ?: 0L
        val m = mStr.toLongOrNull() ?: 0L
        val s = sStr.toLongOrNull() ?: 0L
        val ms = when (msStr.length) {
            1 -> (msStr.toLongOrNull() ?: 0L) * 100L
            2 -> (msStr.toLongOrNull() ?: 0L) * 10L
            else -> msStr.take(3).toLongOrNull() ?: 0L
        }
        return ((h * 3600L) + (m * 60L) + s) * 1000L + ms
    }

    private fun parseAssTimestampMs(raw: String): Long? {
        val m = assTimeRegex.matchEntire(raw.trim()) ?: return null
        val h = m.groupValues[1].toLongOrNull() ?: return null
        val min = m.groupValues[2].toLongOrNull() ?: return null
        val sec = m.groupValues[3].toLongOrNull() ?: return null
        val cs = m.groupValues[4].toLongOrNull() ?: return null
        return ((h * 3600L) + (min * 60L) + sec) * 1000L + (cs * 10L)
    }

    fun parse(rawContent: String): List<SubtitleCue> {
        val content = rawContent.removePrefix("\uFEFF").replace("\r\n", "\n").replace('\r', '\n')
        if (content.isBlank()) return emptyList()

        // Detect ASS / SSA format
        if (content.contains("[Events]", ignoreCase = true) || content.contains("Dialogue:", ignoreCase = true)) {
            val cues = mutableListOf<SubtitleCue>()
            content.lineSequence().forEach { line ->
                if (!line.startsWith("Dialogue:", ignoreCase = true)) return@forEach
                val body = line.substringAfter(':')
                val parts = body.split(',', limit = 10)
                if (parts.size >= 10) {
                    val startMs = parseAssTimestampMs(parts[1]) ?: return@forEach
                    val endMs = parseAssTimestampMs(parts[2]) ?: return@forEach
                    val clean = parts[9]
                        .replace("\\N", " ")
                        .replace("\\n", " ")
                        .replace(assTagRegex, "")
                        .replace(htmlTagRegex, "")
                        .replace(Regex("\\s+"), " ")
                        .trim()
                    if (clean.isNotBlank() && endMs > startMs) {
                        cues.add(SubtitleCue(startMs, endMs, clean))
                    }
                }
            }
            return cues.sortedBy { it.startMs }
        }

        // Standard SRT & WebVTT parser
        val lines = content.split('\n')
        val cues = mutableListOf<SubtitleCue>()
        var i = 0
        while (i < lines.size) {
            val match = timeRangeRegex.find(lines[i])
            if (match != null) {
                val startMs = parseTimestampMs(
                    match.groupValues[1].ifBlank { null },
                    match.groupValues[2],
                    match.groupValues[3],
                    match.groupValues[4]
                )
                val endMs = parseTimestampMs(
                    match.groupValues[5].ifBlank { null },
                    match.groupValues[6],
                    match.groupValues[7],
                    match.groupValues[8]
                )
                i++
                val textLines = mutableListOf<String>()
                while (i < lines.size && lines[i].isNotBlank()) {
                    val cleaned = lines[i]
                        .replace(htmlTagRegex, "")
                        .replace(assTagRegex, "")
                        .trim()
                    if (cleaned.isNotBlank()) textLines.add(cleaned)
                    i++
                }
                val combined = textLines.joinToString(" ").replace(Regex("\\s+"), " ").trim()
                if (combined.isNotBlank() && endMs > startMs) {
                    cues.add(SubtitleCue(startMs, endMs, combined))
                }
            } else {
                i++
            }
        }
        return cues.sortedBy { it.startMs }
    }

    fun findActiveCue(cues: List<SubtitleCue>, positionMs: Long, offsetMs: Long = 0L): SubtitleCue? {
        if (cues.isEmpty()) return null
        val target = positionMs - offsetMs
        var lo = 0
        var hi = cues.lastIndex
        var candidate = -1
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            if (cues[mid].startMs <= target) {
                candidate = mid
                lo = mid + 1
            } else {
                hi = mid - 1
            }
        }
        if (candidate < 0) return null
        val cue = cues[candidate]
        return if (target in cue.startMs..cue.endMs) cue else null
    }

    suspend fun readFromUri(context: Context, uri: Uri): List<SubtitleCue> = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            parse(text)
        }.getOrDefault(emptyList())
    }

    suspend fun downloadAndParse(
        url: String,
        referer: String,
        cookie: String,
        userAgent: String
    ): List<SubtitleCue> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 10_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", userAgent)
                if (referer.isNotBlank()) setRequestProperty("Referer", referer)
                if (cookie.isNotBlank()) setRequestProperty("Cookie", cookie)
            }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return@withContext emptyList()
            }
            val raw = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            conn.disconnect()
            parse(raw)
        }.getOrDefault(emptyList())
    }

    fun toWebViewJson(cues: List<SubtitleCue>): String {
        val arr = JSONArray()
        cues.take(4000).forEach { c ->
            arr.put(JSONObject().apply {
                put("s", c.startMs)
                put("e", c.endMs)
                put("t", c.originalText)
            })
        }
        return arr.toString()
    }
}

object ChineseViWebScript {

    /**
     * 100% CSP TrustedHTML-safe Chinese-Vietnamese Bilingual Subtitle JS:
     * - Captures YouTube, Bilibili, iQIYI, WeTV, Video.js, JWPlayer, Plyr, ArtPlayer, HTML5 TextTracks (incl. hidden Chinese tracks & iframes)
     * - Syncs optional external .srt/.vtt/.ass cues directly with video.currentTime + offsetMs
     * - Survives HTML5 Fullscreen by re-parenting inside document.fullscreenElement
     * - Renders 3 crisp modes: Trung + Pinyin + Việt, Trung – Việt, or Chỉ Tiếng Việt
     */
    fun buildInjectScript(
        enabled: Boolean,
        mode: SubtitleDisplayMode,
        fontSizePx: Int,
        offsetMs: Long,
        externalCuesJson: String? = null
    ): String {
        val flag = if (enabled) "true" else "false"
        val safeFont = fontSizePx.coerceIn(13, 24)
        val extAssign = if (externalCuesJson != null) {
            "window.__xbExtSubCues = $externalCuesJson;"
        } else {
            ""
        }
        return """
            (function() {
                try {
                    window.__xbBilingualSubOn = $flag;
                    window.__xbSubMode = '${mode.code}';
                    window.__xbSubFontPx = $safeFont;
                    window.__xbSubOffsetMs = $offsetMs;
                    $extAssign

                    function getOverlayHost() {
                        return document.fullscreenElement || document.webkitFullscreenElement || document.body || document.documentElement;
                    }

                    function ensureBox() {
                        var host = getOverlayHost();
                        if (!host) return null;
                        var box = document.getElementById('__xb_sub_overlay');
                        if (!box) {
                            box = document.createElement('div');
                            box.id = '__xb_sub_overlay';
                            box.style.cssText = 'position:fixed;left:50%;bottom:74px;transform:translateX(-50%);z-index:2147483646;max-width:94vw;pointer-events:none;background:rgba(6,9,18,0.82);border:1px solid rgba(56,189,248,0.32);border-radius:14px;padding:7px 14px;text-align:center;font-family:-apple-system,BlinkMacSystemFont,sans-serif;box-shadow:0 6px 22px rgba(0,0,0,0.48);transition:opacity 0.14s ease;';
                            host.appendChild(box);
                        } else if (box.parentNode !== host) {
                            host.appendChild(box);
                        }
                        return box;
                    }

                    if (!$flag) {
                        var oldBox = document.getElementById('__xb_sub_overlay');
                        if (oldBox) oldBox.remove();
                        return;
                    }

                    window.__xbSetSubtitleZhVi = function(origText, viText, pinyinText) {
                        try {
                            if (!window.__xbBilingualSubOn) return;
                            var box = ensureBox();
                            if (!box) return;
                            while (box.firstChild) box.removeChild(box.firstChild);
                            var mode = window.__xbSubMode || 'zh_vi_py';
                            var fs = window.__xbSubFontPx || 16;

                            if (mode !== 'vi_only' && origText) {
                                var lOrig = document.createElement('div');
                                lOrig.textContent = origText;
                                lOrig.style.cssText = 'color:#F8FAFC;font-size:' + Math.max(12, fs - 1) + 'px;font-weight:600;line-height:1.32;text-shadow:0 1px 3px rgba(0,0,0,0.9);';
                                box.appendChild(lOrig);
                            }
                            if (mode === 'zh_vi_py' && pinyinText) {
                                var lPy = document.createElement('div');
                                lPy.textContent = pinyinText;
                                lPy.style.cssText = 'color:#FDE047;font-size:' + Math.max(11, fs - 3) + 'px;font-weight:500;line-height:1.28;margin-top:1px;letter-spacing:0.2px;text-shadow:0 1px 2px rgba(0,0,0,0.9);';
                                box.appendChild(lPy);
                            }
                            if (viText && (mode === 'vi_only' || viText !== origText)) {
                                var lVi = document.createElement('div');
                                lVi.textContent = viText;
                                lVi.style.cssText = 'color:#38BDF8;font-size:' + (fs + 1) + 'px;font-weight:800;line-height:1.35;margin-top:2px;text-shadow:0 1px 4px rgba(0,0,0,0.95);';
                                box.appendChild(lVi);
                            }
                            box.style.display = box.childNodes.length > 0 ? 'block' : 'none';
                        } catch (e) {}
                    };

                    // Backward-compatible alias
                    window.__xbSetSubtitleVi = function(origText, viText) {
                        window.__xbSetSubtitleZhVi(origText, viText, '');
                    };

                    if (window.__xbZhViSubTimer) return;
                    var lastCue = '';
                    var emptyTicks = 0;

                    function findPrimaryVideo() {
                        var vids = [];
                        try {
                            document.querySelectorAll('video').forEach(function(v) { vids.push(v); });
                            document.querySelectorAll('iframe').forEach(function(fr) {
                                try {
                                    if (fr.contentDocument) {
                                        fr.contentDocument.querySelectorAll('video').forEach(function(v) { vids.push(v); });
                                    }
                                } catch (e) {}
                            });
                        } catch (e) {}
                        var best = null;
                        for (var i = 0; i < vids.length; i++) {
                            var v = vids[i];
                            if (!best || (!v.paused && best.paused) || (v.readyState > best.readyState)) best = v;
                        }
                        return { best: best, all: vids };
                    }

                    function readExternalCue(vid) {
                        var cues = window.__xbExtSubCues;
                        if (!cues || !cues.length || !vid) return '';
                        var posMs = (vid.currentTime * 1000) - (window.__xbSubOffsetMs || 0);
                        var lo = 0, hi = cues.length - 1, cand = -1;
                        while (lo <= hi) {
                            var mid = (lo + hi) >> 1;
                            if (cues[mid].s <= posMs) { cand = mid; lo = mid + 1; }
                            else { hi = mid - 1; }
                        }
                        if (cand >= 0 && posMs >= cues[cand].s && posMs <= cues[cand].e) {
                            return cues[cand].t || '';
                        }
                        return '';
                    }

                    function readDomCaptions() {
                        var selectors = [
                            '.ytp-caption-segment',
                            '.bpx-player-subtitle-panel-text',
                            '.bili-subtitle-x-subtitle-panel-text',
                            '.bilibili-player-video-subtitle',
                            '.iqp-subtitle',
                            '.txp_subtitle',
                            '.vjs-text-track-display .vjs-text-track-cue',
                            '.jw-text-track-cue',
                            '.plyr__caption',
                            '.art-subtitle',
                            '.dplayer-subtitle',
                            '[class*="subtitle-text"]',
                            '[class*="caption-text"]'
                        ];
                        for (var s = 0; s < selectors.length; s++) {
                            var nodes = document.querySelectorAll(selectors[s]);
                            if (nodes && nodes.length > 0) {
                                var parts = [];
                                for (var i = 0; i < nodes.length; i++) {
                                    var t = (nodes[i].textContent || '').replace(/\s+/g, ' ').trim();
                                    if (t) parts.push(t);
                                }
                                if (parts.length > 0) return parts.join(' ').trim();
                            }
                        }
                        return '';
                    }

                    function readTextTrackCue(vids) {
                        for (var vi = 0; vi < vids.length; vi++) {
                            var tracks = vids[vi].textTracks;
                            if (!tracks || tracks.length === 0) continue;
                            // Prefer Chinese tracks first if present and auto-unhide disabled tracks
                            var chosen = null;
                            for (var ti = 0; ti < tracks.length; ti++) {
                                var tr = tracks[ti];
                                var lang = (tr.language || tr.label || '').toLowerCase();
                                if (lang.indexOf('zh') !== -1 || lang.indexOf('chi') !== -1 || lang.indexOf('cmn') !== -1 || lang.indexOf('中') !== -1 || lang.indexOf('汉') !== -1) {
                                    chosen = tr;
                                    break;
                                }
                            }
                            var ordered = chosen ? [chosen] : [];
                            for (var tj = 0; tj < tracks.length; tj++) {
                                if (tracks[tj] !== chosen) ordered.push(tracks[tj]);
                            }
                            for (var k = 0; k < ordered.length; k++) {
                                var tObj = ordered[k];
                                try {
                                    if (tObj.mode === 'disabled' && (tObj === chosen || ordered.length === 1)) {
                                        tObj.mode = 'hidden';
                                    }
                                    if (tObj.activeCues && tObj.activeCues.length > 0) {
                                        var cParts = [];
                                        for (var ci = 0; ci < tObj.activeCues.length; ci++) {
                                            var ct = (tObj.activeCues[ci].text || '').replace(/<[^>]+>/g, '').replace(/\s+/g, ' ').trim();
                                            if (ct) cParts.push(ct);
                                        }
                                        var joined = cParts.join(' ').trim();
                                        if (joined) return joined;
                                    }
                                } catch (e) {}
                            }
                        }
                        return '';
                    }

                    document.addEventListener('fullscreenchange', function() {
                        if (window.__xbBilingualSubOn) ensureBox();
                    }, true);

                    window.__xbZhViSubTimer = setInterval(function() {
                        if (!window.__xbBilingualSubOn) return;
                        try {
                            var found = findPrimaryVideo();
                            var cueText = readExternalCue(found.best);
                            if (!cueText) cueText = readDomCaptions();
                            if (!cueText) cueText = readTextTrackCue(found.all);

                            if (cueText) {
                                emptyTicks = 0;
                                if (cueText !== lastCue) {
                                    lastCue = cueText;
                                    if (window.AndroidVideoBridge && window.AndroidVideoBridge.onSubtitleCue) {
                                        window.AndroidVideoBridge.onSubtitleCue(cueText);
                                    }
                                }
                            } else {
                                emptyTicks++;
                                if (emptyTicks >= 5 && lastCue !== '') {
                                    lastCue = '';
                                    var box = document.getElementById('__xb_sub_overlay');
                                    if (box) box.style.display = 'none';
                                }
                            }
                        } catch (e) {}
                    }, 300);
                } catch (e) {}
            })();
        """.trimIndent()
    }
}

@Composable
fun ChineseViSubtitleSheet(
    enabled: Boolean,
    mode: SubtitleDisplayMode,
    fontSizePx: Int,
    offsetMs: Long,
    externalTrackName: String,
    externalCueCount: Int,
    detectedTracks: List<DetectedSubtitleTrack>,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectMode: (SubtitleDisplayMode) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onOffsetChange: (Long) -> Unit,
    onPickLocalSubtitleFile: () -> Unit,
    onLoadDetectedTrack: (DetectedSubtitleTrack) -> Unit,
    onClearExternalTrack: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99000000))
            .clickable { onDismiss() }
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(top = 80.dp)
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(CinemaColors.Surface)
                .border(1.dp, CinemaColors.Border.copy(alpha = 0.6f), RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .clickable(enabled = false) {}
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(CinemaColors.TextMuted.copy(alpha = 0.45f))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🇨🇳 Phụ Đề Trung – Việt Pro",
                        color = CinemaColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tự nhận diện Giản/Phồn thể • Pinyin có dấu • Cache ${ChineseViTranslator.cacheSize()} câu",
                        color = CinemaColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(CinemaColors.SurfaceHigh)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("✕", color = CinemaColors.TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Master Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CinemaColors.SurfaceHigh)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bật Dịch Phụ Đề Song Ngữ", color = CinemaColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Hỗ trợ YouTube, Bilibili, iQIYI, WeTV, HTML5 & ExoPlayer", color = CinemaColors.TextSecondary, fontSize = 11.sp)
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggleEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = CinemaColors.Emerald
                    )
                )
            }

            // Live Visual Preview Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF070B14))
                    .border(1.dp, CinemaColors.Cyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (mode != SubtitleDisplayMode.VI_ONLY) {
                    Text(
                        text = "你好，欢迎观看高清视频！",
                        color = Color(0xFFF8FAFC),
                        fontSize = (fontSizePx - 2).coerceIn(11, 20).sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
                if (mode == SubtitleDisplayMode.ZH_VI_PINYIN) {
                    Text(
                        text = "Nǐ hǎo, huānyíng guānkàn gāoqīng shìpín!",
                        color = Color(0xFFFDE047),
                        fontSize = (fontSizePx - 4).coerceIn(10, 18).sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = "Xin chào, chào mừng bạn xem video siêu nét!",
                    color = Color(0xFF38BDF8),
                    fontSize = fontSizePx.coerceIn(13, 22).sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }

            // 3 Display Modes
            Text("CHẾ ĐỘ HIỂN THỊ", color = CinemaColors.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                SubtitleDisplayMode.entries.forEach { opt ->
                    val sel = mode == opt
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (sel) CinemaColors.Cyan.copy(alpha = 0.16f) else CinemaColors.SurfaceHigh)
                            .border(1.dp, if (sel) CinemaColors.Cyan else Color.Transparent, RoundedCornerShape(12.dp))
                            .clickable { onSelectMode(opt) }
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = opt.shortLabel,
                            color = if (sel) CinemaColors.Cyan else CinemaColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Font Size + Timing Sync Offset
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CinemaColors.SurfaceHigh)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Cỡ chữ phụ đề", color = CinemaColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("${fontSizePx}px", color = CinemaColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = fontSizePx.toFloat(),
                    onValueChange = { onFontSizeChange(it.toInt()) },
                    valueRange = 13f..22f,
                    colors = SliderDefaults.colors(
                        thumbColor = CinemaColors.Cyan,
                        activeTrackColor = CinemaColors.Cyan
                    )
                )
                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("⏱️ Đồng bộ thời gian phụ đề", color = CinemaColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        val secStr = if (offsetMs >= 0) "+${"%.1f".format(offsetMs / 1000f)}s" else "${"%.1f".format(offsetMs / 1000f)}s"
                        Text("Độ lệch: $secStr", color = CinemaColors.TextSecondary, fontSize = 11.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("-0.5s" to -500L, "0s" to 0L, "+0.5s" to 500L).forEach { (lbl, delta) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CinemaColors.BgAmoled)
                                    .clickable {
                                        val next = if (delta == 0L) 0L else (offsetMs + delta).coerceIn(-10_000L, 10_000L)
                                        onOffsetChange(next)
                                    }
                                    .padding(horizontal = 9.dp, vertical = 6.dp)
                            ) {
                                Text(lbl, color = CinemaColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // External .SRT / .VTT / .ASS Subtitle Loader + Auto-Detected Web Tracks
            Text("NẠP PHỤ ĐỀ NGOÀI (.SRT / .VTT / .ASS)", color = CinemaColors.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CinemaColors.SurfaceHigh)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(CinemaColors.Emerald.copy(alpha = 0.16f))
                            .clickable { onPickLocalSubtitleFile() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📂 Chọn file .srt / .vtt / .ass", color = CinemaColors.Emerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    if (externalCueCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(11.dp))
                                .background(CinemaColors.Crimson.copy(alpha = 0.15f))
                                .clickable { onClearExternalTrack() }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Xóa", color = CinemaColors.Crimson, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (externalCueCount > 0) {
                    Text(
                        text = "✅ Đang nạp: $externalTrackName ($externalCueCount câu phụ đề)",
                        color = CinemaColors.Emerald,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (detectedTracks.isNotEmpty()) {
                    Text(
                        text = "🎯 Phụ đề bắt được trên trang (${detectedTracks.size}):",
                        color = CinemaColors.TextSecondary,
                        fontSize = 11.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        detectedTracks.forEach { track ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CinemaColors.BgAmoled)
                                    .border(1.dp, CinemaColors.Cyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .clickable { onLoadDetectedTrack(track) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(track.label, color = CinemaColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
