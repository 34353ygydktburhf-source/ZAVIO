package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DeviceHardwareSpecs
import com.example.data.model.GameDossier
import com.example.i18n.LocalAppStrings
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPageHeader
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.ui.viewmodel.AiCompatUiState
import com.example.util.DeviceAnalyzer

@Composable
fun GameJourneyScreen(
    game: GameDossier,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val milestones = if (strings.isArabic) game.journeyMilestonesAr else game.journeyMilestones
    val yearRegex = remember { Regex("(19|20)\\d{2}") }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassPageHeader(
            title = strings.journeyPageTitle,
            subtitle = "${if (strings.isArabic) game.titleAr else game.title} • ${strings.journeyPageSubtitle}",
            onBack = onBack,
            backContentDescription = strings.backLabel
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            itemsIndexed(milestones) { idx, milestone ->
                val accent = when (idx % 3) {
                    0 -> ElectricCyan
                    1 -> CyberViolet
                    else -> EmeraldPulse
                }
                val yearTag = remember(milestone) { yearRegex.find(milestone)?.value }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(42.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = accent.copy(alpha = 0.18f),
                            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f)),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = accent
                                )
                            }
                        }
                        if (idx < milestones.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(54.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(accent.copy(alpha = 0.55f), palette.glassBorder)
                                        )
                                    )
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    GlassCard(
                        modifier = Modifier.weight(1f),
                        tintColor = accent.copy(alpha = 0.08f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (yearTag != null) {
                                Surface(
                                    shape = CircleShape,
                                    color = accent.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = yearTag,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = milestone,
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceCompatibilityScreen(
    game: GameDossier,
    aiCompatState: AiCompatUiState,
    onRunAiCheck: (DeviceHardwareSpecs) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val specs = remember { DeviceAnalyzer.inspectHardware(context) }
    val localReport = remember(game.id, strings.isArabic) {
        DeviceAnalyzer.computeLocalCompatibility(game, specs, strings.isArabic)
    }

    val activeReport = (aiCompatState as? AiCompatUiState.Success)?.report ?: localReport
    val scoreColor = when {
        activeReport.scorePercent >= 80 -> EmeraldPulse
        activeReport.scorePercent >= 55 -> SunsetAmber
        else -> NeonRose
    }

    var targetFraction by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(activeReport.scorePercent) {
        targetFraction = (activeReport.scorePercent / 100f).coerceIn(0f, 1f)
    }
    val animatedSweep by animateFloatAsState(
        targetValue = targetFraction * 270f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "compat_gauge_sweep"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        GlassPageHeader(
            title = strings.deviceCheckTitle,
            subtitle = "${if (strings.isArabic) game.titleAr else game.title} • ${strings.deviceCheckSubtitle}",
            onBack = onBack,
            backContentDescription = strings.backLabel
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Animated Radial Telemetry Gauge + Verdict Card
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    tintColor = scoreColor.copy(alpha = 0.08f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val trackColor = palette.glassBorder.copy(alpha = 0.4f)
                        Box(
                            modifier = Modifier.size(104.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokePx = 10.dp.toPx()
                                val inset = strokePx / 2f
                                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                                drawArc(
                                    color = trackColor,
                                    startAngle = 135f,
                                    sweepAngle = 270f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        listOf(ElectricCyan, scoreColor)
                                    ),
                                    startAngle = 135f,
                                    sweepAngle = animatedSweep,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${activeReport.scorePercent}%",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 22.sp
                                    ),
                                    color = scoreColor
                                )
                                Text(
                                    text = strings.compatibilityScoreLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = activeReport.verdictTitle,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = scoreColor
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${strings.expectedFpsLabel}: ${activeReport.expectedPerformance}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 2. 2x2 Hardware Telemetry Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.yourHardwareTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HardwareSpecTile(
                            icon = Icons.Rounded.PhoneAndroid,
                            label = "${specs.manufacturer} ${specs.deviceModel}",
                            value = "Android ${specs.androidVersion}",
                            accent = ElectricCyan,
                            modifier = Modifier.weight(1f)
                        )
                        HardwareSpecTile(
                            icon = Icons.Rounded.Memory,
                            label = "RAM",
                            value = "${specs.totalRamGb} GB (${specs.availableRamGb} GB free)",
                            accent = EmeraldPulse,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HardwareSpecTile(
                            icon = Icons.Rounded.Speed,
                            label = "CPU",
                            value = "${specs.cpuCores} Cores • ${specs.primaryAbi}",
                            accent = CyberViolet,
                            modifier = Modifier.weight(1f)
                        )
                        HardwareSpecTile(
                            icon = Icons.Rounded.SdStorage,
                            label = if (strings.isArabic) "التخزين المتاح" else "Free Storage",
                            value = "${specs.freeStorageGb} GB",
                            accent = SunsetAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Potential Issues
            if (activeReport.issues.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HorizontalDivider(color = palette.glassBorder)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = SunsetAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.potentialIssuesLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = SunsetAmber
                            )
                        }
                        activeReport.issues.forEach { issue ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), tintColor = SunsetAmber.copy(alpha = 0.08f)) {
                                Text(
                                    text = "• $issue",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 4. Optimization Tips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = palette.glassBorder)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldPulse,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.optimizationTipsLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                    }
                    activeReport.tips.forEach { tip ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "• $tip",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }

            // 5. Deep AI Analysis Trigger
            item {
                AnimatedVisibility(visible = aiCompatState is AiCompatUiState.Error, enter = fadeIn()) {
                    Text(
                        text = (aiCompatState as? AiCompatUiState.Error)?.message.orEmpty(),
                        color = NeonRose,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                GlassPrimaryButton(
                    text = if (aiCompatState is AiCompatUiState.Analyzing) strings.runningAiCheck else strings.runAiDeepCheck,
                    icon = Icons.Rounded.AutoAwesome,
                    enabled = aiCompatState !is AiCompatUiState.Analyzing,
                    onClick = { onRunAiCheck(specs) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("run_ai_compat_button")
                )
            }
        }
    }
}

@Composable
private fun HardwareSpecTile(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = ZavioTheme.colors
    GlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    maxLines = 1
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                maxLines = 2
            )
        }
    }
}

@Composable
fun OfficialInstallScreen(
    game: GameDossier,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current

    Column(modifier = Modifier.fillMaxSize()) {
        GlassPageHeader(
            title = strings.installHubTitle,
            subtitle = "${if (strings.isArabic) game.titleAr else game.title} • ${strings.installHubSubtitle}",
            onBack = onBack,
            backContentDescription = strings.backLabel
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (game.playStoreUrl.isNotBlank()) {
                item {
                    StoreLinkCard(
                        icon = Icons.Rounded.Shop,
                        title = strings.googlePlayOfficial,
                        url = game.playStoreUrl,
                        accent = EmeraldPulse,
                        openLabel = strings.openLink,
                        onOpen = { DeviceAnalyzer.openExternalUrl(context, game.playStoreUrl) }
                    )
                }
            }
            if (game.appStoreUrl.isNotBlank()) {
                item {
                    StoreLinkCard(
                        icon = Icons.Rounded.PhoneAndroid,
                        title = strings.appStoreOfficial,
                        url = game.appStoreUrl,
                        accent = ElectricCyan,
                        openLabel = strings.openLink,
                        onOpen = { DeviceAnalyzer.openExternalUrl(context, game.appStoreUrl) }
                    )
                }
            }
            if (game.altStoreUrl.isNotBlank()) {
                item {
                    StoreLinkCard(
                        icon = Icons.Rounded.Store,
                        title = strings.altStoresOfficial,
                        url = game.altStoreUrl,
                        accent = SunsetAmber,
                        openLabel = strings.openLink,
                        onOpen = { DeviceAnalyzer.openExternalUrl(context, game.altStoreUrl) }
                    )
                }
            }
            if (game.officialWebUrl.isNotBlank()) {
                item {
                    StoreLinkCard(
                        icon = Icons.Rounded.Public,
                        title = strings.officialWebsiteLabel,
                        url = game.officialWebUrl,
                        accent = CyberViolet,
                        openLabel = strings.openLink,
                        onOpen = { DeviceAnalyzer.openExternalUrl(context, game.officialWebUrl) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreLinkCard(
    icon: ImageVector,
    title: String,
    url: String,
    accent: Color,
    openLabel: String,
    onOpen: () -> Unit
) {
    val palette = ZavioTheme.colors
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpen
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.14f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = accent)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = url,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(8.dp))
            GlassPill(
                text = openLabel,
                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                accentColor = accent,
                selected = true
            )
        }
    }
}
