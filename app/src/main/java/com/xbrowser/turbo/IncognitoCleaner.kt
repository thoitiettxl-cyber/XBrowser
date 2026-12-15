package com.xbrowser.turbo

import android.content.Context
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewDatabase
import java.io.File

object IncognitoCleaner {

    fun wipeAllData(context: Context, webViews: List<WebView>) {
        webViews.forEach { webView ->
            runCatching {
                webView.stopLoading()
                webView.clearHistory()
                webView.clearCache(true)
                webView.clearFormData()
                webView.clearSslPreferences()
                webView.loadUrl("about:blank")
            }
        }

        runCatching {
            val cookieManager = CookieManager.getInstance()
            cookieManager.removeAllCookies(null)
            cookieManager.removeSessionCookies(null)
            cookieManager.flush()
        }

        runCatching {
            WebStorage.getInstance().deleteAllData()
        }

        runCatching {
            WebViewDatabase.getInstance(context).clearHttpAuthUsernamePassword()
        }

        runCatching {
            deleteWebViewCacheDir(context.cacheDir)
            deleteWebViewCacheDir(context.codeCacheDir)
            val appWebViewDir = File(context.applicationInfo.dataDir, "app_webview")
            if (appWebViewDir.exists()) {
                val cacheFolder = File(appWebViewDir, "Default/Cache")
                val codeCacheFolder = File(appWebViewDir, "Default/Code Cache")
                val serviceWorkerFolder = File(appWebViewDir, "Default/Service Worker")
                cacheFolder.deleteRecursively()
                codeCacheFolder.deleteRecursively()
                serviceWorkerFolder.deleteRecursively()
            }
        }
    }

    private fun deleteWebViewCacheDir(root: File?) {
        if (root == null || !root.exists()) return
        root.listFiles()?.forEach { child ->
            val name = child.name.lowercase()
            if (name.contains("webview") || name.contains("chromium") || name.contains("http")) {
                child.deleteRecursively()
            }
        }
    }
}
