package com.xbrowser.turbo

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
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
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
                    0 -> Icons.Rounded.Palette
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
                    Icon(
                        imageVector = heroIcon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                when (step) {
                    0 -> {
                        Text(
                            text = "Chào mừng đến XBrowser Turbo",
                            color = CinemaColors.TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Chọn phong cách giao diện Kính Lỏng yêu thích để bắt đầu trải nghiệm duyệt web mượt mà.",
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
                                        .padding(horizontal = 16.dp, vertical = 13.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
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
                            OnboardingToggle("Chặn quảng cáo YouTube", "Cắt QC đầu/giữa video & banner tài trợ", youtubeAdBlock, onToggleYoutubeAdBlock)
                            OnboardingToggle("Tự sửa link lách luật", "Sửa hxxp, [.], 'chấm com', Base64 tự động", smartLinkRepair, onToggleSmartLinkRepair)
                            OnboardingToggle("Clean URL chống theo dõi", "Tự cắt fbclid, gclid, utm_* khỏi mọi link", cleanUrlEnabled, onToggleCleanUrl)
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
                            text = "Đặt XBrowser Turbo làm trình duyệt mặc định để mở thẳng mọi liên kết từ Zalo, Facebook, Telegram kèm chống lừa đảo & tải 128 luồng.",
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
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = if (isDefaultBrowser) CinemaColors.Emerald else accent,
                                    modifier = Modifier.size(20.dp)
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
    onDismiss: () -> Unit
) {
    val updatedLabel = if (dynamicLastUpdateMs > 0L) {
        SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault()).format(Date(dynamicLastUpdateMs))
    } else "Chưa cập nhật"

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
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(CinemaColors.glassCardBrush(elevated = true))
                .border(1.dp, CinemaColors.glassBorderBrush(CinemaColors.Emerald), RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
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
                Column {
                    Text(
                        text = "📊 Trung Tâm Quyền Riêng Tư & Hệ Thống",
                        color = CinemaColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Thống kê bảo vệ thời gian thực, bộ lọc ABPVN/EasyList & tối ưu RAM/Cache",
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

            // Stats Hero Tiles
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrivacyStatCard("🛡 QC Đã Chặn", stats.adsBlocked.toString(), CinemaColors.Emerald, Modifier.weight(1f))
                PrivacyStatCard("🚫 Popup Khóa", stats.popupsBlocked.toString(), CinemaColors.Flame, Modifier.weight(1f))
                PrivacyStatCard("🧹 Tracker Xóa", stats.trackersStripped.toString(), CinemaColors.Cyan, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrivacyStatCard("🔗 Link Sửa", stats.linksRepaired.toString(), CinemaColors.Violet, Modifier.weight(1f))
                PrivacyStatCard("🚨 Chặn Lừa Đảo", stats.phishingBlocked.toString(), CinemaColors.Crimson, Modifier.weight(1f))
                PrivacyStatCard(
                    "⚡ Data Tiết Kiệm",
                    String.format(Locale.US, "%.1f MB", stats.estimatedDataSavedMb),
                    CinemaColors.Gold,
                    Modifier.weight(1f)
                )
            }

            // Dynamic Filter List Auto-Update Card (#6)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CinemaColors.SurfaceHigh)
                    .border(1.dp, CinemaColors.Emerald.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(13.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("🌐 Bộ Lọc Chặn QC Động (ABPVN + AdList)", color = CinemaColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Đang nạp: $dynamicDomainCount tên miền • Cập nhật: $updatedLabel",
                            color = CinemaColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaColors.Emerald.copy(alpha = 0.2f))
                            .border(1.dp, CinemaColors.Emerald, RoundedCornerShape(10.dp))
                            .clickable(enabled = !isUpdatingFilters) { onUpdateDynamicFilters() }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = if (isUpdatingFilters) "Đang tải..." else "🔄 Cập nhật",
                            color = CinemaColors.Emerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Storage & Cache Manager (#2)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CinemaColors.SurfaceHigh)
                    .border(1.dp, CinemaColors.Border, RoundedCornerShape(14.dp))
                    .padding(13.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("💾 Quản Lý Bộ Nhớ & Cache Trình Duyệt", color = CinemaColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Cache Web: ${fmtCommBytes(storage.webCacheBytes)} • Kho Ẩn: ${fmtCommBytes(storage.vaultBytes)} • Add-on: ${fmtCommBytes(storage.addonsBytes)}",
                    color = CinemaColors.TextSecondary,
                    fontSize = 11.sp
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1.3f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaColors.Cyan.copy(alpha = 0.18f))
                            .border(1.dp, CinemaColors.Cyan, RoundedCornerShape(10.dp))
                            .clickable { onClearWebCache() }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🧹 Dọn Cache (Giữ Đăng Nhập)", color = CinemaColors.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.7f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaColors.BgAmoled)
                            .border(1.dp, CinemaColors.Border, RoundedCornerShape(10.dp))
                            .clickable { onResetStats() }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("↺ Đặt lại", color = CinemaColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Crash Guard Health (#2)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CinemaColors.BgAmoled)
                    .border(1.dp, CinemaColors.Border, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (lastCrashLog.isBlank()) "✅ Crash Guard: Ổn định (0 sự cố)" else "⚠️ Crash Guard: Đã ghi nhận sự cố trước đó",
                        color = if (lastCrashLog.isBlank()) CinemaColors.Emerald else CinemaColors.Gold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (lastCrashLog.isNotBlank()) {
                        Text(
                            text = "Xóa log",
                            color = CinemaColors.Crimson,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onClearCrashLog() }.padding(4.dp)
                        )
                    }
                }
                if (lastCrashLog.isNotBlank()) {
                    Text(
                        text = lastCrashLog.take(220),
                        color = CinemaColors.TextMuted,
                        fontSize = 10.sp,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyStatCard(label: String, value: String, accent: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(CinemaColors.BgAmoled)
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(13.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(value, color = accent, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        Text(label, color = CinemaColors.TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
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
                .padding(top = 56.dp)
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(CinemaColors.glassCardBrush(elevated = true))
                .border(1.dp, CinemaColors.glassBorderBrush(CinemaColors.Gold), RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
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
                Column {
                    Text("🔑 Két Mật Khẩu AES-256 (${credentials.size})", color = CinemaColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Lưu mã hóa cục bộ AndroidKeyStore • Tự điền 1 chạm", color = CinemaColors.TextSecondary, fontSize = 10.sp)
                }
                Text("Đóng", color = CinemaColors.Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onDismiss() }.padding(4.dp))
            }

            HorizontalDivider(color = CinemaColors.Border)

            if (!unlocked) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CinemaColors.BgAmoled)
                        .border(1.dp, CinemaColors.Gold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("🔐", fontSize = 36.sp)
                    Text("Két Mật Khẩu Đang Khóa", color = CinemaColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(CinemaColors.Gold.copy(alpha = 0.2f))
                            .border(1.dp, CinemaColors.Gold, RoundedCornerShape(12.dp))
                            .clickable { onRequestUnlock() }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text("👆 Mở Khóa Bằng Vân Tay / PIN", color = CinemaColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            } else {
                // Add New Credential + Strong Generator
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CinemaColors.SurfaceHigh)
                        .border(1.dp, CinemaColors.Border, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("➕ Lưu Tài Khoản Mới", color = CinemaColors.Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    VaultInputBox(hostInput, { hostInput = it }, "Tên miền (vd: facebook.com)")
                    VaultInputBox(userInput, { userInput = it }, "Tên đăng nhập / Email / SĐT")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.weight(1f)) {
                            VaultInputBox(passInput, { passInput = it }, "Mật khẩu")
                        }
                        Text(
                            text = "🎲 Tạo mạnh",
                            color = CinemaColors.Cyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(CinemaColors.Cyan.copy(alpha = 0.16f))
                                .border(1.dp, CinemaColors.Cyan, RoundedCornerShape(9.dp))
                                .clickable { passInput = PasswordVaultManager.generateStrongPassword(16) }
                                .padding(horizontal = 9.dp, vertical = 9.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaColors.Emerald.copy(alpha = 0.2f))
                            .border(1.dp, CinemaColors.Emerald, RoundedCornerShape(10.dp))
                            .clickable {
                                if (hostInput.isNotBlank() && userInput.isNotBlank() && passInput.isNotEmpty()) {
                                    onAddCredential(hostInput, userInput, passInput)
                                    userInput = ""
                                    passInput = ""
                                }
                            }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("💾 Lưu Mã Hóa AES-256", color = CinemaColors.Emerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Credentials List (matching currentHost first)
                val sorted = credentials.sortedByDescending {
                    currentHost.isNotBlank() && it.host.equals(currentHost, true)
                }
                if (sorted.isEmpty()) {
                    Text(
                        text = "Chưa có mật khẩu nào được lưu.",
                        color = CinemaColors.TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((sorted.size * 84).coerceIn(90, 290).dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sorted, key = { it.id }) { cred ->
                            val isCurrentSite = currentHost.isNotBlank() && cred.host.equals(currentHost, true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(CinemaColors.BgAmoled)
                                    .border(
                                        1.dp,
                                        if (isCurrentSite) CinemaColors.Emerald else CinemaColors.Border,
                                        RoundedCornerShape(13.dp)
                                    )
                                    .padding(horizontal = 11.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = (if (isCurrentSite) "⭐ " else "🌐 ") + cred.host,
                                        color = CinemaColors.TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${cred.username} • ••••••••",
                                        color = CinemaColors.TextSecondary,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "⚡ Điền",
                                    color = CinemaColors.Emerald,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CinemaColors.Emerald.copy(alpha = 0.16f))
                                        .clickable { onAutofill(cred) }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                                Text(
                                    text = "📋",
                                    fontSize = 12.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CinemaColors.SurfaceHigh)
                                        .clickable { onCopyPassword(cred.password) }
                                        .padding(horizontal = 7.dp, vertical = 5.dp)
                                )
                                Text(
                                    text = "✕",
                                    color = CinemaColors.Crimson,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CinemaColors.Crimson.copy(alpha = 0.16f))
                                        .clickable { onDelete(cred.id) }
                                        .padding(horizontal = 7.dp, vertical = 5.dp)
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
