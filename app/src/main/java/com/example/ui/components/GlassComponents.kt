package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ZavioTheme

/**
 * Calm, refined adaptive canvas responding cleanly to Dark & Light themes.
 */
@Composable
fun AmbientLiquidGlassBackground(
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") accentPrimary: Color = ElectricCyan,
    @Suppress("UNUSED_PARAMETER") accentSecondary: Color = ElectricCyan,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = ZavioTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.backgroundTop,
                        palette.background,
                        palette.background
                    )
                )
            ),
        content = content
    )
}

/**
 * Clean surface card with adaptive hairline border and dark/light surface contrast.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    tintColor: Color? = null,
    borderHighlight: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val palette = ZavioTheme.colors
    val resolvedFill = tintColor ?: palette.surfaceCard
    val resolvedBorder = borderHighlight?.copy(alpha = 0.38f) ?: palette.borderDim
    val elevationModifier = if (!palette.isDark && tintColor == null) {
        Modifier.shadow(2.dp, shape, ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.06f))
    } else {
        Modifier
    }
    val baseModifier = modifier
        .then(elevationModifier)
        .clip(shape)
        .background(resolvedFill)
        .border(width = 0.75.dp, color = resolvedBorder, shape = shape)
        .then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )

    Box(modifier = baseModifier.padding(contentPadding), content = content)
}

@Composable
fun GlassPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color = ZavioTheme.colors.accentBlue,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val palette = ZavioTheme.colors
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = if (palette.isDark) 0.16f else 0.12f) else palette.surfaceElevated,
        animationSpec = spring(),
        label = "pill_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.55f) else palette.borderDim,
        animationSpec = spring(),
        label = "pill_border"
    )

    Surface(
        modifier = modifier
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(0.75.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) accentColor else palette.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) palette.textPrimary else palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Edge-to-edge sticky frosted glass header extending behind system status bar icons
 * (clock, battery, Wi-Fi) with a clean bottom hairline divider.
 */
@Composable
fun FrostedStickyHeader(
    modifier: Modifier = Modifier,
    showBottomDivider: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = ZavioTheme.colors
    val frostedBrush = remember(palette.isDark, palette.surfaceFrosted) {
        Brush.verticalGradient(
            colors = if (palette.isDark) {
                listOf(
                    palette.surfaceFrosted.copy(alpha = 0.94f),
                    palette.surfaceFrosted.copy(alpha = 0.85f)
                )
            } else {
                listOf(
                    palette.surfaceFrosted.copy(alpha = 0.95f),
                    palette.surfaceFrosted.copy(alpha = 0.88f)
                )
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(frostedBrush)
    ) {
        Spacer(modifier = Modifier.statusBarsPadding())
        content()
        if (showBottomDivider) {
            HorizontalDivider(
                thickness = 0.75.dp,
                color = palette.glassBorder
            )
        }
    }
}

@Composable
fun GlassPageHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    backContentDescription: String = "Back",
    modifier: Modifier = Modifier,
    trailingContent: @Composable (RowScope.() -> Unit)? = null
) {
    val palette = ZavioTheme.colors
    FrostedStickyHeader(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                Surface(
                    shape = CircleShape,
                    color = palette.surfaceElevated,
                    border = BorderStroke(0.75.dp, palette.borderDim),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("back_button")
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = backContentDescription,
                            tint = palette.textPrimary
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailingContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    content = trailingContent
                )
            }
        }
    }
}

@Composable
fun GlassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentGradient: List<Color> = listOf(ZavioTheme.colors.accentBlue, ZavioTheme.colors.accentBlue),
    enabled: Boolean = true
) {
    val palette = ZavioTheme.colors
    val bgColor = if (enabled) accentGradient.first() else palette.disabledBg
    val contentColor = if (enabled) Color.White else palette.textSecondary

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(bgColor)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

enum class MainNavTab(
    val route: String,
    val icon: ImageVector
) {
    HOME("home", Icons.Rounded.Home),
    COMMUNITY("community", Icons.Rounded.Forum),
    AI_HUB("ai_search", Icons.Rounded.AutoAwesome),
    FAVORITES("favorites", Icons.Rounded.Favorite)
}

@Composable
fun FloatingGlassNavBar(
    currentRoute: String,
    tabLabels: Map<MainNavTab, String>,
    storeLabel: String,
    onTabSelected: (MainNavTab) -> Unit,
    onStoreClick: () -> Unit,
    modifier: Modifier = Modifier,
    isStoreSelected: Boolean = false,
    unreadDeveloperCount: Int = 0
) {
    val palette = ZavioTheme.colors
    val tabs = MainNavTab.entries
    val selectedIndex = tabs.indexOfFirst { it.route == currentRoute }

    val pillShape = RoundedCornerShape(30.dp)
    val liquidPillBg = if (palette.isDark) {
        Brush.verticalGradient(
            0.0f to Color(0x66FFFFFF).copy(alpha = 0.16f),
            0.22f to Color(0x4D182032),
            0.78f to Color(0x660E1320),
            1.0f to Color(0x552E3A54)
        )
    } else {
        Brush.verticalGradient(
            0.0f to Color(0xCCFFFFFF),
            0.28f to Color(0x99F4F7FC),
            0.78f to Color(0x8CEAEFF8),
            1.0f to Color(0xCCFFFFFF)
        )
    }
    val liquidRimBorder = if (palette.isDark) {
        Brush.verticalGradient(
            0.0f to Color.White.copy(alpha = 0.56f),
            0.45f to Color.White.copy(alpha = 0.14f),
            1.0f to Color.White.copy(alpha = 0.34f)
        )
    } else {
        Brush.verticalGradient(
            0.0f to Color.White.copy(alpha = 0.92f),
            0.50f to Color(0xFF94A3B8).copy(alpha = 0.25f),
            1.0f to Color.White.copy(alpha = 0.78f)
        )
    }
    val liquidIndicatorBg = if (palette.isDark) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.10f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xFF0F172A).copy(alpha = 0.11f),
                Color(0xFF0F172A).copy(alpha = 0.06f)
            )
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Liquid Glass capsule bottom bar with refractive specular rims & frosted sliding lens
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .shadow(
                    elevation = if (palette.isDark) 10.dp else 8.dp,
                    shape = pillShape,
                    ambientColor = Color.Black.copy(alpha = 0.28f),
                    spotColor = Color.Black.copy(alpha = 0.28f)
                )
                .clip(pillShape)
                .background(liquidPillBg)
                .border(
                    width = 1.dp,
                    brush = liquidRimBorder,
                    shape = pillShape
                )
                .padding(horizontal = 6.dp, vertical = 5.dp)
        ) {
            val tabCount = tabs.size
            val slotWidth = maxWidth / tabCount

            if (selectedIndex >= 0) {
                val indicatorOffset by animateDpAsState(
                    targetValue = slotWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = 0.80f,
                        stiffness = 430f
                    ),
                    label = "sliding_tab_offset"
                )
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(slotWidth)
                        .height(50.dp)
                        .clip(RoundedCornerShape(25.dp))
                        .background(liquidIndicatorBg)
                        .border(
                            width = 0.75.dp,
                            color = if (palette.isDark) Color.White.copy(alpha = 0.32f) else Color.White.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(25.dp)
                        )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val tint by animateColorAsState(
                        targetValue = if (selected) palette.textPrimary else palette.textSecondary,
                        animationSpec = spring(stiffness = 430f),
                        label = "tab_tint"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.07f else 0.96f,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f),
                        label = "tab_scale"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(25.dp))
                            .clickable { onTabSelected(tab) }
                            .testTag("nav_${tab.route}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tabLabels[tab],
                                tint = tint,
                                modifier = Modifier
                                    .size(21.dp)
                                    .scale(iconScale)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tabLabels[tab].orEmpty(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Detached Circular Liquid Glass Store Button on trailing edge
        val storeRimBrush = if (isStoreSelected) {
            Brush.verticalGradient(
                listOf(palette.accentBlue.copy(alpha = 0.90f), palette.accentBlue.copy(alpha = 0.35f))
            )
        } else {
            liquidRimBorder
        }
        val storeFillBrush = if (isStoreSelected) {
            Brush.verticalGradient(
                listOf(
                    palette.accentBlue.copy(alpha = if (palette.isDark) 0.32f else 0.20f),
                    palette.accentBlue.copy(alpha = if (palette.isDark) 0.16f else 0.10f)
                )
            )
        } else {
            liquidPillBg
        }
        Box(
            modifier = Modifier
                .size(54.dp)
                .shadow(
                    elevation = if (palette.isDark) 10.dp else 8.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.25f),
                    spotColor = Color.Black.copy(alpha = 0.25f)
                )
                .clip(CircleShape)
                .background(storeFillBrush)
                .border(
                    width = 1.dp,
                    brush = storeRimBrush,
                    shape = CircleShape
                )
                .clickable(onClick = onStoreClick)
                .testTag("floating_store_button"),
            contentAlignment = Alignment.Center
        ) {
            Box {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = storeLabel,
                    tint = if (isStoreSelected) palette.accentBlue else palette.textPrimary,
                    modifier = Modifier.size(23.dp)
                )
                if (unreadDeveloperCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(palette.accentAmber)
                    )
                }
            }
        }
    }
}
