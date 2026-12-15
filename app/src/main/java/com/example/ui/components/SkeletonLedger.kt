package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CodeOff
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ZavioTheme
import kotlinx.coroutines.delay

/**
 * Full-screen minimalist skeleton shimmer layout modeled after modern sleek OS loading canvases.
 * Drawn sequentially with a smooth continuous shimmer sweep and zero noisy text banners.
 * Used app-wide whenever the device is offline or loading initial screens.
 */
@Composable
fun ZavioSkeletonLedgerScreen(
    isOffline: Boolean,
    retryTick: Int = 0,
    onRetry: () -> Unit = {},
    onViewOfflineCache: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = ZavioTheme.colors

    var revealedCount by remember(retryTick) { mutableIntStateOf(2) }
    LaunchedEffect(retryTick) {
        revealedCount = 2
        for (stage in 3..8) {
            delay(55L)
            revealedCount = stage
        }
    }

    val shimmerTransition = rememberInfiniteTransition(label = "zavio_universal_shimmer")
    val shimmerProgress by shimmerTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )

    val canvasBg = if (palette.isDark) Color(0xFF0C0D0F) else Color(0xFFF3F5F8)
    val cardBg = if (palette.isDark) Color(0xFF17181C) else Color(0xFFE7ECF2)
    val baseBone = if (palette.isDark) Color(0xFF2E3036) else Color(0xFFD5DCE6)
    val highlightBone = if (palette.isDark) Color(0xFF474A54) else Color(0xFFF1F5F9)
    val deepPillBase = if (palette.isDark) Color(0xFF1A1B1F) else Color(0xFFE2E8F0)
    val deepPillHighlight = if (palette.isDark) Color(0xFF2A2C33) else Color(0xFFF8FAFC)

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(baseBone, highlightBone, baseBone),
        start = Offset(shimmerProgress * 720f - 260f, 0f),
        end = Offset(shimmerProgress * 720f + 260f, 220f)
    )
    val deepPillBrush = Brush.linearGradient(
        colors = listOf(deepPillBase, deepPillHighlight, deepPillBase),
        start = Offset(shimmerProgress * 720f - 260f, 0f),
        end = Offset(shimmerProgress * 720f + 260f, 180f)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(canvasBg)
            .testTag("zavio_skeleton_ledger")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = 120.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Large Rounded Hero Card Placeholder
            item(key = "skel_hero") {
                StaggeredLedgerStage(visible = revealedCount >= 1) {
                    SkeletonBone(
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(215.dp)
                    )
                }
            }

            // 2. Square Avatar + Two Title Bars
            item(key = "skel_avatar_block") {
                StaggeredLedgerStage(visible = revealedCount >= 2) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SkeletonBone(
                                brush = shimmerBrush,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.size(52.dp)
                            )
                            SkeletonBone(
                                brush = shimmerBrush,
                                shape = CircleShape,
                                modifier = Modifier
                                    .width(78.dp)
                                    .height(10.dp)
                                    .padding(bottom = 2.dp)
                            )
                        }
                        SkeletonBone(
                            brush = shimmerBrush,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth(0.45f)
                                .height(9.dp)
                        )
                    }
                }
            }

            // 3. Four Clean Paragraph Lines + Full-Width Action Pill Bar
            item(key = "skel_text_and_pill") {
                StaggeredLedgerStage(visible = revealedCount >= 3) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SkeletonBone(
                            brush = shimmerBrush,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                        )
                        SkeletonBone(
                            brush = shimmerBrush,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                        )
                        SkeletonBone(
                            brush = shimmerBrush,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                        )
                        SkeletonBone(
                            brush = shimmerBrush,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth(0.38f)
                                .height(10.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        SkeletonBone(
                            brush = deepPillBrush,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        )
                    }
                }
            }

            // 4. Section Label Bar
            item(key = "skel_section_label") {
                StaggeredLedgerStage(visible = revealedCount >= 4) {
                    SkeletonBone(
                        brush = shimmerBrush,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth(0.32f)
                            .height(10.dp)
                    )
                }
            }

            // 5. Two-Column Card Grid Matching Reference Shimmer Layout
            item(key = "skel_two_col_cards") {
                StaggeredLedgerStage(visible = revealedCount >= 5) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        repeat(2) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(cardBg)
                            ) {
                                SkeletonBone(
                                    brush = shimmerBrush,
                                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(148.dp)
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    SkeletonBone(
                                        brush = shimmerBrush,
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .fillMaxWidth(0.65f)
                                            .height(9.dp)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    SkeletonBone(
                                        brush = shimmerBrush,
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                    )
                                    SkeletonBone(
                                        brush = shimmerBrush,
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SkeletonBone(
                                            brush = shimmerBrush,
                                            shape = CircleShape,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        SkeletonBone(
                                            brush = shimmerBrush,
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .fillMaxWidth(0.62f)
                                                .height(8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Extra Secondary Shimmer Row for Longer Screens
            item(key = "skel_secondary_row") {
                StaggeredLedgerStage(visible = revealedCount >= 6) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        repeat(2) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(cardBg)
                            ) {
                                SkeletonBone(
                                    brush = shimmerBrush,
                                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SkeletonBone(
                                        brush = shimmerBrush,
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .fillMaxWidth(0.7f)
                                            .height(8.dp)
                                    )
                                    SkeletonBone(
                                        brush = shimmerBrush,
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .fillMaxWidth(0.9f)
                                            .height(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Discreet minimal red WifiOff icon ONLY when offline (zero text banner!)
        if (isOffline) {
            MinimalBottomStatusIcon(
                isOffline = true,
                hasCodeError = false,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 18.dp)
            )
        }
    }
}

/**
 * Minimal red status indicator anchored discreetly at the bottom of the screen.
 * - Offline: small red WifiOff icon (no text).
 * - Code / Data Error (when online): small red CodeOff icon (no text).
 */
@Composable
fun MinimalBottomStatusIcon(
    isOffline: Boolean,
    hasCodeError: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val visible = isOffline || hasCodeError
    val palette = ZavioTheme.colors
    val alertRed = Color(0xFFEF4444)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(180)),
        modifier = modifier
    ) {
        if (onClick != null) {
            Surface(
                onClick = onClick,
                shape = CircleShape,
                color = if (palette.isDark) Color(0xE614161B) else Color(0xF2FFFFFF),
                border = BorderStroke(1.dp, alertRed.copy(alpha = 0.55f)),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(48.dp)
                    .testTag(if (isOffline) "minimal_offline_wifi_icon" else "minimal_code_error_icon")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isOffline) Icons.Rounded.WifiOff else Icons.Rounded.CodeOff,
                        contentDescription = if (isOffline) "Offline" else "Retry sync",
                        tint = alertRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        } else {
            Surface(
                shape = CircleShape,
                color = if (palette.isDark) Color(0xE614161B) else Color(0xF2FFFFFF),
                border = BorderStroke(1.dp, alertRed.copy(alpha = 0.55f)),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(36.dp)
                    .testTag(if (isOffline) "minimal_offline_wifi_icon" else "minimal_code_error_icon")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isOffline) Icons.Rounded.WifiOff else Icons.Rounded.CodeOff,
                        contentDescription = if (isOffline) "Offline" else "Code error",
                        tint = alertRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Clean monochrome skeleton screen for GameDetailScreen while a dossier is resolving.
 */
@Composable
fun GameDetailSkeletonScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    ZavioSkeletonLedgerScreen(
        isOffline = false,
        modifier = modifier
    )
}

@Composable
private fun StaggeredLedgerStage(
    visible: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(240)) + slideInVertically(
            animationSpec = tween(260),
            initialOffsetY = { it / 6 }
        )
    ) {
        content()
    }
}

@Composable
private fun SkeletonBone(
    brush: Brush,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}
