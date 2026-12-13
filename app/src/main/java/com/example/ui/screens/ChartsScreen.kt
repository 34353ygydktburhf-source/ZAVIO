package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GameDossier
import com.example.data.model.GamePlatform
import com.example.data.model.ReleaseStatus
import com.example.i18n.LocalAppStrings
import com.example.ui.components.GameIconImage
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.util.DeviceAnalyzer
import java.util.Locale

private enum class ChartRankingTab {
    TOP_CHARTS, TRENDING, GROSSING, NEW_IN_DEV
}

@Composable
fun ChartsScreen(
    games: List<GameDossier>,
    onOpenGameDetail: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    var selectedTab by remember { mutableStateOf(ChartRankingTab.TOP_CHARTS) }
    var selectedPlatform by remember { mutableStateOf<GamePlatform?>(null) }

    val installedIds = remember(games) {
        games.filter {
            it.androidPackage.isNotBlank() && DeviceAnalyzer.isPackageInstalled(context, it.androidPackage)
        }.map { it.id }.toSet()
    }

    val rankedGames = remember(games, selectedTab, selectedPlatform) {
        val platformFiltered = if (selectedPlatform == null) {
            games
        } else {
            games.filter { selectedPlatform in it.platforms }
        }
        when (selectedTab) {
            ChartRankingTab.TOP_CHARTS -> platformFiltered.sortedByDescending { it.rating }
            ChartRankingTab.TRENDING -> platformFiltered.sortedByDescending {
                (if (it.releaseStatus == ReleaseStatus.NEW_RELEASE) 10.0 else 0.0) + it.rating
            }
            ChartRankingTab.GROSSING -> platformFiltered.sortedByDescending {
                val hasBillion = it.revenueText.contains("B", ignoreCase = true)
                (if (hasBillion) 100.0 else 0.0) + it.rating
            }
            ChartRankingTab.NEW_IN_DEV -> platformFiltered.sortedByDescending { it.releaseYear }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Header Row (clean TapTap Top Charts look)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.chartsTitle,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
                Text(
                    text = strings.chartsSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ZavioMoodMascot(mood = ZavioMood.CHALLENGER, size = 34.dp)
        }

        // TapTap-style Underline Ranking Tabs
        val rankingTabs = listOf(
            ChartRankingTab.TOP_CHARTS to (if (strings.isArabic) "أفضل التقييمات" else "Top Charts"),
            ChartRankingTab.TRENDING to (if (strings.isArabic) "الرائج الآن" else "Trending"),
            ChartRankingTab.GROSSING to (if (strings.isArabic) "الأعلى إيراداً" else "Grossing"),
            ChartRankingTab.NEW_IN_DEV to (if (strings.isArabic) "الأحدث" else "New & Upcoming")
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items(rankingTabs, key = { it.first.name }) { (tab, label) ->
                val isSelected = selectedTab == tab
                Column(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { selectedTab = tab }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSelected) palette.textPrimary else palette.textSecondary
                    )
                    Spacer(Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .width(if (isSelected) 32.dp else 0.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) EmeraldPulse else Color.Transparent)
                    )
                }
            }
        }

        // Compact Platform Filter Strip
        val platformChips = listOf(
            null to strings.filterAll,
            GamePlatform.ANDROID to strings.filterAndroid,
            GamePlatform.IOS to strings.filterIos,
            GamePlatform.PC to strings.filterPc,
            GamePlatform.CONSOLE to strings.filterConsole
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(platformChips, key = { it.first?.name ?: "ALL" }) { (platform, label) ->
                val selected = selectedPlatform == platform
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) palette.textPrimary else palette.surfaceElevated,
                    border = if (selected) null else BorderStroke(0.75.dp, palette.glassBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedPlatform = platform }
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) palette.background else palette.textSecondary,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = palette.glassBorder.copy(alpha = 0.6f))

        // Numbered TapTap Top Charts List (Clean rows, crisp typography, Emerald Play/Download pill)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 6.dp, bottom = 112.dp)
        ) {
            itemsIndexed(rankedGames, key = { _, g -> "chart_row_${g.id}" }) { index, game ->
                val isInstalled = game.id in installedIds
                val rankColor = when (index) {
                    0 -> SunsetAmber
                    1 -> ElectricCyan
                    2 -> CyberViolet
                    else -> palette.textSecondary
                }
                val title = if (strings.isArabic) game.titleAr else game.title
                val genre = if (strings.isArabic) game.genreAr else game.genre
                val subMetric = when (selectedTab) {
                    ChartRankingTab.GROSSING -> if (strings.isArabic) game.revenueAr else game.revenueText
                    ChartRankingTab.NEW_IN_DEV -> "${game.releaseYear} • $genre"
                    else -> if (strings.isArabic) game.activePlayersAr else game.activePlayersText
                }
                val ctaText = when {
                    isInstalled -> strings.openBtn
                    game.androidPackage.isNotBlank() || game.playStoreUrl.isNotBlank() -> strings.downloadBtn
                    else -> strings.viewBtn
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenGameDetail(game.id) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("chart_item_${game.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        ),
                        color = rankColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(30.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    GameIconImage(
                        game = game,
                        size = 60.dp,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_zavio_star),
                                contentDescription = null,
                                tint = EmeraldPulse,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f", game.rating),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldPulse
                            )
                            Text(
                                text = "• $genre",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = subMetric,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        shape = CircleShape,
                        color = if (isInstalled) EmeraldPulse.copy(alpha = 0.14f) else Color.Transparent,
                        border = BorderStroke(1.25.dp, EmeraldPulse),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                if (isInstalled) {
                                    if (!DeviceAnalyzer.launchInstalledApp(context, game.androidPackage)) {
                                        onOpenGameDetail(game.id)
                                    }
                                } else {
                                    onOpenGameDetail(game.id)
                                }
                            }
                    ) {
                        Text(
                            text = ctaText,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = EmeraldPulse,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                        )
                    }
                }
                HorizontalDivider(
                    color = palette.glassBorder.copy(alpha = 0.35f),
                    modifier = Modifier.padding(start = 56.dp, end = 16.dp)
                )
            }
        }
    }
}
