package com.xbrowser.turbo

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
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Tune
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
            .background(CinemaColors.glassCardBrush(elevated = true))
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
