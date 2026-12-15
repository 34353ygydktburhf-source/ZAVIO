package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import kotlinx.coroutines.delay

/**
 * Staggered sequential Skeleton Ledger screen shown after sign-in when offline
 * or while remote dashboard blocks are loading. Draws page sections and icons
 * sequentially one after another with an animated shimmer curtain.
 */
@Composable
fun ZavioSkeletonLedgerScreen(
    isOffline: Boolean,
    retryTick: Int = 0,
    onRetry: () -> Unit = {},
    onViewOfflineCache: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors

    var revealedCount by remember(retryTick) { mutableIntStateOf(3) }
    LaunchedEffect(retryTick) {
        revealedCount = 3
        for (stage in 4..14) {
            delay(65L)
            revealedCount = stage
        }
    }

    val shimmerTransition = rememberInfiniteTransition(label = "skeleton_ledger_shimmer")
    val shimmerProgress by shimmerTransition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep"
    )

    val baseBoneColor = if (palette.isDark) Color(0xFF1A2134) else Color(0xFFE3E9F3)
    val highlightColor = if (palette.isDark) ElectricCyan.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.85f)
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(baseBoneColor, highlightColor, baseBoneColor),
        start = Offset(shimmerProgress * 700f - 240f, 0f),
        end = Offset(shimmerProgress * 700f + 240f, 220f)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("zavio_skeleton_ledger"),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 0. Top Header Skeleton (sequential stage 1)
        item(key = "skel_header") {
            StaggeredLedgerStage(visible = revealedCount >= 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SkeletonBone(brush = shimmerBrush, shape = CircleShape, modifier = Modifier.size(38.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            SkeletonBone(brush = shimmerBrush, modifier = Modifier.width(110.dp).height(22.dp))
                            SkeletonBone(brush = shimmerBrush, modifier = Modifier.width(160.dp).height(11.dp))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SkeletonBone(brush = shimmerBrush, shape = CircleShape, modifier = Modifier.size(48.dp))
                        SkeletonBone(brush = shimmerBrush, shape = CircleShape, modifier = Modifier.size(48.dp))
                    }
                }
            }
        }

        // Offline notice pill when device has no internet
        if (isOffline) {
            item(key = "skel_offline_banner") {
                StaggeredLedgerStage(visible = revealedCount >= 1) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SunsetAmber.copy(alpha = 0.13f),
                        border = BorderStroke(0.85.dp, SunsetAmber.copy(alpha = 0.48f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WifiOff,
                                contentDescription = null,
                                tint = SunsetAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (strings.isArabic) "لا يوجد اتصال بالإنترنت" else "No Internet Connection",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (strings.isArabic) {
                                        "جارٍ رسم الصفحة... تحقق من الشبكة للتحميل الكامل"
                                    } else {
                                        "Waiting for network to load live elements"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = SunsetAmber.copy(alpha = 0.22f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(onClick = onRetry)
                                    .testTag("skeleton_retry_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = SunsetAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (strings.isArabic) "إعادة" else "Retry",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1. Top Underline Section Tabs Skeleton (stage 2)
        item(key = "skel_tabs") {
            StaggeredLedgerStage(visible = revealedCount >= 2) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    listOf(64.dp, 76.dp, 68.dp, 58.dp).forEachIndexed { idx, w ->
                        AnimatedVisibility(
                            visible = revealedCount >= 2 + idx / 2,
                            enter = fadeIn(tween(240))
                        ) {
                            SkeletonBone(
                                brush = shimmerBrush,
                                shape = CircleShape,
                                modifier = Modifier.width(w).height(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Category Chips Skeleton (sequential chips stage 3..6)
        item(key = "skel_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(64.dp, 88.dp, 102.dp, 82.dp).forEachIndexed { idx, width ->
                    AnimatedVisibility(
                        visible = revealedCount >= 3 + idx,
                        enter = fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 3 }
                    ) {
                        SkeletonBone(
                            brush = shimmerBrush,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.width(width).height(34.dp)
                        )
                    }
                }
            }
        }

        // 3. Installed / Quick Icons Strip Skeleton (sequential icons drawn one by one!)
        item(key = "skel_installed_strip") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StaggeredLedgerStage(visible = revealedCount >= 5) {
                    SkeletonBone(brush = shimmerBrush, modifier = Modifier.width(150.dp).height(18.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(4) { idx ->
                        AnimatedVisibility(
                            visible = revealedCount >= 6 + idx,
                            enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 3 },
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SkeletonBone(
                                    brush = shimmerBrush,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                )
                                SkeletonBone(
                                    brush = shimmerBrush,
                                    modifier = Modifier
                                        .fillMaxWidth(0.76f)
                                        .height(11.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Featured Hero Card Skeleton (stage 9)
        item(key = "skel_hero_card") {
            StaggeredLedgerStage(visible = revealedCount >= 9) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.75.dp, palette.borderDim),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SkeletonBone(
                            brush = shimmerBrush,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SkeletonBone(
                                brush = shimmerBrush,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.size(50.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SkeletonBone(brush = shimmerBrush, modifier = Modifier.fillMaxWidth(0.68f).height(16.dp))
                                SkeletonBone(brush = shimmerBrush, modifier = Modifier.fillMaxWidth(0.45f).height(12.dp))
                            }
                            SkeletonBone(
                                brush = shimmerBrush,
                                shape = CircleShape,
                                modifier = Modifier.width(66.dp).height(32.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Curated 4-Icon Shelves Skeletons (sequential shelves stages 10..14)
        items(2) { shelfIdx ->
            val shelfStage = 10 + shelfIdx * 2
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StaggeredLedgerStage(visible = revealedCount >= shelfStage) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SkeletonBone(brush = shimmerBrush, modifier = Modifier.width(190.dp).height(18.dp))
                        SkeletonBone(brush = shimmerBrush, shape = CircleShape, modifier = Modifier.size(22.dp))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(4) { iconIdx ->
                        AnimatedVisibility(
                            visible = revealedCount >= shelfStage + (iconIdx / 2) + 1,
                            enter = fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 4 },
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SkeletonBone(
                                    brush = shimmerBrush,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                )
                                SkeletonBone(
                                    brush = shimmerBrush,
                                    modifier = Modifier.fillMaxWidth(0.82f).height(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isOffline && onViewOfflineCache != null) {
            item(key = "skel_offline_cache_btn") {
                StaggeredLedgerStage(visible = revealedCount >= 12) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.75.dp, palette.glassBorder),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onViewOfflineCache)
                                .testTag("skeleton_view_cached_button")
                        ) {
                            Text(
                                text = if (strings.isArabic) "عرض الألعاب المحفوظة محلياً" else "Browse Offline Cached Catalog",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StaggeredLedgerStage(
    visible: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(280)) + slideInVertically(tween(280)) { it / 5 }
    ) {
        content()
    }
}

@Composable
private fun SkeletonBone(
    brush: Brush,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp)
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

@Composable
fun GameDetailSkeletonScreen(
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = ZavioTheme.colors

    val shimmerTransition = rememberInfiniteTransition(label = "game_detail_shimmer")
    val shimmerProgress by shimmerTransition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep_detail"
    )

    val baseBoneColor = if (palette.isDark) Color(0xFF1A2134) else Color(0xFFE3E9F3)
    val highlightColor = if (palette.isDark) ElectricCyan.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.85f)
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(baseBoneColor, highlightColor, baseBoneColor),
        start = Offset(shimmerProgress * 700f - 240f, 0f),
        end = Offset(shimmerProgress * 700f + 240f, 220f)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
            .testTag("game_detail_skeleton"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SkeletonBone(
            brush = shimmerBrush,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SkeletonBone(
                brush = shimmerBrush,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(54.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SkeletonBone(brush = shimmerBrush, modifier = Modifier.fillMaxWidth(0.65f).height(18.dp))
                SkeletonBone(brush = shimmerBrush, modifier = Modifier.fillMaxWidth(0.40f).height(13.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        SkeletonBone(brush = shimmerBrush, modifier = Modifier.fillMaxWidth().height(13.dp))
        SkeletonBone(brush = shimmerBrush, modifier = Modifier.fillMaxWidth(0.92f).height(13.dp))
        SkeletonBone(brush = shimmerBrush, modifier = Modifier.fillMaxWidth(0.78f).height(13.dp))
        Spacer(Modifier.height(4.dp))
        SkeletonBone(
            brush = shimmerBrush,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        )
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SkeletonBone(
                brush = shimmerBrush,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .weight(1.2f)
                    .height(160.dp)
            )
            SkeletonBone(
                brush = shimmerBrush,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .weight(0.8f)
                    .height(160.dp)
            )
        }
    }
}

