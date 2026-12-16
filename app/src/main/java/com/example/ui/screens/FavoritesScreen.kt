package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GameDossier
import com.example.data.model.SavedGame
import com.example.data.model.toGameDossier
import com.example.i18n.LocalAppStrings
import com.example.ui.components.FrostedStickyHeader
import com.example.ui.components.GameBannerImage
import com.example.ui.components.GameIconImage
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.components.cascadeReveal
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.ui.viewmodel.DataState
import com.example.util.DeviceAnalyzer
import java.util.Locale

private enum class FavoritesLibraryFilter {
    ALL, INSTALLED, AI_DOSSIERS
}

@Composable
fun FavoritesScreen(
    savedGamesState: DataState<List<SavedGame>>,
    catalogGames: List<GameDossier> = emptyList(),
    onOpenGameDetail: (String) -> Unit,
    onRemoveFavorite: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    var activeFilter by remember { mutableStateOf(FavoritesLibraryFilter.ALL) }

    val density = LocalDensity.current
    var stickyHeaderHeightPx by remember { mutableIntStateOf(0) }
    val topContentPadding = if (stickyHeaderHeightPx > 0) {
        with(density) { stickyHeaderHeightPx.toDp() }
    } else {
        112.dp
    }

    val catalogById = remember(catalogGames) { catalogGames.associateBy { it.id } }
    val allDossiers = remember(savedGamesState, catalogById) {
        (savedGamesState as? DataState.Success)?.data
            ?.map { saved -> catalogById[saved.id] ?: saved.toGameDossier() }
            .orEmpty()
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

    Box(modifier = Modifier.fillMaxSize()) {
        when (savedGamesState) {
            is DataState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = topContentPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ElectricCyan)
                }
            }

            is DataState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = topContentPadding)
                ) {
                    Text(
                        text = savedGamesState.message,
                        color = NeonRose,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            is DataState.Success -> {
                if (filtered.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = topContentPadding, start = 32.dp, end = 32.dp)
                            .cascadeReveal(index = 0, replayKey = activeFilter),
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
                            color = palette.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (allDossiers.isEmpty()) strings.favoritesEmptySubtitle else strings.emptyFilterSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = topContentPadding + 16.dp,
                            bottom = 116.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        itemsIndexed(filtered, key = { _, item -> "fav_${item.id}" }) { index, dossier ->
                            val isInstalled = dossier.id in installedIds
                            Box(modifier = Modifier.cascadeReveal(index = index, replayKey = activeFilter)) {
                                FavoriteGameEditorialCard(
                                    dossier = dossier,
                                    isInstalled = isInstalled,
                                    onOpenDetail = { onOpenGameDetail(dossier.id) },
                                    onPrimaryAction = {
                                        if (isInstalled) {
                                            if (!DeviceAnalyzer.launchInstalledApp(context, dossier.androidPackage)) {
                                                onOpenGameDetail(dossier.id)
                                            }
                                        } else {
                                            onOpenGameDetail(dossier.id)
                                        }
                                    },
                                    onRemoveFavorite = { onRemoveFavorite(dossier.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        FrostedStickyHeader(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onSizeChanged { stickyHeaderHeightPx = it.height }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.tabFavorites,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (strings.isArabic) "ألعابك المحفوظة والمثبتة على جهازك" else "Your saved games & installed titles",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(12.dp))
                ZavioMoodMascot(
                    mood = if (allDossiers.isNotEmpty()) ZavioMood.SUNBEAM else ZavioMood.STARGAZER,
                    size = 42.dp
                )
            }

            if (savedGamesState is DataState.Success) {
                val filterItems = listOf(
                    FavoritesLibraryFilter.ALL to "${strings.filterAll} (${allDossiers.size})",
                    FavoritesLibraryFilter.INSTALLED to "${strings.filterOnDevice} (${installedIds.size})",
                    FavoritesLibraryFilter.AI_DOSSIERS to (if (strings.isArabic) "ملفات AI" else "AI Dossiers")
                )
                LazyRow(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filterItems, key = { it.first.name }) { (filter, label) ->
                        val selected = activeFilter == filter
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) palette.textPrimary else palette.surfaceElevated,
                            border = if (selected) null else BorderStroke(0.75.dp, palette.glassBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { activeFilter = filter }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) palette.background else palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Handcrafted editorial game library card with atmospheric banner artwork, crisp game icon,
 * live "Installed on Device" badge, tactile Open/View pill CTA, and zero harsh inner dividers.
 */
@Composable
private fun FavoriteGameEditorialCard(
    dossier: GameDossier,
    isInstalled: Boolean,
    onOpenDetail: () -> Unit,
    onPrimaryAction: () -> Unit,
    onRemoveFavorite: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val cardShape = RoundedCornerShape(26.dp)
    val cardTitle = dossier.title.ifBlank { dossier.titleAr }
    val cardGenre = com.example.data.model.compactGenreLabel(dossier.genre)
    val formattedRating = remember(dossier.rating) {
        String.format(Locale.US, "%.1f", dossier.rating)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(178.dp)
            .shadow(
                elevation = if (palette.isDark) 10.dp else 6.dp,
                shape = cardShape,
                ambientColor = Color.Black.copy(alpha = 0.25f),
                spotColor = Color.Black.copy(alpha = 0.28f)
            )
            .clip(cardShape)
            .background(palette.surfaceCard)
            .border(
                width = 0.85.dp,
                color = if (isInstalled) EmeraldPulse.copy(alpha = 0.42f) else palette.glassBorder,
                shape = cardShape
            )
            .clickable(onClick = onOpenDetail)
            .testTag("favorite_item_${dossier.id}")
    ) {
        // 1. Atmospheric Game Artwork Backdrop
        GameBannerImage(
            game = dossier,
            modifier = Modifier.fillMaxSize(),
            contentDescription = cardTitle
        )

        // 2. Multi-stop Cinematic Scrim for rich contrast & natural visual depth
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Black.copy(alpha = 0.34f),
                            0.42f to Color.Black.copy(alpha = 0.48f),
                            0.74f to Color(0xFF0A0B10).copy(alpha = 0.88f),
                            1.0f to Color(0xFF08090E).copy(alpha = 0.96f)
                        )
                    )
                )
        )

        // 3. Top Row: Frosted Rating + Genre Tag (Start) & Unfavorite Heart Circle (End)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(start = 12.dp, end = 10.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.54f),
                    border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.20f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_zavio_star),
                            contentDescription = null,
                            tint = SunsetAmber,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "$formattedRating • $cardGenre",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (dossier.aiGenerated) {
                    Surface(
                        shape = CircleShape,
                        color = CyberViolet.copy(alpha = 0.85f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = strings.aiCreatedBadge,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "AI",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.50f),
                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.18f)),
                modifier = Modifier.size(44.dp)
            ) {
                IconButton(
                    onClick = onRemoveFavorite,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = strings.removeFromFavorites,
                        tint = NeonRose,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 4. Bottom Dock: Crisp Game Icon + Game Name + "Installed on Device" + Tactile "Open" Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.2.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
            ) {
                GameIconImage(
                    game = dossier,
                    size = 58.dp,
                    shape = RoundedCornerShape(16.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = cardTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (isInstalled) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(EmeraldPulse)
                        )
                        Text(
                            text = strings.installedBadge,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldPulse,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = "${dossier.developer} • ${dossier.releaseYear}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.76f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = if (isInstalled) EmeraldPulse else Color.White.copy(alpha = 0.94f),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onPrimaryAction)
                    .testTag("favorite_action_${dossier.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isInstalled) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Text(
                        text = if (isInstalled) strings.openBtn else strings.viewBtn,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.Black,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
