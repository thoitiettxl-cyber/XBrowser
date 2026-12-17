package com.xbrowser.turbo

import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import java.util.Locale
import kotlin.math.roundToInt

/**
 * #3 Cài đặt quyền riêng cho từng trang web (Per-Site Controls).
 */
@Composable
fun PerSiteControlsOverlay(
    host: String,
    initialRule: SiteSettingsRule,
    globalAdBlock: Boolean,
    globalDesktop: Boolean,
    globalTextZoom: Int,
    onSave: (SiteSettingsRule) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    var rule by remember(host, initialRule) { mutableStateOf(initialRule) }
    val effAdBlock = rule.adBlockOverride ?: globalAdBlock
    val effDesktop = rule.desktopOverride ?: globalDesktop
    val effZoom = rule.textZoomOverride ?: globalTextZoom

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
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(CinemaColors.glassCardBrush(elevated = true))
                .border(1.dp, CinemaColors.glassBorderBrush(), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🛡️ Quyền & Tùy Chỉnh Trang Này",
                        color = CinemaColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = host.ifBlank { "Tên miền hiện tại" },
                        color = CinemaColors.Cyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "Đóng",
                    color = CinemaColors.Cyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onDismiss() }.padding(4.dp)
                )
            }

            HorizontalDivider(color = CinemaColors.Border)

            PerSiteToggleItem(
                title = "🛡️ Chặn Quảng Cáo Trên Trang Này",
                subtitle = if (rule.adBlockOverride == null) "Đang theo mặc định toàn app" else "Đã tùy chỉnh riêng cho $host",
                checked = effAdBlock
            ) { rule = rule.copy(adBlockOverride = it) }

            PerSiteToggleItem(
                title = "⚡ Cho Phép JavaScript",
                subtitle = "Tắt để đọc trang siêu nhẹ & chặn script nặng",
                checked = rule.javascriptEnabled
            ) { rule = rule.copy(javascriptEnabled = it) }

            PerSiteToggleItem(
                title = "🍪 Cho Phép Cookie Trang Này",
                subtitle = "Tắt để hạn chế theo dõi phiên trên tên miền này",
                checked = rule.cookiesEnabled
            ) { rule = rule.copy(cookiesEnabled = it) }

            PerSiteToggleItem(
                title = "🖥 Luôn Mở Bản Máy Tính (PC)",
                subtitle = "Tự bật giao diện PC mỗi khi truy cập $host",
                checked = effDesktop
            ) { rule = rule.copy(desktopOverride = it) }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CinemaColors.SurfaceHigh)
                    .border(1.dp, CinemaColors.Border, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("🔤 Cỡ Chữ Riêng Trang Này", color = CinemaColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Hiện tại: $effZoom%", color = CinemaColors.TextSecondary, fontSize = 10.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = " − ",
                        color = CinemaColors.Cyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CinemaColors.BgAmoled)
                            .clickable { rule = rule.copy(textZoomOverride = (effZoom - 10).coerceIn(80, 150)) }
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                    Text("$effZoom%", color = CinemaColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = " + ",
                        color = CinemaColors.Cyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CinemaColors.BgAmoled)
                            .clickable { rule = rule.copy(textZoomOverride = (effZoom + 10).coerceIn(80, 150)) }
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CinemaColors.BgAmoled)
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(12.dp))
                        .clickable { onReset() }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("↺ Mặc định", color = CinemaColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .weight(1.4f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CinemaColors.Emerald.copy(alpha = 0.2f))
                        .border(1.dp, CinemaColors.Emerald, RoundedCornerShape(12.dp))
                        .clickable { onSave(rule) }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✅ Áp Dụng & Tải Lại", color = CinemaColors.Emerald, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun PerSiteToggleItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CinemaColors.SurfaceHigh)
            .border(1.dp, CinemaColors.Border, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, color = CinemaColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = CinemaColors.TextSecondary, fontSize = 10.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CinemaColors.Cyan,
                uncheckedThumbColor = CinemaColors.TextSecondary,
                uncheckedTrackColor = CinemaColors.BgAmoled
            )
        )
    }
}

/**
 * #5 Thanh đọc báo bằng giọng nói TTS nổi (Read Aloud Mini Bar).
 */
@Composable
fun ReadAloudMiniBar(
    state: ReadAloudState,
    onTogglePlay: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onCycleSpeed: () -> Unit,
    onStop: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(CinemaColors.glassCardBrush(elevated = true))
            .border(1.dp, CinemaColors.glassBorderBrush(CinemaColors.Emerald), RoundedCornerShape(15.dp))
            .padding(horizontal = 11.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = "🔊 Đọc báo (${state.currentChunkIndex + 1}/${state.totalChunks.coerceAtLeast(1)}) • ${state.title}",
                    color = CinemaColors.Emerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = state.currentTextSnippet,
                    color = CinemaColors.TextSecondary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                MiniBarPill("⏮", CinemaColors.TextPrimary, onPrev)
                MiniBarPill(if (state.isSpeaking) "⏸" else "▶", CinemaColors.Emerald, onTogglePlay)
                MiniBarPill("⏭", CinemaColors.TextPrimary, onNext)
                MiniBarPill("${String.format(Locale.US, "%.1f", state.speechRate)}x", CinemaColors.Cyan, onCycleSpeed)
                MiniBarPill("✕", CinemaColors.Crimson, onStop)
            }
        }
    }
}

/**
 * #11 Menu AI nổi khi bôi đen chữ trên trang web (Smart Text Selection Bar).
 */
@Composable
fun SmartSelectionAiBar(
    selectedText: String,
    repairedLink: LinkRepairResult? = null,
    translatedResult: String?,
    isTranslating: Boolean,
    onOpenRepairedLink: (String) -> Unit = {},
    onAskGemini: (String) -> Unit,
    onTranslate: (String) -> Unit,
    onReadAloud: (String) -> Unit,
    onSearchGoogle: (String) -> Unit,
    onCopy: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CinemaColors.glassCardBrush(elevated = true))
            .border(1.dp, CinemaColors.glassBorderBrush(Color(0xFF8B5CF6)), RoundedCornerShape(16.dp))
            .padding(horizontal = 11.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "✍️ \"${selectedText.take(65)}\"",
                color = CinemaColors.TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 6.dp)
            )
            Text(
                text = "✕",
                color = CinemaColors.TextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onDismiss() }.padding(horizontal = 4.dp)
            )
        }

        if (isTranslating || !translatedResult.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CinemaColors.BgAmoled.copy(alpha = 0.85f))
                    .border(1.dp, CinemaColors.Cyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Text(
                    text = if (isTranslating) "🌐 Đang dịch sang Tiếng Việt..." else "🇻🇳 ${translatedResult.orEmpty()}",
                    color = CinemaColors.Cyan,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        if (repairedLink != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CinemaColors.Emerald.copy(alpha = 0.16f))
                    .border(1.dp, CinemaColors.Emerald, RoundedCornerShape(10.dp))
                    .clickable { onOpenRepairedLink(repairedLink.repairedUrl) }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "🔗 ${repairedLink.reason}",
                        color = CinemaColors.Emerald,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = repairedLink.repairedUrl,
                        color = CinemaColors.TextPrimary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "Mở ngay ›",
                    color = CinemaColors.Emerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (repairedLink != null) {
                MiniBarPill("🔗 Mở link đã sửa", CinemaColors.Emerald) { onOpenRepairedLink(repairedLink.repairedUrl) }
            }
            MiniBarPill("✨ Hỏi Gemini", Color(0xFFC4B5FD)) { onAskGemini(selectedText) }
            MiniBarPill("🌐 Dịch nhanh", CinemaColors.Cyan) { onTranslate(selectedText) }
            MiniBarPill("🔊 Đọc to", CinemaColors.Emerald) { onReadAloud(selectedText) }
            MiniBarPill("🔍 Tìm Google", CinemaColors.Gold) { onSearchGoogle(selectedText) }
            MiniBarPill("📋 Chép", CinemaColors.TextPrimary) { onCopy(selectedText) }
        }
    }
}

/**
 * #9 Cửa sổ Video Nổi Thu Nhỏ trong App (In-App Floating Mini Player) kéo thả tự do.
 */
@Composable
fun InAppMiniVideoOverlay(
    title: String,
    streamUrl: String,
    onExpand: () -> Unit,
    onClose: () -> Unit
) {
    var posX by remember { mutableFloatStateOf(24f) }
    var posY by remember { mutableFloatStateOf(160f) }
    var isPlaying by remember { mutableStateOf(true) }
    var vvRef by remember { mutableStateOf<VideoView?>(null) }

    Box(
        modifier = Modifier
            .offset { IntOffset(posX.roundToInt(), posY.roundToInt()) }
            .width(228.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xF0080B14))
            .border(1.5.dp, CinemaColors.Cyan.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    posX = (posX + dragAmount.x).coerceIn(0f, 800f)
                    posY = (posY + dragAmount.y).coerceIn(0f, 1600f)
                }
            }
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            setVideoPath(streamUrl)
                            setOnPreparedListener { mp ->
                                mp.isLooping = true
                                start()
                                isPlaying = true
                            }
                            vvRef = this
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.ifBlank { "Video nổi" },
                    color = CinemaColors.TextPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 4.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isPlaying) "⏸" else "▶",
                        color = CinemaColors.Cyan,
                        fontSize = 13.sp,
                        modifier = Modifier.clickable {
                            vvRef?.let { vv ->
                                if (vv.isPlaying) {
                                    vv.pause()
                                    isPlaying = false
                                } else {
                                    vv.start()
                                    isPlaying = true
                                }
                            }
                        }
                    )
                    Text(
                        text = "⛶",
                        color = CinemaColors.Emerald,
                        fontSize = 13.sp,
                        modifier = Modifier.clickable { onExpand() }
                    )
                    Text(
                        text = "✕",
                        color = CinemaColors.Crimson,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onClose() }
                    )
                }
            }
        }
    }
}

/**
 * #8 Hàng đợi Tải Nền có Tạm Dừng / Tiếp Tục (Pause / Resume Download Queue Overlay).
 */
@Composable
fun DownloadQueueOverlay(
    tasks: List<DownloadQueueTask>,
    onPause: (String) -> Unit,
    onResume: (String) -> Unit,
    onCancel: (String) -> Unit,
    onDismiss: () -> Unit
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
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(CinemaColors.glassCardBrush(elevated = true))
                .border(1.dp, CinemaColors.glassBorderBrush(CinemaColors.Flame), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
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
                        text = "🚀 Hàng Đợi Tải Nền (${tasks.size})",
                        color = CinemaColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Hỗ trợ Tạm dừng / Tiếp tục (Range Resume) & giữ kết nối khi tắt màn hình",
                        color = CinemaColors.TextSecondary,
                        fontSize = 10.sp
                    )
                }
                Text(
                    text = "Đóng",
                    color = CinemaColors.Cyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onDismiss() }.padding(4.dp)
                )
            }

            HorizontalDivider(color = CinemaColors.Border)

            if (tasks.isEmpty()) {
                Text(
                    text = "Chưa có tác vụ tải nào trong hàng đợi.\nDùng nút Tải hoặc Thanh Tải Đính Kèm để thêm tệp vào hàng đợi tải nền.",
                    color = CinemaColors.TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 18.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((tasks.size * 98).coerceIn(110, 360).dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(13.dp))
                                .background(CinemaColors.BgAmoled)
                                .border(1.dp, CinemaColors.Border, RoundedCornerShape(13.dp))
                                .padding(11.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = task.fileName,
                                    color = CinemaColors.TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f).padding(end = 6.dp)
                                )
                                Text(
                                    text = task.status.label,
                                    color = when (task.status) {
                                        QueueTaskStatus.RUNNING -> CinemaColors.Flame
                                        QueueTaskStatus.COMPLETED -> CinemaColors.Emerald
                                        QueueTaskStatus.PAUSED -> CinemaColors.Gold
                                        QueueTaskStatus.FAILED -> CinemaColors.Crimson
                                        QueueTaskStatus.QUEUED -> CinemaColors.Cyan
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            LinearProgressIndicator(
                                progress = {
                                    if (task.status == QueueTaskStatus.COMPLETED) 1f
                                    else (task.progressPercent / 100f).coerceIn(0f, 1f)
                                },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(99.dp)),
                                color = if (task.status == QueueTaskStatus.COMPLETED) CinemaColors.Emerald else CinemaColors.Flame,
                                trackColor = CinemaColors.SurfaceHigh
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val speedMb = task.speedBytesPerSec / (1024.0 * 1024.0)
                                val sub = if (task.status == QueueTaskStatus.FAILED && task.errorMessage.isNotBlank()) {
                                    task.errorMessage
                                } else {
                                    "${task.progressPercent}% • ${String.format(Locale.US, "%.1f", speedMb)} MB/s • ${if (task.saveToVault) "Kho Ẩn" else "Download"}"
                                }
                                Text(
                                    text = sub,
                                    color = CinemaColors.TextSecondary,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (task.status == QueueTaskStatus.RUNNING) {
                                        MiniBarPill("⏸ Dừng", CinemaColors.Gold) { onPause(task.id) }
                                    } else if (task.status == QueueTaskStatus.PAUSED || task.status == QueueTaskStatus.FAILED) {
                                        MiniBarPill("▶ Tiếp", CinemaColors.Emerald) { onResume(task.id) }
                                    }
                                    MiniBarPill("✕", CinemaColors.Crimson) { onCancel(task.id) }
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
private fun MiniBarPill(label: String, color: Color, onClick: () -> Unit) {
    Text(
        text = label,
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CinemaColors.Surface)
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}
