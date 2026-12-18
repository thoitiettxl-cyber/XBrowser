package com.xbrowser.turbo

import android.webkit.WebViewClient
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import com.xbrowser.turbo.liquid.lens
import com.xbrowser.turbo.liquid.vibrancy
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.blur
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.highlight.BloomStroke
import top.yukonga.miuix.kmp.blur.highlight.Highlight
import top.yukonga.miuix.kmp.blur.highlight.LightPosition
import top.yukonga.miuix.kmp.blur.highlight.LightSource

/**
 * Soft aurora mesh behind the liquid glass chrome. Gives the backdrop blur
 * real colour variation to refract instead of a flat dark wall.
 */
@Composable
fun LiquidGlassAuroraBackground(modifier: Modifier = Modifier) {
    val dark = !CinemaColors.isLightTheme
    val base = if (dark) Color(0xFF060913) else CinemaColors.BgAmoled
    val tint = CinemaColors.glassTintColor
    val violet = CinemaColors.Violet
    val cyan = CinemaColors.Cyan
    val emerald = CinemaColors.Emerald

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(base)
        val w = size.width
        val h = size.height
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tint.copy(alpha = if (dark) 0.34f else 0.24f), Color.Transparent),
                center = Offset(w * 0.12f, h * 0.10f),
                radius = w * 1.05f,
            ),
            radius = w * 1.05f,
            center = Offset(w * 0.12f, h * 0.10f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(violet.copy(alpha = if (dark) 0.26f else 0.18f), Color.Transparent),
                center = Offset(w * 0.92f, h * 0.28f),
                radius = w * 0.95f,
            ),
            radius = w * 0.95f,
            center = Offset(w * 0.92f, h * 0.28f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(cyan.copy(alpha = if (dark) 0.18f else 0.14f), Color.Transparent),
                center = Offset(w * 0.18f, h * 0.76f),
                radius = w * 0.95f,
            ),
            radius = w * 0.95f,
            center = Offset(w * 0.18f, h * 0.76f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(emerald.copy(alpha = if (dark) 0.13f else 0.10f), Color.Transparent),
                center = Offset(w * 0.88f, h * 0.94f),
                radius = w * 0.85f,
            ),
            radius = w * 0.85f,
            center = Offset(w * 0.88f, h * 0.94f),
        )
    }
}

private val navBarHighlight = Highlight(
    width = 1.dp,
    alpha = 1f,
    style = BloomStroke(
        color = Color.White.copy(alpha = 0.14f),
        innerBlurRadius = 2.5.dp,
        primaryLight = LightSource(
            position = LightPosition(0.5f, -0.35f, -0.05f),
            color = Color.White,
            intensity = 1f,
        ),
        secondaryLight = LightSource(
            position = LightPosition(0.5f, 0.85f, -0.5f),
            color = Color.White,
            intensity = 0.45f,
        ),
        dualPeak = true,
    ),
)

/**
 * Floating liquid-glass navigation bar.
 *
 * Pipeline: miuix [drawBackdrop] -> vibrancy + [blur] + [lens] refraction,
 * finished with a bloom-stroke specular rim and translucent surface tint.
 */
@Composable
fun LiquidGlassNavBar(
    backdrop: Backdrop,
    tabCount: Int,
    isIncognito: Boolean,
    canGoBack: Boolean,
    canGoForward: Boolean,
    isHomePage: Boolean,
    menuActive: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onHomeAction: () -> Unit,
    onOpenTabs: () -> Unit,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dark = !CinemaColors.isLightTheme
    val pillShape = RoundedCornerShape(32.dp)
    val tint = if (dark) Color(0xFF0A1022).copy(alpha = 0.48f) else Color.White.copy(alpha = 0.42f)
    val accent = if (isIncognito) CinemaColors.Violet else CinemaColors.glassTintColor

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .dropShadow(pillShape, Shadow(radius = 16.dp, color = Color.Black, alpha = 0.35f))
            .drawBackdrop(
                backdrop = backdrop,
                shape = { pillShape },
                effects = {
                    padding = maxOf(padding, 36.dp.toPx())
                    vibrancy()
                    blur(9.dp.toPx(), 9.dp.toPx())
                    lens(
                        refractionHeight = 22.dp.toPx(),
                        refractionAmount = 22.dp.toPx(),
                        chromaticAberration = 0.14f,
                    )
                },
                highlight = { navBarHighlight.copy(alpha = 0.85f) },
                onDrawSurface = { drawRect(tint) },
            )
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavBarAction(
            icon = Icons.Rounded.ArrowBack,
            label = "Quay lại",
            enabled = canGoBack,
            modifier = Modifier.weight(1f),
            onClick = onBack,
        )
        NavBarAction(
            icon = Icons.Rounded.ArrowForward,
            label = "Tiến tới",
            enabled = canGoForward,
            modifier = Modifier.weight(1f),
            onClick = onForward,
        )
        NavBarAction(
            icon = if (isHomePage) Icons.Rounded.Add else Icons.Rounded.Home,
            label = if (isHomePage) "Tab mới" else "Trang chủ",
            tint = accent,
            highlighted = true,
            modifier = Modifier.weight(1f),
            onClick = onHomeAction,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(46.dp)
                .clip(RoundedCornerShape(23.dp))
                .clickable(role = Role.Tab) { onOpenTabs() }
                .semantics { contentDescription = "Quản lý tab" },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(25.dp)
                    .border(
                        width = 1.8.dp,
                        color = if (isIncognito) CinemaColors.Violet else CinemaColors.TextPrimary,
                        shape = RoundedCornerShape(7.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (tabCount > 99) "99" else tabCount.toString(),
                    color = if (isIncognito) CinemaColors.Violet else CinemaColors.TextPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        NavBarAction(
            icon = Icons.Rounded.Tune,
            label = "Trung tâm điều khiển",
            tint = if (menuActive) CinemaColors.Cyan else CinemaColors.TextPrimary,
            highlighted = false,
            modifier = Modifier.weight(1f),
            onClick = onOpenMenu,
        )
    }
}

@Composable
private fun NavBarAction(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = CinemaColors.TextPrimary,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    val alpha = if (enabled) 1f else 0.32f
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(
                if (highlighted) {
                    (if (CinemaColors.isLightTheme) Color.White.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.10f))
                } else {
                    Color.Transparent
                }
            )
            .clickable(enabled = enabled, role = Role.Button) { onClick() }
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint.copy(alpha = alpha),
            modifier = Modifier.size(22.dp),
        )
    }
}

/** Primary action button shared by all sheets. Dark blue + white text meets 4.5:1. */
@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    noteBelow: String? = null,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (enabled) {
                        Brush.horizontalGradient(listOf(Color(0xFF1D4ED8), Color(0xFF1E3FAE)))
                    } else {
                        Brush.horizontalGradient(listOf(Color(0xFF334155), Color(0xFF334155)))
                    }
                )
                .border(1.dp, Color.White.copy(alpha = if (enabled) 0.18f else 0.08f), RoundedCornerShape(16.dp))
                .clickable(enabled = enabled, role = Role.Button) { onClick() }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) Color.White else Color(0xFF94A3B8),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(7.dp))
            }
            Text(
                text = text,
                color = if (enabled) Color.White else Color(0xFF94A3B8),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!noteBelow.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = noteBelow,
                color = CinemaColors.TextSecondary,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Secondary action button shared by all sheets. */
@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = if (enabled) 0.08f else 0.04f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, role = Role.Button) { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) CinemaColors.TextPrimary else CinemaColors.TextMuted,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(7.dp))
        }
        Text(
            text = text,
            color = if (enabled) CinemaColors.TextPrimary else CinemaColors.TextMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Fixed 48dp close button used by every sheet, never wraps its label. */
@Composable
fun SheetCloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
            .clickable(role = Role.Button) { onClick() }
            .semantics { contentDescription = "Đóng" },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = null,
            tint = CinemaColors.TextPrimary,
            modifier = Modifier.size(22.dp),
        )
    }
}

/** Shared sheet header with icon, title, optional subtitle and fixed close button. */
@Composable
fun SheetHeader(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(CinemaColors.glassTintColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = CinemaColors.glassTintColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = CinemaColors.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = CinemaColors.TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        SheetCloseButton(onClick = onClose)
    }
}

/** Quick-action glass tile on the browser start page. */
@Composable
fun HomeQuickAction(
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .height(82.dp)
            .clip(shape)
            .background(CinemaColors.SurfaceHigh)
            .border(1.dp, CinemaColors.glassBorderBrush(tint), shape)
            .clickable(role = Role.Button) { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = label,
            color = CinemaColors.TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Full-screen error state with an explicit reason and reload action. */
@Composable
fun BrowserErrorPane(
    error: PageLoadError,
    onRetry: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon = when {
        error.isSsl -> Icons.Rounded.LockOpen
        error.blockedByFilter -> Icons.Rounded.Shield
        error.code == WebViewClient.ERROR_HOST_LOOKUP -> Icons.Rounded.CloudOff
        else -> Icons.Rounded.ErrorOutline
    }
    val tint = if (error.isSsl || error.blockedByFilter) CinemaColors.Gold else CinemaColors.Crimson
    val cardShape = RoundedCornerShape(26.dp)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaColors.BgAmoled),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .clip(cardShape)
                .background(CinemaColors.glassCardBrush(elevated = true))
                .border(1.dp, CinemaColors.glassBorderBrush(tint), cardShape)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(tint.copy(alpha = 0.15f))
                    .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = error.title,
                color = CinemaColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error.detail,
                color = CinemaColors.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
            )
            if (error.url.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = error.url,
                    color = CinemaColors.TextMuted,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
            if (error.code != 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Mã lỗi ${error.code}",
                    color = CinemaColors.TextMuted,
                    fontSize = 10.sp,
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                        .clickable(role = Role.Button) { onGoHome() }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Về trang chủ",
                        color = CinemaColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(CinemaColors.glassTintColor, CinemaColors.Cyan)))
                        .clickable(role = Role.Button) { onRetry() }
                        .padding(vertical = 13.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tải lại",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

/** Small glass icon button used across the new browser chrome. */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Int = 40,
    tint: Color = CinemaColors.TextPrimary,
    filled: Boolean = false,
    onClick: () -> Unit,
) {
    val shape = CircleShape
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(shape)
            .background(
                if (filled) {
                    Brush.linearGradient(
                        listOf(
                            tint.copy(alpha = 0.95f),
                            tint.copy(alpha = 0.72f),
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (CinemaColors.isLightTheme) 0.55f else 0.12f),
                            Color.White.copy(alpha = if (CinemaColors.isLightTheme) 0.30f else 0.04f),
                        )
                    )
                }
            )
            .border(
                1.dp,
                if (filled) Color.White.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.18f),
                shape,
            )
            .clickable(role = Role.Button) { onClick() }
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (filled) Color.White else tint,
            modifier = Modifier.size((size * 0.5f).dp),
        )
    }
}
