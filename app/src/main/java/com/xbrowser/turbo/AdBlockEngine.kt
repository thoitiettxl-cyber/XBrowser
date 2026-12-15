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
        "jun88"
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
        sharpLevel: Int = 1
    ): String {
        val blockPopupsFlag = if (strictTabLock) "true" else "false"
        val blockAdsFlag = if (adBlockEnabled) "true" else "false"
        return """
            (function() {
                try {
                    if (typeof window.__xbSharpLevel === 'undefined') {
                        window.__xbSharpLevel = $sharpLevel;
                    }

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
                            'ins.adsbygoogle, [id^="ad_"], [id^="ads_"], [class*="popunder"],',
                            '[class*="ad-banner"], [class*="ad_banner"], [class*="banner-ad"],',
                            '[class*="catfish"], [id*="catfish"], [class*="float-ad"], [class*="sticky-ad"], [class*="banner_gif"],',
                            'a[target="_blank"] > img[src*=".gif"], a[target="_blank"] > img[src*=".webp"][width="320"],',
                            'iframe[src*="exoclick"], iframe[src*="juicyads"], iframe[src*="trafficjunky"],',
                            'iframe[src*="adsterra"], iframe[src*="popads"], iframe[src*="doubleclick"], iframe[src*="clickadu"]',
                            '{ display: none !important; visibility: hidden !important; pointer-events: none !important; }'
                        ].join(' ');
                        (document.head || document.documentElement).appendChild(style);
                    }

                    // Inject SVG GPU Unsharp Mask filters for Super-Sharp HD+ and 4K HDR
                    if (!document.getElementById('__xb_sharp_svg')) {
                        var svgNs = 'http://www.w3.org/2000/svg';
                        var svg = document.createElementNS(svgNs, 'svg');
                        svg.id = '__xb_sharp_svg';
                        svg.setAttribute('width', '0');
                        svg.setAttribute('height', '0');
                        svg.style.cssText = 'position:absolute;width:0;height:0;overflow:hidden;pointer-events:none;';
                        svg.innerHTML =
                            '<defs>' +
                            '<filter id="__xb_sharp_hd" color-interpolation-filters="sRGB">' +
                            '<feConvolveMatrix order="3" kernelMatrix="0 -0.35 0 -0.35 2.4 -0.35 0 -0.35 0" preserveAlpha="true"/>' +
                            '</filter>' +
                            '<filter id="__xb_sharp_4k" color-interpolation-filters="sRGB">' +
                            '<feConvolveMatrix order="3" kernelMatrix="0 -0.65 0 -0.65 3.6 -0.65 0 -0.65 0" preserveAlpha="true"/>' +
                            '</filter>' +
                            '</defs>';
                        (document.body || document.documentElement).appendChild(svg);
                    }

                    window.__xbApplySharpness = function(v) {
                        if (!v || !v.style) return;
                        var lvl = window.__xbSharpLevel || 0;
                        v.style.willChange = 'transform, filter';
                        v.style.imageRendering = 'high-quality';
                        if (lvl === 2) {
                            v.style.filter = 'url(#__xb_sharp_4k) contrast(1.13) saturate(1.16) brightness(1.02)';
                        } else if (lvl === 1) {
                            v.style.filter = 'url(#__xb_sharp_hd) contrast(1.06) saturate(1.08)';
                        } else {
                            v.style.filter = 'none';
                        }
                    };

                    window.__xbSetSharpMode = function(lvl) {
                        window.__xbSharpLevel = lvl;
                        document.querySelectorAll('video').forEach(window.__xbApplySharpness);
                    };

                    function showFocalReticle(x, y, scale, visible) {
                        var reticle = document.getElementById('__xb_focal_reticle');
                        if (!reticle) {
                            reticle = document.createElement('div');
                            reticle.id = '__xb_focal_reticle';
                            reticle.style.cssText = 'position:fixed;width:62px;height:62px;margin-left:-31px;margin-top:-31px;border-radius:50%;border:2px solid #00E5FF;box-shadow:0 0 14px rgba(0,229,255,0.65),inset 0 0 8px rgba(0,229,255,0.28);pointer-events:none;z-index:2147483647;opacity:0;transition:opacity 0.16s ease;';
                            reticle.innerHTML =
                                '<div style="position:absolute;left:50%;top:10px;bottom:10px;width:1.5px;margin-left:-0.75px;background:rgba(0,229,255,0.85);"></div>' +
                                '<div style="position:absolute;top:50%;left:10px;right:10px;height:1.5px;margin-top:-0.75px;background:rgba(0,229,255,0.85);"></div>' +
                                '<div id="__xb_reticle_txt" style="position:absolute;left:50%;top:-24px;transform:translateX(-50%);background:rgba(6,7,11,0.9);color:#00E5FF;border:1px solid rgba(0,229,255,0.55);border-radius:10px;padding:2px 7px;font-family:sans-serif;font-size:11px;font-weight:700;white-space:nowrap;">1.0x</div>';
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

                    function applyVideoTransform(v, showBadge, smooth) {
                        var z = v.__xbZoom;
                        if (!z) return;
                        v.style.transition = smooth ? 'transform 0.18s cubic-bezier(0.22, 1, 0.36, 1)' : 'none';
                        if (z.scale <= 1.02) {
                            z.scale = 1.0;
                            z.tx = 0;
                            z.ty = 0;
                            v.style.transform = '';
                            v.style.touchAction = 'pan-y';
                        } else {
                            var baseW = v.clientWidth || 320;
                            var baseH = v.clientHeight || 180;
                            var maxTx = (baseW * (z.scale - 1)) / 2;
                            var maxTy = (baseH * (z.scale - 1)) / 2;
                            z.tx = Math.max(-maxTx, Math.min(maxTx, z.tx));
                            z.ty = Math.max(-maxTy, Math.min(maxTy, z.ty));
                            v.style.transformOrigin = 'center center';
                            v.style.transform = 'translate3d(' + z.tx.toFixed(1) + 'px,' + z.ty.toFixed(1) + 'px,0) scale(' + z.scale.toFixed(3) + ')';
                            v.style.touchAction = 'none';
                        }
                        if (showBadge) showZoomToast(z.scale);
                        if (window.AndroidVideoBridge && window.AndroidVideoBridge.onVideoZoomChanged) {
                            window.AndroidVideoBridge.onVideoZoomChanged(z.scale);
                        }
                    }

                    function attachPinchZoom(v) {
                        if (v.__xbPinchBound) return;
                        v.__xbPinchBound = true;
                        v.__xbZoom = {
                            scale: 1.0, tx: 0, ty: 0,
                            pinching: false, panning: false,
                            startDist: 0, startScale: 1.0,
                            startMidX: 0, startMidY: 0,
                            baseCx: 0, baseCy: 0,
                            f0x: 0, f0y: 0,
                            startTx: 0, startTy: 0,
                            panStartX: 0, panStartY: 0,
                            lastTap: 0
                        };
                        var parent = v.parentElement;
                        if (parent) {
                            var pStyle = window.getComputedStyle(parent);
                            if (pStyle.overflow !== 'hidden') {
                                parent.style.overflow = 'hidden';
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

                        v.addEventListener('touchstart', function(e) {
                            var z = v.__xbZoom;
                            if (e.touches.length === 2) {
                                z.pinching = true;
                                z.panning = false;
                                z.startDist = Math.max(10, dist2(e.touches[0], e.touches[1]));
                                z.startScale = z.scale;
                                z.startMidX = (e.touches[0].clientX + e.touches[1].clientX) / 2;
                                z.startMidY = (e.touches[0].clientY + e.touches[1].clientY) / 2;
                                var center = getUnscaledCenter(v, z);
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
                                var now = Date.now();
                                var tapX = e.touches[0].clientX;
                                var tapY = e.touches[0].clientY;
                                if ((now - z.lastTap) < 280) {
                                    if (z.scale > 1.05) {
                                        z.scale = 1.0;
                                        z.tx = 0;
                                        z.ty = 0;
                                    } else {
                                        var center = getUnscaledCenter(v, z);
                                        var targetScale = 2.5;
                                        z.scale = targetScale;
                                        z.tx = -(targetScale - 1.0) * (tapX - center.cx);
                                        z.ty = -(targetScale - 1.0) * (tapY - center.cy);
                                        showFocalReticle(tapX, tapY, z.scale, true);
                                    }
                                    applyVideoTransform(v, true, true);
                                    z.lastTap = 0;
                                    e.preventDefault();
                                    return;
                                }
                                z.lastTap = now;
                                if (z.scale > 1.05) {
                                    z.panning = true;
                                    z.panStartX = tapX;
                                    z.panStartY = tapY;
                                    z.startTx = z.tx;
                                    z.startTy = z.ty;
                                }
                            }
                        }, { passive: false });

                        v.addEventListener('touchmove', function(e) {
                            var z = v.__xbZoom;
                            if (e.touches.length === 2 && z.pinching) {
                                var d = dist2(e.touches[0], e.touches[1]);
                                var midX = (e.touches[0].clientX + e.touches[1].clientX) / 2;
                                var midY = (e.touches[0].clientY + e.touches[1].clientY) / 2;
                                z.scale = Math.max(1.0, Math.min(8.0, z.startScale * (d / z.startDist)));
                                var ratio = z.scale / z.startScale;
                                var fcx = midX - z.baseCx;
                                var fcy = midY - z.baseCy;
                                z.tx = fcx - ratio * (z.f0x - z.startTx);
                                z.ty = fcy - ratio * (z.f0y - z.startTy);
                                applyVideoTransform(v, true, false);
                                showFocalReticle(midX, midY, z.scale, true);
                                e.preventDefault();
                                e.stopPropagation();
                            } else if (e.touches.length === 1 && z.panning && z.scale > 1.05) {
                                z.tx = z.startTx + (e.touches[0].clientX - z.panStartX);
                                z.ty = z.startTy + (e.touches[0].clientY - z.panStartY);
                                applyVideoTransform(v, false, false);
                                e.preventDefault();
                            }
                        }, { passive: false });

                        v.addEventListener('touchend', function(e) {
                            var z = v.__xbZoom;
                            if (e.touches.length < 2) {
                                z.pinching = false;
                                showFocalReticle(z.startMidX, z.startMidY, z.scale, false);
                            }
                            if (e.touches.length === 0) z.panning = false;
                        }, { passive: true });
                    }

                    window.__xbSetVideoZoom = function(targetScale) {
                        var videos = document.querySelectorAll('video');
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

                    function boostVideoQuality() {
                        try {
                            if (typeof window.jwplayer === 'function') {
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
                        try {
                            if (window.hls && window.hls.levels && window.hls.levels.length > 1) {
                                window.hls.nextLevel = window.hls.levels.length - 1;
                            }
                        } catch (e) {}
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
                        var videos = document.querySelectorAll('video');
                        var removed = 0;
                        videos.forEach(function(v) {
                            v.setAttribute('playsinline', '');
                            v.setAttribute('webkit-playsinline', '');
                            v.playsInline = true;
                            if (!v.hasAttribute('controls')) {
                                v.setAttribute('controls', 'true');
                            }
                            if (v.preload === 'none' || !v.preload) {
                                v.preload = 'auto';
                            }
                            window.__xbApplySharpness(v);
                            attachPinchZoom(v);

                            var rect = v.getBoundingClientRect();
                            if (rect.width < 240 || rect.height < 135) return;

                            var parent = v.parentElement;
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
                        var videos = document.querySelectorAll('video');
                        var target = null;
                        for (var i = 0; i < videos.length; i++) {
                            var vid = videos[i];
                            if (!target || vid.readyState > target.readyState || !vid.paused) {
                                target = vid;
                            }
                        }
                        if (window.AndroidVideoBridge) {
                            if (target) {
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
                        var videos = document.querySelectorAll('video');
                        videos.forEach(function(v) {
                            window.__xbApplySharpness(v);
                            attachPinchZoom(v);
                            if (v.__xbBound) return;
                            v.__xbBound = true;
                            ['play', 'pause', 'ratechange', 'volumechange', 'loadedmetadata', 'timeupdate'].forEach(function(evt) {
                                v.addEventListener(evt, reportVideoState, { passive: true });
                            });
                            v.addEventListener('loadedmetadata', boostVideoQuality, { passive: true });
                        });
                    }

                    window.__xbScanVideos = function() {
                        normalizeCleanBlankLinks();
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
            var videos = document.querySelectorAll('video');
            var target = null;
            for (var i = 0; i < videos.length; i++) {
                if (!target || !videos[i].paused || videos[i].readyState > target.readyState) target = videos[i];
            }
            if (target) {
                var next = Math.max(0, (target.currentTime || 0) + ($deltaSeconds));
                if (target.duration && isFinite(target.duration)) {
                    next = Math.min(target.duration, next);
                }
                target.currentTime = next;
                return true;
            }
            return false;
        })();
    """.trimIndent()

    fun buildSetSpeedJs(speed: Float): String = """
        (function() {
            var videos = document.querySelectorAll('video');
            var changed = false;
            videos.forEach(function(v) {
                v.playbackRate = $speed;
                changed = true;
            });
            if (window.__xbScanVideos) window.__xbScanVideos();
            return changed;
        })();
    """.trimIndent()

    fun buildSetMutedJs(muted: Boolean): String = """
        (function() {
            var videos = document.querySelectorAll('video');
            var changed = false;
            videos.forEach(function(v) {
                v.muted = $muted;
                changed = true;
            });
            if (window.__xbScanVideos) window.__xbScanVideos();
            return changed;
        })();
    """.trimIndent()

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
}
