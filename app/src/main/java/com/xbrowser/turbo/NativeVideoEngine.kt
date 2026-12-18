package com.xbrowser.turbo

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.net.Uri
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.text.CueGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

data class NativeExoStreamRequest(
    val streamUrl: String,
    val title: String,
    val referer: String,
    val cookie: String,
    val userAgent: String
)

data class ExoQualityTrackOption(
    val label: String,
    val height: Int,
    val bitrate: Int,
    val groupIndex: Int,
    val trackIndex: Int
)

object NativeVideoClassifier {
    @OptIn(UnstableApi::class)
    fun inferMimeType(url: String): String? {
        val lower = url.lowercase()
        return when {
            lower.contains(".m3u8") || lower.contains("format=hls") || lower.contains("/hls/") -> MimeTypes.APPLICATION_M3U8
            lower.contains(".mpd") || lower.contains("format=dash") -> MimeTypes.APPLICATION_MPD
            lower.contains(".mp4") || lower.contains(".m4v") -> MimeTypes.VIDEO_MP4
            lower.contains(".webm") -> MimeTypes.VIDEO_WEBM
            lower.contains(".mkv") -> MimeTypes.VIDEO_MATROSKA
            else -> null
        }
    }

    fun formatMillis(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val h = totalSec / 3600L
        val m = (totalSec % 3600L) / 60L
        val s = totalSec % 60L
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
    }
}

@OptIn(UnstableApi::class)
@Composable
fun NativeExoPlayerOverlay(
    request: NativeExoStreamRequest,
    backgroundPlayEnabled: Boolean,
    bilingualSubEnabled: Boolean = false,
    subtitleMode: SubtitleDisplayMode = SubtitleDisplayMode.ZH_VI_PINYIN,
    subtitleFontPx: Int = 16,
    subtitleOffsetMs: Long = 0L,
    externalSubtitleCues: List<SubtitleCue> = emptyList(),
    onOpenSubtitleSettings: () -> Unit = {},
    onRequestPip: () -> Unit,
    onDownloadStream: (String, Boolean) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var hold2xActive by remember { mutableStateOf(false) }
    var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var showHud by remember { mutableStateOf(true) }
    var showQualityPicker by remember { mutableStateOf(false) }
    var videoScale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var hudBadge by remember { mutableStateOf<String?>(null) }
    var qualityTracks by remember { mutableStateOf<List<ExoQualityTrackOption>>(emptyList()) }
    var selectedQualityLabel by remember { mutableStateOf("Auto") }
    var activeResolutionText by remember { mutableStateOf("Media3 HW") }
    var currentTracksSnapshot by remember { mutableStateOf<Tracks?>(null) }
    var embeddedCueText by remember { mutableStateOf("") }
    var translatedSubLine by remember { mutableStateOf<TranslatedSubtitleLine?>(null) }

    val exoPlayer = remember(request.streamUrl) {
        val headers = LinkedHashMap<String, String>()
        if (request.referer.isNotBlank()) headers["Referer"] = request.referer
        if (request.cookie.isNotBlank()) headers["Cookie"] = request.cookie
        headers["Accept"] = "*/*"

        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(request.userAgent.ifBlank { "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/134.0.0.0 Mobile Safari/537.36" })
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(12_000)
            .setReadTimeoutMs(18_000)
            .setDefaultRequestProperties(headers)

        val mediaSourceFactory = DefaultMediaSourceFactory(httpFactory)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .build().apply {
                val mime = NativeVideoClassifier.inferMimeType(request.streamUrl)
                val itemBuilder = MediaItem.Builder().setUri(Uri.parse(request.streamUrl))
                if (mime != null) itemBuilder.setMimeType(mime)
                setMediaItem(itemBuilder.build())
                playWhenReady = true
                prepare()
            }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = (state == Player.STATE_BUFFERING)
                if (state == Player.STATE_READY) {
                    errorMessage = null
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                    val vf = exoPlayer.videoFormat
                    if (vf != null && vf.height > 0) {
                        activeResolutionText = "${vf.height}p HW"
                    }
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                currentTracksSnapshot = tracks
                val found = mutableListOf<ExoQualityTrackOption>()
                tracks.groups.forEachIndexed { gIdx, group ->
                    if (group.type == C.TRACK_TYPE_VIDEO) {
                        for (tIdx in 0 until group.length) {
                            val fmt = group.getTrackFormat(tIdx)
                            if (fmt.height > 0 && group.isTrackSupported(tIdx)) {
                                found.add(
                                    ExoQualityTrackOption(
                                        label = "${fmt.height}p" + if (fmt.frameRate >= 50f) " 60fps" else "",
                                        height = fmt.height,
                                        bitrate = fmt.bitrate,
                                        groupIndex = gIdx,
                                        trackIndex = tIdx
                                    )
                                )
                            }
                        }
                    }
                }
                qualityTracks = found
                    .sortedWith(compareByDescending<ExoQualityTrackOption> { it.height }.thenByDescending { it.bitrate })
                    .distinctBy { it.label }
            }

            override fun onCues(cueGroup: CueGroup) {
                val combined = cueGroup.cues
                    .mapNotNull { it.text?.toString()?.trim() }
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                    .trim()
                embeddedCueText = combined
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                errorMessage = "Không phát được luồng gốc (${error.errorCodeName}). Hãy thử luồng khác trong Nguồn."
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(exoPlayer) {
        while (true) {
            positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            durationMs = exoPlayer.duration.coerceAtLeast(0L)
            val vf = exoPlayer.videoFormat
            if (vf != null && vf.height > 0) {
                activeResolutionText = "${vf.height}p HW"
            }
            delay(400L)
        }
    }

    LaunchedEffect(hudBadge) {
        if (hudBadge != null) {
            delay(1400L)
            hudBadge = null
        }
    }

    // Real-time Chinese-Vietnamese (+ Pinyin) subtitle sync for ExoPlayer (external .srt/.vtt OR embedded stream cues)
    val activeRawSubText = remember(bilingualSubEnabled, externalSubtitleCues, positionMs, subtitleOffsetMs, embeddedCueText) {
        if (!bilingualSubEnabled) ""
        else {
            val ext = SubtitleFileParser.findActiveCue(externalSubtitleCues, positionMs, subtitleOffsetMs)?.originalText.orEmpty()
            ext.ifBlank { embeddedCueText }
        }
    }

    LaunchedEffect(activeRawSubText, subtitleMode, bilingualSubEnabled) {
        if (!bilingualSubEnabled || activeRawSubText.isBlank()) {
            translatedSubLine = null
            return@LaunchedEffect
        }
        val wantPy = (subtitleMode == SubtitleDisplayMode.ZH_VI_PINYIN)
        translatedSubLine = ChineseViTranslator.translateCue(activeRawSubText, includePinyin = wantPy)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Hardware Media3 PlayerView with Pinch-to-Zoom & Gestures
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (videoScale * zoom).coerceIn(1f, 6f)
                        videoScale = nextScale
                        if (nextScale <= 1.02f) {
                            panX = 0f
                            panY = 0f
                        } else {
                            val maxX = size.width * (nextScale - 1f) / 2f
                            val maxY = size.height * (nextScale - 1f) / 2f
                            panX = (panX + pan.x).coerceIn(-maxX, maxX)
                            panY = (panY + pan.y).coerceIn(-maxY, maxY)
                            hudBadge = "🔍 ${"%.1f".format(nextScale)}x"
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { showHud = !showHud },
                        onDoubleTap = { offset ->
                            val seekDelta = if (offset.x < size.width / 2f) -10_000L else 10_000L
                            val target = (exoPlayer.currentPosition + seekDelta).coerceIn(0L, exoPlayer.duration.coerceAtLeast(0L))
                            exoPlayer.seekTo(target)
                            hudBadge = if (seekDelta < 0) "⏪ -10s" else "⏩ +10s"
                        },
                        onLongPress = {
                            hold2xActive = true
                            exoPlayer.playbackParameters = PlaybackParameters(2.0f)
                            hudBadge = "⏩ 2.0x Giữ"
                        },
                        onPress = {
                            tryAwaitRelease()
                            if (hold2xActive) {
                                hold2xActive = false
                                exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)
                                hudBadge = "▶ ${"%.2g".format(playbackSpeed)}x"
                            }
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        if (videoScale <= 1.05f && durationMs > 0L) {
                            val deltaMs = (dragAmount * 140f).toLong()
                            val target = (exoPlayer.currentPosition + deltaMs).coerceIn(0L, durationMs)
                            exoPlayer.seekTo(target)
                            hudBadge = "⏱ ${NativeVideoClassifier.formatMillis(target)}"
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, dragAmount ->
                        if (videoScale <= 1.05f) {
                            val isLeft = change.position.x < size.width / 2f
                            if (isLeft && activity != null) {
                                val lp = activity.window.attributes
                                val cur = if (lp.screenBrightness < 0f) 0.5f else lp.screenBrightness
                                val next = (cur - dragAmount / 700f).coerceIn(0.05f, 1.0f)
                                lp.screenBrightness = next
                                activity.window.attributes = lp
                                hudBadge = "☀️ ${(next * 100).toInt()}%"
                            } else if (!isLeft && audioManager != null) {
                                val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                val step = if (dragAmount < -14f) 1 else if (dragAmount > 14f) -1 else 0
                                if (step != 0) {
                                    val nextVol = (curVol + step).coerceIn(0, maxVol)
                                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, nextVol, 0)
                                    hudBadge = "🔊 ${(nextVol * 100) / maxVol}%"
                                }
                            }
                        }
                    }
                }
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        player = exoPlayer
                        this.resizeMode = resizeMode
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    view.resizeMode = resizeMode
                },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = videoScale,
                        scaleY = videoScale,
                        translationX = panX,
                        translationY = panY
                    )
            )
        }

        // Center Status / Buffering / Error
        if (hudBadge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xCC0D111A))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(hudBadge!!, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        } else if (isBuffering) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xAA0D111A))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("⚡ Đang nạp luồng phần cứng Media3...", color = CinemaColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        } else if (errorMessage != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xDD141824))
                    .border(1.dp, CinemaColors.Crimson.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(errorMessage!!, color = Color.White, fontSize = 12.sp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CinemaColors.Crimson)
                        .clickable { onClose() }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Quay lại trình duyệt", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Real-time Chinese-Vietnamese Bilingual Subtitle Overlay inside Hardware ExoPlayer
        val subLine = translatedSubLine
        if (bilingualSubEnabled && subLine != null && (subLine.original.isNotBlank() || subLine.vietnamese.isNotBlank())) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 18.dp, end = 18.dp, bottom = if (showHud) 128.dp else 28.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xCC060912))
                    .border(1.dp, Color(0x5538BDF8), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (subtitleMode != SubtitleDisplayMode.VI_ONLY && subLine.original.isNotBlank()) {
                    Text(
                        text = subLine.original,
                        color = Color(0xFFF8FAFC),
                        fontSize = (subtitleFontPx - 1).coerceIn(12, 21).sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
                if (subtitleMode == SubtitleDisplayMode.ZH_VI_PINYIN && subLine.pinyin.isNotBlank()) {
                    Text(
                        text = subLine.pinyin,
                        color = Color(0xFFFDE047),
                        fontSize = (subtitleFontPx - 3).coerceIn(11, 19).sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
                if (subLine.vietnamese.isNotBlank() && (subtitleMode == SubtitleDisplayMode.VI_ONLY || subLine.vietnamese != subLine.original)) {
                    Text(
                        text = subLine.vietnamese,
                        color = Color(0xFF38BDF8),
                        fontSize = (subtitleFontPx + 1).coerceIn(14, 24).sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // Clean Glass HUD Overlay
        if (showHud) {
            // Top Header
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(Color(0xAA080B12))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable { onClose() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("‹", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = request.title.ifBlank { "Trình Phát Phần Cứng ExoPlayer" },
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "⚡ Engine+ Native • $activeResolutionText • Chất lượng: $selectedQualityLabel",
                        color = CinemaColors.Emerald,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CinemaColors.Flame.copy(alpha = 0.22f))
                        .clickable { onDownloadStream(request.streamUrl, false) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("⬇️ Tải", color = CinemaColors.Flame, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Bottom Controls
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0xBB080B12))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Seekbar + time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = NativeVideoClassifier.formatMillis(positionMs),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Slider(
                        value = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f,
                        onValueChange = { frac ->
                            if (durationMs > 0L) {
                                val target = (frac * durationMs).toLong()
                                positionMs = target
                                exoPlayer.seekTo(target)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = CinemaColors.Cyan,
                            activeTrackColor = CinemaColors.Cyan,
                            inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                        )
                    )
                    Text(
                        text = NativeVideoClassifier.formatMillis(durationMs),
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }

                // Action Buttons Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ExoChip(if (isPlaying) "⏸ Dừng" else "▶ Phát", CinemaColors.Cyan) {
                        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                    }
                    ExoChip("⏪ -10s", Color.White) {
                        exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L))
                    }
                    ExoChip("⏩ +10s", Color.White) {
                        exoPlayer.seekTo((exoPlayer.currentPosition + 10_000L).coerceAtMost(durationMs.coerceAtLeast(0L)))
                    }
                    ExoChip("⚡ ${"%.2g".format(playbackSpeed)}x", CinemaColors.Gold) {
                        val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f)
                        val nextIdx = (speeds.indexOfFirst { kotlin.math.abs(it - playbackSpeed) < 0.05f } + 1) % speeds.size
                        playbackSpeed = speeds[nextIdx]
                        exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)
                    }
                    if (qualityTracks.isNotEmpty()) {
                        ExoChip("🎬 $selectedQualityLabel", CinemaColors.Emerald) {
                            showQualityPicker = !showQualityPicker
                        }
                    }
                    ExoChip(
                        when (resizeMode) {
                            AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> "📐 Tràn"
                            AspectRatioFrameLayout.RESIZE_MODE_FILL -> "📐 Đầy"
                            else -> "📐 Vừa"
                        },
                        Color.White
                    ) {
                        resizeMode = when (resizeMode) {
                            AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                            else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                        }
                    }
                    if (videoScale > 1.05f) {
                        ExoChip("🔍 1.0x", CinemaColors.Cyan) {
                            videoScale = 1f
                            panX = 0f
                            panY = 0f
                        }
                    }
                    ExoChip(
                        label = if (bilingualSubEnabled) "🇨🇳 ${subtitleMode.shortLabel}" else "🇨🇳 Phụ đề",
                        accent = if (bilingualSubEnabled) CinemaColors.Emerald else Color.White
                    ) { onOpenSubtitleSettings() }
                    ExoChip("🖼 PiP", CinemaColors.Violet) { onRequestPip() }
                    ExoChip("🔒 Kho Ẩn", CinemaColors.Emerald) { onDownloadStream(request.streamUrl, true) }
                }

                // Inline Multi-Track Quality Switcher
                if (showQualityPicker && qualityTracks.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ExoChip(
                            label = "Auto",
                            accent = if (selectedQualityLabel == "Auto") CinemaColors.Emerald else Color.White.copy(alpha = 0.7f)
                        ) {
                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                .buildUpon()
                                .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                                .build()
                            selectedQualityLabel = "Auto"
                            showQualityPicker = false
                        }
                        qualityTracks.forEach { opt ->
                            val selected = selectedQualityLabel == opt.label
                            ExoChip(
                                label = opt.label,
                                accent = if (selected) CinemaColors.Emerald else Color.White.copy(alpha = 0.75f)
                            ) {
                                val tracks = currentTracksSnapshot
                                val group = tracks?.groups?.getOrNull(opt.groupIndex)
                                if (group != null) {
                                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                        .buildUpon()
                                        .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, listOf(opt.trackIndex)))
                                        .build()
                                    selectedQualityLabel = opt.label
                                }
                                showQualityPicker = false
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExoChip(label: String, accent: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(text = label, color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
