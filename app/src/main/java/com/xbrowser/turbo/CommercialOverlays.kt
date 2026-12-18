package com.xbrowser.turbo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * #3 Màn hình chào mừng thương mại 3 bước khi mở lần đầu (First-Run Commercial Onboarding).
 */
@Composable
fun CommercialOnboardingOverlay(
    currentPreset: AppThemePreset,
    youtubeAdBlock: Boolean,
    smartLinkRepair: Boolean,
    cleanUrlEnabled: Boolean,
    isDefaultBrowser: Boolean,
    onSelectTheme: (AppThemePreset) -> Unit,
    onToggleYoutubeAdBlock: (Boolean) -> Unit,
    onToggleSmartLinkRepair: (Boolean) -> Unit,
    onToggleCleanUrl: (Boolean) -> Unit,
    onRequestDefaultBrowser: () -> Unit,
    onFinish: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val accent = CinemaColors.glassTintColor

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaColors.BgAmoled)
    ) {
        LiquidGlassAuroraBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) { idx ->
                        Box(
                            modifier = Modifier
                                .size(width = if (step == idx) 28.dp else 8.dp, height = 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (step == idx) accent
                                    else Color.White.copy(alpha = if (CinemaColors.isLightTheme) 0.45f else 0.16f)
                                )
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = if (CinemaColors.isLightTheme) 0.55f else 0.08f))
                        .clickable { onFinish() }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "Bỏ qua",
                        color = CinemaColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val heroIcon = when (step) {
                    1 -> Icons.Rounded.Shield
                    else -> Icons.Rounded.RocketLaunch
                }
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(accent.copy(alpha = 0.95f), CinemaColors.Violet.copy(alpha = 0.75f))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (step == 0) {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_foreground),
                            contentDescription = "XBrowser",
                            modifier = Modifier.size(52.dp)
                        )
                    } else {
                        Icon(
                            imageVector = heroIcon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                when (step) {
                    0 -> {
                        Text(
                            text = "Chào mừng đến XBrowser",
                            color = CinemaColors.TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Chọn phong cách giao diện kính lỏng yêu thích để bắt đầu trải nghiệm duyệt web mượt mà.",
                            color = CinemaColors.TextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 19.sp
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(
                                AppThemePreset.LIQUID_GLASS_DARK to "Tối, sâu, ánh kim dịu mắt",
                                AppThemePreset.LIQUID_GLASS_LIGHT to "Sáng, trong trẻo, dễ đọc",
                                AppThemePreset.AMOLED_CYBER to "Đen tiết kiệm pin cho màn OLED"
                            ).forEach { (preset, desc) ->
                                val selected = currentPreset == preset
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(CinemaColors.glassCardBrush(elevated = true))
                                        .border(
                                            if (selected) 1.5.dp else 1.dp,
                                            CinemaColors.glassBorderBrush(if (selected) accent else null),
                                            RoundedCornerShape(18.dp)
                                        )
                                        .clickable { onSelectTheme(preset) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ThemeMiniPreview(preset)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = preset.label,
                                            color = CinemaColors.TextPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = desc,
                                            color = CinemaColors.TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) accent else Color.Transparent)
                                            .border(
                                                width = 1.5.dp,
                                                color = if (selected) accent else CinemaColors.TextMuted,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Đang chọn",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        Text(
                            text = "Lá chắn bảo mật & sửa link",
                            color = CinemaColors.TextPrimary,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tự động chặn quảng cáo YouTube, xóa mã theo dõi URL và nhận dạng sửa link lách luật.",
                            color = CinemaColors.TextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 19.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OnboardingToggle("Chặn quảng cáo YouTube", "Cắt quảng cáo đầu/giữa video và banner tài trợ", youtubeAdBlock, onToggleYoutubeAdBlock)
                            OnboardingToggle("Tự sửa link lách luật", "Giải mã hxxp, [.], Base64 và hỏi xác nhận trước khi mở", smartLinkRepair, onToggleSmartLinkRepair)
                            OnboardingToggle("Clean URL chống theo dõi", "Tự cắt mã theo dõi, có nút Hoàn tác sau khi mở", cleanUrlEnabled, onToggleCleanUrl)
                        }
                    }

                    else -> {
                        Text(
                            text = "Sẵn sàng thay thế trình duyệt mặc định",
                            color = CinemaColors.TextPrimary,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Đặt XBrowser làm trình duyệt mặc định để mở thẳng mọi liên kết từ Zalo, Facebook, Telegram kèm chống lừa đảo và tải 128 luồng.",
                            color = CinemaColors.TextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 19.sp
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(CinemaColors.glassCardBrush(elevated = true))
                                .border(
                                    1.dp,
                                    CinemaColors.glassBorderBrush(if (isDefaultBrowser) CinemaColors.Emerald else accent),
                                    RoundedCornerShape(18.dp)
                                )
                                .clickable { onRequestDefaultBrowser() }
                                .padding(vertical = 14.dp, horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_launcher_foreground),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = if (isDefaultBrowser) "Đã là trình duyệt mặc định" else "Đặt làm trình duyệt mặc định",
                                    color = if (isDefaultBrowser) CinemaColors.Emerald else CinemaColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (isDefaultBrowser) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = CinemaColors.Emerald,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step > 0) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = if (CinemaColors.isLightTheme) 0.55f else 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                            .clickable { step-- }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Quay lại", color = CinemaColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1.5f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(accent, CinemaColors.Cyan)))
                        .clickable {
                            if (step < 2) step++ else onFinish()
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (step < 2) "Tiếp tục" else "Bắt đầu lướt web",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeMiniPreview(preset: AppThemePreset) {
    val bg = when (preset) {
        AppThemePreset.LIQUID_GLASS_DARK -> listOf(Color(0xFF0B1428), Color(0xFF1E2B57))
        AppThemePreset.LIQUID_GLASS_LIGHT -> listOf(Color(0xFFF3F7FF), Color(0xFFD7E4FB))
        AppThemePreset.AMOLED_CYBER -> listOf(Color(0xFF05060A), Color(0xFF121826))
        AppThemePreset.CRIMSON_PRO -> listOf(Color(0xFF1A1018), Color(0xFF3A1E2B))
        AppThemePreset.EMERALD_PRO -> listOf(Color(0xFF081711), Color(0xFF15362A))
        AppThemePreset.OCEAN_GLASS -> listOf(Color(0xFF071827), Color(0xFF153656))
        AppThemePreset.DAYLIGHT_PRO -> listOf(Color(0xFFF7F9FD), Color(0xFFE1E8F4))
    }
    val accent = when (preset) {
        AppThemePreset.LIQUID_GLASS_DARK -> Color(0xFF4F8DFF)
        AppThemePreset.LIQUID_GLASS_LIGHT -> Color(0xFF2563EB)
        AppThemePreset.AMOLED_CYBER -> Color(0xFF62B6FF)
        AppThemePreset.CRIMSON_PRO -> Color(0xFFFF7A5C)
        AppThemePreset.EMERALD_PRO -> Color(0xFF45D6A0)
        AppThemePreset.OCEAN_GLASS -> Color(0xFF62B6FF)
        AppThemePreset.DAYLIGHT_PRO -> Color(0xFF2563EB)
    }
    Box(
        modifier = Modifier
            .size(width = 68.dp, height = 50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(bg))
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
                .size(width = 40.dp, height = 13.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Color.White.copy(alpha = 0.22f))
                .border(1.dp, accent.copy(alpha = 0.75f), RoundedCornerShape(7.dp))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 7.dp)
                .size(width = 32.dp, height = 8.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Color.White.copy(alpha = 0.18f))
                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(5.dp))
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 8.dp)
                .size(12.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.55f))
        )
    }
}

@Composable
private fun OnboardingToggle(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CinemaColors.glassCardBrush(elevated = true))
            .border(1.dp, CinemaColors.glassBorderBrush(), RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = CinemaColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = CinemaColors.TextSecondary, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CinemaColors.glassTintColor
            )
        )
    }
}

/**
 * #2 #5 #6 Trung Tâm Quyền Riêng Tư, Bộ Lọc Quảng Cáo Động & Quản Lý Bộ Nhớ (Privacy & Health Dashboard).
 */
@Composable
fun PrivacyDashboardOverlay(
    stats: PrivacyStatsSnapshot,
    storage: StorageUsageSnapshot,
    dynamicDomainCount: Int,
    dynamicLastUpdateMs: Long,
    isUpdatingFilters: Boolean,
    lastCrashLog: String,
    onUpdateDynamicFilters: () -> Unit,
    onClearWebCache: () -> Unit,
    onResetStats: () -> Unit,
    onClearCrashLog: () -> Unit,
    onDismiss: () -> Unit,
    dynamicFilterError: String? = null
) {
    val locale = LocalConfiguration.current.locales[0]
    val updatedLabel = if (dynamicLastUpdateMs > 0L) {
        SimpleDateFormat("HH:mm dd/MM/yyyy", locale).format(Date(dynamicLastUpdateMs))
    } else "Chưa cập nhật"
    var showAdvanced by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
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
                .padding(top = 48.dp)
                .clip(sheetShape)
                .background(CinemaColors.Surface)
                .border(1.dp, CinemaColors.glassBorderBrush(), sheetShape)
                .clickable(enabled = false) {}
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SheetHeader(
                title = "Trung tâm quyền riêng tư",
                subtitle = "Số liệu bảo vệ trên thiết bị này",
                icon = Icons.Rounded.PrivacyTip,
                onClose = onDismiss
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrivacyStatCard("Quảng cáo đã chặn", stats.adsBlocked.toString(), Modifier.weight(1f))
                PrivacyStatCard("Trình theo dõi đã xoá", stats.trackersStripped.toString(), Modifier.weight(1f))
                PrivacyStatCard(
                    "Dữ liệu tiết kiệm",
                    String.format(Locale.US, "%.1f MB", stats.estimatedDataSavedMb),
                    Modifier.weight(1f)
                )
            }

            val extraTiles = listOf(
                "Cửa sổ bật lên đã chặn" to stats.popupsBlocked,
                "Liên kết đã sửa" to stats.linksRepaired,
                "Chặn lừa đảo" to stats.phishingBlocked
            ).filter { it.second > 0L }
            if (extraTiles.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    extraTiles.chunked(3).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowItems.forEach { (label, value) ->
                                PrivacyStatCard(label, value.toString(), Modifier.weight(1f))
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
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
                    text = "Bộ lọc quảng cáo",
                    color = CinemaColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                val filterStatus = when {
                    isUpdatingFilters -> "Đang tải bộ lọc..."
                    dynamicDomainCount > 0 -> "Đã nạp $dynamicDomainCount tên miền • cập nhật $updatedLabel"
                    !dynamicFilterError.isNullOrBlank() -> "Lỗi: $dynamicFilterError"
                    else -> "Chưa có dữ liệu bộ lọc"
                }
                Text(
                    text = filterStatus,
                    color = if (!dynamicFilterError.isNullOrBlank() && dynamicDomainCount == 0) CinemaColors.Crimson else CinemaColors.TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                SecondaryActionButton(
                    text = when {
                        isUpdatingFilters -> "Đang tải..."
                        dynamicDomainCount > 0 && dynamicFilterError.isNullOrBlank() -> "Cập nhật bộ lọc"
                        else -> "Thử lại"
                    },
                    icon = Icons.Rounded.Refresh,
                    enabled = !isUpdatingFilters,
                    onClick = onUpdateDynamicFilters,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SecondaryActionButton(
                text = if (showAdvanced) "Thu gọn mục nâng cao" else "Nâng cao",
                icon = Icons.Rounded.Tune,
                onClick = { showAdvanced = !showAdvanced },
                modifier = Modifier.fillMaxWidth()
            )

            if (showAdvanced) {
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
                        text = "Bộ nhớ đệm & dữ liệu",
                        color = CinemaColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Bộ nhớ đệm web: ${fmtCommBytes(storage.webCacheBytes)} • Kho ẩn: ${fmtCommBytes(storage.vaultBytes)} • Tiện ích: ${fmtCommBytes(storage.addonsBytes)}",
                        color = CinemaColors.TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryActionButton(
                            text = "Xoá bộ nhớ đệm",
                            onClick = onClearWebCache,
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryActionButton(
                            text = "Đặt lại thống kê",
                            onClick = { showResetConfirm = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CinemaColors.SurfaceHigh)
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Chẩn đoán lỗi",
                        color = CinemaColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (lastCrashLog.isBlank()) "Không có sự cố nào được ghi nhận" else "Đã ghi nhận sự cố trước đó",
                        color = CinemaColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    if (lastCrashLog.isNotBlank()) {
                        Text(
                            text = lastCrashLog.take(220),
                            color = CinemaColors.TextMuted,
                            fontSize = 11.sp,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        SecondaryActionButton(
                            text = "Xoá nhật ký",
                            onClick = onClearCrashLog,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        if (showResetConfirm) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC040812))
                    .clickable { showResetConfirm = false },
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
                        text = "Đặt lại thống kê?",
                        color = CinemaColors.TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Xoá vĩnh viễn toàn bộ số liệu quảng cáo đã chặn, trình theo dõi đã xoá, liên kết đã sửa, cảnh báo lừa đảo và dữ liệu tiết kiệm. Không thể hoàn tác.",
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
                            onClick = { showResetConfirm = false },
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF991B1B))
                                .clickable {
                                    showResetConfirm = false
                                    onResetStats()
                                }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Đặt lại",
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
private fun PrivacyStatCard(label: String, value: String, modifier: Modifier) {
    Column(
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CinemaColors.BgAmoled)
            .border(1.dp, CinemaColors.Border, RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(value, color = CinemaColors.TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            label,
            color = CinemaColors.TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            textAlign = TextAlign.Center,
            lineHeight = 13.sp
        )
    }
}

/**
 * #9 Két Mật Khẩu Mã Hóa AES-256-GCM & Tự Động Điền Form.
 */
@Composable
fun PasswordVaultOverlay(
    currentHost: String,
    credentials: List<SavedCredential>,
    unlocked: Boolean,
    onRequestUnlock: () -> Unit,
    onAddCredential: (host: String, user: String, pass: String) -> Unit,
    onAutofill: (SavedCredential) -> Unit,
    onCopyPassword: (String) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var hostInput by remember(currentHost) { mutableStateOf(currentHost) }
    var userInput by remember { mutableStateOf("") }
    var passInput by remember { mutableStateOf("") }
    val sheetShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    val canSave = hostInput.isNotBlank() && userInput.isNotBlank() && passInput.isNotEmpty()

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
                .padding(top = 56.dp)
                .clip(sheetShape)
                .background(CinemaColors.Surface)
                .border(1.dp, CinemaColors.glassBorderBrush(), sheetShape)
                .clickable(enabled = false) {}
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SheetHeader(
                title = "Két mật khẩu (${credentials.size})",
                subtitle = "Lưu an toàn trên thiết bị • Tự điền một chạm",
                icon = Icons.Rounded.Key,
                onClose = onDismiss
            )

            if (!unlocked) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CinemaColors.SurfaceHigh)
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(18.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(CinemaColors.Gold.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = CinemaColors.Gold,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        text = "Két mật khẩu đang khoá",
                        color = CinemaColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    PrimaryActionButton(
                        text = "Mở khoá",
                        icon = Icons.Rounded.LockOpen,
                        onClick = onRequestUnlock,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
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
                        text = "Lưu tài khoản mới",
                        color = CinemaColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    VaultInputBox(hostInput, { hostInput = it }, "Tên miền (vd: facebook.com)")
                    VaultInputBox(userInput, { userInput = it }, "Tên đăng nhập / Email / SĐT")
                    VaultInputBox(passInput, { passInput = it }, "Mật khẩu")
                    SecondaryActionButton(
                        text = "Tạo mật khẩu mạnh",
                        onClick = { passInput = PasswordVaultManager.generateStrongPassword(16) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    PrimaryActionButton(
                        text = "Lưu mật khẩu",
                        enabled = canSave,
                        noteBelow = if (canSave) null else "Nhập đủ tên miền, tài khoản và mật khẩu để lưu.",
                        onClick = {
                            if (canSave) {
                                onAddCredential(hostInput, userInput, passInput)
                                userInput = ""
                                passInput = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val sorted = credentials.sortedByDescending {
                    currentHost.isNotBlank() && it.host.equals(currentHost, true)
                }
                if (sorted.isEmpty()) {
                    Text(
                        text = "Chưa có mật khẩu nào được lưu.",
                        color = CinemaColors.TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((sorted.size * 76).coerceIn(84, 280).dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sorted, key = { it.id }) { cred ->
                            val isCurrentSite = currentHost.isNotBlank() && cred.host.equals(currentHost, true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CinemaColors.SurfaceHigh)
                                    .border(
                                        1.dp,
                                        if (isCurrentSite) CinemaColors.Emerald.copy(alpha = 0.6f) else CinemaColors.Border,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cred.host,
                                        color = CinemaColors.TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${cred.username} • ••••••••",
                                        color = CinemaColors.TextSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CinemaColors.Emerald.copy(alpha = 0.14f))
                                        .clickable { onAutofill(cred) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LockOpen,
                                        contentDescription = "Điền mật khẩu cho ${cred.host}",
                                        tint = CinemaColors.Emerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CinemaColors.Surface)
                                        .clickable { onCopyPassword(cred.password) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Sao chép mật khẩu ${cred.host}",
                                        tint = CinemaColors.TextSecondary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CinemaColors.Crimson.copy(alpha = 0.14f))
                                        .clickable { onDelete(cred.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Xoá mật khẩu ${cred.host}",
                                        tint = CinemaColors.Crimson,
                                        modifier = Modifier.size(18.dp)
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
private fun VaultInputBox(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(CinemaColors.BgAmoled)
            .border(1.dp, CinemaColors.Border, RoundedCornerShape(9.dp))
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) Text(placeholder, color = CinemaColors.TextMuted, fontSize = 11.sp)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(color = CinemaColors.TextPrimary, fontSize = 12.sp),
            cursorBrush = SolidColor(CinemaColors.Gold),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * #7 Cảnh Báo Lừa Đảo & Chứng Chỉ SSL Không An Toàn (Anti-Phishing & SSL Shield).
 */
@Composable
fun PhishingWarningOverlay(
    alert: PhishingAlert,
    onGoBackSafe: () -> Unit,
    onProceedAnyway: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF51A050A))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF220A12))
                .border(1.5.dp, CinemaColors.Crimson, RoundedCornerShape(22.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("🚨", fontSize = 48.sp)
            Text(
                text = "Cảnh Báo Trang Web Nguy Hiểm!",
                color = CinemaColors.Crimson,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = alert.host.ifBlank { alert.url },
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = alert.reason,
                color = Color(0xFFFFCDD2),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CinemaColors.Emerald)
                    .clickable { onGoBackSafe() }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("🛡 Quay Lại An Toàn (Khuyên Dùng)", color = Color(0xFF05060A), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
            Text(
                text = "Tôi hiểu rủi ro, vẫn tiếp tục truy cập ›",
                color = Color(0xFFFF8A80),
                fontSize = 11.sp,
                modifier = Modifier.clickable { onProceedAnyway() }.padding(6.dp)
            )
        }
    }
}

private fun fmtCommBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
    bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
    else -> "$bytes B"
}
