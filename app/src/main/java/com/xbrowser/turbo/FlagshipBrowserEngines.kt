package com.xbrowser.turbo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.webkit.WebView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

data class ReadAloudState(
    val active: Boolean = false,
    val isSpeaking: Boolean = false,
    val title: String = "",
    val currentChunkIndex: Int = 0,
    val totalChunks: Int = 0,
    val speechRate: Float = 1.0f,
    val currentTextSnippet: String = ""
)

/**
 * Bộ đọc báo bằng giọng nói Android TextToSpeech (hỗ trợ Tiếng Việt & Tiếng Anh chạy nền).
 */
class ReadAloudEngine(
    private val context: Context,
    private val onStateChanged: (ReadAloudState) -> Unit
) {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var chunks: List<String> = emptyList()
    private var state = ReadAloudState()
    private var pendingStartAfterInit = false

    private fun ensureTts(onReady: () -> Unit) {
        if (ttsReady && tts != null) {
            onReady()
            return
        }
        if (tts == null) {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    tts?.let { engine ->
                        val vi = Locale("vi", "VN")
                        val res = engine.setLanguage(vi)
                        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                            engine.setLanguage(Locale.getDefault())
                        }
                        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {}
                            override fun onDone(utteranceId: String?) {
                                val nextIdx = state.currentChunkIndex + 1
                                if (state.active && state.isSpeaking && nextIdx < chunks.size) {
                                    speakChunk(nextIdx)
                                } else if (nextIdx >= chunks.size && state.active) {
                                    state = state.copy(isSpeaking = false)
                                    onStateChanged(state)
                                }
                            }
                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                state = state.copy(isSpeaking = false)
                                onStateChanged(state)
                            }
                        })
                    }
                    if (pendingStartAfterInit) {
                        pendingStartAfterInit = false
                        onReady()
                    }
                }
            }
        } else {
            pendingStartAfterInit = true
        }
    }

    fun startReading(title: String, fullText: String) {
        val split = splitIntoSentences(fullText)
        if (split.isEmpty()) return
        chunks = split
        state = state.copy(
            active = true,
            isSpeaking = true,
            title = title.ifBlank { "Đang đọc trang" },
            currentChunkIndex = 0,
            totalChunks = split.size,
            currentTextSnippet = split.first()
        )
        onStateChanged(state)
        pendingStartAfterInit = true
        ensureTts { speakChunk(0) }
    }

    private fun speakChunk(index: Int) {
        if (index !in chunks.indices) return
        val text = chunks[index]
        state = state.copy(
            active = true,
            isSpeaking = true,
            currentChunkIndex = index,
            currentTextSnippet = text
        )
        onStateChanged(state)
        val engine = tts ?: return
        engine.setSpeechRate(state.speechRate)
        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "xb_tts_$index")
        }
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, "xb_tts_$index")
    }

    fun togglePlayPause() {
        if (!state.active) return
        if (state.isSpeaking) {
            runCatching { tts?.stop() }
            state = state.copy(isSpeaking = false)
            onStateChanged(state)
        } else {
            ensureTts { speakChunk(state.currentChunkIndex.coerceIn(0, (chunks.size - 1).coerceAtLeast(0))) }
        }
    }

    fun skipDelta(delta: Int) {
        if (!state.active || chunks.isEmpty()) return
        val next = (state.currentChunkIndex + delta).coerceIn(0, chunks.lastIndex)
        speakChunk(next)
    }

    fun cycleSpeed() {
        val nextRate = when {
            state.speechRate < 0.9f -> 1.0f
            state.speechRate < 1.15f -> 1.25f
            state.speechRate < 1.4f -> 1.5f
            state.speechRate < 1.8f -> 2.0f
            else -> 0.8f
        }
        state = state.copy(speechRate = nextRate)
        onStateChanged(state)
        if (state.isSpeaking) {
            speakChunk(state.currentChunkIndex)
        }
    }

    fun stop() {
        pendingStartAfterInit = false
        runCatching { tts?.stop() }
        chunks = emptyList()
        state = ReadAloudState(speechRate = state.speechRate)
        onStateChanged(state)
    }

    fun release() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
        ttsReady = false
    }

    private fun splitIntoSentences(raw: String): List<String> {
        val cleaned = raw.replace(Regex("\\s+"), " ").trim()
        if (cleaned.isBlank()) return emptyList()
        val parts = cleaned.split(Regex("(?<=[.!?\\n])\\s+"))
        val merged = mutableListOf<String>()
        val buf = StringBuilder()
        for (p in parts) {
            val s = p.trim()
            if (s.isBlank()) continue
            if (buf.length + s.length > 260 && buf.isNotEmpty()) {
                merged.add(buf.toString().trim())
                buf.clear()
            }
            if (buf.isNotEmpty()) buf.append(' ')
            buf.append(s)
        }
        if (buf.isNotEmpty()) merged.add(buf.toString().trim())
        return merged.take(120)
    }
}

/**
 * Dịch nhanh trực tuyến sang Tiếng Việt cho Menu Bôi Đen AI & Phụ Đề Song Ngữ.
 */
object InlineTranslateClient {
    suspend fun translateToVietnamese(rawText: String): String = withContext(Dispatchers.IO) {
        val input = rawText.trim().take(1200)
        if (input.isBlank()) return@withContext ""
        val encoded = URLEncoder.encode(input, "UTF-8")
        val endpoint = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=vi&dt=t&q=$encoded"
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6_000
                readTimeout = 8_000
                setRequestProperty(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/131.0.0.0 Mobile Safari/537.36"
                )
            }
            if (conn.responseCode !in 200..299) return@withContext ""
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val outer = JSONArray(body)
            val segments = outer.optJSONArray(0) ?: return@withContext ""
            val sb = StringBuilder()
            for (i in 0 until segments.length()) {
                val seg = segments.optJSONArray(i) ?: continue
                sb.append(seg.optString(0))
            }
            sb.toString().trim()
        } catch (_: Exception) {
            ""
        } finally {
            conn?.disconnect()
        }
    }
}

/**
 * Chụp ảnh toàn trang web dài (Full-Page Scrolling Screenshot) an toàn chống tràn RAM.
 */
object FullPageScreenshotHelper {
    fun captureWebViewFullPagePng(webView: WebView): ByteArray? {
        return runCatching {
            val viewW = webView.width
            if (viewW <= 0) return null
            @Suppress("DEPRECATION")
            val scale = webView.scale.coerceAtLeast(1f)
            val fullH = (webView.contentHeight * scale).toInt().coerceAtLeast(webView.height)
            if (fullH <= 0) return null

            val maxW = 1200
            val maxH = 11_000
            val ratio = minOf(1f, maxW.toFloat() / viewW.toFloat(), maxH.toFloat() / fullH.toFloat())
            val outW = (viewW * ratio).toInt().coerceAtLeast(320)
            val outH = (fullH * ratio).toInt().coerceAtLeast(480)

            val bitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.scale(ratio, ratio)
            val oldScrollX = webView.scrollX
            val oldScrollY = webView.scrollY
            webView.scrollTo(0, 0)
            webView.draw(canvas)
            webView.scrollTo(oldScrollX, oldScrollY)

            val bos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 92, bos)
            bitmap.recycle()
            bos.toByteArray()
        }.getOrNull()
    }
}

/**
 * Bộ script chuẩn TrustedHTML (0 innerHTML) cho:
 * 1. Menu bôi đen chữ AI (Smart Text Selection)
 * 2. Phụ đề song ngữ trực tiếp trên Video (Bilingual Subtitles)
 */
object FlagshipWebScripts {

    fun buildSmartSelectionJs(): String = """
        (function() {
            try {
                if (window.__xbSmartSelInstalled) return;
                window.__xbSmartSelInstalled = true;
                var timer = null;
                var lastSent = '';
                document.addEventListener('selectionchange', function() {
                    if (timer) clearTimeout(timer);
                    timer = setTimeout(function() {
                        try {
                            var sel = window.getSelection ? window.getSelection() : null;
                            var txt = sel ? String(sel.toString() || '').trim() : '';
                            if (txt.length >= 2 && txt.length <= 1500) {
                                if (txt !== lastSent) {
                                    lastSent = txt;
                                    if (window.AndroidVideoBridge && window.AndroidVideoBridge.onTextSelected) {
                                        window.AndroidVideoBridge.onTextSelected(txt);
                                    }
                                }
                            } else if (lastSent !== '') {
                                lastSent = '';
                                if (window.AndroidVideoBridge && window.AndroidVideoBridge.onTextSelected) {
                                    window.AndroidVideoBridge.onTextSelected('');
                                }
                            }
                        } catch (e) {}
                    }, 340);
                }, true);
            } catch (e) {}
        })();
    """.trimIndent()

    fun buildBilingualSubtitleJs(enabled: Boolean): String {
        val flag = if (enabled) "true" else "false"
        return """
            (function() {
                try {
                    window.__xbBilingualSubOn = $flag;
                    if (!$flag) {
                        var oldBox = document.getElementById('__xb_sub_overlay');
                        if (oldBox) oldBox.remove();
                        return;
                    }
                    if (!window.__xbSetSubtitleVi) {
                        window.__xbSetSubtitleVi = function(origText, viText) {
                            try {
                                if (!window.__xbBilingualSubOn) return;
                                var box = document.getElementById('__xb_sub_overlay');
                                if (!box) {
                                    box = document.createElement('div');
                                    box.id = '__xb_sub_overlay';
                                    box.style.cssText = 'position:fixed;left:50%;bottom:84px;transform:translateX(-50%);z-index:2147483646;max-width:92vw;pointer-events:none;background:rgba(5,7,14,0.82);border:1px solid rgba(0,229,255,0.45);border-radius:12px;padding:7px 12px;text-align:center;font-family:sans-serif;box-shadow:0 6px 20px rgba(0,0,0,0.45);';
                                    (document.body || document.documentElement).appendChild(box);
                                }
                                while (box.firstChild) box.removeChild(box.firstChild);
                                if (origText) {
                                    var l1 = document.createElement('div');
                                    l1.textContent = origText;
                                    l1.style.cssText = 'color:#E2E8F0;font-size:12px;line-height:1.35;margin-bottom:2px;';
                                    box.appendChild(l1);
                                }
                                if (viText && viText !== origText) {
                                    var l2 = document.createElement('div');
                                    l2.textContent = viText;
                                    l2.style.cssText = 'color:#00E5FF;font-size:13px;font-weight:800;line-height:1.35;';
                                    box.appendChild(l2);
                                }
                                box.style.display = (origText || viText) ? 'block' : 'none';
                            } catch (e) {}
                        };
                    }
                    if (window.__xbBilingualTimer) return;
                    var lastCue = '';
                    var emptyTicks = 0;
                    window.__xbBilingualTimer = setInterval(function() {
                        if (!window.__xbBilingualSubOn) return;
                        try {
                            var cueText = '';
                            // 1. YouTube caption segments
                            var ytSegs = document.querySelectorAll('.ytp-caption-segment');
                            if (ytSegs && ytSegs.length > 0) {
                                var parts = [];
                                for (var i = 0; i < ytSegs.length; i++) {
                                    var t = (ytSegs[i].textContent || '').trim();
                                    if (t) parts.push(t);
                                }
                                cueText = parts.join(' ').trim();
                            }
                            // 2. Standard HTML5 TextTracks (.vtt/.srt)
                            if (!cueText) {
                                var vids = document.querySelectorAll('video');
                                for (var vi = 0; vi < vids.length; vi++) {
                                    var tracks = vids[vi].textTracks;
                                    if (!tracks) continue;
                                    for (var ti = 0; ti < tracks.length; ti++) {
                                        var tr = tracks[ti];
                                        if (tr.activeCues && tr.activeCues.length > 0) {
                                            var cParts = [];
                                            for (var ci = 0; ci < tr.activeCues.length; ci++) {
                                                var ct = (tr.activeCues[ci].text || '').replace(/<[^>]+>/g, '').trim();
                                                if (ct) cParts.push(ct);
                                            }
                                            cueText = cParts.join(' ').trim();
                                            if (cueText) break;
                                        }
                                    }
                                    if (cueText) break;
                                }
                            }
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
                                if (emptyTicks >= 6 && lastCue !== '') {
                                    lastCue = '';
                                    var box = document.getElementById('__xb_sub_overlay');
                                    if (box) box.style.display = 'none';
                                }
                            }
                        } catch (e) {}
                    }, 420);
                } catch (e) {}
            })();
        """.trimIndent()
    }
}
