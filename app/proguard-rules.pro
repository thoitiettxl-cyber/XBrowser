# XBrowser Turbo v6.0 Commercial Edition R8 / ProGuard Rules

# Preserve all WebView JavaScript Bridge methods and anonymous bridge classes
-keepattributes *Annotation*
-keepclassmembers class com.xbrowser.turbo.** {
    @android.webkit.JavascriptInterface <methods>;
}
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Preserve Android Components (Service, Widget Receiver, FileProvider)
-keep class com.xbrowser.turbo.BackgroundDownloadService { *; }
-keep class com.xbrowser.turbo.XBrowserSearchWidgetProvider { *; }
-keep class androidx.core.content.FileProvider { *; }

# Preserve ZXing QR/Barcode Core
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**

# Preserve AndroidX WebKit & Media3 ExoPlayer (Engine+ v7.0)
-keep class androidx.webkit.** { *; }
-dontwarn androidx.webkit.**
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**
-dontwarn org.chromium.**

# Preserve reflection / JSON / crypto models
-keep class org.json.** { *; }
-dontwarn java.lang.invoke.StringConcatFactory
-dontwarn javax.annotation.**
