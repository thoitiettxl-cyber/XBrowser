package com.xbrowser.turbo

import android.Manifest
import android.annotation.SuppressLint
import android.app.DownloadManager
import android.app.PictureInPictureParams
import android.app.SearchManager
import android.app.role.RoleManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Base64
import android.util.Rational
import android.view.GestureDetector
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.net.http.SslError
import android.webkit.SslErrorHandler
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.PermissionRequest
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import android.media.MediaPlayer
import android.media.PlaybackParams
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.GTranslate
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.abs

internal object CinemaColors {
    var BgAmoled by mutableStateOf(Color(0xFF060913))
    var Surface by mutableStateOf(Color(0xFF0D1426))
    var SurfaceHigh by mutableStateOf(Color(0xFF16203A))
    var Border by mutableStateOf(Color(0xFF293A5C))
    var Crimson by mutableStateOf(Color(0xFFFF5C8A))
    var Flame by mutableStateOf(Color(0xFFFF9F6A))
    var Gold by mutableStateOf(Color(0xFFF7C95C))
    var Cyan by mutableStateOf(Color(0xFF7DF4FF))
    var Emerald by mutableStateOf(Color(0xFF45D6A0))
    var Violet by mutableStateOf(Color(0xFF8B5CFF))
    var TextPrimary by mutableStateOf(Color(0xFFF5F8FF))
    var TextSecondary by mutableStateOf(Color(0xFFA8B5D1))
    var TextMuted by mutableStateOf(Color(0xFF6C7A99))
    var isLightTheme by mutableStateOf(false)

    // Customizable Liquid Glass parameters
    var liquidGlassEnabled by mutableStateOf(true)
    var glassOpacity by mutableFloatStateOf(0.58f)
    var glassBorderGlow by mutableFloatStateOf(0.52f)
    var glassCornerDp by mutableIntStateOf(24)
    var glassTintHex by mutableLongStateOf(0xFF4F8DFFL)

    val glassTintColor: Color
        get() = Color(glassTintHex)

    fun glassCardBrush(elevated: Boolean = false): Brush {
        if (!liquidGlassEnabled) {
            val base = if (elevated) SurfaceHigh else Surface
            return Brush.verticalGradient(listOf(base, base))
        }
        val alphaTop = (glassOpacity * (if (elevated) 1.02f else 0.94f)).coerceIn(0.30f, 0.96f)
        val alphaBot = (glassOpacity * (if (elevated) 0.90f else 0.80f)).coerceIn(0.24f, 0.92f)
        val sheen = if (isLightTheme) Color.White.copy(alpha = alphaTop) else Color.White.copy(alpha = alphaTop * 0.16f)
        val body = if (isLightTheme) Surface.copy(alpha = alphaBot) else Surface.copy(alpha = alphaBot)
        return Brush.verticalGradient(listOf(sheen, body))
    }

    fun glassBorderBrush(accentOverride: Color? = null): Brush {
        if (!liquidGlassEnabled) {
            val c = (accentOverride ?: Border).copy(alpha = 0.65f)
            return Brush.linearGradient(listOf(c, c))
        }
        val glow = glassBorderGlow.coerceIn(0.12f, 1f)
        val spec = if (isLightTheme) Color.White.copy(alpha = (glow * 0.85f).coerceAtMost(0.88f))
        else Color.White.copy(alpha = glow * 0.34f)
        val mid = (accentOverride ?: glassTintColor).copy(alpha = glow * 0.36f)
        val tail = Border.copy(alpha = 0.26f)
        return Brush.linearGradient(listOf(spec, mid, tail))
    }

    fun applyTheme(preset: AppThemePreset) {
        isLightTheme = (preset == AppThemePreset.LIQUID_GLASS_LIGHT || preset == AppThemePreset.DAYLIGHT_PRO)
        when (preset) {
            AppThemePreset.LIQUID_GLASS_DARK -> {
                BgAmoled = Color(0xFF060913)
                Surface = Color(0xFF0D1426)
                SurfaceHigh = Color(0xFF16203A)
                Border = Color(0xFF293A5C)
                Crimson = Color(0xFFFF5C8A)
                Flame = Color(0xFFFF9F6A)
                Gold = Color(0xFFF7C95C)
                Cyan = Color(0xFF7DF4FF)
                Emerald = Color(0xFF45D6A0)
                Violet = Color(0xFF8B5CFF)
                TextPrimary = Color(0xFFF5F8FF)
                TextSecondary = Color(0xFFA8B5D1)
                TextMuted = Color(0xFF6C7A99)
            }
            AppThemePreset.LIQUID_GLASS_LIGHT -> {
                BgAmoled = Color(0xFFEAF1FB)
                Surface = Color(0xFFF9FBFF)
                SurfaceHigh = Color(0xFFFFFFFF)
                Border = Color(0xFFC5D6EE)
                Crimson = Color(0xFFE11D48)
                Flame = Color(0xFFEA580C)
                Gold = Color(0xFFD97706)
                Cyan = Color(0xFF4F8DFF)
                Emerald = Color(0xFF059669)
                Violet = Color(0xFF8B5CFF)
                TextPrimary = Color(0xFF111827)
                TextSecondary = Color(0xFF475569)
                TextMuted = Color(0xFF64748B)
            }
            AppThemePreset.AMOLED_CYBER -> {
                BgAmoled = Color(0xFF05060A)
                Surface = Color(0xFF0E121D)
                SurfaceHigh = Color(0xFF161D2E)
                Border = Color(0xFF25304A)
                Crimson = Color(0xFFFF2E5E)
                Flame = Color(0xFFFF783B)
                Gold = Color(0xFFFFD166)
                Cyan = Color(0xFF00E5FF)
                Emerald = Color(0xFF00E676)
                Violet = Color(0xFF9B6BFF)
                TextPrimary = Color(0xFFF5F8FF)
                TextSecondary = Color(0xFF94A3C0)
                TextMuted = Color(0xFF5D6A88)
            }
            AppThemePreset.CRIMSON_PRO -> {
                BgAmoled = Color(0xFF0F0D14)
                Surface = Color(0xFF191522)
                SurfaceHigh = Color(0xFF251E33)
                Border = Color(0xFF3B2F52)
                Crimson = Color(0xFFFB542B)
                Flame = Color(0xFFFF7A33)
                Gold = Color(0xFFFFC857)
                Cyan = Color(0xFF4C9AFF)
                Emerald = Color(0xFF2EE59D)
                Violet = Color(0xFFA77BFF)
                TextPrimary = Color(0xFFFFF8F5)
                TextSecondary = Color(0xFFB8AFC9)
                TextMuted = Color(0xFF7B7191)
            }
            AppThemePreset.EMERALD_PRO -> {
                BgAmoled = Color(0xFF06110D)
                Surface = Color(0xFF0C1C16)
                SurfaceHigh = Color(0xFF132920)
                Border = Color(0xFF1F4032)
                Crimson = Color(0xFFFF4D6D)
                Flame = Color(0xFFFF8A3D)
                Gold = Color(0xFFF4D35E)
                Cyan = Color(0xFF00D2A0)
                Emerald = Color(0xFF18E070)
                Violet = Color(0xFF56CFE1)
                TextPrimary = Color(0xFFF0FFF8)
                TextSecondary = Color(0xFF94C2AF)
                TextMuted = Color(0xFF5A8774)
            }
            AppThemePreset.OCEAN_GLASS -> {
                BgAmoled = Color(0xFF06101B)
                Surface = Color(0xFF0C1C2E)
                SurfaceHigh = Color(0xFF122842)
                Border = Color(0xFF1E3E63)
                Crimson = Color(0xFFFF477E)
                Flame = Color(0xFFFF8552)
                Gold = Color(0xFFFFD166)
                Cyan = Color(0xFF38BDF8)
                Emerald = Color(0xFF34D399)
                Violet = Color(0xFF818CF8)
                TextPrimary = Color(0xFFF0F8FF)
                TextSecondary = Color(0xFF93B4D4)
                TextMuted = Color(0xFF5B7B9C)
            }
            AppThemePreset.DAYLIGHT_PRO -> {
                BgAmoled = Color(0xFFF3F5FA)
                Surface = Color(0xFFFFFFFF)
                SurfaceHigh = Color(0xFFE7ECF5)
                Border = Color(0xFFD0D8E8)
                Crimson = Color(0xFFE11D48)
                Flame = Color(0xFFEA580C)
                Gold = Color(0xFFD97706)
                Cyan = Color(0xFF0284C7)
                Emerald = Color(0xFF059669)
                Violet = Color(0xFF7C3AED)
                TextPrimary = Color(0xFF0F172A)
                TextSecondary = Color(0xFF475569)
                TextMuted = Color(0xFF64748B)
            }
        }
    }
}

class MainActivity : ComponentActivity() {

    private val tabs = mutableStateListOf<BrowserTab>()
    private var activeTabId by mutableStateOf("")

    private var adBlockEnabled by mutableStateOf(true)
    private var youtubeAdBlockEnabled by mutableStateOf(true)
    private var desktopModeGlobal by mutableStateOf(false)
    private var vietnameseImeMode by mutableStateOf(VietnameseImeMode.TELEX)
    private var strictTabLock by mutableStateOf(true)
    private var userAgentProfile by mutableStateOf(UserAgentProfile.ANDROID_MOBILE)
    private var flagSecureEnabled by mutableStateOf(false)
    private var forceShowVideoDock by mutableStateOf(false)
    private var selectedEngine by mutableStateOf(SearchEngine.GOOGLE)

    // Default-browser daily-driver state
    private var isDefaultBrowserState by mutableStateOf(false)
    private var wipeOnExitEnabled by mutableStateOf(false)
    private var restoreTabsEnabled by mutableStateOf(true)
    private var saveHistoryEnabled by mutableStateOf(true)
    private var webTextZoom by mutableIntStateOf(100)

    private var showLibrarySheet by mutableStateOf(false)
    private var libraryTabIndex by mutableIntStateOf(0) // 0=Bookmarks, 1=History, 2=Downloads
    private val bookmarksList = mutableStateListOf<BookmarkItem>()
    private val historyList = mutableStateListOf<HistoryItem>()
    private val downloadsList = mutableStateListOf<DownloadRecord>()

    private var showFindBar by mutableStateOf(false)
    private var findQuery by mutableStateOf("")
    private var findMatchCurrent by mutableIntStateOf(0)
    private var findMatchTotal by mutableIntStateOf(0)

    // Voice Search Dual-Engine state (Inline SpeechRecognizer + System RecognizerIntent fallback)
    private var voiceSearchLanguage by mutableStateOf("vi-VN")
    private var showVoiceSheet by mutableStateOf(false)
    private var voiceIsListening by mutableStateOf(false)
    private var voicePartialText by mutableStateOf("")
    private var voiceErrorText by mutableStateOf<String?>(null)
    private var voiceRmsLevel by mutableFloatStateOf(0f)
    private val voiceCandidates = mutableStateListOf<String>()
    private var speechRecognizer: SpeechRecognizer? = null

    private data class LinkContextInfo(
        val linkUrl: String,
        val imageUrl: String
    )
    private data class PendingJsDialog(
        val type: String, // "alert", "confirm", "prompt"
        val host: String,
        val message: String,
        val defaultValue: String = "",
        val jsResult: JsResult? = null,
        val jsPromptResult: JsPromptResult? = null
    )
    private data class PendingWebPermission(
        val host: String,
        val summary: String,
        val androidPermissions: Array<String>,
        val onGrant: () -> Unit,
        val onDeny: () -> Unit
    )
    private data class PendingExternalIntent(
        val appLabel: String,
        val targetUrl: String,
        val launchIntent: Intent,
        val fallbackUrl: String? = null
    )
    private data class PendingLinkRepair(
        val original: String,
        val repairedUrl: String,
        val reason: String
    )
    private data class CleanUrlUndo(
        val originalUrl: String,
        val cleanedUrl: String,
        val removedCount: Int,
        val tabId: String
    )
    private data class InputResolution(
        val url: String,
        val repair: LinkRepairResult?,
        val cleanedCount: Int,
        val beforeCleanUrl: String
    )

    private var linkContextMenu by mutableStateOf<LinkContextInfo?>(null)
    private var pendingLinkRepair by mutableStateOf<PendingLinkRepair?>(null)
    private var cleanUrlUndo by mutableStateOf<CleanUrlUndo?>(null)
    private var googleBannerDismissed by mutableStateOf(false)
    private var pendingJsDialog by mutableStateOf<PendingJsDialog?>(null)
    private var pendingWebPermission by mutableStateOf<PendingWebPermission?>(null)
    private var pendingExternalIntent by mutableStateOf<PendingExternalIntent?>(null)
    private var pendingFilePathCallback: ValueCallback<Array<Uri>>? = null
    private var pendingRuntimePermCallback: ((Boolean) -> Unit)? = null

    private val defaultBrowserRoleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        refreshDefaultBrowserStatus()
        if (isDefaultBrowserState) {
            showTransientStatus("✅ XBrowser đã trở thành Trình duyệt mặc định!")
        }
    }

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val cb = pendingFilePathCallback
        pendingFilePathCallback = null
        if (cb == null) return@registerForActivityResult
        if (result.resultCode != RESULT_OK || result.data == null) {
            cb.onReceiveValue(null)
            return@registerForActivityResult
        }
        val data = result.data
        val uris = mutableListOf<Uri>()
        val clip = data?.clipData
        if (clip != null) {
            for (i in 0 until clip.itemCount) {
                clip.getItemAt(i)?.uri?.let { uris.add(it) }
            }
        } else {
            data?.data?.let { uris.add(it) }
        }
        cb.onReceiveValue(if (uris.isEmpty()) null else uris.toTypedArray())
    }

    private val runtimePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val cb = pendingRuntimePermCallback
        pendingRuntimePermCallback = null
        cb?.invoke(grants.values.any { it })
    }

    private val voiceIntentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()?.trim().orEmpty()
            if (spoken.isNotBlank()) {
                showVoiceSheet = false
                executeVoiceSearchQuery(spoken)
            }
        }
    }

    private val addonFilePickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            installChromeAddonFromLocalUri(uri)
        }
    }

    private val googleSyncCreateDocLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            saveGoogleSyncToNewUri(uri)
        }
    }

    private val googleSyncOpenDocLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            restoreGoogleSyncFromUri(uri)
        }
    }

    private val vaultImportLauncher = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (!uris.isNullOrEmpty()) {
            importFilesIntoVault(uris)
        }
    }

    private val qrImagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            lifecycleScope.launch {
                val decoded = kotlinx.coroutines.withContext(Dispatchers.IO) {
                    QrDecodeHelper.decodeFromUri(this@MainActivity, uri)
                }
                if (!decoded.isNullOrBlank()) {
                    qrScannedValue = decoded
                    showQrScannerSheet = true
                    showTransientStatus("✅ Đã quét mã QR từ ảnh!")
                } else {
                    showTransientStatus("⚠️ Không tìm thấy mã QR / mã vạch trong ảnh đã chọn")
                }
            }
        }
    }

    private val subtitleFilePickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            lifecycleScope.launch {
                val cues = SubtitleFileParser.readFromUri(this@MainActivity, uri)
                if (cues.isNotEmpty()) {
                    val fileName = queryFileDisplayName(uri).orEmpty().ifBlank { "Phu_de_ngoai.srt" }
                    externalSubtitleCues = cues
                    externalSubtitleName = fileName
                    bilingualSubtitlesEnabled = true
                    saveCommercialUiPrefs()
                    applySubtitleConfigToTab(currentTab(), pushExternalCues = true)
                    showTransientStatus("🇨🇳 Đã nạp $fileName (${cues.size} câu Trung–Việt)")
                } else {
                    showTransientStatus("⚠️ Không đọc được tệp phụ đề (.srt / .vtt / .ass)")
                }
            }
        }
    }

    private var blockedAdsCount by mutableIntStateOf(0)
    private var blockedPopupsCount by mutableIntStateOf(0)

    private val speedDials = mutableStateListOf<SpeedDialItem>().apply {
        addAll(BrowserDefaults.defaultSpeedDials)
    }

    private var showShieldSheet by mutableStateOf(false)
    private var showTabSheet by mutableStateOf(false)
    private var showUpdateSheet by mutableStateOf(false)
    private var showStreamSheet by mutableStateOf(false)
    private var showVaultSheet by mutableStateOf(false)
    private var showThemeAddonsSheet by mutableStateOf(false)
    private var showSpeedTestSheet by mutableStateOf(false)
    private var speedTestSnapshot by mutableStateOf(SpeedTestSnapshot())
    private var speedTestJob: Job? = null
    private var showGoogleSyncSheet by mutableStateOf(false)
    private var googleSyncProfile by mutableStateOf(GoogleSyncProfile())
    private var isGoogleSyncing by mutableStateOf(false)
    private var showGeminiSheet by mutableStateOf(false)
    private var geminiWebView: WebView? = null
    private var geminiIsLoading by mutableStateOf(false)
    private var geminiProgress by mutableIntStateOf(0)
    private var pendingGeminiPrompt by mutableStateOf<String?>(null)
    private var pendingOpenGeminiAfterLogin by mutableStateOf(false)
    private var voiceTargetGemini by mutableStateOf(false)

    // v5.0 Flagship Premium State (Biometrics, AES-256, Per-Site, TTS, Tab Freezer, Mini Player, Subtitles, Smart AI Select, Queue, QR)
    private var biometricVaultEnabled by mutableStateOf(false)
    private var biometricIncognitoLockEnabled by mutableStateOf(false)
    private var incognitoLocked by mutableStateOf(false)
    private var vaultAes256Enabled by mutableStateOf(false)
    private var tabFreezerEnabled by mutableStateOf(true)
    private var bilingualSubtitlesEnabled by mutableStateOf(false)
    private var subtitleDisplayMode by mutableStateOf(SubtitleDisplayMode.ZH_VI_PINYIN)
    private var subtitleFontSizePx by mutableIntStateOf(16)
    private var subtitleOffsetMs by mutableLongStateOf(0L)
    private var showSubtitleSheet by mutableStateOf(false)
    private var externalSubtitleCues by mutableStateOf<List<SubtitleCue>>(emptyList())
    private var externalSubtitleName by mutableStateOf("")
    private var smartLinkRepairEnabled by mutableStateOf(false)
    private var cleanUrlEnabled by mutableStateOf(true)
    private var antiPhishingEnabled by mutableStateOf(true)
    private var hapticsEnabled by mutableStateOf(true)
    private var antiWebViewStealthEnabled by mutableStateOf(true)
    private var fingerprintShieldEnabled by mutableStateOf(true)
    private var activeExoStream by mutableStateOf<NativeExoStreamRequest?>(null)

    private var showOnboarding by mutableStateOf(false)
    private var showPrivacyDashboard by mutableStateOf(false)
    private var privacyStats by mutableStateOf(PrivacyStatsSnapshot())
    private var storageSnapshot by mutableStateOf(StorageUsageSnapshot())
    private var dynamicFilterCount by mutableIntStateOf(0)
    private var dynamicFilterError by mutableStateOf<String?>(null)
    private var isUpdatingDynamicFilters by mutableStateOf(false)
    private var showPasswordVault by mutableStateOf(false)
    private var passwordVaultUnlocked by mutableStateOf(false)
    private val savedCredentials = mutableStateListOf<SavedCredential>()
    private var pendingPhishingAlert by mutableStateOf<PhishingAlert?>(null)
    private var pendingPhishingUrl by mutableStateOf<String?>(null)
    private var pendingSslErrorHandler: SslErrorHandler? = null

    private var showSiteSettingsSheet by mutableStateOf(false)
    private var showDownloadQueueSheet by mutableStateOf(false)
    private var showQrScannerSheet by mutableStateOf(false)
    private var qrScannedValue by mutableStateOf<String?>(null)

    private var readAloudEngine: ReadAloudEngine? = null
    private var readAloudState by mutableStateOf(ReadAloudState())

    private var selectedWebText by mutableStateOf("")
    private var selectedWebTranslation by mutableStateOf<String?>(null)
    private var isTranslatingSelection by mutableStateOf(false)

    private var miniPlayerStreamUrl by mutableStateOf<String?>(null)
    private var miniPlayerTitle by mutableStateOf("")
    private var miniPlayerSourceTabId by mutableStateOf("")
    private var appThemePreset by mutableStateOf(AppThemePreset.LIQUID_GLASS_DARK)
    private var bottomAddressBarEnabled by mutableStateOf(false)
    private var pinnedDownloadBarEnabled by mutableStateOf(false)
    private var floatingVideoPinEnabled by mutableStateOf(true)
    private var webNightModeEnabled by mutableStateOf(false)
    private var autoHttpsUpgradeEnabled by mutableStateOf(true)
    private var isInstallingAddon by mutableStateOf(false)
    private val installedAddons = mutableStateListOf<InstalledChromeAddon>()
    private var vaultUnlocked by mutableStateOf(false)
    private var bossKeyStealthMode by mutableStateOf(false)
    private var saveToPrivateVault by mutableStateOf(true)
    private var dnsBoostProvider by mutableStateOf(DnsBoostProvider.CLOUDFLARE)
    private var sleepTimerOption by mutableStateOf(SleepTimerOption.OFF)
    private var sleepRemainingSec by mutableIntStateOf(0)
    private val vaultItems = mutableStateListOf<VaultMediaItem>()
    private var activeVaultPreview by mutableStateOf<VaultMediaItem?>(null)
    private var downloadThreadProfile by mutableStateOf(DownloadThreadProfile.THREADS_64)
    private var hyperDownloadState by mutableStateOf(HyperDownloadState())
    private var activeDownloadJob: Job? = null
    private val sessionPlaybackPositions = mutableMapOf<String, Int>()
    private var backgroundPlayGlobal by mutableStateOf(true)
    private var isCheckingUpdate by mutableStateOf(false)
    private var updateResult by mutableStateOf<AppUpdater.CheckResult?>(null)
    private var isDownloadingUpdate by mutableStateOf(false)
    private var downloadBytesGot by mutableLongStateOf(0L)
    private var downloadBytesTotal by mutableLongStateOf(0L)
    private var downloadedApkFile by mutableStateOf<File?>(null)
    private var updateDownloadError by mutableStateOf<String?>(null)
    private var autoUpdateEnabled by mutableStateOf(true)
    private var updateRepoInput by mutableStateOf(AppUpdater.DEFAULT_REPO)
    private var statusBanner by mutableStateOf<String?>(null)
    private var isInPipMode by mutableStateOf(false)

    // Fullscreen video state
    private var customFullscreenView by mutableStateOf<View?>(null)
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var showFullscreenHud by mutableStateOf(false)
    private var fullscreenZoomScale by mutableFloatStateOf(1.0f)
    private var fullscreenTouchLocked by mutableStateOf(false)
    private var fullscreenGestureHud by mutableStateOf<String?>(null)
    private var fullscreenHolding2x by mutableStateOf(false)
    private var fullscreenContainerRef: ZoomableFullscreenFrameLayout? = null
    private var currentScreenBrightness by mutableFloatStateOf(-1f)

    private var webViewHostContainer: FrameLayout? = null

    private val mobileDefaultUserAgent: String by lazy {
        WebSettings.getDefaultUserAgent(this)
    }

    private val desktopUserAgent =
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    private val iosSafariUserAgent =
        "Mozilla/5.0 (iPhone; CPU iPhone OS 18_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.0 Mobile/15E148 Safari/604.1"

    private fun currentUserAgentString(): String = when (userAgentProfile) {
        UserAgentProfile.ANDROID_MOBILE -> mobileDefaultUserAgent
        UserAgentProfile.DESKTOP_PC -> desktopUserAgent
        UserAgentProfile.IOS_SAFARI -> iosSafariUserAgent
    }

    private val speedSteps = listOf(1.0f, 1.25f, 1.5f, 2.0f, 3.0f)
    private val audioBoostSteps = listOf(100, 150, 200, 300)

    override fun onCreate(savedInstanceState: Bundle?) {
        CrashGuardManager.install(this)
        WebView.enableSlowWholeDocumentDraw()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#060913")),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#060913"))
        )

        loadCommercialUiPrefs()
        applyFlagSecure(flagSecureEnabled)
        refreshDefaultBrowserStatus()
        refreshLibraryLists()
        speedDials.clear()
        speedDials.addAll(BrowserDataStore.loadSpeedDials(this))
        refreshInstalledAddons()
        speedTestSnapshot = NetworkSpeedTester.loadLastResult(this)
        googleSyncProfile = GoogleAccountSyncManager.loadProfile(this).let { loaded ->
            if (!loaded.isSignedIn && GoogleAccountSyncManager.hasGoogleAuthCookie()) {
                loaded.copy(isSignedIn = true)
            } else loaded
        }
        autoUpdateEnabled = AppUpdater.autoCheck(this)
        updateRepoInput = AppUpdater.repo(this)
        refreshVaultItems()
        vaultAes256Enabled = VaultCryptoEngine.isVaultEncryptionEnabled(this)
        privacyStats = PrivacyStatsManager.load(this)
        showOnboarding = !getSharedPreferences("xb_ui_prefs", Context.MODE_PRIVATE)
            .getBoolean("onboarding_done_v6", false)
        lifecycleScope.launch(Dispatchers.IO) {
            val loaded = DynamicAdFilterManager.loadCachedFromDisk(this@MainActivity)
            runOnUiThread {
                dynamicFilterCount = loaded
                if (loaded == 0) {
                    refreshDynamicAdFilters(silent = true)
                }
            }
        }
        readAloudEngine = ReadAloudEngine(this) { st ->
            runOnUiThread { readAloudState = st }
        }
        DownloadQueueManager.onTaskCompletedCallback = { task, location ->
            BrowserDataStore.recordDownload(
                context = this@MainActivity,
                fileName = task.fileName,
                url = task.url,
                location = location,
                inVault = task.saveToVault
            )
            refreshLibraryLists()
            if (task.saveToVault) refreshVaultItems()
            showTransientStatus("✅ Tải nền xong: ${task.fileName}")
        }

        CookieManager.getInstance().apply {
            setAcceptCookie(true)
        }

        // Restore previous normal tabs if enabled
        val restored = if (restoreTabsEnabled) BrowserDataStore.loadSessionTabs(this) else (emptyList<SavedTabEntry>() to 0)
        if (restored.first.isNotEmpty()) {
            restored.first.forEach { entry ->
                val t = BrowserTab(initialUrl = entry.url, isIncognito = false).apply {
                    if (entry.title.isNotBlank()) title = entry.title
                }
                tabs.add(t)
            }
            val safeIdx = restored.second.coerceIn(0, tabs.lastIndex)
            activeTabId = tabs[safeIdx].id
            val active = tabs[safeIdx]
            if (!active.isHomePage) {
                loadInputInTab(active, active.url)
            }
        } else {
            val initialTab = BrowserTab()
            tabs.add(initialTab)
            activeTabId = initialTab.id
        }

        handleIncomingIntent(intent)

        setContent {
            val darkScheme = darkColorScheme(
                primary = CinemaColors.Crimson,
                secondary = CinemaColors.Cyan,
                background = CinemaColors.BgAmoled,
                surface = CinemaColors.Surface,
                onPrimary = Color.White,
                onBackground = CinemaColors.TextPrimary,
                onSurface = CinemaColors.TextPrimary
            )

            MaterialTheme(colorScheme = darkScheme) {
                XBrowserRoot()
            }
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode = isInPictureInPictureMode
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onPause() {
        super.onPause()
        if (restoreTabsEnabled) {
            BrowserDataStore.saveSessionTabs(applicationContext, tabs.toList(), activeTabId)
        }
        runCatching { CookieManager.getInstance().flush() }
        if (!backgroundPlayGlobal && !isInPipMode) {
            tabs.forEach { it.webView?.onPause() }
        }
    }

    override fun onStop() {
        super.onStop()
        if (biometricVaultEnabled || PrivateVaultManager.getVaultPin(this).isNotEmpty()) {
            vaultUnlocked = false
            activeVaultPreview = null
        }
        if (biometricIncognitoLockEnabled && tabs.any { it.isIncognito }) {
            incognitoLocked = true
        }
        passwordVaultUnlocked = false
    }

    override fun onResume() {
        super.onResume()
        refreshDefaultBrowserStatus()
        val cur = tabs.firstOrNull { it.id == activeTabId }
        cur?.webView?.onResume()
        cur?.webView?.resumeTimers()
        if (cur != null) cur.isFrozen = false
    }

    override fun onDestroy() {
        stopVoiceSearch(closeSheet = true)
        readAloudEngine?.release()
        readAloudEngine = null
        VaultCryptoEngine.clearTempDecryptedCache(applicationContext)
        if (restoreTabsEnabled && !wipeOnExitEnabled) {
            BrowserDataStore.saveSessionTabs(applicationContext, tabs.toList(), activeTabId)
        }
        val allWebViews = tabs.mapNotNull { it.webView }
        geminiWebView?.let { gw ->
            (gw.parent as? ViewGroup)?.removeView(gw)
            runCatching {
                gw.stopLoading()
                gw.destroy()
            }
        }
        geminiWebView = null
        tabs.forEach { tab ->
            tab.webView?.let { wv ->
                (wv.parent as? ViewGroup)?.removeView(wv)
                wv.destroy()
            }
            tab.webView = null
        }
        if (wipeOnExitEnabled) {
            IncognitoCleaner.wipeAllData(applicationContext, allWebViews)
            BrowserDataStore.clearSessionTabs(applicationContext)
        } else {
            runCatching { CookieManager.getInstance().flush() }
        }
        super.onDestroy()
    }

    private fun currentTab(): BrowserTab {
        return tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
    }

    private fun applyFlagSecure(enabled: Boolean) {
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    private fun showTransientStatus(message: String) {
        statusBanner = message
    }

    private fun createNewTab(initialUrl: String = "", incognito: Boolean = false) {
        val tab = BrowserTab(initialUrl = initialUrl, isIncognito = incognito)
        tabs.add(tab)
        activeTabId = tab.id
        if (initialUrl.isNotBlank()) {
            loadInputInTab(tab, initialUrl)
        }
        if (restoreTabsEnabled) {
            BrowserDataStore.saveSessionTabs(this, tabs.toList(), activeTabId)
        }
    }

    private fun closeTab(tabId: String) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index < 0) return

        val removed = tabs.removeAt(index)
        runCatching { removed.documentStartHandler?.remove() }
        removed.documentStartHandler = null
        TabThumbnailCache.remove(removed.id)
        removed.webView?.let { wv ->
            if (removed.isIncognito || wipeOnExitEnabled) {
                wv.clearHistory()
                wv.clearFormData()
            }
            (wv.parent as? ViewGroup)?.removeView(wv)
            wv.destroy()
        }
        removed.webView = null

        if (tabs.isEmpty()) {
            val fresh = BrowserTab()
            tabs.add(fresh)
            activeTabId = fresh.id
        } else if (activeTabId == tabId) {
            val nextIdx = index.coerceAtMost(tabs.lastIndex)
            activeTabId = tabs[nextIdx].id
            val nextActive = tabs[nextIdx]
            if (!nextActive.isHomePage && nextActive.webView == null) {
                loadInputInTab(nextActive, nextActive.url)
            }
        }
        if (restoreTabsEnabled) {
            BrowserDataStore.saveSessionTabs(this, tabs.toList(), activeTabId)
        }
    }

    private fun refreshDefaultBrowserStatus() {
        isDefaultBrowserState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val rm = getSystemService(RoleManager::class.java)
                rm?.isRoleHeld(RoleManager.ROLE_BROWSER) == true
            }.getOrDefault(false)
        } else {
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
                val res = packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
                res?.activityInfo?.packageName == packageName
            }.getOrDefault(false)
        }
    }

    private fun requestDefaultBrowserRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_BROWSER)) {
                if (rm.isRoleHeld(RoleManager.ROLE_BROWSER)) {
                    isDefaultBrowserState = true
                    showTransientStatus("✅ XBrowser đang là Trình duyệt mặc định trên máy!")
                    return
                }
                runCatching {
                    defaultBrowserRoleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_BROWSER))
                    return
                }
            }
        }
        runCatching {
            startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
            showTransientStatus("Chọn XBrowser trong mục Ứng dụng trình duyệt")
        }.onFailure {
            showTransientStatus("Vào Cài đặt → Ứng dụng mặc định → Trình duyệt → XBrowser")
        }
    }

    private fun handleIncomingIntent(incoming: Intent?) {
        if (incoming == null) return
        val action = incoming.action ?: return
        var targetToOpen: String? = null
        when (action) {
            XBrowserSearchWidgetProvider.ACTION_SHORTCUT_INCOGNITO -> {
                createNewTab(incognito = true)
                showTransientStatus("🕵️ Đã mở Tab Ẩn Danh Mới")
                return
            }
            XBrowserSearchWidgetProvider.ACTION_SHORTCUT_QR -> {
                openQrScannerWithPermission()
                return
            }
            XBrowserSearchWidgetProvider.ACTION_SHORTCUT_VOICE -> {
                startVoiceSearch()
                return
            }
            XBrowserSearchWidgetProvider.ACTION_SHORTCUT_VAULT -> {
                openVaultOverlay()
                return
            }
            XBrowserSearchWidgetProvider.ACTION_WIDGET_GEMINI -> {
                openGeminiAssistant()
                return
            }
            XBrowserSearchWidgetProvider.ACTION_WIDGET_SEARCH -> {
                val cur = tabs.firstOrNull { it.id == activeTabId }
                if (cur != null && !cur.isHomePage) createNewTab(incognito = false)
                return
            }
            Intent.ACTION_VIEW -> {
                val dataStr = incoming.dataString?.trim()
                if (!dataStr.isNullOrBlank() &&
                    (dataStr.startsWith("http://", true) || dataStr.startsWith("https://", true))
                ) {
                    targetToOpen = dataStr
                }
            }
            Intent.ACTION_SEND -> {
                val shared = incoming.getStringExtra(Intent.EXTRA_TEXT)?.trim()
                if (!shared.isNullOrBlank()) {
                    val urlMatch = Regex("https?://\\S+", RegexOption.IGNORE_CASE).find(shared)?.value
                    targetToOpen = urlMatch ?: shared
                }
            }
            Intent.ACTION_WEB_SEARCH -> {
                val query = incoming.getStringExtra(SearchManager.QUERY)?.trim()
                if (!query.isNullOrBlank()) {
                    targetToOpen = query
                }
            }
        }
        val finalTarget = targetToOpen ?: return
        val current = tabs.firstOrNull { it.id == activeTabId }
        if (current != null && current.isHomePage && !current.isIncognito) {
            loadInputInTab(current, finalTarget)
        } else {
            createNewTab(initialUrl = finalTarget, incognito = false)
        }
    }

    private fun refreshLibraryLists() {
        bookmarksList.clear()
        bookmarksList.addAll(BrowserDataStore.listBookmarks(this))
        historyList.clear()
        historyList.addAll(BrowserDataStore.listHistory(this))
        downloadsList.clear()
        downloadsList.addAll(BrowserDataStore.listDownloads(this))
    }

    private fun toggleBookmarkForTab(tab: BrowserTab) {
        if (tab.isHomePage || tab.url.isBlank()) return
        val added = BrowserDataStore.toggleBookmark(this, tab.title, tab.url)
        refreshLibraryLists()
        triggerAutoGoogleSyncSilently()
        showTransientStatus(if (added) "★ Đã lưu vào Dấu trang!" else "☆ Đã gỡ khỏi Dấu trang")
    }

    private fun pinUrlToHomeSpeedDial(title: String, url: String) {
        if (url.isBlank()) return
        if (speedDials.any { it.url.equals(url, ignoreCase = true) }) {
            showTransientStatus("Trang này đã có trên Trang chủ")
            return
        }
        val cleanTitle = title.ifBlank { AdBlockEngine.extractBaseDomain(url).ifBlank { url } }
        speedDials.add(SpeedDialItem(title = cleanTitle, url = url, accentHex = 0xFF00E5FF))
        BrowserDataStore.saveSpeedDials(this, speedDials.toList())
        showTransientStatus("📌 Đã ghim \"$cleanTitle\" ra Trang chủ!")
    }

    private fun removeSpeedDialItem(id: String) {
        speedDials.removeAll { it.id == id }
        BrowserDataStore.saveSpeedDials(this, speedDials.toList())
        showTransientStatus("Đã gỡ lối tắt khỏi Trang chủ")
    }

    private fun sharePage(title: String, url: String) {
        if (url.isBlank()) return
        val cleanUrl = if (cleanUrlEnabled) {
            val r = CleanUrlEngine.clean(url)
            if (r.strippedCount > 0) {
                PrivacyStatsManager.increment(this, trackers = r.strippedCount.toLong())
                privacyStats = PrivacyStatsManager.load(this)
            }
            r.cleanedUrl
        } else url
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title.ifBlank { "XBrowser" })
            putExtra(Intent.EXTRA_TEXT, cleanUrl)
        }
        runCatching {
            startActivity(Intent.createChooser(sendIntent, "Chia sẻ liên kết"))
        }.onFailure {
            copyTextToClipboard(url)
        }
    }

    private fun printOrSavePdf(tab: BrowserTab) {
        val wv = tab.webView
        if (tab.isHomePage || wv == null) {
            showTransientStatus("Hãy mở trang web trước khi lưu PDF / in")
            return
        }
        runCatching {
            val pm = getSystemService(Context.PRINT_SERVICE) as PrintManager
            val jobName = (tab.title.ifBlank { "XBrowser_Page" }).take(42)
            val adapter = wv.createPrintDocumentAdapter(jobName)
            pm.print(jobName, adapter, PrintAttributes.Builder().build())
        }.onFailure {
            showTransientStatus("Không thể mở trình in PDF: ${it.message ?: "Lỗi"}")
        }
    }

    private fun translateCurrentPageToVietnamese(tab: BrowserTab) {
        if (tab.isHomePage || tab.url.isBlank()) {
            showTransientStatus("Hãy mở trang web cần dịch trước")
            return
        }
        if (tab.url.contains("translate.goog", ignoreCase = true) ||
            tab.url.contains("translate.google.com/translate", ignoreCase = true)
        ) {
            showTransientStatus("Trang này đang ở chế độ dịch Tiếng Việt")
            return
        }
        val encoded = runCatching { URLEncoder.encode(tab.url, "UTF-8") }.getOrDefault(tab.url)
        loadInputInTab(tab, "https://translate.google.com/translate?sl=auto&tl=vi&u=$encoded")
        showTransientStatus("🌐 Đang dịch trang sang Tiếng Việt...")
    }

    private fun isDesktopModeEffective(tab: BrowserTab, targetUrl: String = tab.url): Boolean {
        val siteRule = SiteSettingsManager.getRuleForUrl(this, targetUrl)
        if (siteRule?.desktopOverride != null) return siteRule.desktopOverride
        return desktopModeGlobal ||
            tab.isDesktopSite ||
            userAgentProfile == UserAgentProfile.DESKTOP_PC ||
            ChromeAddonManager.isChromeWebStoreUrl(targetUrl)
    }

    private fun isAdBlockEffectiveForUrl(url: String): Boolean {
        val siteRule = SiteSettingsManager.getRuleForUrl(this, url)
        return siteRule?.adBlockOverride ?: adBlockEnabled
    }

    private fun applySiteRuleToWebView(tab: BrowserTab, targetUrl: String = tab.url) {
        val wv = tab.webView ?: return
        val rule = SiteSettingsManager.getRuleForUrl(this, targetUrl)
        wv.settings.javaScriptEnabled = rule?.javascriptEnabled ?: true
        wv.settings.textZoom = rule?.textZoomOverride ?: webTextZoom
        CookieManager.getInstance().setAcceptThirdPartyCookies(wv, rule?.cookiesEnabled ?: true)
    }

    private fun triggerHaptic() {
        if (!hapticsEnabled) return
        runCatching {
            window.decorView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }

    private fun openPrivacyDashboard() {
        privacyStats = PrivacyStatsManager.load(this)
        storageSnapshot = StorageManagerHelper.inspect(this)
        dynamicFilterCount = DynamicAdFilterManager.domainCount()
        showShieldSheet = false
        showPrivacyDashboard = true
    }

    private fun refreshDynamicAdFilters(silent: Boolean = false) {
        if (isUpdatingDynamicFilters) return
        isUpdatingDynamicFilters = true
        dynamicFilterError = null
        if (!silent) showTransientStatus("Đang tải bộ lọc quảng cáo...")
        lifecycleScope.launch {
            runCatching {
                DynamicAdFilterManager.refreshFromCloud(this@MainActivity)
            }.onSuccess { count ->
                isUpdatingDynamicFilters = false
                dynamicFilterError = null
                dynamicFilterCount = count
                storageSnapshot = StorageManagerHelper.inspect(this@MainActivity)
                if (!silent) showTransientStatus("Đã cập nhật $count tên miền chặn quảng cáo")
            }.onFailure { err ->
                isUpdatingDynamicFilters = false
                dynamicFilterError = err.message ?: "Lỗi mạng"
                if (!silent) showTransientStatus("Cập nhật bộ lọc thất bại: ${dynamicFilterError}")
            }
        }
    }

    private fun openPasswordVaultOverlay() {
        savedCredentials.clear()
        savedCredentials.addAll(PasswordVaultManager.listCredentials(this))
        showShieldSheet = false
        val needLock = biometricVaultEnabled || PrivateVaultManager.getVaultPin(this).isNotEmpty()
        if (!needLock) {
            passwordVaultUnlocked = true
            showPasswordVault = true
            return
        }
        passwordVaultUnlocked = false
        showPasswordVault = true
        unlockPasswordVaultWithBiometrics()
    }

    private fun unlockPasswordVaultWithBiometrics() {
        if (BiometricAuthHelper.isBiometricAvailable(this)) {
            BiometricAuthHelper.authenticate(
                activity = this,
                title = "Mở Két Mật Khẩu AES-256",
                subtitle = "Xác thực vân tay hoặc khuôn mặt để xem & điền mật khẩu",
                onSuccess = {
                    triggerHaptic()
                    passwordVaultUnlocked = true
                },
                onError = { msg -> showTransientStatus("⚠️ $msg") }
            )
        } else {
            passwordVaultUnlocked = true
        }
    }

    private fun switchTabRelative(delta: Int) {
        if (tabs.size <= 1) return
        triggerHaptic()
        val idx = tabs.indexOfFirst { it.id == activeTabId }.coerceAtLeast(0)
        val nextIdx = (idx + delta + tabs.size) % tabs.size
        selectTabById(tabs[nextIdx].id)
        showTransientStatus("📑 Tab ${nextIdx + 1}/${tabs.size}: ${tabs[nextIdx].title.take(28)}")
    }

    private fun selectTabById(tabId: String) {
        val prev = currentTab()
        if (!prev.isHomePage && prev.id != tabId) {
            TabThumbnailCache.capture(prev.id, prev.webView)
        }
        val target = tabs.firstOrNull { it.id == tabId } ?: return
        activeTabId = target.id
        target.lastActiveMs = System.currentTimeMillis()
        if (target.isFrozen) {
            target.webView?.onResume()
            target.webView?.resumeTimers()
            target.isFrozen = false
        }
        if (!target.isHomePage && target.webView == null) {
            loadInputInTab(target, target.url)
        }
        syncWebViewVisibility()
        if (tabFreezerEnabled) autoFreezeOldBackgroundTabs()
    }

    private fun refreshDocumentStartScriptForTab(tab: BrowserTab) {
        val wv = tab.webView ?: return
        tab.documentStartHandler = EnginePlusStealthCore.attachDocumentStartScript(
            webView = wv,
            existingHandler = tab.documentStartHandler,
            context = this,
            stealthEnabled = antiWebViewStealthEnabled,
            fingerprintShieldEnabled = fingerprintShieldEnabled,
            desktopMode = isDesktopModeEffective(tab)
        )
    }

    private fun applySubtitleConfigToTab(tab: BrowserTab, pushExternalCues: Boolean = false) {
        val extJson = if (pushExternalCues) {
            if (externalSubtitleCues.isNotEmpty()) SubtitleFileParser.toWebViewJson(externalSubtitleCues) else "[]"
        } else null
        tab.webView?.evaluateJavascript(
            ChineseViWebScript.buildInjectScript(
                enabled = bilingualSubtitlesEnabled,
                mode = subtitleDisplayMode,
                fontSizePx = subtitleFontSizePx,
                offsetMs = subtitleOffsetMs,
                externalCuesJson = extJson
            ),
            null
        )
    }

    private fun loadDetectedSubtitleTrack(tab: BrowserTab, track: DetectedSubtitleTrack) {
        lifecycleScope.launch {
            val cookie = runCatching { CookieManager.getInstance().getCookie(tab.url).orEmpty() }.getOrDefault("")
            val ua = resolveUserAgentForTab(tab, track.url)
            val cues = SubtitleFileParser.downloadAndParse(track.url, track.referer.ifBlank { tab.url }, cookie, ua)
            if (cues.isNotEmpty()) {
                externalSubtitleCues = cues
                externalSubtitleName = track.label
                bilingualSubtitlesEnabled = true
                saveCommercialUiPrefs()
                applySubtitleConfigToTab(tab, pushExternalCues = true)
                showTransientStatus("🇨🇳 Đã nạp ${track.label} (${cues.size} câu Trung–Việt)")
            } else {
                showTransientStatus("⚠️ Không tải được phụ đề từ luồng này")
            }
        }
    }

    private fun refreshDocumentStartScriptsAllTabs() {
        tabs.forEach { refreshDocumentStartScriptForTab(it) }
    }

    private fun launchNativeExoPlayer(tab: BrowserTab, rawStreamUrl: String) {
        val candidate = rawStreamUrl.ifBlank {
            tab.directMp4Url.ifBlank {
                tab.highestStreamUrl.ifBlank { tab.detectedStreams.firstOrNull()?.url.orEmpty() }
            }
        }
        if (candidate.isBlank()) {
            showTransientStatus("Chưa bắt được luồng video — hãy bấm Play trên trang trước!")
            return
        }
        runVideoJs(tab, "try{document.querySelectorAll('video').forEach(function(v){v.pause();});}catch(e){}")
        val cookie = runCatching { CookieManager.getInstance().getCookie(tab.url).orEmpty() }.getOrDefault("")
        val referer = tab.detectedStreams.firstOrNull { it.url == candidate }?.referer?.ifBlank { tab.url } ?: tab.url
        val ua = resolveUserAgentForTab(tab, candidate)
        activeExoStream = NativeExoStreamRequest(
            streamUrl = candidate,
            title = tab.title.ifBlank { AdBlockEngine.extractBaseDomain(tab.url) },
            referer = referer,
            cookie = cookie,
            userAgent = ua
        )
    }

    private fun autoFreezeOldBackgroundTabs() {
        if (tabs.size <= 3) return
        val now = System.currentTimeMillis()
        tabs.forEach { tab ->
            if (tab.id != activeTabId && !tab.isHomePage && !tab.isFrozen && !tab.isPlaying) {
                if (now - tab.lastActiveMs > 90_000L) {
                    tab.webView?.onPause()
                    tab.isFrozen = true
                }
            }
        }
    }

    private fun freezeAllBackgroundTabsNow() {
        var count = 0
        tabs.forEach { tab ->
            if (tab.id != activeTabId && !tab.isHomePage && !tab.isFrozen && tab.webView != null) {
                TabThumbnailCache.capture(tab.id, tab.webView)
                tab.webView?.onPause()
                tab.isFrozen = true
                count++
            }
        }
        showTransientStatus(
            if (count > 0) "❄️ Đã đóng băng $count tab nền để giải phóng RAM"
            else "❄️ Không có tab nền nào cần đóng băng"
        )
    }

    private fun startReadAloudActivePage() {
        val tab = currentTab()
        if (tab.isHomePage || tab.webView == null) {
            showTransientStatus("Hãy mở một trang bài viết trước khi đọc bằng giọng nói")
            return
        }
        tab.webView?.evaluateJavascript(GoogleAccountSyncManager.buildExtractPageContextJs()) { raw ->
            val decoded = runCatching { org.json.JSONTokener(raw).nextValue()?.toString().orEmpty() }.getOrDefault("")
            val json = runCatching { org.json.JSONObject(decoded) }.getOrNull()
            val title = json?.optString("title").orEmpty().ifBlank { tab.title }
            val text = json?.optString("text").orEmpty()
            runOnUiThread {
                if (text.isBlank()) {
                    showTransientStatus("⚠️ Không trích xuất được văn bản từ trang này")
                } else {
                    readAloudEngine?.startReading(title, text)
                    showTransientStatus("🔊 Đang đọc bài viết bằng giọng nói...")
                }
            }
        }
    }

    private fun captureFullPageScreenshotToVault() {
        val tab = currentTab()
        val wv = tab.webView
        if (tab.isHomePage || wv == null) {
            showTransientStatus("Hãy mở trang web trước khi chụp toàn trang")
            return
        }
        showTransientStatus("📸 Đang chụp toàn bộ trang web dài...")
        val pngBytes = FullPageScreenshotHelper.captureWebViewFullPagePng(wv)
        if (pngBytes == null) {
            showTransientStatus("⚠️ Không thể chụp toàn trang trên website này")
            return
        }
        lifecycleScope.launch {
            val saved = kotlinx.coroutines.withContext(Dispatchers.IO) {
                PrivateVaultManager.saveSnapshotToVault(this@MainActivity, pngBytes)
            }
            refreshVaultItems()
            showTransientStatus("✅ Đã lưu ảnh chụp toàn trang vào Kho Ẩn: ${saved.name}")
        }
    }

    private fun launchInAppMiniPlayer(tab: BrowserTab) {
        val candidate = tab.directMp4Url.ifBlank { tab.highestStreamUrl }
        if (candidate.isBlank()) {
            showTransientStatus("⚠️ Chưa bắt được luồng MP4/HLS trực tiếp — hãy bấm Phát video trước hoặc dùng PiP hệ thống")
            return
        }
        runVideoJs(tab, AdBlockEngine.buildPauseAndMuteAllJs())
        miniPlayerStreamUrl = candidate
        miniPlayerTitle = tab.title
        miniPlayerSourceTabId = tab.id
        showTransientStatus("🪟 Đã thu nhỏ video nổi — bạn có thể chuyển sang tab khác!")
    }

    private fun triggerBiometricUnlockForIncognito() {
        if (!BiometricAuthHelper.isBiometricAvailable(this)) {
            incognitoLocked = false
            return
        }
        BiometricAuthHelper.authenticate(
            activity = this,
            title = "Mở Khóa Tab Ẩn Danh",
            subtitle = "Xác thực Vân tay / Khuôn mặt để tiếp tục phiên ẩn danh",
            onSuccess = { incognitoLocked = false },
            onError = { msg -> showTransientStatus("⚠️ $msg") }
        )
    }

    private fun openQrScannerWithPermission() {
        qrScannedValue = null
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            showQrScannerSheet = true
        } else {
            pendingRuntimePermCallback = { _ ->
                showQrScannerSheet = true
            }
            runtimePermissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
        }
    }

    private fun resolveUserAgentForTab(tab: BrowserTab, targetUrl: String = tab.url): String {
        if (isDesktopModeEffective(tab, targetUrl)) return desktopUserAgent
        if (GoogleAccountSyncManager.isGoogleAuthOrAccountUrl(targetUrl) &&
            userAgentProfile == UserAgentProfile.ANDROID_MOBILE
        ) {
            return GoogleAccountSyncManager.toGoogleSafeMobileUserAgent(mobileDefaultUserAgent)
        }
        return currentUserAgentString()
    }

    private fun updateGoogleSyncProfile(next: GoogleSyncProfile) {
        googleSyncProfile = next
        GoogleAccountSyncManager.saveProfile(this, next)
    }

    private fun openGoogleSignInFlow() {
        showGoogleSyncSheet = false
        showShieldSheet = false
        val tab = currentTab()
        loadInputInTab(tab, GoogleAccountSyncManager.GOOGLE_SIGNIN_URL)
        showTransientStatus("🔐 Đang mở Đăng nhập Tài khoản Google (chế độ an toàn)...")
    }

    private fun saveGoogleSyncToNewUri(uri: Uri) {
        if (isGoogleSyncing) return
        isGoogleSyncing = true
        showTransientStatus("☁️ Đang lưu bản đồng bộ lên Google Drive / thiết bị...")
        lifecycleScope.launch {
            runCatching {
                val label = queryFileDisplayName(uri) ?: "Google Drive / Tệp đồng bộ"
                val linked = GoogleAccountSyncManager.linkSyncUri(this@MainActivity, uri, label)
                GoogleAccountSyncManager.writeSyncToUri(this@MainActivity, uri, linked)
            }.onSuccess { updated ->
                isGoogleSyncing = false
                googleSyncProfile = updated
                showTransientStatus("✅ Đã đồng bộ & liên kết tệp: ${updated.linkedSyncLabel}")
            }.onFailure { err ->
                isGoogleSyncing = false
                showTransientStatus("⚠️ Đồng bộ thất bại: ${err.message ?: "Không thể ghi tệp"}")
            }
        }
    }

    private fun triggerGoogleSyncNow() {
        if (isGoogleSyncing) {
            showTransientStatus("⏳ Đang đồng bộ dữ liệu, vui lòng chờ...")
            return
        }
        val linkedStr = googleSyncProfile.linkedSyncUri
        if (linkedStr.isBlank()) {
            googleSyncCreateDocLauncher.launch(GoogleAccountSyncManager.defaultSyncFileName(googleSyncProfile))
            return
        }
        isGoogleSyncing = true
        showTransientStatus("🔄 Đang đồng bộ dữ liệu Google...")
        lifecycleScope.launch {
            runCatching {
                GoogleAccountSyncManager.writeSyncToUri(
                    this@MainActivity,
                    Uri.parse(linkedStr),
                    googleSyncProfile
                )
            }.onSuccess { updated ->
                isGoogleSyncing = false
                googleSyncProfile = updated
                showTransientStatus("✅ Đã đồng bộ thành công (${GoogleAccountSyncManager.formatSyncTime(updated.lastSyncAtMs)})")
            }.onFailure {
                isGoogleSyncing = false
                showTransientStatus("⚠️ Tệp liên kết hết quyền ghi — hãy chọn lại vị trí lưu Google Drive")
                googleSyncCreateDocLauncher.launch(GoogleAccountSyncManager.defaultSyncFileName(googleSyncProfile))
            }
        }
    }

    private fun triggerAutoGoogleSyncSilently() {
        val profile = googleSyncProfile
        if (!profile.autoSyncEnabled || profile.linkedSyncUri.isBlank() || isGoogleSyncing) return
        lifecycleScope.launch {
            runCatching {
                val updated = GoogleAccountSyncManager.writeSyncToUri(
                    this@MainActivity,
                    Uri.parse(profile.linkedSyncUri),
                    profile
                )
                googleSyncProfile = updated
            }
        }
    }

    private fun restoreGoogleSyncFromUri(uri: Uri) {
        if (isGoogleSyncing) return
        isGoogleSyncing = true
        showTransientStatus("📥 Đang khôi phục dữ liệu từ Google Drive / tệp...")
        lifecycleScope.launch {
            runCatching {
                val name = queryFileDisplayName(uri).orEmpty()
                if (name.endsWith(".json", ignoreCase = true)) {
                    googleSyncProfile = GoogleAccountSyncManager.linkSyncUri(this@MainActivity, uri, name)
                }
                GoogleAccountSyncManager.restoreSyncFromUri(this@MainActivity, uri, desktopUserAgent)
            }.onSuccess { (updated, report) ->
                isGoogleSyncing = false
                googleSyncProfile = updated
                refreshLibraryLists()
                speedDials.clear()
                speedDials.addAll(BrowserDataStore.loadSpeedDials(this@MainActivity))
                refreshInstalledAddons()
                if (report.settingsRestored) {
                    loadCommercialUiPrefs()
                }
                reinjectAddonsIntoAllTabs()
                showTransientStatus(
                    "✅ Khôi phục xong: +${report.bookmarksCount} dấu trang, ${report.speedDialsCount} lối tắt, +${report.historyCount} lịch sử, ${report.addonsCount} Add-on"
                )
            }.onFailure { err ->
                isGoogleSyncing = false
                showTransientStatus("⚠️ Khôi phục thất bại: ${err.message ?: "Tệp không hợp lệ"}")
            }
        }
    }

    private fun signOutGoogleSession() {
        googleSyncProfile = GoogleAccountSyncManager.signOutGoogleAccount(this)
        geminiWebView?.let { gw ->
            (gw.parent as? ViewGroup)?.removeView(gw)
            runCatching { gw.destroy() }
        }
        geminiWebView = null
        showGeminiSheet = false
        showTransientStatus("👋 Đã đăng xuất Tài khoản Google trên XBrowser")
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun ensureGeminiWebView(): WebView {
        geminiWebView?.let { return it }
        val gw = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(AndroidColor.parseColor("#0B0E17"))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                useWideViewPort = true
                loadWithOverviewMode = true
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                cacheMode = WebSettings.LOAD_DEFAULT
                textZoom = webTextZoom
                userAgentString = GoogleAccountSyncManager.toGoogleSafeMobileUserAgent(mobileDefaultUserAgent)
            }
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    geminiIsLoading = true
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    geminiIsLoading = false
                    geminiProgress = 100
                    runCatching { CookieManager.getInstance().flush() }
                    view?.evaluateJavascript(VietnameseInputEngine.buildScript(vietnameseImeMode), null)
                    val queued = pendingGeminiPrompt
                    if (!queued.isNullOrBlank() && url?.contains("gemini.google.", ignoreCase = true) == true) {
                        pendingGeminiPrompt = null
                        view?.evaluateJavascript(
                            GoogleAccountSyncManager.buildGeminiPromptInjectJs(queued, autoSubmit = true),
                            null
                        )
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    geminiProgress = newProgress
                }

                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    pendingFilePathCallback?.onReceiveValue(null)
                    pendingFilePathCallback = filePathCallback
                    val intent = runCatching { fileChooserParams?.createIntent() }.getOrNull()
                        ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "*/*"
                        }
                    return runCatching {
                        fileChooserLauncher.launch(intent)
                        true
                    }.getOrElse {
                        pendingFilePathCallback?.onReceiveValue(null)
                        pendingFilePathCallback = null
                        false
                    }
                }
            }
            loadUrl(GoogleAccountSyncManager.GOOGLE_GEMINI_URL)
        }
        geminiWebView = gw
        return gw
    }

    private fun openGeminiAssistant(initialPrompt: String? = null) {
        val signedIn = googleSyncProfile.isSignedIn || GoogleAccountSyncManager.hasGoogleAuthCookie()
        if (!signedIn) {
            pendingOpenGeminiAfterLogin = true
            if (!initialPrompt.isNullOrBlank()) pendingGeminiPrompt = initialPrompt
            openGoogleSignInFlow()
            showTransientStatus("🔐 Đăng nhập Google để gọi AI Gemini tự động...")
            return
        }
        if (!googleSyncProfile.isSignedIn) {
            updateGoogleSyncProfile(googleSyncProfile.copy(isSignedIn = true))
        }
        showShieldSheet = false
        showGoogleSyncSheet = false
        val gw = ensureGeminiWebView()
        showGeminiSheet = true
        if (!initialPrompt.isNullOrBlank()) {
            copyTextToClipboard(initialPrompt)
            val curUrl = gw.url.orEmpty()
            if (curUrl.contains("gemini.google.", ignoreCase = true) && !geminiIsLoading) {
                gw.evaluateJavascript(
                    GoogleAccountSyncManager.buildGeminiPromptInjectJs(initialPrompt, autoSubmit = true),
                    null
                )
            } else {
                pendingGeminiPrompt = initialPrompt
                if (!curUrl.contains("gemini.google.", ignoreCase = true)) {
                    gw.loadUrl(GoogleAccountSyncManager.GOOGLE_GEMINI_URL)
                }
            }
            showTransientStatus("✨ Đang gửi yêu cầu tới AI Gemini...")
        }
    }

    private fun sendActivePageToGemini(mode: String) {
        val tab = currentTab()
        if (tab.isHomePage || tab.url.isBlank()) {
            showTransientStatus("Hãy mở một trang web trước khi gửi sang Gemini")
            return
        }
        val wv = tab.webView
        if (wv == null) {
            openGeminiAssistant(
                if (mode == "translate") "Hãy dịch và giải thích nội dung trang: ${tab.url}"
                else "Hãy tóm tắt ngắn gọn bằng Tiếng Việt trang web: ${tab.url}"
            )
            return
        }
        wv.evaluateJavascript(GoogleAccountSyncManager.buildExtractPageContextJs()) { rawResult ->
            val decoded = runCatching {
                org.json.JSONTokener(rawResult).nextValue()?.toString().orEmpty()
            }.getOrDefault("")
            val json = runCatching { org.json.JSONObject(decoded) }.getOrNull()
            val title = json?.optString("title").orEmpty().ifBlank { tab.title }
            val url = json?.optString("url").orEmpty().ifBlank { tab.url }
            val excerpt = json?.optString("text").orEmpty()
            val prompt = if (mode == "translate") {
                "Hãy dịch sang Tiếng Việt và giải thích các ý chính của trang sau:\nTiêu đề: $title\nLink: $url\n\nNội dung trích xuất:\n$excerpt"
            } else {
                "Hãy tóm tắt ngắn gọn, rõ ràng bằng Tiếng Việt các ý chính của trang web sau:\nTiêu đề: $title\nLink: $url\n\nNội dung trích xuất:\n$excerpt"
            }
            runOnUiThread {
                openGeminiAssistant(prompt)
            }
        }
    }

    private fun toggleDesktopSiteForTab(tab: BrowserTab) {
        if (desktopModeGlobal) {
            desktopModeGlobal = false
            tab.isDesktopSite = false
            saveCommercialUiPrefs()
        } else {
            tab.isDesktopSite = !tab.isDesktopSite
        }
        val desktopNow = isDesktopModeEffective(tab)
        val wv = tab.webView
        if (wv != null) {
            wv.settings.userAgentString = resolveUserAgentForTab(tab)
            wv.settings.useWideViewPort = true
            wv.settings.loadWithOverviewMode = true
            wv.evaluateJavascript(AdBlockEngine.buildDesktopViewportJs(desktopNow), null)
            if (!tab.isHomePage) wv.reload()
        }
        showTransientStatus(if (desktopNow) "🖥 Đã bật Trang Máy Tính (PC)" else "📱 Đã quay lại Giao diện Di động")
    }

    private fun toggleGlobalDesktopMode(enabled: Boolean) {
        desktopModeGlobal = enabled
        saveCommercialUiPrefs()
        tabs.forEach { tab ->
            val desktopNow = isDesktopModeEffective(tab)
            tab.webView?.let { wv ->
                wv.settings.userAgentString = resolveUserAgentForTab(tab)
                wv.settings.useWideViewPort = true
                wv.settings.loadWithOverviewMode = true
                wv.evaluateJavascript(AdBlockEngine.buildDesktopViewportJs(desktopNow), null)
                if (!tab.isHomePage && tab.id == activeTabId) {
                    wv.reload()
                }
            }
        }
        showTransientStatus(if (enabled) "🖥 Đã bật luôn truy cập Trang Máy Tính cho mọi tab" else "📱 Đã tắt Trang Máy Tính mặc định")
    }

    private fun updateVietnameseImeMode(mode: VietnameseImeMode) {
        vietnameseImeMode = mode
        saveCommercialUiPrefs()
        val script = VietnameseInputEngine.buildScript(mode)
        tabs.forEach { tab ->
            if (!tab.isHomePage) {
                tab.webView?.evaluateJavascript(script, null)
            }
        }
        showTransientStatus("🇻🇳 Bộ gõ Tiếng Việt: ${mode.label}")
    }

    private fun startNetworkSpeedTest() {
        speedTestJob?.cancel()
        speedTestJob = lifecycleScope.launch {
            runCatching {
                NetworkSpeedTester.runFullTest(this@MainActivity) { snap ->
                    runOnUiThread { speedTestSnapshot = snap }
                }
            }.onFailure { err ->
                if (err !is kotlinx.coroutines.CancellationException) {
                    speedTestSnapshot = speedTestSnapshot.copy(
                        phase = SpeedTestPhase.IDLE,
                        progress = 0f,
                        error = err.message ?: "Lỗi đo tốc độ mạng"
                    )
                }
            }
        }
    }

    private fun stopNetworkSpeedTest() {
        speedTestJob?.cancel()
        speedTestJob = null
        if (speedTestSnapshot.phase != SpeedTestPhase.DONE) {
            speedTestSnapshot = speedTestSnapshot.copy(phase = SpeedTestPhase.IDLE, progress = 0f)
        }
    }

    private fun adjustWebTextZoom(delta: Int) {
        webTextZoom = (webTextZoom + delta).coerceIn(80, 150)
        saveCommercialUiPrefs()
        tabs.forEach { it.webView?.settings?.textZoom = webTextZoom }
        showTransientStatus("🔤 Cỡ chữ trang web: $webTextZoom%")
    }

    private fun startFindInPage(query: String) {
        findQuery = query
        val wv = currentTab().webView ?: return
        if (query.isBlank()) {
            wv.clearMatches()
            findMatchCurrent = 0
            findMatchTotal = 0
        } else {
            wv.findAllAsync(query)
        }
    }

    private fun closeFindInPage() {
        showFindBar = false
        findQuery = ""
        findMatchCurrent = 0
        findMatchTotal = 0
        currentTab().webView?.clearMatches()
    }

    private fun startVoiceSearch() {
        val hasAudioPerm = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasAudioPerm) {
            pendingRuntimePermCallback = { granted ->
                if (granted) {
                    launchInlineOrFallbackVoice()
                } else {
                    launchSystemVoiceFallback()
                }
            }
            runtimePermissionLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
            return
        }
        launchInlineOrFallbackVoice()
    }

    private fun launchInlineOrFallbackVoice() {
        showVoiceSheet = true
        voicePartialText = ""
        voiceErrorText = null
        voiceRmsLevel = 0f
        voiceCandidates.clear()

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            voiceIsListening = false
            launchSystemVoiceFallback()
            return
        }

        stopInlineSpeechRecognizerOnly()
        val recognizer = runCatching { SpeechRecognizer.createSpeechRecognizer(this) }.getOrNull()
        if (recognizer == null) {
            launchSystemVoiceFallback()
            return
        }
        speechRecognizer = recognizer

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_WEB_SEARCH)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceSearchLanguage)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, voiceSearchLanguage)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1500L)
        }

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                voiceIsListening = true
                voiceErrorText = null
            }

            override fun onBeginningOfSpeech() {
                voiceIsListening = true
                voiceErrorText = null
            }

            override fun onRmsChanged(rmsdB: Float) {
                voiceRmsLevel = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                voiceIsListening = false
                voiceRmsLevel = 0f
            }

            override fun onError(error: Int) {
                voiceIsListening = false
                voiceRmsLevel = 0f
                val needFallback = error == SpeechRecognizer.ERROR_CLIENT ||
                    error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ||
                    error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY
                if (needFallback) {
                    stopInlineSpeechRecognizerOnly()
                    launchSystemVoiceFallback()
                    return
                }
                voiceErrorText = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "Không nghe rõ — hãy chạm Micro để nói lại"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Chưa nghe thấy giọng nói — hãy thử nói lại"
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Lỗi kết nối mạng khi nhận diện giọng nói"
                    SpeechRecognizer.ERROR_AUDIO -> "Lỗi thu âm Micro"
                    else -> "Không nhận diện được (mã $error) — thử bấm Dùng Giọng Nói Hệ Thống"
                }
            }

            override fun onResults(results: Bundle?) {
                voiceIsListening = false
                voiceRmsLevel = 0f
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                if (matches.isEmpty()) {
                    voiceErrorText = "Không nhận diện được từ khóa — chạm Micro để nói lại"
                    return
                }
                voicePartialText = matches.first()
                voiceCandidates.clear()
                voiceCandidates.addAll(matches.take(4))
                showVoiceSheet = false
                stopInlineSpeechRecognizerOnly()
                executeVoiceSearchQuery(matches.first())
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()?.trim().orEmpty()
                if (partial.isNotBlank()) {
                    voicePartialText = partial
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        runCatching {
            voiceIsListening = true
            recognizer.startListening(intent)
        }.onFailure {
            voiceIsListening = false
            stopInlineSpeechRecognizerOnly()
            launchSystemVoiceFallback()
        }
    }

    private fun launchSystemVoiceFallback() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_WEB_SEARCH)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceSearchLanguage)
            putExtra(RecognizerIntent.EXTRA_PROMPT, if (voiceSearchLanguage.startsWith("vi")) "Nói từ khóa hoặc trang web cần mở..." else "Speak to search Google...")
        }
        runCatching {
            voiceIntentLauncher.launch(intent)
        }.onFailure {
            voiceErrorText = "Thiết bị chưa cài dịch vụ Nhận diện giọng nói Google"
            showTransientStatus("⚠️ Thiết bị chưa hỗ trợ nhận diện giọng nói hệ thống")
        }
    }

    private fun stopInlineSpeechRecognizerOnly() {
        runCatching {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
    }

    private fun stopVoiceSearch(closeSheet: Boolean) {
        stopInlineSpeechRecognizerOnly()
        voiceIsListening = false
        voiceRmsLevel = 0f
        if (closeSheet) {
            showVoiceSheet = false
        }
    }

    private fun resolveVoiceSpokenInput(spoken: String): String {
        val cleaned = spoken.trim()
        val lower = cleaned.lowercase()
        val ytSearchPrefixes = listOf("tìm trên youtube ", "youtube ", "xem youtube ", "mở youtube ")
        for (prefix in ytSearchPrefixes) {
            if (lower.startsWith(prefix) && cleaned.length > prefix.length) {
                val q = cleaned.substring(prefix.length).trim()
                if (q.isNotBlank()) {
                    val enc = runCatching { URLEncoder.encode(q, "UTF-8") }.getOrDefault(q)
                    return "https://m.youtube.com/results?search_query=$enc"
                }
            }
        }
        val directSites = mapOf(
            "youtube" to "https://m.youtube.com",
            "mở youtube" to "https://m.youtube.com",
            "google" to "https://www.google.com",
            "mở google" to "https://www.google.com",
            "facebook" to "https://m.facebook.com",
            "mở facebook" to "https://m.facebook.com",
            "tiktok" to "https://www.tiktok.com",
            "mở tiktok" to "https://www.tiktok.com",
            "gmail" to "https://mail.google.com",
            "mở gmail" to "https://mail.google.com",
            "shopee" to "https://shopee.vn",
            "mở shopee" to "https://shopee.vn",
            "vnexpress" to "https://vnexpress.net",
            "mở vnexpress" to "https://vnexpress.net",
            "chrome web store" to "https://chromewebstore.google.com",
            "mở chrome web store" to "https://chromewebstore.google.com",
            "xvideos" to "https://www.xvideos.com",
            "mở xvideos" to "https://www.xvideos.com",
            "videoxx" to "https://www.videoxx.com",
            "mở videoxx" to "https://www.videoxx.com"
        )
        directSites[lower]?.let { return it }
        return cleaned
    }

    private fun executeVoiceSearchQuery(spoken: String) {
        val clean = spoken.trim()
        val low = clean.lowercase()
        val geminiPrefix = listOf("hỏi gemini ", "gọi gemini ", "gemini ", "ask gemini ")
            .firstOrNull { low.startsWith(it) }
        if (voiceTargetGemini || geminiPrefix != null || low == "mở gemini" || low == "gọi gemini" || low == "gemini") {
            voiceTargetGemini = false
            val prompt = if (geminiPrefix != null) clean.substring(geminiPrefix.length).trim()
            else if (low == "mở gemini" || low == "gọi gemini" || low == "gemini") null
            else clean
            showTransientStatus("✨ Gọi AI Gemini: \"${prompt ?: "Mở trợ lý"}\"")
            openGeminiAssistant(prompt)
            return
        }
        val target = resolveVoiceSpokenInput(clean)
        showTransientStatus("🎤 \"$clean\"")
        loadInputInTab(currentTab(), target)
    }

    private fun panicBurnAll() {
        val allWebViews = tabs.mapNotNull { it.webView }
        tabs.forEach { tab ->
            tab.webView?.let { wv ->
                (wv.parent as? ViewGroup)?.removeView(wv)
            }
        }
        IncognitoCleaner.wipeAllData(applicationContext, allWebViews)
        BrowserDataStore.clearHistory(applicationContext)
        BrowserDataStore.clearSessionTabs(applicationContext)
        refreshLibraryLists()
        allWebViews.forEach { wv ->
            runCatching { wv.destroy() }
        }
        tabs.clear()
        val fresh = BrowserTab()
        tabs.add(fresh)
        activeTabId = fresh.id
        blockedAdsCount = 0
        blockedPopupsCount = 0
        sessionPlaybackPositions.clear()
        sleepTimerOption = SleepTimerOption.OFF
        sleepRemainingSec = 0
        forceShowVideoDock = false
        showFindBar = false
        showLibrarySheet = false
        showShieldSheet = false
        showTabSheet = false
        showVaultSheet = false
        vaultUnlocked = false
        showTransientStatus("🔥 Đã đốt sạch toàn bộ Cookie, Cache, Vị trí xem & Lịch sử!")
    }

    private fun repairAndOpenClipboardLink() {
        val clip = readClipboardText().trim()
        if (clip.isBlank()) {
            showTransientStatus("Clipboard đang trống — hãy sao chép liên kết trước")
            return
        }
        val res = SmartLinkRepairEngine.tryRepair(clip)
        if (res != null) {
            var finalUrl = res.repairedUrl
            if (autoHttpsUpgradeEnabled &&
                finalUrl.startsWith("http://", ignoreCase = true) &&
                !finalUrl.contains("127.0.0.1") &&
                !finalUrl.contains("localhost") &&
                !finalUrl.contains("192.168.")
            ) {
                finalUrl = "https://" + finalUrl.substring(7)
            }
            if (res.wasRepaired) {
                PrivacyStatsManager.increment(this, linksRepaired = 1L)
                privacyStats = PrivacyStatsManager.load(this)
                pendingLinkRepair = PendingLinkRepair(
                    original = clip,
                    repairedUrl = finalUrl,
                    reason = res.reason
                )
            } else {
                loadInputInTab(currentTab(), finalUrl, allowAutoRepair = false)
            }
        } else {
            val urlMatch = Regex("https?://\\S+", RegexOption.IGNORE_CASE).find(clip)?.value
            if (urlMatch != null) {
                loadInputInTab(currentTab(), urlMatch, allowAutoRepair = false)
            } else {
                showTransientStatus("Không tìm thấy liên kết hợp lệ trong clipboard")
            }
        }
    }

    private fun isPlainDomainInput(text: String): Boolean {
        val t = text.trim()
        if (t.contains("://") || t.contains(' ') || t.contains("..")) return false
        val host = t.substringBefore('/').substringBefore('?').substringBefore('#')
        return host.contains('.') && Regex("^[A-Za-z0-9.-]+(:\\d+)?$").matches(host)
    }

    private fun upgradeHttpIfNeeded(url: String): String {
        if (autoHttpsUpgradeEnabled &&
            url.startsWith("http://", ignoreCase = true) &&
            !url.contains("127.0.0.1") &&
            !url.contains("localhost") &&
            !url.contains("192.168.")
        ) {
            return "https://" + url.substring(7)
        }
        return url
    }

    private fun resolveInput(
        rawInput: String,
        allowRepair: Boolean,
        bypassCleanUrl: Boolean
    ): InputResolution {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return InputResolution("", null, 0, "")
        if (trimmed.startsWith("about:", ignoreCase = true)) {
            return InputResolution(trimmed, null, 0, trimmed)
        }

        var finalUrl = trimmed
        var repair: LinkRepairResult? = null
        var handled = false

        if (allowRepair && smartLinkRepairEnabled && !isPlainDomainInput(trimmed)) {
            val repaired = SmartLinkRepairEngine.tryRepair(trimmed)
            if (repaired != null) {
                finalUrl = upgradeHttpIfNeeded(repaired.repairedUrl)
                repair = repaired
                handled = true
            }
        }

        if (!handled) {
            finalUrl = when {
                trimmed.startsWith("http://", ignoreCase = true) ||
                    trimmed.startsWith("https://", ignoreCase = true) ||
                    trimmed.startsWith("about:", ignoreCase = true) -> upgradeHttpIfNeeded(trimmed)
                !trimmed.contains(' ') &&
                    trimmed.contains('.') &&
                    trimmed.substringAfterLast('.').length >= 2 -> "https://$trimmed"
                else -> {
                    val encoded = runCatching { URLEncoder.encode(trimmed, "UTF-8") }.getOrDefault(trimmed)
                    selectedEngine.searchUrlPrefix + encoded
                }
            }
        }

        val beforeClean = finalUrl
        var cleanedCount = 0
        if (!bypassCleanUrl && cleanUrlEnabled) {
            val cleaned = CleanUrlEngine.clean(finalUrl)
            if (cleaned.strippedCount > 0) {
                cleanedCount = cleaned.strippedCount
                finalUrl = cleaned.cleanedUrl
            }
        }
        return InputResolution(finalUrl, repair, cleanedCount, beforeClean)
    }

    private fun normalizeInputToUrl(rawInput: String): String {
        return resolveInput(rawInput, allowRepair = true, bypassCleanUrl = false).url
    }

    private fun loadInputInTab(
        tab: BrowserTab,
        rawInput: String,
        allowAutoRepair: Boolean = true,
        bypassCleanUrl: Boolean = false
    ) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return

        if (allowAutoRepair && smartLinkRepairEnabled && !isPlainDomainInput(trimmed)) {
            val repaired = SmartLinkRepairEngine.tryRepair(trimmed)
            if (repaired != null && repaired.wasRepaired) {
                PrivacyStatsManager.increment(this, linksRepaired = 1L)
                privacyStats = PrivacyStatsManager.load(this)
                pendingLinkRepair = PendingLinkRepair(
                    original = trimmed,
                    repairedUrl = upgradeHttpIfNeeded(repaired.repairedUrl),
                    reason = repaired.reason
                )
                return
            }
        }

        val resolved = resolveInput(rawInput, allowRepair = false, bypassCleanUrl = bypassCleanUrl)
        val targetUrl = resolved.url
        if (targetUrl.isEmpty()) return

        if (resolved.cleanedCount > 0) {
            PrivacyStatsManager.increment(this, trackers = resolved.cleanedCount.toLong())
            privacyStats = PrivacyStatsManager.load(this)
            cleanUrlUndo = CleanUrlUndo(
                originalUrl = resolved.beforeCleanUrl,
                cleanedUrl = targetUrl,
                removedCount = resolved.cleanedCount,
                tabId = tab.id
            )
        } else {
            cleanUrlUndo = null
        }

        if (antiPhishingEnabled) {
            val alert = AntiPhishingEngine.inspectUrl(targetUrl)
            if (alert != null) {
                PrivacyStatsManager.increment(this, phishing = 1L)
                privacyStats = PrivacyStatsManager.load(this)
                pendingPhishingAlert = alert
                pendingPhishingUrl = targetUrl
                pendingSslErrorHandler = null
                return
            }
        }
        tab.url = targetUrl
        tab.loadError = null
        tab.httpsVerified = false
        val wv = ensureWebView(tab)
        applySiteRuleToWebView(tab, targetUrl)
        wv.settings.userAgentString = resolveUserAgentForTab(tab, targetUrl)
        wv.loadUrl(targetUrl)
        syncWebViewVisibility()
    }

    private fun buildPageLoadError(url: String, code: Int, description: String): PageLoadError {
        val offline = description.contains("ERR_INTERNET_DISCONNECTED", ignoreCase = true) ||
            description.contains("ERR_NETWORK_CHANGED", ignoreCase = true)
        val (title, baseDetail) = if (offline) {
            "Mất kết nối mạng" to "Thiết bị đang không có kết nối Internet. Bật Wi-Fi hoặc dữ liệu di động rồi thử lại."
        } else when (code) {
            WebViewClient.ERROR_HOST_LOOKUP ->
                "Không tìm thấy máy chủ" to "Không phân giải được tên miền (lỗi DNS). Kiểm tra kết nối mạng hoặc thử lại."
            WebViewClient.ERROR_CONNECT ->
                "Không thể kết nối" to "Không mở được kết nối tới máy chủ. Máy chủ có thể đang tắt hoặc chặn truy cập."
            WebViewClient.ERROR_TIMEOUT ->
                "Hết thời gian chờ" to "Máy chủ phản hồi quá chậm. Kiểm tra mạng và thử tải lại."
            WebViewClient.ERROR_FAILED_SSL_HANDSHAKE ->
                "Lỗi bắt tay SSL" to "Không thiết lập được kết nối mã hóa an toàn với máy chủ."
            WebViewClient.ERROR_UNSUPPORTED_SCHEME ->
                "Giao thức không được hỗ trợ" to "Địa chỉ này dùng giao thức mà trình duyệt không thể mở."
            WebViewClient.ERROR_REDIRECT_LOOP ->
                "Chuyển hướng vòng lặp" to "Trang chuyển hướng quá nhiều lần nên đã dừng tải."
            WebViewClient.ERROR_TOO_MANY_REQUESTS ->
                "Quá nhiều yêu cầu" to "Máy chủ tạm thời từ chối yêu cầu. Thử lại sau ít phút."
            WebViewClient.ERROR_BAD_URL ->
                "Địa chỉ không hợp lệ" to "URL không đúng định dạng."
            else ->
                "Không tải được trang" to "Đã xảy ra lỗi khi tải trang này."
        }
        val extra = description.trim().takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
        return PageLoadError(
            title = title,
            detail = baseDetail + extra,
            url = url,
            code = code
        )
    }

    private fun reportFilterBlocked(tab: BrowserTab, url: String, reason: String, view: WebView?) {
        view?.post {
            tab.isLoading = false
            tab.progress = 0
            tab.httpsVerified = false
            tab.loadError = PageLoadError(
                title = "Trang bị chặn bởi bộ lọc",
                detail = reason,
                url = url,
                blockedByFilter = true
            )
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun ensureWebView(tab: BrowserTab): WebView {
        tab.webView?.let { return it }

        val wv = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(AndroidColor.parseColor("#06070B"))
            setLayerType(View.LAYER_TYPE_HARDWARE, null)

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                allowFileAccess = false
                allowContentAccess = false
                saveFormData = false
                builtInZoomControls = true
                displayZoomControls = false
                useWideViewPort = true
                loadWithOverviewMode = true
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                setSupportMultipleWindows(true)
                javaScriptCanOpenWindowsAutomatically = false
                cacheMode = WebSettings.LOAD_DEFAULT
                textZoom = webTextZoom
                setGeolocationEnabled(true)
                userAgentString = resolveUserAgentForTab(tab)
            }

            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            tab.documentStartHandler = EnginePlusStealthCore.attachDocumentStartScript(
                webView = this,
                existingHandler = tab.documentStartHandler,
                context = this@MainActivity,
                stealthEnabled = antiWebViewStealthEnabled,
                fingerprintShieldEnabled = fingerprintShieldEnabled,
                desktopMode = isDesktopModeEffective(tab)
            )

            setFindListener { activeMatchOrdinal, numberOfMatches, _ ->
                runOnUiThread {
                    findMatchTotal = numberOfMatches
                    findMatchCurrent = if (numberOfMatches > 0) activeMatchOrdinal + 1 else 0
                }
            }

            setOnLongClickListener { view ->
                val w = view as? WebView ?: return@setOnLongClickListener false
                val hit = w.hitTestResult
                val extra = hit.extra.orEmpty()
                when (hit.type) {
                    WebView.HitTestResult.SRC_ANCHOR_TYPE -> {
                        if (extra.startsWith("http", true)) {
                            linkContextMenu = LinkContextInfo(linkUrl = extra, imageUrl = "")
                            true
                        } else false
                    }
                    WebView.HitTestResult.IMAGE_TYPE -> {
                        if (extra.startsWith("http", true)) {
                            linkContextMenu = LinkContextInfo(linkUrl = "", imageUrl = extra)
                            true
                        } else false
                    }
                    WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE -> {
                        val msg = Handler(Looper.getMainLooper()) { m ->
                            val href = m.data?.getString("url").orEmpty()
                            val imgSrc = m.data?.getString("src").orEmpty().ifBlank { extra }
                            if (href.startsWith("http", true) || imgSrc.startsWith("http", true)) {
                                linkContextMenu = LinkContextInfo(linkUrl = href, imageUrl = imgSrc)
                            }
                            true
                        }
                        w.requestFocusNodeHref(Message.obtain(msg))
                        true
                    }
                    else -> false
                }
            }

            addJavascriptInterface(object {
                @JavascriptInterface
                fun onPopupBlocked() {
                    runOnUiThread {
                        blockedPopupsCount++
                    }
                }

                @JavascriptInterface
                fun onVideoStateChanged(
                    hasVideo: Boolean,
                    isPlaying: Boolean,
                    speed: Float,
                    isMuted: Boolean,
                    currentSec: Int,
                    durationSec: Int
                ) {
                    runOnUiThread {
                        tab.hasVideo = hasVideo
                        tab.isPlaying = isPlaying
                        tab.playbackSpeed = speed
                        tab.isMuted = isMuted
                        tab.videoPositionSec = currentSec.coerceAtLeast(0)
                        tab.videoDurationSec = durationSec.coerceAtLeast(0)
                        if (currentSec > 5 && durationSec > 20 && currentSec < durationSec - 5 && tab.url.isNotBlank()) {
                            sessionPlaybackPositions[tab.url] = currentSec
                        }
                    }
                }

                @JavascriptInterface
                fun onVideoZoomChanged(scale: Float) {
                    runOnUiThread {
                        tab.videoZoomScale = scale.coerceIn(1.0f, 8.0f)
                    }
                }

                @JavascriptInterface
                fun onAdjustBrightness(deltaFraction: Float) {
                    runOnUiThread {
                        adjustScreenBrightness(deltaFraction)
                    }
                }

                @JavascriptInterface
                fun onAdjustVolume(deltaFraction: Float) {
                    runOnUiThread {
                        adjustMediaVolume(deltaFraction)
                    }
                }

                @JavascriptInterface
                fun onSaveSnapshot(dataUrl: String) {
                    runOnUiThread {
                        saveBase64Snapshot(dataUrl)
                    }
                }

                @JavascriptInterface
                fun onXVideosStreamsExtracted(
                    hlsUrl: String,
                    highMp4: String,
                    lowMp4: String,
                    title: String
                ) {
                    runOnUiThread {
                        tab.isXVideosPlayer = true
                        if (title.isNotBlank()) {
                            tab.title = title
                        }
                        if (highMp4.isNotBlank()) {
                            tab.directMp4Url = highMp4
                            tab.addDetectedStream(highMp4, "MP4 HD (url_high)", tab.url)
                        } else if (lowMp4.isNotBlank() && tab.directMp4Url.isBlank()) {
                            tab.directMp4Url = lowMp4
                        }
                        if (hlsUrl.isNotBlank()) {
                            tab.addDetectedStream(hlsUrl, "HLS 1080p/HD", tab.url)
                        }
                        if (lowMp4.isNotBlank() && lowMp4 != highMp4) {
                            tab.addDetectedStream(lowMp4, "MP4 SD (url_low)", tab.url)
                        }
                    }
                }

                @JavascriptInterface
                fun onResolutionInfoDetected(
                    activeRes: String,
                    maxRes: String,
                    minRes: String,
                    highestUrl: String,
                    lowestUrl: String
                ) {
                    runOnUiThread {
                        if (activeRes.isNotBlank()) tab.activeResolution = activeRes
                        if (maxRes.isNotBlank()) tab.maxResolution = maxRes
                        if (minRes.isNotBlank()) tab.minResolution = minRes
                        if (highestUrl.isNotBlank()) {
                            tab.highestStreamUrl = highestUrl
                            val label = if (maxRes.isNotBlank()) "Luồng $maxRes [Cao nhất]" else "Luồng Cao nhất"
                            tab.addDetectedStream(highestUrl, label, tab.url)
                        }
                        if (lowestUrl.isNotBlank() && lowestUrl != highestUrl) {
                            tab.lowestStreamUrl = lowestUrl
                            val label = if (minRes.isNotBlank()) "Luồng $minRes [Thấp nhất]" else "Luồng Thấp nhất"
                            tab.addDetectedStream(lowestUrl, label, tab.url)
                        }
                    }
                }

                @JavascriptInterface
                fun onStreamVariantDetected(url: String, label: String) {
                    runOnUiThread {
                        if (url.isNotBlank()) {
                            tab.addDetectedStream(url, label, tab.url)
                        }
                    }
                }

                @JavascriptInterface
                fun onInstallChromeStoreAddon(storeUrl: String) {
                    runOnUiThread {
                        installChromeAddon(storeUrl)
                    }
                }

                @JavascriptInterface
                fun onGoogleProfileDetected(name: String?, email: String?, avatarUrl: String?) {
                    val cleanEmail = email?.trim().orEmpty()
                    if (cleanEmail.isBlank()) return
                    runOnUiThread {
                        val prevEmail = googleSyncProfile.email
                        val updated = GoogleAccountSyncManager.updateDetectedAccount(
                            context = this@MainActivity,
                            name = name.orEmpty(),
                            email = cleanEmail,
                            avatarUrl = avatarUrl.orEmpty()
                        )
                        googleSyncProfile = updated
                        if (!prevEmail.equals(cleanEmail, ignoreCase = true)) {
                            showTransientStatus("✅ Đã kết nối Tài khoản Google: $cleanEmail — Đã mở khóa ✨ AI Gemini")
                        }
                        if (pendingOpenGeminiAfterLogin) {
                            pendingOpenGeminiAfterLogin = false
                            openGeminiAssistant(pendingGeminiPrompt)
                        }
                    }
                }

                @JavascriptInterface
                fun onQuickDownloadVideo(srcUrl: String) {
                    runOnUiThread {
                        val candidate = srcUrl.ifBlank { tab.directMp4Url.ifBlank { tab.highestStreamUrl } }
                        startHyperDownload(tab, candidate, toVault = saveToPrivateVault)
                    }
                }

                @JavascriptInterface
                fun onEnterPipMode() {
                    runOnUiThread {
                        enterVideoPip()
                    }
                }

                @JavascriptInterface
                fun onTextSelected(rawText: String?) {
                    val clean = rawText?.trim().orEmpty()
                    runOnUiThread {
                        if (clean.length >= 2) {
                            selectedWebText = clean
                            selectedWebTranslation = null
                            isTranslatingSelection = false
                        } else {
                            selectedWebText = ""
                            selectedWebTranslation = null
                        }
                    }
                }

                @JavascriptInterface
                fun onSubtitleCue(cueText: String?) {
                    val orig = cueText?.trim().orEmpty()
                    if (orig.isBlank() || !bilingualSubtitlesEnabled) return
                    lifecycleScope.launch {
                        val wantPy = (subtitleDisplayMode == SubtitleDisplayMode.ZH_VI_PINYIN)
                        val translated = ChineseViTranslator.translateCue(orig, includePinyin = wantPy)
                        val oq = org.json.JSONObject.quote(translated.original)
                        val vq = org.json.JSONObject.quote(translated.vietnamese)
                        val pq = org.json.JSONObject.quote(translated.pinyin)
                        tab.webView?.evaluateJavascript(
                            "if(window.__xbSetSubtitleZhVi){window.__xbSetSubtitleZhVi($oq,$vq,$pq);}",
                            null
                        )
                    }
                }

                @JavascriptInterface
                fun gmXhr(reqId: String, method: String, url: String, headersJson: String, body: String) {
                    val ua = resolveUserAgentForTab(tab, url)
                    NativeGmXhrEngine.executeAsync(
                        method = method,
                        url = url,
                        headersJson = headersJson,
                        body = body.ifEmpty { null },
                        userAgent = ua
                    ) { res ->
                        val payload = org.json.JSONObject().apply {
                            put("ok", res.ok)
                            put("status", res.status)
                            put("statusText", res.statusText)
                            put("responseText", res.responseText)
                            put("responseHeaders", res.responseHeaders)
                            put("finalUrl", res.finalUrl)
                            put("error", res.error)
                        }.toString()
                        val safeId = org.json.JSONObject.quote(reqId)
                        runOnUiThread {
                            tab.webView?.evaluateJavascript(
                                "if(window.__xbGmXhrDispatch){window.__xbGmXhrDispatch($safeId,$payload);}",
                                null
                            )
                        }
                    }
                }
            }, "AndroidVideoBridge")

            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val reqUrl = request?.url?.toString() ?: return null
                    if (youtubeAdBlockEnabled && AdBlockEngine.isYouTubeAdRequest(reqUrl)) {
                        view?.post {
                            blockedAdsCount++
                            PrivacyStatsManager.increment(this@MainActivity, ads = 1L)
                        }
                        if (request?.isForMainFrame == true) {
                            reportFilterBlocked(tab, reqUrl, "Yêu cầu quảng cáo YouTube đã bị chặn bởi bộ lọc.", view)
                        }
                        return AdBlockEngine.createEmptyResponse()
                    }
                    if (isAdBlockEffectiveForUrl(tab.url)) {
                        if (dnsBoostProvider != DnsBoostProvider.OFF) {
                            val reqHost = DoHResolverEngine.extractHost(reqUrl)
                            if (reqHost.isNotBlank() && DoHResolverEngine.isKnownDnsBlocked(reqHost)) {
                                view?.post {
                                    blockedAdsCount++
                                    PrivacyStatsManager.increment(this@MainActivity, ads = 1L)
                                }
                                if (request?.isForMainFrame == true) {
                                    reportFilterBlocked(tab, reqUrl, "Tên miền nằm trong danh sách chặn DNS (${dnsBoostProvider.label}).", view)
                                }
                                return AdBlockEngine.createEmptyResponse()
                            }
                        }
                        if (AdBlockEngine.isVastOrPrerollRequest(reqUrl)) {
                            view?.post {
                                blockedAdsCount++
                                PrivacyStatsManager.increment(this@MainActivity, ads = 1L)
                            }
                            return AdBlockEngine.createEmptyVastResponse()
                        }
                        if (AdBlockEngine.isAdOrTracker(reqUrl) ||
                            AdBlockEngine.isCrossDomainCamOrAdWidget(reqUrl, tab.url)
                        ) {
                            view?.post {
                                blockedAdsCount++
                                PrivacyStatsManager.increment(this@MainActivity, ads = 1L)
                            }
                            if (request?.isForMainFrame == true) {
                                reportFilterBlocked(tab, reqUrl, "URL nằm trong bộ lọc chặn quảng cáo và theo dõi.", view)
                            }
                            return AdBlockEngine.createEmptyResponse()
                        }
                    }
                    val streamType = AdBlockEngine.detectVideoStreamType(reqUrl)
                    if (streamType != null) {
                        val ref = request.requestHeaders?.get("Referer") ?: tab.url
                        view?.post { tab.addDetectedStream(reqUrl, streamType, ref) }
                    }
                    if (SubtitleFileParser.isSubtitleUrl(reqUrl)) {
                        val ref = request.requestHeaders?.get("Referer") ?: tab.url
                        val label = SubtitleFileParser.inferTrackLabel(reqUrl)
                        view?.post { tab.addDetectedSubtitle(reqUrl, label, ref) }
                    }
                    return super.shouldInterceptRequest(view, request)
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val targetUrl = request?.url?.toString() ?: return false
                    val lower = targetUrl.lowercase()
                    val hasGesture = request.hasGesture()
                    val isWebScheme = lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("about:") || lower.startsWith("blob:")

                    if (!isWebScheme) {
                        // Block automatic external app hijacks; allow user-tapped links (tel:, mailto:, banking/intent://) with confirmation
                        if (!hasGesture) {
                            blockedPopupsCount++
                            return true
                        }
                        if (lower.startsWith("intent://")) {
                            val parsed = runCatching { Intent.parseUri(targetUrl, Intent.URI_INTENT_SCHEME) }.getOrNull()
                            val fallbackUrl = parsed?.getStringExtra("browser_fallback_url")
                            if (parsed != null) {
                                val resolved = packageManager.resolveActivity(parsed, PackageManager.MATCH_DEFAULT_ONLY)
                                if (resolved != null) {
                                    val appName = resolved.loadLabel(packageManager)?.toString()?.ifBlank { "Ứng dụng ngoài" } ?: "Ứng dụng ngoài"
                                    pendingExternalIntent = PendingExternalIntent(
                                        appLabel = appName,
                                        targetUrl = targetUrl,
                                        launchIntent = parsed,
                                        fallbackUrl = fallbackUrl
                                    )
                                    return true
                                } else if (!fallbackUrl.isNullOrBlank() && fallbackUrl.startsWith("http", true)) {
                                    view?.loadUrl(fallbackUrl)
                                    return true
                                }
                            }
                            return true
                        }
                        if (lower.startsWith("tel:") || lower.startsWith("mailto:") || lower.startsWith("sms:") ||
                            lower.startsWith("zalo:") || lower.startsWith("momo:") || lower.startsWith("vnpay:") ||
                            lower.startsWith("tg:") || lower.startsWith("whatsapp:") || lower.startsWith("fb:") ||
                            lower.startsWith("shopee:") || lower.startsWith("lazada:")
                        ) {
                            val extIntent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                            val resolved = packageManager.resolveActivity(extIntent, PackageManager.MATCH_DEFAULT_ONLY)
                            if (resolved != null) {
                                val appName = resolved.loadLabel(packageManager)?.toString()?.ifBlank { "Ứng dụng ngoài" } ?: "Ứng dụng ngoài"
                                pendingExternalIntent = PendingExternalIntent(
                                    appLabel = appName,
                                    targetUrl = targetUrl,
                                    launchIntent = extIntent
                                )
                            } else {
                                showTransientStatus("Không tìm thấy ứng dụng hỗ trợ liên kết này")
                            }
                            return true
                        }
                        blockedPopupsCount++
                        return true
                    }

                    val current = view?.url ?: tab.url
                    val isSuspicious = AdBlockEngine.isSuspiciousRedirect(
                        currentUrl = current,
                        targetUrl = targetUrl,
                        strictTabLock = strictTabLock,
                        hasUserGesture = hasGesture
                    )
                    if (isSuspicious) {
                        blockedPopupsCount++
                        return true
                    }
                    return false
                }

                override fun onReceivedSslError(
                    view: WebView?,
                    handler: SslErrorHandler?,
                    error: SslError?
                ) {
                    handler?.cancel()
                    val badUrl = error?.url ?: tab.url
                    val badHost = SiteSettingsManager.normalizeHost(badUrl).ifBlank { badUrl }
                    runOnUiThread {
                        PrivacyStatsManager.increment(this@MainActivity, phishing = 1L)
                        privacyStats = PrivacyStatsManager.load(this@MainActivity)
                        pendingSslErrorHandler = null
                        pendingPhishingUrl = null
                        pendingPhishingAlert = null
                        tab.isLoading = false
                        tab.progress = 0
                        tab.httpsVerified = false
                        tab.loadError = PageLoadError(
                            title = "Kết nối không an toàn (SSL)",
                            detail = "Chứng chỉ SSL của $badHost không hợp lệ hoặc đã hết hạn. Đã chặn kết nối để bảo vệ dữ liệu của bạn.",
                            url = badUrl,
                            isSsl = true
                        )
                    }
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame != true) return
                    val code = error?.errorCode ?: 0
                    val desc = error?.description?.toString().orEmpty()
                    val failedUrl = request.url?.toString() ?: tab.url
                    runOnUiThread {
                        tab.isLoading = false
                        tab.progress = 0
                        tab.httpsVerified = false
                        tab.loadError = buildPageLoadError(failedUrl, code, desc)
                    }
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    url?.let {
                        if (it != "about:blank") {
                            tab.url = it
                            tab.directMp4Url = ""
                            tab.isXVideosPlayer = false
                            tab.qualityMode = StreamQualityMode.MAX_HD
                            tab.activeResolution = ""
                            tab.maxResolution = ""
                            tab.minResolution = ""
                            tab.highestStreamUrl = ""
                            tab.lowestStreamUrl = ""
                            tab.fitMode = VideoFitMode.CONTAIN
                            tab.colorPreset = VideoColorPreset.NATURAL
                            tab.isMirrored = false
                            tab.loopStartSec = -1
                            tab.loopEndSec = -1
                            tab.detectedStreams.clear()
                            tab.detectedSubtitles.clear()
                            prewarmDnsHost(it)
                        }
                    }
                    tab.isLoading = true
                    tab.loadError = null
                    tab.httpsVerified = false
                    tab.progress = 0
                    tab.canGoBack = view?.canGoBack() ?: false
                    tab.canGoForward = view?.canGoForward() ?: false
                    view?.evaluateJavascript(
                        AdBlockEngine.buildBoostScript(strictTabLock, adBlockEnabled, tab.sharpMode.level, backgroundPlayGlobal),
                        null
                    )
                    view?.evaluateJavascript(
                        AdBlockEngine.buildYouTubeAdBlockScript(youtubeAdBlockEnabled),
                        null
                    )
                    val desktopNow = isDesktopModeEffective(tab, url ?: tab.url)
                    if (desktopNow) {
                        view?.evaluateJavascript(AdBlockEngine.buildDesktopViewportJs(true), null)
                    }
                    view?.evaluateJavascript(VietnameseInputEngine.buildScript(vietnameseImeMode), null)
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    tab.isLoading = false
                    tab.canGoBack = view?.canGoBack() ?: false
                    tab.canGoForward = view?.canGoForward() ?: false
                    if (tab.loadError == null) {
                        tab.progress = 100
                        tab.httpsVerified = !url.isNullOrBlank() && url.startsWith("https://", ignoreCase = true)
                        url?.let {
                            if (it != "about:blank") {
                                tab.url = it
                                if (!tab.isIncognito && saveHistoryEnabled) {
                                    BrowserDataStore.recordVisit(this@MainActivity, tab.title, it)
                                    refreshLibraryLists()
                                }
                                if (restoreTabsEnabled) {
                                    BrowserDataStore.saveSessionTabs(this@MainActivity, tabs.toList(), activeTabId)
                                }
                            }
                        }
                    } else {
                        tab.httpsVerified = false
                    }
                    view?.evaluateJavascript(
                        AdBlockEngine.buildBoostScript(strictTabLock, adBlockEnabled, tab.sharpMode.level, backgroundPlayGlobal),
                        null
                    )
                    view?.evaluateJavascript(
                        AdBlockEngine.buildYouTubeAdBlockScript(youtubeAdBlockEnabled),
                        null
                    )
                    val desktopNow = isDesktopModeEffective(tab, url ?: tab.url)
                    view?.evaluateJavascript(AdBlockEngine.buildDesktopViewportJs(desktopNow), null)
                    view?.evaluateJavascript(VietnameseInputEngine.buildScript(vietnameseImeMode), null)
                    view?.evaluateJavascript(FlagshipWebScripts.buildSmartSelectionJs(), null)
                    applySubtitleConfigToTab(tab, pushExternalCues = externalSubtitleCues.isNotEmpty())
                    applySiteRuleToWebView(tab, url ?: tab.url)
                    if (!url.isNullOrBlank() && (url.contains("google.", ignoreCase = true) || url.contains("youtube.com", ignoreCase = true))) {
                        runCatching { CookieManager.getInstance().flush() }
                        view?.evaluateJavascript(GoogleAccountSyncManager.buildGoogleProfileDetectorJs(), null)
                        if (!googleSyncProfile.isSignedIn && GoogleAccountSyncManager.hasGoogleAuthCookie()) {
                            updateGoogleSyncProfile(googleSyncProfile.copy(isSignedIn = true))
                            if (pendingOpenGeminiAfterLogin) {
                                pendingOpenGeminiAfterLogin = false
                                openGeminiAssistant(pendingGeminiPrompt)
                            }
                        }
                    }
                    if (tab.colorPreset != VideoColorPreset.NATURAL) {
                        view?.evaluateJavascript(AdBlockEngine.buildSetColorPresetJs(tab.colorPreset.code), null)
                    }
                    view?.evaluateJavascript(
                        ChromeAddonManager.buildAddonInjectionScript(
                            context = this@MainActivity,
                            pageUrl = tab.url,
                            floatingVideoPinEnabled = floatingVideoPinEnabled,
                            nightModeEnabled = webNightModeEnabled
                        ),
                        null
                    )
                    val savedSec = url?.let { sessionPlaybackPositions[it] } ?: 0
                    if (savedSec > 8) {
                        view?.postDelayed({
                            view.evaluateJavascript(AdBlockEngine.buildSeekToTimeJs(savedSec), null)
                        }, 900L)
                    }
                    view?.postDelayed({
                        if (tab.id == activeTabId && !tab.isHomePage) {
                            TabThumbnailCache.capture(tab.id, view)
                        }
                    }, 480L)
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    tab.progress = newProgress
                    if (newProgress >= 85) {
                        view?.evaluateJavascript(
                            AdBlockEngine.buildBoostScript(strictTabLock, adBlockEnabled, tab.sharpMode.level, backgroundPlayGlobal),
                            null
                        )
                        view?.evaluateJavascript(
                            AdBlockEngine.buildYouTubeAdBlockScript(youtubeAdBlockEnabled),
                            null
                        )
                        val desktopNow = isDesktopModeEffective(tab)
                        if (desktopNow) {
                            view?.evaluateJavascript(AdBlockEngine.buildDesktopViewportJs(true), null)
                        }
                        view?.evaluateJavascript(VietnameseInputEngine.buildScript(vietnameseImeMode), null)
                    }
                }

                override fun onReceivedTitle(view: WebView?, title: String?) {
                    if (!title.isNullOrBlank() && title != "about:blank") {
                        tab.title = title
                    }
                }

                override fun onCreateWindow(
                    view: WebView?,
                    isDialog: Boolean,
                    isUserGesture: Boolean,
                    resultMsg: Message?
                ): Boolean {
                    val immediateHref = view?.hitTestResult?.extra
                    if (!immediateHref.isNullOrBlank() &&
                        (immediateHref.startsWith("http://", true) || immediateHref.startsWith("https://", true))
                    ) {
                        val blocked = AdBlockEngine.isSuspiciousRedirect(
                            currentUrl = view.url ?: tab.url,
                            targetUrl = immediateHref,
                            strictTabLock = strictTabLock,
                            hasUserGesture = isUserGesture
                        )
                        if (blocked) {
                            blockedPopupsCount++
                        } else {
                            view.loadUrl(immediateHref)
                        }
                        return false
                    }

                    val transport = resultMsg?.obj as? WebView.WebViewTransport
                    if (transport != null && view != null) {
                        val tempWebView = WebView(view.context).apply {
                            settings.javaScriptEnabled = true
                            var handled = false
                            webViewClient = object : WebViewClient() {
                                private fun handleCapturedUrl(capturedUrl: String?): Boolean {
                                    if (handled || capturedUrl.isNullOrBlank() || capturedUrl == "about:blank") {
                                        return true
                                    }
                                    handled = true
                                    val blocked = AdBlockEngine.isSuspiciousRedirect(
                                        currentUrl = view.url ?: tab.url,
                                        targetUrl = capturedUrl,
                                        strictTabLock = strictTabLock,
                                        hasUserGesture = isUserGesture
                                    )
                                    if (blocked) {
                                        blockedPopupsCount++
                                    } else {
                                        view.post { view.loadUrl(capturedUrl) }
                                    }
                                    post {
                                        runCatching {
                                            stopLoading()
                                            destroy()
                                        }
                                    }
                                    return true
                                }

                                override fun shouldOverrideUrlLoading(
                                    tempView: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean = handleCapturedUrl(request?.url?.toString())

                                override fun onPageStarted(
                                    tempView: WebView?,
                                    url: String?,
                                    favicon: Bitmap?
                                ) {
                                    handleCapturedUrl(url)
                                }
                            }
                            postDelayed({
                                if (!handled) {
                                    handled = true
                                    runCatching {
                                        stopLoading()
                                        destroy()
                                    }
                                }
                            }, 2500L)
                        }
                        transport.webView = tempWebView
                        resultMsg.sendToTarget()
                        return true
                    }

                    if (view != null) {
                        val focusHandler = Handler(Looper.getMainLooper()) { msg ->
                            val focusedUrl = msg.data?.getString("url")
                            if (!focusedUrl.isNullOrBlank()) {
                                val blocked = AdBlockEngine.isSuspiciousRedirect(
                                    currentUrl = view.url ?: tab.url,
                                    targetUrl = focusedUrl,
                                    strictTabLock = strictTabLock,
                                    hasUserGesture = isUserGesture
                                )
                                if (blocked) {
                                    blockedPopupsCount++
                                } else {
                                    view.loadUrl(focusedUrl)
                                }
                            }
                            true
                        }
                        view.requestFocusNodeHref(Message.obtain(focusHandler))
                    }
                    return false
                }

                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    pendingFilePathCallback?.onReceiveValue(null)
                    pendingFilePathCallback = filePathCallback
                    val acceptTypes = fileChooserParams?.acceptTypes?.filter { it.isNotBlank() }.orEmpty()
                    val mime = if (acceptTypes.size == 1 && acceptTypes[0].contains("/")) acceptTypes[0] else "*/*"
                    val allowMulti = fileChooserParams?.mode == FileChooserParams.MODE_OPEN_MULTIPLE
                    val picker = Intent(Intent.ACTION_GET_CONTENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = mime
                        if (allowMulti) putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                        if (acceptTypes.size > 1 && acceptTypes.all { it.contains("/") }) {
                            putExtra(Intent.EXTRA_MIME_TYPES, acceptTypes.toTypedArray())
                        }
                    }
                    return runCatching {
                        fileChooserLauncher.launch(Intent.createChooser(picker, "Chọn tệp để tải lên"))
                        true
                    }.getOrElse {
                        pendingFilePathCallback?.onReceiveValue(null)
                        pendingFilePathCallback = null
                        false
                    }
                }

                override fun onJsAlert(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    result: JsResult?
                ): Boolean {
                    pendingJsDialog = PendingJsDialog(
                        type = "alert",
                        host = AdBlockEngine.extractBaseDomain(url.orEmpty()).ifBlank { "Trang web" },
                        message = message.orEmpty(),
                        jsResult = result
                    )
                    return true
                }

                override fun onJsConfirm(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    result: JsResult?
                ): Boolean {
                    pendingJsDialog = PendingJsDialog(
                        type = "confirm",
                        host = AdBlockEngine.extractBaseDomain(url.orEmpty()).ifBlank { "Trang web" },
                        message = message.orEmpty(),
                        jsResult = result
                    )
                    return true
                }

                override fun onJsPrompt(
                    view: WebView?,
                    url: String?,
                    message: String?,
                    defaultValue: String?,
                    result: JsPromptResult?
                ): Boolean {
                    pendingJsDialog = PendingJsDialog(
                        type = "prompt",
                        host = AdBlockEngine.extractBaseDomain(url.orEmpty()).ifBlank { "Trang web" },
                        message = message.orEmpty(),
                        defaultValue = defaultValue.orEmpty(),
                        jsPromptResult = result
                    )
                    return true
                }

                override fun onPermissionRequest(request: PermissionRequest?) {
                    if (request == null) return
                    val res = request.resources ?: emptyArray()
                    val androidPerms = mutableListOf<String>()
                    val labels = mutableListOf<String>()
                    if (res.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)) {
                        androidPerms.add(Manifest.permission.CAMERA)
                        labels.add("Camera")
                    }
                    if (res.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)) {
                        androidPerms.add(Manifest.permission.RECORD_AUDIO)
                        labels.add("Micro")
                    }
                    if (labels.isEmpty() && res.contains(PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID)) {
                        runOnUiThread { runCatching { request.grant(res) } }
                        return
                    }
                    val host = request.origin?.host ?: "Trang web"
                    runOnUiThread {
                        pendingWebPermission = PendingWebPermission(
                            host = host,
                            summary = labels.joinToString(" & ").ifBlank { "Đa phương tiện" },
                            androidPermissions = androidPerms.toTypedArray(),
                            onGrant = { runCatching { request.grant(res) } },
                            onDeny = { runCatching { request.deny() } }
                        )
                    }
                }

                override fun onGeolocationPermissionsShowPrompt(
                    origin: String?,
                    callback: GeolocationPermissions.Callback?
                ) {
                    if (callback == null) return
                    val host = AdBlockEngine.extractBaseDomain(origin.orEmpty()).ifBlank { origin ?: "Trang web" }
                    runOnUiThread {
                        pendingWebPermission = PendingWebPermission(
                            host = host,
                            summary = "Vị trí GPS",
                            androidPermissions = arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ),
                            onGrant = { callback.invoke(origin, true, false) },
                            onDeny = { callback.invoke(origin, false, false) }
                        )
                    }
                }

                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    if (view == null) return
                    if (customFullscreenView != null) {
                        callback?.onCustomViewHidden()
                        return
                    }
                    customFullscreenView = view
                    customViewCallback = callback
                    showFullscreenHud = false
                    enterImmersiveLandscape()
                }

                override fun onHideCustomView() {
                    exitFullscreen()
                }
            }

            setDownloadListener { downloadUrl, _, contentDisposition, mimetype, _ ->
                if (downloadUrl.isBlank()) return@setDownloadListener
                val guessed = URLUtil.guessFileName(downloadUrl, contentDisposition, mimetype)
                startHyperDownload(
                    tab = tab,
                    targetUrl = downloadUrl,
                    toVault = saveToPrivateVault,
                    customFileName = guessed,
                    mimeTypeHint = mimetype.orEmpty()
                )
            }
        }

        tab.webView = wv
        webViewHostContainer?.let { host ->
            if (wv.parent !== host) {
                (wv.parent as? ViewGroup)?.removeView(wv)
                host.addView(wv)
            }
        }
        return wv
    }

    private fun syncWebViewVisibility() {
        val host = webViewHostContainer ?: return
        val active = currentTab()
        tabs.forEach { tab ->
            val wv = tab.webView ?: return@forEach
            if (wv.parent !== host) {
                (wv.parent as? ViewGroup)?.removeView(wv)
                host.addView(wv)
            }
            val shouldBeVisible = tab.id == active.id && !tab.isHomePage
            wv.visibility = if (shouldBeVisible) View.VISIBLE else View.GONE
        }
    }

    private fun enterImmersiveLandscape() {
        fullscreenZoomScale = 1.0f
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun exitFullscreen() {
        val view = customFullscreenView
        if (view != null) {
            view.scaleX = 1.0f
            view.scaleY = 1.0f
            view.translationX = 0f
            view.translationY = 0f
            (view.parent as? ViewGroup)?.removeView(view)
            customFullscreenView = null
        }
        fullscreenContainerRef = null
        fullscreenZoomScale = 1.0f
        fullscreenTouchLocked = false
        fullscreenHolding2x = false
        fullscreenGestureHud = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        showFullscreenHud = false

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.show(WindowInsetsCompat.Type.systemBars())
    }

    private fun enterVideoPip() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            runCatching {
                enterPictureInPictureMode(params)
            }.onFailure {
                Toast.makeText(this, "Thiết bị không hỗ trợ PiP", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Yêu cầu Android 8.0+ cho PiP", Toast.LENGTH_SHORT).show()
        }
    }

    private fun runVideoJs(tab: BrowserTab, script: String) {
        tab.webView?.evaluateJavascript(script, null)
    }

    private fun cycleVideoSpeed(tab: BrowserTab) {
        val currentIdx = speedSteps.indexOfFirst { kotlin.math.abs(it - tab.playbackSpeed) < 0.05f }
        val nextSpeed = speedSteps[(currentIdx + 1) % speedSteps.size]
        tab.playbackSpeed = nextSpeed
        runVideoJs(tab, AdBlockEngine.buildSetSpeedJs(nextSpeed))
    }

    private fun cycleQualityMode(tab: BrowserTab) {
        val next = tab.qualityMode.next()
        applyExplicitQualityMode(tab, next)
    }

    private fun applyExplicitQualityMode(tab: BrowserTab, mode: StreamQualityMode) {
        tab.qualityMode = mode
        runVideoJs(tab, AdBlockEngine.buildSetQualityModeJs(mode.code))
        val resHint = when (mode) {
            StreamQualityMode.MAX_HD -> if (tab.maxResolution.isNotBlank()) " (${tab.maxResolution})" else ""
            StreamQualityMode.MIN_FAST -> if (tab.minResolution.isNotBlank()) " (${tab.minResolution})" else ""
            StreamQualityMode.AUTO_OPT -> ""
        }
        showTransientStatus("📶 Luồng phát: ${mode.label}$resHint")
    }

    private fun cycleSharpMode(tab: BrowserTab) {
        val next = tab.sharpMode.next()
        tab.sharpMode = next
        runVideoJs(tab, AdBlockEngine.buildSetSharpModeJs(next.level))
        showTransientStatus("Độ nét Video: ${next.label}")
    }

    private fun toggleOrCycleZoom(tab: BrowserTab) {
        val nextScale = when {
            tab.videoZoomScale > 1.05f -> 1.0f
            else -> 2.0f
        }
        tab.videoZoomScale = nextScale
        runVideoJs(tab, AdBlockEngine.buildSetVideoZoomJs(nextScale))
    }

    private fun toggleFullscreenZoom() {
        val container = fullscreenContainerRef ?: return
        val next = if (fullscreenZoomScale > 1.05f) 1.0f else 2.0f
        container.setZoom(next)
    }

    private fun cycleAudioBoost(tab: BrowserTab) {
        val idx = audioBoostSteps.indexOf(tab.audioBoostPercent)
        val nextBoost = audioBoostSteps[(idx + 1) % audioBoostSteps.size]
        tab.audioBoostPercent = nextBoost
        runVideoJs(tab, AdBlockEngine.buildSetAudioBoostJs(nextBoost))
        showTransientStatus("🔊 Khuếch đại âm thanh: $nextBoost%")
    }

    private fun adjustScreenBrightness(deltaFraction: Float) {
        val lp = window.attributes
        val base = if (currentScreenBrightness >= 0f) {
            currentScreenBrightness
        } else if (lp.screenBrightness >= 0f) {
            lp.screenBrightness
        } else {
            0.5f
        }
        val next = (base + deltaFraction).coerceIn(0.05f, 1.0f)
        currentScreenBrightness = next
        lp.screenBrightness = next
        window.attributes = lp
        val msg = "☀️ Độ sáng: ${(next * 100).toInt()}%"
        if (customFullscreenView != null) {
            fullscreenGestureHud = msg
        } else {
            showTransientStatus(msg)
        }
    }

    private fun adjustMediaVolume(deltaFraction: Float) {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val curVol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val step = (deltaFraction * maxVol * 1.4f).toInt().let {
            if (it == 0 && kotlin.math.abs(deltaFraction) > 0.03f) {
                if (deltaFraction > 0) 1 else -1
            } else it
        }
        val nextVol = (curVol + step).coerceIn(0, maxVol)
        am.setStreamVolume(AudioManager.STREAM_MUSIC, nextVol, 0)
        val pct = ((nextVol.toFloat() / maxVol.toFloat()) * 100f).toInt()
        val msg = "🔊 Âm lượng: $pct%"
        if (customFullscreenView != null) {
            fullscreenGestureHud = msg
        } else {
            showTransientStatus(msg)
        }
    }

    private fun saveBase64Snapshot(dataUrl: String) {
        if (dataUrl == "ERROR:NO_VIDEO") {
            showTransientStatus("Không tìm thấy video đang phát để chụp!")
            return
        }
        if (dataUrl == "ERROR:CORS" || !dataUrl.contains(",")) {
            showTransientStatus("Trang web khóa xuất ảnh trực tiếp (CORS) — hãy thử phát qua Cinema!")
            return
        }
        runCatching {
            val base64 = dataUrl.substringAfter(",")
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            if (saveToPrivateVault) {
                PrivateVaultManager.saveSnapshotToVault(this, bytes)
                refreshVaultItems()
                showTransientStatus("📸 Đã lưu ảnh kín vào Kho Ẩn (không hiện ở Thư viện)!")
                return
            }
            val fileName = "XBrowser_Snap_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/XBrowserTurbo")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("Không tạo được tệp ảnh")
            resolver.openOutputStream(uri)?.use { out ->
                out.write(bytes)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            showTransientStatus("📸 Đã lưu ảnh khung hình vào Pictures/XBrowserTurbo!")
        }.onFailure { err ->
            showTransientStatus("Lỗi lưu ảnh: ${err.message ?: "Không xác định"}")
        }
    }

    private fun copyTextToClipboard(text: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText("XBrowser Stream", text))
        showTransientStatus("📋 Đã sao chép liên kết video!")
    }

    private fun extractAndPopoutIframe(tab: BrowserTab) {
        tab.webView?.evaluateJavascript(AdBlockEngine.buildExtractIframeUrlJs()) { raw ->
            val clean = raw?.trim()?.trim('"').orEmpty()
            if (clean.startsWith("http", ignoreCase = true)) {
                showStreamSheet = false
                loadInputInTab(tab, clean)
                showTransientStatus("🪟 Đã bung Iframe Video ra toàn trang!")
            } else {
                showTransientStatus("Không tìm thấy khung Iframe nhúng trên trang này")
            }
        }
    }

    private fun downloadVideoMp4(tab: BrowserTab, mp4Url: String) {
        startHyperDownload(tab = tab, targetUrl = mp4Url, toVault = false)
    }

    private fun cycleUserAgentProfile() {
        userAgentProfile = userAgentProfile.next()
        tabs.forEach { tab ->
            val desktopNow = isDesktopModeEffective(tab)
            tab.webView?.let { wv ->
                wv.settings.userAgentString = resolveUserAgentForTab(tab)
                wv.evaluateJavascript(AdBlockEngine.buildDesktopViewportJs(desktopNow), null)
                if (!tab.isHomePage && tab.id == activeTabId) {
                    wv.reload()
                }
            }
        }
        showTransientStatus("🌐 Chế độ Trình duyệt: ${userAgentProfile.label}")
    }

    private fun cycleColorPreset(tab: BrowserTab) {
        val next = tab.colorPreset.next()
        tab.colorPreset = next
        runVideoJs(tab, AdBlockEngine.buildSetColorPresetJs(next.code))
        showTransientStatus("🎨 Bộ lọc màu: ${next.label}")
    }

    private fun cycleSleepTimer() {
        sleepTimerOption = sleepTimerOption.next()
        showTransientStatus(
            if (sleepTimerOption == SleepTimerOption.OFF) "🌙 Đã tắt Hẹn giờ ngủ"
            else "🌙 Hẹn giờ tự tắt & ngụy trang: ${sleepTimerOption.label}"
        )
    }

    private fun jumpVideoPercent(tab: BrowserTab, percent: Int) {
        runVideoJs(tab, AdBlockEngine.buildJumpPercentJs(percent))
        showTransientStatus("⏩ Nhảy tới $percent% video")
    }

    private fun openVaultOverlay() {
        refreshVaultItems()
        val hasPin = PrivateVaultManager.getVaultPin(this).isNotEmpty()
        vaultUnlocked = false
        showVaultSheet = true
        if (biometricVaultEnabled && BiometricAuthHelper.isBiometricAvailable(this)) {
            BiometricAuthHelper.authenticate(
                activity = this,
                title = "Mở Kho ẩn XBrowser",
                subtitle = "Xác thực vân tay hoặc khuôn mặt để mở khoá",
                onSuccess = { vaultUnlocked = true },
                onError = { /* Giữ màn hình nhập PIN dự phòng */ }
            )
        }
    }

    private fun closeVaultOverlay() {
        showVaultSheet = false
        if (PrivateVaultManager.getVaultPin(this).isNotEmpty()) {
            vaultUnlocked = false
        }
    }

    private fun loadCommercialUiPrefs() {
        val prefs = getSharedPreferences("xb_ui_prefs", Context.MODE_PRIVATE)
        val preset = AppThemePreset.fromCode(prefs.getString("theme_code", AppThemePreset.LIQUID_GLASS_DARK.code))
        appThemePreset = preset
        CinemaColors.liquidGlassEnabled = prefs.getBoolean("liquid_glass_on", true)
        CinemaColors.glassOpacity = prefs.getFloat("glass_opacity", 0.68f).coerceIn(0.35f, 0.95f)
        CinemaColors.glassBorderGlow = prefs.getFloat("glass_border_glow", 0.45f).coerceIn(0.15f, 1.0f)
        CinemaColors.glassCornerDp = prefs.getInt("glass_corner_dp", 22).coerceIn(12, 28)
        val storedTint = prefs.getLong("glass_tint_hex", 0xFF4F8DFFL)
        CinemaColors.glassTintHex = if (storedTint == 0xFF4285F4L || storedTint == 0xFF5B8CFFL) {
            0xFF4F8DFFL
        } else {
            storedTint
        }
        CinemaColors.applyTheme(preset)
        bottomAddressBarEnabled = prefs.getBoolean("bottom_address_bar", false)
        pinnedDownloadBarEnabled = prefs.getBoolean("pinned_download_bar", false)
        floatingVideoPinEnabled = prefs.getBoolean("video_pin", true)
        webNightModeEnabled = prefs.getBoolean("web_night", false)
        autoHttpsUpgradeEnabled = prefs.getBoolean("auto_https", true)
        wipeOnExitEnabled = prefs.getBoolean("wipe_on_exit", false)
        restoreTabsEnabled = prefs.getBoolean("restore_tabs", true)
        saveHistoryEnabled = prefs.getBoolean("save_history", true)
        webTextZoom = prefs.getInt("web_text_zoom", 100).coerceIn(80, 150)
        flagSecureEnabled = prefs.getBoolean("flag_secure", false)
        voiceSearchLanguage = prefs.getString("voice_lang", "vi-VN") ?: "vi-VN"
        youtubeAdBlockEnabled = prefs.getBoolean("yt_adblock", true)
        desktopModeGlobal = prefs.getBoolean("desktop_global", false)
        vietnameseImeMode = VietnameseImeMode.fromCode(prefs.getString("vi_ime_mode", VietnameseImeMode.TELEX.code))
        biometricVaultEnabled = prefs.getBoolean("bio_vault", false)
        biometricIncognitoLockEnabled = prefs.getBoolean("bio_incognito", false)
        tabFreezerEnabled = prefs.getBoolean("tab_freezer", true)
        bilingualSubtitlesEnabled = prefs.getBoolean("bilingual_sub", false)
        subtitleDisplayMode = SubtitleDisplayMode.fromCode(prefs.getString("sub_mode", SubtitleDisplayMode.ZH_VI_PINYIN.code))
        subtitleFontSizePx = prefs.getInt("sub_font_px", 16).coerceIn(13, 22)
        subtitleOffsetMs = prefs.getLong("sub_offset_ms", 0L).coerceIn(-10_000L, 10_000L)
        smartLinkRepairEnabled = prefs.getBoolean("smart_link_repair", false)
        cleanUrlEnabled = prefs.getBoolean("clean_url", true)
        googleBannerDismissed = prefs.getBoolean("google_banner_dismissed", false)
        antiPhishingEnabled = prefs.getBoolean("anti_phishing", true)
        hapticsEnabled = prefs.getBoolean("haptics_on", true)
        antiWebViewStealthEnabled = prefs.getBoolean("anti_webview_stealth", true)
        fingerprintShieldEnabled = prefs.getBoolean("fp_shield", true)
    }

    private fun saveCommercialUiPrefs() {
        getSharedPreferences("xb_ui_prefs", Context.MODE_PRIVATE).edit()
            .putString("theme_code", appThemePreset.code)
            .putBoolean("liquid_glass_on", CinemaColors.liquidGlassEnabled)
            .putFloat("glass_opacity", CinemaColors.glassOpacity)
            .putFloat("glass_border_glow", CinemaColors.glassBorderGlow)
            .putInt("glass_corner_dp", CinemaColors.glassCornerDp)
            .putLong("glass_tint_hex", CinemaColors.glassTintHex)
            .putBoolean("bottom_address_bar", bottomAddressBarEnabled)
            .putBoolean("pinned_download_bar", pinnedDownloadBarEnabled)
            .putBoolean("video_pin", floatingVideoPinEnabled)
            .putBoolean("web_night", webNightModeEnabled)
            .putBoolean("auto_https", autoHttpsUpgradeEnabled)
            .putBoolean("wipe_on_exit", wipeOnExitEnabled)
            .putBoolean("restore_tabs", restoreTabsEnabled)
            .putBoolean("save_history", saveHistoryEnabled)
            .putInt("web_text_zoom", webTextZoom)
            .putBoolean("flag_secure", flagSecureEnabled)
            .putString("voice_lang", voiceSearchLanguage)
            .putBoolean("yt_adblock", youtubeAdBlockEnabled)
            .putBoolean("desktop_global", desktopModeGlobal)
            .putString("vi_ime_mode", vietnameseImeMode.code)
            .putBoolean("bio_vault", biometricVaultEnabled)
            .putBoolean("bio_incognito", biometricIncognitoLockEnabled)
            .putBoolean("tab_freezer", tabFreezerEnabled)
            .putBoolean("bilingual_sub", bilingualSubtitlesEnabled)
            .putString("sub_mode", subtitleDisplayMode.code)
            .putInt("sub_font_px", subtitleFontSizePx)
            .putLong("sub_offset_ms", subtitleOffsetMs)
            .putBoolean("smart_link_repair", smartLinkRepairEnabled)
            .putBoolean("clean_url", cleanUrlEnabled)
            .putBoolean("google_banner_dismissed", googleBannerDismissed)
            .putBoolean("anti_phishing", antiPhishingEnabled)
            .putBoolean("haptics_on", hapticsEnabled)
            .putBoolean("anti_webview_stealth", antiWebViewStealthEnabled)
            .putBoolean("fp_shield", fingerprintShieldEnabled)
            .apply()
    }

    private fun applyThemePreset(preset: AppThemePreset) {
        appThemePreset = preset
        CinemaColors.applyTheme(preset)
        saveCommercialUiPrefs()
        showTransientStatus("🎨 Đã áp dụng giao diện: ${preset.label}")
    }

    private fun refreshInstalledAddons() {
        installedAddons.clear()
        installedAddons.addAll(ChromeAddonManager.listAddons(this))
    }

    private fun reinjectAddonsIntoActiveTab() {
        reinjectAddonsIntoAllTabs()
    }

    private fun reinjectAddonsIntoAllTabs() {
        tabs.forEach { tab ->
            if (tab.isHomePage) return@forEach
            tab.webView?.evaluateJavascript(
                ChromeAddonManager.buildAddonInjectionScript(
                    context = this,
                    pageUrl = tab.url,
                    floatingVideoPinEnabled = floatingVideoPinEnabled,
                    nightModeEnabled = webNightModeEnabled
                ),
                null
            )
        }
    }

    private fun queryFileDisplayName(uri: Uri): String? {
        return runCatching {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }

    private fun installChromeAddonFromLocalUri(uri: Uri) {
        if (isInstallingAddon) {
            showTransientStatus("⏳ Đang cài tiện ích Chrome, vui lòng chờ...")
            return
        }
        isInstallingAddon = true
        showTransientStatus("📂 Đang giải nén tệp Add-on từ máy...")
        lifecycleScope.launch {
            runCatching {
                val name = queryFileDisplayName(uri)
                ChromeAddonManager.installFromLocalUri(this@MainActivity, uri, name)
            }.onSuccess { addon ->
                isInstallingAddon = false
                refreshInstalledAddons()
                reinjectAddonsIntoAllTabs()
                showTransientStatus("✅ Đã cài Add-on từ máy: ${addon.name} (v${addon.version})")
            }.onFailure { err ->
                isInstallingAddon = false
                showTransientStatus("⚠️ Cài tệp Add-on thất bại: ${err.message ?: "Không xác định"}")
            }
        }
    }

    private fun exportChromeAddonsBundle() {
        val json = ChromeAddonManager.exportAddonsBundleJson(this)
        copyTextToClipboard(json)
        showTransientStatus("📤 Đã sao chép bộ đồng bộ Add-on Chrome vào Clipboard!")
    }

    private fun importChromeAddonsBundleFromClipboard() {
        if (isInstallingAddon) {
            showTransientStatus("⏳ Đang đồng bộ Add-on Chrome, vui lòng chờ...")
            return
        }
        val raw = readClipboardText()
        if (raw.isBlank()) {
            showTransientStatus("⚠️ Clipboard trống — hãy sao chép mã đồng bộ hoặc danh sách ID/link Chrome Add-on trước")
            return
        }
        isInstallingAddon = true
        showTransientStatus("📥 Đang đồng bộ Add-on Chrome...")
        lifecycleScope.launch {
            runCatching {
                ChromeAddonManager.importAddonsBundle(this@MainActivity, raw, desktopUserAgent)
            }.onSuccess { (okCount, failCount) ->
                isInstallingAddon = false
                refreshInstalledAddons()
                reinjectAddonsIntoAllTabs()
                val msg = if (failCount == 0) {
                    "✅ Đã đồng bộ xong ($okCount Add-on Chrome đã cài/bật dùng chung mọi tab)"
                } else {
                    "⚠️ Đồng bộ xong: thành công $okCount, lỗi $failCount"
                }
                showTransientStatus(msg)
            }.onFailure { err ->
                isInstallingAddon = false
                showTransientStatus("⚠️ Nhập đồng bộ thất bại: ${err.message ?: "Không hợp lệ"}")
            }
        }
    }

    private fun installChromeAddon(rawInput: String) {
        if (isInstallingAddon) {
            showTransientStatus("⏳ Đang cài tiện ích Chrome, vui lòng chờ...")
            return
        }
        isInstallingAddon = true
        showTransientStatus("🧩 Đang tải & giải nén Add-on Chrome (.crx)...")
        lifecycleScope.launch {
            runCatching {
                ChromeAddonManager.installFromInput(this@MainActivity, rawInput, desktopUserAgent)
            }.onSuccess { addon ->
                isInstallingAddon = false
                refreshInstalledAddons()
                reinjectAddonsIntoActiveTab()
                showTransientStatus("✅ Đã cài Add-on: ${addon.name} (v${addon.version})")
            }.onFailure { err ->
                isInstallingAddon = false
                showTransientStatus("⚠️ Cài Add-on thất bại: ${err.message ?: "Không xác định"}")
            }
        }
    }

    private fun readClipboardText(): String {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return ""
        val clip = cm.primaryClip ?: return ""
        if (clip.itemCount <= 0) return ""
        return clip.getItemAt(0).coerceToText(this)?.toString()?.trim().orEmpty()
    }

    private fun refreshVaultItems() {
        vaultItems.clear()
        vaultItems.addAll(PrivateVaultManager.listItems(this))
    }

    private fun importFilesIntoVault(uris: List<Uri>) {
        if (uris.isEmpty()) return
        showTransientStatus("📥 Đang nhập ${uris.size} tệp vào Kho Ẩn...")
        lifecycleScope.launch {
            var imported = 0
            var firstItem: VaultMediaItem? = null
            for (uri in uris) {
                runCatching {
                    val name = queryFileDisplayName(uri)
                    PrivateVaultManager.importUriToVault(this@MainActivity, uri, name)
                }.onSuccess { item ->
                    imported++
                    if (firstItem == null) firstItem = item
                }
            }
            refreshVaultItems()
            if (imported > 0) {
                showTransientStatus("✅ Đã thêm $imported tệp vào Kho Ẩn (.nomedia)")
                if (imported == 1 && firstItem != null) {
                    activeVaultPreview = firstItem
                }
            } else {
                showTransientStatus("⚠️ Không thể nhập tệp đã chọn vào Kho Ẩn")
            }
        }
    }

    private fun prewarmDnsHost(url: String) {
        val provider = dnsBoostProvider
        if (provider == DnsBoostProvider.OFF) return
        DoHResolverEngine.prefetchUrl(url, provider)
    }

    private fun cycleFitMode(tab: BrowserTab) {
        val next = tab.fitMode.next()
        tab.fitMode = next
        runVideoJs(tab, AdBlockEngine.buildSetFitModeJs(next.code))
        showTransientStatus("Khung hình: ${next.label}")
    }

    private fun toggleMirror(tab: BrowserTab) {
        val next = !tab.isMirrored
        tab.isMirrored = next
        runVideoJs(tab, AdBlockEngine.buildSetMirrorJs(next))
        fullscreenContainerRef?.setMirrored(next)
        showTransientStatus(if (next) "🪞 Đã lật ngang video" else "🪞 Đã trả video về hướng gốc")
    }

    private fun cycleAbLoop(tab: BrowserTab) {
        when {
            tab.loopStartSec < 0 -> {
                val a = tab.videoPositionSec.coerceAtLeast(0)
                tab.loopStartSec = a
                tab.loopEndSec = -1
                runVideoJs(tab, AdBlockEngine.buildSetLoopJs(a, -1))
                showTransientStatus("🔁 Đã đặt điểm A (${formatDuration(a)}) — Chạm lần nữa để đặt B")
            }
            tab.loopEndSec < 0 -> {
                val b = tab.videoPositionSec.coerceAtLeast(tab.loopStartSec + 2)
                tab.loopEndSec = b
                runVideoJs(tab, AdBlockEngine.buildSetLoopJs(tab.loopStartSec, b))
                showTransientStatus("🔁 Lặp đoạn ${formatDuration(tab.loopStartSec)} → ${formatDuration(b)}")
            }
            else -> {
                tab.loopStartSec = -1
                tab.loopEndSec = -1
                runVideoJs(tab, AdBlockEngine.buildSetLoopJs(-1, -1))
                showTransientStatus("🔁 Đã tắt lặp đoạn A–B")
            }
        }
    }

    private fun triggerBossKey() {
        if (customFullscreenView != null) {
            exitFullscreen()
        }
        tabs.forEach { t ->
            t.webView?.evaluateJavascript(AdBlockEngine.buildPauseAndMuteAllJs(), null)
        }
        showShieldSheet = false
        showTabSheet = false
        showStreamSheet = false
        showUpdateSheet = false
        showVaultSheet = false
        activeVaultPreview = null
        bossKeyStealthMode = true
    }

    private fun cancelHyperDownload() {
        activeDownloadJob?.cancel()
        activeDownloadJob = null
        hyperDownloadState = HyperDownloadState()
        showTransientStatus("✕ Đã hủy tiến trình tải xuống")
    }

    private fun startHyperDownload(
        tab: BrowserTab,
        targetUrl: String,
        toVault: Boolean,
        customFileName: String = "",
        mimeTypeHint: String = ""
    ) {
        if (targetUrl.isBlank()) {
            showTransientStatus("Chưa có liên kết tải xuống!")
            return
        }
        if (hyperDownloadState.active) {
            val uaQ = tab.webView?.settings?.userAgentString ?: currentUserAgentString()
            val cookieQ = if (tab.url.isNotBlank()) CookieManager.getInstance().getCookie(tab.url) else null
            DownloadQueueManager.enqueue(
                context = this,
                url = targetUrl,
                titleHint = customFileName.ifBlank { tab.title },
                saveToVault = toVault,
                threads = downloadThreadProfile.threads,
                referer = tab.url,
                userAgent = uaQ,
                cookie = cookieQ
            )
            showTransientStatus("📥 Đã thêm vào Hàng Đợi Tải Nền (${DownloadQueueManager.tasks.size} tác vụ)")
            return
        }
        val profile = downloadThreadProfile
        val ua = tab.webView?.settings?.userAgentString ?: currentUserAgentString()
        val cookie = if (tab.url.isNotBlank()) CookieManager.getInstance().getCookie(tab.url) else null
        val titleHint = customFileName.ifBlank { tab.title }

        hyperDownloadState = HyperDownloadState(
            active = true,
            fileName = titleHint.ifBlank { "Video" },
            progressPercent = 0,
            activeThreads = profile.threads,
            targetLabel = if (toVault) "Kho Ẩn" else "Download",
            canCancel = true
        )
        showTransientStatus("🚀 Tải ${profile.threads} luồng (${if (toVault) "Kho Ẩn" else "Download"})...")

        activeDownloadJob = lifecycleScope.launch {
            try {
                val result = PrivateVaultManager.downloadHyperThreaded(
                    context = this@MainActivity,
                    url = targetUrl,
                    fileNameHint = titleHint,
                    mimeTypeHint = mimeTypeHint,
                    referer = tab.url,
                    userAgent = ua,
                    cookie = cookie,
                    threadCount = profile.threads,
                    saveToVault = toVault
                ) { state ->
                    hyperDownloadState = state
                }
                hyperDownloadState = HyperDownloadState()
                BrowserDataStore.recordDownload(
                    context = this@MainActivity,
                    fileName = result.fileName,
                    url = targetUrl,
                    location = if (result.savedToVault) "Kho Ẩn" else result.displayLocation,
                    inVault = result.savedToVault
                )
                refreshLibraryLists()
                if (result.savedToVault) {
                    refreshVaultItems()
                    showTransientStatus("🔒 Đã tải ${profile.threads} luồng vào Kho Ẩn: ${result.fileName}")
                } else {
                    showTransientStatus("✅ Đã tải ${profile.threads} luồng vào ${result.displayLocation}: ${result.fileName}")
                }
            } catch (_: CancellationException) {
                hyperDownloadState = HyperDownloadState()
                showTransientStatus("✕ Đã hủy tải xuống")
            } catch (err: Throwable) {
                hyperDownloadState = HyperDownloadState()
                showTransientStatus("⚠️ Lỗi tải ${profile.threads} luồng: ${err.message ?: "Không xác định"}")
            } finally {
                activeDownloadJob = null
            }
        }
    }

    private suspend fun performUpdateCheck(force: Boolean) {
        if (isCheckingUpdate) return
        isCheckingUpdate = true
        updateDownloadError = null
        val result = AppUpdater.check(this, force = force)
        isCheckingUpdate = false
        if (result != null) {
            updateResult = result
            if (result is AppUpdater.CheckResult.UpdateAvailable) {
                showTransientStatus("Có bản cập nhật mới v${result.info.version}!")
                if (!force) {
                    showUpdateSheet = true
                }
            }
        }
    }

    @Composable
    private fun XBrowserRoot() {
        val activeTab = currentTab()
        val scope = rememberCoroutineScope()
        val backdrop = rememberLayerBackdrop()
        var addressBarHidden by androidx.compose.runtime.remember { mutableStateOf(false) }

        LaunchedEffect(activeTab.id) {
            addressBarHidden = false
            var lastY = activeTab.webView?.scrollY ?: 0
            while (isActive) {
                delay(120L)
                val y = activeTab.webView?.scrollY ?: 0
                if (y <= 4) {
                    addressBarHidden = false
                } else if (y - lastY > 10) {
                    addressBarHidden = true
                } else if (lastY - y > 10) {
                    addressBarHidden = false
                }
                lastY = y
            }
        }

        LaunchedEffect(cleanUrlUndo) {
            if (cleanUrlUndo != null) {
                delay(8000L)
                cleanUrlUndo = null
            }
        }

        LaunchedEffect(Unit) {
            if (autoUpdateEnabled) {
                performUpdateCheck(force = false)
            }
        }

        LaunchedEffect(activeTabId, activeTab.url, tabs.size) {
            syncWebViewVisibility()
        }

        LaunchedEffect(statusBanner) {
            if (statusBanner != null) {
                kotlinx.coroutines.delay(2400)
                statusBanner = null
            }
        }

        LaunchedEffect(fullscreenGestureHud) {
            if (fullscreenGestureHud != null) {
                kotlinx.coroutines.delay(1300)
                fullscreenGestureHud = null
            }
        }

        LaunchedEffect(sleepTimerOption) {
            if (sleepTimerOption == SleepTimerOption.OFF) {
                sleepRemainingSec = 0
            } else {
                sleepRemainingSec = sleepTimerOption.minutes * 60
                while (sleepRemainingSec > 0) {
                    delay(1000L)
                    sleepRemainingSec--
                }
                sleepTimerOption = SleepTimerOption.OFF
                triggerBossKey()
                showTransientStatus("🌙 Hẹn giờ ngủ đã kích hoạt — Đã tắt video & bật ngụy trang!")
            }
        }

        BackHandler {
            when {
                pendingLinkRepair != null -> pendingLinkRepair = null
                bossKeyStealthMode -> bossKeyStealthMode = false
                showVoiceSheet -> stopVoiceSearch(closeSheet = true)
                pendingJsDialog != null -> {
                    pendingJsDialog?.jsResult?.cancel()
                    pendingJsDialog?.jsPromptResult?.cancel()
                    pendingJsDialog = null
                }
                pendingWebPermission != null -> {
                    pendingWebPermission?.onDeny?.invoke()
                    pendingWebPermission = null
                }
                pendingExternalIntent != null -> pendingExternalIntent = null
                linkContextMenu != null -> linkContextMenu = null
                activeVaultPreview != null -> activeVaultPreview = null
                customFullscreenView != null -> {
                    if (fullscreenTouchLocked) {
                        fullscreenTouchLocked = false
                        fullscreenContainerRef?.isTouchLocked = false
                    } else {
                        exitFullscreen()
                    }
                }
                showFindBar -> closeFindInPage()
                pendingPhishingAlert != null -> {
                    pendingSslErrorHandler?.cancel()
                    pendingSslErrorHandler = null
                    pendingPhishingAlert = null
                    pendingPhishingUrl = null
                }
                showPasswordVault -> showPasswordVault = false
                showPrivacyDashboard -> showPrivacyDashboard = false
                showQrScannerSheet -> showQrScannerSheet = false
                showDownloadQueueSheet -> showDownloadQueueSheet = false
                showSiteSettingsSheet -> showSiteSettingsSheet = false
                selectedWebText.isNotEmpty() -> {
                    selectedWebText = ""
                    selectedWebTranslation = null
                }
                showSubtitleSheet -> showSubtitleSheet = false
                activeExoStream != null -> activeExoStream = null
                showLibrarySheet -> showLibrarySheet = false
                showVaultSheet -> closeVaultOverlay()
                showSpeedTestSheet -> {
                    stopNetworkSpeedTest()
                    showSpeedTestSheet = false
                }
                showGoogleSyncSheet -> showGoogleSyncSheet = false
                showGeminiSheet -> {
                    val gw = geminiWebView
                    if (gw != null && gw.canGoBack()) {
                        gw.goBack()
                    } else {
                        showGeminiSheet = false
                    }
                }
                showThemeAddonsSheet -> showThemeAddonsSheet = false
                showStreamSheet -> showStreamSheet = false
                showUpdateSheet -> showUpdateSheet = false
                showShieldSheet -> showShieldSheet = false
                showTabSheet -> showTabSheet = false
                !activeTab.isHomePage && (activeTab.webView?.canGoBack() == true) -> {
                    activeTab.webView?.goBack()
                }
                !activeTab.isHomePage -> {
                    activeTab.webView?.stopLoading()
                    activeTab.resetToHome()
                    syncWebViewVisibility()
                }
                tabs.size > 1 -> closeTab(activeTab.id)
                else -> finish()
            }
        }

        // Boss Key Stealth Screen (1-tap cover)
        if (bossKeyStealthMode) {
            BossKeyStealthOverlay(onUnlock = { bossKeyStealthMode = false })
            return
        }

        // Fullscreen Video Mode
        val fsView = customFullscreenView
        if (fsView != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = { ctx ->
                        ZoomableFullscreenFrameLayout(
                            context = ctx,
                            onZoomChanged = { newScale -> fullscreenZoomScale = newScale },
                            onBrightnessSwipe = { delta -> adjustScreenBrightness(delta) },
                            onVolumeSwipe = { delta -> adjustMediaVolume(delta) },
                            onHorizontalSeekSwipe = { deltaSec, commit ->
                                if (commit) {
                                    runVideoJs(activeTab, AdBlockEngine.buildSeekVideoJs(deltaSec))
                                    fullscreenGestureHud = if (deltaSec >= 0) "⏩ +${deltaSec}s" else "⏪ ${deltaSec}s"
                                } else {
                                    fullscreenGestureHud = if (deltaSec >= 0) "⏩ +${deltaSec}s" else "⏪ ${deltaSec}s"
                                }
                            },
                            onHoldSpeed2x = { active ->
                                fullscreenHolding2x = active
                                val targetRate = if (active) 2.0f else activeTab.playbackSpeed
                                runVideoJs(activeTab, AdBlockEngine.buildSetSpeedJs(targetRate))
                            }
                        ).apply {
                            isTouchLocked = fullscreenTouchLocked
                            setMirrored(activeTab.isMirrored)
                            fullscreenContainerRef = this
                            (fsView.parent as? ViewGroup)?.removeView(fsView)
                            setTarget(fsView)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Gesture / Hold-2x HUD pill at top-center
                val hudText = when {
                    fullscreenHolding2x -> "⏩ Đang giữ 2.0x"
                    fullscreenGestureHud != null -> fullscreenGestureHud
                    else -> null
                }
                if (hudText != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 18.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xDD0C0F18))
                            .border(1.dp, CinemaColors.Cyan.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = hudText,
                            color = if (fullscreenHolding2x) CinemaColors.Crimson else CinemaColors.Cyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Zoom indicator pill in top-left when pinched > 1.05x
                if (fullscreenZoomScale > 1.05f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 16.dp, start = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xCC0C0F18))
                            .border(1.dp, CinemaColors.Emerald.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .clickable { fullscreenContainerRef?.setZoom(1.0f) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "🔍 ${formatZoom(fullscreenZoomScale)}x • Đặt lại",
                            color = CinemaColors.Emerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Compact corner toggle button for Video Turbo HUD in fullscreen
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 16.dp, end = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (fullscreenTouchLocked) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xCC0C0F18))
                                    .border(1.dp, CinemaColors.Crimson.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                                    .clickable {
                                        fullscreenTouchLocked = false
                                        fullscreenContainerRef?.isTouchLocked = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "🔒 Mở khóa chạm",
                                    color = CinemaColors.Crimson,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else if (showFullscreenHud) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xCC0C0F18))
                                    .border(1.dp, CinemaColors.Border, RoundedCornerShape(20.dp))
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HudChip("-10s") { runVideoJs(activeTab, AdBlockEngine.buildSeekVideoJs(-10)) }
                                HudChip("+10s") { runVideoJs(activeTab, AdBlockEngine.buildSeekVideoJs(10)) }
                                HudChip("+30s") { runVideoJs(activeTab, AdBlockEngine.buildSeekVideoJs(30)) }
                                HudChip("${formatSpeed(activeTab.playbackSpeed)}x", CinemaColors.Cyan) {
                                    cycleVideoSpeed(activeTab)
                                }
                                HudChip(activeTab.sharpMode.shortBadge, CinemaColors.Flame) {
                                    cycleSharpMode(activeTab)
                                }
                                HudChip("📶 ${activeTab.qualityMode.label}", CinemaColors.Cyan) {
                                    cycleQualityMode(activeTab)
                                }
                                HudChip(
                                    label = if (fullscreenZoomScale > 1.05f) "🔍 ${formatZoom(fullscreenZoomScale)}x" else "🔍 2x",
                                    color = CinemaColors.Emerald
                                ) {
                                    toggleFullscreenZoom()
                                }
                                HudChip(activeTab.fitMode.label) {
                                    cycleFitMode(activeTab)
                                }
                                HudChip("🪞") {
                                    toggleMirror(activeTab)
                                }
                                HudChip(
                                    label = if (activeTab.loopEndSec > 0) "🔁 B" else if (activeTab.loopStartSec >= 0) "🔁 A" else "🔁 A-B",
                                    color = if (activeTab.loopStartSec >= 0) CinemaColors.Emerald else CinemaColors.TextPrimary
                                ) {
                                    cycleAbLoop(activeTab)
                                }
                                HudChip("🔊 ${activeTab.audioBoostPercent}%", CinemaColors.Flame) {
                                    cycleAudioBoost(activeTab)
                                }
                                HudChip("📸", CinemaColors.Cyan) {
                                    runVideoJs(activeTab, AdBlockEngine.buildCaptureVideoFrameJs())
                                }
                                HudChip("🔒 Khóa", CinemaColors.TextSecondary) {
                                    fullscreenTouchLocked = true
                                    fullscreenContainerRef?.isTouchLocked = true
                                    showFullscreenHud = false
                                }
                                HudChip("🕵️", CinemaColors.Flame) {
                                    triggerBossKey()
                                }
                                HudChip("Thoát ⛶", CinemaColors.Crimson) { exitFullscreen() }
                            }
                        }

                        if (!fullscreenTouchLocked) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x9910131C))
                                    .border(1.dp, CinemaColors.Cyan.copy(alpha = 0.5f), CircleShape)
                                    .clickable { showFullscreenHud = !showFullscreenHud },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (showFullscreenHud) "✕" else "⚡",
                                    color = CinemaColors.Cyan,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            return
        }

        // PiP Mode: render only the WebView content without UI chrome
        if (isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                WebViewContainer(modifier = Modifier.fillMaxSize())
            }
            return
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CinemaColors.BgAmoled)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
            ) {
                LiquidGlassAuroraBackground()
                Column(modifier = Modifier.fillMaxSize()) {
                if (!bottomAddressBarEnabled && !activeTab.isHomePage) {
                    AnimatedVisibility(
                        visible = !addressBarHidden || activeTab.loadError != null,
                        enter = slideInVertically { -it } + fadeIn(),
                        exit = slideOutVertically { -it } + fadeOut()
                    ) {
                        TopTurboBar(activeTab = activeTab)
                    }
                    PageLoadProgressBar(
                        progress = activeTab.progress,
                        visible = activeTab.isLoading && !activeTab.isHomePage
                    )
                }

                if (showFindBar && !activeTab.isHomePage) {
                    FindInPageBar()
                }

                var pullAccum by androidx.compose.runtime.remember { mutableFloatStateOf(0f) }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    // Always keep WebView host mounted so tab switches never reload video
                    WebViewContainer(modifier = Modifier.fillMaxSize())

                    // Subtle Pull-to-Refresh top edge strip (when scrolled to top)
                    if (!activeTab.isHomePage) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .height(22.dp)
                                .pointerInput(activeTab.id) {
                                    detectVerticalDragGestures(
                                        onDragStart = { pullAccum = 0f },
                                        onVerticalDrag = { _, dragY ->
                                            if (dragY > 0f && (activeTab.webView?.scrollY ?: 0) == 0) {
                                                pullAccum = (pullAccum + dragY).coerceAtMost(140f)
                                            }
                                        },
                                        onDragEnd = {
                                            if (pullAccum >= 80f) {
                                                triggerHaptic()
                                                activeTab.webView?.reload()
                                                showTransientStatus("↻ Đang tải lại trang...")
                                            }
                                            pullAccum = 0f
                                        },
                                        onDragCancel = { pullAccum = 0f }
                                    )
                                }
                        )
                        if (pullAccum > 24f) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(CinemaColors.glassCardBrush(elevated = true))
                                    .border(1.dp, CinemaColors.Cyan, RoundedCornerShape(99.dp))
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = if (pullAccum >= 80f) "↻ Thả tay để tải lại" else "↓ Kéo để tải lại",
                                    color = CinemaColors.Cyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (activeTab.isHomePage) {
                        IncognitoHomeDashboard(
                            onNavigate = { input -> loadInputInTab(activeTab, input) }
                        )
                    } else if (activeTab.loadError != null && !activeTab.isHomePage) {
                        BrowserErrorPane(
                            error = activeTab.loadError!!,
                            onRetry = {
                                loadInputInTab(
                                    tab = activeTab,
                                    rawInput = activeTab.url.ifBlank { activeTab.loadError?.url.orEmpty() },
                                    allowAutoRepair = false
                                )
                            },
                            onGoHome = {
                                activeTab.resetToHome()
                                syncWebViewVisibility()
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (activeTab.isIncognito && incognitoLocked) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xF5070912)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Text("🕵️🔒", fontSize = 44.sp)
                                Text(
                                    text = "Tab Ẩn Danh Đang Được Khóa",
                                    color = CinemaColors.Violet,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Xác thực sinh trắc học để tiếp tục xem phiên ẩn danh",
                                    color = CinemaColors.TextSecondary,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(CinemaColors.Violet.copy(alpha = 0.22f))
                                        .border(1.dp, CinemaColors.Violet, RoundedCornerShape(14.dp))
                                        .clickable { triggerBiometricUnlockForIncognito() }
                                        .padding(horizontal = 20.dp, vertical = 11.dp)
                                ) {
                                    Text(
                                        text = "👆 Mở Khóa Bằng Vân Tay",
                                        color = CinemaColors.Violet,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    val undoClean = cleanUrlUndo
                    if (undoClean != null && !activeTab.isHomePage) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(CinemaColors.Surface)
                                .border(1.dp, CinemaColors.glassBorderBrush(CinemaColors.Cyan), RoundedCornerShape(18.dp))
                                .padding(start = 14.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Đã xóa ${undoClean.removedCount} tham số theo dõi",
                                color = CinemaColors.TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CinemaColors.Cyan.copy(alpha = 0.16f))
                                    .clickable {
                                        val target = tabs.firstOrNull { it.id == undoClean.tabId } ?: activeTab
                                        cleanUrlUndo = null
                                        loadInputInTab(
                                            tab = target,
                                            rawInput = undoClean.originalUrl,
                                            allowAutoRepair = false,
                                            bypassCleanUrl = true
                                        )
                                        showTransientStatus("Đã hoàn tác Clean URL")
                                    }
                                    .padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Undo,
                                    contentDescription = null,
                                    tint = CinemaColors.Cyan,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Hoàn tác",
                                    color = CinemaColors.Cyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Transient floating toast banner
                    this@Column.AnimatedVisibility(
                        visible = statusBanner != null,
                        enter = fadeIn() + slideInVertically { -it },
                        exit = fadeOut() + slideOutVertically { -it },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp, start = 16.dp, end = 16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(CinemaColors.SurfaceHigh.copy(alpha = 0.96f))
                                .border(1.dp, CinemaColors.Emerald.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = statusBanner.orEmpty(),
                                color = CinemaColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = selectedWebText.isNotBlank() && !activeTab.isHomePage
                ) {
                    val repairedSelection = androidx.compose.runtime.remember(selectedWebText, smartLinkRepairEnabled) {
                        if (smartLinkRepairEnabled) SmartLinkRepairEngine.tryRepair(selectedWebText) else null
                    }
                    SmartSelectionAiBar(
                        selectedText = selectedWebText,
                        repairedLink = repairedSelection,
                        translatedResult = selectedWebTranslation,
                        isTranslating = isTranslatingSelection,
                        onOpenRepairedLink = { cleanUrl ->
                            selectedWebText = ""
                            selectedWebTranslation = null
                            createNewTab(incognito = activeTab.isIncognito, initialUrl = cleanUrl)
                            showTransientStatus("🔗 Đã mở link đã sửa: ${cleanUrl.take(48)}")
                        },
                        onAskGemini = { text ->
                            selectedWebText = ""
                            selectedWebTranslation = null
                            openGeminiAssistant("Hãy giải thích chi tiết bằng Tiếng Việt đoạn văn bản sau:\n\"$text\"")
                        },
                        onTranslate = { text ->
                            isTranslatingSelection = true
                            selectedWebTranslation = null
                            lifecycleScope.launch {
                                val vi = InlineTranslateClient.translateToVietnamese(text)
                                isTranslatingSelection = false
                                selectedWebTranslation = vi.ifBlank { "Không thể dịch lúc này, vui lòng thử lại." }
                            }
                        },
                        onReadAloud = { text ->
                            readAloudEngine?.startReading("Đoạn văn bản đã chọn", text)
                        },
                        onSearchGoogle = { text ->
                            selectedWebText = ""
                            selectedWebTranslation = null
                            createNewTab(incognito = activeTab.isIncognito, initialUrl = text)
                        },
                        onCopy = { text ->
                            copyTextToClipboard(text)
                            selectedWebText = ""
                            selectedWebTranslation = null
                        },
                        onDismiss = {
                            selectedWebText = ""
                            selectedWebTranslation = null
                        }
                    )
                }

                AnimatedVisibility(
                    visible = readAloudState.active
                ) {
                    ReadAloudMiniBar(
                        state = readAloudState,
                        onTogglePlay = { readAloudEngine?.togglePlayPause() },
                        onPrev = { readAloudEngine?.skipDelta(-1) },
                        onNext = { readAloudEngine?.skipDelta(1) },
                        onCycleSpeed = { readAloudEngine?.cycleSpeed() },
                        onStop = { readAloudEngine?.stop() }
                    )
                }

                AnimatedVisibility(
                    visible = !activeTab.isHomePage && (activeTab.hasVideo || forceShowVideoDock)
                ) {
                    VideoTurboDock(tab = activeTab)
                }

                AnimatedVisibility(
                    visible = pinnedDownloadBarEnabled
                ) {
                    AttachedDownloadBar(activeTab = activeTab)
                }

                if (bottomAddressBarEnabled && !activeTab.isHomePage) {
                    PageLoadProgressBar(
                        progress = activeTab.progress,
                        visible = activeTab.isLoading && !activeTab.isHomePage
                    )
                    AnimatedVisibility(
                        visible = !addressBarHidden || activeTab.loadError != null,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut()
                    ) {
                        TopTurboBar(activeTab = activeTab)
                    }
                }

                Spacer(modifier = Modifier.height(82.dp))
                }
            }

            val anySheetOpen = showShieldSheet || showTabSheet || showUpdateSheet || showStreamSheet ||
                showVaultSheet || showThemeAddonsSheet || showSpeedTestSheet || showGoogleSyncSheet ||
                showGeminiSheet || showLibrarySheet || showSubtitleSheet || showSiteSettingsSheet ||
                showDownloadQueueSheet || showQrScannerSheet || showPasswordVault || showPrivacyDashboard ||
                showOnboarding || pendingLinkRepair != null || activeVaultPreview != null
            if (!anySheetOpen) {
                BottomNavBar(
                    activeTab = activeTab,
                    backdrop = backdrop,
                    menuActive = showShieldSheet,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }

            // Shield & Privacy Settings Bottom Overlay
            AnimatedVisibility(
                visible = showShieldSheet,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ShieldSettingsOverlay(
                    onDismiss = { showShieldSheet = false }
                )
            }

            // Tab Switcher Bottom Overlay
            AnimatedVisibility(
                visible = showTabSheet,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                TabSwitcherOverlay(
                    onDismiss = { showTabSheet = false }
                )
            }

            // Update Checker Bottom Overlay
            AnimatedVisibility(
                visible = showUpdateSheet,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                UpdateCheckerOverlay(
                    onDismiss = { showUpdateSheet = false },
                    onCheckNow = {
                        scope.launch { performUpdateCheck(force = true) }
                    },
                    onDownloadAndInstall = { info ->
                        if (isDownloadingUpdate) return@UpdateCheckerOverlay
                        scope.launch {
                            isDownloadingUpdate = true
                            updateDownloadError = null
                            downloadBytesGot = 0L
                            downloadBytesTotal = info.apkSize
                            runCatching {
                                AppUpdater.downloadApk(this@MainActivity, info.apkUrl) { got, total ->
                                    downloadBytesGot = got
                                    downloadBytesTotal = total
                                }
                            }.onSuccess { apkFile ->
                                isDownloadingUpdate = false
                                downloadedApkFile = apkFile
                                AppUpdater.installApk(this@MainActivity, apkFile)
                            }.onFailure { err ->
                                isDownloadingUpdate = false
                                updateDownloadError = err.message ?: "Lỗi tải file APK"
                            }
                        }
                    },
                    onOpenUrl = { url ->
                        showUpdateSheet = false
                        loadInputInTab(activeTab, url)
                    }
                )
            }

            // Stream Sniffer & Iframe Cinema Bottom Overlay
            AnimatedVisibility(
                visible = showStreamSheet,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                StreamSnifferOverlay(
                    tab = activeTab,
                    onDismiss = { showStreamSheet = false },
                    onPopoutIframe = { extractAndPopoutIframe(activeTab) },
                    onLaunchCinema = { streamUrl ->
                        showStreamSheet = false
                        runVideoJs(activeTab, AdBlockEngine.buildLaunchCinemaPlayerJs(streamUrl))
                        showTransientStatus("🎬 Đã mở luồng video trên Trình phát Cinema!")
                    },
                    onLaunchExoPlayer = { streamUrl ->
                        showStreamSheet = false
                        launchNativeExoPlayer(activeTab, streamUrl)
                    },
                    onCopyStream = { streamUrl -> copyTextToClipboard(streamUrl) },
                    onDownloadStream = { streamUrl -> startHyperDownload(activeTab, streamUrl, toVault = false) },
                    onDownloadToVault = { streamUrl -> startHyperDownload(activeTab, streamUrl, toVault = true) },
                    onSelectQualityMode = { mode ->
                        applyExplicitQualityMode(activeTab, mode)
                        showStreamSheet = false
                    },
                    onOpenDirect = { streamUrl ->
                        showStreamSheet = false
                        loadInputInTab(activeTab, streamUrl)
                    }
                )
            }

            // Private Vault Bottom Overlay
            AnimatedVisibility(
                visible = showVaultSheet,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                PrivateVaultOverlay(
                    onDismiss = { closeVaultOverlay() },
                    onPreviewItem = { item -> activeVaultPreview = item }
                )
            }

            // Engine+ v7.0 Native Media3 ExoPlayer Hardware Video Overlay (with Chinese-Vietnamese Bilingual Subtitles)
            val exoReq = activeExoStream
            if (exoReq != null) {
                NativeExoPlayerOverlay(
                    request = exoReq,
                    backgroundPlayEnabled = backgroundPlayGlobal,
                    bilingualSubEnabled = bilingualSubtitlesEnabled,
                    subtitleMode = subtitleDisplayMode,
                    subtitleFontPx = subtitleFontSizePx,
                    subtitleOffsetMs = subtitleOffsetMs,
                    externalSubtitleCues = externalSubtitleCues,
                    onOpenSubtitleSettings = { showSubtitleSheet = true },
                    onRequestPip = { enterVideoPip() },
                    onDownloadStream = { url, toVault ->
                        startHyperDownload(activeTab, url, toVault = toVault)
                    },
                    onClose = { activeExoStream = null }
                )
            }

            // v7.1 Chinese-Vietnamese Bilingual Subtitle Settings & External Track Sheet
            AnimatedVisibility(
                visible = showSubtitleSheet,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ChineseViSubtitleSheet(
                    enabled = bilingualSubtitlesEnabled,
                    mode = subtitleDisplayMode,
                    fontSizePx = subtitleFontSizePx,
                    offsetMs = subtitleOffsetMs,
                    externalTrackName = externalSubtitleName,
                    externalCueCount = externalSubtitleCues.size,
                    detectedTracks = activeTab.detectedSubtitles.toList(),
                    onToggleEnabled = { enabled ->
                        bilingualSubtitlesEnabled = enabled
                        saveCommercialUiPrefs()
                        applySubtitleConfigToTab(activeTab, pushExternalCues = externalSubtitleCues.isNotEmpty())
                    },
                    onSelectMode = { mode ->
                        subtitleDisplayMode = mode
                        if (!bilingualSubtitlesEnabled) bilingualSubtitlesEnabled = true
                        saveCommercialUiPrefs()
                        applySubtitleConfigToTab(activeTab, pushExternalCues = false)
                    },
                    onFontSizeChange = { px ->
                        subtitleFontSizePx = px
                        saveCommercialUiPrefs()
                        applySubtitleConfigToTab(activeTab, pushExternalCues = false)
                    },
                    onOffsetChange = { off ->
                        subtitleOffsetMs = off
                        saveCommercialUiPrefs()
                        applySubtitleConfigToTab(activeTab, pushExternalCues = false)
                    },
                    onPickLocalSubtitleFile = {
                        subtitleFilePickerLauncher.launch(arrayOf("*/*"))
                    },
                    onLoadDetectedTrack = { track ->
                        loadDetectedSubtitleTrack(activeTab, track)
                    },
                    onClearExternalTrack = {
                        externalSubtitleCues = emptyList()
                        externalSubtitleName = ""
                        applySubtitleConfigToTab(activeTab, pushExternalCues = true)
                        showTransientStatus("Đã xóa tệp phụ đề ngoài")
                    },
                    onDismiss = { showSubtitleSheet = false }
                )
            }

            // Offline Private Vault Viewer (PDF, Images, Videos, Audio, Text/HTML, ZIP & Any File)
            val previewItem = activeVaultPreview
            if (previewItem != null) {
                VaultFileViewerOverlay(
                    item = previewItem,
                    onExport = { target ->
                        val ok = PrivateVaultManager.exportToDownloads(this@MainActivity, target)
                        showTransientStatus(
                            if (ok) "📤 Đã xuất ${target.name} ra Thư viện / Download/XBrowserTurbo"
                            else "⚠️ Không thể xuất tệp"
                        )
                    },
                    onOpenExternal = { target ->
                        val ok = PrivateVaultManager.openItemExternally(this@MainActivity, target)
                        if (!ok) showTransientStatus("⚠️ Không tìm thấy ứng dụng hỗ trợ mở tệp này")
                    },
                    onCopyText = { text ->
                        copyTextToClipboard(text)
                    },
                    onQrDecoded = { qrText ->
                        if (qrText.isNotBlank()) {
                            activeVaultPreview = null
                            qrScannedValue = qrText
                            showQrScannerSheet = true
                            showTransientStatus("✅ Đã quét mã QR từ ảnh trong Kho Ẩn!")
                        } else {
                            showTransientStatus("⚠️ Không tìm thấy mã QR trong ảnh này")
                        }
                    },
                    onClose = { activeVaultPreview = null }
                )
            }

            // #9 In-App Draggable Mini Floating Video Player
            val miniUrl = miniPlayerStreamUrl
            if (!miniUrl.isNullOrBlank()) {
                InAppMiniVideoOverlay(
                    title = miniPlayerTitle,
                    streamUrl = miniUrl,
                    onExpand = {
                        val srcId = miniPlayerSourceTabId
                        miniPlayerStreamUrl = null
                        if (srcId.isNotBlank()) selectTabById(srcId)
                    },
                    onClose = { miniPlayerStreamUrl = null }
                )
            }

            // #3 Per-Site Permissions & Shield Overlay
            AnimatedVisibility(
                visible = showSiteSettingsSheet && !activeTab.isHomePage,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val host = SiteSettingsManager.normalizeHost(activeTab.url)
                val curRule = SiteSettingsManager.getRuleForUrl(this@MainActivity, activeTab.url)
                    ?: SiteSettingsRule(host = host)
                PerSiteControlsOverlay(
                    host = host,
                    initialRule = curRule,
                    globalAdBlock = adBlockEnabled,
                    globalDesktop = desktopModeGlobal || activeTab.isDesktopSite,
                    globalTextZoom = webTextZoom,
                    onSave = { updated ->
                        SiteSettingsManager.saveRule(this@MainActivity, updated)
                        showSiteSettingsSheet = false
                        applySiteRuleToWebView(activeTab, activeTab.url)
                        activeTab.webView?.settings?.userAgentString = resolveUserAgentForTab(activeTab, activeTab.url)
                        activeTab.webView?.reload()
                        showTransientStatus("✅ Đã lưu cài đặt riêng cho $host")
                    },
                    onReset = {
                        SiteSettingsManager.resetRule(this@MainActivity, host)
                        showSiteSettingsSheet = false
                        applySiteRuleToWebView(activeTab, activeTab.url)
                        activeTab.webView?.settings?.userAgentString = resolveUserAgentForTab(activeTab, activeTab.url)
                        activeTab.webView?.reload()
                        showTransientStatus("↺ Đã khôi phục mặc định cho $host")
                    },
                    onDismiss = { showSiteSettingsSheet = false }
                )
            }

            // #8 Resumable Background Download Queue Overlay
            AnimatedVisibility(
                visible = showDownloadQueueSheet,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                DownloadQueueOverlay(
                    tasks = DownloadQueueManager.tasks,
                    onPause = { id -> DownloadQueueManager.pauseTask(this@MainActivity, id) },
                    onResume = { id -> DownloadQueueManager.resumeTask(this@MainActivity, id) },
                    onCancel = { id -> DownloadQueueManager.cancelAndRemove(this@MainActivity, id) },
                    onDismiss = { showDownloadQueueSheet = false }
                )
            }

            // #2 #5 #6 Commercial Privacy, Dynamic Filter & Cache Dashboard Overlay
            AnimatedVisibility(
                visible = showPrivacyDashboard,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                PrivacyDashboardOverlay(
                    stats = privacyStats,
                    storage = storageSnapshot,
                    dynamicDomainCount = dynamicFilterCount,
                    dynamicLastUpdateMs = DynamicAdFilterManager.lastUpdatedMs(this@MainActivity),
                    dynamicFilterError = dynamicFilterError,
                    isUpdatingFilters = isUpdatingDynamicFilters,
                    lastCrashLog = CrashGuardManager.readLastCrashSummary(this@MainActivity),
                    onUpdateDynamicFilters = { refreshDynamicAdFilters() },
                    onClearWebCache = {
                        triggerHaptic()
                        val freed = StorageManagerHelper.clearCacheKeepLoginAndVault(this@MainActivity)
                        storageSnapshot = StorageManagerHelper.inspect(this@MainActivity)
                        showTransientStatus("🧹 Đã dọn ${formatByteSize(freed)} Cache (giữ nguyên đăng nhập & Kho Ẩn)")
                    },
                    onResetStats = {
                        PrivacyStatsManager.reset(this@MainActivity)
                        privacyStats = PrivacyStatsManager.load(this@MainActivity)
                        showTransientStatus("↺ Đã đặt lại số liệu thống kê")
                    },
                    onClearCrashLog = {
                        CrashGuardManager.clearCrashLog(this@MainActivity)
                        showPrivacyDashboard = false
                        showPrivacyDashboard = true
                    },
                    onDismiss = { showPrivacyDashboard = false }
                )
            }

            // #9 AES-256 Encrypted Password Vault & Autofill Overlay
            AnimatedVisibility(
                visible = showPasswordVault,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                PasswordVaultOverlay(
                    currentHost = if (activeTab.isHomePage) "" else SiteSettingsManager.normalizeHost(activeTab.url),
                    credentials = savedCredentials,
                    unlocked = passwordVaultUnlocked,
                    onRequestUnlock = { unlockPasswordVaultWithBiometrics() },
                    onAddCredential = { host, user, pass ->
                        PasswordVaultManager.upsertCredential(this@MainActivity, host, user, pass)
                        savedCredentials.clear()
                        savedCredentials.addAll(PasswordVaultManager.listCredentials(this@MainActivity))
                        triggerHaptic()
                        showTransientStatus("💾 Đã lưu mật khẩu mã hóa AES-256 cho $host")
                    },
                    onAutofill = { cred ->
                        showPasswordVault = false
                        if (!activeTab.isHomePage) {
                            activeTab.webView?.evaluateJavascript(
                                PasswordVaultManager.buildAutofillJs(cred.username, cred.password),
                                null
                            )
                            triggerHaptic()
                            showTransientStatus("⚡ Đã tự động điền tài khoản ${cred.username}")
                        } else {
                            copyTextToClipboard(cred.password)
                        }
                    },
                    onCopyPassword = { pass ->
                        copyTextToClipboard(pass)
                    },
                    onDelete = { id ->
                        PasswordVaultManager.deleteCredential(this@MainActivity, id)
                        savedCredentials.clear()
                        savedCredentials.addAll(PasswordVaultManager.listCredentials(this@MainActivity))
                    },
                    onDismiss = { showPasswordVault = false }
                )
            }

            // #7 Anti-Phishing & SSL Warning Overlay
            val phishingAlert = pendingPhishingAlert
            if (phishingAlert != null) {
                PhishingWarningOverlay(
                    alert = phishingAlert,
                    onGoBackSafe = {
                        pendingSslErrorHandler?.cancel()
                        pendingSslErrorHandler = null
                        pendingPhishingAlert = null
                        pendingPhishingUrl = null
                        showTransientStatus("🛡 Đã chặn truy cập trang nguy hiểm")
                    },
                    onProceedAnyway = {
                        AntiPhishingEngine.allowHostForSession(phishingAlert.host)
                        val sslH = pendingSslErrorHandler
                        val targetU = pendingPhishingUrl
                        pendingSslErrorHandler = null
                        pendingPhishingAlert = null
                        pendingPhishingUrl = null
                        if (sslH != null) {
                            sslH.proceed()
                        } else if (!targetU.isNullOrBlank()) {
                            loadInputInTab(activeTab, targetU)
                        }
                    }
                )
            }

            // #3 First-Run Commercial 3-Step Onboarding Wizard
            AnimatedVisibility(
                visible = showOnboarding,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                CommercialOnboardingOverlay(
                    currentPreset = appThemePreset,
                    youtubeAdBlock = youtubeAdBlockEnabled,
                    smartLinkRepair = smartLinkRepairEnabled,
                    cleanUrlEnabled = cleanUrlEnabled,
                    isDefaultBrowser = isDefaultBrowserState,
                    onSelectTheme = { preset -> applyThemePreset(preset) },
                    onToggleYoutubeAdBlock = {
                        youtubeAdBlockEnabled = it
                        saveCommercialUiPrefs()
                    },
                    onToggleSmartLinkRepair = {
                        smartLinkRepairEnabled = it
                        saveCommercialUiPrefs()
                    },
                    onToggleCleanUrl = {
                        cleanUrlEnabled = it
                        saveCommercialUiPrefs()
                    },
                    onRequestDefaultBrowser = { requestDefaultBrowserRole() },
                    onFinish = {
                        showOnboarding = false
                        getSharedPreferences("xb_ui_prefs", Context.MODE_PRIVATE)
                            .edit()
                            .putBoolean("onboarding_done_v6", true)
                            .apply()
                        triggerHaptic()
                    }
                )
            }

            // #12 Integrated Live Camera & Image QR Scanner Overlay
            AnimatedVisibility(
                visible = showQrScannerSheet,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                QrScannerOverlay(
                    scannedValue = qrScannedValue,
                    onResultDetected = { value ->
                        if (qrScannedValue != value) {
                            qrScannedValue = value
                        }
                    },
                    onPickImageQr = {
                        qrImagePickerLauncher.launch(arrayOf("image/*"))
                    },
                    onOpenUrl = { url ->
                        showQrScannerSheet = false
                        qrScannedValue = null
                        loadInputInTab(activeTab, url)
                    },
                    onCopyText = { text ->
                        copyTextToClipboard(text)
                    },
                    onAskGemini = { text ->
                        showQrScannerSheet = false
                        qrScannedValue = null
                        openGeminiAssistant("Hãy giải thích hoặc xử lý nội dung mã QR sau:\n$text")
                    },
                    onRequestCameraPermission = {
                        pendingRuntimePermCallback = { _ ->
                            showQrScannerSheet = false
                            showQrScannerSheet = true
                        }
                        runtimePermissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                    },
                    onDismiss = {
                        showQrScannerSheet = false
                        qrScannedValue = null
                    }
                )
            }

            // AI Gemini Assistant Overlay (auto-unlocked when signed into Google)
            AnimatedVisibility(
                visible = showGeminiSheet,
                enter = fadeIn() + slideInVertically { it / 4 },
                exit = fadeOut() + slideOutVertically { it / 4 }
            ) {
                GeminiAiOverlay(
                    activeTab = activeTab,
                    onSummarizePage = { sendActivePageToGemini("summarize") },
                    onTranslatePage = { sendActivePageToGemini("translate") },
                    onVoiceAsk = {
                        voiceTargetGemini = true
                        startVoiceSearch()
                    },
                    onOpenInFullTab = {
                        showGeminiSheet = false
                        val url = geminiWebView?.url?.takeIf { it.startsWith("http") }
                            ?: GoogleAccountSyncManager.GOOGLE_GEMINI_URL
                        loadInputInTab(activeTab, url)
                    },
                    onReload = {
                        geminiWebView?.reload()
                    },
                    onDismiss = { showGeminiSheet = false }
                )
            }

            // Google Account & Cloud Sync Overlay
            AnimatedVisibility(
                visible = showGoogleSyncSheet,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                GoogleAccountSyncOverlay(
                    profile = googleSyncProfile,
                    isSyncing = isGoogleSyncing,
                    onSignIn = { openGoogleSignInFlow() },
                    onSignOut = { signOutGoogleSession() },
                    onSyncNow = { triggerGoogleSyncNow() },
                    onChooseDriveTarget = {
                        googleSyncCreateDocLauncher.launch(
                            GoogleAccountSyncManager.defaultSyncFileName(googleSyncProfile)
                        )
                    },
                    onRestoreOrImport = {
                        googleSyncOpenDocLauncher.launch(arrayOf("application/json", "text/html", "*/*"))
                    },
                    onUpdateProfile = { next -> updateGoogleSyncProfile(next) },
                    onOpenGoogleService = { targetUrl ->
                        showGoogleSyncSheet = false
                        loadInputInTab(activeTab, targetUrl)
                    },
                    onDismiss = { showGoogleSyncSheet = false }
                )
            }

            // Network Speed Test Overlay
            AnimatedVisibility(
                visible = showSpeedTestSheet,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                SpeedTestOverlay(
                    snapshot = speedTestSnapshot,
                    onStart = { startNetworkSpeedTest() },
                    onStop = { stopNetworkSpeedTest() },
                    onDismiss = {
                        stopNetworkSpeedTest()
                        showSpeedTestSheet = false
                    }
                )
            }

            // Theme Picker & Chrome Add-ons Sheet
            AnimatedVisibility(
                visible = showThemeAddonsSheet,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ThemeAndAddonsOverlay(
                    onDismiss = { showThemeAddonsSheet = false },
                    onOpenChromeStore = {
                        showThemeAddonsSheet = false
                        loadInputInTab(activeTab, "https://chromewebstore.google.com")
                    },
                    onToggleReaderMode = {
                        showThemeAddonsSheet = false
                        if (!activeTab.isHomePage) {
                            runVideoJs(activeTab, AdBlockEngine.buildReaderModeJs())
                        } else {
                            showTransientStatus("Hãy mở một trang web/bài viết trước khi bật Đọc sạch")
                        }
                    }
                )
            }

            // Unified Bookmarks / History / Downloads Library Overlay
            AnimatedVisibility(
                visible = showLibrarySheet,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                LibraryOverlay(
                    onDismiss = { showLibrarySheet = false },
                    onOpenUrl = { url ->
                        showLibrarySheet = false
                        loadInputInTab(activeTab, url)
                    },
                    onOpenInNewTab = { url ->
                        showLibrarySheet = false
                        createNewTab(initialUrl = url, incognito = false)
                    }
                )
            }

            // Long-press Link / Image Context Menu Sheet
            val ctxInfo = linkContextMenu
            if (ctxInfo != null) {
                LinkContextMenuOverlay(
                    info = ctxInfo,
                    onDismiss = { linkContextMenu = null }
                )
            }

            val repairDlg = pendingLinkRepair
            if (repairDlg != null) {
                LinkRepairConfirmDialog(
                    original = repairDlg.original,
                    repairedUrl = repairDlg.repairedUrl,
                    reason = repairDlg.reason,
                    onDismiss = { pendingLinkRepair = null },
                    onOpen = {
                        pendingLinkRepair = null
                        loadInputInTab(currentTab(), repairDlg.repairedUrl, allowAutoRepair = false)
                    }
                )
            }

            // JS alert / confirm / prompt Modal
            val jsDlg = pendingJsDialog
            if (jsDlg != null) {
                JsDialogModal(
                    dialog = jsDlg,
                    onClose = { pendingJsDialog = null }
                )
            }

            // WebRTC Camera/Mic & GPS Permission Modal
            val permReq = pendingWebPermission
            if (permReq != null) {
                WebPermissionModal(
                    req = permReq,
                    onClose = { pendingWebPermission = null }
                )
            }

            // External App Intent Confirmation Modal
            val extReq = pendingExternalIntent
            if (extReq != null) {
                ExternalAppModal(
                    req = extReq,
                    onClose = { pendingExternalIntent = null }
                )
            }

            // Live Inline Voice Search Overlay
            AnimatedVisibility(
                visible = showVoiceSheet,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                VoiceSearchOverlay(
                    onDismiss = { stopVoiceSearch(closeSheet = true) }
                )
            }
        }
    }

    @Composable
    private fun WebViewContainer(modifier: Modifier = Modifier) {
        AndroidView(
            factory = { ctx ->
                FrameLayout(ctx).apply {
                    webViewHostContainer = this
                    tabs.forEach { tab ->
                        tab.webView?.let { wv ->
                            if (wv.parent !== this) {
                                (wv.parent as? ViewGroup)?.removeView(wv)
                                addView(wv)
                            }
                        }
                    }
                }
            },
            update = { _ ->
                syncWebViewVisibility()
            },
            modifier = modifier
        )
    }

    @Composable
    private fun PageLoadProgressBar(progress: Int, visible: Boolean) {
        val animatedProgress by animateFloatAsState(
            targetValue = (progress.coerceIn(8, 100)) / 100f,
            animationSpec = tween(durationMillis = 260),
            label = "pageLoadProgress"
        )
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color.White.copy(alpha = 0.08f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceIn(0.04f, 1f))
                        .height(3.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    CinemaColors.glassTintColor,
                                    CinemaColors.Cyan,
                                    CinemaColors.Violet
                                )
                            )
                        )
                )
            }
        }
    }

    @Composable
    private fun LinkRepairConfirmDialog(
        original: String,
        repairedUrl: String,
        reason: String,
        onOpen: () -> Unit,
        onDismiss: () -> Unit
    ) {
        val shape = RoundedCornerShape(26.dp)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF2040812))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clip(shape)
                    .background(CinemaColors.Surface)
                    .border(1.dp, CinemaColors.glassBorderBrush(CinemaColors.Cyan), shape)
                    .clickable(enabled = false) {}
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CinemaColors.Cyan.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = CinemaColors.Cyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "Liên kết đã được sửa",
                        color = CinemaColors.TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Kiểm tra kỹ liên kết đã giải mã trước khi mở. Liên kết lách luật (hxxp, [.]) có thể được tạo cố ý để gây hại.",
                    color = CinemaColors.TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                Text(
                    text = "Nội dung ban đầu",
                    color = CinemaColors.TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CinemaColors.BgAmoled)
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = original,
                        color = CinemaColors.TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "Liên kết sau khi sửa",
                    color = CinemaColors.TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CinemaColors.BgAmoled)
                        .border(1.dp, CinemaColors.Cyan.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = repairedUrl,
                        color = CinemaColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "Lý do: $reason",
                    color = CinemaColors.TextMuted,
                    fontSize = 11.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(15.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(15.dp))
                            .clickable { onDismiss() }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Hủy", color = CinemaColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(15.dp))
                            .background(Brush.horizontalGradient(listOf(CinemaColors.glassTintColor, CinemaColors.Cyan)))
                            .clickable { onOpen() }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Mở liên kết", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    @Composable
    private fun TopTurboBar(activeTab: BrowserTab) {
        var addressInput by androidx.compose.runtime.remember(activeTab.id, activeTab.url) {
            mutableStateOf(activeTab.url)
        }
        var isEditingAddress by androidx.compose.runtime.remember(activeTab.id) { mutableStateOf(false) }
        var omniboxSuggestions by androidx.compose.runtime.remember { mutableStateOf<List<OmniboxSuggestion>>(emptyList()) }
        val focusManager = LocalFocusManager.current
        val httpsVerified = activeTab.httpsVerified && !activeTab.isLoading && activeTab.loadError == null
        val cleanDomain = androidx.compose.runtime.remember(activeTab.url) {
            AdBlockEngine.extractBaseDomain(activeTab.url).ifBlank { activeTab.url }
        }

        LaunchedEffect(addressInput, isEditingAddress) {
            if (!isEditingAddress || addressInput.trim().length < 2 || addressInput == activeTab.url) {
                omniboxSuggestions = emptyList()
                return@LaunchedEffect
            }
            delay(220L)
            omniboxSuggestions = BrowserDataStore.fetchOmniboxSuggestions(this@MainActivity, addressInput)
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            val pillRadius = 28.dp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                var swipeAccum by androidx.compose.runtime.remember { mutableFloatStateOf(0f) }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .dropShadow(RoundedCornerShape(pillRadius), Shadow(radius = 12.dp, color = Color.Black, alpha = 0.25f))
                        .clip(RoundedCornerShape(pillRadius))
                        .background(CinemaColors.glassCardBrush(elevated = true))
                        .border(
                            1.dp,
                            CinemaColors.glassBorderBrush(
                                accentOverride = if (activeTab.isIncognito) CinemaColors.Violet else null
                            ),
                            RoundedCornerShape(pillRadius)
                        )
                        .pointerInput(tabs.size, activeTab.id) {
                            detectHorizontalDragGestures(
                                onDragStart = { swipeAccum = 0f },
                                onHorizontalDrag = { _, dragAmount -> swipeAccum += dragAmount },
                                onDragEnd = {
                                    if (swipeAccum > 85f) switchTabRelative(-1)
                                    else if (swipeAccum < -85f) switchTabRelative(1)
                                    swipeAccum = 0f
                                }
                            )
                        }
                        .padding(start = 6.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassIconButton(
                        icon = when {
                            activeTab.isIncognito -> Icons.Rounded.Shield
                            httpsVerified -> Icons.Rounded.Lock
                            else -> Icons.Rounded.LockOpen
                        },
                        contentDescription = if (httpsVerified) "Kết nối HTTPS hợp lệ" else "Chưa xác minh HTTPS",
                        size = 36,
                        tint = when {
                            activeTab.isIncognito -> CinemaColors.Violet
                            httpsVerified -> CinemaColors.Emerald
                            else -> CinemaColors.Gold
                        },
                        onClick = { showSiteSettingsSheet = true }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (!isEditingAddress && addressInput == activeTab.url) {
                            Text(
                                text = cleanDomain.ifBlank { "Tìm kiếm hoặc nhập URL" },
                                color = if (cleanDomain.isBlank()) CinemaColors.TextMuted else CinemaColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isEditingAddress = true }
                            )
                        } else {
                            if (addressInput.isEmpty()) {
                                Text(
                                    text = if (activeTab.isIncognito) "Tìm ẩn danh..." else "Tìm Google hoặc nhập URL",
                                    color = CinemaColors.TextMuted,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = addressInput,
                                onValueChange = {
                                    addressInput = it
                                    isEditingAddress = true
                                },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = CinemaColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(CinemaColors.glassTintColor),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                keyboardActions = KeyboardActions(
                                    onGo = {
                                        isEditingAddress = false
                                        omniboxSuggestions = emptyList()
                                        focusManager.clearFocus()
                                        loadInputInTab(activeTab, addressInput)
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (isEditingAddress) {
                        GlassIconButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Xóa địa chỉ",
                            size = 34,
                            tint = CinemaColors.TextSecondary,
                            onClick = {
                                if (addressInput.isNotEmpty()) {
                                    addressInput = ""
                                    omniboxSuggestions = emptyList()
                                } else {
                                    isEditingAddress = false
                                    addressInput = activeTab.url
                                    focusManager.clearFocus()
                                }
                            }
                        )
                    } else {
                        if (isDesktopModeEffective(activeTab)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CinemaColors.Cyan.copy(alpha = 0.16f))
                                    .clickable { toggleDesktopSiteForTab(activeTab) }
                                    .padding(horizontal = 7.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "PC",
                                    color = CinemaColors.Cyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        GlassIconButton(
                            icon = if (activeTab.isLoading) Icons.Rounded.Stop else Icons.Rounded.Refresh,
                            contentDescription = if (activeTab.isLoading) "Dừng tải" else "Tải lại",
                            size = 36,
                            tint = if (activeTab.isLoading) CinemaColors.Crimson else CinemaColors.TextSecondary,
                            onClick = {
                                triggerHaptic()
                                if (activeTab.isLoading) {
                                    activeTab.webView?.stopLoading()
                                    activeTab.isLoading = false
                                } else {
                                    activeTab.webView?.reload()
                                }
                            }
                        )
                    }
                }

                if (googleSyncProfile.isSignedIn && googleSyncProfile.geminiAiEnabled) {
                    GlassIconButton(
                        icon = Icons.Rounded.AutoAwesome,
                        contentDescription = "AI Gemini",
                        size = 42,
                        tint = CinemaColors.Violet,
                        onClick = {
                            triggerHaptic()
                            focusManager.clearFocus()
                            openGeminiAssistant()
                        }
                    )
                }
            }

            if (omniboxSuggestions.isNotEmpty() && isEditingAddress) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(CinemaColors.glassCardBrush(elevated = true))
                        .border(1.dp, CinemaColors.glassBorderBrush(), RoundedCornerShape(18.dp))
                ) {
                    omniboxSuggestions.forEach { sug ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isEditingAddress = false
                                    omniboxSuggestions = emptyList()
                                    focusManager.clearFocus()
                                    loadInputInTab(activeTab, sug.targetInput)
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = when (sug.kind) {
                                    SuggestionKind.BOOKMARK -> Icons.Rounded.Bookmark
                                    SuggestionKind.HISTORY -> Icons.Rounded.History
                                    SuggestionKind.GOOGLE -> Icons.Rounded.Search
                                },
                                contentDescription = null,
                                tint = when (sug.kind) {
                                    SuggestionKind.BOOKMARK -> CinemaColors.Gold
                                    SuggestionKind.HISTORY -> CinemaColors.Cyan
                                    SuggestionKind.GOOGLE -> CinemaColors.TextSecondary
                                },
                                modifier = Modifier.size(17.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sug.text,
                                    color = CinemaColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (sug.kind != SuggestionKind.GOOGLE) {
                                    Text(
                                        text = sug.subtitle,
                                        color = CinemaColors.TextMuted,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun VideoTurboDock(tab: BrowserTab) {
        var expandedStudio by androidx.compose.runtime.remember(tab.id) { mutableStateOf(false) }
        val primaryDlUrl = tab.directMp4Url.ifBlank { tab.highestStreamUrl }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 3.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CinemaColors.glassCardBrush(elevated = true))
                .border(1.dp, CinemaColors.glassBorderBrush(), RoundedCornerShape(16.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (hyperDownloadState.active) {
                HyperDownloadProgressBanner(
                    state = hyperDownloadState,
                    onCancel = { cancelHyperDownload() }
                )
            }

            // Compact 1-Row Essential Video Bar (saves screen space, zero visual clutter)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val resTag = tab.activeResolution.ifBlank { if (tab.isXVideosPlayer) "HD" else "Video" }
                Text(
                    text = "🎬 $resTag",
                    color = CinemaColors.Emerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = 2.dp)
                )
                TurboControlButton(
                    label = tab.sharpMode.shortBadge,
                    accent = if (tab.sharpMode == VideoSharpMode.OFF) CinemaColors.TextSecondary else CinemaColors.Flame
                ) { cycleSharpMode(tab) }

                TurboControlButton(
                    label = if (tab.videoZoomScale > 1.05f) "🔍 ${formatZoom(tab.videoZoomScale)}x" else "🔍 Zoom",
                    accent = if (tab.videoZoomScale > 1.05f) CinemaColors.Cyan else CinemaColors.TextPrimary
                ) { toggleOrCycleZoom(tab) }

                TurboControlButton(
                    label = "${formatSpeed(tab.playbackSpeed)}x",
                    accent = CinemaColors.Cyan
                ) { cycleVideoSpeed(tab) }

                if (primaryDlUrl.isNotBlank() || tab.detectedStreams.isNotEmpty()) {
                    TurboControlButton(
                        label = "⚡ Exo",
                        accent = CinemaColors.Emerald
                    ) { launchNativeExoPlayer(tab, primaryDlUrl) }
                }

                if (primaryDlUrl.isNotBlank()) {
                    TurboControlButton(
                        label = "⬇️ Tải",
                        accent = CinemaColors.Flame
                    ) { startHyperDownload(tab, primaryDlUrl, toVault = false) }
                }

                TurboControlButton("⛶") {
                    runVideoJs(tab, AdBlockEngine.buildRequestFullscreenJs())
                }

                TurboControlButton(
                    label = if (bilingualSubtitlesEnabled) "🇨🇳 ${subtitleDisplayMode.shortLabel}" else "🇨🇳 Phụ đề",
                    accent = if (bilingualSubtitlesEnabled) CinemaColors.Emerald else CinemaColors.TextSecondary
                ) {
                    triggerHaptic()
                    showSubtitleSheet = true
                }

                TurboControlButton(
                    label = if (expandedStudio) "▴ Gọn" else "▾ Thêm",
                    accent = if (expandedStudio) CinemaColors.Cyan else CinemaColors.TextSecondary
                ) {
                    triggerHaptic()
                    expandedStudio = !expandedStudio
                }
            }

            // Expandable Pro Studio Controls (only visible when user taps ▾ Thêm)
            if (expandedStudio) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(10, 25, 50, 75, 90).forEach { pct ->
                        Text(
                            text = "$pct%",
                            color = CinemaColors.TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CinemaColors.BgAmoled)
                                .border(1.dp, CinemaColors.Border, RoundedCornerShape(8.dp))
                                .clickable { jumpVideoPercent(tab, pct) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    TurboControlButton("-10s") { runVideoJs(tab, AdBlockEngine.buildSeekVideoJs(-10)) }
                    TurboControlButton("+10s") { runVideoJs(tab, AdBlockEngine.buildSeekVideoJs(10)) }
                    TurboControlButton("+90s", accent = CinemaColors.Gold) { runVideoJs(tab, AdBlockEngine.buildSeekVideoJs(90)) }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (primaryDlUrl.isNotBlank()) {
                        TurboControlButton("🔒 Kho Ẩn", accent = CinemaColors.Emerald) {
                            startHyperDownload(tab, primaryDlUrl, toVault = true)
                        }
                    }
                    TurboControlButton("🪟 Thu nhỏ", accent = CinemaColors.Violet) { launchInAppMiniPlayer(tab) }
                    TurboControlButton("🖼 PiP") { enterVideoPip() }
                    TurboControlButton(
                        label = if (bilingualSubtitlesEnabled) "🇨🇳 ${subtitleDisplayMode.shortLabel}" else "🇨🇳 Trung–Việt",
                        accent = if (bilingualSubtitlesEnabled) CinemaColors.Emerald else CinemaColors.TextPrimary
                    ) {
                        showSubtitleSheet = true
                    }
                    TurboControlButton("🚀 Nguồn (${tab.detectedStreams.size})", accent = CinemaColors.Cyan) { showStreamSheet = true }
                    TurboControlButton("🔊 ${tab.audioBoostPercent}%", accent = if (tab.audioBoostPercent > 100) CinemaColors.Flame else CinemaColors.TextPrimary) { cycleAudioBoost(tab) }
                    TurboControlButton(tab.colorPreset.shortBadge) { cycleColorPreset(tab) }
                    TurboControlButton(tab.fitMode.label) { cycleFitMode(tab) }
                    TurboControlButton(if (tab.isMirrored) "🪞 Lật" else "🪞") { toggleMirror(tab) }
                    TurboControlButton("🔁 A–B") { cycleAbLoop(tab) }
                    TurboControlButton("📸 Chụp", accent = CinemaColors.Cyan) { runVideoJs(tab, AdBlockEngine.buildCaptureVideoFrameJs()) }
                    TurboControlButton("🌙 Ngủ") { cycleSleepTimer() }
                    TurboControlButton("🧹 Lớp phủ") {
                        tab.webView?.evaluateJavascript(AdBlockEngine.buildForceCleanOverlaysJs(), null)
                    }
                    TurboControlButton(if (tab.isMuted) "🔇" else "🔊") {
                        val nextMute = !tab.isMuted
                        tab.isMuted = nextMute
                        runVideoJs(tab, AdBlockEngine.buildSetMutedJs(nextMute))
                    }
                }
            }
        }
    }

    @Composable
    private fun BottomNavBar(
        activeTab: BrowserTab,
        backdrop: Backdrop,
        menuActive: Boolean = false,
        modifier: Modifier = Modifier
    ) {
        LiquidGlassNavBar(
            backdrop = backdrop,
            tabCount = tabs.size,
            isIncognito = activeTab.isIncognito,
            canGoBack = !activeTab.isHomePage && activeTab.canGoBack,
            canGoForward = !activeTab.isHomePage && activeTab.canGoForward,
            isHomePage = activeTab.isHomePage,
            menuActive = menuActive,
            onBack = {
                triggerHaptic()
                activeTab.webView?.goBack()
            },
            onForward = {
                triggerHaptic()
                activeTab.webView?.goForward()
            },
            onHomeAction = {
                triggerHaptic()
                if (!activeTab.isHomePage) {
                    activeTab.webView?.stopLoading()
                    activeTab.resetToHome()
                    syncWebViewVisibility()
                } else {
                    createNewTab(incognito = false)
                }
            },
            onOpenTabs = {
                triggerHaptic()
                showTabSheet = true
            },
            onOpenMenu = {
                triggerHaptic()
                showShieldSheet = true
            },
            modifier = modifier
        )
    }

    @Composable
    private fun IncognitoHomeDashboard(onNavigate: (String) -> Unit) {
        var homeSearchQuery by androidx.compose.runtime.remember { mutableStateOf("") }
        var homeSuggestions by androidx.compose.runtime.remember { mutableStateOf<List<OmniboxSuggestion>>(emptyList()) }
        var showAddDialRow by androidx.compose.runtime.remember { mutableStateOf(false) }
        var editShortcutsMode by androidx.compose.runtime.remember { mutableStateOf(false) }
        var newDialTitle by androidx.compose.runtime.remember { mutableStateOf("") }
        var newDialUrl by androidx.compose.runtime.remember { mutableStateOf("") }
        val focusManager = LocalFocusManager.current
        val activeTab = currentTab()
        val cardRadius = CinemaColors.glassCornerDp.dp
        val context = LocalContext.current
        val searchFocusRequester = androidx.compose.runtime.remember { FocusRequester() }

        LaunchedEffect(homeSearchQuery) {
            if (homeSearchQuery.trim().length < 2) {
                homeSuggestions = emptyList()
                return@LaunchedEffect
            }
            delay(220L)
            homeSuggestions = BrowserDataStore.fetchOmniboxSuggestions(this@MainActivity, homeSearchQuery)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(CinemaColors.glassCardBrush(elevated = true))
                        .border(
                            1.dp,
                            CinemaColors.glassBorderBrush(if (activeTab.isIncognito) CinemaColors.Violet else CinemaColors.Emerald),
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { openPrivacyDashboard() }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = if (activeTab.isIncognito) CinemaColors.Violet else CinemaColors.Emerald,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (activeTab.isIncognito) "Ẩn danh" else "${privacyStats.totalBlockedCount} đã chặn",
                        color = if (activeTab.isIncognito) CinemaColors.Violet else CinemaColors.Emerald,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (googleSyncProfile.isSignedIn && googleSyncProfile.geminiAiEnabled) {
                        GlassIconButton(
                            icon = Icons.Rounded.AutoAwesome,
                            contentDescription = "AI Gemini",
                            size = 38,
                            tint = CinemaColors.Violet,
                            onClick = { openGeminiAssistant() }
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                if (googleSyncProfile.isSignedIn) Color(0xFF4285F4)
                                else Color.White.copy(alpha = if (CinemaColors.isLightTheme) 0.55f else 0.10f)
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                            .clickable { showGoogleSyncSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (googleSyncProfile.isSignedIn) {
                            val acctInitial = when {
                                googleSyncProfile.displayName.isNotBlank() -> googleSyncProfile.displayName.first().uppercase()
                                googleSyncProfile.email.isNotBlank() -> googleSyncProfile.email.first().uppercase()
                                else -> "G"
                            }
                            Text(
                                text = acctInitial,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Tài khoản Google",
                                tint = CinemaColors.glassTintColor,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .dropShadow(RoundedCornerShape(22.dp), Shadow(radius = 14.dp, color = Color.Black, alpha = 0.28f))
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (activeTab.isIncognito) {
                                Brush.linearGradient(
                                    listOf(
                                        CinemaColors.Violet.copy(alpha = 0.92f),
                                        CinemaColors.Cyan.copy(alpha = 0.62f)
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(
                                        CinemaColors.glassTintColor.copy(alpha = 0.98f),
                                        CinemaColors.Violet.copy(alpha = 0.78f)
                                    )
                                )
                            }
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = "XBrowser",
                        modifier = Modifier.size(52.dp)
                    )
                }
                Text(
                    text = if (activeTab.isIncognito) "Ẩn danh" else "XBrowser",
                    color = CinemaColors.TextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.4).sp
                )
                Text(
                    text = if (activeTab.isIncognito) "Không lưu lịch sử • Không lưu phiên tab"
                    else "Tìm nhanh • Lướt mượt • Riêng tư",
                    color = CinemaColors.TextSecondary,
                    fontSize = 12.sp
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .dropShadow(RoundedCornerShape(29.dp), Shadow(radius = 12.dp, color = Color.Black, alpha = 0.25f))
                        .clip(RoundedCornerShape(29.dp))
                        .background(CinemaColors.glassCardBrush(elevated = true))
                        .border(
                            1.2.dp,
                            CinemaColors.glassBorderBrush(if (activeTab.isIncognito) CinemaColors.Violet else CinemaColors.glassTintColor),
                            RoundedCornerShape(29.dp)
                        )
                        .clickable(
                            interactionSource = androidx.compose.runtime.remember { MutableInteractionSource() },
                            indication = null
                        ) { searchFocusRequester.requestFocus() }
                        .padding(start = 16.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = CinemaColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (homeSearchQuery.isEmpty()) {
                            Text(
                                text = "Tìm với Google hoặc nhập URL",
                                color = CinemaColors.TextMuted,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = homeSearchQuery,
                            onValueChange = { homeSearchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = CinemaColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(CinemaColors.glassTintColor),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    if (homeSearchQuery.isNotBlank()) {
                                        focusManager.clearFocus()
                                        onNavigate(homeSearchQuery)
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(searchFocusRequester)
                        )
                    }
                    GlassIconButton(
                        icon = Icons.Rounded.Mic,
                        contentDescription = "Tìm bằng giọng nói",
                        size = 36,
                        tint = CinemaColors.TextPrimary,
                        onClick = {
                            triggerHaptic()
                            focusManager.clearFocus()
                            voiceTargetGemini = false
                            startVoiceSearch()
                        }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    GlassIconButton(
                        icon = if (homeSearchQuery.isNotBlank()) Icons.Rounded.ArrowForward else Icons.Rounded.QrCodeScanner,
                        contentDescription = if (homeSearchQuery.isNotBlank()) "Tìm kiếm" else "Quét mã QR",
                        size = 38,
                        tint = if (homeSearchQuery.isNotBlank()) CinemaColors.glassTintColor else CinemaColors.TextPrimary,
                        filled = homeSearchQuery.isNotBlank(),
                        onClick = {
                            triggerHaptic()
                            focusManager.clearFocus()
                            if (homeSearchQuery.isNotBlank()) {
                                onNavigate(homeSearchQuery)
                            } else {
                                openQrScannerWithPermission()
                            }
                        }
                    )
                }

                if (homeSuggestions.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(cardRadius))
                            .background(CinemaColors.glassCardBrush(elevated = true))
                            .border(1.dp, CinemaColors.glassBorderBrush(), RoundedCornerShape(cardRadius))
                    ) {
                        homeSuggestions.forEach { sug ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        homeSuggestions = emptyList()
                                        focusManager.clearFocus()
                                        onNavigate(sug.targetInput)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = when (sug.kind) {
                                        SuggestionKind.BOOKMARK -> Icons.Rounded.Bookmark
                                        SuggestionKind.HISTORY -> Icons.Rounded.History
                                        SuggestionKind.GOOGLE -> Icons.Rounded.Search
                                    },
                                    contentDescription = null,
                                    tint = if (sug.kind == SuggestionKind.BOOKMARK) CinemaColors.Gold else CinemaColors.glassTintColor,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = sug.text,
                                    color = CinemaColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lối tắt",
                        color = CinemaColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = if (CinemaColors.isLightTheme) 0.5f else 0.08f))
                                .clickable { editShortcutsMode = !editShortcutsMode }
                                .padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (editShortcutsMode) {
                                Icon(Icons.Rounded.Check, null, tint = CinemaColors.Emerald, modifier = Modifier.size(13.dp))
                            }
                            Text(
                                text = if (editShortcutsMode) "Xong" else "Sửa",
                                color = if (editShortcutsMode) CinemaColors.Emerald else CinemaColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(CinemaColors.glassTintColor.copy(alpha = 0.16f))
                                .clickable { showAddDialRow = !showAddDialRow }
                                .padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (showAddDialRow) Icons.Rounded.Close else Icons.Rounded.Add,
                                contentDescription = null,
                                tint = CinemaColors.glassTintColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (showAddDialRow) "Đóng" else "Thêm",
                                color = CinemaColors.glassTintColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (showAddDialRow) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(cardRadius))
                            .background(CinemaColors.glassCardBrush(elevated = true))
                            .border(1.dp, CinemaColors.glassBorderBrush(CinemaColors.glassTintColor), RoundedCornerShape(cardRadius))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CinemaColors.BgAmoled.copy(alpha = 0.55f))
                                    .border(1.dp, CinemaColors.Border.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 11.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (newDialTitle.isEmpty()) Text("Tên lối tắt", color = CinemaColors.TextMuted, fontSize = 12.sp)
                                BasicTextField(
                                    value = newDialTitle,
                                    onValueChange = { newDialTitle = it },
                                    singleLine = true,
                                    textStyle = TextStyle(color = CinemaColors.TextPrimary, fontSize = 12.sp),
                                    cursorBrush = SolidColor(CinemaColors.glassTintColor),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CinemaColors.BgAmoled.copy(alpha = 0.55f))
                                    .border(1.dp, CinemaColors.Border.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 11.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (newDialUrl.isEmpty()) Text("https://...", color = CinemaColors.TextMuted, fontSize = 12.sp)
                                BasicTextField(
                                    value = newDialUrl,
                                    onValueChange = { newDialUrl = it },
                                    singleLine = true,
                                    textStyle = TextStyle(color = CinemaColors.TextPrimary, fontSize = 12.sp),
                                    cursorBrush = SolidColor(CinemaColors.glassTintColor),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CinemaColors.glassTintColor.copy(alpha = 0.22f))
                                .clickable {
                                    if (newDialUrl.isNotBlank()) {
                                        val norm = normalizeInputToUrl(newDialUrl)
                                        val label = newDialTitle.ifBlank { AdBlockEngine.extractBaseDomain(norm) }
                                        speedDials.add(SpeedDialItem(title = label, url = norm, accentHex = CinemaColors.glassTintHex))
                                        BrowserDataStore.saveSpeedDials(this@MainActivity, speedDials.toList())
                                        newDialTitle = ""
                                        newDialUrl = ""
                                        showAddDialRow = false
                                        showTransientStatus("Đã thêm lối tắt $label")
                                    }
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Lưu lối tắt", color = CinemaColors.glassTintColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                val rowsCount = ((speedDials.size + 3) / 4).coerceAtLeast(1)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((rowsCount * 106).dp),
                    userScrollEnabled = false
                ) {
                    items(speedDials, key = { it.id }) { item ->
                        val domain = FaviconLoader.hostOf(item.url)
                        val accent = FaviconLoader.fallbackColor(domain.ifBlank { item.title })
                        var favicon by androidx.compose.runtime.remember(item.url) {
                            mutableStateOf(FaviconLoader.cached(context, domain))
                        }
                        LaunchedEffect(item.url) {
                            if (favicon == null && domain.isNotBlank()) {
                                val loaded = FaviconLoader.load(context, item.url)
                                if (loaded != null) favicon = loaded
                            }
                        }
                        val displayTitle = if (item.title.length > 20) item.title.take(18).trimEnd() + "…" else item.title
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier
                                .clickable {
                                    triggerHaptic()
                                    if (editShortcutsMode) removeSpeedDialItem(item.id)
                                    else onNavigate(item.url)
                                }
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(19.dp))
                                        .background(CinemaColors.glassCardBrush(elevated = true))
                                        .border(1.dp, CinemaColors.glassBorderBrush(accent), RoundedCornerShape(19.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val bmp = favicon
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(9.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                    } else {
                                        Text(
                                            text = item.title.take(1).uppercase(),
                                            color = accent,
                                            fontSize = 21.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                if (editShortcutsMode) {
                                    Box(
                                        modifier = Modifier
                                            .size(19.dp)
                                            .clip(CircleShape)
                                            .background(CinemaColors.Crimson),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Xóa lối tắt",
                                            tint = Color.White,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = displayTitle,
                                color = CinemaColors.TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 13.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                if (speedDials.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(cardRadius))
                            .background(CinemaColors.glassCardBrush(elevated = true))
                            .border(1.dp, CinemaColors.glassBorderBrush(), RoundedCornerShape(cardRadius))
                            .padding(vertical = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Chưa có lối tắt nào. Bấm Thêm để tạo lối tắt đầu tiên.",
                            color = CinemaColors.TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun ShieldSettingsOverlay(onDismiss: () -> Unit) {
        var selectedSection by androidx.compose.runtime.remember { mutableIntStateOf(0) }
        var quickDownloadUrl by androidx.compose.runtime.remember { mutableStateOf("") }
        val focusManager = LocalFocusManager.current
        val activePageTab = currentTab()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x99040812))
                .clickable { onDismiss() }
        ) {
            val sheetShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(top = 64.dp)
                    .clip(sheetShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                CinemaColors.Surface,
                                CinemaColors.BgAmoled
                            )
                        )
                    )
                    .border(1.dp, CinemaColors.glassBorderBrush(), sheetShape)
                    .clickable(enabled = false) {}
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(CinemaColors.TextMuted.copy(alpha = 0.40f))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CinemaColors.glassTintColor.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = CinemaColors.glassTintColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Trung tâm điều khiển",
                                color = CinemaColors.TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        SheetCloseButton(onClick = onDismiss)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = if (CinemaColors.isLightTheme) 0.55f else 0.07f))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(18.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val controlTabs = listOf(
                            Triple(0, "Nhanh", Icons.Rounded.Bolt),
                            Triple(1, "Bảo mật", Icons.Rounded.Shield),
                            Triple(2, "Giao diện", Icons.Rounded.Palette),
                            Triple(3, "Công cụ", Icons.Rounded.Build)
                        )
                        controlTabs.forEach { (idx, label, icon) ->
                            val selected = selectedSection == idx
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) {
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.White.copy(
                                                        alpha = if (CinemaColors.isLightTheme) 0.90f else 0.16f
                                                    ),
                                                    Color.White.copy(
                                                        alpha = if (CinemaColors.isLightTheme) 0.65f else 0.06f
                                                    )
                                                )
                                            )
                                        } else {
                                            Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                        }
                                    )
                                    .clickable {
                                        selectedSection = idx
                                        triggerHaptic()
                                    }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) CinemaColors.glassTintColor else CinemaColors.TextSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = label,
                                    color = if (selected) CinemaColors.TextPrimary else CinemaColors.TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))

                // Scrollable Body for the active tab only
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedSection) {
                        0 -> {
                            if (!activePageTab.isHomePage) {
                                val bookmarked = bookmarksList.any { it.url == activePageTab.url }
                                val pageActions: List<Triple<ImageVector, String, () -> Unit>> = listOf(
                                    Triple(
                                        Icons.Rounded.Bookmark,
                                        if (bookmarked) "Bỏ dấu trang" else "Thêm dấu trang"
                                    ) {
                                        toggleBookmarkForTab(activePageTab)
                                    },
                                    Triple(Icons.Rounded.GTranslate, "Dịch") {
                                        onDismiss()
                                        translateCurrentPageToVietnamese(activePageTab)
                                    },
                                    Triple(Icons.Rounded.FindInPage, "Tìm trong trang") {
                                        onDismiss()
                                        showFindBar = true
                                    },
                                    Triple(Icons.Rounded.DesktopWindows, "Bản PC") {
                                        onDismiss()
                                        toggleDesktopSiteForTab(activePageTab)
                                    },
                                    Triple(Icons.Rounded.MenuBook, "Chế độ đọc") {
                                        onDismiss()
                                        runVideoJs(activePageTab, AdBlockEngine.buildReaderModeJs())
                                    },
                                    Triple(Icons.Rounded.CameraAlt, "Chụp trang") {
                                        onDismiss()
                                        captureFullPageScreenshotToVault()
                                    },
                                    Triple(Icons.Rounded.PictureAsPdf, "Lưu PDF") {
                                        onDismiss()
                                        printOrSavePdf(activePageTab)
                                    },
                                    Triple(Icons.Rounded.Security, "Quyền trang") {
                                        onDismiss()
                                        showSiteSettingsSheet = true
                                    }
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "Trang hiện tại",
                                        color = CinemaColors.TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    pageActions.chunked(4).forEach { rowItems ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowItems.forEach { (icon, label, action) ->
                                                HomeQuickAction(
                                                    label = label,
                                                    icon = icon,
                                                    tint = if (label == "Bỏ dấu trang") CinemaColors.Gold else CinemaColors.glassTintColor,
                                                    modifier = Modifier.weight(1f),
                                                    onClick = {
                                                        triggerHaptic()
                                                        action()
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (!googleSyncProfile.isSignedIn && !googleBannerDismissed) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(CinemaColors.glassCardBrush(elevated = true))
                                        .border(1.dp, CinemaColors.glassBorderBrush(), RoundedCornerShape(16.dp))
                                        .clickable {
                                            showShieldSheet = false
                                            showGoogleSyncSheet = true
                                        }
                                        .padding(start = 12.dp, end = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF1D4ED8)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "G",
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Đăng nhập & đồng bộ Google",
                                        color = CinemaColors.TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = CinemaColors.TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    GlassIconButton(
                                        icon = Icons.Rounded.Close,
                                        contentDescription = "Đóng banner đăng nhập",
                                        size = 34,
                                        tint = CinemaColors.TextSecondary,
                                        onClick = {
                                            googleBannerDismissed = true
                                            saveCommercialUiPrefs()
                                        }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HomeQuickAction(
                                    label = "Dấu trang",
                                    icon = Icons.Rounded.Bookmark,
                                    tint = CinemaColors.Cyan,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    refreshLibraryLists()
                                    libraryTabIndex = 0
                                    onDismiss()
                                    showLibrarySheet = true
                                }
                                HomeQuickAction(
                                    label = "Lịch sử",
                                    icon = Icons.Rounded.History,
                                    tint = CinemaColors.Violet,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    refreshLibraryLists()
                                    libraryTabIndex = 1
                                    onDismiss()
                                    showLibrarySheet = true
                                }
                                HomeQuickAction(
                                    label = "Tải xuống",
                                    icon = Icons.Rounded.Download,
                                    tint = CinemaColors.Emerald,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    refreshLibraryLists()
                                    libraryTabIndex = 2
                                    onDismiss()
                                    showLibrarySheet = true
                                }
                                HomeQuickAction(
                                    label = "Kho ẩn",
                                    icon = Icons.Rounded.Lock,
                                    tint = CinemaColors.Gold,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    onDismiss()
                                    openVaultOverlay()
                                }
                            }
                        }

                        1 -> {
                            // TAB 1: PRIVACY & SECURITY
                            Text(
                                text = "Chặn quảng cáo & bảo vệ web",
                                color = CinemaColors.TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CinemaColors.SurfaceHigh)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ShieldToggleRow(
                                    title = "Chặn quảng cáo YouTube",
                                    subtitle = "Cắt quảng cáo video & banner tài trợ trên YouTube",
                                    checked = youtubeAdBlockEnabled
                                ) { enabled ->
                                    youtubeAdBlockEnabled = enabled
                                    saveCommercialUiPrefs()
                                    activePageTab.webView?.evaluateJavascript(AdBlockEngine.buildYouTubeAdBlockScript(enabled), null)
                                    if (AdBlockEngine.isYouTubeHost(activePageTab.url)) activePageTab.webView?.reload()
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Chặn quảng cáo & VAST video",
                                    subtitle = "Đã chặn ${privacyStats.adsBlocked} quảng cáo • bộ lọc $dynamicFilterCount tên miền",
                                    checked = adBlockEnabled
                                ) { enabled ->
                                    adBlockEnabled = enabled
                                    activePageTab.webView?.reload()
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Khóa tab lạ & chống nhảy trang",
                                    subtitle = "Đã khóa $blockedPopupsCount popup / chuyển hướng lạ",
                                    checked = strictTabLock
                                ) { enabled ->
                                    strictTabLock = enabled
                                    activePageTab.webView?.evaluateJavascript(
                                        AdBlockEngine.buildBoostScript(strictTabLock, adBlockEnabled, activePageTab.sharpMode.level, backgroundPlayGlobal),
                                        null
                                    )
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Chống lừa đảo & bảo vệ SSL",
                                    subtitle = "Cảnh báo giả mạo ngân hàng, Punycode & lỗi SSL",
                                    checked = antiPhishingEnabled
                                ) { enabled ->
                                    antiPhishingEnabled = enabled
                                    saveCommercialUiPrefs()
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Clean URL (xóa mã theo dõi)",
                                    subtitle = "Tự cắt fbclid, gclid, utm_*, si khi mở & chia sẻ",
                                    checked = cleanUrlEnabled
                                ) { enabled ->
                                    cleanUrlEnabled = enabled
                                    saveCommercialUiPrefs()
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Tự sửa liên kết lách luật",
                                    subtitle = "Tự sửa [.], 'chấm com', hxxp, Base64 & link bọc",
                                    checked = smartLinkRepairEnabled
                                ) { enabled ->
                                    smartLinkRepairEnabled = enabled
                                    saveCommercialUiPrefs()
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Tự động nâng cấp HTTPS",
                                    subtitle = "Ưu tiên kết nối mã hóa an toàn",
                                    checked = autoHttpsUpgradeEnabled
                                ) { enabled ->
                                    autoHttpsUpgradeEnabled = enabled
                                    saveCommercialUiPrefs()
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Chống lộ dấu WebView (Engine+ Stealth)",
                                    subtitle = "Giả lập Chrome Client Hints thật & ẩn dấu WebView ngay từ document_start",
                                    checked = antiWebViewStealthEnabled
                                ) { enabled ->
                                    antiWebViewStealthEnabled = enabled
                                    saveCommercialUiPrefs()
                                    refreshDocumentStartScriptsAllTabs()
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Khiên chống fingerprint (Canvas/WebGL)",
                                    subtitle = "Nhiễu hóa thông minh Canvas & GPU WebGL chống định danh theo dõi",
                                    checked = fingerprintShieldEnabled
                                ) { enabled ->
                                    fingerprintShieldEnabled = enabled
                                    saveCommercialUiPrefs()
                                    refreshDocumentStartScriptsAllTabs()
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                val dohSnap = DoHResolverEngine.snapshot()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            dnsBoostProvider = dnsBoostProvider.next()
                                            DoHResolverEngine.clearCache()
                                            showTransientStatus("🌐 DNS DoH: ${dnsBoostProvider.label}")
                                        }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("DNS bảo mật (DoH thực)", color = CinemaColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = "${dnsBoostProvider.label} • Cache ${dohSnap.cacheHits} • ${dohSnap.avgLatencyMs}ms",
                                            color = CinemaColors.TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Text("Đổi ›", color = CinemaColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Text(
                                text = "Riêng tư & sinh trắc học",
                                color = CinemaColors.TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CinemaColors.SurfaceHigh)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ShieldToggleRow(
                                    title = "Khóa vân tay kho ẩn",
                                    subtitle = "Mở Kho Ẩn bằng sinh trắc học 1 chạm",
                                    checked = biometricVaultEnabled
                                ) { enabled ->
                                    biometricVaultEnabled = enabled
                                    saveCommercialUiPrefs()
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Khóa tab ẩn danh khi rời ứng dụng",
                                    subtitle = "Hỏi vân tay/khuôn mặt khi quay lại tab Ẩn danh",
                                    checked = biometricIncognitoLockEnabled
                                ) { enabled ->
                                    biometricIncognitoLockEnabled = enabled
                                    if (!enabled) incognitoLocked = false
                                    saveCommercialUiPrefs()
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Mã hóa kho ẩn AES-256-GCM",
                                    subtitle = "Mã hóa tệp mới lưu vào Kho Ẩn bằng AndroidKeyStore",
                                    checked = vaultAes256Enabled
                                ) { enabled ->
                                    vaultAes256Enabled = enabled
                                    VaultCryptoEngine.setVaultEncryptionEnabled(this@MainActivity, enabled)
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Che đa nhiệm (FLAG_SECURE)",
                                    subtitle = "Ẩn nội dung khi vuốt đa nhiệm & chặn chụp màn hình",
                                    checked = flagSecureEnabled
                                ) { enabled ->
                                    flagSecureEnabled = enabled
                                    saveCommercialUiPrefs()
                                    applyFlagSecure(enabled)
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Tự xóa cookie khi thoát ứng dụng",
                                    subtitle = "Tắt để giữ đăng nhập Google/YouTube",
                                    checked = wipeOnExitEnabled
                                ) { enabled ->
                                    wipeOnExitEnabled = enabled
                                    saveCommercialUiPrefs()
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CinemaColors.Crimson.copy(alpha = 0.14f))
                                    .clickable { panicBurnAll() }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Đốt sạch dấu vết phiên này",
                                    color = CinemaColors.Crimson,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        2 -> {
                            // TAB 2: APPEARANCE, LIQUID GLASS & CHROME ADD-ONS
                            Text(
                                text = "Chủ đề màu sắc",
                                color = CinemaColors.TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppThemePreset.entries.forEach { preset ->
                                    val selected = appThemePreset == preset
                                    val swatchColor = when (preset) {
                                        AppThemePreset.LIQUID_GLASS_DARK -> Color(0xFF38BDF8)
                                        AppThemePreset.LIQUID_GLASS_LIGHT -> Color(0xFF1A73E8)
                                        AppThemePreset.AMOLED_CYBER -> Color(0xFF00E5FF)
                                        AppThemePreset.CRIMSON_PRO -> Color(0xFFFB542B)
                                        AppThemePreset.EMERALD_PRO -> Color(0xFF18E070)
                                        AppThemePreset.OCEAN_GLASS -> Color(0xFF38BDF8)
                                        AppThemePreset.DAYLIGHT_PRO -> Color(0xFFE11D48)
                                    }
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) swatchColor.copy(alpha = 0.16f) else CinemaColors.SurfaceHigh)
                                            .border(
                                                1.dp,
                                                if (selected) swatchColor else Color.Transparent,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { applyThemePreset(preset) }
                                            .padding(horizontal = 11.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(swatchColor)
                                        )
                                        Text(
                                            text = preset.label,
                                            color = if (selected) CinemaColors.TextPrimary else CinemaColors.TextSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Kính lỏng & bố cục",
                                color = CinemaColors.TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CinemaColors.SurfaceHigh)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ShieldToggleRow(
                                    title = "Hiệu ứng kính lỏng",
                                    subtitle = "Bề mặt trong mờ & ánh sáng viền dịu mắt",
                                    checked = CinemaColors.liquidGlassEnabled
                                ) { enabled ->
                                    CinemaColors.liquidGlassEnabled = enabled
                                    saveCommercialUiPrefs()
                                }
                                if (CinemaColors.liquidGlassEnabled) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Độ mờ nền kính", color = CinemaColors.TextSecondary, fontSize = 11.sp)
                                            Text("${(CinemaColors.glassOpacity * 100).toInt()}%", color = CinemaColors.glassTintColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        Slider(
                                            value = CinemaColors.glassOpacity,
                                            onValueChange = { CinemaColors.glassOpacity = it },
                                            onValueChangeFinished = { saveCommercialUiPrefs() },
                                            valueRange = 0.35f..0.95f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = CinemaColors.glassTintColor,
                                                activeTrackColor = CinemaColors.glassTintColor
                                            )
                                        )
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Độ sáng viền kính", color = CinemaColors.TextSecondary, fontSize = 11.sp)
                                            Text("${(CinemaColors.glassBorderGlow * 100).toInt()}%", color = CinemaColors.glassTintColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        Slider(
                                            value = CinemaColors.glassBorderGlow,
                                            onValueChange = { CinemaColors.glassBorderGlow = it },
                                            onValueChangeFinished = { saveCommercialUiPrefs() },
                                            valueRange = 0.15f..1.0f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = CinemaColors.glassTintColor,
                                                activeTrackColor = CinemaColors.glassTintColor
                                            )
                                        )
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Độ bo góc", color = CinemaColors.TextSecondary, fontSize = 11.sp)
                                            Text("${CinemaColors.glassCornerDp}dp", color = CinemaColors.glassTintColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        Slider(
                                            value = CinemaColors.glassCornerDp.toFloat(),
                                            onValueChange = { CinemaColors.glassCornerDp = it.toInt() },
                                            onValueChangeFinished = { saveCommercialUiPrefs() },
                                            valueRange = 12f..28f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = CinemaColors.glassTintColor,
                                                activeTrackColor = CinemaColors.glassTintColor
                                            )
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Ánh kính:", color = CinemaColors.TextSecondary, fontSize = 11.sp)
                                            listOf(
                                                0xFF4285F4L, 0xFF00E5FFL, 0xFFA855F7L,
                                                0xFF10B981L, 0xFFFF2E63L, 0xFFF59E0BL
                                            ).forEach { hex ->
                                                val selectedTint = CinemaColors.glassTintHex == hex
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(hex))
                                                        .border(
                                                            width = if (selectedTint) 2.dp else 0.dp,
                                                            color = if (selectedTint) Color.White else Color.Transparent,
                                                            shape = CircleShape
                                                        )
                                                        .clickable {
                                                            CinemaColors.glassTintHex = hex
                                                            saveCommercialUiPrefs()
                                                        }
                                                )
                                            }
                                        }
                                    }
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                        Text(
                                            text = "Vị trí thanh địa chỉ",
                                            color = CinemaColors.TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Tự thu khi cuộn xuống, hiện lại khi cuộn lên",
                                            color = CinemaColors.TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.White.copy(alpha = 0.07f))
                                            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                                            .padding(3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        listOf(false to "Trên", true to "Dưới").forEach { (isBottom, label) ->
                                            val selected = bottomAddressBarEnabled == isBottom
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(11.dp))
                                                    .background(
                                                        if (selected) {
                                                            Brush.verticalGradient(
                                                                listOf(
                                                                    Color.White.copy(alpha = 0.18f),
                                                                    Color.White.copy(alpha = 0.06f)
                                                                )
                                                            )
                                                        } else {
                                                            Brush.verticalGradient(
                                                                listOf(Color.Transparent, Color.Transparent)
                                                            )
                                                        }
                                                    )
                                                    .clickable {
                                                        bottomAddressBarEnabled = isBottom
                                                        saveCommercialUiPrefs()
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    color = if (selected) CinemaColors.TextPrimary else CinemaColors.TextSecondary,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Nền tối cho trang web",
                                    subtitle = "Làm dịu nền sáng ban đêm, giữ nguyên màu video",
                                    checked = webNightModeEnabled
                                ) { enabled ->
                                    webNightModeEnabled = enabled
                                    saveCommercialUiPrefs()
                                    reinjectAddonsIntoActiveTab()
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Cỡ chữ trang web", color = CinemaColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = " − ",
                                            color = CinemaColors.Cyan,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(CinemaColors.BgAmoled)
                                                .clickable { adjustWebTextZoom(-10) }
                                                .padding(horizontal = 7.dp, vertical = 4.dp)
                                        )
                                        Text("$webTextZoom%", color = CinemaColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = " + ",
                                            color = CinemaColors.Cyan,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(CinemaColors.BgAmoled)
                                                .clickable { adjustWebTextZoom(10) }
                                                .padding(horizontal = 7.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Gõ tiếng Việt", color = CinemaColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        VietnameseImeMode.entries.forEach { mode ->
                                            val sel = vietnameseImeMode == mode
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (sel) CinemaColors.Cyan.copy(alpha = 0.18f) else CinemaColors.BgAmoled)
                                                    .clickable { updateVietnameseImeMode(mode) }
                                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                            ) {
                                                Text(
                                                    text = mode.label,
                                                    color = if (sel) CinemaColors.Cyan else CinemaColors.TextSecondary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Rung phản hồi xúc giác",
                                    subtitle = "Rung nhẹ tinh tế khi chuyển tab & kéo tải lại",
                                    checked = hapticsEnabled
                                ) { enabled ->
                                    hapticsEnabled = enabled
                                    saveCommercialUiPrefs()
                                }
                            }

                            // Chrome Add-ons Manager Card
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CinemaColors.SurfaceHigh)
                                    .clickable {
                                        showShieldSheet = false
                                        showThemeAddonsSheet = true
                                    }
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Tiện ích mở rộng (Chrome add-on)", color = CinemaColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${installedAddons.count { it.enabled }}/${installedAddons.size} tiện ích đang bật • Cài từ Chrome Web Store / .crx",
                                        color = CinemaColors.TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                Text("Mở ›", color = CinemaColors.Violet, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        else -> {
                            // TAB 3: ENGINE+ CORE, DOWNLOADS, VIDEO & SYSTEM TOOLS
                            Text(
                                text = "Công cụ nhanh",
                                color = CinemaColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CinemaColors.SurfaceHigh)
                                    .border(1.dp, CinemaColors.Border, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                ShieldToggleRow(
                                    title = "Hiện nút AI Gemini",
                                    subtitle = if (googleSyncProfile.isSignedIn) {
                                        "Hiển thị nút AI Gemini trên thanh địa chỉ và trang chủ"
                                    } else {
                                        "Cần đăng nhập Google"
                                    },
                                    checked = googleSyncProfile.geminiAiEnabled,
                                    enabled = googleSyncProfile.isSignedIn
                                ) { enabled ->
                                    updateGoogleSyncProfile(googleSyncProfile.copy(geminiAiEnabled = enabled))
                                }
                            }
                            val toolActions: List<Triple<ImageVector, String, () -> Unit>> = listOf(
                                Triple(Icons.Rounded.AutoAwesome, "AI Gemini") {
                                    onDismiss()
                                    openGeminiAssistant()
                                },
                                Triple(Icons.Rounded.QrCodeScanner, "Quét QR") {
                                    onDismiss()
                                    openQrScannerWithPermission()
                                },
                                Triple(Icons.Rounded.Link, "Sửa liên kết") {
                                    onDismiss()
                                    repairAndOpenClipboardLink()
                                },
                                Triple(Icons.Rounded.Key, "Mật khẩu") {
                                    onDismiss()
                                    openPasswordVaultOverlay()
                                },
                                Triple(Icons.Rounded.PrivacyTip, "Quyền riêng tư") {
                                    onDismiss()
                                    openPrivacyDashboard()
                                },
                                Triple(Icons.Rounded.Speed, "Đo tốc độ mạng") {
                                    onDismiss()
                                    showSpeedTestSheet = true
                                }
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                toolActions.chunked(4).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowItems.forEach { (icon, label, action) ->
                                            HomeQuickAction(
                                                label = label,
                                                icon = icon,
                                                tint = CinemaColors.glassTintColor,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    triggerHaptic()
                                                    action()
                                                }
                                            )
                                        }
                                        repeat(4 - rowItems.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            val dohDiag = DoHResolverEngine.snapshot()
                            val docStartOk = EnginePlusStealthCore.isDocumentStartSupported()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CinemaColors.SurfaceHigh)
                                    .padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "Lõi XBrowser Engine+ v7.0",
                                    color = CinemaColors.Cyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "document_start: ${if (docStartOk) "Hoạt động" else "Chế độ tương thích"} • ExoPlayer Media3: Sẵn sàng",
                                    color = CinemaColors.TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "DoH (${dnsBoostProvider.label}): ${dohDiag.totalQueries} truy vấn • ${dohDiag.cacheHits} cache • ${dohDiag.dnsBlocked} chặn DNS",
                                    color = CinemaColors.TextSecondary,
                                    fontSize = 10.sp
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isDefaultBrowserState) CinemaColors.Emerald.copy(alpha = 0.12f)
                                        else CinemaColors.Cyan.copy(alpha = 0.12f)
                                    )
                                    .clickable { requestDefaultBrowserRole() }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Trình duyệt mặc định", color = CinemaColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = if (isDefaultBrowserState) "Đang mở mọi liên kết hệ thống" else "Đặt XBrowser làm trình duyệt chính",
                                        color = CinemaColors.TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                Text(
                                    text = if (isDefaultBrowserState) "Đã đặt" else "Đặt ›",
                                    color = if (isDefaultBrowserState) CinemaColors.Emerald else CinemaColors.Cyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Multi-thread Downloader Card
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CinemaColors.SurfaceHigh)
                                    .padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Tải siêu phân luồng", color = CinemaColors.Flame, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        DownloadThreadProfile.entries.forEach { prof ->
                                            val active = downloadThreadProfile == prof
                                            Text(
                                                text = "${prof.threads}L",
                                                color = if (active) CinemaColors.Flame else CinemaColors.TextMuted,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(7.dp))
                                                    .background(if (active) CinemaColors.Flame.copy(alpha = 0.18f) else CinemaColors.BgAmoled)
                                                    .clickable { downloadThreadProfile = prof }
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CinemaColors.BgAmoled)
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (quickDownloadUrl.isEmpty()) {
                                            Text("Dán link .mp4, .m3u8, .zip, .apk...", color = CinemaColors.TextMuted, fontSize = 12.sp)
                                        }
                                        BasicTextField(
                                            value = quickDownloadUrl,
                                            onValueChange = { quickDownloadUrl = it },
                                            singleLine = true,
                                            textStyle = TextStyle(color = CinemaColors.TextPrimary, fontSize = 12.sp),
                                            cursorBrush = SolidColor(CinemaColors.Flame),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    Text(
                                        text = "Dán",
                                        color = CinemaColors.Cyan,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clickable {
                                                val pasted = readClipboardText()
                                                if (pasted.isNotBlank()) quickDownloadUrl = pasted
                                            }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                    )
                                }
                                if (hyperDownloadState.active) {
                                    HyperDownloadProgressBanner(state = hyperDownloadState, onCancel = { cancelHyperDownload() })
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(CinemaColors.Flame.copy(alpha = 0.16f))
                                            .clickable {
                                                focusManager.clearFocus()
                                                startHyperDownload(activePageTab, quickDownloadUrl.trim(), toVault = false)
                                            }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("Tải (${downloadThreadProfile.threads}L)", color = CinemaColors.Flame, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(CinemaColors.Emerald.copy(alpha = 0.14f))
                                            .clickable {
                                                focusManager.clearFocus()
                                                startHyperDownload(activePageTab, quickDownloadUrl.trim(), toVault = true)
                                            }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("Kho ẩn", color = CinemaColors.Emerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(CinemaColors.BgAmoled)
                                            .clickable {
                                                onDismiss()
                                                showDownloadQueueSheet = true
                                            }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("📋 ${DownloadQueueManager.tasks.size}", color = CinemaColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Đính kèm thanh tải trên màn hình",
                                    subtitle = "Ghim cố định thanh tải nhanh trên thanh điều hướng",
                                    checked = pinnedDownloadBarEnabled
                                ) { enabled ->
                                    pinnedDownloadBarEnabled = enabled
                                    saveCommercialUiPrefs()
                                }
                            }

                            Text(
                                text = "VIDEO & HỆ THỐNG",
                                color = CinemaColors.TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CinemaColors.SurfaceHigh)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ShieldToggleRow(
                                    title = "Nút điều khiển nổi trên video",
                                    subtitle = "Hiện nút Tải nhanh, PiP và 2x góc khung video",
                                    checked = floatingVideoPinEnabled
                                ) { enabled ->
                                    floatingVideoPinEnabled = enabled
                                    saveCommercialUiPrefs()
                                    reinjectAddonsIntoActiveTab()
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "🎬 Luôn Hiện Thanh Video Turbo",
                                    subtitle = "Luôn hiển thị thanh điều khiển video trên trang web",
                                    checked = forceShowVideoDock
                                ) { enabled -> forceShowVideoDock = enabled }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "🎧 Phát Nền Khi Tắt Màn Hình",
                                    subtitle = "Giữ âm thanh/video chạy khi khóa màn hình",
                                    checked = backgroundPlayGlobal
                                ) { enabled ->
                                    backgroundPlayGlobal = enabled
                                    activePageTab.backgroundPlayEnabled = enabled
                                    activePageTab.webView?.evaluateJavascript(
                                        AdBlockEngine.buildBoostScript(strictTabLock, adBlockEnabled, activePageTab.sharpMode.level, backgroundPlayGlobal),
                                        null
                                    )
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Phụ đề song ngữ Trung – Việt Pro",
                                    subtitle = "${subtitleDisplayMode.label} • Pinyin, cỡ chữ ${subtitleFontSizePx}px & nạp .srt/.vtt",
                                    checked = bilingualSubtitlesEnabled
                                ) { enabled ->
                                    bilingualSubtitlesEnabled = enabled
                                    saveCommercialUiPrefs()
                                    applySubtitleConfigToTab(activePageTab, pushExternalCues = externalSubtitleCues.isNotEmpty())
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showShieldSheet = false
                                            showSubtitleSheet = true
                                        }
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Tùy chỉnh pinyin, cỡ chữ & nạp file .srt/.vtt", color = CinemaColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Mở ›", color = CinemaColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "📸 Lưu Ảnh Chụp Vào Kho Ẩn",
                                    subtitle = "Giấu kín ảnh chụp trong app (.nomedia)",
                                    checked = saveToPrivateVault
                                ) { enabled -> saveToPrivateVault = enabled }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Tự đóng băng tab nền",
                                    subtitle = "Giảm bộ nhớ dùng khi mở nhiều tab",
                                    checked = tabFreezerEnabled
                                ) { enabled ->
                                    tabFreezerEnabled = enabled
                                    saveCommercialUiPrefs()
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "Luôn mở trang máy tính (PC)",
                                    subtitle = "Mặc định dùng giao diện Chrome Desktop 1280px",
                                    checked = desktopModeGlobal
                                ) { enabled -> toggleGlobalDesktopMode(enabled) }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "📑 Khôi Phục Tab Khi Mở Lại App",
                                    subtitle = "Giữ các tab thường đang mở",
                                    checked = restoreTabsEnabled
                                ) { enabled ->
                                    restoreTabsEnabled = enabled
                                    saveCommercialUiPrefs()
                                    if (!enabled) BrowserDataStore.clearSessionTabs(this@MainActivity)
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                ShieldToggleRow(
                                    title = "🕘 Lưu Lịch Sử Tab Thường",
                                    subtitle = "Tab ẩn danh luôn không lưu lịch sử",
                                    checked = saveHistoryEnabled
                                ) { enabled ->
                                    saveHistoryEnabled = enabled
                                    saveCommercialUiPrefs()
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { cycleUserAgentProfile() }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("🎭 User-Agent", color = CinemaColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        Text(userAgentProfile.label, color = CinemaColors.TextSecondary, fontSize = 11.sp)
                                    }
                                    Text("${userAgentProfile.shortBadge} ›", color = CinemaColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { cycleSleepTimer() }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Hẹn giờ ngủ", color = CinemaColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            if (sleepRemainingSec > 0) "Còn ${formatDuration(sleepRemainingSec)}" else sleepTimerOption.label,
                                            color = CinemaColors.TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Text("Đổi ›", color = CinemaColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            // Update & Onboarding Footer Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(CinemaColors.SurfaceHigh)
                                        .clickable {
                                            showShieldSheet = false
                                            showUpdateSheet = true
                                        }
                                        .padding(vertical = 11.dp, horizontal = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "🔄 Cập nhật (v${AppUpdater.currentVersion(this@MainActivity)})",
                                        color = CinemaColors.Cyan,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(CinemaColors.SurfaceHigh)
                                        .clickable {
                                            showShieldSheet = false
                                            showOnboarding = true
                                        }
                                        .padding(vertical = 11.dp, horizontal = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "✨ Hướng dẫn",
                                        color = CinemaColors.TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }

    @Composable
    private fun TabSwitcherOverlay(onDismiss: () -> Unit) {
        var groupFilter by androidx.compose.runtime.remember { mutableStateOf<TabGroupColor?>(null) }
        val visibleTabs = if (groupFilter == null) tabs.toList() else tabs.filter { it.groupColor == groupFilter }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xAA000000))
                .clickable { onDismiss() }
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                CinemaColors.Surface,
                                CinemaColors.BgAmoled
                            )
                        )
                    )
                    .border(1.dp, CinemaColors.glassBorderBrush(), RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .clickable(enabled = false) {}
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quản lý tab (${tabs.size})",
                        color = CinemaColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(CinemaColors.SurfaceHigh)
                                .border(1.dp, CinemaColors.Cyan.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .clickable { freezeAllBackgroundTabsNow() }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text("❄️", fontSize = 12.sp)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(CinemaColors.Cyan.copy(alpha = 0.16f))
                                .border(1.dp, CinemaColors.Cyan, RoundedCornerShape(10.dp))
                                .clickable {
                                    createNewTab(incognito = false)
                                    onDismiss()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "+ Tab",
                                color = CinemaColors.Cyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(CinemaColors.Violet.copy(alpha = 0.18f))
                                .border(1.dp, CinemaColors.Violet, RoundedCornerShape(10.dp))
                                .clickable {
                                    createNewTab(incognito = true)
                                    onDismiss()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Ẩn danh",
                                color = CinemaColors.Violet,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        SheetCloseButton(onClick = onDismiss)
                    }
                }

                // Tab Group Filter Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val allSelected = groupFilter == null
                    Text(
                        text = "Tất cả (${tabs.size})",
                        color = if (allSelected) CinemaColors.Cyan else CinemaColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (allSelected) CinemaColors.Cyan.copy(alpha = 0.16f) else CinemaColors.BgAmoled)
                            .border(1.dp, if (allSelected) CinemaColors.Cyan else CinemaColors.Border, RoundedCornerShape(9.dp))
                            .clickable { groupFilter = null }
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                    TabGroupColor.entries.filter { it != TabGroupColor.NONE }.forEach { grp ->
                        val cnt = tabs.count { it.groupColor == grp }
                        val sel = groupFilter == grp
                        val col = Color(grp.colorHex)
                        Text(
                            text = "${grp.icon} ${grp.label}${if (cnt > 0) " ($cnt)" else ""}",
                            color = if (sel) col else CinemaColors.TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (sel) col.copy(alpha = 0.18f) else CinemaColors.BgAmoled)
                                .border(1.dp, if (sel) col else CinemaColors.Border, RoundedCornerShape(9.dp))
                                .clickable { groupFilter = if (sel) null else grp }
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }

                HorizontalDivider(color = CinemaColors.Border)

                // Material 3 Chrome-Style 2-Column Live-Thumbnail Tab Grid
                val gridRows = ((visibleTabs.size + 1) / 2).coerceAtLeast(1)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((gridRows * 164).coerceIn(170, 420).dp)
                ) {
                    items(visibleTabs, key = { it.id }) { tab ->
                        val isSelected = tab.id == activeTabId
                        val cardRadius = (CinemaColors.glassCornerDp - 4).coerceAtLeast(14).dp
                        val grpColor = Color(tab.groupColor.colorHex)
                        val thumb = TabThumbnailCache.get(tab.id)
                        val accent = when {
                            tab.groupColor != TabGroupColor.NONE -> grpColor
                            tab.isIncognito -> CinemaColors.Violet
                            isSelected -> CinemaColors.glassTintColor
                            else -> CinemaColors.Border
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(156.dp)
                                .clip(RoundedCornerShape(cardRadius))
                                .background(CinemaColors.glassCardBrush(elevated = isSelected))
                                .border(
                                    if (isSelected) 1.6.dp else 1.dp,
                                    CinemaColors.glassBorderBrush(accentOverride = if (isSelected || tab.isIncognito || tab.groupColor != TabGroupColor.NONE) accent else null),
                                    RoundedCornerShape(cardRadius)
                                )
                                .clickable {
                                    triggerHaptic()
                                    selectTabById(tab.id)
                                    onDismiss()
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = (if (tab.isFrozen) "❄️ " else "") + (if (tab.isIncognito) "🕵️ " else "") + tab.title.ifBlank { if (tab.isIncognito) "Ẩn danh" else "Tab Mới" },
                                    color = if (tab.isIncognito) CinemaColors.Violet else CinemaColors.TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(CinemaColors.Crimson.copy(alpha = 0.16f))
                                        .clickable { closeTab(tab.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("✕", color = CinemaColors.Crimson, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            // Live Page Thumbnail Preview Area
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(horizontal = 6.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CinemaColors.BgAmoled)
                            ) {
                                if (thumb != null && !tab.isHomePage && !tab.isIncognito) {
                                    Image(
                                        bitmap = thumb.asImageBitmap(),
                                        contentDescription = tab.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = when {
                                                tab.isIncognito -> "🕵️"
                                                tab.isHomePage -> "G"
                                                else -> "🌐"
                                            },
                                            color = if (tab.isIncognito) CinemaColors.Violet else CinemaColors.Cyan.copy(alpha = 0.65f),
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                if (tab.hasVideo) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xCC0A0E17))
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text("🎬 Video", color = CinemaColors.Emerald, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (tab.isHomePage) (if (tab.isIncognito) "Ẩn danh" else "Google")
                                    else AdBlockEngine.extractBaseDomain(tab.url).ifBlank { tab.url },
                                    color = CinemaColors.TextMuted,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = tab.groupColor.icon,
                                    color = grpColor,
                                    fontSize = 10.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(grpColor.copy(alpha = 0.14f))
                                        .clickable { tab.groupColor = tab.groupColor.next() }
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun UpdateCheckerOverlay(
        onDismiss: () -> Unit,
        onCheckNow: () -> Unit,
        onDownloadAndInstall: (ReleaseInfo) -> Unit,
        onOpenUrl: (String) -> Unit
    ) {
        val focusManager = LocalFocusManager.current
        val currentVer = AppUpdater.currentVersion(this@MainActivity)

        LaunchedEffect(Unit) {
            if (updateResult == null && !isCheckingUpdate) {
                onCheckNow()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xAA000000))
                .clickable { onDismiss() }
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                CinemaColors.Surface,
                                CinemaColors.BgAmoled
                            )
                        )
                    )
                    .border(1.dp, CinemaColors.glassBorderBrush(), RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .clickable(enabled = false) {}
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Kiểm tra cập nhật",
                            color = CinemaColors.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Phiên bản hiện tại: v$currentVer",
                            color = CinemaColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    SheetCloseButton(onClick = onDismiss)
                }

                HorizontalDivider(color = CinemaColors.Border)

                // Repo configuration row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(CinemaColors.BgAmoled)
                            .border(1.dp, CinemaColors.Border, RoundedCornerShape(11.dp))
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (updateRepoInput.isEmpty()) {
                            Text(
                                text = "owner/repo (vd: nguyenthanhmrt/XBrowser)",
                                color = CinemaColors.TextMuted,
                                fontSize = 12.sp
                            )
                        }
                        BasicTextField(
                            value = updateRepoInput,
                            onValueChange = { updateRepoInput = it },
                            singleLine = true,
                            textStyle = TextStyle(color = CinemaColors.TextPrimary, fontSize = 12.sp),
                            cursorBrush = SolidColor(CinemaColors.Cyan),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    AppUpdater.setRepo(this@MainActivity, updateRepoInput)
                                    updateRepoInput = AppUpdater.repo(this@MainActivity)
                                    onCheckNow()
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(CinemaColors.Cyan.copy(alpha = 0.16f))
                            .border(1.dp, CinemaColors.Cyan, RoundedCornerShape(11.dp))
                            .clickable {
                                focusManager.clearFocus()
                                AppUpdater.setRepo(this@MainActivity, updateRepoInput)
                                updateRepoInput = AppUpdater.repo(this@MainActivity)
                                onCheckNow()
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isCheckingUpdate) "Đang dò..." else "Kiểm tra",
                            color = CinemaColors.Cyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                ShieldToggleRow(
                    title = "Tự động kiểm tra khi mở ứng dụng",
                    subtitle = "Kiểm tra bản phát hành mới trên GitHub mỗi 6 giờ",
                    checked = autoUpdateEnabled
                ) { enabled ->
                    autoUpdateEnabled = enabled
                    AppUpdater.setAutoCheck(this@MainActivity, enabled)
                }

                // Result Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CinemaColors.BgAmoled)
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when {
                        isCheckingUpdate -> {
                            Text(
                                text = "⏳ Đang kết nối GitHub Releases (${AppUpdater.repo(this@MainActivity)})...",
                                color = CinemaColors.Cyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        updateResult is AppUpdater.CheckResult.UpdateAvailable -> {
                            val info = (updateResult as AppUpdater.CheckResult.UpdateAvailable).info
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🚀 ${info.name}",
                                    color = CinemaColors.Emerald,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (info.apkSize > 0L) {
                                    Text(
                                        text = String.format("%.1f MB", info.apkSize / (1024f * 1024f)),
                                        color = CinemaColors.TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            if (isDownloadingUpdate) {
                                val pct = if (downloadBytesTotal > 0L) {
                                    ((downloadBytesGot.toFloat() / downloadBytesTotal.toFloat()).coerceIn(0f, 1f))
                                } else 0.1f
                                LinearProgressIndicator(
                                    progress = { pct },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = CinemaColors.Emerald,
                                    trackColor = CinemaColors.Surface
                                )
                                Text(
                                    text = if (downloadBytesTotal > 0L) {
                                        "Đang tải: ${(pct * 100).toInt()}%"
                                    } else {
                                        "Đang tải APK (${downloadBytesGot / 1024} KB)..."
                                    },
                                    color = CinemaColors.Cyan,
                                    fontSize = 11.sp
                                )
                            }

                            updateDownloadError?.let { err ->
                                Text(
                                    text = "⚠️ $err",
                                    color = CinemaColors.Crimson,
                                    fontSize = 11.sp
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val localFile = downloadedApkFile
                                if (info.apkUrl.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(CinemaColors.Emerald.copy(alpha = 0.2f))
                                            .border(1.dp, CinemaColors.Emerald, RoundedCornerShape(11.dp))
                                            .clickable(enabled = !isDownloadingUpdate) {
                                                if (localFile != null && localFile.exists()) {
                                                    AppUpdater.installApk(this@MainActivity, localFile)
                                                } else {
                                                    onDownloadAndInstall(info)
                                                }
                                            }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = when {
                                                isDownloadingUpdate -> "Đang tải..."
                                                localFile != null && localFile.exists() -> "📦 Cài Đặt APK Ngay"
                                                else -> "⬇️ Tải & Cài Đặt APK"
                                            },
                                            color = CinemaColors.Emerald,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(CinemaColors.SurfaceHigh)
                                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(11.dp))
                                        .clickable { onOpenUrl(info.htmlUrl) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "GitHub",
                                        color = CinemaColors.TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        updateResult is AppUpdater.CheckResult.UpToDate -> {
                            val res = updateResult as AppUpdater.CheckResult.UpToDate
                            Text(
                                text = "✅ Bạn đang dùng phiên bản mới nhất (v${res.current}).",
                                color = CinemaColors.Emerald,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        updateResult is AppUpdater.CheckResult.Error -> {
                            val err = updateResult as AppUpdater.CheckResult.Error
                            Text(
                                text = "ℹ️ ${err.message}",
                                color = CinemaColors.Flame,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Kiểm tra lại",
                                    color = CinemaColors.Cyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CinemaColors.SurfaceHigh)
                                        .clickable { onCheckNow() }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                                Text(
                                    text = "Mở GitHub Releases",
                                    color = CinemaColors.TextPrimary,
                                    fontSize = 12.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CinemaColors.SurfaceHigh)
                                        .clickable { onOpenUrl(err.releasesUrl) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        else -> {
                            Text(
                                text = "Bấm \"Kiểm tra\" để dò phiên bản mới nhất trên GitHub.",
                                color = CinemaColors.TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun ShieldToggleRow(
        title: String,
        subtitle: String,
        checked: Boolean,
        enabled: Boolean = true,
        onCheckedChange: (Boolean) -> Unit
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    text = title,
                    color = if (enabled) CinemaColors.TextPrimary else CinemaColors.TextMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    color = if (enabled) CinemaColors.TextSecondary else CinemaColors.TextMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
            Switch(
                checked = checked && enabled,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = CinemaColors.Emerald,
                    uncheckedThumbColor = CinemaColors.TextSecondary,
                    uncheckedTrackColor = CinemaColors.BgAmoled
                )
            )
        }
    }

    @Composable
    private fun StatTile(
        title: String,
        value: String,
        accent: Color,
        modifier: Modifier = Modifier
    ) {
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(12.dp))
                .background(CinemaColors.BgAmoled)
                .border(1.dp, CinemaColors.Border, RoundedCornerShape(12.dp))
                .padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = accent,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = title,
                color = CinemaColors.TextMuted,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }

    @Composable
    private fun TurboControlButton(
        label: String,
        accent: Color = CinemaColors.TextPrimary,
        onClick: () -> Unit
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(CinemaColors.BgAmoled)
                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                .clickable { onClick() }
                .padding(horizontal = 11.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    @Composable
    private fun HudChip(
        label: String,
        color: Color = CinemaColors.TextPrimary,
        onClick: () -> Unit
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF1A2030))
                .clickable { onClick() }
                .padding(horizontal = 9.dp, vertical = 5.dp)
        )
    }

    @Composable
    private fun StreamSnifferOverlay(
        tab: BrowserTab,
        onDismiss: () -> Unit,
        onPopoutIframe: () -> Unit,
        onLaunchCinema: (String) -> Unit,
        onLaunchExoPlayer: (String) -> Unit,
        onCopyStream: (String) -> Unit,
        onDownloadStream: (String) -> Unit,
        onDownloadToVault: (String) -> Unit,
        onSelectQualityMode: (StreamQualityMode) -> Unit,
        onOpenDirect: (String) -> Unit
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xAA000000))
                .clickable { onDismiss() }
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                CinemaColors.Surface,
                                CinemaColors.BgAmoled
                            )
                        )
                    )
                    .border(1.dp, CinemaColors.glassBorderBrush(), RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .clickable(enabled = false) {}
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Nguồn video & bung iframe",
                            color = CinemaColors.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Bắt luồng .m3u8/.mp4 xuyên Iframe hoặc bung trình phát gốc",
                            color = CinemaColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    SheetCloseButton(onClick = onDismiss)
                }

                HorizontalDivider(color = CinemaColors.Border)

                // Detected Resolution Summary & Fast Quality Switcher
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .background(CinemaColors.BgAmoled)
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(13.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Độ phân giải phát hiện",
                            color = CinemaColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Đang phát: ${tab.activeResolution.ifBlank { "--" }}",
                            color = CinemaColors.Cyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (tab.qualityMode == StreamQualityMode.MAX_HD) CinemaColors.Crimson.copy(alpha = 0.22f)
                                    else CinemaColors.SurfaceHigh
                                )
                                .border(
                                    1.dp,
                                    if (tab.qualityMode == StreamQualityMode.MAX_HD) CinemaColors.Crimson else CinemaColors.Border,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectQualityMode(StreamQualityMode.MAX_HD) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🔥 Cao nhất (${tab.maxResolution.ifBlank { "HD" }})",
                                color = CinemaColors.TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (tab.qualityMode == StreamQualityMode.MIN_FAST) CinemaColors.Emerald.copy(alpha = 0.22f)
                                    else CinemaColors.SurfaceHigh
                                )
                                .border(
                                    1.dp,
                                    if (tab.qualityMode == StreamQualityMode.MIN_FAST) CinemaColors.Emerald else CinemaColors.Border,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectQualityMode(StreamQualityMode.MIN_FAST) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "⚡ Thấp nhất (${tab.minResolution.ifBlank { "SD" }})",
                                color = CinemaColors.Emerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Hyper-Threading Download Selector (32 / 64 / 128 Threads)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .background(CinemaColors.BgAmoled)
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(13.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🚀 Tải Siêu Phân Luồng (HTTP Range & HLS)",
                        color = CinemaColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DownloadThreadProfile.entries.forEach { profile ->
                            val selected = downloadThreadProfile == profile
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) CinemaColors.Flame.copy(alpha = 0.22f)
                                        else CinemaColors.SurfaceHigh
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) CinemaColors.Flame else CinemaColors.Border,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        downloadThreadProfile = profile
                                        showTransientStatus("Đã chọn ${profile.label}")
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${profile.threads} Luồng",
                                    color = if (selected) CinemaColors.Flame else CinemaColors.TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (hyperDownloadState.active) {
                        HyperDownloadProgressBanner(state = hyperDownloadState)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .background(CinemaColors.Cyan.copy(alpha = 0.16f))
                        .border(1.dp, CinemaColors.Cyan, RoundedCornerShape(13.dp))
                        .clickable { onPopoutIframe() }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🪟 Bung Khung Iframe Video Ra Toàn Trang",
                        color = CinemaColors.Cyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (tab.detectedStreams.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CinemaColors.BgAmoled)
                            .border(1.dp, CinemaColors.Border, RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Chưa bắt được luồng video nào.\nHãy bấm nút Phát (Play) trên trang web rồi mở lại bảng này!",
                            color = CinemaColors.TextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((tab.detectedStreams.size * 92).coerceIn(100, 320).dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(tab.detectedStreams, key = { it.url }) { stream ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(CinemaColors.BgAmoled)
                                    .border(1.dp, CinemaColors.Border, RoundedCornerShape(13.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stream.type,
                                        color = CinemaColors.Crimson,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = AdBlockEngine.extractBaseDomain(stream.url),
                                        color = CinemaColors.TextMuted,
                                        fontSize = 10.sp
                                    )
                                }
                                Text(
                                    text = stream.url,
                                    color = CinemaColors.TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(CinemaColors.Cyan.copy(alpha = 0.18f))
                                            .border(1.dp, CinemaColors.Cyan, RoundedCornerShape(9.dp))
                                            .clickable { onLaunchExoPlayer(stream.url) }
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "⚡ ExoPlayer",
                                            color = CinemaColors.Cyan,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(CinemaColors.Emerald.copy(alpha = 0.18f))
                                            .border(1.dp, CinemaColors.Emerald, RoundedCornerShape(9.dp))
                                            .clickable { onLaunchCinema(stream.url) }
                                            .padding(horizontal = 9.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "▶ Web",
                                            color = CinemaColors.Emerald,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(CinemaColors.Flame.copy(alpha = 0.18f))
                                            .border(1.dp, CinemaColors.Flame, RoundedCornerShape(9.dp))
                                            .clickable { onDownloadStream(stream.url) }
                                            .padding(horizontal = 9.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "⬇️ ${downloadThreadProfile.threads}L",
                                            color = CinemaColors.Flame,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(CinemaColors.Emerald.copy(alpha = 0.14f))
                                            .border(1.dp, CinemaColors.Emerald, RoundedCornerShape(9.dp))
                                            .clickable { onDownloadToVault(stream.url) }
                                            .padding(horizontal = 9.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "🔒 Ẩn",
                                            color = CinemaColors.Emerald,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(CinemaColors.SurfaceHigh)
                                            .border(1.dp, CinemaColors.Border, RoundedCornerShape(9.dp))
                                            .clickable { onCopyStream(stream.url) }
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "📋 Copy",
                                            color = CinemaColors.TextPrimary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(CinemaColors.SurfaceHigh)
                                            .border(1.dp, CinemaColors.Border, RoundedCornerShape(9.dp))
                                            .clickable { onOpenDirect(stream.url) }
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "↗ Mở",
                                            color = CinemaColors.Cyan,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun BossKeyStealthOverlay(onUnlock: () -> Unit) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7F9FC))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = { onUnlock() }
                        )
                    }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Báo Công Nghệ 24h",
                    color = Color(0xFF0F172A),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Tin mới • Khoa học",
                    color = Color(0xFF64748B),
                    fontSize = 12.sp
                )
            }

            HorizontalDivider(color = Color(0xFFE2E8F0))

            listOf(
                "Chuẩn Wi-Fi 7 mới cải thiện độ trễ truyền phát nội dung trực tuyến ra sao?",
                "So sánh hiệu năng chip di động tiến trình 3nm thế hệ 2026 trên tác vụ AI cục bộ",
                "Hướng dẫn tối ưu thời lượng pin và màn hình AMOLED khi xem nội dung độ phân giải cao",
                "Google cập nhật nhân bảo mật WebView hỗ trợ giải mã phần cứng AV1 tiết kiệm băng thông"
            ).forEachIndexed { idx, headline ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "CÔNG NGHỆ • ${idx + 1} giờ trước",
                        color = Color(0xFF2563EB),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = headline,
                        color = Color(0xFF1E293B),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Chạm đúp vào tiêu đề \"Báo Công Nghệ 24h\" hoặc bấm Quay lại để tiếp tục",
                color = Color(0xFF94A3B8),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    @Composable
    private fun PrivateVaultOverlay(
        onDismiss: () -> Unit,
        onPreviewItem: (VaultMediaItem) -> Unit
    ) {
        var vaultFilter by androidx.compose.runtime.remember { mutableIntStateOf(0) } // 0=all, 1=pdf, 2=image, 3=video, 4=file
        var pinInput by androidx.compose.runtime.remember { mutableStateOf("") }
        var showPinSetup by androidx.compose.runtime.remember { mutableStateOf(false) }
        var newPinText by androidx.compose.runtime.remember { mutableStateOf("") }
        var editingItem by androidx.compose.runtime.remember { mutableStateOf<VaultMediaItem?>(null) }
        var renameText by androidx.compose.runtime.remember { mutableStateOf("") }
        var showWipeConfirm by androidx.compose.runtime.remember { mutableStateOf(false) }

        val savedPin = PrivateVaultManager.getVaultPin(this@MainActivity)
        val needsPinSetup = !vaultUnlocked && savedPin.isEmpty()
        val filteredVault = vaultItems.filter {
            when (vaultFilter) {
                1 -> it.kind == VaultFileKind.PDF
                2 -> it.kind == VaultFileKind.IMAGE
                3 -> it.kind == VaultFileKind.VIDEO
                4 -> it.kind == VaultFileKind.TEXT || it.kind == VaultFileKind.AUDIO || it.kind == VaultFileKind.ARCHIVE || it.kind == VaultFileKind.OTHER
                else -> true
            }
        }
        val totalSize = PrivateVaultManager.totalVaultSizeBytes(this@MainActivity)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xAA000000))
                .clickable { onDismiss() }
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                CinemaColors.Surface,
                                CinemaColors.BgAmoled
                            )
                        )
                    )
                    .border(1.dp, CinemaColors.glassBorderBrush(), RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .clickable(enabled = false) {}
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SheetHeader(
                    title = "Kho ẩn (${vaultItems.size} tệp • ${formatByteSize(totalSize)})",
                    subtitle = "Mở trực tiếp PDF, ảnh, video, tài liệu và tệp tin",
                    icon = Icons.Rounded.Lock,
                    onClose = onDismiss
                )

                HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.5f))

                if (!vaultUnlocked) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(CinemaColors.SurfaceHigh)
                            .border(1.dp, CinemaColors.Border, RoundedCornerShape(18.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(CinemaColors.Emerald.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = CinemaColors.Emerald,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = if (needsPinSetup) "Đặt mã PIN cho Kho ẩn" else "Mở khoá Kho ẩn",
                            color = CinemaColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (needsPinSetup) {
                                "Lần đầu mở Kho ẩn cần đặt mã PIN 4 số hoặc dùng vân tay để bảo vệ tệp."
                            } else {
                                "Nhập mã PIN 4 số hoặc xác thực vân tay/khuôn mặt."
                            },
                            color = CinemaColors.TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            textAlign = TextAlign.Center
                        )
                        if (BiometricAuthHelper.isBiometricAvailable(this@MainActivity)) {
                            SecondaryActionButton(
                                text = "Dùng vân tay / khuôn mặt",
                                icon = Icons.Rounded.LockOpen,
                                onClick = {
                                    BiometricAuthHelper.authenticate(
                                        activity = this@MainActivity,
                                        title = "Mở Kho ẩn XBrowser",
                                        subtitle = "Xác thực vân tay hoặc khuôn mặt",
                                        onSuccess = {
                                            if (needsPinSetup) {
                                                biometricVaultEnabled = true
                                                saveCommercialUiPrefs()
                                                showTransientStatus("Đã bật mở khoá Kho ẩn bằng sinh trắc học")
                                            }
                                            vaultUnlocked = true
                                        },
                                        onError = { msg -> showTransientStatus(msg) }
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            repeat(4) { idx ->
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CinemaColors.Surface)
                                        .border(
                                            1.dp,
                                            if (idx < pinInput.length) CinemaColors.Emerald else CinemaColors.Border,
                                            RoundedCornerShape(10.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (idx < pinInput.length) "●" else "",
                                        color = CinemaColors.Emerald,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("C", "0", "⌫"))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rows.forEach { r ->
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    r.forEach { key ->
                                        Box(
                                            modifier = Modifier
                                                .size(width = 68.dp, height = 44.dp)
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(CinemaColors.Surface)
                                                .border(1.dp, CinemaColors.Border, RoundedCornerShape(11.dp))
                                                .clickable {
                                                    when (key) {
                                                        "C" -> pinInput = ""
                                                        "⌫" -> if (pinInput.isNotEmpty()) pinInput = pinInput.dropLast(1)
                                                        else -> if (pinInput.length < 4) {
                                                            pinInput += key
                                                            if (pinInput.length == 4) {
                                                                if (needsPinSetup) {
                                                                    PrivateVaultManager.setVaultPin(this@MainActivity, pinInput)
                                                                    pinInput = ""
                                                                    vaultUnlocked = true
                                                                    showTransientStatus("Đã đặt mã PIN cho Kho ẩn")
                                                                } else if (PrivateVaultManager.verifyVaultPin(this@MainActivity, pinInput)) {
                                                                    vaultUnlocked = true
                                                                    pinInput = ""
                                                                } else {
                                                                    pinInput = ""
                                                                    showTransientStatus("Sai mã PIN Kho ẩn")
                                                                }
                                                            }
                                                        }
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = key, color = CinemaColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PrimaryActionButton(
                            text = "Thêm tệp",
                            icon = Icons.Rounded.Add,
                            onClick = { vaultImportLauncher.launch(arrayOf("*/*")) },
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryActionButton(
                            text = if (savedPin.isEmpty()) "Đặt PIN" else "Đổi PIN",
                            icon = Icons.Rounded.Lock,
                            onClick = { showPinSetup = !showPinSetup },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CinemaColors.SurfaceHigh)
                            .border(1.dp, CinemaColors.Border, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Mã hoá tệp",
                                color = CinemaColors.TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Mã hoá tệp trong Kho ẩn bằng khoá của thiết bị",
                                color = CinemaColors.TextSecondary,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                        Switch(
                            checked = vaultAes256Enabled,
                            onCheckedChange = { enabled ->
                                vaultAes256Enabled = enabled
                                VaultCryptoEngine.setVaultEncryptionEnabled(this@MainActivity, enabled)
                                if (enabled) {
                                    lifecycleScope.launch {
                                        val encrypted = PrivateVaultManager.encryptAllVaultItems(this@MainActivity)
                                        refreshVaultItems()
                                        showTransientStatus("Đã bật mã hoá tệp, mã hoá $encrypted tệp")
                                    }
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = CinemaColors.Cyan,
                                uncheckedThumbColor = CinemaColors.TextSecondary,
                                uncheckedTrackColor = CinemaColors.BgAmoled
                            )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            0 to "Tất cả",
                            1 to "PDF",
                            2 to "Ảnh",
                            3 to "Video",
                            4 to "Tệp"
                        ).forEach { (idx, label) ->
                            val active = vaultFilter == idx
                            Text(
                                text = label,
                                color = if (active) CinemaColors.TextPrimary else CinemaColors.TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) CinemaColors.glassTintColor.copy(alpha = 0.22f) else CinemaColors.SurfaceHigh)
                                    .border(1.dp, if (active) CinemaColors.glassTintColor.copy(alpha = 0.5f) else CinemaColors.Border, RoundedCornerShape(12.dp))
                                    .clickable { vaultFilter = idx }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                    if (showPinSetup) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(11.dp))
                                .background(CinemaColors.BgAmoled)
                                .border(1.dp, CinemaColors.Gold.copy(alpha = 0.5f), RoundedCornerShape(11.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CinemaColors.SurfaceHigh)
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (newPinText.isEmpty()) Text("Nhập 4 số (trống để gỡ PIN)", color = CinemaColors.TextMuted, fontSize = 11.sp)
                                BasicTextField(
                                    value = newPinText,
                                    onValueChange = { newPinText = it.filter { c -> c.isDigit() }.take(4) },
                                    singleLine = true,
                                    textStyle = TextStyle(color = CinemaColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                    cursorBrush = SolidColor(CinemaColors.Gold),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Text(
                                text = "Lưu PIN",
                                color = CinemaColors.Emerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CinemaColors.Emerald.copy(alpha = 0.16f))
                                    .clickable {
                                        PrivateVaultManager.setVaultPin(this@MainActivity, newPinText)
                                        showPinSetup = false
                                        showTransientStatus(
                                            if (newPinText.length == 4) "🔑 Đã bật khóa PIN 4 số cho Kho Ẩn"
                                            else "🔓 Đã gỡ khóa PIN Kho Ẩn"
                                        )
                                        newPinText = ""
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    editingItem?.let { targetItem ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(11.dp))
                                .background(CinemaColors.BgAmoled)
                                .border(1.dp, CinemaColors.Cyan, RoundedCornerShape(11.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CinemaColors.SurfaceHigh)
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                BasicTextField(
                                    value = renameText,
                                    onValueChange = { renameText = it },
                                    singleLine = true,
                                    textStyle = TextStyle(color = CinemaColors.TextPrimary, fontSize = 12.sp),
                                    cursorBrush = SolidColor(CinemaColors.Cyan),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Text(
                                text = "Đổi tên",
                                color = CinemaColors.Cyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable {
                                        if (PrivateVaultManager.renameItem(targetItem, renameText)) {
                                            refreshVaultItems()
                                            showTransientStatus("Đã đổi tên tệp")
                                        } else {
                                            showTransientStatus("Tên không hợp lệ hoặc bị trùng")
                                        }
                                        editingItem = null
                                    }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                            Text(
                                text = "Hủy",
                                color = CinemaColors.TextMuted,
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .clickable { editingItem = null }
                                    .padding(horizontal = 4.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (filteredVault.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CinemaColors.BgAmoled)
                                .border(1.dp, CinemaColors.Border, RoundedCornerShape(12.dp))
                                .padding(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Không có tệp nào trong mục này.\nBấm \"Thêm tệp\" hoặc tải từ web vào Kho ẩn để xem trực tiếp tại đây.",
                                color = CinemaColors.TextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((filteredVault.size * 76).coerceIn(90, 320).dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredVault, key = { it.file.absolutePath }) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(CinemaColors.BgAmoled)
                                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(13.dp))
                                        .clickable { onPreviewItem(item) }
                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val kindIcon = when (item.kind) {
                                        VaultFileKind.PDF -> Icons.Rounded.PictureAsPdf
                                        VaultFileKind.IMAGE -> Icons.Rounded.CameraAlt
                                        VaultFileKind.VIDEO -> Icons.Rounded.PlayArrow
                                        VaultFileKind.AUDIO -> Icons.Rounded.VolumeUp
                                        VaultFileKind.TEXT -> Icons.Rounded.MenuBook
                                        VaultFileKind.ARCHIVE, VaultFileKind.OTHER -> Icons.Rounded.Download
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(CinemaColors.SurfaceHigh),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = kindIcon,
                                            contentDescription = item.kind.label,
                                            tint = CinemaColors.glassTintColor,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            color = CinemaColors.TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${item.kind.label}${if (item.isEncrypted) " • Đã mã hoá" else ""} • ${formatByteSize(item.sizeBytes)}",
                                            color = CinemaColors.TextSecondary,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(CinemaColors.SurfaceHigh)
                                            .clickable {
                                                editingItem = item
                                                renameText = item.name.substringBeforeLast('.')
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Đổi tên ${item.name}",
                                            tint = CinemaColors.TextSecondary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(CinemaColors.SurfaceHigh)
                                            .clickable {
                                                val ok = PrivateVaultManager.exportToDownloads(this@MainActivity, item)
                                                showTransientStatus(
                                                    if (ok) "Đã xuất ra Thư viện / Download/XBrowserTurbo"
                                                    else "Không thể xuất tệp"
                                                )
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Download,
                                            contentDescription = "Xuất ${item.name}",
                                            tint = CinemaColors.Cyan,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(CinemaColors.Crimson.copy(alpha = 0.14f))
                                            .clickable {
                                                PrivateVaultManager.deleteItem(item)
                                                refreshVaultItems()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Xoá ${item.name}",
                                            tint = CinemaColors.Crimson,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }

                        SecondaryActionButton(
                            text = "Xoá toàn bộ Kho ẩn",
                            icon = Icons.Rounded.DeleteOutline,
                            onClick = { showWipeConfirm = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (showWipeConfirm) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xCC040812))
                        .clickable { showWipeConfirm = false },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 22.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(CinemaColors.Surface)
                            .border(1.dp, CinemaColors.Crimson.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                            .clickable(enabled = false) {}
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Xoá toàn bộ Kho ẩn?",
                            color = CinemaColors.TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Xoá vĩnh viễn tất cả tệp đã lưu trong Kho ẩn. Không thể hoàn tác.",
                            color = CinemaColors.TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SecondaryActionButton(
                                text = "Hủy",
                                onClick = { showWipeConfirm = false },
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF991B1B))
                                    .clickable {
                                        showWipeConfirm = false
                                        PrivateVaultManager.wipeVault(this@MainActivity)
                                        refreshVaultItems()
                                        showTransientStatus("Đã xoá sạch toàn bộ Kho ẩn")
                                    }
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Xoá hết",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun VaultMediaPlayerOverlay(
        item: VaultMediaItem,
        onClose: () -> Unit
    ) {
        var isMirrored by androidx.compose.runtime.remember { mutableStateOf(false) }
        var speedRate by androidx.compose.runtime.remember { mutableFloatStateOf(1.0f) }
        var videoViewRef by androidx.compose.runtime.remember { mutableStateOf<VideoView?>(null) }
        var mediaPlayerRef by androidx.compose.runtime.remember { mutableStateOf<MediaPlayer?>(null) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (item.isVideo) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            val mc = MediaController(ctx)
                            mc.setAnchorView(this)
                            setMediaController(mc)
                            setVideoPath(item.file.absolutePath)
                            setOnPreparedListener { mp ->
                                mp.isLooping = true
                                mediaPlayerRef = mp
                                runCatching {
                                    mp.playbackParams = PlaybackParams().setSpeed(speedRate)
                                }
                                start()
                            }
                            videoViewRef = this
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { scaleX = if (isMirrored) -1f else 1f }
                )
            } else {
                val bmp = androidx.compose.runtime.remember(item.file.absolutePath) {
                    BitmapFactory.decodeFile(item.file.absolutePath)
                }
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = item.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { scaleX = if (isMirrored) -1f else 1f }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(Color(0x9906070B))
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.name,
                    color = CinemaColors.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (item.isVideo) {
                        Text(
                            text = "-10s",
                            color = CinemaColors.TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CinemaColors.Surface)
                                .clickable {
                                    videoViewRef?.let { vv -> vv.seekTo((vv.currentPosition - 10_000).coerceAtLeast(0)) }
                                }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                        Text(
                            text = "+10s",
                            color = CinemaColors.TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CinemaColors.Surface)
                                .clickable {
                                    videoViewRef?.let { vv -> vv.seekTo(vv.currentPosition + 10_000) }
                                }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                        Text(
                            text = "${formatSpeed(speedRate)}x",
                            color = CinemaColors.Cyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CinemaColors.Surface)
                                .clickable {
                                    speedRate = when (speedRate) {
                                        1.0f -> 1.5f
                                        1.5f -> 2.0f
                                        else -> 1.0f
                                    }
                                    mediaPlayerRef?.let { mp ->
                                        runCatching { mp.playbackParams = PlaybackParams().setSpeed(speedRate) }
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = if (isMirrored) "🪞 Lật" else "🪞",
                        color = if (isMirrored) CinemaColors.Cyan else CinemaColors.TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CinemaColors.Surface)
                            .clickable { isMirrored = !isMirrored }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                    Text(
                        text = "✕ Đóng",
                        color = CinemaColors.Crimson,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CinemaColors.Surface)
                            .clickable { onClose() }
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }

    @Composable
    private fun ThemeAndAddonsOverlay(
        onDismiss: () -> Unit,
        onOpenChromeStore: () -> Unit,
        onToggleReaderMode: () -> Unit
    ) {
        var addonInput by androidx.compose.runtime.remember { mutableStateOf("") }
        val focusManager = LocalFocusManager.current

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xAA000000))
                .clickable { onDismiss() }
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(top = 48.dp)
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                CinemaColors.Surface,
                                CinemaColors.BgAmoled
                            )
                        )
                    )
                    .border(1.dp, CinemaColors.glassBorderBrush(), RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .clickable(enabled = false) {}
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Giao diện & tiện ích",
                        color = CinemaColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    SheetCloseButton(onClick = onDismiss)
                }

                HorizontalDivider(color = CinemaColors.Border)

                // Theme Presets
                Text(
                    text = "TÙY CHỌN GIAO DIỆN",
                    color = CinemaColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppThemePreset.entries.forEach { preset ->
                        val selected = appThemePreset == preset
                        val swatchColor = when (preset) {
                            AppThemePreset.LIQUID_GLASS_DARK -> Color(0xFF38BDF8)
                            AppThemePreset.LIQUID_GLASS_LIGHT -> Color(0xFF1A73E8)
                            AppThemePreset.AMOLED_CYBER -> Color(0xFF00E5FF)
                            AppThemePreset.CRIMSON_PRO -> Color(0xFFFB542B)
                            AppThemePreset.EMERALD_PRO -> Color(0xFF18E070)
                            AppThemePreset.OCEAN_GLASS -> Color(0xFF38BDF8)
                            AppThemePreset.DAYLIGHT_PRO -> Color(0xFFE11D48)
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) swatchColor.copy(alpha = 0.16f)
                                    else CinemaColors.BgAmoled
                                )
                                .border(
                                    1.dp,
                                    if (selected) swatchColor else CinemaColors.Border,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { applyThemePreset(preset) }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                            )
                            Text(
                                text = preset.label,
                                color = if (selected) CinemaColors.TextPrimary else CinemaColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                HorizontalDivider(color = CinemaColors.Border)

                // Web & Video Utilities
                Text(
                    text = "TIỆN ÍCH TRÌNH PHÁT & HIỂN THỊ",
                    color = CinemaColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                ShieldToggleRow(
                    title = "📌 Thanh Ghim Video Nổi",
                    subtitle = "Hiển thị thanh Tải / PiP / 2x ngay góc video đang phát",
                    checked = floatingVideoPinEnabled
                ) { enabled ->
                    floatingVideoPinEnabled = enabled
                    saveCommercialUiPrefs()
                    reinjectAddonsIntoActiveTab()
                }

                ShieldToggleRow(
                    title = "🌙 Nền Tối Website",
                    subtitle = "Chuyển giao diện web sáng sang nền tối dịu mắt, giữ nguyên màu video",
                    checked = webNightModeEnabled
                ) { enabled ->
                    webNightModeEnabled = enabled
                    saveCommercialUiPrefs()
                    reinjectAddonsIntoActiveTab()
                }

                ShieldToggleRow(
                    title = "🔒 Tự Nâng Cấp HTTPS",
                    subtitle = "Tự động chuyển kết nối HTTP không an toàn sang HTTPS",
                    checked = autoHttpsUpgradeEnabled
                ) { enabled ->
                    autoHttpsUpgradeEnabled = enabled
                    saveCommercialUiPrefs()
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CinemaColors.BgAmoled)
                        .border(1.dp, CinemaColors.Cyan.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .clickable { onToggleReaderMode() }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📖 Bật / Tắt Chế Độ Đọc Sạch Trang Hiện Tại",
                        color = CinemaColors.Cyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                HorizontalDivider(color = CinemaColors.Border)

                // Chrome Extensions Installer (.crx / Web Store / UserScript)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🧩 CÀI ADD-ON GOOGLE CHROME (.CRX)",
                        color = CinemaColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "🌐 Mở Chrome Web Store ›",
                        color = CinemaColors.Emerald,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { onOpenChromeStore() }
                            .padding(4.dp)
                    )
                }

                Text(
                    text = "Dùng chung Add-on trên mọi tab (Thường, Ẩn danh & Trang máy tính). Mở Chrome Web Store tự động bật chế độ PC để cài 1 chạm.",
                    color = CinemaColors.TextSecondary,
                    fontSize = 10.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaColors.BgAmoled)
                            .border(1.dp, CinemaColors.Cyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .clickable(enabled = !isInstallingAddon) {
                                addonFilePickerLauncher.launch(arrayOf("*/*"))
                            }
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📂 Cài .crx/.zip",
                            color = CinemaColors.Cyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaColors.BgAmoled)
                            .border(1.dp, CinemaColors.Violet.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .clickable { exportChromeAddonsBundle() }
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📤 Chép bộ Add-on",
                            color = CinemaColors.Violet,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaColors.BgAmoled)
                            .border(1.dp, CinemaColors.Emerald.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .clickable(enabled = !isInstallingAddon) { importChromeAddonsBundleFromClipboard() }
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📥 Nhập đồng bộ",
                            color = CinemaColors.Emerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(CinemaColors.BgAmoled)
                            .border(1.dp, CinemaColors.Border, RoundedCornerShape(11.dp))
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (addonInput.isEmpty()) {
                            Text(
                                text = "Dán link Chrome Web Store, ID (32 ký tự) hoặc .crx/.user.js",
                                color = CinemaColors.TextMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = addonInput,
                            onValueChange = { addonInput = it },
                            singleLine = true,
                            textStyle = TextStyle(color = CinemaColors.TextPrimary, fontSize = 12.sp),
                            cursorBrush = SolidColor(CinemaColors.Cyan),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(CinemaColors.Emerald.copy(alpha = 0.18f))
                            .border(1.dp, CinemaColors.Emerald, RoundedCornerShape(11.dp))
                            .clickable(enabled = !isInstallingAddon) {
                                focusManager.clearFocus()
                                val raw = addonInput.ifBlank { readClipboardText() }
                                installChromeAddon(raw)
                                addonInput = ""
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isInstallingAddon) "Đang cài..." else "Cài đặt",
                            color = CinemaColors.Emerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    installedAddons.forEach { addon ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(13.dp))
                                .background(CinemaColors.BgAmoled)
                                .border(1.dp, CinemaColors.Border, RoundedCornerShape(13.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = addon.name,
                                        color = CinemaColors.TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Text(
                                        text = if (addon.isBuiltIn) "SẴN" else "CRX",
                                        color = if (addon.isBuiltIn) CinemaColors.Cyan else CinemaColors.Gold,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(CinemaColors.SurfaceHigh)
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = addon.description,
                                    color = CinemaColors.TextSecondary,
                                    fontSize = 10.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!addon.isBuiltIn) {
                                Text(
                                    text = "✕",
                                    color = CinemaColors.Crimson,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(CinemaColors.Crimson.copy(alpha = 0.16f))
                                        .clickable {
                                            ChromeAddonManager.removeAddon(this@MainActivity, addon.id)
                                            refreshInstalledAddons()
                                        }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                            Switch(
                                checked = addon.enabled,
                                onCheckedChange = { checked ->
                                    ChromeAddonManager.toggleAddon(this@MainActivity, addon.id, checked)
                                    refreshInstalledAddons()
                                    reinjectAddonsIntoActiveTab()
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = CinemaColors.Emerald,
                                    uncheckedThumbColor = CinemaColors.TextSecondary,
                                    uncheckedTrackColor = CinemaColors.SurfaceHigh
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun NavActionItem(
        symbol: String,
        label: String,
        enabled: Boolean,
        highlighted: Boolean = false,
        onClick: () -> Unit
    ) {
        val tint = when {
            !enabled -> CinemaColors.TextMuted.copy(alpha = 0.4f)
            highlighted -> CinemaColors.Cyan
            else -> CinemaColors.TextPrimary
        }
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = enabled) { onClick() }
                .padding(horizontal = 10.dp, vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = symbol,
                color = tint,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                color = tint,
                fontSize = 9.sp
            )
        }
    }

    @Composable
    private fun HyperDownloadProgressBanner(
        state: HyperDownloadState,
        onCancel: (() -> Unit)? = { cancelHyperDownload() },
        modifier: Modifier = Modifier
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CinemaColors.BgAmoled)
                .border(1.dp, CinemaColors.Flame.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🚀 ${state.activeThreads}L • ${state.targetLabel}: ${state.fileName}",
                    color = CinemaColors.TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 6.dp)
                )
                Text(
                    text = "${state.progressPercent}% • ${formatTransferSpeed(state.speedBytesPerSec)}",
                    color = CinemaColors.Flame,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                if (onCancel != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "✕ Hủy",
                        color = CinemaColors.Crimson,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CinemaColors.Crimson.copy(alpha = 0.16f))
                            .clickable { onCancel() }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { (state.progressPercent / 100f).coerceIn(0.02f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = CinemaColors.Flame,
                trackColor = CinemaColors.SurfaceHigh
            )
            if (state.totalBytes > 0L) {
                Text(
                    text = "${formatByteSize(state.downloadedBytes)} / ${formatByteSize(state.totalBytes)}",
                    color = CinemaColors.TextMuted,
                    fontSize = 10.sp
                )
            }
        }
    }

    private fun formatTransferSpeed(bytesPerSec: Long): String {
        return when {
            bytesPerSec >= 1024L * 1024L -> String.format("%.1f MB/s", bytesPerSec / (1024f * 1024f))
            bytesPerSec >= 1024L -> "${bytesPerSec / 1024L} KB/s"
            else -> "$bytesPerSec B/s"
        }
    }

    private fun formatByteSize(bytes: Long): String {
        return when {
            bytes >= 1024L * 1024L -> String.format("%.1f MB", bytes / (1024f * 1024f))
            bytes >= 1024L -> "${bytes / 1024L} KB"
            else -> "$bytes B"
        }
    }

    private fun formatSpeed(speed: Float): String {
        return if (speed % 1.0f == 0f) {
            speed.toInt().toString()
        } else {
            speed.toString().trimEnd('0').trimEnd('.')
        }
    }

    private fun formatZoom(scale: Float): String {
        return String.format("%.1f", scale.coerceIn(1.0f, 8.0f))
    }

    private fun formatDuration(totalSec: Int): String {
        val sec = totalSec.coerceAtLeast(0)
        val hours = sec / 3600
        val minutes = (sec % 3600) / 60
        val seconds = sec % 60
        return if (hours > 0) {
            String.format("%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }

    private class ZoomableFullscreenFrameLayout(
        context: Context,
        private val onZoomChanged: (Float) -> Unit,
        private val onBrightnessSwipe: (Float) -> Unit,
        private val onVolumeSwipe: (Float) -> Unit,
        private val onHorizontalSeekSwipe: (Int, Boolean) -> Unit,
        private val onHoldSpeed2x: (Boolean) -> Unit
    ) : FrameLayout(context) {

        var isTouchLocked = false
        private var mirrored = false
        private var targetView: View? = null
        private var currentScale = 1.0f
        private var tx = 0f
        private var ty = 0f
        private var lastX = 0f
        private var lastY = 0f
        private var downX = 0f
        private var downY = 0f
        private var lastFocusX = 0f
        private var lastFocusY = 0f
        private var reticleX = 0f
        private var reticleY = 0f
        private var showReticle = false
        private var isIntercepting = false
        private var swipeAxisMode = 0 // 0=none, 1=brightness(left), 2=volume(right), 3=seek(horizontal)
        private var pendingSeekSec = 0
        private var holding2x = false
        private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop

        private val hold2xRunnable = Runnable {
            if (!isIntercepting && currentScale <= 1.05f && swipeAxisMode == 0) {
                holding2x = true
                onHoldSpeed2x(true)
            }
        }

        private val reticleHideRunnable = Runnable {
            showReticle = false
            invalidate()
        }

        private val reticleRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#00E5FF")
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }

        private val reticleGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#3300E5FF")
            style = Paint.Style.FILL
        }

        private val reticleBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#E606070B")
            style = Paint.Style.FILL
        }

        private val reticleTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#00E5FF")
            textSize = 32f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }

        private val reticleBadgeRect = RectF()

        private val scaleDetector = ScaleGestureDetector(
            context,
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
                    lastFocusX = detector.focusX
                    lastFocusY = detector.focusY
                    reticleX = detector.focusX
                    reticleY = detector.focusY
                    removeCallbacks(reticleHideRunnable)
                    showReticle = true
                    invalidate()
                    return true
                }

                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    val prevScale = currentScale
                    val nextScale = (prevScale * detector.scaleFactor).coerceIn(1.0f, 8.0f)
                    val ratio = if (prevScale > 0f) nextScale / prevScale else 1.0f
                    val cx = width / 2f
                    val cy = height / 2f
                    val fx = detector.focusX - cx
                    val fy = detector.focusY - cy
                    val prevFx = lastFocusX - cx
                    val prevFy = lastFocusY - cy

                    tx = fx - ratio * (prevFx - tx)
                    ty = fy - ratio * (prevFy - ty)
                    currentScale = nextScale

                    lastFocusX = detector.focusX
                    lastFocusY = detector.focusY
                    reticleX = detector.focusX
                    reticleY = detector.focusY
                    showReticle = true
                    applyTransform()
                    invalidate()
                    return true
                }

                override fun onScaleEnd(detector: ScaleGestureDetector) {
                    postDelayed(reticleHideRunnable, 850)
                }
            }
        )

        private val gestureDetector = GestureDetector(
            context,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onDoubleTap(e: MotionEvent): Boolean {
                    if (currentScale > 1.05f) {
                        currentScale = 1.0f
                        tx = 0f
                        ty = 0f
                    } else {
                        val cx = width / 2f
                        val cy = height / 2f
                        currentScale = 2.5f
                        tx = -1.5f * (e.x - cx)
                        ty = -1.5f * (e.y - cy)
                    }
                    reticleX = e.x
                    reticleY = e.y
                    removeCallbacks(reticleHideRunnable)
                    showReticle = true
                    postDelayed(reticleHideRunnable, 850)
                    applyTransform()
                    invalidate()
                    return true
                }
            }
        )

        fun setTarget(view: View) {
            targetView = view
            removeAllViews()
            addView(
                view,
                LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
            currentScale = 1.0f
            tx = 0f
            ty = 0f
            showReticle = false
            applyTransform()
        }

        fun setZoom(scale: Float) {
            currentScale = scale.coerceIn(1.0f, 8.0f)
            if (currentScale <= 1.02f) {
                currentScale = 1.0f
                tx = 0f
                ty = 0f
            }
            applyTransform()
            invalidate()
        }

        fun setMirrored(mirror: Boolean) {
            mirrored = mirror
            applyTransform()
        }

        private fun applyTransform() {
            val view = targetView ?: return
            if (currentScale <= 1.02f) {
                currentScale = 1.0f
                tx = 0f
                ty = 0f
            } else {
                val maxTx = (width * (currentScale - 1f)) / 2f
                val maxTy = (height * (currentScale - 1f)) / 2f
                tx = tx.coerceIn(-maxTx, maxTx)
                ty = ty.coerceIn(-maxTy, maxTy)
            }
            view.pivotX = width / 2f
            view.pivotY = height / 2f
            view.scaleX = if (mirrored) -currentScale else currentScale
            view.scaleY = currentScale
            view.translationX = tx
            view.translationY = ty
            onZoomChanged(currentScale)
        }

        override fun dispatchDraw(canvas: Canvas) {
            super.dispatchDraw(canvas)
            if (showReticle) {
                val r = 54f
                canvas.drawCircle(reticleX, reticleY, r, reticleGlowPaint)
                canvas.drawCircle(reticleX, reticleY, r, reticleRingPaint)
                canvas.drawLine(reticleX - 24f, reticleY, reticleX + 24f, reticleY, reticleRingPaint)
                canvas.drawLine(reticleX, reticleY - 24f, reticleX, reticleY + 24f, reticleRingPaint)

                val label = String.format("%.1fx", currentScale)
                val badgeTop = (reticleY - r - 48f).coerceAtLeast(12f)
                reticleBadgeRect.set(reticleX - 54f, badgeTop, reticleX + 54f, badgeTop + 38f)
                canvas.drawRoundRect(reticleBadgeRect, 18f, 18f, reticleBadgePaint)
                canvas.drawRoundRect(reticleBadgeRect, 18f, 18f, reticleRingPaint)
                canvas.drawText(label, reticleX, badgeTop + 29f, reticleTextPaint)
            }
        }

        override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
            if (isTouchLocked) return true
            if (!isIntercepting) {
                scaleDetector.onTouchEvent(ev)
                gestureDetector.onTouchEvent(ev)
            }
            if (ev.pointerCount >= 2) {
                removeCallbacks(hold2xRunnable)
                if (holding2x) {
                    holding2x = false
                    onHoldSpeed2x(false)
                }
                swipeAxisMode = 0
                isIntercepting = true
                return true
            }
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    lastX = ev.x
                    lastY = ev.y
                    downX = ev.x
                    downY = ev.y
                    isIntercepting = false
                    swipeAxisMode = 0
                    pendingSeekSec = 0
                    holding2x = false
                    removeCallbacks(hold2xRunnable)
                    postDelayed(hold2xRunnable, 420L)
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = ev.x - downX
                    val dy = ev.y - downY
                    if (abs(dx) > touchSlop || abs(dy) > touchSlop) {
                        removeCallbacks(hold2xRunnable)
                    }
                    if (currentScale > 1.05f &&
                        (abs(ev.x - lastX) > touchSlop || abs(ev.y - lastY) > touchSlop)
                    ) {
                        isIntercepting = true
                        return true
                    }
                    if (currentScale <= 1.05f && !holding2x) {
                        if (abs(dy) > touchSlop * 1.5f && abs(dy) > abs(dx) * 1.4f) {
                            val relX = if (width > 0) downX / width.toFloat() else 0.5f
                            if (relX < 0.30f) {
                                swipeAxisMode = 1
                                isIntercepting = true
                                lastY = ev.y
                                return true
                            } else if (relX > 0.70f) {
                                swipeAxisMode = 2
                                isIntercepting = true
                                lastY = ev.y
                                return true
                            }
                        } else if (abs(dx) > touchSlop * 2f && abs(dx) > abs(dy) * 1.4f &&
                            (height <= 0 || downY < height - 130f)
                        ) {
                            swipeAxisMode = 3
                            isIntercepting = true
                            return true
                        }
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    removeCallbacks(hold2xRunnable)
                    if (holding2x) {
                        holding2x = false
                        onHoldSpeed2x(false)
                    }
                    swipeAxisMode = 0
                    isIntercepting = false
                }
            }
            return false
        }

        override fun onTouchEvent(ev: MotionEvent): Boolean {
            if (isTouchLocked) return true
            scaleDetector.onTouchEvent(ev)
            if (ev.pointerCount == 1) {
                gestureDetector.onTouchEvent(ev)
            }
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    lastX = ev.x
                    lastY = ev.y
                }
                MotionEvent.ACTION_MOVE -> {
                    if (!scaleDetector.isInProgress && ev.pointerCount == 1) {
                        if (swipeAxisMode == 1 || swipeAxisMode == 2) {
                            val delta = (lastY - ev.y) / height.coerceAtLeast(300).toFloat()
                            lastY = ev.y
                            if (swipeAxisMode == 1) onBrightnessSwipe(delta)
                            else if (swipeAxisMode == 2) onVolumeSwipe(delta)
                        } else if (swipeAxisMode == 3) {
                            val sec = ((ev.x - downX) * 0.2f).toInt()
                            pendingSeekSec = sec
                            onHorizontalSeekSwipe(sec, false)
                        } else if (currentScale > 1.05f) {
                            tx += ev.x - lastX
                            ty += ev.y - lastY
                            applyTransform()
                            lastX = ev.x
                            lastY = ev.y
                        }
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    removeCallbacks(hold2xRunnable)
                    if (holding2x) {
                        holding2x = false
                        onHoldSpeed2x(false)
                    }
                    if (swipeAxisMode == 3 && pendingSeekSec != 0) {
                        onHorizontalSeekSwipe(pendingSeekSec, true)
                    }
                    pendingSeekSec = 0
                    swipeAxisMode = 0
                    isIntercepting = false
                }
            }
            return true
        }
    }

    @Composable
    private fun FindInPageBar() {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CinemaColors.Surface)
                .border(1.dp, CinemaColors.Border)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("🔍", fontSize = 13.sp)
            Box(modifier = Modifier.weight(1f)) {
                if (findQuery.isEmpty()) {
                    Text("Tìm từ khóa trong trang...", color = CinemaColors.TextMuted, fontSize = 12.sp)
                }
                BasicTextField(
                    value = findQuery,
                    onValueChange = { startFindInPage(it) },
                    singleLine = true,
                    textStyle = TextStyle(color = CinemaColors.TextPrimary, fontSize = 12.sp),
                    cursorBrush = SolidColor(CinemaColors.Cyan),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                text = if (findQuery.isBlank()) "" else "$findMatchCurrent/$findMatchTotal",
                color = CinemaColors.Cyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "▲",
                color = CinemaColors.TextPrimary,
                fontSize = 13.sp,
                modifier = Modifier
                    .clickable { currentTab().webView?.findNext(false) }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
            Text(
                text = "▼",
                color = CinemaColors.TextPrimary,
                fontSize = 13.sp,
                modifier = Modifier
                    .clickable { currentTab().webView?.findNext(true) }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
            Text(
                text = "✕",
                color = CinemaColors.Crimson,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { closeFindInPage() }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }
    }

    @Composable
    private fun LibraryOverlay(
        onDismiss: () -> Unit,
        onOpenUrl: (String) -> Unit,
        onOpenInNewTab: (String) -> Unit
    ) {
        var searchFilter by androidx.compose.runtime.remember { mutableStateOf("") }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB8000000))
                .clickable { onDismiss() }
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                CinemaColors.Surface,
                                CinemaColors.BgAmoled
                            )
                        )
                    )
                    .border(1.dp, CinemaColors.glassBorderBrush(), RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .clickable(enabled = false) {}
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = null,
                            tint = CinemaColors.glassTintColor,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = "Thư viện trình duyệt",
                            color = CinemaColors.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    SheetCloseButton(onClick = onDismiss)
                }

                // 3 Tabs: Bookmarks / History / Downloads
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Dấu trang", "Lịch sử", "Tải xuống").forEachIndexed { idx, label ->
                        val active = libraryTabIndex == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) CinemaColors.Cyan.copy(alpha = 0.18f) else CinemaColors.BgAmoled)
                                .border(1.dp, if (active) CinemaColors.Cyan else CinemaColors.Border, RoundedCornerShape(10.dp))
                                .clickable { libraryTabIndex = idx }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) CinemaColors.Cyan else CinemaColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Search bar inside Library
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CinemaColors.BgAmoled)
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🔍", fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchFilter.isEmpty()) {
                            Text("Lọc theo tên hoặc địa chỉ...", color = CinemaColors.TextMuted, fontSize = 12.sp)
                        }
                        BasicTextField(
                            value = searchFilter,
                            onValueChange = { searchFilter = it },
                            singleLine = true,
                            textStyle = TextStyle(color = CinemaColors.TextPrimary, fontSize = 12.sp),
                            cursorBrush = SolidColor(CinemaColors.Cyan),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (libraryTabIndex == 1 && historyList.isNotEmpty()) {
                        Text(
                            text = "Xóa lịch sử",
                            color = CinemaColors.Crimson,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable {
                                    BrowserDataStore.clearHistory(this@MainActivity)
                                    refreshLibraryLists()
                                    showTransientStatus("Đã xóa toàn bộ lịch sử duyệt web")
                                }
                                .padding(horizontal = 4.dp)
                        )
                    } else if (libraryTabIndex == 2 && downloadsList.isNotEmpty()) {
                        Text(
                            text = "Xóa danh sách",
                            color = CinemaColors.Crimson,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable {
                                    BrowserDataStore.clearDownloads(this@MainActivity)
                                    refreshLibraryLists()
                                }
                                .padding(horizontal = 4.dp)
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (libraryTabIndex) {
                        0 -> {
                            val filtered = bookmarksList.filter {
                                searchFilter.isBlank() ||
                                    it.title.contains(searchFilter, true) ||
                                    it.url.contains(searchFilter, true)
                            }
                            if (filtered.isEmpty()) {
                                item {
                                    Text(
                                        text = "Chưa có dấu trang nào. Bấm biểu tượng ☆ trên thanh địa chỉ để lưu trang yêu thích.",
                                        color = CinemaColors.TextMuted,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            } else {
                                items(filtered, key = { it.id }) { b ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(CinemaColors.BgAmoled)
                                            .border(1.dp, CinemaColors.Border, RoundedCornerShape(12.dp))
                                            .clickable { onOpenUrl(b.url) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("★", color = CinemaColors.Gold, fontSize = 14.sp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(b.title, color = CinemaColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(b.url, color = CinemaColors.TextMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Text(
                                            text = "📌",
                                            fontSize = 13.sp,
                                            modifier = Modifier
                                                .clickable { pinUrlToHomeSpeedDial(b.title, b.url) }
                                                .padding(4.dp)
                                        )
                                        Text(
                                            text = "✕",
                                            color = CinemaColors.Crimson,
                                            fontSize = 13.sp,
                                            modifier = Modifier
                                                .clickable {
                                                    BrowserDataStore.removeBookmark(this@MainActivity, b.id)
                                                    refreshLibraryLists()
                                                }
                                                .padding(4.dp)
                                        )
                                    }
                                }
                            }
                        }
                        1 -> {
                            val filtered = historyList.filter {
                                searchFilter.isBlank() ||
                                    it.title.contains(searchFilter, true) ||
                                    it.url.contains(searchFilter, true)
                            }
                            if (filtered.isEmpty()) {
                                item {
                                    Text(
                                        text = "Chưa có lịch sử duyệt web.",
                                        color = CinemaColors.TextMuted,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            } else {
                                items(filtered, key = { it.id }) { h ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(CinemaColors.BgAmoled)
                                            .border(1.dp, CinemaColors.Border, RoundedCornerShape(12.dp))
                                            .clickable { onOpenUrl(h.url) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(h.title, color = CinemaColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                "${BrowserDataStore.formatTimestamp(h.visitedAt)} • ${h.url}",
                                                color = CinemaColors.TextMuted,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "+Tab",
                                            color = CinemaColors.Cyan,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clickable { onOpenInNewTab(h.url) }
                                                .padding(4.dp)
                                        )
                                        Text(
                                            text = "✕",
                                            color = CinemaColors.Crimson,
                                            fontSize = 13.sp,
                                            modifier = Modifier
                                                .clickable {
                                                    BrowserDataStore.removeHistoryItem(this@MainActivity, h.id)
                                                    refreshLibraryLists()
                                                }
                                                .padding(4.dp)
                                        )
                                    }
                                }
                            }
                        }
                        else -> {
                            val filtered = downloadsList.filter {
                                searchFilter.isBlank() ||
                                    it.fileName.contains(searchFilter, true) ||
                                    it.url.contains(searchFilter, true)
                            }
                            if (filtered.isEmpty()) {
                                item {
                                    Text(
                                        text = "Chưa có tệp tải xuống nào được ghi nhận.",
                                        color = CinemaColors.TextMuted,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            } else {
                                items(filtered, key = { it.id }) { d ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(CinemaColors.BgAmoled)
                                            .border(1.dp, CinemaColors.Border, RoundedCornerShape(12.dp))
                                            .clickable {
                                                if (d.inVault) {
                                                    onDismiss()
                                                    openVaultOverlay()
                                                } else if (d.url.startsWith("http", true)) {
                                                    copyTextToClipboard(d.url)
                                                }
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(if (d.inVault) "🔒" else "⬇️", fontSize = 14.sp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(d.fileName, color = CinemaColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                "${BrowserDataStore.formatTimestamp(d.completedAt)} • ${d.location}",
                                                color = CinemaColors.Emerald,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "✕",
                                            color = CinemaColors.Crimson,
                                            fontSize = 13.sp,
                                            modifier = Modifier
                                                .clickable {
                                                    BrowserDataStore.removeDownloadRecord(this@MainActivity, d.id)
                                                    refreshLibraryLists()
                                                }
                                                .padding(4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun LinkContextMenuOverlay(
        info: LinkContextInfo,
        onDismiss: () -> Unit
    ) {
        val activeTab = currentTab()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xA6000000))
                .clickable { onDismiss() }
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .background(CinemaColors.Surface)
                    .border(1.dp, CinemaColors.Border, RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .clickable(enabled = false) {}
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = info.linkUrl.ifBlank { info.imageUrl },
                    color = CinemaColors.Cyan,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                HorizontalDivider(color = CinemaColors.Border)
                @Composable
                fun menuBtn(label: String, accent: Color = CinemaColors.TextPrimary, onClick: () -> Unit) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(11.dp))
                            .background(CinemaColors.BgAmoled)
                            .clickable {
                                onDismiss()
                                onClick()
                            }
                            .padding(horizontal = 14.dp, vertical = 11.dp)
                    ) {
                        Text(label, color = accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (info.linkUrl.isNotBlank()) {
                    menuBtn("📑 Mở liên kết trong Tab mới", CinemaColors.Cyan) {
                        createNewTab(initialUrl = info.linkUrl, incognito = false)
                    }
                    menuBtn("🕵️ Mở trong Tab Ẩn Danh", CinemaColors.Violet) {
                        createNewTab(initialUrl = info.linkUrl, incognito = true)
                    }
                    menuBtn("📋 Sao chép liên kết") {
                        copyTextToClipboard(info.linkUrl)
                    }
                    menuBtn("📤 Chia sẻ liên kết") {
                        sharePage("", info.linkUrl)
                    }
                    menuBtn("🚀 Tải liên kết (${downloadThreadProfile.threads} Luồng)", CinemaColors.Flame) {
                        startHyperDownload(activeTab, info.linkUrl, toVault = false)
                    }
                }
                if (info.imageUrl.isNotBlank()) {
                    menuBtn("🖼️ Tải hình ảnh về máy", CinemaColors.Emerald) {
                        startHyperDownload(activeTab, info.imageUrl, toVault = false)
                    }
                    menuBtn("🔒 Lưu hình ảnh vào Kho Ẩn", CinemaColors.Emerald) {
                        startHyperDownload(activeTab, info.imageUrl, toVault = true)
                    }
                    menuBtn("🔗 Mở ảnh ở Tab mới") {
                        createNewTab(initialUrl = info.imageUrl, incognito = false)
                    }
                }
            }
        }
    }

    @Composable
    private fun JsDialogModal(
        dialog: PendingJsDialog,
        onClose: () -> Unit
    ) {
        var promptInput by androidx.compose.runtime.remember(dialog) { mutableStateOf(dialog.defaultValue) }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB8000000))
                .clickable(enabled = false) {},
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CinemaColors.Surface)
                    .border(1.dp, CinemaColors.Border, RoundedCornerShape(20.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(dialog.host, color = CinemaColors.Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(dialog.message, color = CinemaColors.TextPrimary, fontSize = 13.sp)
                if (dialog.type == "prompt") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaColors.BgAmoled)
                            .border(1.dp, CinemaColors.Border, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        BasicTextField(
                            value = promptInput,
                            onValueChange = { promptInput = it },
                            singleLine = true,
                            textStyle = TextStyle(color = CinemaColors.TextPrimary, fontSize = 13.sp),
                            cursorBrush = SolidColor(CinemaColors.Cyan),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (dialog.type != "alert") {
                        Text(
                            text = "Hủy",
                            color = CinemaColors.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable {
                                    dialog.jsResult?.cancel()
                                    dialog.jsPromptResult?.cancel()
                                    onClose()
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                    Text(
                        text = "Đồng ý",
                        color = CinemaColors.Cyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable {
                                dialog.jsResult?.confirm()
                                dialog.jsPromptResult?.confirm(promptInput)
                                onClose()
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }

    @Composable
    private fun WebPermissionModal(
        req: PendingWebPermission,
        onClose: () -> Unit
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB8000000))
                .clickable(enabled = false) {},
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CinemaColors.Surface)
                    .border(1.dp, CinemaColors.Cyan.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("🔐 Yêu Cầu Quyền Truy Cập", color = CinemaColors.Cyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Trang web \"${req.host}\" muốn sử dụng ${req.summary}. Anh có cho phép không?",
                    color = CinemaColors.TextPrimary,
                    fontSize = 13.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "Từ chối",
                        color = CinemaColors.Crimson,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable {
                                req.onDeny()
                                onClose()
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                    Text(
                        text = "Cho phép",
                        color = CinemaColors.Emerald,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable {
                                val missing = req.androidPermissions.filter {
                                    ContextCompat.checkSelfPermission(this@MainActivity, it) != PackageManager.PERMISSION_GRANTED
                                }
                                onClose()
                                if (missing.isEmpty()) {
                                    req.onGrant()
                                } else {
                                    pendingRuntimePermCallback = { granted ->
                                        if (granted) req.onGrant() else req.onDeny()
                                    }
                                    runtimePermissionLauncher.launch(missing.toTypedArray())
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }

    @Composable
    private fun ExternalAppModal(
        req: PendingExternalIntent,
        onClose: () -> Unit
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB8000000))
                .clickable { onClose() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CinemaColors.Surface)
                    .border(1.dp, CinemaColors.Flame.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                    .clickable(enabled = false) {}
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("↗️ Mở Ứng Dụng Ngoài?", color = CinemaColors.Flame, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Mở bằng \"${req.appLabel}\"?\n${req.targetUrl.take(120)}",
                    color = CinemaColors.TextPrimary,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "Ở lại trình duyệt",
                        color = CinemaColors.TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clickable { onClose() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                    Text(
                        text = "Mở ngay",
                        color = CinemaColors.Emerald,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable {
                                onClose()
                                runCatching {
                                    startActivity(req.launchIntent)
                                }.onFailure {
                                    val fb = req.fallbackUrl
                                    if (!fb.isNullOrBlank()) {
                                        loadInputInTab(currentTab(), fb)
                                    } else {
                                        showTransientStatus("Không thể mở ứng dụng ngoài")
                                    }
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }

    @Composable
    private fun VoiceSearchOverlay(onDismiss: () -> Unit) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC000000))
                .clickable { onDismiss() }
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    .background(CinemaColors.Surface)
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(CinemaColors.Cyan.copy(alpha = 0.6f), CinemaColors.Crimson.copy(alpha = 0.5f))),
                        RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
                    )
                    .clickable(enabled = false) {}
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header + Language Switcher (vi-VN / en-US)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🎤 Tìm Kiếm Giọng Nói",
                        color = CinemaColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("vi-VN" to "🇻🇳 VI", "en-US" to "🇺🇸 EN").forEach { (code, label) ->
                            val selected = voiceSearchLanguage == code
                            Text(
                                text = label,
                                color = if (selected) CinemaColors.Cyan else CinemaColors.TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) CinemaColors.Cyan.copy(alpha = 0.16f) else CinemaColors.BgAmoled)
                                    .border(1.dp, if (selected) CinemaColors.Cyan else CinemaColors.Border, RoundedCornerShape(8.dp))
                                    .clickable {
                                        voiceSearchLanguage = code
                                        saveCommercialUiPrefs()
                                        launchInlineOrFallbackVoice()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Pulsing Mic Ring driven by real-time RMS audio level
                val ringScale = 1f + (voiceRmsLevel * 0.28f)
                Box(
                    modifier = Modifier
                        .size((92 * ringScale).dp)
                        .clip(CircleShape)
                        .background(
                            if (voiceIsListening) CinemaColors.Crimson.copy(alpha = 0.22f)
                            else CinemaColors.Cyan.copy(alpha = 0.14f)
                        )
                        .border(
                            2.dp,
                            if (voiceIsListening) CinemaColors.Crimson else CinemaColors.Cyan,
                            CircleShape
                        )
                        .clickable {
                            if (voiceIsListening) {
                                stopInlineSpeechRecognizerOnly()
                                voiceIsListening = false
                            } else {
                                launchInlineOrFallbackVoice()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(if (voiceIsListening) CinemaColors.Crimson else CinemaColors.Cyan),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (voiceIsListening) "🎙️" else "🎤",
                            fontSize = 26.sp
                        )
                    }
                }

                // Live streaming partial text / prompt / error
                Text(
                    text = when {
                        voicePartialText.isNotBlank() -> "\"$voicePartialText\""
                        voiceErrorText != null -> voiceErrorText.orEmpty()
                        voiceIsListening -> if (voiceSearchLanguage.startsWith("vi")) "Đang lắng nghe... Hãy nói từ khóa hoặc \"Mở YouTube\"" else "Listening... Speak to search Google"
                        else -> "Chạm biểu tượng Micro để nói lại"
                    },
                    color = when {
                        voicePartialText.isNotBlank() -> CinemaColors.TextPrimary
                        voiceErrorText != null -> CinemaColors.Flame
                        else -> CinemaColors.TextSecondary
                    },
                    fontSize = if (voicePartialText.isNotBlank()) 15.sp else 12.sp,
                    fontWeight = if (voicePartialText.isNotBlank()) FontWeight.Bold else FontWeight.Medium
                )

                // Voice Quick Hints
                Text(
                    text = "Gợi ý: \"Mở YouTube\" • \"Tìm trên YouTube ...\" • \"Thời tiết hôm nay\"",
                    color = CinemaColors.TextMuted,
                    fontSize = 10.sp
                )

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (voicePartialText.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(11.dp))
                                .background(CinemaColors.Emerald.copy(alpha = 0.2f))
                                .border(1.dp, CinemaColors.Emerald, RoundedCornerShape(11.dp))
                                .clickable {
                                    val spoken = voicePartialText
                                    stopVoiceSearch(closeSheet = true)
                                    executeVoiceSearchQuery(spoken)
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🔍 Tìm Ngay", color = CinemaColors.Emerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(CinemaColors.BgAmoled)
                            .border(1.dp, CinemaColors.Cyan.copy(alpha = 0.45f), RoundedCornerShape(11.dp))
                            .clickable {
                                stopInlineSpeechRecognizerOnly()
                                voiceIsListening = false
                                launchSystemVoiceFallback()
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🌐 Mic Hệ Thống", color = CinemaColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    SheetCloseButton(onClick = onDismiss)
                }
            }
        }
    }

    @Composable
    private fun SpeedTestOverlay(
        snapshot: SpeedTestSnapshot,
        onStart: () -> Unit,
        onStop: () -> Unit,
        onDismiss: () -> Unit
    ) {
        val isRunning = snapshot.phase == SpeedTestPhase.PING ||
            snapshot.phase == SpeedTestPhase.DOWNLOAD ||
            snapshot.phase == SpeedTestPhase.UPLOAD
        val context = LocalContext.current
        val isMetered = androidx.compose.runtime.remember {
            runCatching {
                val cm = context.getSystemService(ConnectivityManager::class.java)
                val caps = cm?.getNetworkCapabilities(cm.activeNetwork)
                caps != null &&
                    caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
            }.getOrDefault(false)
        }
        val displayMbps = when (snapshot.phase) {
            SpeedTestPhase.DOWNLOAD -> snapshot.liveMbps.takeIf { it > 0.0 } ?: snapshot.downloadMbps
            SpeedTestPhase.UPLOAD -> snapshot.liveMbps.takeIf { it > 0.0 } ?: snapshot.uploadMbps
            SpeedTestPhase.DONE -> snapshot.downloadMbps
            else -> snapshot.liveMbps
        }
        val hasReading = isRunning && displayMbps > 0.0 ||
            snapshot.phase == SpeedTestPhase.DONE && snapshot.downloadMbps > 0.0
        val mbpsText = if (hasReading) NetworkSpeedTester.formatMbps(displayMbps) else "—"
        val progressLabel = when (snapshot.phase) {
            SpeedTestPhase.IDLE -> "Sẵn sàng"
            SpeedTestPhase.PING -> "Đang đo ping"
            SpeedTestPhase.DOWNLOAD -> "Đang đo tải xuống"
            SpeedTestPhase.UPLOAD -> "Đang đo tải lên"
            SpeedTestPhase.DONE -> "Hoàn tất"
        }
        val sheetShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC040812))
                .clickable { onDismiss() }
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(top = 64.dp)
                    .clip(sheetShape)
                    .background(CinemaColors.Surface)
                    .border(1.dp, CinemaColors.glassBorderBrush(), sheetShape)
                    .clickable(enabled = false) {}
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SheetHeader(
                    title = "Đo tốc độ mạng",
                    subtitle = "Máy chủ: ${snapshot.serverLabel}",
                    icon = Icons.Rounded.Speed,
                    onClose = onDismiss
                )

                if (isMetered) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CinemaColors.SurfaceHigh)
                            .border(1.dp, CinemaColors.Border, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = CinemaColors.Gold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Đang dùng dữ liệu di động — đo tốc độ sẽ tiêu tốn dữ liệu.",
                            color = CinemaColors.TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(CinemaColors.SurfaceHigh)
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(20.dp))
                        .padding(vertical = 20.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = progressLabel,
                        color = if (isRunning) CinemaColors.Cyan else CinemaColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = mbpsText,
                            color = CinemaColors.TextPrimary,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Mbps",
                            color = CinemaColors.TextSecondary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tiến trình đo",
                            color = CinemaColors.TextSecondary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "${(snapshot.progress.coerceIn(0f, 1f) * 100).toInt()}%",
                            color = CinemaColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    LinearProgressIndicator(
                        progress = { snapshot.progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = if (snapshot.phase == SpeedTestPhase.DONE) CinemaColors.Emerald else CinemaColors.Cyan,
                        trackColor = CinemaColors.BgAmoled
                    )
                    if (!snapshot.error.isNullOrBlank()) {
                        Text(
                            text = snapshot.error,
                            color = CinemaColors.Crimson,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    } else if (snapshot.downloadMbps > 0.0) {
                        Text(
                            text = NetworkSpeedTester.qualityRating(snapshot.downloadMbps, snapshot.pingMs),
                            color = CinemaColors.Emerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val metrics = listOf(
                        "Ping" to if (snapshot.pingMs > 0) "${snapshot.pingMs} ms" else "—",
                        "Jitter" to if (snapshot.pingMs > 0) "${snapshot.jitterMs} ms" else "—",
                        "Tải xuống" to if (snapshot.downloadMbps > 0.0) NetworkSpeedTester.formatMbps(snapshot.downloadMbps) else "—",
                        "Tải lên" to if (snapshot.uploadMbps > 0.0) NetworkSpeedTester.formatMbps(snapshot.uploadMbps) else "—"
                    )
                    metrics.forEach { (label, value) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(CinemaColors.SurfaceHigh)
                                .border(1.dp, CinemaColors.Border, RoundedCornerShape(14.dp))
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = label,
                                color = CinemaColors.TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Text(
                                text = value,
                                color = CinemaColors.TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }
                Text(
                    text = "Ping là độ trễ mạng; Jitter là độ dao động độ trễ. Số càng nhỏ càng ổn định.",
                    color = CinemaColors.TextSecondary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )

                if (isRunning) {
                    SecondaryActionButton(
                        text = "Dừng đo",
                        icon = Icons.Rounded.Stop,
                        onClick = onStop,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    PrimaryActionButton(
                        text = if (snapshot.phase == SpeedTestPhase.DONE) "Đo lại" else "Bắt đầu đo",
                        icon = Icons.Rounded.Speed,
                        onClick = onStart,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    @Composable
    private fun GoogleAccountSyncOverlay(
        profile: GoogleSyncProfile,
        isSyncing: Boolean,
        onSignIn: () -> Unit,
        onSignOut: () -> Unit,
        onSyncNow: () -> Unit,
        onChooseDriveTarget: () -> Unit,
        onRestoreOrImport: () -> Unit,
        onUpdateProfile: (GoogleSyncProfile) -> Unit,
        onOpenGoogleService: (String) -> Unit,
        onDismiss: () -> Unit
    ) {
        val initial = when {
            profile.displayName.isNotBlank() -> profile.displayName.first().uppercase()
            profile.email.isNotBlank() -> profile.email.first().uppercase()
            else -> "G"
        }
        val sheetShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
        val loginNote = if (profile.isSignedIn) "" else " • Cần đăng nhập"

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC040812))
                .clickable { onDismiss() }
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(top = 52.dp)
                    .clip(sheetShape)
                    .background(CinemaColors.Surface)
                    .border(1.dp, CinemaColors.glassBorderBrush(), sheetShape)
                    .clickable(enabled = false) {}
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SheetHeader(
                    title = "Tài khoản Google",
                    subtitle = "Đăng nhập Google để dùng Gmail, YouTube, Drive và sao lưu dữ liệu",
                    icon = Icons.Rounded.Person,
                    onClose = onDismiss
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CinemaColors.SurfaceHigh)
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (profile.isSignedIn) Color(0xFF1D4ED8) else CinemaColors.Surface)
                                .border(1.dp, CinemaColors.Border, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initial,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (profile.isSignedIn) {
                                    profile.displayName.ifBlank { "Tài khoản Google" }
                                } else {
                                    "Chưa đăng nhập Google"
                                },
                                color = CinemaColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (profile.isSignedIn) {
                                    profile.email.ifBlank { "Đã kết nối tài khoản" }
                                } else {
                                    "Đăng nhập Google để dùng Gmail, YouTube, Drive"
                                },
                                color = CinemaColors.TextSecondary,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    if (!profile.isSignedIn) {
                        PrimaryActionButton(
                            text = "Đăng nhập Google",
                            icon = Icons.Rounded.Person,
                            onClick = onSignIn,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SecondaryActionButton(
                                text = "Đổi tài khoản",
                                onClick = onSignIn,
                                modifier = Modifier.weight(1f)
                            )
                            SecondaryActionButton(
                                text = "Đăng xuất",
                                onClick = onSignOut,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CinemaColors.SurfaceHigh)
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Sao lưu & đồng bộ tệp Drive",
                        color = CinemaColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (profile.linkedSyncLabel.isNotBlank()) {
                            "Tệp đã liên kết: ${profile.linkedSyncLabel} • Lần cuối: ${GoogleAccountSyncManager.formatSyncTime(profile.lastSyncAtMs)}"
                        } else {
                            "Chọn một tệp trên Google Drive để sao lưu dữ liệu trình duyệt."
                        },
                        color = CinemaColors.TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SecondaryActionButton(
                            text = if (isSyncing) "Đang đồng bộ..." else "Đồng bộ ngay",
                            icon = Icons.Rounded.Sync,
                            enabled = profile.isSignedIn && !isSyncing,
                            onClick = onSyncNow,
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryActionButton(
                            text = "Chọn tệp Drive",
                            icon = Icons.Rounded.Cloud,
                            enabled = profile.isSignedIn && !isSyncing,
                            onClick = onChooseDriveTarget,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (!profile.isSignedIn) {
                        Text(
                            text = "Cần đăng nhập Google để đồng bộ tệp Drive.",
                            color = CinemaColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    SecondaryActionButton(
                        text = "Khôi phục từ Drive hoặc nhập dấu trang Chrome",
                        icon = Icons.Rounded.Download,
                        enabled = !isSyncing,
                        onClick = onRestoreOrImport,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = "Dữ liệu đồng bộ",
                    color = CinemaColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CinemaColors.SurfaceHigh)
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShieldToggleRow(
                        title = "Tự động đồng bộ khi thay đổi",
                        subtitle = "Tự cập nhật tệp Drive đã liên kết khi lưu dấu trang hoặc lối tắt$loginNote",
                        checked = profile.autoSyncEnabled,
                        enabled = profile.isSignedIn
                    ) { onUpdateProfile(profile.copy(autoSyncEnabled = it)) }
                    HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                    ShieldToggleRow(
                        title = "Dấu trang",
                        subtitle = "Đồng bộ trang yêu thích và dấu trang đã nhập từ Chrome$loginNote",
                        checked = profile.syncBookmarks,
                        enabled = profile.isSignedIn
                    ) { onUpdateProfile(profile.copy(syncBookmarks = it)) }
                    HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                    ShieldToggleRow(
                        title = "Lối tắt trang chủ",
                        subtitle = "Giữ lưới lối tắt cá nhân trên mọi thiết bị$loginNote",
                        checked = profile.syncSpeedDials,
                        enabled = profile.isSignedIn
                    ) { onUpdateProfile(profile.copy(syncSpeedDials = it)) }
                    HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                    ShieldToggleRow(
                        title = "Lịch sử duyệt web",
                        subtitle = "Đồng bộ tối đa 250 trang truy cập gần nhất$loginNote",
                        checked = profile.syncHistory,
                        enabled = profile.isSignedIn
                    ) { onUpdateProfile(profile.copy(syncHistory = it)) }
                    HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                    ShieldToggleRow(
                        title = "Tiện ích Chrome",
                        subtitle = "Đồng bộ danh sách tiện ích đã cài và trạng thái bật/tắt$loginNote",
                        checked = profile.syncAddons,
                        enabled = profile.isSignedIn
                    ) { onUpdateProfile(profile.copy(syncAddons = it)) }
                    HorizontalDivider(color = CinemaColors.Border.copy(alpha = 0.35f))
                    ShieldToggleRow(
                        title = "Giao diện và cài đặt",
                        subtitle = "Đồng bộ chủ đề, chặn quảng cáo YouTube, chế độ PC và bộ gõ tiếng Việt$loginNote",
                        checked = profile.syncSettings,
                        enabled = profile.isSignedIn
                    ) { onUpdateProfile(profile.copy(syncSettings = it)) }
                }

                Text(
                    text = "Tiện ích Google",
                    color = CinemaColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val googleLinks = listOf(
                        "Mở AI Gemini" to "__OPEN_GEMINI__",
                        "Mật khẩu Google" to GoogleAccountSyncManager.GOOGLE_PASSWORDS_URL,
                        "Google Drive" to GoogleAccountSyncManager.GOOGLE_DRIVE_URL,
                        "Hoạt động Google" to GoogleAccountSyncManager.GOOGLE_ACTIVITY_URL,
                        "Quản lý tài khoản" to GoogleAccountSyncManager.GOOGLE_ACCOUNT_URL
                    )
                    googleLinks.forEach { (label, url) ->
                        SecondaryActionButton(
                            text = label,
                            enabled = url == "__OPEN_GEMINI__" || profile.isSignedIn,
                            onClick = {
                                if (url == "__OPEN_GEMINI__") openGeminiAssistant()
                                else onOpenGoogleService(url)
                            }
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun AttachedDownloadBar(activeTab: BrowserTab) {
        var expandedInput by androidx.compose.runtime.remember { mutableStateOf(false) }
        var barUrlInput by androidx.compose.runtime.remember { mutableStateOf("") }
        val focusManager = LocalFocusManager.current
        val primaryDlUrl = if (!activeTab.isHomePage) {
            activeTab.directMp4Url.ifBlank { activeTab.highestStreamUrl }
        } else ""
        val detectedCount = if (!activeTab.isHomePage) activeTab.detectedStreams.size else 0

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 3.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CinemaColors.glassCardBrush(elevated = true))
                .border(
                    1.dp,
                    CinemaColors.glassBorderBrush(accentOverride = CinemaColors.Flame),
                    RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (hyperDownloadState.active) {
                HyperDownloadProgressBanner(
                    state = hyperDownloadState,
                    onCancel = { cancelHyperDownload() }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Thread Profile Switcher (32L / 64L / 128L)
                Text(
                    text = "🚀 ${downloadThreadProfile.threads}L",
                    color = CinemaColors.Flame,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(CinemaColors.Flame.copy(alpha = 0.16f))
                        .border(1.dp, CinemaColors.Flame.copy(alpha = 0.6f), RoundedCornerShape(9.dp))
                        .clickable {
                            downloadThreadProfile = downloadThreadProfile.next()
                            showTransientStatus("🚀 Tải Siêu Phân Luồng: ${downloadThreadProfile.label}")
                        }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                )

                // Smart 1-Tap Video Download when stream detected on current page
                if (primaryDlUrl.isNotBlank()) {
                    Text(
                        text = "⬇️ Tải Video",
                        color = Color(0xFF05060A),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(CinemaColors.Flame)
                            .clickable {
                                startHyperDownload(activeTab, primaryDlUrl, toVault = false)
                            }
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                    Text(
                        text = "🔒 Kho Ẩn",
                        color = CinemaColors.Emerald,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(CinemaColors.Emerald.copy(alpha = 0.16f))
                            .border(1.dp, CinemaColors.Emerald.copy(alpha = 0.55f), RoundedCornerShape(9.dp))
                            .clickable {
                                startHyperDownload(activeTab, primaryDlUrl, toVault = true)
                            }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }

                if (detectedCount > 0) {
                    Text(
                        text = "🎬 $detectedCount luồng",
                        color = CinemaColors.Cyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(CinemaColors.BgAmoled.copy(alpha = 0.7f))
                            .border(1.dp, CinemaColors.Cyan.copy(alpha = 0.5f), RoundedCornerShape(9.dp))
                            .clickable { showStreamSheet = true }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }

                // 1-Tap Clipboard Quick Download or Toggle URL Input
                Text(
                    text = if (expandedInput) "🔗 Ẩn ô nhập" else "🔗 Dán link tải",
                    color = CinemaColors.TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(CinemaColors.BgAmoled.copy(alpha = 0.7f))
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(9.dp))
                        .clickable {
                            expandedInput = !expandedInput
                            if (expandedInput && barUrlInput.isBlank()) {
                                val clip = readClipboardText()
                                if (clip.startsWith("http://", true) || clip.startsWith("https://", true)) {
                                    barUrlInput = clip
                                }
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                )

                // Downloads Manager & Background Queue Shortcuts
                Text(
                    text = "🚀 Hàng đợi (${DownloadQueueManager.tasks.size})",
                    color = CinemaColors.Gold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(CinemaColors.BgAmoled.copy(alpha = 0.7f))
                        .border(1.dp, CinemaColors.Gold.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                        .clickable { showDownloadQueueSheet = true }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                )
                Text(
                    text = "📥 Tải xuống (${downloadsList.size})",
                    color = CinemaColors.Cyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(CinemaColors.BgAmoled.copy(alpha = 0.7f))
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(9.dp))
                        .clickable {
                            refreshLibraryLists()
                            libraryTabIndex = 2
                            showLibrarySheet = true
                        }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }

            if (expandedInput) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaColors.BgAmoled)
                            .border(1.dp, CinemaColors.Border, RoundedCornerShape(10.dp))
                            .padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (barUrlInput.isEmpty()) {
                                Text(
                                    text = "Dán link .mp4, .m3u8, .zip, .apk...",
                                    color = CinemaColors.TextMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = barUrlInput,
                                onValueChange = { barUrlInput = it },
                                singleLine = true,
                                textStyle = TextStyle(color = CinemaColors.TextPrimary, fontSize = 12.sp),
                                cursorBrush = SolidColor(CinemaColors.Flame),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text(
                            text = "Dán",
                            color = CinemaColors.Cyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable {
                                    val pasted = readClipboardText()
                                    if (pasted.isNotBlank()) barUrlInput = pasted
                                }
                                .padding(horizontal = 4.dp)
                        )
                    }
                    Text(
                        text = "⬇️",
                        color = CinemaColors.Flame,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaColors.Flame.copy(alpha = 0.2f))
                            .border(1.dp, CinemaColors.Flame, RoundedCornerShape(10.dp))
                            .clickable {
                                focusManager.clearFocus()
                                val target = barUrlInput.trim().ifBlank { readClipboardText() }
                                startHyperDownload(activeTab, target, toVault = false)
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                    Text(
                        text = "🔒",
                        color = CinemaColors.Emerald,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaColors.Emerald.copy(alpha = 0.18f))
                            .border(1.dp, CinemaColors.Emerald, RoundedCornerShape(10.dp))
                            .clickable {
                                focusManager.clearFocus()
                                val target = barUrlInput.trim().ifBlank { readClipboardText() }
                                startHyperDownload(activeTab, target, toVault = true)
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }

    @Composable
    private fun GeminiAiOverlay(
        activeTab: BrowserTab,
        onSummarizePage: () -> Unit,
        onTranslatePage: () -> Unit,
        onVoiceAsk: () -> Unit,
        onOpenInFullTab: () -> Unit,
        onReload: () -> Unit,
        onDismiss: () -> Unit
    ) {
        val gw = androidx.compose.runtime.remember { ensureGeminiWebView() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xAA000000))
                .clickable { onDismiss() }
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxSize(0.9f)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(CinemaColors.Surface)
                    .border(
                        1.dp,
                        Brush.horizontalGradient(listOf(Color(0xFF4285F4), Color(0xFF8B5CF6), CinemaColors.Cyan)),
                        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
                    .clickable(enabled = false) {}
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CinemaColors.glassCardBrush(elevated = true))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "✨ Gemini AI",
                            color = Color(0xFFC4B5FD),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (googleSyncProfile.email.isNotBlank()) {
                            Text(
                                text = googleSyncProfile.email.substringBefore("@"),
                                color = CinemaColors.TextSecondary,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CinemaColors.BgAmoled.copy(alpha = 0.7f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "↻",
                            color = CinemaColors.Cyan,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { onReload() }
                                .padding(horizontal = 4.dp)
                        )
                        Text(
                            text = "⛶ Tab",
                            color = CinemaColors.TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CinemaColors.BgAmoled)
                                .border(1.dp, CinemaColors.Border, RoundedCornerShape(8.dp))
                                .clickable { onOpenInFullTab() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        SheetCloseButton(onClick = onDismiss)
                    }
                }

                // Quick Context Action Strip (Summarize / Translate / Voice Ask)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CinemaColors.BgAmoled.copy(alpha = 0.88f))
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!activeTab.isHomePage) {
                        Text(
                            text = "📄 Tóm tắt trang này",
                            color = CinemaColors.Cyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(CinemaColors.Cyan.copy(alpha = 0.14f))
                                .border(1.dp, CinemaColors.Cyan.copy(alpha = 0.5f), RoundedCornerShape(9.dp))
                                .clickable { onSummarizePage() }
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                        Text(
                            text = "🌐 Dịch & Giải thích",
                            color = CinemaColors.Emerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(CinemaColors.Emerald.copy(alpha = 0.14f))
                                .border(1.dp, CinemaColors.Emerald.copy(alpha = 0.5f), RoundedCornerShape(9.dp))
                                .clickable { onTranslatePage() }
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = "🎤 Hỏi giọng nói",
                        color = Color(0xFFC4B5FD),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color(0xFF8B5CF6).copy(alpha = 0.18f))
                            .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.55f), RoundedCornerShape(9.dp))
                            .clickable { onVoiceAsk() }
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }

                if (geminiIsLoading && geminiProgress in 1..99) {
                    LinearProgressIndicator(
                        progress = { geminiProgress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = Color(0xFF8B5CF6),
                        trackColor = Color.Transparent
                    )
                }

                // Persistent Gemini WebView sharing logged-in Google Account cookies
                AndroidView(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    factory = { ctx ->
                        FrameLayout(ctx).apply {
                            (gw.parent as? ViewGroup)?.removeView(gw)
                            addView(
                                gw,
                                FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            )
                        }
                    },
                    update = { host ->
                        if (gw.parent !== host) {
                            (gw.parent as? ViewGroup)?.removeView(gw)
                            host.removeAllViews()
                            host.addView(
                                gw,
                                FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            )
                        }
                    }
                )
            }
        }
    }
}
