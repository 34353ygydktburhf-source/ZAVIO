package com.example.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ZavioTheme
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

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
    unreadDeveloperCount: Int = 0,
    isCompact: Boolean = false,
    backdropLayer: GraphicsLayer? = null,
    backdropOriginInRoot: Offset = Offset.Zero,
    hasRecordedBackdrop: Boolean = false,
    backdropTickProvider: () -> Int = { 0 }
) {
    val palette = ZavioTheme.colors
    val tabs = MainNavTab.entries
    val selectedIndex = tabs.indexOfFirst { it.route == currentRoute }

    // Keep last valid tab index so the sliding pill never resets unexpectedly.
    var lastValidIndex by remember { mutableIntStateOf(if (selectedIndex >= 0) selectedIndex else 0) }
    LaunchedEffect(selectedIndex) {
        if (selectedIndex >= 0) {
            lastValidIndex = selectedIndex
        }
    }

    // Unified liquid-glass compaction progress: 0f = expanded bar + detached Store circle,
    // 1f = scrolled compact icon-only pill with Store merged smoothly inside.
    val compactProgress by animateFloatAsState(
        targetValue = if (isCompact) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.84f,
            stiffness = 340f
        ),
        label = "nav_compact_progress"
    )

    val mergedStoreAlpha = ((compactProgress - 0.14f) / 0.86f).coerceIn(0f, 1f)
    val indicatorAlpha by animateFloatAsState(
        targetValue = when {
            selectedIndex >= 0 -> 1f
            isStoreSelected -> mergedStoreAlpha
            else -> 0f
        },
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 460f),
        label = "sliding_tab_alpha"
    )

    val outerHorizontalPadding = lerp(16.dp, 42.dp, compactProgress)
    val outerVerticalPadding = lerp(10.dp, 8.dp, compactProgress)
    val pillRadius = lerp(30.dp, 24.dp, compactProgress)
    val pillShape = RoundedCornerShape(pillRadius)
    val innerSlotHeight = lerp(50.dp, 40.dp, compactProgress)
    val innerVerticalPad = lerp(5.dp, 4.dp, compactProgress)
    val innerHorizontalPad = lerp(6.dp, 5.dp, compactProgress)

    val labelAlpha = (1f - compactProgress * 1.9f).coerceIn(0f, 1f)
    val labelHeight = lerp(16.dp, 0.dp, (compactProgress * 1.35f).coerceIn(0f, 1f))
    val labelTopGap = lerp(2.dp, 0.dp, (compactProgress * 1.5f).coerceIn(0f, 1f))
    val tabIconSize = lerp(21.dp, 20.dp, compactProgress)

    val hasHardwareBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        backdropLayer != null &&
        hasRecordedBackdrop

    // Crystal-clear frosted liquid glass fill so underlying scrolled content visibly refracts & blends through
    val glassFillColor = if (palette.isDark) {
        if (hasHardwareBlur) Color(0x220E1324) else Color(0x48101426)
    } else {
        if (hasHardwareBlur) Color(0x32FFFFFF) else Color(0x5CF4F7FF)
    }
    val glassSheenBrush = remember(palette.isDark) {
        Brush.verticalGradient(
            if (palette.isDark) {
                listOf(
                    Color.White.copy(alpha = 0.11f),
                    Color.Transparent,
                    Color(0xFF4F7CFF).copy(alpha = 0.05f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.36f),
                    Color.White.copy(alpha = 0.08f),
                    Color(0xFF4F7CFF).copy(alpha = 0.06f)
                )
            }
        )
    }

    // Purple-Blue glass frame that gleams smoothly as the bar morphs & blurs
    val frameAlpha = if (palette.isDark) {
        0.54f + 0.36f * compactProgress
    } else {
        0.42f + 0.36f * compactProgress
    }
    val frameWidth = lerp(1.15.dp, 1.5.dp, compactProgress)
    val glassFrameBrush = Brush.linearGradient(
        colors = listOf(
            CyberViolet.copy(alpha = frameAlpha),
            Color(0xFF4F7CFF).copy(alpha = frameAlpha),
            ElectricCyan.copy(alpha = frameAlpha * 0.90f)
        )
    )
    val capsuleBorder = BorderStroke(width = frameWidth, brush = glassFrameBrush)

    // Luminous purple-blue active sliding indicator pill (crisp white icon/label inside)
    val indicatorBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF7B4DFF),
                Color(0xFF3B82F6)
            )
        )
    }
    val indicatorRimBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.55f),
                ElectricCyan.copy(alpha = 0.42f)
            )
        )
    }

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current

    var capsulePosInRoot by remember { mutableStateOf(Offset.Zero) }
    var storePosInRoot by remember { mutableStateOf(Offset.Zero) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = outerHorizontalPadding, vertical = outerVerticalPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Main Frosted Glass Capsule (contains 4 tabs when expanded, absorbs Store smoothly on scroll)
        Box(
            modifier = Modifier
                .weight(1f)
                .onGloballyPositioned { capsulePosInRoot = it.positionInRoot() }
                .clip(pillShape)
                .border(capsuleBorder, pillShape)
        ) {
            if (hasHardwareBlur && backdropLayer != null) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(pillShape)
                        .blur(radius = 10.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                ) {
                    backdropTickProvider()
                    val dx = capsulePosInRoot.x - backdropOriginInRoot.x
                    val dy = capsulePosInRoot.y - backdropOriginInRoot.y
                    clipRect {
                        translate(left = -dx, top = -dy) {
                            drawLayer(backdropLayer)
                        }
                    }
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(glassFillColor, pillShape)
                    .background(glassSheenBrush, pillShape)
                    .padding(horizontal = innerHorizontalPad, vertical = innerVerticalPad)
            ) {
                val effectiveSlotCount = 4f + compactProgress
                val regularSlotWidth = maxWidth / effectiveSlotCount
                val mergedStoreSlotWidth = regularSlotWidth * compactProgress
                val regularSlotWidthPx = with(density) { regularSlotWidth.toPx() }
                val targetIndex = if (isStoreSelected && compactProgress > 0.05f) {
                    4f
                } else {
                    (if (selectedIndex >= 0) selectedIndex else lastValidIndex).toFloat()
                }
                val animatedIndex by animateFloatAsState(
                    targetValue = targetIndex,
                    animationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = 440f
                    ),
                    label = "sliding_tab_index"
                )

                val indicatorWidth = if (isStoreSelected && compactProgress > 0.05f) {
                    mergedStoreSlotWidth.coerceAtLeast(regularSlotWidth * 0.72f)
                } else {
                    regularSlotWidth
                }

                // GPU-only sliding purple-blue glass indicator pill
                Box(
                    modifier = Modifier
                        .width(indicatorWidth)
                        .height(innerSlotHeight)
                        .graphicsLayer {
                            val dir = if (isRtl) -1f else 1f
                            translationX = dir * animatedIndex * regularSlotWidthPx
                            alpha = indicatorAlpha
                        }
                        .clip(RoundedCornerShape(innerSlotHeight / 2f))
                        .background(indicatorBrush)
                        .border(
                            width = 0.9.dp,
                            brush = indicatorRimBrush,
                            shape = RoundedCornerShape(innerSlotHeight / 2f)
                        )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        val tint by animateColorAsState(
                            targetValue = if (selected) Color.White else palette.textPrimary.copy(alpha = 0.86f),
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
                                .width(regularSlotWidth)
                                .height(innerSlotHeight)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(innerSlotHeight / 2f))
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
                                        .size(tabIconSize)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                )
                                if (labelHeight > 0.5.dp) {
                                    Spacer(Modifier.height(labelTopGap))
                                    Box(
                                        modifier = Modifier
                                            .height(labelHeight)
                                            .graphicsLayer { alpha = labelAlpha },
                                        contentAlignment = Alignment.Center
                                    ) {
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

                    // Merged Store Tab Slot inside the compact glass pill (glides in smoothly on scroll)
                    if (mergedStoreSlotWidth > 1.dp) {
                        val mergedTint by animateColorAsState(
                            targetValue = if (isStoreSelected) Color.White else palette.textPrimary.copy(alpha = 0.86f),
                            animationSpec = spring(stiffness = 440f),
                            label = "merged_store_tint"
                        )
                        val mergedIconScale = (0.45f + 0.55f * compactProgress) *
                            (if (isStoreSelected) 1.06f else 1f)
                        val mergedInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .width(mergedStoreSlotWidth)
                                .height(innerSlotHeight)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(innerSlotHeight / 2f))
                                .clickable(
                                    interactionSource = mergedInteraction,
                                    indication = null,
                                    onClick = onStoreClick
                                )
                                .graphicsLayer { alpha = mergedStoreAlpha }
                                .testTag("merged_floating_store_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box {
                                Icon(
                                    imageVector = Icons.Rounded.Storefront,
                                    contentDescription = storeLabel,
                                    tint = mergedTint,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .graphicsLayer {
                                            scaleX = mergedIconScale
                                            scaleY = mergedIconScale
                                        }
                                )
                                if (unreadDeveloperCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(palette.accentAmber)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Detached Circular Store Button on trailing edge — shrinks & slides into the capsule on scroll
        val storeSpacerWidth = lerp(10.dp, 0.dp, compactProgress)
        val detachedStoreSize = lerp(56.dp, 0.dp, compactProgress)
        val detachedStoreAlpha = (1f - compactProgress * 1.5f).coerceIn(0f, 1f)
        val detachedStoreScale = (1f - 0.42f * compactProgress).coerceIn(0.4f, 1f)
        val detachedSlideShiftPx = with(density) { lerp(0.dp, 26.dp, compactProgress).toPx() } *
            (if (isRtl) 1f else -1f)

        if (storeSpacerWidth > 0.2.dp) {
            Spacer(modifier = Modifier.width(storeSpacerWidth))
        }

        if (detachedStoreSize > 1.dp) {
            val storeBorder = if (isStoreSelected) {
                BorderStroke(1.35.dp, indicatorRimBrush)
            } else {
                capsuleBorder
            }
            val storeIconScale by animateFloatAsState(
                targetValue = if (isStoreSelected) 1.07f else 1f,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 460f),
                label = "store_btn_scale"
            )
            val storeInteraction = remember { MutableInteractionSource() }

            Box(
                modifier = Modifier
                    .size(detachedStoreSize)
                    .onGloballyPositioned { storePosInRoot = it.positionInRoot() }
                    .graphicsLayer {
                        translationX = detachedSlideShiftPx
                        scaleX = detachedStoreScale
                        scaleY = detachedStoreScale
                        alpha = detachedStoreAlpha
                    }
                    .clip(CircleShape)
                    .border(storeBorder, CircleShape)
                    .clickable(
                        interactionSource = storeInteraction,
                        indication = null,
                        onClick = onStoreClick
                    )
                    .testTag("floating_store_button"),
                contentAlignment = Alignment.Center
            ) {
                if (hasHardwareBlur && backdropLayer != null && !isStoreSelected) {
                    Canvas(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(CircleShape)
                            .blur(radius = 10.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                    ) {
                        backdropTickProvider()
                        val dx = storePosInRoot.x - backdropOriginInRoot.x
                        val dy = storePosInRoot.y - backdropOriginInRoot.y
                        clipRect {
                            translate(left = -dx, top = -dy) {
                                drawLayer(backdropLayer)
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .then(
                            if (isStoreSelected) {
                                Modifier.background(indicatorBrush, CircleShape)
                            } else {
                                Modifier
                                    .background(glassFillColor, CircleShape)
                                    .background(glassSheenBrush, CircleShape)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = storeLabel,
                            tint = if (isStoreSelected) Color.White else palette.textPrimary,
                            modifier = Modifier
                                .size(23.dp)
                                .graphicsLayer {
                                    scaleX = storeIconScale
                                    scaleY = storeIconScale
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

/**
 * Rapid, silky layered cascade reveal: elements rise and settle sequentially like
 * stacked cards when entering a screen/section or switching sub-tabs.
 */
@Composable
fun Modifier.cascadeReveal(
    index: Int = 0,
    replayKey: Any? = Unit,
    slideOffsetDp: Dp = 18.dp,
    durationMillis: Int = 200
): Modifier {
    val progress = remember(replayKey) { Animatable(0f) }
    val staggerMs = if (index in 0..5) index * 28L else 0L
    val duration = if (index > 5) (durationMillis * 0.8f).toInt().coerceAtLeast(130) else durationMillis
    val slideOffsetPx = with(LocalDensity.current) { slideOffsetDp.toPx() }

    LaunchedEffect(replayKey) {
        progress.snapTo(0f)
        if (staggerMs > 0L) delay(staggerMs)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = duration,
                easing = FastOutSlowInEasing
            )
        )
    }

    return this.graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * slideOffsetPx
        val s = 0.965f + (0.035f * p)
        scaleX = s
        scaleY = s
    }
}

