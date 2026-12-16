package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.pager.PagerState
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricCyan
import kotlin.math.absoluteValue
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
    val resolvedBorder = borderHighlight?.copy(alpha = if (palette.isDark) 0.42f else 0.34f) ?: palette.borderDim
    val elevation = if (!palette.isDark && tintColor == null) 2.dp else 0.dp

    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = resolvedFill,
        shadowElevation = elevation,
        border = BorderStroke(0.75.dp, resolvedBorder)
    ) {
        Box(modifier = Modifier.padding(contentPadding), content = content)
    }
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
    bevelThickness: Dp = 1.5.dp,
    extraRichFrost: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = ZavioTheme.colors
    val frostedBrush = remember(palette.isDark, extraRichFrost) {
        Brush.verticalGradient(
            colors = if (palette.isDark) {
                if (extraRichFrost) {
                    listOf(
                        Color(0xF503050B),
                        Color(0xEB060A15),
                        Color(0xDC0A1020)
                    )
                } else {
                    listOf(
                        Color(0xEB03050B),
                        Color(0xD9060913),
                        Color(0xC2090E1C)
                    )
                }
            } else {
                if (extraRichFrost) {
                    listOf(
                        Color(0xF2CBD6E6),
                        Color(0xE6D6E0EE),
                        Color(0xD9DFE8F5)
                    )
                } else {
                    listOf(
                        Color(0xE8D1DBE9),
                        Color(0xD4DCE5F2),
                        Color(0xBEE3ECF7)
                    )
                }
            }
        )
    }
    val glassSheenBrush = remember(palette.isDark) {
        Brush.verticalGradient(
            colors = if (palette.isDark) {
                listOf(
                    Color.White.copy(alpha = 0.06f),
                    Color.Transparent
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.26f),
                    Color.Transparent
                )
            }
        )
    }
    val bevelDividerBrush = remember(palette.isDark, extraRichFrost) {
        Brush.horizontalGradient(
            colors = if (palette.isDark) {
                listOf(
                    Color.White.copy(alpha = if (extraRichFrost) 0.14f else 0.10f),
                    ElectricCyan.copy(alpha = if (extraRichFrost) 0.34f else 0.22f),
                    Color.White.copy(alpha = if (extraRichFrost) 0.18f else 0.14f)
                )
            } else {
                listOf(
                    Color(0xFF94A3B8).copy(alpha = if (extraRichFrost) 0.44f else 0.34f),
                    Color(0xFF64748B).copy(alpha = if (extraRichFrost) 0.56f else 0.44f),
                    Color(0xFF94A3B8).copy(alpha = if (extraRichFrost) 0.44f else 0.34f)
                )
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(frostedBrush)
            .background(glassSheenBrush)
    ) {
        Spacer(modifier = Modifier.statusBarsPadding())
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 3.dp, bottom = 6.dp),
            content = content
        )
        if (showBottomDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bevelThickness)
                    .background(bevelDividerBrush)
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

    // Keep last valid tab index so the sliding pill never resets or jumps when switching to/from Store.
    var lastValidIndex by remember { mutableIntStateOf(if (selectedIndex >= 0) selectedIndex else 0) }
    LaunchedEffect(selectedIndex) {
        if (selectedIndex >= 0) {
            lastValidIndex = selectedIndex
        }
    }

    val indicatorAlpha by animateFloatAsState(
        targetValue = if (selectedIndex >= 0) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 500f),
        label = "sliding_tab_alpha"
    )

    val pillShape = RoundedCornerShape(30.dp)
    // Use 100% opaque surface in Light Mode so drop shadows never bleed through or ghost behind sliding pills
    val capsuleColor = if (palette.isDark) Color(0xFF141824) else Color(0xFFFFFFFF)
    val capsuleBorder = if (palette.isDark) {
        BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                0.0f to Color.White.copy(alpha = 0.38f),
                0.5f to Color.White.copy(alpha = 0.14f),
                1.0f to Color.White.copy(alpha = 0.24f)
            )
        )
    } else {
        BorderStroke(width = 1.dp, color = Color(0xFFDCE4F0))
    }

    val indicatorColor = if (palette.isDark) {
        Color(0xFF262D40)
    } else {
        Color(0xFFE7F0FF)
    }
    val indicatorBorderColor = if (palette.isDark) {
        Color.White.copy(alpha = 0.24f)
    } else {
        Color(0xFFBDD4FF)
    }

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Capsule bottom bar with GPU-accelerated sliding indicator and zero ghosting in Light & Dark modes
        Surface(
            modifier = Modifier.weight(1f),
            shape = pillShape,
            color = capsuleColor,
            tonalElevation = 0.dp,
            shadowElevation = if (palette.isDark) 10.dp else 4.dp,
            border = capsuleBorder
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (palette.isDark) {
                            Modifier.background(
                                Brush.verticalGradient(
                                    0.0f to Color.White.copy(alpha = 0.06f),
                                    0.45f to Color.Transparent,
                                    1.0f to Color.White.copy(alpha = 0.03f)
                                )
                            )
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 6.dp, vertical = 5.dp)
            ) {
                val tabCount = tabs.size.coerceAtLeast(1)
                val slotWidth = maxWidth / tabCount
                val slotWidthPx = with(density) { slotWidth.toPx() }
                val targetIndex = if (selectedIndex >= 0) selectedIndex else lastValidIndex
                val animatedIndex by animateFloatAsState(
                    targetValue = targetIndex.toFloat(),
                    animationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = 440f
                    ),
                    label = "sliding_tab_index"
                )

                // GPU-only sliding pill (zero relayouts per frame, identical fluidity in Light & Dark modes)
                Box(
                    modifier = Modifier
                        .width(slotWidth)
                        .height(50.dp)
                        .graphicsLayer {
                            val dir = if (isRtl) -1f else 1f
                            translationX = dir * animatedIndex * slotWidthPx
                            alpha = indicatorAlpha
                        }
                        .clip(RoundedCornerShape(25.dp))
                        .background(indicatorColor)
                        .border(
                            width = 0.85.dp,
                            color = indicatorBorderColor,
                            shape = RoundedCornerShape(25.dp)
                        )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        val activeColor = if (palette.isDark) Color.White else palette.accentBlue
                        val tint by animateColorAsState(
                            targetValue = if (selected) activeColor else palette.textSecondary,
                            animationSpec = spring(stiffness = 440f),
                            label = "tab_tint"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.07f else 0.96f,
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 460f),
                            label = "tab_scale"
                        )
                        val tabInteractionSource = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(25.dp))
                                .clickable(
                                    interactionSource = tabInteractionSource,
                                    indication = null
                                ) { onTabSelected(tab) }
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
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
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
        }

        // Detached Circular Store Button on trailing edge
        val storeFillColor by animateColorAsState(
            targetValue = when {
                isStoreSelected && palette.isDark -> Color(0xFF172844)
                isStoreSelected && !palette.isDark -> Color(0xFFE7F0FF)
                else -> capsuleColor
            },
            animationSpec = spring(stiffness = 440f),
            label = "store_btn_fill"
        )
        val storeBorder = if (isStoreSelected) {
            BorderStroke(1.25.dp, palette.accentBlue.copy(alpha = if (palette.isDark) 0.78f else 0.65f))
        } else {
            capsuleBorder
        }
        val storeScale by animateFloatAsState(
            targetValue = if (isStoreSelected) 1.07f else 1f,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 460f),
            label = "store_btn_scale"
        )

        Surface(
            onClick = onStoreClick,
            modifier = Modifier
                .size(56.dp)
                .testTag("floating_store_button"),
            shape = CircleShape,
            color = storeFillColor,
            tonalElevation = 0.dp,
            shadowElevation = if (palette.isDark) 10.dp else 4.dp,
            border = storeBorder
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box {
                    Icon(
                        imageVector = Icons.Rounded.Storefront,
                        contentDescription = storeLabel,
                        tint = if (isStoreSelected) palette.accentBlue else palette.textPrimary,
                        modifier = Modifier
                            .size(23.dp)
                            .graphicsLayer {
                                scaleX = storeScale
                                scaleY = storeScale
                            }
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
}

/**
 * Smooth OS-like depth, subtle blur, and frosted transition when swiping between photos
 * in a HorizontalPager without opening fullscreen.
 */
@Composable
fun Modifier.smoothBlurSwipePage(
    pagerState: PagerState,
    page: Int
): Modifier {
    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
        .absoluteValue
        .coerceIn(0f, 1f)
    val scale = 1f - (pageOffset * 0.055f)
    val pageAlpha = 1f - (pageOffset * 0.28f)
    val blurRadius = (pageOffset * 9f).dp
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            alpha = pageAlpha
        }
        .blur(radius = blurRadius)
        .drawWithContent {
            drawContent()
            if (pageOffset > 0.01f) {
                drawRect(Color.Black.copy(alpha = pageOffset * 0.14f))
            }
        }
}
