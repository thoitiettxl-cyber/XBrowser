package com.xbrowser.turbo

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

object AdBlockEngine {

    private val AD_DOMAINS: HashSet<String> = hashSetOf(
        // Adult & Video Ad Networks / Pop-unders
        "exoclick.com",
        "exosrv.com",
        "realsrv.com",
        "magsrv.com",
        "pemsrv.com",
        "juicyads.com",
        "trafficjunky.net",
        "trafficjunky.com",
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "propu.sh",
        "adsterra.com",
        "effectivegatecpm.com",
        "profitablegatecpm.com",
        "highperformanceformat.com",
        "topcreativeformat.com",
        "tsyndicate.com",
        "hilltopads.net",
        "clickadu.com",
        "bidgear.com",
        "erosadvertising.com",
        "ero-advertising.com",
        "plugrush.com",
        "trafficfactory.biz",
        "trafficstars.com",
        "monetag.com",
        "acscdn.com",
        "alwingulla.com",
        "onclickalgo.com",
        "pushame.com",
        "notifpush.com",
        "a-ads.com",
        "coinzilla.com",
        "bidvertiser.com",
        "adspyglass.com",
        "adtng.com",
        "adultadworld.com",
        "ero-ads.com",
        "adxpansion.com",
        "adcash.com",
        "clickaine.com",
        "sunnyads.net",
        "twinrdsyn.com",
        "wlfcdn.com",
        "xlivrdr.com",
        "bngpt.com",
        "betteradsystem.com",
        "adnium.com",
        "runative.com",
        "exdynsrv.com",
        "pt.trafficjunky.net",
        "pxl.tsyndicate.com",
        "galaksion.com",
        "evadav.com",
        "richads.com",
        "rollerads.com",
        "mondiad.com",
        "zeropark.com",
        "admaven.com",
        "pushground.com",
        "traforama.com",
        "histats.com",
        "dtscout.com",
        "tzegilo.com",
        "crakrevenue.com",
        "clksite.com",
        "adbooth.com",
        "popmyads.com",
        "adversal.com",
        "revenuehits.com",
        "onclkds.com",
        "onclickmax.com",
        "onclickperformance.com",
        "detracked.com",
        "retagapp.com",
        "trackwill.com",
        "trafficforce.com",
        "trafficshop.com",
        "popunderjs.com",
        "bidswitch.net",
        "casalemedia.com",
        "advertising.com",
        "sharethrough.com",
        "33across.com",
        "triplelift.com",
        "contextweb.com",
        "sonobi.com",
        "sovrn.com",
        "lijit.com",
        "yieldmo.com",
        "undertone.com",
        "gumgum.com",
        "kargo.com",
        "mediavine.com",
        "adthrive.com",
        "raptive.com",
        "ezoic.com",
        "setupad.com",
        "vdo.ai",
        "anyclip.com",
        "connatix.com",
        "brid.tv",
        "primis.tech",
        "adblade.com",
        "zergnet.com",
        "dianomi.com",
        "nativeads.com",
        // General Ad / Tracker / VAST Networks
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "googletagmanager.com",
        "google-analytics.com",
        "imasdk.googleapis.com",
        "adnxs.com",
        "taboola.com",
        "outbrain.com",
        "mgid.com",
        "revcontent.com",
        "adskeeper.co.uk",
        "adskeeper.com",
        "adform.net",
        "pubmatic.com",
        "rubiconproject.com",
        "openx.net",
        "criteo.com",
        "smartadserver.com",
        "teads.tv",
        "spotxchange.com",
        "mc.yandex.ru",
        "scorecardresearch.com",
        "quantserve.com",
        "hotjar.com",
        "clarity.ms",
        "amplitude.com",
        "mixpanel.com",
        "appsflyer.com",
        "branch.io"
    )

    private val BLOCKED_URL_PATTERNS = listOf(
        "/ads/",
        "/adserver",
        "/ad_server",
        "/popunder",
        "popunder.",
        "clickunder",
        "vast.xml",
        "/vast/",
        "preroll",
        "midroll",
        "postroll",
        "pop.js",
        "popup.js",
        "ads.js",
        "adservice.",
        "pagead/",
        "syndication.",
        "doubleclick",
        "adsystem",
        "outstream",
        "interstitial",
        "adtag",
        "ad_tag",
        "ima3.js",
        "vmap",
        "catfish",
        "casino",
        "betting",
        "1xbet",
        "88bet",
        "789bet",
        "kubet",
        "jun88",
        "hi88",
        "shbet",
        "f8bet",
        "mb66",
        "new88",
        "adbanner",
        "camwidget",
        "livecam",
        "poptraff",
        "underpop",
        "/banners/",
        "banner_"
    )

    private val CAM_WIDGET_DOMAINS = listOf(
        "chaturbate.com",
        "stripchat.com",
        "bongacams.com",
        "livejasmin.com",
        "cam4.com",
        "camsoda.com",
        "jerkmate.com",
        "flirt4free.com",
        "streamate.com",
        "imlive.com"
    )

    private val BLOCKED_SCHEMES = setOf(
        "intent",
        "market",
        "itms-apps",
        "itms-appss",
        "tel",
        "sms",
        "tg",
        "whatsapp",
        "fb",
        "line",
        "weixin"
    )

    private val SUSPICIOUS_REDIRECT_TOKENS = listOf(
        "popunder",
        "clickadu",
        "adsterra",
        "exoclick",
        "juicyads",
        "propeller",
        "tsyndicate",
        "hilltopads",
        "aff_id=",
        "offer_id=",
        ".apk"
    )

    fun isAdOrTracker(url: String): Boolean {
        if (url.isBlank() || url.startsWith("data:") || url.startsWith("about:") || url.startsWith("blob:")) {
            return false
        }
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        val host = uri.host?.lowercase() ?: return false

        // O(labels) host suffix match against Dynamic Community Filter Lists (ABPVN + AdList)
        if (DynamicAdFilterManager.isBlockedHost(host)) {
            return true
        }

        // O(labels) host suffix match against AD_DOMAINS
        var currentHost = host
        while (currentHost.isNotEmpty()) {
            if (AD_DOMAINS.contains(currentHost)) {
                return true
            }
            val dotIndex = currentHost.indexOf('.')
            if (dotIndex < 0) break
            currentHost = currentHost.substring(dotIndex + 1)
        }

        val lowerUrl = url.lowercase()
        val path = uri.path?.lowercase().orEmpty()

        // Allow direct video stream chunks unless explicitly marked as VAST/preroll ads
        val isMediaSegment = path.endsWith(".mp4") ||
            path.endsWith(".m3u8") ||
            path.endsWith(".ts") ||
            path.endsWith(".m4s") ||
            path.endsWith(".mpd") ||
            path.endsWith(".webm")
        if (isMediaSegment) {
            return lowerUrl.contains("preroll") || lowerUrl.contains("vast") || lowerUrl.contains("/ads/")
        }

        return BLOCKED_URL_PATTERNS.any { pattern -> lowerUrl.contains(pattern) }
    }

    fun isCrossDomainCamOrAdWidget(requestUrl: String, pageUrl: String): Boolean {
        if (requestUrl.isBlank() || pageUrl.isBlank()) return false
        val reqHost = runCatching { Uri.parse(requestUrl).host?.lowercase() }.getOrNull() ?: return false
        val pageBase = extractBaseDomain(pageUrl)
        val reqBase = extractBaseDomain(requestUrl)
        if (pageBase.isBlank() || reqBase.isBlank() || pageBase == reqBase) return false
        return CAM_WIDGET_DOMAINS.any { cam -> reqHost == cam || reqHost.endsWith(".$cam") }
    }

    fun isVastOrPrerollRequest(url: String): Boolean {
        if (url.isBlank() || url.startsWith("data:") || url.startsWith("about:") || url.startsWith("blob:")) {
            return false
        }
        val lower = url.lowercase()
        val path = runCatching { Uri.parse(url).path?.lowercase() }.getOrNull().orEmpty()
        val isMediaChunk = path.endsWith(".mp4") ||
            path.endsWith(".m3u8") ||
            path.endsWith(".ts") ||
            path.endsWith(".m4s") ||
            path.endsWith(".mpd") ||
            path.endsWith(".webm")
        if (isMediaChunk) return false

        return lower.contains("vast") ||
            lower.contains("vmap") ||
            lower.contains("preroll") ||
            lower.contains("midroll") ||
            lower.contains("postroll") ||
            lower.contains("adtag") ||
            lower.contains("ad_tag") ||
            lower.contains("ads.xml") ||
            lower.contains("imasdk.googleapis.com")
    }

    fun detectVideoStreamType(url: String): String? {
        if (url.isBlank() || url.startsWith("data:") || url.startsWith("about:") || url.startsWith("blob:")) {
            return null
        }
        if (isAdOrTracker(url) || isVastOrPrerollRequest(url)) {
            return null
        }
        val lower = url.lowercase()
        val path = runCatching { Uri.parse(url).path?.lowercase() }.getOrNull().orEmpty()
        return when {
            path.endsWith(".m3u8") || lower.contains(".m3u8?") -> "HLS .m3u8"
            path.endsWith(".mpd") || lower.contains(".mpd?") -> "DASH .mpd"
            path.endsWith(".mp4") || lower.contains(".mp4?") -> "MP4"
            path.endsWith(".webm") || lower.contains(".webm?") -> "WEBM"
            path.endsWith(".mkv") || lower.contains(".mkv?") -> "MKV"
            lower.contains("videoplayback") -> "STREAM"
            else -> null
        }
    }

    fun isBlockedScheme(url: String): Boolean {
        val scheme = runCatching { Uri.parse(url).scheme?.lowercase() }.getOrNull() ?: return false
        return BLOCKED_SCHEMES.contains(scheme)
    }

    fun isSuspiciousRedirect(
        currentUrl: String,
        targetUrl: String,
        strictTabLock: Boolean,
        hasUserGesture: Boolean
    ): Boolean {
        if (isBlockedScheme(targetUrl)) return true
        if (isAdOrTracker(targetUrl)) return true

        val lowerTarget = targetUrl.lowercase()
        return SUSPICIOUS_REDIRECT_TOKENS.any { lowerTarget.contains(it) }
    }

    fun extractBaseDomain(url: String): String {
        val host = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull() ?: return ""
        val parts = host.split('.').filter { it.isNotBlank() }
        return if (parts.size >= 2) {
            "${parts[parts.size - 2]}.${parts[parts.size - 1]}"
        } else {
            host
        }
    }

    private fun isDifferentBaseDomain(currentUrl: String, targetUrl: String): Boolean {
        if (currentUrl.isBlank() || currentUrl.startsWith("about:")) return false
        val currentBase = extractBaseDomain(currentUrl)
        val targetBase = extractBaseDomain(targetUrl)
        if (currentBase.isEmpty() || targetBase.isEmpty()) return false
        return currentBase != targetBase
    }

    fun createEmptyResponse(): WebResourceResponse {
        return WebResourceResponse(
            "text/plain",
            "utf-8",
            200,
            "OK",
            mapOf(
                "Access-Control-Allow-Origin" to "*",
                "Cache-Control" to "no-store"
            ),
            ByteArrayInputStream(ByteArray(0))
        )
    }

    fun createEmptyVastResponse(): WebResourceResponse {
        val emptyVast = """<?xml version="1.0" encoding="UTF-8"?><VAST version="3.0"/>"""
        return WebResourceResponse(
            "application/xml",
            "utf-8",
            200,
            "OK",
            mapOf(
                "Access-Control-Allow-Origin" to "*",
                "Cache-Control" to "no-store"
            ),
            ByteArrayInputStream(emptyVast.toByteArray(Charsets.UTF_8))
        )
    }

    fun buildBoostScript(
        strictTabLock: Boolean,
        adBlockEnabled: Boolean,
        sharpLevel: Int = 1,
        backgroundPlay: Boolean = true
    ): String {
        val blockPopupsFlag = if (strictTabLock) "true" else "false"
        val blockAdsFlag = if (adBlockEnabled) "true" else "false"
        val bgPlayFlag = if (backgroundPlay) "true" else "false"
        return """
            (function() {
                try {
                    if (typeof window.__xbSharpLevel === 'undefined') {
                        window.__xbSharpLevel = $sharpLevel;
                    }
                    window.__xbBgPlay = $bgPlayFlag;

                    // Background Play Lock: keep audio/video playing when screen turns off or app backgrounds
                    if ($bgPlayFlag && !window.__xbVisibilityLocked) {
                        window.__xbVisibilityLocked = true;
                        try {
                            Object.defineProperty(document, 'hidden', { get: function() { return false; }, configurable: true });
                            Object.defineProperty(document, 'webkitHidden', { get: function() { return false; }, configurable: true });
                            Object.defineProperty(document, 'visibilityState', { get: function() { return 'visible'; }, configurable: true });
                        } catch (e) {}
                        ['visibilitychange', 'webkitvisibilitychange', 'pagehide'].forEach(function(evtName) {
                            window.addEventListener(evtName, function(e) {
                                if (window.__xbBgPlay) {
                                    e.stopImmediatePropagation();
                                }
                            }, true);
                            document.addEventListener(evtName, function(e) {
                                if (window.__xbBgPlay) {
                                    e.stopImmediatePropagation();
                                }
                            }, true);
                        });
                    }

                    // Anti-Fingerprinting Shield & Beacon Blocker
                    try {
                        if (!window.__xbPrivacyShielded) {
                            window.__xbPrivacyShielded = true;
                            try {
                                Object.defineProperty(navigator, 'hardwareConcurrency', { get: function() { return 8; }, configurable: true });
                                Object.defineProperty(navigator, 'deviceMemory', { get: function() { return 8; }, configurable: true });
                            } catch (e) {}
                            if (navigator.sendBeacon) {
                                var origBeacon = navigator.sendBeacon.bind(navigator);
                                navigator.sendBeacon = function(u, data) {
                                    if (typeof u === 'string' && isAdUrl(u)) return true;
                                    return origBeacon(u, data);
                                };
                            }
                        }
                    } catch (e) {}

                    // Deep Network Hook (fetch & XHR) for hidden .m3u8 / .mpd / .mp4 streams
                    try {
                        if (!window.__xbNetHooked) {
                            window.__xbNetHooked = true;
                            function __xbReportNetStream(urlStr) {
                                if (!urlStr || typeof urlStr !== 'string') return;
                                var low = urlStr.toLowerCase();
                                if (isAdUrl(low) || low.indexOf('preroll') !== -1 || low.indexOf('vast') !== -1) return;
                                var kind = null;
                                if (low.indexOf('.m3u8') !== -1) kind = 'HLS (Hook)';
                                else if (low.indexOf('.mpd') !== -1) kind = 'DASH (Hook)';
                                else if (low.indexOf('.mp4') !== -1 && low.indexOf('preview.mp4') === -1) kind = 'MP4 (Hook)';
                                if (kind && window.AndroidVideoBridge && window.AndroidVideoBridge.onStreamVariantDetected) {
                                    window.AndroidVideoBridge.onStreamVariantDetected(urlStr, kind);
                                }
                            }
                            if (window.fetch) {
                                var origFetch = window.fetch;
                                window.fetch = function(input, init) {
                                    try {
                                        var reqUrl = (typeof input === 'string') ? input : (input && input.url);
                                        __xbReportNetStream(reqUrl);
                                    } catch (e) {}
                                    return origFetch.apply(this, arguments);
                                };
                            }
                            if (window.XMLHttpRequest) {
                                var origOpen = XMLHttpRequest.prototype.open;
                                XMLHttpRequest.prototype.open = function(method, url) {
                                    try { __xbReportNetStream(url); } catch (e) {}
                                    return origOpen.apply(this, arguments);
                                };
                            }
                        }
                    } catch (e) {}

                    // Boost navigator.connection so adaptive HLS/DASH players pick max HD/4K quality
                    try {
                        if (navigator.connection && !window.__xbConnBoosted) {
                            window.__xbConnBoosted = true;
                            Object.defineProperty(navigator, 'connection', {
                                get: function() {
                                    return {
                                        effectiveType: '4g',
                                        downlink: 100,
                                        rtt: 10,
                                        saveData: false,
                                        type: 'wifi'
                                    };
                                },
                                configurable: true
                            });
                        }
                    } catch (e) {}

                    // Allow focal pinch-to-zoom up to 8.0x across viewport
                    try {
                        var vp = document.querySelector('meta[name="viewport"]');
                        if (vp) {
                            var c = vp.getAttribute('content') || '';
                            if (c.indexOf('user-scalable=no') !== -1 || c.indexOf('maximum-scale=1') !== -1) {
                                vp.setAttribute('content', 'width=device-width, initial-scale=1.0, maximum-scale=8.0, user-scalable=yes');
                            }
                        }
                    } catch (e) {}

                    function isAdUrl(href) {
                        var h = (href || '').toLowerCase();
                        if (!h) return false;
                        return h.indexOf('exoclick') !== -1 ||
                            h.indexOf('juicyads') !== -1 ||
                            h.indexOf('popads') !== -1 ||
                            h.indexOf('popcash') !== -1 ||
                            h.indexOf('propeller') !== -1 ||
                            h.indexOf('adsterra') !== -1 ||
                            h.indexOf('clickadu') !== -1 ||
                            h.indexOf('tsyndicate') !== -1 ||
                            h.indexOf('hilltopads') !== -1 ||
                            h.indexOf('doubleclick') !== -1 ||
                            h.indexOf('popunder') !== -1;
                    }

                    if ($blockPopupsFlag && !window.__xbPopupGuarded) {
                        window.__xbPopupGuarded = true;
                        window.open = function(url) {
                            var target = (typeof url === 'string') ? url.trim() : '';
                            if (target && target !== 'about:blank' && !isAdUrl(target)) {
                                window.location.assign(target);
                                return window;
                            }
                            if (window.AndroidVideoBridge) {
                                window.AndroidVideoBridge.onPopupBlocked();
                            }
                            return null;
                        };

                        // Neutralize known pop-under global libraries
                        ['BetterJsPop', 'popMagic', 'exoJsPop', '_pop', 'PopAds', 'puShown'].forEach(function(prop) {
                            try {
                                Object.defineProperty(window, prop, {
                                    get: function() { return function() { return null; }; },
                                    set: function() {},
                                    configurable: true
                                });
                            } catch (e) {}
                        });

                        // Block sneaky pop-under click/touch listeners on document/window/body
                        var origAddEvt = EventTarget.prototype.addEventListener;
                        EventTarget.prototype.addEventListener = function(type, listener, options) {
                            try {
                                var isTrapTarget = (this === window || this === document || this === document.documentElement || this === document.body);
                                var isPointerEvt = (type === 'click' || type === 'touchstart' || type === 'touchend' || type === 'mousedown' || type === 'pointerdown');
                                if (isTrapTarget && isPointerEvt && typeof listener === 'function') {
                                    var src = Function.prototype.toString.call(listener);
                                    if (src.indexOf('popunder') !== -1 || src.indexOf('popMagic') !== -1 || src.indexOf('BetterJsPop') !== -1 || src.indexOf('exoJsPop') !== -1 || src.indexOf('initPop') !== -1) {
                                        if (window.AndroidVideoBridge) {
                                            window.AndroidVideoBridge.onPopupBlocked();
                                        }
                                        return;
                                    }
                                }
                            } catch (e) {}
                            return origAddEvt.call(this, type, listener, options);
                        };

                        // Block programmatic anchor .click() redirecting only to ad/popunder traps
                        var origAnchorClick = HTMLAnchorElement.prototype.click;
                        HTMLAnchorElement.prototype.click = function() {
                            try {
                                var href = (this.href || '').toLowerCase();
                                if (isAdUrl(href)) {
                                    if (window.AndroidVideoBridge) {
                                        window.AndroidVideoBridge.onPopupBlocked();
                                    }
                                    return;
                                }
                            } catch (e) {}
                            return origAnchorClick.apply(this, arguments);
                        };
                    }

                    if ($blockAdsFlag && !document.getElementById('__xb_adblock_css')) {
                        var style = document.createElement('style');
                        style.id = '__xb_adblock_css';
                        style.textContent = [
                            'ins.adsbygoogle, [id^="ad_"], [id^="ads_"], [class*="popunder"]:not(.ignore-popunder):not(#video-player-bg),',
                            '[class*="ad-banner"], [class*="ad_banner"], [class*="banner-ad"],',
                            '[class*="catfish"], [id*="catfish"], [class*="float-ad"], [class*="sticky-ad"], [class*="banner_gif"],',
                            'a[target="_blank"] > img[src*=".gif"], a[target="_blank"] > img[src*=".webp"][width="320"],',
                            'iframe[src*="exoclick"], iframe[src*="juicyads"], iframe[src*="trafficjunky"],',
                            'iframe[src*="adsterra"], iframe[src*="popads"], iframe[src*="doubleclick"], iframe[src*="clickadu"],',
                            'ytm-app-banner, ytm-mealbar-promo-renderer, [class*="DivOpenAppBanner"], [class*="OpenApp"],',
                            '[data-e2e="open-in-app"], [data-sigil*="m-promo"], [id*="m_login_notice"],',
                            'shreddit-experience-tree, xpromo-app-selector, [class*="app-promo"], [class*="open-in-app"],',
                            '#video-ad, .video-ad, #ad-footer, .ad-footer, .ad-support, .sponsor-bottom,',
                            '.remove-ads, .videoad-title, .player-ad-layer, #taboola-below-video-thumbnails,',
                            'a[href*="bet"] > img[src*=".gif"], a[href*="casino"] > img, a[href*="88"] > img[src*=".gif"],',
                            'a[href*="bet"] > img[src*=".webp"], [class*="sponsor-"], [id*="sponsor-"]',
                            '{ display: none !important; visibility: hidden !important; pointer-events: none !important; }'
                        ].join(' ');
                        (document.head || document.documentElement).appendChild(style);
                    }

                    // Build SVG GPU filters via pure createElementNS (100% CSP TrustedHTML compliant — ZERO innerHTML!).
                    // Never breaks on YouTube/Google TrustedHTML policies, and never applies url(#...) unless the filter node exists.
                    window.__xbEnsureSharpSvg = function(targetDoc) {
                        var doc = targetDoc || document;
                        if (!doc) return false;
                        if (doc.getElementById('__xb_sharp_svg')) return true;
                        try {
                            var svgNs = 'http://www.w3.org/2000/svg';
                            var svg = doc.createElementNS(svgNs, 'svg');
                            svg.setAttribute('id', '__xb_sharp_svg');
                            svg.setAttribute('width', '0');
                            svg.setAttribute('height', '0');
                            svg.style.cssText = 'position:absolute;width:0;height:0;overflow:hidden;pointer-events:none;';
                            var defs = doc.createElementNS(svgNs, 'defs');

                            function makeFilter(id, kernel, sat, slope, intercept, colorMatrix) {
                                var f = doc.createElementNS(svgNs, 'filter');
                                f.setAttribute('id', id);
                                f.setAttribute('color-interpolation-filters', 'sRGB');
                                if (kernel) {
                                    var cm = doc.createElementNS(svgNs, 'feConvolveMatrix');
                                    cm.setAttribute('order', '3');
                                    cm.setAttribute('kernelMatrix', kernel);
                                    cm.setAttribute('edgeMode', 'duplicate');
                                    cm.setAttribute('preserveAlpha', 'true');
                                    f.appendChild(cm);
                                }
                                if (colorMatrix) {
                                    var mx = doc.createElementNS(svgNs, 'feColorMatrix');
                                    mx.setAttribute('type', 'matrix');
                                    mx.setAttribute('values', colorMatrix);
                                    f.appendChild(mx);
                                } else if (sat !== null && sat !== undefined) {
                                    var cs = doc.createElementNS(svgNs, 'feColorMatrix');
                                    cs.setAttribute('type', 'saturate');
                                    cs.setAttribute('values', String(sat));
                                    f.appendChild(cs);
                                }
                                if (slope !== null && slope !== undefined) {
                                    var ct = doc.createElementNS(svgNs, 'feComponentTransfer');
                                    ['feFuncR', 'feFuncG', 'feFuncB'].forEach(function(tag) {
                                        var fn = doc.createElementNS(svgNs, tag);
                                        fn.setAttribute('type', 'linear');
                                        fn.setAttribute('slope', String(slope));
                                        fn.setAttribute('intercept', String(intercept || 0));
                                        ct.appendChild(fn);
                                    });
                                    f.appendChild(ct);
                                }
                                defs.appendChild(f);
                            }

                            makeFilter('__xb_sharp_hd', '0 -0.09 0 -0.09 1.36 -0.09 0 -0.09 0', 1.05, 1.03, -0.01, null);
                            makeFilter('__xb_sharp_4k', '0 -0.16 0 -0.16 1.64 -0.16 0 -0.16 0', 1.11, 1.06, -0.02, null);
                            makeFilter('__xb_color_vivid', null, 1.16, 1.05, -0.015, null);
                            makeFilter('__xb_color_warm', null, null, null, null, '1.06 0.04 0 0 0  0.02 1.02 0 0 0  0 0 0.90 0 0  0 0 0 1 0');
                            makeFilter('__xb_color_night', null, null, null, null, '0.90 0 0 0 0  0 0.86 0 0 0  0 0 0.78 0 0  0 0 0 1 0');
                            makeFilter('__xb_color_bw', null, 0, 1.08, -0.02, null);

                            svg.appendChild(defs);
                            var host = doc.body || doc.documentElement;
                            if (!host) return false;
                            host.appendChild(svg);
                            return !!doc.getElementById('__xb_sharp_svg');
                        } catch (e) {
                            return false;
                        }
                    };
                    window.__xbEnsureSharpSvg(document);

                    window.__xbColorPreset = window.__xbColorPreset || 'natural';

                    window.__xbApplySharpness = function(v) {
                        if (!v || !v.style) return;
                        var lvl = window.__xbSharpLevel || 0;
                        var preset = window.__xbColorPreset || 'natural';
                        var hasNightInvert = !!(document.getElementById('__xb_night_mode_css') || window.__xbNightInvertActive);
                        // Never force will-change:filter on <video>
                        v.style.removeProperty('will-change');
                        if (lvl === 0 && preset === 'natural' && !hasNightInvert) {
                            v.style.removeProperty('filter');
                            v.style.removeProperty('image-rendering');
                            return;
                        }
                        var targetDoc = v.ownerDocument || document;
                        window.__xbEnsureSharpSvg(targetDoc);
                        var hasSvgId = function(id) { return !!(targetDoc && targetDoc.getElementById(id)); };
                        var filters = [];
                        if (hasNightInvert) {
                            filters.push('invert(1) hue-rotate(180deg)');
                        }
                        if (lvl === 2) {
                            if (hasSvgId('__xb_sharp_4k')) filters.push('url(#__xb_sharp_4k)');
                            else filters.push('contrast(1.06) saturate(1.10) brightness(1.01)');
                        } else if (lvl === 1) {
                            if (hasSvgId('__xb_sharp_hd')) filters.push('url(#__xb_sharp_hd)');
                            else filters.push('contrast(1.03) saturate(1.05)');
                        }
                        if (preset === 'vivid') {
                            if (hasSvgId('__xb_color_vivid')) filters.push('url(#__xb_color_vivid)');
                            else filters.push('contrast(1.05) saturate(1.16)');
                        } else if (preset === 'warm') {
                            if (hasSvgId('__xb_color_warm')) filters.push('url(#__xb_color_warm)');
                            else filters.push('sepia(0.14) saturate(1.10)');
                        } else if (preset === 'night') {
                            if (hasSvgId('__xb_color_night')) filters.push('url(#__xb_color_night)');
                            else filters.push('brightness(0.86) contrast(0.96)');
                        } else if (preset === 'bw') {
                            if (hasSvgId('__xb_color_bw')) filters.push('url(#__xb_color_bw)');
                            else filters.push('grayscale(1) contrast(1.08)');
                        }
                        if (filters.length > 0) {
                            v.style.filter = filters.join(' ');
                        } else {
                            v.style.removeProperty('filter');
                        }
                    };

                    window.__xbSetColorPreset = function(preset) {
                        window.__xbColorPreset = preset || 'natural';
                        window.__xbCollectVideos().forEach(window.__xbApplySharpness);
                    };

                    window.__xbJumpPercent = function(pct) {
                        var videos = window.__xbCollectVideos();
                        var primary = null;
                        for (var i = 0; i < videos.length; i++) {
                            if (!primary || !videos[i].paused || videos[i].readyState > primary.readyState) primary = videos[i];
                        }
                        if (!primary || !primary.duration || !isFinite(primary.duration)) return false;
                        primary.currentTime = Math.max(0, Math.min(primary.duration - 1, (primary.duration * pct) / 100));
                        return true;
                    };

                    window.__xbCollectVideos = function() {
                        var list = [];
                        function gather(doc) {
                            if (!doc) return;
                            try {
                                doc.querySelectorAll('video').forEach(function(v) { list.push(v); });
                                doc.querySelectorAll('iframe').forEach(function(fr) {
                                    try {
                                        if (fr.contentDocument) gather(fr.contentDocument);
                                    } catch (e) {}
                                });
                            } catch (e) {}
                        }
                        gather(document);
                        return list;
                    };

                    window.__xbSetSharpMode = function(lvl) {
                        window.__xbSharpLevel = lvl;
                        window.__xbCollectVideos().forEach(window.__xbApplySharpness);
                    };

                    function showFocalReticle(x, y, scale, visible) {
                        var reticle = document.getElementById('__xb_focal_reticle');
                        if (!reticle) {
                            reticle = document.createElement('div');
                            reticle.id = '__xb_focal_reticle';
                            reticle.style.cssText = 'position:fixed;width:62px;height:62px;margin-left:-31px;margin-top:-31px;border-radius:50%;border:2px solid #00E5FF;box-shadow:0 0 14px rgba(0,229,255,0.65),inset 0 0 8px rgba(0,229,255,0.28);pointer-events:none;z-index:2147483647;opacity:0;transition:opacity 0.16s ease;';
                            var vLine = document.createElement('div');
                            vLine.style.cssText = 'position:absolute;left:50%;top:10px;bottom:10px;width:1.5px;margin-left:-0.75px;background:rgba(0,229,255,0.85);';
                            var hLine = document.createElement('div');
                            hLine.style.cssText = 'position:absolute;top:50%;left:10px;right:10px;height:1.5px;margin-top:-0.75px;background:rgba(0,229,255,0.85);';
                            var txtEl = document.createElement('div');
                            txtEl.id = '__xb_reticle_txt';
                            txtEl.style.cssText = 'position:absolute;left:50%;top:-24px;transform:translateX(-50%);background:rgba(6,7,11,0.9);color:#00E5FF;border:1px solid rgba(0,229,255,0.55);border-radius:10px;padding:2px 7px;font-family:sans-serif;font-size:11px;font-weight:700;white-space:nowrap;';
                            txtEl.textContent = '1.0x';
                            reticle.appendChild(vLine);
                            reticle.appendChild(hLine);
                            reticle.appendChild(txtEl);
                            (document.body || document.documentElement).appendChild(reticle);
                        }
                        var label = document.getElementById('__xb_reticle_txt');
                        if (label) {
                            label.textContent = scale.toFixed(1) + 'x';
                        }
                        reticle.style.left = x + 'px';
                        reticle.style.top = y + 'px';
                        reticle.style.opacity = visible ? '1' : '0';
                        clearTimeout(window.__xbReticleTimer);
                        if (visible) {
                            window.__xbReticleTimer = setTimeout(function() {
                                reticle.style.opacity = '0';
                            }, 900);
                        }
                    }

                    function showZoomToast(scale) {
                        var toast = document.getElementById('__xb_zoom_badge');
                        if (!toast) {
                            toast = document.createElement('div');
                            toast.id = '__xb_zoom_badge';
                            toast.style.cssText = 'position:fixed;top:14px;left:50%;transform:translateX(-50%);z-index:2147483647;background:rgba(16,19,28,0.88);color:#00E5FF;border:1px solid rgba(0,229,255,0.55);border-radius:16px;padding:6px 14px;font-family:sans-serif;font-size:12px;font-weight:700;pointer-events:none;transition:opacity 0.2s;';
                            (document.body || document.documentElement).appendChild(toast);
                        }
                        toast.textContent = scale <= 1.02
                            ? '🔍 Zoom 1.0x (Chuẩn)'
                            : '🔍 Tiêu điểm ' + scale.toFixed(1) + 'x • Chạm đúp để đặt lại';
                        toast.style.opacity = '1';
                        clearTimeout(window.__xbZoomToastTimer);
                        window.__xbZoomToastTimer = setTimeout(function() {
                            toast.style.opacity = '0';
                        }, 1300);
                    }

                    window.__xbMirrored = window.__xbMirrored || false;
                    window.__xbFitMode = window.__xbFitMode || 'contain';
                    window.__xbLoopA = (typeof window.__xbLoopA === 'number') ? window.__xbLoopA : -1;
                    window.__xbLoopB = (typeof window.__xbLoopB === 'number') ? window.__xbLoopB : -1;

                    window.__xbSetFitMode = function(mode) {
                        window.__xbFitMode = mode || 'contain';
                        window.__xbCollectVideos().forEach(function(v) {
                            v.style.objectFit = window.__xbFitMode;
                        });
                    };

                    window.__xbSetMirror = function(mirrored) {
                        window.__xbMirrored = !!mirrored;
                        window.__xbCollectVideos().forEach(function(v) {
                            if (v.__xbZoom) applyVideoTransform(v, false, false);
                            else v.style.transform = window.__xbMirrored ? 'scaleX(-1)' : '';
                        });
                    };

                    window.__xbSetLoop = function(a, b) {
                        window.__xbLoopA = a;
                        window.__xbLoopB = b;
                    };

                    function showSwipeSeekToast(v, deltaSec) {
                        var toast = document.getElementById('__xb_zoom_badge');
                        if (!toast) {
                            toast = document.createElement('div');
                            toast.id = '__xb_zoom_badge';
                            toast.style.cssText = 'position:fixed;top:14px;left:50%;transform:translateX(-50%);z-index:2147483647;background:rgba(16,19,28,0.88);color:#00E5FF;border:1px solid rgba(0,229,255,0.55);border-radius:16px;padding:6px 14px;font-family:sans-serif;font-size:12px;font-weight:700;pointer-events:none;transition:opacity 0.2s;';
                            (document.body || document.documentElement).appendChild(toast);
                        }
                        var cur = Math.floor(v.currentTime || 0);
                        var dur = Math.floor(v.duration || 0);
                        var target = Math.max(0, cur + deltaSec);
                        if (dur > 0) target = Math.min(dur, target);
                        var m = Math.floor(target / 60);
                        var s = target % 60;
                        var timeStr = (m < 10 ? '0' : '') + m + ':' + (s < 10 ? '0' : '') + s;
                        toast.textContent = (deltaSec >= 0 ? '⏩ +' : '⏪ ') + deltaSec + 's → ' + timeStr;
                        toast.style.opacity = '1';
                        clearTimeout(window.__xbZoomToastTimer);
                        window.__xbZoomToastTimer = setTimeout(function() {
                            toast.style.opacity = '0';
                        }, 1100);
                    }

                    function applyVideoTransform(v, showBadge, smooth) {
                        var z = v.__xbZoom;
                        if (!z) return;
                        v.style.transition = smooth ? 'transform 0.18s cubic-bezier(0.22, 1, 0.36, 1)' : 'none';
                        if (window.__xbFitMode) v.style.objectFit = window.__xbFitMode;
                        var flipX = window.__xbMirrored ? -1 : 1;
                        if (z.scale <= 1.02) {
                            z.scale = 1.0;
                            z.tx = 0;
                            z.ty = 0;
                            v.style.transform = flipX < 0 ? 'scaleX(-1)' : '';
                            v.style.touchAction = 'pan-y';
                        } else {
                            var baseW = v.clientWidth || 320;
                            var baseH = v.clientHeight || 180;
                            var maxTx = (baseW * (z.scale - 1)) / 2;
                            var maxTy = (baseH * (z.scale - 1)) / 2;
                            z.tx = Math.max(-maxTx, Math.min(maxTx, z.tx));
                            z.ty = Math.max(-maxTy, Math.min(maxTy, z.ty));
                            v.style.transformOrigin = 'center center';
                            var sx = z.scale * flipX;
                            v.style.transform = 'translate3d(' + z.tx.toFixed(1) + 'px,' + z.ty.toFixed(1) + 'px,0) scale(' + sx.toFixed(3) + ',' + z.scale.toFixed(3) + ')';
                            v.style.touchAction = 'none';
                        }
                        if (showBadge) showZoomToast(z.scale);
                        if (window.AndroidVideoBridge && window.AndroidVideoBridge.onVideoZoomChanged) {
                            window.AndroidVideoBridge.onVideoZoomChanged(z.scale);
                        }
                    }

                    function showHold2xBadge(show) {
                        var badge = document.getElementById('__xb_hold2x_badge');
                        if (!badge) {
                            badge = document.createElement('div');
                            badge.id = '__xb_hold2x_badge';
                            badge.style.cssText = 'position:fixed;top:16px;left:50%;transform:translateX(-50%);z-index:2147483647;background:rgba(255,46,84,0.92);color:#FFFFFF;border-radius:16px;padding:6px 14px;font-family:sans-serif;font-size:12px;font-weight:800;pointer-events:none;opacity:0;transition:opacity 0.15s;';
                            badge.textContent = '⏩ Đang giữ 2.0x';
                            (document.body || document.documentElement).appendChild(badge);
                        }
                        badge.style.opacity = show ? '1' : '0';
                    }

                    function attachPinchZoom(v) {
                        var touchHost = (v.closest && v.closest('#movie_player, .html5-video-player, #html5video, #player, .video-player, .player-wrapper')) || v.parentElement || v;
                        if (v.__xbPinchBound && touchHost.__xbHostBound) return;
                        v.__xbPinchBound = true;
                        touchHost.__xbHostBound = true;
                        touchHost.__xbTargetVideo = v;
                        v.__xbZoom = {
                            scale: 1.0, tx: 0, ty: 0,
                            pinching: false, panning: false,
                            holding2x: false, prevRate: 1.0, holdTimer: null,
                            swipeMode: null, swipeStartX: 0, swipeStartY: 0, swipeLastY: 0,
                            startDist: 0, startScale: 1.0,
                            startMidX: 0, startMidY: 0,
                            baseCx: 0, baseCy: 0,
                            f0x: 0, f0y: 0,
                            startTx: 0, startTy: 0,
                            panStartX: 0, panStartY: 0,
                            lastTap: 0
                        };
                        // CRITICAL: Never set overflow:hidden on zero-height wrappers like YouTube's .html5-video-container
                        // (clips the absolute-positioned <video> to 0px height = black screen with audio!).
                        var parent = v.parentElement;
                        if (parent && parent.classList && parent.classList.contains('html5-video-container')) {
                            if (parent.style.overflow === 'hidden') {
                                parent.style.removeProperty('overflow');
                            }
                        } else if (touchHost && touchHost !== v) {
                            var vr = v.getBoundingClientRect();
                            var tr = touchHost.getBoundingClientRect();
                            var hasFullBox = tr.width >= Math.max(120, vr.width * 0.9) && tr.height >= Math.max(80, vr.height * 0.9);
                            if (hasFullBox) {
                                var tStyle = window.getComputedStyle(touchHost);
                                if (tStyle.overflow !== 'hidden') {
                                    touchHost.style.overflow = 'hidden';
                                }
                            }
                        }

                        function dist2(t0, t1) {
                            return Math.hypot(t1.clientX - t0.clientX, t1.clientY - t0.clientY);
                        }

                        function getUnscaledCenter(el, z) {
                            var r = el.getBoundingClientRect();
                            return {
                                cx: (r.left + r.width / 2) - z.tx,
                                cy: (r.top + r.height / 2) - z.ty
                            };
                        }

                        function isControlTouch(e, hr) {
                            var tapY = e.touches[0].clientY;
                            if (hr && hr.height > 110 && tapY > (hr.bottom - 52)) {
                                return true;
                            }
                            var t = e.target;
                            if (t && t.closest && t.closest('button, a, input, [role="button"], .buttons, .progress-bar-container, .video-controls, .xv-player-bar, .big-buttons, .big-button, .buttons-bar, .settings-menu, .quality-btn')) {
                                return true;
                            }
                            return false;
                        }

                        function cancelHold2x(z) {
                            var targetV = touchHost.__xbTargetVideo || v;
                            if (z.holdTimer) {
                                clearTimeout(z.holdTimer);
                                z.holdTimer = null;
                            }
                            if (z.holding2x) {
                                z.holding2x = false;
                                targetV.playbackRate = z.prevRate || 1.0;
                                showHold2xBadge(false);
                            }
                        }

                        touchHost.addEventListener('touchstart', function(e) {
                            var targetV = touchHost.__xbTargetVideo || v;
                            var z = targetV.__xbZoom;
                            if (!z) return;
                            if (e.touches.length === 2) {
                                cancelHold2x(z);
                                z.swipeMode = null;
                                z.pinching = true;
                                z.panning = false;
                                z.startDist = Math.max(10, dist2(e.touches[0], e.touches[1]));
                                z.startScale = z.scale;
                                z.startMidX = (e.touches[0].clientX + e.touches[1].clientX) / 2;
                                z.startMidY = (e.touches[0].clientY + e.touches[1].clientY) / 2;
                                var center = getUnscaledCenter(targetV, z);
                                z.baseCx = center.cx;
                                z.baseCy = center.cy;
                                z.f0x = z.startMidX - z.baseCx;
                                z.f0y = z.startMidY - z.baseCy;
                                z.startTx = z.tx;
                                z.startTy = z.ty;
                                showFocalReticle(z.startMidX, z.startMidY, z.scale, true);
                                e.preventDefault();
                                e.stopPropagation();
                            } else if (e.touches.length === 1) {
                                var hr = touchHost.getBoundingClientRect();
                                if (z.scale <= 1.05 && isControlTouch(e, hr)) {
                                    z.swipeMode = null;
                                    return;
                                }
                                var now = Date.now();
                                var tapX = e.touches[0].clientX;
                                var tapY = e.touches[0].clientY;
                                z.swipeMode = null;
                                z.swipeStartX = tapX;
                                z.swipeStartY = tapY;
                                z.swipeLastY = tapY;

                                if ((now - z.lastTap) < 280) {
                                    cancelHold2x(z);
                                    if (z.scale > 1.05) {
                                        z.scale = 1.0;
                                        z.tx = 0;
                                        z.ty = 0;
                                    } else {
                                        var center = getUnscaledCenter(targetV, z);
                                        var targetScale = 2.5;
                                        z.scale = targetScale;
                                        z.tx = -(targetScale - 1.0) * (tapX - center.cx);
                                        z.ty = -(targetScale - 1.0) * (tapY - center.cy);
                                        showFocalReticle(tapX, tapY, z.scale, true);
                                    }
                                    applyVideoTransform(targetV, true, true);
                                    z.lastTap = 0;
                                    e.preventDefault();
                                    e.stopPropagation();
                                    return;
                                }
                                z.lastTap = now;
                                if (z.scale > 1.05) {
                                    z.panning = true;
                                    z.panStartX = tapX;
                                    z.panStartY = tapY;
                                    z.startTx = z.tx;
                                    z.startTy = z.ty;
                                } else if (!targetV.paused) {
                                    z.holdTimer = setTimeout(function() {
                                        z.holdTimer = null;
                                        if (!z.pinching && !z.swipeMode) {
                                            z.prevRate = targetV.playbackRate || 1.0;
                                            z.holding2x = true;
                                            targetV.playbackRate = 2.0;
                                            showHold2xBadge(true);
                                        }
                                    }, 420);
                                }
                            }
                        }, { passive: false, capture: true });

                        touchHost.addEventListener('touchmove', function(e) {
                            var targetV = touchHost.__xbTargetVideo || v;
                            var z = targetV.__xbZoom;
                            if (!z) return;
                            if (e.touches.length === 2 && z.pinching) {
                                cancelHold2x(z);
                                var d = dist2(e.touches[0], e.touches[1]);
                                var midX = (e.touches[0].clientX + e.touches[1].clientX) / 2;
                                var midY = (e.touches[0].clientY + e.touches[1].clientY) / 2;
                                z.scale = Math.max(1.0, Math.min(8.0, z.startScale * (d / z.startDist)));
                                var ratio = z.scale / z.startScale;
                                var fcx = midX - z.baseCx;
                                var fcy = midY - z.baseCy;
                                z.tx = fcx - ratio * (z.f0x - z.startTx);
                                z.ty = fcy - ratio * (z.f0y - z.startTy);
                                applyVideoTransform(targetV, true, false);
                                showFocalReticle(midX, midY, z.scale, true);
                                e.preventDefault();
                                e.stopPropagation();
                            } else if (e.touches.length === 1) {
                                var curX = e.touches[0].clientX;
                                var curY = e.touches[0].clientY;
                                var dx = curX - z.swipeStartX;
                                var dy = curY - z.swipeStartY;
                                if (Math.abs(dx) > 12 || Math.abs(dy) > 12) {
                                    if (z.holdTimer) {
                                        clearTimeout(z.holdTimer);
                                        z.holdTimer = null;
                                    }
                                }
                                if (z.panning && z.scale > 1.05) {
                                    z.tx = z.startTx + (curX - z.panStartX);
                                    z.ty = z.startTy + (curY - z.panStartY);
                                    applyVideoTransform(targetV, false, false);
                                    e.preventDefault();
                                    e.stopPropagation();
                                } else if (!z.holding2x && z.scale <= 1.05) {
                                    var vr = targetV.getBoundingClientRect();
                                    if (!z.swipeMode && vr.width >= 260 && vr.height >= 160) {
                                        if (Math.abs(dy) > 18 && Math.abs(dy) > Math.abs(dx) * 1.4) {
                                            var relX = (z.swipeStartX - vr.left) / vr.width;
                                            if (relX < 0.28) z.swipeMode = 'brightness';
                                            else if (relX > 0.72) z.swipeMode = 'volume';
                                        } else if (Math.abs(dx) > 22 && Math.abs(dx) > Math.abs(dy) * 1.4) {
                                            z.swipeMode = 'seek';
                                        }
                                    }
                                    if (z.swipeMode === 'seek') {
                                        z.seekDelta = Math.round(dx * 0.25);
                                        showSwipeSeekToast(targetV, z.seekDelta);
                                        e.preventDefault();
                                        e.stopPropagation();
                                    } else if (z.swipeMode) {
                                        var stepDelta = (z.swipeLastY - curY) / Math.max(120, vr.height);
                                        z.swipeLastY = curY;
                                        if (window.AndroidVideoBridge) {
                                            if (z.swipeMode === 'brightness' && window.AndroidVideoBridge.onAdjustBrightness) {
                                                window.AndroidVideoBridge.onAdjustBrightness(stepDelta);
                                            } else if (z.swipeMode === 'volume' && window.AndroidVideoBridge.onAdjustVolume) {
                                                window.AndroidVideoBridge.onAdjustVolume(stepDelta);
                                            }
                                        }
                                        e.preventDefault();
                                        e.stopPropagation();
                                    }
                                }
                            }
                        }, { passive: false, capture: true });

                        function endTouch(e) {
                            var targetV = touchHost.__xbTargetVideo || v;
                            var z = targetV.__xbZoom;
                            if (!z) return;
                            if (e.touches.length < 2) {
                                z.pinching = false;
                                showFocalReticle(z.startMidX, z.startMidY, z.scale, false);
                            }
                            if (e.touches.length === 0) {
                                if (z.swipeMode === 'seek' && z.seekDelta) {
                                    var next = Math.max(0, (targetV.currentTime || 0) + z.seekDelta);
                                    if (targetV.duration && isFinite(targetV.duration)) {
                                        next = Math.min(targetV.duration, next);
                                    }
                                    targetV.currentTime = next;
                                    z.seekDelta = 0;
                                }
                                z.panning = false;
                                z.swipeMode = null;
                                cancelHold2x(z);
                            }
                        }
                        touchHost.addEventListener('touchend', endTouch, { passive: true, capture: true });
                        touchHost.addEventListener('touchcancel', endTouch, { passive: true, capture: true });
                    }

                    window.__xbSetVideoZoom = function(targetScale) {
                        var videos = window.__xbCollectVideos();
                        var target = null;
                        for (var i = 0; i < videos.length; i++) {
                            if (!target || !videos[i].paused || videos[i].readyState > target.readyState) {
                                target = videos[i];
                            }
                        }
                        if (!target) return 1.0;
                        attachPinchZoom(target);
                        target.__xbZoom.scale = Math.max(1.0, Math.min(8.0, targetScale));
                        if (target.__xbZoom.scale <= 1.02) {
                            target.__xbZoom.tx = 0;
                            target.__xbZoom.ty = 0;
                        }
                        applyVideoTransform(target, true, true);
                        return target.__xbZoom.scale;
                    };

                    // Universal 12-Player Command Bus (HTML5, JWPlayer, VideoJS, Plyr, Fluid, DPlayer, ArtPlayer, Clappr, Flowplayer, HLS, Dash, Shaka + Cross-Origin Iframe postMessage)
                    window.__xbExecPlayerCommand = function(cmd, val) {
                        var videos = window.__xbCollectVideos();
                        var primary = null;
                        for (var i = 0; i < videos.length; i++) {
                            if (!primary || !videos[i].paused || videos[i].readyState > primary.readyState) primary = videos[i];
                        }
                        if (cmd === 'seek') {
                            if (primary) {
                                var next = Math.max(0, (primary.currentTime || 0) + val);
                                if (primary.duration && isFinite(primary.duration)) next = Math.min(primary.duration, next);
                                primary.currentTime = next;
                            } else if (typeof window.jwplayer === 'function') {
                                try {
                                    var jp = window.jwplayer();
                                    jp.seek(Math.max(0, (jp.getPosition() || 0) + val));
                                } catch (e) {}
                            }
                        } else if (cmd === 'speed') {
                            videos.forEach(function(v) { v.playbackRate = val; });
                            try { if (typeof window.jwplayer === 'function') window.jwplayer().setPlaybackRate(val); } catch (e) {}
                            try { if (window.player && window.player.speed !== undefined) window.player.speed = val; } catch (e) {}
                        } else if (cmd === 'mute') {
                            videos.forEach(function(v) { v.muted = !!val; });
                            try { if (typeof window.jwplayer === 'function') window.jwplayer().setMute(!!val); } catch (e) {}
                        } else if (cmd === 'sharp') {
                            window.__xbSetSharpMode(val);
                        } else if (cmd === 'zoom') {
                            window.__xbSetVideoZoom(val);
                        }

                        // Forward command to child iframes
                        try {
                            document.querySelectorAll('iframe').forEach(function(fr) {
                                if (fr.contentWindow) {
                                    fr.contentWindow.postMessage({ __xbCmd: cmd, value: val }, '*');
                                }
                            });
                        } catch (e) {}
                    };

                    if (!window.__xbMessageListener) {
                        window.__xbMessageListener = true;
                        window.addEventListener('message', function(ev) {
                            if (ev && ev.data && ev.data.__xbCmd && window.__xbExecPlayerCommand) {
                                window.__xbExecPlayerCommand(ev.data.__xbCmd, ev.data.value);
                            }
                        });
                    }

                    function autoSkipVideoAds() {
                        if (!$blockAdsFlag) return;
                        try {
                            var skipSelectors = '.jw-skip, .vast-skip-button, .vjs-skip-button, [class*="skip-ad"], [class*="skipAd"]';
                            document.querySelectorAll(skipSelectors).forEach(function(btn) {
                                if (btn && typeof btn.click === 'function' && btn.offsetParent !== null) {
                                    btn.click();
                                }
                            });
                            document.querySelectorAll('video').forEach(function(v) {
                                var p = v.closest('.jw-flag-ads, .vjs-ad-playing, [class*="ad-playing"]');
                                if (p && isFinite(v.duration) && v.duration > 0 && v.duration <= 90 && v.currentTime < v.duration - 0.3) {
                                    v.currentTime = v.duration - 0.1;
                                }
                            });
                        } catch (e) {}
                    }

                    function tuneHlsConfig(hlsInst) {
                        if (!hlsInst || !hlsInst.config || hlsInst.__xbTuned) return;
                        hlsInst.__xbTuned = true;
                        try {
                            hlsInst.config.maxBufferLength = 90;
                            hlsInst.config.maxMaxBufferLength = 180;
                            hlsInst.config.backBufferLength = 45;
                            hlsInst.config.maxBufferHole = 0.5;
                            hlsInst.config.fragLoadingMaxRetry = 6;
                            hlsInst.config.startFragPrefetch = true;
                            hlsInst.config.enableWorker = true;
                        } catch (e) {}
                    }

                    function attachStreamWatchdog(v) {
                        if (v.__xbWatchdogBound) return;
                        v.__xbWatchdogBound = true;
                        var stallTimer = null;
                        function clearStall() {
                            if (stallTimer) {
                                clearTimeout(stallTimer);
                                stallTimer = null;
                            }
                        }
                        function onStall() {
                            if (v.paused || v.ended) return;
                            clearStall();
                            stallTimer = setTimeout(function() {
                                stallTimer = null;
                                if (v.paused || v.ended) return;
                                try {
                                    var hlsInst = (window.html5player && (window.html5player.hlsobj || window.html5player.hls)) || window.hls;
                                    if (hlsInst) {
                                        if (typeof hlsInst.startLoad === 'function') hlsInst.startLoad();
                                    } else if (isFinite(v.currentTime) && v.duration && v.currentTime + 0.5 < v.duration) {
                                        v.currentTime = v.currentTime + 0.15;
                                    }
                                } catch (e) {}
                            }, 2800);
                        }
                        v.addEventListener('waiting', onStall, { passive: true });
                        v.addEventListener('stalled', onStall, { passive: true });
                        v.addEventListener('playing', clearStall, { passive: true });
                        v.addEventListener('timeupdate', clearStall, { passive: true });
                        v.addEventListener('pause', clearStall, { passive: true });
                    }

                    window.__xbResCache = window.__xbResCache || { maxRes: '', minRes: '', highestUrl: '', lowestUrl: '' };

                    function parseHlsMasterManifest(hlsUrl) {
                        if (!hlsUrl || window.__xbParsedHlsUrl === hlsUrl) return;
                        window.__xbParsedHlsUrl = hlsUrl;
                        try {
                            fetch(hlsUrl, { credentials: 'include' }).then(function(resp) {
                                return resp.text();
                            }).then(function(txt) {
                                if (!txt || txt.indexOf('#EXT-X-STREAM-INF') === -1) return;
                                var lines = txt.split(/\r?\n/);
                                var variants = [];
                                for (var i = 0; i < lines.length; i++) {
                                    var line = lines[i].trim();
                                    if (line.indexOf('#EXT-X-STREAM-INF') === 0) {
                                        var m = line.match(/RESOLUTION=\s*\d+x(\d+)/i);
                                        var h = m ? parseInt(m[1], 10) : 0;
                                        var bwMatch = line.match(/BANDWIDTH=(\d+)/i);
                                        var bw = bwMatch ? parseInt(bwMatch[1], 10) : 0;
                                        var nextUrl = '';
                                        for (var j = i + 1; j < lines.length; j++) {
                                            var nl = lines[j].trim();
                                            if (nl && nl.indexOf('#') !== 0) {
                                                nextUrl = new URL(nl, hlsUrl).href;
                                                break;
                                            }
                                        }
                                        if (nextUrl && h > 0) {
                                            variants.push({ height: h, bw: bw, url: nextUrl });
                                        }
                                    }
                                }
                                if (variants.length === 0) return;
                                variants.sort(function(a, b) { return b.height - a.height || b.bw - a.bw; });
                                var maxV = variants[0];
                                var minV = variants[variants.length - 1];
                                window.__xbResCache.maxRes = maxV.height + 'p';
                                window.__xbResCache.minRes = minV.height + 'p';
                                window.__xbResCache.highestUrl = maxV.url;
                                window.__xbResCache.lowestUrl = minV.url;

                                variants.forEach(function(vr, idx) {
                                    var tag = vr.height + 'p';
                                    if (idx === 0) tag += ' [Cao nhất]';
                                    else if (idx === variants.length - 1) tag += ' [Thấp nhất]';
                                    if (window.AndroidVideoBridge && window.AndroidVideoBridge.onStreamVariantDetected) {
                                        window.AndroidVideoBridge.onStreamVariantDetected(vr.url, 'HLS ' + tag);
                                    }
                                });

                                detectAndParseResolutions();
                            }).catch(function() {});
                        } catch (e) {}
                    }

                    function detectAndParseResolutions() {
                        try {
                            var videos = window.__xbCollectVideos();
                            var primary = null;
                            for (var i = 0; i < videos.length; i++) {
                                if (!primary || !videos[i].paused || videos[i].readyState > primary.readyState) primary = videos[i];
                            }
                            var activeRes = (primary && primary.videoHeight > 0) ? (primary.videoHeight + 'p') : '';
                            var maxRes = window.__xbResCache.maxRes || '';
                            var minRes = window.__xbResCache.minRes || '';
                            var highestUrl = window.__xbResCache.highestUrl || '';
                            var lowestUrl = window.__xbResCache.lowestUrl || '';

                            var hlsInst = (window.html5player && (window.html5player.hlsobj || window.html5player.hls)) || window.hls;
                            if (hlsInst && hlsInst.levels && hlsInst.levels.length > 0) {
                                tuneHlsConfig(hlsInst);
                                var maxH = 0;
                                var minH = 99999;
                                var maxIdx = 0;
                                var minIdx = 0;
                                for (var j = 0; j < hlsInst.levels.length; j++) {
                                    var lh = hlsInst.levels[j].height || 0;
                                    if (lh > 0) {
                                        if (lh >= maxH) { maxH = lh; maxIdx = j; }
                                        if (lh <= minH) { minH = lh; minIdx = j; }
                                    }
                                }
                                if (maxH > 0) maxRes = maxH + 'p';
                                if (minH < 99999) minRes = minH + 'p';
                                var maxU = hlsInst.levels[maxIdx] && hlsInst.levels[maxIdx].url;
                                var minU = hlsInst.levels[minIdx] && hlsInst.levels[minIdx].url;
                                if (Array.isArray(maxU) && maxU[0]) highestUrl = maxU[0];
                                else if (typeof maxU === 'string' && maxU) highestUrl = maxU;
                                if (Array.isArray(minU) && minU[0]) lowestUrl = minU[0];
                                else if (typeof minU === 'string' && minU) lowestUrl = minU;
                            } else if (typeof window.jwplayer === 'function') {
                                try {
                                    var jp = window.jwplayer();
                                    var lvls = jp && jp.getQualityLevels ? jp.getQualityLevels() : [];
                                    if (lvls && lvls.length > 0) {
                                        var jMax = 0; var jMin = 99999;
                                        lvls.forEach(function(item) {
                                            var h = item.height || 0;
                                            if (h > 0) {
                                                if (h > jMax) jMax = h;
                                                if (h < jMin) jMin = h;
                                            }
                                        });
                                        if (jMax > 0) maxRes = jMax + 'p';
                                        if (jMin < 99999) minRes = jMin + 'p';
                                    }
                                } catch (e) {}
                            }

                            var hp = window.html5player;
                            if (hp) {
                                var hpHigh = hp.sUrlHigh || hp.url_high || '';
                                var hpLow = hp.sUrlLow || hp.url_low || '';
                                if (!highestUrl && hpHigh) highestUrl = hpHigh;
                                if (!lowestUrl && hpLow) lowestUrl = hpLow;
                                var masterHls = hp.sUrlHls || hp.url_hls || hp.hlssrc || '';
                                if (masterHls) parseHlsMasterManifest(masterHls);
                            }

                            if (!maxRes && activeRes) maxRes = activeRes;
                            if (!minRes && activeRes) minRes = activeRes;

                            if (window.AndroidVideoBridge && window.AndroidVideoBridge.onResolutionInfoDetected) {
                                window.AndroidVideoBridge.onResolutionInfoDetected(activeRes, maxRes, minRes, highestUrl, lowestUrl);
                            }
                        } catch (e) {}
                    }

                    window.__xbQualityMode = window.__xbQualityMode || 'max';

                    window.__xbSetQualityMode = function(mode) {
                        window.__xbQualityMode = mode || 'max';
                        var hlsInst = (window.html5player && (window.html5player.hlsobj || window.html5player.hls)) || window.hls;
                        if (hlsInst && hlsInst.levels && hlsInst.levels.length > 1) {
                            tuneHlsConfig(hlsInst);
                            if (mode === 'auto') {
                                hlsInst.currentLevel = -1;
                                hlsInst.nextLevel = -1;
                            } else {
                                var bestIdx = 0; var bestH = 0;
                                var lowIdx = 0; var lowH = 99999;
                                for (var i = 0; i < hlsInst.levels.length; i++) {
                                    var h = hlsInst.levels[i].height || 0;
                                    if (h > 0) {
                                        if (h >= bestH) { bestH = h; bestIdx = i; }
                                        if (h <= lowH) { lowH = h; lowIdx = i; }
                                    }
                                }
                                var chosen = (mode === 'min') ? lowIdx : bestIdx;
                                hlsInst.nextLevel = chosen;
                                hlsInst.currentLevel = chosen;
                            }
                        } else if (typeof window.jwplayer === 'function') {
                            try {
                                var jp = window.jwplayer();
                                var lvls = jp.getQualityLevels ? jp.getQualityLevels() : [];
                                if (lvls.length > 1) {
                                    var bIdx = 0; var bH = 0;
                                    var lIdx = 0; var lH = 99999;
                                    for (var k = 0; k < lvls.length; k++) {
                                        var qh = lvls[k].height || 0;
                                        if (qh > 0) {
                                            if (qh >= bH) { bH = qh; bIdx = k; }
                                            if (qh <= lH) { lH = qh; lIdx = k; }
                                        }
                                    }
                                    jp.setCurrentQuality(mode === 'auto' ? 0 : (mode === 'min' ? lIdx : bIdx));
                                }
                            } catch (e) {}
                        } else {
                            // Direct MP4 / Variant URL switch preserving currentTime
                            var hp = window.html5player;
                            var targetUrl = '';
                            if (mode === 'min') {
                                targetUrl = window.__xbResCache.lowestUrl || (hp && (hp.sUrlLow || hp.url_low)) || '';
                            } else if (mode === 'max') {
                                targetUrl = window.__xbResCache.highestUrl || (hp && (hp.sUrlHigh || hp.url_high)) || '';
                            }
                            if (hp && typeof hp.setQuality === 'function') {
                                try { hp.setQuality(mode === 'min' ? 'low' : 'high'); } catch (e) {}
                            } else if (targetUrl) {
                                var videos = window.__xbCollectVideos();
                                if (videos[0] && videos[0].src !== targetUrl) {
                                    var v = videos[0];
                                    var savedTime = v.currentTime || 0;
                                    var wasPlaying = !v.paused;
                                    v.src = targetUrl;
                                    v.addEventListener('loadedmetadata', function restoreTime() {
                                        v.removeEventListener('loadedmetadata', restoreTime);
                                        if (savedTime > 1) v.currentTime = savedTime;
                                        if (wasPlaying) v.play().catch(function(){});
                                    });
                                }
                            }
                        }
                        detectAndParseResolutions();
                    };

                    function boostXVideosPlayer() {
                        try {
                            var hp = window.html5player;
                            var xvRoot = document.getElementById('html5video');
                            var playerBg = document.getElementById('video-player-bg');
                            [playerBg, xvRoot].forEach(function(el) {
                                if (!el) return;
                                if (window.getComputedStyle(el).display === 'none') {
                                    el.style.setProperty('display', 'block', 'important');
                                }
                                el.style.setProperty('visibility', 'visible', 'important');
                                el.style.setProperty('pointer-events', 'auto', 'important');
                            });
                            if (!hp && !xvRoot) return;

                            if (xvRoot) {
                                xvRoot.querySelectorAll('#video-ad, .video-ad, .player-ad-layer, [id*="ad_overlay"]').forEach(function(ad) {
                                    ad.style.setProperty('display', 'none', 'important');
                                    ad.style.setProperty('pointer-events', 'none', 'important');
                                });
                            }

                            if (hp) {
                                hp.disableVideoAds = true;
                                [
                                    'showAd', 'initAd', 'onAdClick', 'playAd', 'displayAd',
                                    'displayPreRollVideoAd', 'loadVideoPreRollAds', 'loadVideoPostRollAds',
                                    'enableVideoPreRollAds', 'enableVideoPostRollAds', '_checkVideoAdsCommon'
                                ].forEach(function(fn) {
                                    try {
                                        if (typeof hp[fn] === 'function') {
                                            hp[fn] = function() { return false; };
                                        }
                                    } catch (e) {}
                                });

                                var hpHls = hp.hlsobj || hp.hls;
                                if (hpHls) {
                                    tuneHlsConfig(hpHls);
                                }
                                if (hpHls && hpHls.levels && hpHls.levels.length > 1 && window.__xbQualityMode === 'max') {
                                    var bestIdx = 0;
                                    var bestH = 0;
                                    for (var i = 0; i < hpHls.levels.length; i++) {
                                        var lh = hpHls.levels[i].height || 0;
                                        if (lh >= bestH) { bestH = lh; bestIdx = i; }
                                    }
                                    if (bestH > 0) {
                                        hpHls.nextLevel = bestIdx;
                                        if (hpHls.currentLevel !== bestIdx) {
                                            hpHls.currentLevel = bestIdx;
                                        }
                                    }
                                }

                                var hpHigh = (hp.sUrlHigh || hp.url_high || '').toString();
                                var hpLow = (hp.sUrlLow || hp.url_low || '').toString();
                                var hlsUrl = (hp.sUrlHls || hp.url_hls || hp.hlssrc || '').toString();

                                if (hpHigh && !hp.__xbHqApplied && window.__xbQualityMode === 'max') {
                                    hp.__xbHqApplied = true;
                                    try {
                                        if (typeof hp.setQuality === 'function') hp.setQuality('high');
                                    } catch (e) {}
                                }

                                if (window.__xbXvExtractedUrl !== location.href) {
                                    window.__xbXvExtractedUrl = location.href;
                                    var vTitle = (hp.video_title || document.title || '').toString();
                                    if ((hlsUrl || hpHigh || hpLow) && window.AndroidVideoBridge && window.AndroidVideoBridge.onXVideosStreamsExtracted) {
                                        window.AndroidVideoBridge.onXVideosStreamsExtracted(hlsUrl, hpHigh, hpLow, vTitle);
                                    }
                                    if (hlsUrl) parseHlsMasterManifest(hlsUrl);
                                }
                            }
                        } catch (e) {}
                    }

                    function boostMultiSitePlayers() {
                        try {
                            if (window.__xbMultiExtractedUrl === location.href) return;
                            var extracted = false;
                            // 1. Pornhub flashvars_* -> mediaDefinitions
                            Object.keys(window).forEach(function(k) {
                                if (k.indexOf('flashvars_') === 0 && window[k] && Array.isArray(window[k].mediaDefinitions)) {
                                    var fv = window[k];
                                    var hlsUrl = '';
                                    var bestMp4 = '';
                                    var bestQ = 0;
                                    fv.mediaDefinitions.forEach(function(md) {
                                        if (!md || !md.videoUrl) return;
                                        if (md.format === 'hls') {
                                            if (!hlsUrl) hlsUrl = md.videoUrl;
                                            if (window.AndroidVideoBridge && window.AndroidVideoBridge.onStreamVariantDetected) {
                                                window.AndroidVideoBridge.onStreamVariantDetected(md.videoUrl, 'PH HLS ' + (md.quality || 'HD'));
                                            }
                                        } else if (md.format === 'mp4') {
                                            var q = parseInt(md.quality || '0', 10) || 0;
                                            if (q >= bestQ) { bestQ = q; bestMp4 = md.videoUrl; }
                                            if (window.AndroidVideoBridge && window.AndroidVideoBridge.onStreamVariantDetected) {
                                                window.AndroidVideoBridge.onStreamVariantDetected(md.videoUrl, 'PH MP4 ' + (md.quality || '') + 'p');
                                            }
                                        }
                                    });
                                    if (hlsUrl || bestMp4) {
                                        extracted = true;
                                        if (hlsUrl) parseHlsMasterManifest(hlsUrl);
                                        if (window.AndroidVideoBridge && window.AndroidVideoBridge.onXVideosStreamsExtracted) {
                                            window.AndroidVideoBridge.onXVideosStreamsExtracted(hlsUrl, bestMp4, '', fv.video_title || document.title || '');
                                        }
                                    }
                                }
                            });

                            // 2. SpankBang stream_data
                            if (window.stream_data && typeof window.stream_data === 'object') {
                                var sd = window.stream_data;
                                var sbHls = (sd.m3u8 && sd.m3u8[0]) || '';
                                var sb4k = (sd['4k'] && sd['4k'][0]) || '';
                                var sb1080 = (sd['1080p'] && sd['1080p'][0]) || '';
                                var sb720 = (sd['720p'] && sd['720p'][0]) || '';
                                var sbBestMp4 = sb4k || sb1080 || sb720 || '';
                                if (sbHls || sbBestMp4) {
                                    extracted = true;
                                    if (sbHls) parseHlsMasterManifest(sbHls);
                                    if (window.AndroidVideoBridge && window.AndroidVideoBridge.onXVideosStreamsExtracted) {
                                        window.AndroidVideoBridge.onXVideosStreamsExtracted(sbHls, sbBestMp4, sb720, document.title || '');
                                    }
                                }
                            }

                            // 2b. xHamster initials.xplayerSettings
                            try {
                                var xh = window.initials && window.initials.xplayerSettings && window.initials.xplayerSettings.sources;
                                if (xh && xh.hls && xh.hls.url) {
                                    extracted = true;
                                    parseHlsMasterManifest(xh.hls.url);
                                    if (window.AndroidVideoBridge && window.AndroidVideoBridge.onXVideosStreamsExtracted) {
                                        window.AndroidVideoBridge.onXVideosStreamsExtracted(xh.hls.url, '', '', document.title || '');
                                    }
                                }
                                if (xh && xh.standard && Array.isArray(xh.standard.h264)) {
                                    var xhBest = '';
                                    xh.standard.h264.forEach(function(item) {
                                        if (item && item.url) {
                                            xhBest = item.url;
                                            if (window.AndroidVideoBridge && window.AndroidVideoBridge.onStreamVariantDetected) {
                                                window.AndroidVideoBridge.onStreamVariantDetected(item.url, 'XH MP4 ' + (item.label || item.quality || 'HD'));
                                            }
                                        }
                                    });
                                    if (xhBest && window.AndroidVideoBridge && window.AndroidVideoBridge.onXVideosStreamsExtracted) {
                                        extracted = true;
                                        window.AndroidVideoBridge.onXVideosStreamsExtracted('', xhBest, '', document.title || '');
                                    }
                                }
                            } catch (e) {}

                            // 2c. RedTube / YouPorn page_params
                            try {
                                var pp = window.page_params && window.page_params.video_player_setup;
                                if (Array.isArray(pp)) {
                                    pp.forEach(function(entry) {
                                        if (entry && entry.videoUrl && window.AndroidVideoBridge && window.AndroidVideoBridge.onStreamVariantDetected) {
                                            extracted = true;
                                            window.AndroidVideoBridge.onStreamVariantDetected(entry.videoUrl, 'RT ' + (entry.quality || 'HD'));
                                        }
                                    });
                                }
                            } catch (e) {}

                            // 2d. Direct <video> / <source> scan
                            window.__xbCollectVideos().forEach(function(v) {
                                var srcUrl = v.currentSrc || v.src || '';
                                if (!srcUrl) {
                                    var sEl = v.querySelector('source[src]');
                                    if (sEl) srcUrl = sEl.src || '';
                                }
                                if (srcUrl && srcUrl.indexOf('http') === 0 && srcUrl.indexOf('preview.mp4') === -1 && window.AndroidVideoBridge && window.AndroidVideoBridge.onStreamVariantDetected) {
                                    window.AndroidVideoBridge.onStreamVariantDetected(srcUrl, srcUrl.indexOf('.m3u8') !== -1 ? 'HLS' : 'HTML5 Video');
                                }
                            });

                            // 3. Preconnect video stream CDN origins for instant buffering
                            window.__xbCollectVideos().forEach(function(v) {
                                if (v.currentSrc && v.currentSrc.indexOf('http') === 0) {
                                    try {
                                        var origin = new URL(v.currentSrc).origin;
                                        if (!document.querySelector('link[rel="preconnect"][href="' + origin + '"]')) {
                                            var lk = document.createElement('link');
                                            lk.rel = 'preconnect';
                                            lk.href = origin;
                                            (document.head || document.documentElement).appendChild(lk);
                                        }
                                    } catch (e) {}
                                }
                            });

                            // 4. Clear embed host countdown / fake click overlays (DoodStream, Streamtape, Filemoon, MissAV)
                            document.querySelectorAll('.countdown, #btn_download, .plyr__poster + div[style*="z-index"]').forEach(function(el) {
                                if (el.querySelectorAll('video').length === 0 && (el.innerText || '').length < 60) {
                                    el.style.setProperty('pointer-events', 'none', 'important');
                                }
                            });

                            if (extracted) {
                                window.__xbMultiExtractedUrl = location.href;
                            }
                        } catch (e) {}
                    }

                    function boostVideoQuality() {
                        boostXVideosPlayer();
                        boostMultiSitePlayers();
                        if (window.hls) {
                            tuneHlsConfig(window.hls);
                            if (window.hls.levels && window.hls.levels.length > 1 && window.__xbQualityMode === 'max') {
                                window.hls.nextLevel = window.hls.levels.length - 1;
                            }
                        }
                        try {
                            if (typeof window.jwplayer === 'function' && window.__xbQualityMode === 'max') {
                                var p = window.jwplayer();
                                if (p && typeof p.getQualityLevels === 'function') {
                                    var levels = p.getQualityLevels() || [];
                                    if (levels.length > 1) {
                                        var bestIdx = 0;
                                        var bestH = 0;
                                        for (var i = 0; i < levels.length; i++) {
                                            var h = levels[i].height || 0;
                                            if (h > bestH) { bestH = h; bestIdx = i; }
                                        }
                                        if (bestH > 0) p.setCurrentQuality(bestIdx);
                                    }
                                }
                            }
                        } catch (e) {}
                        detectAndParseResolutions();
                    }

                    function normalizeCleanBlankLinks() {
                        try {
                            document.querySelectorAll('a[target="_blank"]').forEach(function(a) {
                                if (!isAdUrl(a.href)) {
                                    a.setAttribute('target', '_self');
                                }
                            });
                        } catch (e) {}
                    }

                    function stripOverlaysOverVideos() {
                        var videos = window.__xbCollectVideos();
                        var removed = 0;
                        videos.forEach(function(v) {
                            v.setAttribute('playsinline', '');
                            v.setAttribute('webkit-playsinline', '');
                            v.playsInline = true;
                            var isCustomPlayer = !!(v.closest && v.closest('#html5video, #hlsplayer, #video-player-bg, #movie_player, .html5-video-player, ytm-player'));
                            if (!isCustomPlayer && !v.hasAttribute('controls')) {
                                v.setAttribute('controls', 'true');
                            }
                            if (v.preload === 'none' || !v.preload) {
                                v.preload = 'auto';
                            }
                            window.__xbApplySharpness(v);
                            attachPinchZoom(v);

                            var rect = v.getBoundingClientRect();
                            if (rect.width < 240 || rect.height < 135) return;

                            var parent = !isCustomPlayer ? v.parentElement : null;
                            if (parent) {
                                var siblings = parent.querySelectorAll('a, div, iframe, span');
                                siblings.forEach(function(el) {
                                    if (el === v || el.contains(v) || v.contains(el)) return;
                                    var cs = window.getComputedStyle(el);
                                    var er = el.getBoundingClientRect();
                                    var coversVideo = er.width >= rect.width * 0.6 && er.height >= rect.height * 0.6;
                                    var isTransparent = parseFloat(cs.opacity || '1') < 0.15 || cs.backgroundColor === 'rgba(0, 0, 0, 0)' || cs.backgroundColor === 'transparent';
                                    var isAdAnchor = el.tagName === 'A' && isAdUrl(el.href);
                                    var zIdx = parseInt(cs.zIndex || '0', 10);
                                    var hasControls = el.querySelectorAll('button, a, input, video').length > 0;
                                    var isFakeOverlay = (cs.position === 'absolute' || cs.position === 'fixed') && zIdx >= 50 && isTransparent && coversVideo && !hasControls;
                                    if ((isAdAnchor || isFakeOverlay) && (el.innerText || '').trim().length === 0) {
                                        el.style.setProperty('display', 'none', 'important');
                                        el.style.setProperty('pointer-events', 'none', 'important');
                                        removed++;
                                    }
                                });
                            }
                        });
                        return removed;
                    }

                    function reportVideoState() {
                        var videos = window.__xbCollectVideos();
                        var target = null;
                        for (var i = 0; i < videos.length; i++) {
                            var vid = videos[i];
                            if (!target || vid.readyState > target.readyState || !vid.paused) {
                                target = vid;
                            }
                        }
                        if (window.AndroidVideoBridge) {
                            if (target) {
                                if (window.__xbLoopA >= 0 && window.__xbLoopB > window.__xbLoopA && target.currentTime >= window.__xbLoopB) {
                                    target.currentTime = window.__xbLoopA;
                                }
                                window.AndroidVideoBridge.onVideoStateChanged(
                                    true,
                                    !target.paused,
                                    target.playbackRate || 1.0,
                                    !!target.muted,
                                    Math.floor(target.currentTime || 0),
                                    Math.floor(target.duration || 0)
                                );
                            } else {
                                window.AndroidVideoBridge.onVideoStateChanged(false, false, 1.0, false, 0, 0);
                            }
                        }
                    }

                    function attachVideoListeners() {
                        var videos = window.__xbCollectVideos();
                        videos.forEach(function(v) {
                            window.__xbApplySharpness(v);
                            attachPinchZoom(v);
                            attachStreamWatchdog(v);
                            if (v.__xbBound) return;
                            v.__xbBound = true;
                            ['play', 'pause', 'ratechange', 'volumechange', 'loadedmetadata', 'timeupdate'].forEach(function(evt) {
                                v.addEventListener(evt, reportVideoState, { passive: true });
                            });
                            ['loadedmetadata', 'resize', 'loadeddata'].forEach(function(evt) {
                                v.addEventListener(evt, boostVideoQuality, { passive: true });
                            });
                        });
                    }

                    function autoDismissAgeAndCookieGates() {
                        if (!$blockAdsFlag) return;
                        try {
                            var gateSelectors = [
                                '#disclaimer_background', '#warning-18', '.age-verification-modal',
                                '#age-verification-container', '.modal-backdrop',
                                '[id*="cookie-banner"]', '[class*="cookie-consent"]'
                            ].join(', ');
                            document.querySelectorAll(gateSelectors).forEach(function(el) {
                                if (el && el.querySelectorAll('video').length === 0) {
                                    el.style.setProperty('display', 'none', 'important');
                                    el.style.setProperty('pointer-events', 'none', 'important');
                                }
                            });
                            document.querySelectorAll('button, a').forEach(function(btn) {
                                var txt = (btn.innerText || '').trim().toLowerCase();
                                if ((txt === 'i am 18 or older - enter' || txt === 'enter' || txt === 'accept all' || txt === 'agree & enter') && btn.offsetParent !== null) {
                                    if (btn.closest('[class*="age"], [id*="age"], [id*="disclaimer"], [class*="cookie"]')) {
                                        btn.click();
                                    }
                                }
                            });
                        } catch (e) {}
                    }

                    window.__xbScanVideos = function() {
                        normalizeCleanBlankLinks();
                        autoDismissAgeAndCookieGates();
                        var removed = $blockAdsFlag ? stripOverlaysOverVideos() : 0;
                        autoSkipVideoAds();
                        attachVideoListeners();
                        boostVideoQuality();
                        reportVideoState();
                        return removed;
                    };

                    if (!window.__xbObserverAttached) {
                        window.__xbObserverAttached = true;
                        var timer = null;
                        var observer = new MutationObserver(function() {
                            if (timer) return;
                            timer = setTimeout(function() {
                                timer = null;
                                window.__xbScanVideos();
                            }, 350);
                        });
                        if (document.body) {
                            observer.observe(document.body, { childList: true, subtree: true });
                        }
                    }

                    window.__xbScanVideos();
                } catch (e) {}
            })();
        """.trimIndent()
    }

    fun buildSetSharpModeJs(level: Int): String = """
        (function() {
            if (window.__xbSetSharpMode) {
                window.__xbSetSharpMode($level);
                return true;
            }
            return false;
        })();
    """.trimIndent()

    fun buildSetColorPresetJs(preset: String): String = """
        (function() {
            if (window.__xbSetColorPreset) {
                window.__xbSetColorPreset('$preset');
                return true;
            }
            return false;
        })();
    """.trimIndent()

    fun buildJumpPercentJs(percent: Int): String = """
        (function() {
            if (window.__xbJumpPercent) {
                return window.__xbJumpPercent($percent);
            }
            return false;
        })();
    """.trimIndent()

    fun buildSeekToTimeJs(seconds: Int): String = """
        (function() {
            var videos = (window.__xbCollectVideos ? window.__xbCollectVideos() : Array.from(document.querySelectorAll('video')));
            var target = videos[0];
            if (!target) return false;
            var applySeek = function() {
                try {
                    if (target.duration && isFinite(target.duration) && $seconds < target.duration - 3) {
                        target.currentTime = $seconds;
                    }
                } catch (e) {}
            };
            if (target.readyState >= 1) {
                applySeek();
            } else {
                target.addEventListener('loadedmetadata', applySeek, { once: true });
            }
            return true;
        })();
    """.trimIndent()

    fun buildSetQualityModeJs(mode: String): String = """
        (function() {
            if (window.__xbSetQualityMode) {
                window.__xbSetQualityMode('$mode');
                return true;
            }
            return false;
        })();
    """.trimIndent()

    fun buildSetFitModeJs(mode: String): String = """
        (function() {
            if (window.__xbSetFitMode) {
                window.__xbSetFitMode('$mode');
                return true;
            }
            return false;
        })();
    """.trimIndent()

    fun buildSetMirrorJs(mirrored: Boolean): String = """
        (function() {
            if (window.__xbSetMirror) {
                window.__xbSetMirror($mirrored);
                return true;
            }
            return false;
        })();
    """.trimIndent()

    fun buildSetLoopJs(startSec: Int, endSec: Int): String = """
        (function() {
            if (window.__xbSetLoop) {
                window.__xbSetLoop($startSec, $endSec);
                return true;
            }
            return false;
        })();
    """.trimIndent()

    fun buildPauseAndMuteAllJs(): String = """
        (function() {
            var videos = (window.__xbCollectVideos ? window.__xbCollectVideos() : Array.from(document.querySelectorAll('video')));
            videos.forEach(function(v) {
                try { v.pause(); v.muted = true; } catch (e) {}
            });
            return true;
        })();
    """.trimIndent()

    fun buildSetVideoZoomJs(scale: Float): String = """
        (function() {
            if (window.__xbSetVideoZoom) {
                return window.__xbSetVideoZoom($scale);
            }
            return 1.0;
        })();
    """.trimIndent()

    fun buildSeekVideoJs(deltaSeconds: Int): String = """
        (function() {
            if (window.__xbExecPlayerCommand) {
                window.__xbExecPlayerCommand('seek', $deltaSeconds);
                return true;
            }
            return false;
        })();
    """.trimIndent()

    fun buildSetSpeedJs(speed: Float): String = """
        (function() {
            if (window.__xbExecPlayerCommand) {
                window.__xbExecPlayerCommand('speed', $speed);
            }
            if (window.__xbScanVideos) window.__xbScanVideos();
            return true;
        })();
    """.trimIndent()

    fun buildSetMutedJs(muted: Boolean): String = """
        (function() {
            if (window.__xbExecPlayerCommand) {
                window.__xbExecPlayerCommand('mute', $muted);
            }
            if (window.__xbScanVideos) window.__xbScanVideos();
            return true;
        })();
    """.trimIndent()

    fun buildSetAudioBoostJs(percent: Int): String = """
        (function() {
            var gainVal = Math.max(1.0, Math.min(3.0, $percent / 100.0));
            var videos = (window.__xbCollectVideos ? window.__xbCollectVideos() : Array.from(document.querySelectorAll('video')));
            var boosted = false;
            videos.forEach(function(v) {
                try {
                    var AC = window.AudioContext || window.webkitAudioContext;
                    if (!AC) return;
                    if (!v.__xbAudioCtx) {
                        v.__xbAudioCtx = new AC();
                        v.__xbAudioSrc = v.__xbAudioCtx.createMediaElementSource(v);
                        v.__xbGainNode = v.__xbAudioCtx.createGain();
                        v.__xbAudioSrc.connect(v.__xbGainNode);
                        v.__xbGainNode.connect(v.__xbAudioCtx.destination);
                    }
                    if (v.__xbAudioCtx.state === 'suspended') {
                        v.__xbAudioCtx.resume();
                    }
                    v.__xbGainNode.gain.value = gainVal;
                    boosted = true;
                } catch (e) {}
            });
            return boosted;
        })();
    """.trimIndent()

    fun buildCaptureVideoFrameJs(): String = """
        (function() {
            try {
                var videos = (window.__xbCollectVideos ? window.__xbCollectVideos() : Array.from(document.querySelectorAll('video')));
                var target = null;
                for (var i = 0; i < videos.length; i++) {
                    if (!target || !videos[i].paused || videos[i].readyState > target.readyState) target = videos[i];
                }
                if (!target) {
                    if (window.AndroidVideoBridge && window.AndroidVideoBridge.onSaveSnapshot) {
                        window.AndroidVideoBridge.onSaveSnapshot('ERROR:NO_VIDEO');
                    }
                    return false;
                }
                var w = target.videoWidth || target.clientWidth || 1280;
                var h = target.videoHeight || target.clientHeight || 720;
                var canvas = document.createElement('canvas');
                canvas.width = w;
                canvas.height = h;
                var ctx = canvas.getContext('2d');
                ctx.drawImage(target, 0, 0, w, h);
                var dataUrl = canvas.toDataURL('image/png');
                if (window.AndroidVideoBridge && window.AndroidVideoBridge.onSaveSnapshot) {
                    window.AndroidVideoBridge.onSaveSnapshot(dataUrl);
                }
                return true;
            } catch (e) {
                if (window.AndroidVideoBridge && window.AndroidVideoBridge.onSaveSnapshot) {
                    window.AndroidVideoBridge.onSaveSnapshot('ERROR:CORS');
                }
                return false;
            }
        })();
    """.trimIndent()

    fun buildExtractIframeUrlJs(): String = """
        (function() {
            try {
                var best = null;
                var bestArea = 0;
                document.querySelectorAll('iframe').forEach(function(fr) {
                    var src = (fr.src || fr.getAttribute('data-src') || '').trim();
                    if (!src || src.indexOf('http') !== 0) return;
                    var low = src.toLowerCase();
                    if (low.indexOf('exoclick') !== -1 || low.indexOf('juicyads') !== -1 || low.indexOf('adsterra') !== -1 || low.indexOf('doubleclick') !== -1) return;
                    var r = fr.getBoundingClientRect();
                    var area = r.width * r.height;
                    if (area >= bestArea) {
                        bestArea = area;
                        best = src;
                    }
                });
                return best || '';
            } catch (e) { return ''; }
        })();
    """.trimIndent()

    fun buildLaunchCinemaPlayerJs(streamUrl: String): String {
        val safeUrl = streamUrl.replace("\\", "\\\\").replace("'", "\\'")
        return """
            (function() {
                try {
                    var old = document.getElementById('__xb_cinema_overlay');
                    if (old) old.remove();
                    var wrap = document.createElement('div');
                    wrap.id = '__xb_cinema_overlay';
                    wrap.style.cssText = 'position:fixed;inset:0;z-index:2147483646;background:#06070B;display:flex;flex-direction:column;align-items:center;justify-content:center;';
                    var topBar = document.createElement('div');
                    topBar.style.cssText = 'position:absolute;top:12px;right:12px;left:12px;z-index:10;display:flex;flex-wrap:wrap;justify-content:flex-end;gap:6px;';
                    var vid = document.createElement('video');
                    vid.src = '$safeUrl';
                    vid.controls = true;
                    vid.autoplay = true;
                    vid.playsInline = true;
                    vid.setAttribute('playsinline', '');
                    vid.style.cssText = 'width:100%;height:100%;max-height:100vh;background:#000;object-fit:contain;';

                    function makeBtn(label, bg, fn) {
                        var b = document.createElement('button');
                        b.textContent = label;
                        b.style.cssText = 'background:' + bg + ';color:#fff;border:1px solid rgba(255,255,255,0.18);border-radius:10px;padding:6px 10px;font-weight:700;font-size:11px;';
                        b.onclick = fn;
                        topBar.appendChild(b);
                        return b;
                    }
                    makeBtn('-15s', 'rgba(20,26,42,0.9)', function() { vid.currentTime = Math.max(0, (vid.currentTime || 0) - 15); });
                    makeBtn('+15s', 'rgba(20,26,42,0.9)', function() { vid.currentTime = (vid.currentTime || 0) + 15; });
                    makeBtn('+60s', 'rgba(20,26,42,0.9)', function() { vid.currentTime = (vid.currentTime || 0) + 60; });
                    var rates = [1.0, 1.5, 2.0];
                    var rateIdx = 0;
                    var speedBtn = makeBtn('1.0x', 'rgba(0,229,255,0.22)', function() {
                        rateIdx = (rateIdx + 1) % rates.length;
                        vid.playbackRate = rates[rateIdx];
                        speedBtn.textContent = rates[rateIdx] + 'x';
                    });
                    var mirrored = false;
                    makeBtn('🪞 Lật', 'rgba(20,26,42,0.9)', function() {
                        mirrored = !mirrored;
                        vid.style.transform = mirrored ? 'scaleX(-1)' : '';
                    });
                    makeBtn('✕ Đóng Cinema', '#FF2E54', function() {
                        wrap.remove();
                        if (window.__xbScanVideos) window.__xbScanVideos();
                    });

                    wrap.appendChild(vid);
                    wrap.appendChild(topBar);
                    document.body.appendChild(wrap);
                    vid.play().catch(function(){});
                    if (window.__xbScanVideos) window.__xbScanVideos();
                    return true;
                } catch (e) { return false; }
            })();
        """.trimIndent()
    }

    fun buildForceCleanOverlaysJs(): String = """
        (function() {
            var count = 0;
            var videos = document.querySelectorAll('video');
            videos.forEach(function(v) {
                v.controls = true;
                v.playsInline = true;
                var vr = v.getBoundingClientRect();
                var all = document.querySelectorAll('a, div, iframe, section, aside');
                all.forEach(function(el) {
                    if (el === v || el.contains(v) || v.contains(el)) return;
                    var cs = window.getComputedStyle(el);
                    var z = parseInt(cs.zIndex || '0', 10);
                    var er = el.getBoundingClientRect();
                    var overlaps = !(er.right < vr.left || er.left > vr.right || er.bottom < vr.top || er.top > vr.bottom);
                    var transparent = parseFloat(cs.opacity || '1') < 0.25 || cs.backgroundColor === 'rgba(0, 0, 0, 0)' || cs.backgroundColor === 'transparent';
                    if ((overlaps && transparent && cs.position !== 'static') || z >= 99999) {
                        if (el.querySelectorAll('video').length === 0) {
                            el.style.setProperty('display', 'none', 'important');
                            el.style.setProperty('pointer-events', 'none', 'important');
                            count++;
                        }
                    }
                });
            });
            if (window.__xbScanVideos) window.__xbScanVideos();
            return count;
        })();
    """.trimIndent()

    fun buildRequestFullscreenJs(): String = """
        (function() {
            var videos = document.querySelectorAll('video');
            var target = null;
            for (var i = 0; i < videos.length; i++) {
                if (!target || !videos[i].paused || videos[i].readyState > target.readyState) target = videos[i];
            }
            if (!target) return false;
            if (target.requestFullscreen) {
                target.requestFullscreen().catch(function(){});
                return true;
            }
            if (target.webkitEnterFullscreen) {
                target.webkitEnterFullscreen();
                return true;
            }
            return false;
        })();
    """.trimIndent()

    fun buildReaderModeJs(): String = """
        (function() {
            var existing = document.getElementById('__xb_reader_overlay');
            if (existing) {
                existing.remove();
                return false;
            }
            var mainEl = document.querySelector('article, main, [role="main"], .post-content, .article-body') || document.body;
            var title = (document.querySelector('h1') && document.querySelector('h1').innerText) || document.title || 'Chế độ Đọc Sạch';
            var blocks = Array.from(mainEl.querySelectorAll('h1, h2, h3, p, blockquote, li'))
                .map(function(el) { return (el.innerText || '').trim(); })
                .filter(function(txt) { return txt.length > 25; });
            if (blocks.length === 0) {
                blocks = [(document.body.innerText || '').slice(0, 8000)];
            }

            var wrap = document.createElement('div');
            wrap.id = '__xb_reader_overlay';
            wrap.style.cssText = 'position:fixed;inset:0;z-index:2147483647;background:#10131C;color:#F3F6FC;overflow-y:auto;padding:20px 18px 80px;font-family:Georgia,serif;line-height:1.75;font-size:17px;';

            var topBar = document.createElement('div');
            topBar.style.cssText = 'display:flex;justify-content:space-between;align-items:center;margin-bottom:16px;padding-bottom:10px;border-bottom:1px solid #25304A;font-family:sans-serif;';
            var badge = document.createElement('span');
            badge.textContent = '📖 CHẾ ĐỘ ĐỌC SẠCH';
            badge.style.cssText = 'color:#00E5FF;font-size:12px;font-weight:800;';
            var closeBtn = document.createElement('button');
            closeBtn.textContent = '✕ Thoát';
            closeBtn.style.cssText = 'background:#FF2E5E;color:#fff;border:none;border-radius:10px;padding:6px 12px;font-size:12px;font-weight:700;';
            closeBtn.onclick = function() { wrap.remove(); };
            topBar.appendChild(badge);
            topBar.appendChild(closeBtn);
            wrap.appendChild(topBar);

            var h = document.createElement('h1');
            h.textContent = title;
            h.style.cssText = 'font-size:22px;line-height:1.35;margin-bottom:16px;color:#FFFFFF;';
            wrap.appendChild(h);

            blocks.slice(0, 120).forEach(function(text) {
                var p = document.createElement('p');
                p.textContent = text;
                p.style.cssText = 'margin-bottom:14px;color:#DCE4F5;';
                wrap.appendChild(p);
            });

            document.body.appendChild(wrap);
            return true;
        })();
    """.trimIndent()

    fun isYouTubeHost(url: String): Boolean {
        val host = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull().orEmpty()
        return host == "youtube.com" || host.endsWith(".youtube.com") || host == "youtu.be"
    }

    fun isYouTubeAdRequest(url: String): Boolean {
        if (url.isBlank() || url.startsWith("data:") || url.startsWith("about:") || url.startsWith("blob:")) {
            return false
        }
        val lower = url.lowercase()
        // Never block normal YouTube video/audio playback segments unless explicitly flagged as adformat/oad
        if (lower.contains("googlevideo.com/videoplayback")) {
            return lower.contains("&oad=") || lower.contains("?oad=") || lower.contains("&adformat=") || lower.contains("?adformat=")
        }
        if (lower.contains("youtube.com/api/stats/ads") ||
            lower.contains("youtube.com/pagead/") ||
            lower.contains("youtube.com/ptracking") ||
            lower.contains("youtube.com/get_midroll_info") ||
            lower.contains("youtube.com/youtubei/v1/player/ad_break") ||
            lower.contains("youtube.com/api/stats/qoe?adformat=") ||
            lower.contains("youtube.com/api/stats/qoe&adformat=")
        ) {
            return true
        }
        return lower.contains("googleads.g.doubleclick.net") ||
            lower.contains("static.doubleclick.net") ||
            lower.contains("pagead2.googlesyndication.com") ||
            lower.contains("tpc.googlesyndication.com") ||
            lower.contains("www.googleadservices.com")
    }

    // 100% CSP TrustedHTML compliant (ZERO innerHTML) multi-layer YouTube AdBlocker:
    // 1) Strips adPlacements/playerAds/adSlots from ytInitialPlayerResponse & youtubei/v1/player fetch JSON
    // 2) Cosmetic CSS hides promoted/banner/companion/overlay ads & enforcement popups
    // 3) Instant mute + fast-forward + auto-skip fallback if any video ad slips through
    fun buildYouTubeAdBlockScript(enabled: Boolean): String {
        val enabledFlag = if (enabled) "true" else "false"
        return """
            (function() {
                try {
                    var host = (location.hostname || '').toLowerCase();
                    if (!(host === 'youtube.com' || host.endsWith('.youtube.com') || host === 'youtu.be')) return;

                    window.__xbYtAdBlock = $enabledFlag;
                    var existingStyle = document.getElementById('__xb_yt_adblock_css');

                    if (!window.__xbYtAdBlock) {
                        if (existingStyle) existingStyle.remove();
                        if (window.__xbYtAdTimer) {
                            clearInterval(window.__xbYtAdTimer);
                            window.__xbYtAdTimer = null;
                        }
                        return;
                    }

                    // 1. Cosmetic CSS filter (TrustedHTML-safe textContent)
                    if (!existingStyle) {
                        var st = document.createElement('style');
                        st.id = '__xb_yt_adblock_css';
                        st.textContent = [
                            'ytm-promoted-sparkles-web-renderer, ytm-promoted-video-renderer,',
                            'ytd-ad-slot-renderer, ytd-promoted-sparkles-web-renderer, ytd-display-ad-renderer,',
                            'ytd-banner-promo-renderer, ytd-in-feed-ad-layout-renderer, ytd-companion-slot-renderer,',
                            'ad-slot-renderer, ytm-companion-ad-renderer, ytm-statement-banner-renderer,',
                            'ytm-mealbar-promo-renderer, ytm-app-banner, #player-ads, .video-ads,',
                            '.ytp-ad-overlay-container, .ytp-ad-text-overlay, .ytp-ad-image-overlay,',
                            'ytd-enforcement-message-view-model, tp-yt-paper-dialog:has(ytd-enforcement-message-view-model)',
                            '{ display: none !important; visibility: hidden !important; pointer-events: none !important; }'
                        ].join(' ');
                        (document.head || document.documentElement).appendChild(st);
                    }

                    // 2. Strip initial player ad payloads
                    function stripAdFields(obj) {
                        if (!obj || typeof obj !== 'object') return obj;
                        try {
                            if (Array.isArray(obj.adPlacements)) obj.adPlacements = [];
                            if (Array.isArray(obj.playerAds)) obj.playerAds = [];
                            if (Array.isArray(obj.adSlots)) obj.adSlots = [];
                            if (obj.adBreakHeartbeatParams) delete obj.adBreakHeartbeatParams;
                        } catch (e) {}
                        return obj;
                    }
                    if (window.ytInitialPlayerResponse) {
                        stripAdFields(window.ytInitialPlayerResponse);
                    }

                    // 3. Wrap fetch for /youtubei/v1/player & /youtubei/v1/next JSON ad stripping
                    if (!window.__xbYtFetchHooked && typeof window.fetch === 'function') {
                        window.__xbYtFetchHooked = true;
                        var origFetch = window.fetch.bind(window);
                        window.fetch = function(input, init) {
                            var urlStr = '';
                            try {
                                urlStr = (typeof input === 'string') ? input : (input && input.url ? input.url : '');
                            } catch (e) {}
                            if (!window.__xbYtAdBlock || !urlStr) {
                                return origFetch(input, init);
                            }
                            if (urlStr.indexOf('/youtubei/v1/player/ad_break') !== -1 ||
                                urlStr.indexOf('/api/stats/ads') !== -1 ||
                                urlStr.indexOf('/pagead/') !== -1) {
                                return Promise.resolve(new Response('{}', { status: 200, headers: { 'Content-Type': 'application/json' } }));
                            }
                            if (urlStr.indexOf('/youtubei/v1/player') !== -1) {
                                return origFetch(input, init).then(function(resp) {
                                    try {
                                        if (!resp || !resp.ok) return resp;
                                        var cloned = resp.clone();
                                        return cloned.text().then(function(txt) {
                                            try {
                                                if (txt.indexOf('adPlacements') === -1 && txt.indexOf('playerAds') === -1 && txt.indexOf('adSlots') === -1) {
                                                    return resp;
                                                }
                                                var parsed = JSON.parse(txt);
                                                stripAdFields(parsed);
                                                var headers = new Headers(resp.headers);
                                                headers.delete('content-length');
                                                return new Response(JSON.stringify(parsed), {
                                                    status: resp.status,
                                                    statusText: resp.statusText,
                                                    headers: headers
                                                });
                                            } catch (e) {
                                                return resp;
                                            }
                                        }).catch(function() { return resp; });
                                    } catch (e) {
                                        return resp;
                                    }
                                });
                            }
                            return origFetch(input, init);
                        };
                    }

                    // 4. Real-time ad fast-forward & auto-skip watcher
                    if (!window.__xbYtAdTimer) {
                        window.__xbYtAdTimer = setInterval(function() {
                            if (!window.__xbYtAdBlock) return;
                            try {
                                var skipBtns = document.querySelectorAll(
                                    '.ytp-skip-ad-button, .ytp-ad-skip-button, .ytp-ad-skip-button-modern, ' +
                                    '.ytp-ad-overlay-close-button, button[class*="skip-ad"], button[id*="skip-button"]'
                                );
                                skipBtns.forEach(function(btn) {
                                    if (btn && typeof btn.click === 'function' && btn.offsetParent !== null) {
                                        btn.click();
                                    }
                                });

                                var adPlayer = document.querySelector('.html5-video-player.ad-showing, .html5-video-player.ad-interrupting');
                                var mainVid = document.querySelector('#movie_player video, .html5-video-player video, video.html5-main-video');
                                if (adPlayer && mainVid) {
                                    if (!mainVid.__xbYtAdHandling) {
                                        mainVid.__xbYtAdHandling = true;
                                        mainVid.__xbPrevMuted = !!mainVid.muted;
                                        mainVid.__xbPrevRate = mainVid.playbackRate || 1.0;
                                    }
                                    mainVid.muted = true;
                                    if (isFinite(mainVid.duration) && mainVid.duration > 0.2) {
                                        mainVid.currentTime = Math.max(mainVid.currentTime, mainVid.duration - 0.08);
                                    }
                                    try { mainVid.playbackRate = 16; } catch (e) {}
                                } else if (mainVid && mainVid.__xbYtAdHandling) {
                                    mainVid.__xbYtAdHandling = false;
                                    mainVid.muted = !!mainVid.__xbPrevMuted;
                                    try { mainVid.playbackRate = mainVid.__xbPrevRate || 1.0; } catch (e) {}
                                }
                            } catch (e) {}
                        }, 250);
                    }
                } catch (e) {}
            })();
        """.trimIndent()
    }

    /**
     * Tối ưu viewport khi truy cập trang máy tính (Desktop Site Mode).
     * 100% TrustedHTML-safe (chỉ dùng DOM createElement / setAttribute).
     */
    fun buildDesktopViewportJs(enabled: Boolean): String {
        val flag = if (enabled) "true" else "false"
        return """
            (function() {
                try {
                    var head = document.head || document.documentElement;
                    if (!head) return;
                    var vp = document.querySelector('meta[name="viewport"]');
                    if ($flag) {
                        if (!vp) {
                            vp = document.createElement('meta');
                            vp.setAttribute('name', 'viewport');
                            head.appendChild(vp);
                        }
                        if (!vp.hasAttribute('data-xb-orig-vp')) {
                            vp.setAttribute('data-xb-orig-vp', vp.getAttribute('content') || '');
                        }
                        vp.setAttribute('content', 'width=1280, initial-scale=0.35, minimum-scale=0.25, maximum-scale=5.0, user-scalable=yes');
                        if (document.documentElement) {
                            document.documentElement.setAttribute('data-xb-desktop', '1');
                        }
                    } else if (vp && vp.hasAttribute('data-xb-orig-vp')) {
                        var orig = vp.getAttribute('data-xb-orig-vp');
                        if (orig) vp.setAttribute('content', orig);
                        else vp.setAttribute('content', 'width=device-width, initial-scale=1.0');
                        vp.removeAttribute('data-xb-orig-vp');
                        if (document.documentElement) {
                            document.documentElement.removeAttribute('data-xb-desktop');
                        }
                    }
                } catch (e) {}
            })();
        """.trimIndent()
    }
}
