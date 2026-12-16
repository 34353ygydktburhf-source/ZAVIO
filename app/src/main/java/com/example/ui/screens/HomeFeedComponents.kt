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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.data.model.GameDossier
import com.example.data.model.GamePlatform
import com.example.data.model.ReleaseStatus
import com.example.data.model.compactGenreLabel
import com.example.i18n.LocalAppStrings
import com.example.ui.components.FrostedStickyHeader
import com.example.ui.components.GameBannerImage
import com.example.ui.components.GameIconImage
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import java.util.Locale
import kotlin.random.Random

internal enum class TapTapTopSection {
    DISCOVER, CHARTS, ON_DEVICE, IN_DEV, GAMELIST
}

internal enum class SearchQuickCategory(val labelEn: String, val labelAr: String) {
    EDITORS_CHOICE("Editors' Choice", "اختيار المحررين"),
    STRATEGY("Strategy & MOBA", "استراتيجية وموبا"),
    ACTION("Action & Shooter", "أكشن وتصويب"),
    ANDROID("Android Games", "ألعاب أندرويد"),
    PC_CONSOLE("PC & Console", "كمبيوتر وكونسول")
}

internal data class CuratedShelfSpec(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val curatorName: String,
    val curatorBadgeColor: Color,
    val games: List<GameDossier>
)

internal sealed interface DiscoverFeedItem {
    val stableKey: String

    data class GameCard(
        override val stableKey: String,
        val game: GameDossier,
        val isSpotlight: Boolean
    ) : DiscoverFeedItem

    data class CategoryShelf(
        override val stableKey: String,
        val shelf: CuratedShelfSpec
    ) : DiscoverFeedItem
}

internal data class SearchCategoryTile(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val colors: List<Color>,
    val previewGameId: String,
    val targetSection: TapTapTopSection = TapTapTopSection.DISCOVER,
    val searchCategory: SearchQuickCategory? = null,
    val openStore: Boolean = false
)

internal fun buildInterleavedDiscoverFeed(
    games: List<GameDossier>,
    batchCount: Int,
    seed: Int
): List<DiscoverFeedItem> {
    val shelfTemplates = listOf(
        Triple("strategy_legends", "Deep Strategy & Clan Wars", "ألعاب الاستراتيجية وبناء الإمبراطوريات") to
            ("ZAVIO Tactical" to EmeraldPulse),
        Triple("esports_arena", "Competitive Esports & Shooters", "ساحات المنافسة والبطولات الحية") to
            ("Arab Pro Hub" to SunsetAmber),
        Triple("hidden_gems", "Best Hidden Gems Loved by Gamers", "جواهر خفية يعشقها اللاعبون") to
            ("T-CY" to ElectricCyan),
        Triple("open_worlds", "Massive Open-World Journeys", "عوالم مفتوحة ومغامرات ملحمية") to
            ("Lore Seekers" to CyberViolet),
        Triple("mobile_giants", "Top Mobile Powerhouses", "أقوى ألعاب الموبايل العالمية") to
            ("PocketPulse" to ElectricCyan),
        Triple("crossplay_hits", "PC & Console Cross-Play Hits", "ألعاب الكمبيوتر والكونسول المشتركة") to
            ("CrossArena" to SunsetAmber),
        Triple("upcoming_hype", "Most Anticipated Releases", "أكثر الألعاب المنتظرة قيد التطوير") to
            ("Radar 2026" to CyberViolet),
        Triple("high_rated", "Top 4.7+ Rated Masterpieces", "أعلى الألعاب تقييماً في العالم") to
            ("Editors Guild" to EmeraldPulse)
    )

    fun buildShelf(shelfIdx: Int): CuratedShelfSpec {
        val tmpl = shelfTemplates[shelfIdx % shelfTemplates.size]
        val (baseId, titleEn, titleAr) = tmpl.first
        val (curator, color) = tmpl.second
        val matched = when (baseId) {
            "strategy_legends" -> games.filter {
                it.genre.contains("Strategy", true) || it.genre.contains("MOBA", true) || it.genre.contains("Card", true)
            }
            "esports_arena" -> games.filter {
                it.genre.contains("Shooter", true) || it.genre.contains("Battle", true) || it.genre.contains("Tactical", true)
            }
            "open_worlds" -> games.filter {
                it.genre.contains("RPG", true) || it.genre.contains("Open", true) || it.genre.contains("Adventure", true)
            }
            "mobile_giants" -> games.filter { GamePlatform.ANDROID in it.platforms }
            "crossplay_hits" -> games.filter { GamePlatform.PC in it.platforms || GamePlatform.CONSOLE in it.platforms }
            "upcoming_hype" -> games.filter { it.releaseStatus == ReleaseStatus.IN_DEVELOPMENT || it.releaseYear >= 2025 }
            "high_rated" -> games.sortedByDescending { it.rating }
            else -> games.reversed()
        }.ifEmpty { games }

        val shift = (shelfIdx * 2) % matched.size
        val rotated = (matched.drop(shift) + matched.take(shift)).take(8)
        return CuratedShelfSpec(
            id = "shelf_${shelfIdx}_$baseId",
            titleEn = titleEn,
            titleAr = titleAr,
            curatorName = curator,
            curatorBadgeColor = color,
            games = rotated
        )
    }

    val rng = Random(seed)
    val gapSchedule = mutableListOf<Int>()
    val gapPool = listOf(3, 5, 4, 7, 6, 9, 5, 8, 4, 6)
    val shuffledOrder = gapPool.shuffled(rng)

    // Deduplicate input list first while preserving distinct games
    val uniqueGames = games.distinctBy { it.id }
    val cardStream = mutableListOf<GameDossier>()
    val totalPasses = if (uniqueGames.size >= 24) 1 else batchCount.coerceIn(1, 2)

    fun appendWithoutConsecutiveDuplicates(candidates: List<GameDossier>) {
        val pending = candidates.toMutableList()
        while (pending.isNotEmpty()) {
            val lastId = cardStream.lastOrNull()?.id
            val pickIdx = pending.indexOfFirst { it.id != lastId }
            if (pickIdx >= 0) {
                cardStream.add(pending.removeAt(pickIdx))
            } else {
                // Only happens if uniqueGames.size == 1
                break
            }
        }
    }

    if (uniqueGames.size == 1) {
        cardStream.add(uniqueGames.first())
    } else {
        // First pass: show curated games smoothly interleaved with newly discovered online games
        val onlineGames = uniqueGames.filter { it.id.startsWith("online_") }
        val baseGames = uniqueGames.filterNot { it.id.startsWith("online_") }
        val orderedFirstPass = mutableListOf<GameDossier>()
        val shuffledBase = baseGames.shuffled(Random(seed))
        // Keep base catalog fresh at the top, then seamlessly flow into all newly discovered online games
        orderedFirstPass.addAll(shuffledBase)
        orderedFirstPass.addAll(onlineGames)
        appendWithoutConsecutiveDuplicates(orderedFirstPass)

        for (pass in 1 until totalPasses) {
            val nextBatch = uniqueGames.shuffled(Random(seed + pass * 47))
            appendWithoutConsecutiveDuplicates(nextBatch)
        }
    }

    var idxSchedule = 0
    var sumGaps = 0
    while (sumGaps < cardStream.size + 25) {
        val g = shuffledOrder[idxSchedule % shuffledOrder.size]
        gapSchedule.add(g)
        sumGaps += g
        idxSchedule++
    }

    val result = mutableListOf<DiscoverFeedItem>()
    var nextGapIdx = 0
    var cardsSinceShelf = 0
    var shelfCounter = 0

    cardStream.forEachIndexed { index, game ->
        result.add(
            DiscoverFeedItem.GameCard(
                stableKey = "taptap_card_${index}_${game.id}",
                game = game,
                isSpotlight = index == 0 || (index % 7 == 0)
            )
        )
        cardsSinceShelf++

        val targetGap = gapSchedule[nextGapIdx]
        if (cardsSinceShelf >= targetGap && index < cardStream.lastIndex) {
            val shelf = buildShelf(shelfCounter)
            result.add(
                DiscoverFeedItem.CategoryShelf(
                    stableKey = "taptap_shelf_${shelfCounter}_${shelf.id}",
                    shelf = shelf
                )
            )
            shelfCounter++
            cardsSinceShelf = 0
            nextGapIdx = (nextGapIdx + 1) % gapSchedule.size
        }
    }

    return result
}

@Composable
internal fun IconTitleStripCard(
    game: GameDossier,
    @Suppress("UNUSED_PARAMETER") isArabic: Boolean,
    isInstalled: Boolean,
    onClick: () -> Unit
) {
    val palette = ZavioTheme.colors
    val title = game.title.ifBlank { game.titleAr }
    Column(
        modifier = Modifier
            .width(86.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("strip_game_${game.id}"),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(modifier = Modifier.size(86.dp)) {
            GameIconImage(
                game = game,
                size = 86.dp,
                shape = RoundedCornerShape(20.dp)
            )
            if (isInstalled) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(EmeraldPulse)
                        .border(2.dp, palette.background, CircleShape)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                lineHeight = 16.sp
            ),
            color = palette.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun CuratedIconShelfRow(
    shelf: CuratedShelfSpec,
    isArabic: Boolean,
    installedIds: Set<String>,
    onOpenGameDetail: (String) -> Unit
) {
    val palette = ZavioTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isArabic) shelf.titleAr else shelf.titleEn,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.textSecondary
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(shelf.curatorBadgeColor.copy(alpha = 0.24f))
                        .border(0.75.dp, shelf.curatorBadgeColor.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = shelf.curatorName.take(1).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = shelf.curatorBadgeColor
                    )
                }
                Text(
                    text = shelf.curatorName,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(shelf.games, key = { "${shelf.id}_${it.id}" }) { game ->
                IconTitleStripCard(
                    game = game,
                    isArabic = isArabic,
                    isInstalled = game.id in installedIds,
                    onClick = { onOpenGameDetail(game.id) }
                )
            }
        }
    }
}

@Composable
internal fun AppleGamesSearchScreen(
    games: List<GameDossier>,
    installedGameIds: Set<String>,
    isDeveloper: Boolean,
    searchQuery: String,
    searchResults: List<GameDossier>,
    onQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    onSelectTile: (SearchCategoryTile) -> Unit,
    onOpenGameDetail: (String) -> Unit,
    onOpenAiSearch: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val categoryTiles = remember {
        listOf(
            SearchCategoryTile("top_charts", "Top Charts", "أعلى التقييمات", listOf(Color(0xFF3B4CCA), Color(0xFF232C82)), "elden_ring", targetSection = TapTapTopSection.CHARTS),
            SearchCategoryTile("new_games", "New & Popular", "إصدارات حديثة", listOf(Color(0xFFFF6D3B), Color(0xFFE83151)), "brawl_stars", targetSection = TapTapTopSection.GAMELIST),
            SearchCategoryTile("action_shooter", "Action & Shooter", "أكشن وتصويب", listOf(Color(0xFFD64527), Color(0xFF8C2412)), "pubg_mobile", searchCategory = SearchQuickCategory.ACTION),
            SearchCategoryTile("strategy_moba", "Strategy & MOBA", "استراتيجية وموبا", listOf(Color(0xFF1F2B38), Color(0xFF121820)), "clash_of_clans", searchCategory = SearchQuickCategory.STRATEGY),
            SearchCategoryTile("editors_choice", "Editors' Choice", "اختيار المحررين", listOf(Color(0xFFD92128), Color(0xFF8B1317)), "genshin_impact", searchCategory = SearchQuickCategory.EDITORS_CHOICE),
            SearchCategoryTile("in_dev", "In Development", "قيد التطوير", listOf(Color(0xFF6B7785), Color(0xFF434C57)), "gta_vi", targetSection = TapTapTopSection.IN_DEV),
            SearchCategoryTile("android", "Android Games", "ألعاب أندرويد", listOf(Color(0xFF009BE0), Color(0xFF006CA3)), "brawl_stars", searchCategory = SearchQuickCategory.ANDROID),
            SearchCategoryTile("pc_console", "PC & Console", "كمبيوتر وكونسول", listOf(Color(0xFFC23082), Color(0xFF7D1B54)), "valorant_mobile", searchCategory = SearchQuickCategory.PC_CONSOLE),
            SearchCategoryTile("on_device", "On My Device", "على جهازي", listOf(Color(0xFF0D7C5F), Color(0xFF074938)), "clash_of_clans", targetSection = TapTapTopSection.ON_DEVICE),
            SearchCategoryTile("store", "Alord Store", "متجر الشحن", listOf(Color(0xFFCC8B14), Color(0xFF825505)), "pubg_mobile", openStore = true)
        )
    }

    val density = LocalDensity.current
    var stickyHeaderHeightPx by remember { mutableIntStateOf(0) }
    val topContentPadding = if (stickyHeaderHeightPx > 0) {
        with(density) { stickyHeaderHeightPx.toDp() }
    } else {
        92.dp
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = topContentPadding + 12.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                placeholder = { Text(strings.searchPlaceholder, color = palette.textSecondary) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = ElectricCyan
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.textSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = palette.glassBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedContainerColor = palette.surfaceElevated,
                    unfocusedContainerColor = palette.surfaceElevated
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input")
            )
        }

        if (searchQuery.isBlank()) {
            item {
                Text(
                    text = strings.searchCategoriesTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textSecondary
                )
            }

            val rows = categoryTiles.chunked(2)
            items(rows.size) { rowIdx ->
                val pair = rows[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { tile ->
                        val previewGame = games.firstOrNull { it.id == tile.previewGameId }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(104.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Brush.linearGradient(tile.colors))
                                .clickable { onSelectTile(tile) }
                                .padding(12.dp)
                                .testTag("search_tile_${tile.id}")
                        ) {
                            if (previewGame != null) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .rotate(-8f)
                                ) {
                                    GameIconImage(
                                        game = previewGame,
                                        size = 46.dp,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (strings.isArabic) tile.titleAr else tile.titleEn,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth(0.78f)
                            )
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        } else {
            if (searchResults.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ZavioMoodMascot(mood = ZavioMood.WILDCARD, size = 54.dp)
                            Text(
                                text = strings.emptyFilterTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            GlassPrimaryButton(
                                text = "${strings.tabAiDiscovery}: $searchQuery",
                                icon = Icons.Rounded.AutoAwesome,
                                accentGradient = listOf(CyberViolet, ElectricCyan),
                                onClick = { onOpenAiSearch(searchQuery) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("search_zero_ai_discover_btn")
                            )
                        }
                    }
                }
            } else {
                items(searchResults, key = { "search_res_${it.id}" }) { game ->
                    GameCatalogCard(
                        game = game,
                        isArabic = strings.isArabic,
                        isInstalled = game.id in installedGameIds,
                        installedBadgeText = strings.installedBadge,
                        onClick = { onOpenGameDetail(game.id) }
                    )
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (strings.isArabic) "بحث" else "Search",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.textPrimary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.surfaceElevated,
                        border = BorderStroke(0.75.dp, palette.glassBorder),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(onClick = onOpenSettings) {
                            Icon(
                                imageVector = if (isDeveloper) Icons.Rounded.Verified else Icons.Rounded.Person,
                                contentDescription = strings.settingsTitle,
                                tint = if (isDeveloper) SunsetAmber else palette.textPrimary
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = palette.surfaceElevated,
                        border = BorderStroke(0.75.dp, palette.glassBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_search_button")
                    ) {
                        IconButton(onClick = onCloseSearch) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.backLabel,
                                tint = palette.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun TapTapFeedGameCard(
    game: GameDossier,
    @Suppress("UNUSED_PARAMETER") isArabic: Boolean,
    isGameOfTheDay: Boolean,
    badgeLabel: String,
    ctaLabel: String,
    isInstalled: Boolean,
    installedLabel: String,
    onCtaClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ZavioTheme.colors
    val displayTitle = game.title.ifBlank { game.titleAr }
    val shortGenre = compactGenreLabel(game.genre)
    val primaryPlatformIcon = when {
        GamePlatform.ANDROID in game.platforms -> R.drawable.ic_zavio_platform_android
        GamePlatform.IOS in game.platforms -> R.drawable.ic_zavio_platform_ios
        GamePlatform.PC in game.platforms -> R.drawable.ic_zavio_platform_pc
        else -> R.drawable.ic_zavio_platform_console
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("game_card_${game.id}")
    ) {
        // 1. Compact Header Row above the full-bleed banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GameIconImage(
                game = game,
                size = 46.dp,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = displayTitle,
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
                        tint = SunsetAmber,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f", game.rating),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary,
                        softWrap = false
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary
                    )
                    CompactGenreBadge(genre = game.genre, fallbackText = shortGenre)
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary
                    )
                    Icon(
                        painter = painterResource(id = primaryPlatformIcon),
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                shape = CircleShape,
                color = if (isInstalled) EmeraldPulse.copy(alpha = 0.14f) else Color.Transparent,
                border = BorderStroke(1.35.dp, EmeraldPulse),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onCtaClick)
                    .testTag("game_card_cta_${game.id}")
            ) {
                Text(
                    text = ctaLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = EmeraldPulse,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // 2. Full-Width Edge-to-Edge Frameless Game Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(palette.surfaceElevated)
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
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.35f)
                            )
                        )
                    )
            )
            if (isGameOfTheDay || game.releaseStatus == ReleaseStatus.IN_DEVELOPMENT) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.68f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            if (isInstalled) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EmeraldPulse.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = installedLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GameCatalogCard(
    game: GameDossier,
    @Suppress("UNUSED_PARAMETER") isArabic: Boolean,
    isInstalled: Boolean,
    installedBadgeText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ZavioTheme.colors
    val englishTitle = game.title.ifBlank { game.titleAr }
    val shortGenre = compactGenreLabel(game.genre)
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("game_card_${game.id}"),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GameIconImage(
                game = game,
                size = 54.dp,
                shape = RoundedCornerShape(14.dp)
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
                        text = englishTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (game.aiGenerated) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "AI",
                            tint = CyberViolet,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CompactGenreBadge(genre = game.genre, fallbackText = shortGenre)
                    Text(
                        text = "• ${game.developer} • ${game.releaseYear}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_zavio_star),
                        contentDescription = null,
                        tint = SunsetAmber,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f", game.rating),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textPrimary
                    )
                    if (isInstalled) {
                        Text(
                            text = "• $installedBadgeText",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldPulse
                        )
                    }
                }
            }
        }
    }
}

internal fun compactGenreIcon(rawGenre: String): ImageVector {
    val g = rawGenre.trim().lowercase()
    return when {
        "action rpg" in g || ("action" in g && "rpg" in g) || "mmorpg" in g || "rpg" in g -> Icons.Rounded.Bolt
        "battle royale" in g || "battle" in g -> Icons.Rounded.MyLocation
        "open world" in g -> Icons.Rounded.Public
        "metroidvania" in g -> Icons.Rounded.Explore
        "tactical" in g || "shooter" in g || "fps" in g -> Icons.Rounded.GpsFixed
        "moba" in g || "arena" in g -> Icons.Rounded.Groups
        "strategy" in g -> Icons.Rounded.Shield
        "sandbox" in g -> Icons.Rounded.GridView
        "racing" in g -> Icons.Rounded.DirectionsCar
        "sport" in g || "football" in g || "soccer" in g -> Icons.Rounded.SportsSoccer
        "survival" in g || "horror" in g -> Icons.Rounded.LocalFireDepartment
        "fighting" in g -> Icons.Rounded.FlashOn
        "simulation" in g -> Icons.Rounded.Tune
        "adventure" in g -> Icons.Rounded.Terrain
        "puzzle" in g -> Icons.Rounded.Extension
        else -> Icons.Rounded.SportsEsports
    }
}

@Composable
internal fun CompactGenreBadge(
    genre: String,
    fallbackText: String = compactGenreLabel(genre),
    tint: Color = ElectricCyan
) {
    val palette = ZavioTheme.colors
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = tint.copy(alpha = if (palette.isDark) 0.13f else 0.10f),
        border = BorderStroke(0.6.dp, tint.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = compactGenreIcon(genre),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = fallbackText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = palette.textPrimary,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

