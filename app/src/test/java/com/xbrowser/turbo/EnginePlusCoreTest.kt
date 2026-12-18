package com.xbrowser.turbo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EnginePlusCoreTest {

    @Test
    fun dohEndpointMatchesAllProviders() {
        assertEquals("", DoHResolverEngine.endpointFor(DnsBoostProvider.OFF, "example.com"))
        assertTrue(
            DoHResolverEngine.endpointFor(DnsBoostProvider.CLOUDFLARE, "example.com")
                .startsWith("https://cloudflare-dns.com/dns-query?name=example.com")
        )
        assertTrue(
            DoHResolverEngine.endpointFor(DnsBoostProvider.ADGUARD, "ads.test.com")
                .startsWith("https://dns.adguard-dns.com/resolve?name=ads.test.com")
        )
        assertTrue(
            DoHResolverEngine.endpointFor(DnsBoostProvider.GOOGLE, "google.com")
                .startsWith("https://dns.google/resolve?name=google.com")
        )
        assertTrue(
            DoHResolverEngine.endpointFor(DnsBoostProvider.QUAD9, "bank.vn")
                .startsWith("https://dns.quad9.net:5053/dns-query?name=bank.vn")
        )
    }

    @Test
    fun dohExtractHostNormalizesUrls() {
        assertEquals("m.youtube.com", DoHResolverEngine.extractHost("https://m.youtube.com/watch?v=123"))
        assertEquals("vnexpress.net", DoHResolverEngine.extractHost("vnexpress.net/thoi-su"))
        assertEquals("", DoHResolverEngine.extractHost(""))
    }

    @Test
    fun stealthScriptIsTrustedHtmlSafeAndContainsClientHints() {
        val script = EnginePlusStealthCore.buildDocumentStartScript(
            context = null,
            stealthEnabled = true,
            fingerprintShieldEnabled = true,
            desktopMode = false
        )
        assertFalse("Must never use innerHTML", script.contains(".innerHTML"))
        assertFalse("Must never use outerHTML", script.contains(".outerHTML"))
        assertFalse("Must never use document.write", script.contains("document.write("))
        assertTrue(script.contains("userAgentData"))
        assertTrue(script.contains("__xbGmXhrDispatch"))
        assertTrue(script.contains("GM_xmlhttpRequest"))
    }

    @Test
    fun addonUserScriptMetadataParsesRunAtAndRequires() {
        val sample = """
            // ==UserScript==
            // @name         Turbo Helper
            // @version      2.1
            // @run-at       document-start
            // @require      https://cdn.example.com/lib-a.min.js
            // @require      https://cdn.example.com/lib-b.min.js
            // ==/UserScript==
            console.log('ready');
        """.trimIndent()
        assertEquals("document_start", ChromeAddonManager.parseUserScriptRunAt(sample))
        val reqs = ChromeAddonManager.parseUserScriptRequires(sample)
        assertEquals(2, reqs.size)
        assertEquals("https://cdn.example.com/lib-a.min.js", reqs[0])
        assertEquals("https://cdn.example.com/lib-b.min.js", reqs[1])
    }

    @Test
    fun nativeVideoClassifierDetectsStreamsAndFormatsTime() {
        assertEquals("application/x-mpegURL", NativeVideoClassifier.inferMimeType("https://cdn.test/video/master.m3u8?token=1"))
        assertEquals("application/dash+xml", NativeVideoClassifier.inferMimeType("https://cdn.test/video/stream.mpd"))
        assertEquals("video/mp4", NativeVideoClassifier.inferMimeType("https://cdn.test/clip_1080p.mp4"))
        assertNull(NativeVideoClassifier.inferMimeType("https://example.com/article"))
        assertEquals("01:05", NativeVideoClassifier.formatMillis(65_000L))
        assertEquals("1:01:05", NativeVideoClassifier.formatMillis(3_665_000L))
    }
}
