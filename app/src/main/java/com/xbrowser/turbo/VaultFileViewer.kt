package com.xbrowser.turbo

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.ParcelFileDescriptor
import android.webkit.WebView
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VaultFileViewerOverlay(
    item: VaultMediaItem,
    onExport: (VaultMediaItem) -> Unit,
    onOpenExternal: (VaultMediaItem) -> Unit,
    onCopyText: (String) -> Unit,
    onQrDecoded: (String) -> Unit = {},
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var resolvedItem by remember(item.file.absolutePath) { mutableStateOf<VaultMediaItem?>(if (item.isEncrypted) null else item) }
    var decryptError by remember(item.file.absolutePath) { mutableStateOf<String?>(null) }

    LaunchedEffect(item.file.absolutePath) {
        if (item.isEncrypted) {
            val dec = withContext(Dispatchers.IO) {
                runCatching { VaultCryptoEngine.decryptToTempFile(context, item.file) }
            }
            dec.onSuccess { decFile ->
                resolvedItem = item.copy(file = decFile)
            }.onFailure { err ->
                decryptError = err.message ?: "Không thể giải mã tệp AES-256"
            }
        }
    }

    DisposableEffect(item.file.absolutePath) {
        onDispose {
            val r = resolvedItem
            if (item.isEncrypted && r != null && r.file.absolutePath != item.file.absolutePath) {
                runCatching { r.file.delete() }
            }
        }
    }

    val activeItem = resolvedItem
    if (activeItem == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF05060A)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = decryptError?.let { "⚠️ $it" } ?: "🔐 Đang giải mã tệp AES-256-GCM...",
                    color = if (decryptError != null) CinemaColors.Crimson else CinemaColors.Cyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                ViewerChip("✕ Đóng", CinemaColors.Crimson) { onClose() }
            }
        }
        return
    }

    var isMirrored by remember(activeItem.file.absolutePath) { mutableStateOf(false) }
    var speedRate by remember(activeItem.file.absolutePath) { mutableFloatStateOf(1.0f) }
    var videoViewRef by remember(activeItem.file.absolutePath) { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember(activeItem.file.absolutePath) { mutableStateOf<MediaPlayer?>(null) }

    // Image / PDF zoom & transform state
    var zoomScale by remember(activeItem.file.absolutePath) { mutableFloatStateOf(1f) }
    var offsetX by remember(activeItem.file.absolutePath) { mutableFloatStateOf(0f) }
    var offsetY by remember(activeItem.file.absolutePath) { mutableFloatStateOf(0f) }
    var rotationDeg by remember(activeItem.file.absolutePath) { mutableFloatStateOf(0f) }

    // Text / HTML toggle
    var htmlWebPreview by remember(activeItem.file.absolutePath) { mutableStateOf(false) }
    val isHtmlFile = activeItem.name.endsWith(".html", ignoreCase = true) ||
        activeItem.name.endsWith(".htm", ignoreCase = true)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF05060A))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Viewer Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xE60B0E17))
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = item.kind.icon, fontSize = 15.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            color = CinemaColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${activeItem.kind.label}${if (item.isEncrypted) " • 🔐 AES-256" else ""} • ${formatVaultBytes(item.sizeBytes)}",
                            color = CinemaColors.TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (item.kind) {
                        VaultFileKind.VIDEO -> {
                            ViewerChip("-10s", CinemaColors.TextPrimary) {
                                videoViewRef?.let { vv -> vv.seekTo((vv.currentPosition - 10_000).coerceAtLeast(0)) }
                            }
                            ViewerChip("+10s", CinemaColors.TextPrimary) {
                                videoViewRef?.let { vv -> vv.seekTo(vv.currentPosition + 10_000) }
                            }
                            ViewerChip("${String.format(Locale.US, "%.1f", speedRate)}x", CinemaColors.Cyan) {
                                speedRate = when (speedRate) {
                                    1.0f -> 1.5f
                                    1.5f -> 2.0f
                                    else -> 1.0f
                                }
                                mediaPlayerRef?.let { mp ->
                                    runCatching { mp.playbackParams = PlaybackParams().setSpeed(speedRate) }
                                }
                            }
                            ViewerChip(if (isMirrored) "🪞 Lật" else "🪞", if (isMirrored) CinemaColors.Cyan else CinemaColors.TextPrimary) {
                                isMirrored = !isMirrored
                            }
                        }
                        VaultFileKind.IMAGE -> {
                            ViewerChip("📷 QR", CinemaColors.Emerald) {
                                val bmp = PrivateVaultManager.decodeSampledBitmap(activeItem.file, maxDim = 1400)
                                val qr = bmp?.let { b ->
                                    val r = QrDecodeHelper.decodeFromBitmap(b)
                                    b.recycle()
                                    r
                                }
                                onQrDecoded(qr.orEmpty())
                            }
                            ViewerChip("↻ 90°", CinemaColors.Cyan) {
                                rotationDeg = (rotationDeg + 90f) % 360f
                            }
                            if (zoomScale > 1.05f) {
                                ViewerChip("1x", CinemaColors.Gold) {
                                    zoomScale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            }
                            ViewerChip("🪞", if (isMirrored) CinemaColors.Cyan else CinemaColors.TextPrimary) {
                                isMirrored = !isMirrored
                            }
                        }
                        VaultFileKind.PDF -> {
                            if (zoomScale > 1.05f) {
                                ViewerChip("1x", CinemaColors.Gold) {
                                    zoomScale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            }
                            ViewerChip("Mở ngoài", CinemaColors.Cyan) {
                                onOpenExternal(item)
                            }
                        }
                        VaultFileKind.TEXT -> {
                            if (isHtmlFile) {
                                ViewerChip(if (htmlWebPreview) "Mã nguồn" else "🌐 Web", CinemaColors.Emerald) {
                                    htmlWebPreview = !htmlWebPreview
                                }
                            }
                            ViewerChip("Chép", CinemaColors.Cyan) {
                                val content = PrivateVaultManager.readTextPreview(activeItem.file)
                                onCopyText(content)
                            }
                        }
                        else -> {
                            ViewerChip("Mở ngoài", CinemaColors.Cyan) {
                                onOpenExternal(item)
                            }
                        }
                    }

                    ViewerChip("✕ Đóng", CinemaColors.Crimson) { onClose() }
                }
            }

            // Main Content Viewer Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                when (item.kind) {
                    VaultFileKind.VIDEO -> {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    val mc = MediaController(ctx)
                                    mc.setAnchorView(this)
                                    setMediaController(mc)
                                    setVideoPath(activeItem.file.absolutePath)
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
                    }

                    VaultFileKind.IMAGE -> {
                        var imageBmp by remember(activeItem.file.absolutePath) { mutableStateOf<Bitmap?>(null) }
                        var loadFailed by remember(activeItem.file.absolutePath) { mutableStateOf(false) }

                        LaunchedEffect(activeItem.file.absolutePath) {
                            val decoded = withContext(Dispatchers.IO) {
                                PrivateVaultManager.decodeSampledBitmap(activeItem.file, maxDim = 2400)
                            }
                            imageBmp = decoded
                            loadFailed = decoded == null
                        }

                        if (imageBmp != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(item.file.absolutePath) {
                                        detectTransformGestures { _, pan, zoom, _ ->
                                            val nextScale = (zoomScale * zoom).coerceIn(1f, 6f)
                                            zoomScale = nextScale
                                            if (nextScale > 1.02f) {
                                                val maxPan = 900f * (nextScale - 1f)
                                                offsetX = (offsetX + pan.x).coerceIn(-maxPan, maxPan)
                                                offsetY = (offsetY + pan.y).coerceIn(-maxPan, maxPan)
                                            } else {
                                                offsetX = 0f
                                                offsetY = 0f
                                            }
                                        }
                                    }
                                    .pointerInput(item.file.absolutePath) {
                                        detectTapGestures(
                                            onDoubleTap = {
                                                if (zoomScale > 1.5f) {
                                                    zoomScale = 1f
                                                    offsetX = 0f
                                                    offsetY = 0f
                                                } else {
                                                    zoomScale = 2.6f
                                                }
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = imageBmp!!.asImageBitmap(),
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            scaleX = zoomScale * if (isMirrored) -1f else 1f
                                            scaleY = zoomScale
                                            translationX = offsetX
                                            translationY = offsetY
                                            rotationZ = rotationDeg
                                        }
                                )
                            }
                        } else if (loadFailed) {
                            VaultGenericFileCard(
                                item = item,
                                message = "Không thể giải mã trực tiếp định dạng ảnh này.",
                                onExport = { onExport(item) },
                                onOpenExternal = { onOpenExternal(item) }
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Đang tải ảnh...", color = CinemaColors.TextSecondary, fontSize = 13.sp)
                            }
                        }
                    }

                    VaultFileKind.PDF -> {
                        VaultPdfViewerBody(
                            item = activeItem,
                            zoomScale = zoomScale,
                            offsetX = offsetX,
                            offsetY = offsetY,
                            onTransform = { z, ox, oy ->
                                zoomScale = z
                                offsetX = ox
                                offsetY = oy
                            },
                            onExport = { onExport(item) },
                            onOpenExternal = { onOpenExternal(item) }
                        )
                    }

                    VaultFileKind.AUDIO -> {
                        VaultAudioPlayerBody(
                            item = activeItem,
                            onExport = { onExport(item) }
                        )
                    }

                    VaultFileKind.TEXT -> {
                        var textBody by remember(activeItem.file.absolutePath) { mutableStateOf<String?>(null) }
                        LaunchedEffect(activeItem.file.absolutePath) {
                            textBody = withContext(Dispatchers.IO) {
                                PrivateVaultManager.readTextPreview(activeItem.file)
                            }
                        }
                        val loaded = textBody
                        if (loaded == null) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Đang đọc tài liệu...", color = CinemaColors.TextSecondary, fontSize = 13.sp)
                            }
                        } else if (isHtmlFile && htmlWebPreview) {
                            @SuppressLint("SetJavaScriptEnabled")
                            AndroidView(
                                factory = { ctx ->
                                    WebView(ctx).apply {
                                        settings.javaScriptEnabled = false
                                        settings.allowFileAccess = false
                                        loadDataWithBaseURL(null, loaded, "text/html", "UTF-8", null)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFF0A0D16))
                                    .verticalScroll(rememberScrollState())
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = loaded.ifBlank { "(Tệp trống)" },
                                    color = CinemaColors.TextPrimary,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    VaultFileKind.ARCHIVE -> {
                        var entries by remember(activeItem.file.absolutePath) { mutableStateOf<List<String>?>(null) }
                        LaunchedEffect(activeItem.file.absolutePath) {
                            entries = withContext(Dispatchers.IO) {
                                PrivateVaultManager.listZipEntries(activeItem.file)
                            }
                        }
                        val list = entries
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "📦 Nội dung tệp nén (${list?.size ?: 0} mục)",
                                color = CinemaColors.Cyan,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (list == null) {
                                Text("Đang đọc danh sách tệp nén...", color = CinemaColors.TextSecondary, fontSize = 12.sp)
                            } else if (list.isEmpty()) {
                                VaultGenericFileCard(
                                    item = item,
                                    message = "Không đọc được danh sách mục bên trong gói nén này.",
                                    onExport = { onExport(item) },
                                    onOpenExternal = { onOpenExternal(item) }
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(list) { entry ->
                                        Text(
                                            text = entry,
                                            color = CinemaColors.TextPrimary,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(CinemaColors.SurfaceHigh)
                                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    VaultFooterActionButton("📤 Xuất Download", CinemaColors.Cyan, Modifier.weight(1f)) {
                                        onExport(item)
                                    }
                                    VaultFooterActionButton("📂 Mở ứng dụng khác", CinemaColors.Emerald, Modifier.weight(1f)) {
                                        onOpenExternal(item)
                                    }
                                }
                            }
                        }
                    }

                    VaultFileKind.OTHER -> {
                        VaultGenericFileCard(
                            item = item,
                            message = "Tệp đang được bảo vệ kín trong Kho Ẩn (.nomedia). Bạn có thể mở trực tiếp bằng ứng dụng chuyên dụng hoặc xuất ra thư mục Download.",
                            onExport = { onExport(item) },
                            onOpenExternal = { onOpenExternal(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultPdfViewerBody(
    item: VaultMediaItem,
    zoomScale: Float,
    offsetX: Float,
    offsetY: Float,
    onTransform: (Float, Float, Float) -> Unit,
    onExport: () -> Unit,
    onOpenExternal: () -> Unit
) {
    var pageCount by remember(item.file.absolutePath) { mutableIntStateOf(0) }
    var currentPage by remember(item.file.absolutePath) { mutableIntStateOf(0) }
    var pageBitmap by remember(item.file.absolutePath) { mutableStateOf<Bitmap?>(null) }
    var pdfError by remember(item.file.absolutePath) { mutableStateOf<String?>(null) }
    var pfdHolder by remember(item.file.absolutePath) { mutableStateOf<ParcelFileDescriptor?>(null) }
    var rendererHolder by remember(item.file.absolutePath) { mutableStateOf<PdfRenderer?>(null) }

    DisposableEffect(item.file.absolutePath) {
        val opened = runCatching {
            val pfd = ParcelFileDescriptor.open(item.file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            pfd to renderer
        }
        opened.onSuccess { (pfd, renderer) ->
            pfdHolder = pfd
            rendererHolder = renderer
            pageCount = renderer.pageCount
            currentPage = 0
            pdfError = if (renderer.pageCount <= 0) "Tệp PDF không có trang nào" else null
        }.onFailure { err ->
            pdfError = err.message ?: "Không thể mở tệp PDF (có thể tệp bị đặt mật khẩu hoặc hỏng)"
        }

        onDispose {
            runCatching { rendererHolder?.close() }
            runCatching { pfdHolder?.close() }
            rendererHolder = null
            pfdHolder = null
        }
    }

    LaunchedEffect(rendererHolder, currentPage) {
        val renderer = rendererHolder ?: return@LaunchedEffect
        if (currentPage !in 0 until renderer.pageCount) return@LaunchedEffect
        val rendered = withContext(Dispatchers.IO) {
            runCatching {
                renderer.openPage(currentPage).use { page ->
                    val targetW = (page.width * 2).coerceIn(720, 2160)
                    val targetH = ((targetW.toFloat() / page.width.coerceAtLeast(1)) * page.height).toInt().coerceIn(720, 3200)
                    val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(AndroidColor.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bmp
                }
            }.getOrNull()
        }
        if (rendered != null) {
            pageBitmap = rendered
        } else {
            pdfError = "Không thể hiển thị trang ${currentPage + 1}"
        }
    }

    if (pdfError != null) {
        VaultGenericFileCard(
            item = item,
            message = "⚠️ $pdfError",
            onExport = onExport,
            onOpenExternal = onOpenExternal
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF141824))
                .pointerInput(item.file.absolutePath, currentPage) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextZ = (zoomScale * zoom).coerceIn(1f, 5f)
                        if (nextZ > 1.02f) {
                            val maxPan = 900f * (nextZ - 1f)
                            onTransform(
                                nextZ,
                                (offsetX + pan.x).coerceIn(-maxPan, maxPan),
                                (offsetY + pan.y).coerceIn(-maxPan, maxPan)
                            )
                        } else {
                            onTransform(1f, 0f, 0f)
                        }
                    }
                }
                .pointerInput(item.file.absolutePath, currentPage) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (zoomScale > 1.5f) onTransform(1f, 0f, 0f)
                            else onTransform(2.3f, 0f, 0f)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            val bmp = pageBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Trang ${currentPage + 1}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                        .graphicsLayer {
                            scaleX = zoomScale
                            scaleY = zoomScale
                            translationX = offsetX
                            translationY = offsetY
                        }
                )
            } else {
                Text("Đang kết xuất trang PDF...", color = CinemaColors.TextSecondary, fontSize = 13.sp)
            }
        }

        // Bottom PDF Page Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xE60B0E17))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ViewerChip("◀ Trước", if (currentPage > 0) CinemaColors.Cyan else CinemaColors.TextMuted) {
                if (currentPage > 0) {
                    currentPage--
                    onTransform(1f, 0f, 0f)
                }
            }
            Text(
                text = "Trang ${currentPage + 1} / ${pageCount.coerceAtLeast(1)}  (${String.format(Locale.US, "%.1f", zoomScale)}x)",
                color = CinemaColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            ViewerChip("Sau ▶", if (currentPage < pageCount - 1) CinemaColors.Cyan else CinemaColors.TextMuted) {
                if (currentPage < pageCount - 1) {
                    currentPage++
                    onTransform(1f, 0f, 0f)
                }
            }
        }
    }
}

@Composable
private fun VaultAudioPlayerBody(
    item: VaultMediaItem,
    onExport: () -> Unit
) {
    var isPlaying by remember(item.file.absolutePath) { mutableStateOf(false) }
    var durationMs by remember(item.file.absolutePath) { mutableIntStateOf(1) }
    var positionMs by remember(item.file.absolutePath) { mutableIntStateOf(0) }
    var player by remember(item.file.absolutePath) { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(item.file.absolutePath) {
        val mp = runCatching {
            MediaPlayer().apply {
                setDataSource(item.file.absolutePath)
                prepare()
                isLooping = true
                durationMs = duration.coerceAtLeast(1)
                start()
                isPlaying = true
            }
        }.getOrNull()
        player = mp
        onDispose {
            runCatching {
                mp?.stop()
                mp?.release()
            }
            player = null
        }
    }

    LaunchedEffect(player, isPlaying) {
        while (true) {
            delay(250L)
            val mp = player ?: break
            runCatching {
                positionMs = mp.currentPosition.coerceIn(0, durationMs)
                isPlaying = mp.isPlaying
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(CinemaColors.Surface)
                .border(1.dp, CinemaColors.Cyan.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(CinemaColors.Cyan.copy(alpha = 0.16f))
                    .border(1.5.dp, CinemaColors.Cyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🎵", fontSize = 32.sp)
            }
            Text(
                text = item.name,
                color = CinemaColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Slider(
                value = positionMs.toFloat(),
                onValueChange = { next ->
                    positionMs = next.toInt()
                    runCatching { player?.seekTo(next.toInt()) }
                },
                valueRange = 0f..durationMs.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = CinemaColors.Cyan,
                    activeTrackColor = CinemaColors.Cyan
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatAudioMs(positionMs), color = CinemaColors.TextSecondary, fontSize = 11.sp)
                Text(formatAudioMs(durationMs), color = CinemaColors.TextSecondary, fontSize = 11.sp)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ViewerChip("⏪ -10s", CinemaColors.TextPrimary) {
                    player?.let { mp -> mp.seekTo((mp.currentPosition - 10_000).coerceAtLeast(0)) }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(CinemaColors.Cyan.copy(alpha = 0.22f))
                        .border(1.dp, CinemaColors.Cyan, RoundedCornerShape(14.dp))
                        .clickable {
                            player?.let { mp ->
                                if (mp.isPlaying) {
                                    mp.pause()
                                    isPlaying = false
                                } else {
                                    mp.start()
                                    isPlaying = true
                                }
                            }
                        }
                        .padding(horizontal = 22.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (isPlaying) "⏸ Tạm dừng" else "▶ Phát tiếp",
                        color = CinemaColors.Cyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                ViewerChip("+10s ⏩", CinemaColors.TextPrimary) {
                    player?.let { mp -> mp.seekTo((mp.currentPosition + 10_000).coerceAtMost(durationMs)) }
                }
            }
            VaultFooterActionButton("📤 Xuất ra Download", CinemaColors.Emerald, Modifier.fillMaxWidth()) {
                onExport()
            }
        }
    }
}

@Composable
private fun VaultGenericFileCard(
    item: VaultMediaItem,
    message: String,
    onExport: () -> Unit,
    onOpenExternal: () -> Unit
) {
    val ext = item.name.substringAfterLast('.', "").uppercase().ifBlank { "FILE" }
    val dateStr = remember(item.modifiedMs) {
        SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault()).format(Date(item.modifiedMs))
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(CinemaColors.Surface)
                .border(1.dp, CinemaColors.Border, RoundedCornerShape(22.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = item.kind.icon, fontSize = 44.sp)
            Text(
                text = item.name,
                color = CinemaColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "$ext • ${formatVaultBytes(item.sizeBytes)} • $dateStr",
                color = CinemaColors.Cyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = message,
                color = CinemaColors.TextSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VaultFooterActionButton("📂 Mở ứng dụng khác", CinemaColors.Cyan, Modifier.weight(1f)) {
                    onOpenExternal()
                }
                VaultFooterActionButton("📤 Xuất Download", CinemaColors.Emerald, Modifier.weight(1f)) {
                    onExport()
                }
            }
        }
    }
}

@Composable
private fun ViewerChip(label: String, color: Color, onClick: () -> Unit) {
    Text(
        text = label,
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CinemaColors.Surface)
            .border(1.dp, CinemaColors.Border, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 5.dp)
    )
}

@Composable
private fun VaultFooterActionButton(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.18f))
            .border(1.dp, accent, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatVaultBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
    bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
    else -> "$bytes B"
}

private fun formatAudioMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val m = totalSec / 60
    val s = totalSec % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}
