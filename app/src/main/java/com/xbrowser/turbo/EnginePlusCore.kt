package com.xbrowser.turbo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.LruCache
import android.webkit.WebView
import androidx.webkit.ScriptHandler
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * XBrowser Turbo v7.0 Engine+ Core:
 * 1. Real DNS-over-HTTPS (DoH) Resolver with TTL LRU cache & DNS-level Ad/Tracker blocking
 * 2. Native CORS-free GM_xmlhttpRequest bridge for Chrome Add-ons & UserScripts
 * 3. True Chromium document_start Anti-WebView Stealth & Fingerprint Shield
 * 4. Memory-bounded Live Tab Thumbnail Cache
 */

data class DoHStatsSnapshot(
    val totalQueries: Int = 0,
    val cacheHits: Int = 0,
    val dnsBlocked: Int = 0,
    val avgLatencyMs: Long = 0L,
    val lastHost: String = "",
    val lastIp: String = ""
)

object DoHResolverEngine {
    private data class CacheEntry(
        val ips: List<String>,
        val blockedByDns: Boolean,
        val expiresAtMs: Long
    )

    private val executor = Executors.newFixedThreadPool(4)
    private val cache = ConcurrentHashMap<String, CacheEntry>()
    private val inFlight = ConcurrentHashMap.newKeySet<String>()

    private val totalQueries = AtomicInteger(0)
    private val cacheHits = AtomicInteger(0)
    private val dnsBlocked = AtomicInteger(0)
    private val totalLatencyMs = AtomicLong(0L)
    private val resolvedCount = AtomicInteger(0)

    @Volatile
    private var lastHost: String = ""

    @Volatile
    private var lastIp: String = ""

    fun endpointFor(provider: DnsBoostProvider, host: String): String {
        val enc = URLEncoder.encode(host, "UTF-8")
        return when (provider) {
            DnsBoostProvider.OFF -> ""
            DnsBoostProvider.CLOUDFLARE -> "https://cloudflare-dns.com/dns-query?name=$enc&type=A"
            DnsBoostProvider.ADGUARD -> "https://dns.adguard-dns.com/resolve?name=$enc&type=A"
            DnsBoostProvider.GOOGLE -> "https://dns.google/resolve?name=$enc&type=A"
            DnsBoostProvider.QUAD9 -> "https://dns.quad9.net:5053/dns-query?name=$enc&type=A"
        }
    }

    fun extractHost(rawUrl: String): String {
        if (rawUrl.isBlank()) return ""
        return runCatching {
            val normalized = if (rawUrl.contains("://")) rawUrl else "https://$rawUrl"
            URL(normalized).host.lowercase().trim()
        }.getOrDefault("")
    }

    fun isKnownDnsBlocked(host: String): Boolean {
        val clean = host.lowercase().trim()
        if (clean.isBlank()) return false
        val entry = cache[clean] ?: return false
        if (System.currentTimeMillis() > entry.expiresAtMs) return false
        return entry.blockedByDns
    }

    fun resolveSync(host: String, provider: DnsBoostProvider): List<String> {
        if (provider == DnsBoostProvider.OFF) return emptyList()
        val clean = host.lowercase().trim()
        if (clean.isBlank() || clean == "localhost" || clean.matches(Regex("^\\d+\\.\\d+\\.\\d+\\.\\d+$"))) {
            return emptyList()
        }
        val now = System.currentTimeMillis()
        cache[clean]?.let { existing ->
            if (now <= existing.expiresAtMs) {
                cacheHits.incrementAndGet()
                return existing.ips
            }
        }

        totalQueries.incrementAndGet()
        val start = System.currentTimeMillis()
        return runCatching {
            val url = URL(endpointFor(provider, clean))
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 2500
                readTimeout = 2500
                setRequestProperty("Accept", "application/dns-json")
                setRequestProperty("User-Agent", "XBrowser-EnginePlus/7.0")
            }
            val code = conn.responseCode
            if (code != 200) {
                conn.disconnect()
                return emptyList()
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1L)
            totalLatencyMs.addAndGet(elapsed)
            resolvedCount.incrementAndGet()

            val json = JSONObject(body)
            val answers = json.optJSONArray("Answer")
            val ips = mutableListOf<String>()
            var minTtlSec = 300L
            var isSinkhole = false

            if (answers != null) {
                for (i in 0 until answers.length()) {
                    val ans = answers.optJSONObject(i) ?: continue
                    val type = ans.optInt("type", 0)
                    val data = ans.optString("data", "").trim()
                    val ttl = ans.optLong("TTL", 300L).coerceIn(30L, 3600L)
                    if (ttl < minTtlSec) minTtlSec = ttl
                    if (type == 1 && data.isNotBlank()) {
                        if (data == "0.0.0.0" || data == "127.0.0.1" || data == "::") {
                            isSinkhole = true
                        } else {
                            ips.add(data)
                        }
                    }
                }
            }

            if (isSinkhole) {
                dnsBlocked.incrementAndGet()
            }
            if (cache.size > 512) {
                cache.keys.take(128).forEach { cache.remove(it) }
            }
            cache[clean] = CacheEntry(
                ips = ips,
                blockedByDns = isSinkhole,
                expiresAtMs = now + (minTtlSec * 1000L)
            )
            if (ips.isNotEmpty()) {
                lastHost = clean
                lastIp = ips.first()
            }
            ips
        }.getOrDefault(emptyList())
    }

    fun prefetchUrl(rawUrl: String, provider: DnsBoostProvider) {
        val host = extractHost(rawUrl)
        if (host.isBlank() || !inFlight.add(host)) return
        executor.execute {
            try {
                resolveSync(host, provider)
            } finally {
                inFlight.remove(host)
            }
        }
    }

    fun snapshot(): DoHStatsSnapshot {
        val cnt = resolvedCount.get().coerceAtLeast(1)
        val avg = if (resolvedCount.get() == 0) 0L else totalLatencyMs.get() / cnt
        return DoHStatsSnapshot(
            totalQueries = totalQueries.get(),
            cacheHits = cacheHits.get(),
            dnsBlocked = dnsBlocked.get(),
            avgLatencyMs = avg,
            lastHost = lastHost,
            lastIp = lastIp
        )
    }

    fun clearCache() {
        cache.clear()
    }
}

object NativeGmXhrEngine {
    private val executor = Executors.newFixedThreadPool(4)
    private const val MAX_RESPONSE_BYTES = 2 * 1024 * 1024 // 2 MB cap

    data class GmXhrResult(
        val ok: Boolean,
        val status: Int,
        val statusText: String,
        val responseText: String,
        val responseHeaders: String,
        val finalUrl: String,
        val error: String = ""
    )

    fun executeAsync(
        method: String,
        url: String,
        headersJson: String,
        body: String?,
        userAgent: String,
        onComplete: (GmXhrResult) -> Unit
    ) {
        executor.execute {
            val result = executeSync(method, url, headersJson, body, userAgent)
            onComplete(result)
        }
    }

    fun executeSync(
        method: String,
        url: String,
        headersJson: String,
        body: String?,
        userAgent: String
    ): GmXhrResult {
        val cleanUrl = url.trim()
        if (!cleanUrl.startsWith("http://", ignoreCase = true) && !cleanUrl.startsWith("https://", ignoreCase = true)) {
            return GmXhrResult(false, 0, "Blocked", "", "", cleanUrl, "Only http/https allowed")
        }
        return runCatching {
            val upperMethod = method.uppercase().ifBlank { "GET" }
            val conn = (URL(cleanUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = upperMethod
                connectTimeout = 12_000
                readTimeout = 15_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", userAgent)
            }
            if (headersJson.isNotBlank() && headersJson != "{}") {
                runCatching {
                    val hdrs = JSONObject(headersJson)
                    val keys = hdrs.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val v = hdrs.optString(k, "")
                        if (k.isNotBlank() && v.isNotBlank()) {
                            conn.setRequestProperty(k, v)
                        }
                    }
                }
            }
            if (!body.isNullOrEmpty() && upperMethod in listOf("POST", "PUT", "PATCH", "DELETE")) {
                conn.doOutput = true
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body) }
            }
            val status = conn.responseCode
            val statusText = conn.responseMessage ?: ""
            val finalUrl = conn.url?.toString() ?: cleanUrl
            val headerDump = buildString {
                conn.headerFields.forEach { (k, values) ->
                    if (!k.isNullOrBlank()) {
                        append(k).append(": ").append(values.joinToString(", ")).append("\r\n")
                    }
                }
            }
            val stream = if (status in 200..399) conn.inputStream else (conn.errorStream ?: conn.inputStream)
            val responseText = if (stream != null) {
                val sb = StringBuilder()
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                    val buf = CharArray(4096)
                    var total = 0
                    while (true) {
                        val n = reader.read(buf)
                        if (n <= 0) break
                        val allowed = (MAX_RESPONSE_BYTES - total).coerceAtMost(n)
                        if (allowed > 0) {
                            sb.append(buf, 0, allowed)
                            total += allowed
                        }
                        if (total >= MAX_RESPONSE_BYTES) break
                    }
                }
                sb.toString()
            } else ""
            conn.disconnect()
            GmXhrResult(
                ok = true,
                status = status,
                statusText = statusText,
                responseText = responseText,
                responseHeaders = headerDump,
                finalUrl = finalUrl
            )
        }.getOrElse { err ->
            GmXhrResult(
                ok = false,
                status = 0,
                statusText = "NetworkError",
                responseText = "",
                responseHeaders = "",
                finalUrl = cleanUrl,
                error = err.message ?: "Request failed"
            )
        }
    }
}

object EnginePlusStealthCore {

    fun isDocumentStartSupported(): Boolean {
        return runCatching {
            WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)
        }.getOrDefault(false)
    }

    fun attachDocumentStartScript(
        webView: WebView,
        existingHandler: ScriptHandler?,
        context: Context,
        stealthEnabled: Boolean,
        fingerprintShieldEnabled: Boolean,
        desktopMode: Boolean
    ): ScriptHandler? {
        runCatching { existingHandler?.remove() }
        if (!isDocumentStartSupported()) return null
        val script = buildDocumentStartScript(
            context = context,
            stealthEnabled = stealthEnabled,
            fingerprintShieldEnabled = fingerprintShieldEnabled,
            desktopMode = desktopMode
        )
        return runCatching {
            WebViewCompat.addDocumentStartJavaScript(webView, script, setOf("*"))
        }.getOrNull()
    }

    /**
     * Pure DOM / JS Engine+ document_start script:
     * - 100% CSP TrustedHTML compliant (ZERO innerHTML / outerHTML / document.write)
     * - Emulates real Chrome Client Hints (navigator.userAgentData) & hides Android WebView traces
     * - Optional deterministic per-session Fingerprint Shield (Canvas/WebGL/Hardware)
     * - Registers native CORS-free GM_xmlhttpRequest router before any addon runs
     * - Executes user addons marked @run-at document-start before page scripts load
     */
    fun buildDocumentStartScript(
        context: Context?,
        stealthEnabled: Boolean,
        fingerprintShieldEnabled: Boolean,
        desktopMode: Boolean
    ): String {
        val mobileFlag = if (desktopMode) "false" else "true"
        val platformName = if (desktopMode) "Windows" else "Android"
        val platformVer = if (desktopMode) "15.0.0" else "15.0.0"
        val modelName = if (desktopMode) "" else "Pixel 9 Pro"
        val archName = if (desktopMode) "x86" else "arm"
        val stealthFlag = if (stealthEnabled) "true" else "false"
        val fpFlag = if (fingerprintShieldEnabled) "true" else "false"
        val earlyAddons = if (context != null) ChromeAddonManager.buildDocumentStartAddonsPayload(context) else ""

        return """
            (function() {
                'use strict';
                if (window.__xbEnginePlusInit) return;
                window.__xbEnginePlusInit = true;
                window.__xbEngineVersion = '7.0.0';

                // 1. Native CORS-Free GM_xmlhttpRequest Router (used by Chrome Add-ons & UserScripts)
                window.__xbGmXhrCbs = window.__xbGmXhrCbs || {};
                window.__xbGmXhrSeq = window.__xbGmXhrSeq || 1;
                window.__xbGmXhrDispatch = function(reqId, payload) {
                    var cb = window.__xbGmXhrCbs[reqId];
                    if (!cb) return;
                    delete window.__xbGmXhrCbs[reqId];
                    try {
                        if (payload && payload.ok) {
                            var resp = {
                                readyState: 4,
                                status: payload.status || 200,
                                statusText: payload.statusText || 'OK',
                                responseText: payload.responseText || '',
                                response: payload.responseText || '',
                                responseHeaders: payload.responseHeaders || '',
                                finalUrl: payload.finalUrl || ''
                            };
                            if (typeof cb.onload === 'function') cb.onload(resp);
                            if (typeof cb.onloadend === 'function') cb.onloadend(resp);
                            if (typeof cb._resolve === 'function') cb._resolve(resp);
                        } else {
                            var errObj = { status: 0, statusText: (payload && payload.error) || 'Error', responseText: '' };
                            if (typeof cb.onerror === 'function') cb.onerror(errObj);
                            if (typeof cb.onloadend === 'function') cb.onloadend(errObj);
                            if (typeof cb._reject === 'function') cb._reject(errObj);
                        }
                    } catch (e) {}
                };
                window.GM_xmlhttpRequest = function(details) {
                    if (!details || !details.url) return { abort: function() {} };
                    if (window.AndroidVideoBridge && window.AndroidVideoBridge.gmXhr) {
                        var id = 'xhr_' + (window.__xbGmXhrSeq++);
                        window.__xbGmXhrCbs[id] = details;
                        try {
                            window.AndroidVideoBridge.gmXhr(
                                id,
                                String(details.method || 'GET'),
                                String(details.url),
                                JSON.stringify(details.headers || {}),
                                details.data != null ? String(details.data) : ''
                            );
                            return { abort: function() { delete window.__xbGmXhrCbs[id]; } };
                        } catch (e) {
                            delete window.__xbGmXhrCbs[id];
                        }
                    }
                    fetch(details.url, {
                        method: details.method || 'GET',
                        headers: details.headers || {},
                        body: details.data
                    }).then(function(r) {
                        return r.text().then(function(t) {
                            var res = { readyState: 4, status: r.status, statusText: r.statusText, responseText: t, response: t, finalUrl: r.url };
                            if (typeof details.onload === 'function') details.onload(res);
                        });
                    }).catch(function(err) {
                        if (typeof details.onerror === 'function') details.onerror(err);
                    });
                    return { abort: function() {} };
                };
                if (!window.GM) window.GM = {};
                window.GM.xmlHttpRequest = function(details) {
                    return new Promise(function(resolve, reject) {
                        var wrapped = Object.assign({}, details, { _resolve: resolve, _reject: reject });
                        window.GM_xmlhttpRequest(wrapped);
                    });
                };

                // 2. Anti-WebView Stealth Core (Genuine Chrome Identity + Client Hints)
                if ($stealthFlag) {
                    try {
                        Object.defineProperty(navigator, 'webdriver', { get: function() { return false; }, configurable: true });
                    } catch (e) {}
                    try {
                        if (!window.chrome) window.chrome = {};
                        if (!window.chrome.app) {
                            window.chrome.app = { isInstalled: false, InstallState: { DISABLED: 'disabled', INSTALLED: 'installed', NOT_INSTALLED: 'not_installed' } };
                        }
                        if (!window.chrome.csi) {
                            window.chrome.csi = function() { return { startE: Date.now(), onloadT: Date.now(), pageT: 120, tran: 15 }; };
                        }
                        if (!window.chrome.loadTimes) {
                            window.chrome.loadTimes = function() {
                                return { commitLoadTime: Date.now() / 1000, connectionInfo: 'h2', finishDocumentLoadTime: Date.now() / 1000, wasFetchedViaSpdy: true };
                            };
                        }
                    } catch (e) {}
                    try {
                        var brands = [
                            { brand: 'Not(A:Brand', version: '99' },
                            { brand: 'Google Chrome', version: '134' },
                            { brand: 'Chromium', version: '134' }
                        ];
                        var fullBrands = [
                            { brand: 'Not(A:Brand', version: '99.0.0.0' },
                            { brand: 'Google Chrome', version: '134.0.6998.135' },
                            { brand: 'Chromium', version: '134.0.6998.135' }
                        ];
                        var uaData = {
                            brands: brands,
                            mobile: $mobileFlag,
                            platform: '$platformName',
                            getHighEntropyValues: function(hints) {
                                return Promise.resolve({
                                    architecture: '$archName',
                                    bitness: '64',
                                    brands: brands,
                                    fullVersionList: fullBrands,
                                    mobile: $mobileFlag,
                                    model: '$modelName',
                                    platform: '$platformName',
                                    platformVersion: '$platformVer',
                                    uaFullVersion: '134.0.6998.135'
                                });
                            },
                            toJSON: function() {
                                return { brands: brands, mobile: $mobileFlag, platform: '$platformName' };
                            }
                        };
                        Object.defineProperty(navigator, 'userAgentData', { get: function() { return uaData; }, configurable: true });
                    } catch (e) {}
                }

                // 3. Fingerprint Shield (Deterministic subtle per-session Canvas & WebGL protection)
                if ($fpFlag) {
                    try {
                        var seed = (window.__xbFpSeed || (Math.floor(Math.random() * 7) + 1));
                        window.__xbFpSeed = seed;
                        var origToDataURL = HTMLCanvasElement.prototype.toDataURL;
                        HTMLCanvasElement.prototype.toDataURL = function() {
                            try {
                                if (this.width > 0 && this.height > 0 && this.width <= 600 && this.height <= 300) {
                                    var ctx = this.getContext('2d');
                                    if (ctx) {
                                        var px = ctx.getImageData(0, 0, 1, 1);
                                        px.data[0] = (px.data[0] + seed) & 255;
                                        ctx.putImageData(px, 0, 0);
                                    }
                                }
                            } catch (e) {}
                            return origToDataURL.apply(this, arguments);
                        };
                    } catch (e) {}
                    try {
                        var maskWebGL = function(proto) {
                            if (!proto || !proto.getParameter) return;
                            var origGet = proto.getParameter;
                            proto.getParameter = function(param) {
                                if (param === 37445) return 'Google Inc. (ARM)';
                                if (param === 37446) return 'ANGLE (ARM, Mali-G720, OpenGL ES 3.2)';
                                return origGet.apply(this, arguments);
                            };
                        };
                        if (window.WebGLRenderingContext) maskWebGL(window.WebGLRenderingContext.prototype);
                        if (window.WebGL2RenderingContext) maskWebGL(window.WebGL2RenderingContext.prototype);
                    } catch (e) {}
                    try {
                        if (navigator.deviceMemory && navigator.deviceMemory > 8) {
                            Object.defineProperty(navigator, 'deviceMemory', { get: function() { return 8; }, configurable: true });
                        }
                    } catch (e) {}
                }

                // 4. Early @run-at document-start UserScripts & Add-ons
                $earlyAddons
            })();
        """.trimIndent()
    }
}

object TabThumbnailCache {
    private val cache = object : LruCache<String, Bitmap>(16) {}

    fun capture(tabId: String, webView: WebView?) {
        if (webView == null || webView.width < 60 || webView.height < 60) return
        runCatching {
            val targetW = 320
            val scale = targetW.toFloat() / webView.width.toFloat()
            val targetH = (webView.height * scale).toInt().coerceIn(220, 560)
            val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.RGB_565)
            val canvas = Canvas(bmp)
            canvas.scale(scale, scale)
            canvas.translate(-webView.scrollX.toFloat(), -webView.scrollY.toFloat())
            webView.draw(canvas)
            cache.put(tabId, bmp)
        }
    }

    fun get(tabId: String): Bitmap? = cache.get(tabId)

    fun remove(tabId: String) {
        cache.remove(tabId)
    }

    fun clear() {
        cache.evictAll()
    }
}
