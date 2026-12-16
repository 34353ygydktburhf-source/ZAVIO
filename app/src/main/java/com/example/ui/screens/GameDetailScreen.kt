package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GameDossier
import com.example.data.model.GamePlatform
import com.example.data.model.ReleaseStatus
import com.example.i18n.CreatorRegion
import com.example.i18n.LocalAppStrings
import com.example.ui.components.FrostedStickyHeader
import com.example.ui.components.GameBannerImage
import com.example.ui.components.GameDetailSkeletonScreen
import com.example.ui.components.GameIconImage
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioStatusCompanionPill
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.util.DeviceAnalyzer
import com.example.util.ImageUtils
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun GameDetailScreen(
    game: GameDossier,
    isSaved: Boolean,
    creatorRegion: CreatorRegion,
    onRegionChange: (CreatorRegion) -> Unit,
    onSaveGame: () -> Unit,
    onOpenJourney: () -> Unit,
    onOpenDeviceCheck: () -> Unit,
    onOpenInstallHub: () -> Unit,
    onBack: () -> Unit
) {
    var isLoading by remember(game.id) { mutableStateOf(true) }
    LaunchedEffect(game.id) {
        delay(280L)
        isLoading = false
    }

    if (isLoading) {
        GameDetailSkeletonScreen(onBack = onBack)
        return
    }

    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    var showDownloadSheet by remember { mutableStateOf(false) }

    val isInstalled = remember(game.androidPackage) {
        DeviceAnalyzer.isPackageInstalled(context, game.androidPackage)
    }

    val displayTitle = game.title.ifBlank { game.titleAr }
    val displayGenre = com.example.data.model.compactGenreLabel(game.genre)
    val displaySubtitle = if (strings.isArabic) game.subtitleAr else game.subtitle
    val displaySummary = if (strings.isArabic) game.summaryAr else game.summary
    val reviewText = (if (strings.isArabic) game.reviewHighlightAr else game.reviewHighlight)
        .ifBlank { displaySubtitle }

    val (gameMood, moodLabel) = remember(isInstalled, game.releaseStatus, game.rating, strings.isArabic) {
        when {
            isInstalled -> ZavioMood.QUIET_FLAME to (if (strings.isArabic) "مثبتة وجاهزة على جهازك" else "Installed on Your Device")
            game.releaseStatus == ReleaseStatus.IN_DEVELOPMENT -> ZavioMood.STORYWEAVER to (if (strings.isArabic) "لعبة قيد التطوير" else "In Development")
            game.rating >= 4.6 -> ZavioMood.SUNBEAM to (if (strings.isArabic) "الأعلى تقييماً عالمياً" else "Top-Rated Hit")
            else -> ZavioMood.WANDERER to (if (strings.isArabic) "اكتشاف عالمي" else "Global Discovery")
        }
    }

    val listState = rememberLazyListState()
    val showStickyHeader = remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 130 }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
        // 1. Curved-Cutout 16:9 Real Artwork Hero + Floating Top Controls
        item {
            val canvasBg = palette.background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10.2f)
            ) {
                GameBannerImage(
                    game = game,
                    contentDescription = displayTitle,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.56f),
                                    Color.Transparent,
                                    canvasBg.copy(alpha = 0.65f)
                                )
                            )
                        )
                )

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .align(Alignment.BottomCenter)
                ) {
                    val w = size.width
                    val h = size.height
                    val curve = Path().apply {
                        moveTo(0f, h * 0.68f)
                        quadraticTo(w * 0.25f, 0f, w * 0.56f, h * 0.45f)
                        quadraticTo(w * 0.80f, h * 0.78f, w, h * 0.22f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(path = curve, color = canvasBg)

                    val hairline = Path().apply {
                        moveTo(0f, h * 0.68f)
                        quadraticTo(w * 0.25f, 0f, w * 0.56f, h * 0.45f)
                        quadraticTo(w * 0.80f, h * 0.78f, w, h * 0.22f)
                    }
                    drawPath(
                        path = hairline,
                        brush = Brush.horizontalGradient(
                            listOf(
                                ElectricCyan.copy(alpha = 0.5f),
                                EmeraldPulse.copy(alpha = 0.65f),
                                CyberViolet.copy(alpha = 0.4f)
                            )
                        ),
                        style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                    )
                }

                // Floating Top Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.48f),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("back_button")
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.backLabel,
                                tint = Color.White
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = if (isSaved) NeonRose.copy(alpha = 0.30f) else Color.Black.copy(alpha = 0.48f),
                            border = if (isSaved) BorderStroke(1.dp, NeonRose.copy(alpha = 0.7f)) else null,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("top_favorite_button")
                        ) {
                            IconButton(onClick = onSaveGame) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = if (isSaved) strings.savedInLibrary else strings.saveToLibrary,
                                    tint = if (isSaved) NeonRose else Color.White
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.48f),
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val link = game.playStoreUrl.ifBlank {
                                        game.officialWebUrl.ifBlank { game.altStoreUrl }
                                    }
                                    val shareBody = buildString {
                                        append("$displayTitle (${game.developer})\n")
                                        append("$displaySubtitle\n")
                                        if (link.isNotBlank()) append(link)
                                    }
                                    ImageUtils.shareTextExternally(context, displayTitle, shareBody)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = strings.shareGameLabel,
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Game Identity Header + SVG Platform Vector Badges + Status Mascot
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-8).dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, palette.glassBorder),
                        color = palette.surfaceElevated
                    ) {
                        GameIconImage(
                            game = game,
                            size = 80.dp,
                            shape = RoundedCornerShape(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = game.developer,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                            CompactGenreBadge(genre = game.genre, fallbackText = displayGenre)
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            game.platforms.forEach { plat ->
                                PlatformSvgBadge(platform = plat)
                            }
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ZavioStatusCompanionPill(
                        mood = gameMood,
                        label = moodLabel
                    )
                    Surface(
                        shape = CircleShape,
                        color = EmeraldPulse.copy(alpha = 0.12f),
                        border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_zavio_vault_shield),
                                contentDescription = strings.verifiedFactBadge,
                                tint = EmeraldPulse,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (strings.isArabic) game.verifiedSourceAr else game.verifiedSource,
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldPulse,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Primary Emerald CTA: "فتح" / "Open" when installed, or Download ModalBottomSheet when not installed!
                val ctaLabel = when {
                    isInstalled -> strings.openBtn
                    game.appSizeText.isNotBlank() -> "${strings.downloadBtn}  ${game.appSizeText}"
                    else -> strings.officialInstallBtn
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(EmeraldPulse, Color(0xFF1DB954))
                            )
                        )
                        .clickable {
                            if (isInstalled) {
                                if (!DeviceAnalyzer.launchInstalledApp(context, game.androidPackage)) {
                                    showDownloadSheet = true
                                }
                            } else {
                                showDownloadSheet = true
                            }
                        }
                        .testTag("open_install_hub_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isInstalled) Icons.Rounded.PlayArrow else Icons.Rounded.Download,
                            contentDescription = null,
                            tint = Color(0xFF051A0C),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = ctaLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF051A0C)
                        )
                    }
                }

                val secondaryUrl = game.playStoreUrl.ifBlank {
                    game.appStoreUrl.ifBlank { game.altStoreUrl.ifBlank { game.officialWebUrl } }
                }
                if (secondaryUrl.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceElevated,
                        border = BorderStroke(0.75.dp, palette.glassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { DeviceAnalyzer.openExternalUrl(context, secondaryUrl) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = strings.alsoAvailableOn,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = palette.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // 3-Action Modern Control Grid: Wishlist / Device Check / Game Journey
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ZavioActionCard(
                        icon = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        label = if (isSaved) strings.savedInLibrary else strings.wishlistBtn,
                        tint = if (isSaved) NeonRose else palette.textPrimary,
                        isActive = isSaved,
                        onClick = onSaveGame,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_wishlist_button")
                    )
                    ZavioActionCard(
                        icon = Icons.Rounded.Devices,
                        label = strings.deviceCheckBtn,
                        tint = ElectricCyan,
                        onClick = onOpenDeviceCheck,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_device_check_button")
                    )
                    ZavioActionCard(
                        icon = Icons.Rounded.Timeline,
                        label = strings.gameJourneyBtn,
                        tint = CyberViolet,
                        onClick = onOpenJourney,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_journey_button")
                    )
                }
            }
        }

        // 3. Installed Detection Banner
        if (isInstalled) {
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    tintColor = EmeraldPulse.copy(alpha = 0.12f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldPulse,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = strings.installedProTipHeader,
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldPulse
                        )
                    }
                }
            }
        }

        // 4. SVG Star Ratings & Community Highlight
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(color = palette.glassBorder)
                Text(
                    text = strings.ratingsReviewsTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = String.format(Locale.US, "%.1f", game.rating),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = palette.textPrimary
                            )
                            Text(
                                text = " /5",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                        Text(
                            text = "${game.releaseYear} • ${game.platforms.size} ${if (strings.isArabic) "منصات" else "Platforms"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary
                        )
                    }

                    val baseRatio = ((game.rating - 3.5) / 1.5).toFloat().coerceIn(0.2f, 0.92f)
                    val barWeights = listOf(
                        (baseRatio * 0.85f).coerceIn(0.15f, 0.9f),
                        (baseRatio * 0.52f).coerceIn(0.12f, 0.65f),
                        0.28f,
                        0.12f,
                        0.08f
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        barWeights.forEachIndexed { idx, progress ->
                            val starCount = 5 - idx
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier.width(28.dp)
                                ) {
                                    Text(
                                        text = "$starCount",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_zavio_star),
                                        contentDescription = null,
                                        tint = if (starCount >= 4) EmeraldPulse else SunsetAmber,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = if (starCount >= 4) EmeraldPulse else SunsetAmber,
                                    trackColor = palette.surfaceElevated
                                )
                            }
                        }
                    }
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    tintColor = palette.glassFill
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.playersAreSaying,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.textPrimary
                        )
                        Text(
                            text = reviewText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }

        // 5. Game Summary + Always-Visible Active Players & Revenue + Collapsible Accordions (Awards & Records, Pro Strategies)
        item {
            var expandAwardsSection by remember(game.id) { mutableStateOf(false) }
            var expandStrategiesSection by remember(game.id) { mutableStateOf(false) }
            val strategiesList = if (strings.isArabic) game.strategiesAr else game.strategies

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(color = palette.glassBorder)
                Text(
                    text = strings.gameDetailOverview,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
                Text(
                    text = displaySummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )

                // Always-Visible Active Players & Revenue Wave Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.glassFill)
                        .border(0.85.dp, palette.glassBorder, RoundedCornerShape(20.dp))
                        .testTag("game_active_players_revenue_card")
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .align(Alignment.BottomCenter)
                    ) {
                        val w = size.width
                        val h = size.height
                        val wave = Path().apply {
                            moveTo(0f, h * 0.72f)
                            cubicTo(w * 0.18f, h * 0.25f, w * 0.34f, h * 0.85f, w * 0.52f, h * 0.42f)
                            cubicTo(w * 0.68f, h * 0.12f, w * 0.84f, h * 0.58f, w, h * 0.22f)
                        }
                        drawPath(
                            path = wave,
                            brush = Brush.horizontalGradient(
                                listOf(
                                    ElectricCyan.copy(alpha = 0.28f),
                                    EmeraldPulse.copy(alpha = 0.36f)
                                )
                            ),
                            style = Stroke(width = 3f, cap = StrokeCap.Round)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            icon = Icons.Rounded.Groups,
                            label = strings.activePlayersLabel,
                            value = if (strings.isArabic) game.activePlayersAr else game.activePlayersText,
                            accent = ElectricCyan,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            icon = Icons.Rounded.Paid,
                            label = strings.revenueLabel,
                            value = if (strings.isArabic) game.revenueAr else game.revenueText,
                            accent = EmeraldPulse,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Compact Stacked Accordion Container (ONLY Awards & Records + Pro Strategies collapse by default)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.glassFill,
                    border = BorderStroke(0.85.dp, palette.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Accordion 1: Awards & World Records
                        GameDetailAccordionSection(
                            title = strings.awardsAndRecordsTitle,
                            subtitleCollapsed = if (strings.isArabic) "اضغط لعرض الجوائز والأرقام" else "Tap to view awards & records",
                            accent = SunsetAmber,
                            expanded = expandAwardsSection,
                            onToggle = { expandAwardsSection = !expandAwardsSection },
                            testTag = "game_accordion_awards",
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_zavio_trophy),
                                    contentDescription = null,
                                    tint = SunsetAmber,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${strings.awardsLabel}: ${if (strings.isArabic) game.awardsSummaryAr else game.awardsSummary}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "${strings.worldRecordsLabel}: ${if (strings.isArabic) game.recordsSummaryAr else game.recordsSummary}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary
                                )
                            }
                        }

                        HorizontalDivider(thickness = 0.6.dp, color = palette.glassBorder)

                        // Accordion 2: Strategies & Pro Tips
                        GameDetailAccordionSection(
                            title = strings.strategiesTitle,
                            subtitleCollapsed = if (strings.isArabic) {
                                "${strategiesList.size} خطط ونصائح احترافية"
                            } else {
                                "${strategiesList.size} pro tips & strategies"
                            },
                            accent = if (isInstalled) EmeraldPulse else ElectricCyan,
                            expanded = expandStrategiesSection,
                            onToggle = { expandStrategiesSection = !expandStrategiesSection },
                            testTag = "game_accordion_strategies",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = if (isInstalled) EmeraldPulse else ElectricCyan,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                strategiesList.forEachIndexed { idx, tip ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = ElectricCyan.copy(alpha = 0.14f),
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "${idx + 1}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = ElectricCyan
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = tip,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 8. Top Content Creators — Circular YouTube Avatars with Name Beside/Underneath!
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(color = palette.glassBorder)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.VideoLibrary,
                        contentDescription = null,
                        tint = CyberViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.creatorsTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassPill(
                        text = strings.regionArab,
                        selected = creatorRegion == CreatorRegion.ARAB,
                        accentColor = CyberViolet,
                        onClick = { onRegionChange(CreatorRegion.ARAB) }
                    )
                    GlassPill(
                        text = strings.regionGlobal,
                        selected = creatorRegion == CreatorRegion.GLOBAL,
                        accentColor = CyberViolet,
                        onClick = { onRegionChange(CreatorRegion.GLOBAL) }
                    )
                    GlassPill(
                        text = strings.regionBoth,
                        selected = creatorRegion == CreatorRegion.BOTH,
                        accentColor = CyberViolet,
                        onClick = { onRegionChange(CreatorRegion.BOTH) }
                    )
                }

                if (creatorRegion == CreatorRegion.ARAB || creatorRegion == CreatorRegion.BOTH) {
                    Text(
                        text = strings.arabCreatorsLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(game.creatorsArab, key = { "arab_$it" }) { creator ->
                            YoutubeCreatorAvatarChip(
                                name = creator,
                                accent = ElectricCyan,
                                subtitle = strings.creatorWatchYoutube,
                                onClick = {
                                    val query = Uri.encode("$creator ${game.title}")
                                    DeviceAnalyzer.openExternalUrl(
                                        context,
                                        "https://www.youtube.com/results?search_query=$query"
                                    )
                                }
                            )
                        }
                    }
                }

                if (creatorRegion == CreatorRegion.GLOBAL || creatorRegion == CreatorRegion.BOTH) {
                    Text(
                        text = strings.globalCreatorsLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberViolet
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(game.creatorsGlobal, key = { "global_$it" }) { creator ->
                            YoutubeCreatorAvatarChip(
                                name = creator,
                                accent = CyberViolet,
                                subtitle = strings.creatorWatchYoutube,
                                onClick = {
                                    val query = Uri.encode("$creator ${game.title}")
                                    DeviceAnalyzer.openExternalUrl(
                                        context,
                                        "https://www.youtube.com/results?search_query=$query"
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // In-Place Official Download Sources ModalBottomSheet
    if (showDownloadSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showDownloadSheet = false },
            sheetState = sheetState,
            containerColor = palette.surfaceCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.chooseDownloadSource,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
                Text(
                    text = "$displayTitle • ${strings.installHubSubtitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )

                if (game.playStoreUrl.isNotBlank()) {
                    DownloadSourceSheetRow(
                        icon = Icons.Rounded.Shop,
                        title = strings.googlePlayOfficial,
                        accent = EmeraldPulse,
                        openLabel = strings.openLink,
                        onClick = {
                            showDownloadSheet = false
                            DeviceAnalyzer.openExternalUrl(context, game.playStoreUrl)
                        }
                    )
                }
                if (game.appStoreUrl.isNotBlank()) {
                    DownloadSourceSheetRow(
                        icon = Icons.Rounded.PhoneAndroid,
                        title = strings.appStoreOfficial,
                        accent = ElectricCyan,
                        openLabel = strings.openLink,
                        onClick = {
                            showDownloadSheet = false
                            DeviceAnalyzer.openExternalUrl(context, game.appStoreUrl)
                        }
                    )
                }
                if (game.altStoreUrl.isNotBlank()) {
                    DownloadSourceSheetRow(
                        icon = Icons.Rounded.Store,
                        title = strings.altStoresOfficial,
                        accent = SunsetAmber,
                        openLabel = strings.openLink,
                        onClick = {
                            showDownloadSheet = false
                            DeviceAnalyzer.openExternalUrl(context, game.altStoreUrl)
                        }
                    )
                }
                if (game.officialWebUrl.isNotBlank()) {
                    DownloadSourceSheetRow(
                        icon = Icons.Rounded.Public,
                        title = strings.officialWebsiteLabel,
                        accent = CyberViolet,
                        openLabel = strings.openLink,
                        onClick = {
                            showDownloadSheet = false
                            DeviceAnalyzer.openExternalUrl(context, game.officialWebUrl)
                        }
                    )
                }
                if (game.playStoreUrl.isBlank() && game.appStoreUrl.isBlank() &&
                    game.altStoreUrl.isBlank() && game.officialWebUrl.isBlank()
                ) {
                    DownloadSourceSheetRow(
                        icon = Icons.Rounded.Public,
                        title = strings.installHubTitle,
                        accent = ElectricCyan,
                        openLabel = strings.openLink,
                        onClick = {
                            showDownloadSheet = false
                            onOpenInstallHub()
                        }
                    )
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }

        AnimatedVisibility(
            visible = showStickyHeader.value,
            enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { -it },
            exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { -it },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            FrostedStickyHeader {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.surfaceElevated,
                        border = BorderStroke(0.75.dp, palette.borderDim),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.backLabel,
                                tint = palette.textPrimary
                            )
                        }
                    }

                    GameIconImage(
                        game = game,
                        size = 36.dp,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Surface(
                        shape = CircleShape,
                        color = if (isSaved) EmeraldPulse.copy(alpha = 0.2f) else palette.surfaceElevated,
                        border = BorderStroke(0.75.dp, if (isSaved) EmeraldPulse else palette.borderDim),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(onClick = onSaveGame) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = strings.saveToLibrary,
                                tint = if (isSaved) EmeraldPulse else palette.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameDetailAccordionSection(
    title: String,
    subtitleCollapsed: String,
    accent: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    leadingIcon: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    val palette = ZavioTheme.colors
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "accordion_chevron_$testTag"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(onClick = onToggle)
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = if (palette.isDark) 0.16f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                leadingIcon()
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!expanded && subtitleCollapsed.isNotBlank()) {
                    Text(
                        text = subtitleCollapsed,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = if (expanded) accent.copy(alpha = 0.18f) else palette.surfaceElevated,
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = if (expanded) accent else palette.textSecondary,
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(chevronRotation)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = tween(240)) + fadeIn(animationSpec = tween(200)),
            exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(animationSpec = tween(150))
        ) {
            content()
        }
    }
}

