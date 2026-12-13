package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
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
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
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
import com.example.ui.theme.GlassBorderDim
import com.example.ui.theme.GlassFillLight
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AiCompatUiState
import com.example.util.DeviceAnalyzer

@Composable
fun GameJourneyScreen(
    game: GameDossier,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val milestones = if (strings.isArabic) game.journeyMilestonesAr else game.journeyMilestones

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(milestones) { idx, milestone ->
                val accent = when (idx % 3) {
                    0 -> ElectricCyan
                    1 -> CyberViolet
                    else -> EmeraldPulse
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(36.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = accent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent
                                )
                            }
                        }
                        if (idx < milestones.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(1.5.dp)
                                    .height(44.dp)
                                    .background(GlassBorderDim)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    GlassCard(modifier = Modifier.weight(1f)) {
                        Text(
                            text = milestone,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Score & FPS Card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.compatibilityScoreLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextSecondary
                                )
                                Text(
                                    text = activeReport.verdictTitle,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = scoreColor
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = scoreColor.copy(alpha = 0.14f),
                                border = BorderStroke(1.5.dp, scoreColor.copy(alpha = 0.6f)),
                                modifier = Modifier.size(68.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${activeReport.scorePercent}%",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = scoreColor
                                    )
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { activeReport.scorePercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = scoreColor,
                            trackColor = GlassFillLight
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${strings.expectedFpsLabel}: ${activeReport.expectedPerformance}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // 2. Open Hardware Info Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Memory,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.yourHardwareTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = "${specs.manufacturer} ${specs.deviceModel} • Android ${specs.androidVersion}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "RAM: ${specs.totalRamGb} GB (${specs.availableRamGb} GB free) • CPU: ${specs.cpuCores} Cores (${specs.primaryAbi})",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan
                    )
                    Text(
                        text = "Free Storage: ${specs.freeStorageGb} GB",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }

            // 3. Potential Issues (open section)
            if (activeReport.issues.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HorizontalDivider(color = GlassBorderDim)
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
                            Text(
                                text = "• $issue",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // 4. Optimization Tips (open section)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = GlassBorderDim)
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
                            color = TextPrimary
                        )
                    }
                    activeReport.tips.forEach { tip ->
                        Text(
                            text = "• $tip",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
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
                    color = TextPrimary
                )
                Text(
                    text = url,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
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
