package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.R
import com.example.data.model.SavedGame
import com.example.data.model.toGameDossier
import com.example.i18n.LocalAppStrings
import com.example.ui.components.GameIconImage
import com.example.ui.components.GlassCard
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedGlassBg
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassBorderDim
import com.example.ui.theme.NeonRose
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.DataState
import com.example.util.DeviceAnalyzer

private enum class FavoritesLibraryFilter {
    ALL, INSTALLED, AI_DOSSIERS
}

@Composable
fun FavoritesScreen(
    savedGamesState: DataState<List<SavedGame>>,
    onOpenGameDetail: (String) -> Unit,
    onRemoveFavorite: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var activeFilter by remember { mutableStateOf(FavoritesLibraryFilter.ALL) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Sleek Library Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.tabFavorites,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = strings.aiSavedLibraryTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ZavioMoodMascot(mood = ZavioMood.STARGAZER, size = 34.dp)
        }

        when (savedGamesState) {
            is DataState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ElectricCyan)
                }
            }

            is DataState.Error -> {
                Text(
                    text = savedGamesState.message,
                    color = NeonRose,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }

            is DataState.Success -> {
                val allDossiers = remember(savedGamesState.data) {
                    savedGamesState.data.map { it.toGameDossier() }
                }
                val installedIds = remember(allDossiers) {
                    allDossiers.filter {
                        it.androidPackage.isNotBlank() && DeviceAnalyzer.isPackageInstalled(context, it.androidPackage)
                    }.map { it.id }.toSet()
                }
                val filtered = remember(allDossiers, activeFilter, installedIds) {
                    when (activeFilter) {
                        FavoritesLibraryFilter.ALL -> allDossiers
                        FavoritesLibraryFilter.INSTALLED -> allDossiers.filter { it.id in installedIds }
                        FavoritesLibraryFilter.AI_DOSSIERS -> allDossiers.filter { it.aiGenerated }
                    }
                }

                // Segmented Filter Pills
                val filterItems = listOf(
                    FavoritesLibraryFilter.ALL to "${strings.filterAll} (${allDossiers.size})",
                    FavoritesLibraryFilter.INSTALLED to "${strings.filterOnDevice} (${installedIds.size})",
                    FavoritesLibraryFilter.AI_DOSSIERS to (if (strings.isArabic) "ملفات AI" else "AI Dossiers")
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filterItems, key = { it.first.name }) { (filter, label) ->
                        val selected = activeFilter == filter
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) TextPrimary else ElevatedGlassBg,
                            border = if (selected) null else BorderStroke(0.75.dp, GlassBorderDim),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { activeFilter = filter }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) ObsidianBg else TextSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                HorizontalDivider(color = GlassBorderDim.copy(alpha = 0.6f))

                if (filtered.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        ZavioMoodMascot(
                            mood = ZavioMood.STARGAZER,
                            size = 76.dp
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (allDossiers.isEmpty()) strings.favoritesEmptyTitle else strings.emptyFilterTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (allDossiers.isEmpty()) strings.favoritesEmptySubtitle else strings.emptyFilterSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { "fav_${it.id}" }) { dossier ->
                            val isInstalled = dossier.id in installedIds
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("favorite_item_${dossier.id}"),
                                onClick = { onOpenGameDetail(dossier.id) },
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GameIconImage(
                                        game = dossier,
                                        size = 64.dp,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = dossier.title,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (dossier.aiGenerated) {
                                                Icon(
                                                    imageVector = Icons.Rounded.AutoAwesome,
                                                    contentDescription = strings.aiCreatedBadge,
                                                    tint = CyberViolet,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${dossier.developer} • ${dossier.genre}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_zavio_star),
                                                contentDescription = null,
                                                tint = SunsetAmber,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "${String.format("%.1f", dossier.rating)} • ${dossier.releaseYear}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextSecondary
                                            )
                                            if (isInstalled) {
                                                Text(
                                                    text = "• ${strings.installedBadge}",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = EmeraldPulse
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isInstalled) EmeraldPulse.copy(alpha = 0.14f) else Color.Transparent,
                                        border = BorderStroke(1.2.dp, EmeraldPulse),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(CircleShape)
                                            .clickable {
                                                if (isInstalled) {
                                                    if (!DeviceAnalyzer.launchInstalledApp(context, dossier.androidPackage)) {
                                                        onOpenGameDetail(dossier.id)
                                                    }
                                                } else {
                                                    onOpenGameDetail(dossier.id)
                                                }
                                            }
                                    ) {
                                        Text(
                                            text = if (isInstalled) strings.playBtn else strings.viewBtn,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = EmeraldPulse,
                                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                                        )
                                    }
                                    IconButton(onClick = { onRemoveFavorite(dossier.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.BookmarkRemove,
                                            contentDescription = strings.removeFromFavorites,
                                            tint = TextSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
