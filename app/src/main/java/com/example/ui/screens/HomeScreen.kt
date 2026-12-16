package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.GlobalGamesCatalog
import com.example.data.model.DeveloperConfig
import com.example.data.model.GameDossier
import com.example.data.model.GamePlatform
import com.example.data.model.ReleaseStatus
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.components.FrostedStickyHeader
import com.example.ui.components.GameIconImage
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.components.ZavioTypingDotsWave
import com.example.ui.components.cascadeReveal
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GamePulseTheme
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.util.DeviceAnalyzer
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.random.Random

@Composable
fun HomeScreen(
    games: List<GameDossier>,
    @Suppress("UNUSED_PARAMETER") developerConfig: DeveloperConfig?,
    isDeveloper: Boolean,
    isOnline: Boolean = true,
    isLoadingMoreOnlineGames: Boolean = false,
    onLoadMoreOnlineGames: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onOpenGameDetail: (String) -> Unit,
    onOpenAiSearch: (String) -> Unit,
    onOpenStoreSupport: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors

    var selectedSection by remember { mutableStateOf(TapTapTopSection.DISCOVER) }
    var activeSearchFilter by remember { mutableStateOf<SearchQuickCategory?>(null) }
    var isSearchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var infiniteBatchCount by remember { mutableIntStateOf(1) }
    val sessionSeed = remember { Random.nextInt() }

    val listState = rememberLazyListState()

    BackHandler(enabled = isSearchExpanded) {
        isSearchExpanded = false
        searchQuery = ""
    }

    val installedGameIds = remember(games) {
        games.filter {
            it.androidPackage.isNotBlank() && DeviceAnalyzer.isPackageInstalled(context, it.androidPackage)
        }.map { it.id }.toSet()
    }

    fun applyQuickCategoryFilter(
        base: List<GameDossier>,
        category: SearchQuickCategory?
    ): List<GameDossier> = when (category) {
        null -> base
        SearchQuickCategory.EDITORS_CHOICE -> base.filter { it.rating >= 4.7 }
        SearchQuickCategory.STRATEGY -> base.filter {
            it.genre.contains("Strategy", ignoreCase = true) ||
                it.genre.contains("MOBA", ignoreCase = true) ||
                it.genre.contains("Tactical", ignoreCase = true) ||
                it.genreAr.contains("استراتيجية") ||
                it.genreAr.contains("موبا") ||
                it.genreAr.contains("تكتيك")
        }
        SearchQuickCategory.ACTION -> base.filter {
            it.genre.contains("Action", ignoreCase = true) ||
                it.genre.contains("Shooter", ignoreCase = true) ||
                it.genre.contains("Battle", ignoreCase = true) ||
                it.genre.contains("Open World", ignoreCase = true) ||
                it.genre.contains("Metroidvania", ignoreCase = true) ||
                it.genreAr.contains("أكشن") ||
                it.genreAr.contains("تصويب") ||
                it.genreAr.contains("باتل")
        }
        SearchQuickCategory.ANDROID -> base.filter { GamePlatform.ANDROID in it.platforms }
        SearchQuickCategory.PC_CONSOLE -> base.filter {
            GamePlatform.PC in it.platforms || GamePlatform.CONSOLE in it.platforms
        }
    }

    val sectionGames = remember(games, selectedSection, activeSearchFilter, installedGameIds) {
        val base = when (selectedSection) {
            TapTapTopSection.DISCOVER -> games
            TapTapTopSection.CHARTS -> games.sortedByDescending { it.rating }
            TapTapTopSection.ON_DEVICE -> games.filter { it.id in installedGameIds }
            TapTapTopSection.IN_DEV -> games.filter { it.releaseStatus == ReleaseStatus.IN_DEVELOPMENT }
            TapTapTopSection.GAMELIST -> games.filter {
                it.releaseStatus == ReleaseStatus.NEW_RELEASE || it.rating >= 4.7
            }
        }
        applyQuickCategoryFilter(base, activeSearchFilter)
    }

    val interleavedDiscoverFeed = remember(
        games,
        selectedSection,
        activeSearchFilter,
        infiniteBatchCount,
        sessionSeed
    ) {
        if (selectedSection != TapTapTopSection.DISCOVER || activeSearchFilter != null || games.isEmpty()) {
            emptyList()
        } else {
            buildInterleavedDiscoverFeed(
                games = games,
                batchCount = infiniteBatchCount,
                seed = sessionSeed
            )
        }
    }

    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val total = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 3 && lastVisible >= total - 4
        }
    }

    // Automatically prefetch first batch of live internet games when online
    LaunchedEffect(isOnline) {
        if (isOnline && games.none { it.id.startsWith("online_") }) {
            onLoadMoreOnlineGames()
        }
    }

    LaunchedEffect(shouldLoadMore, selectedSection, activeSearchFilter, isOnline, isLoadingMoreOnlineGames) {
        if (shouldLoadMore &&
            selectedSection == TapTapTopSection.DISCOVER &&
            activeSearchFilter == null &&
            isOnline &&
            !isLoadingMoreOnlineGames
        ) {
            onLoadMoreOnlineGames()
            delay(300)
            infiniteBatchCount += 1
        }
    }

    val searchMatchedGames = remember(games, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) emptyList()
        else games.filter { g ->
            g.title.contains(q, ignoreCase = true) ||
                g.titleAr.contains(q, ignoreCase = true) ||
                g.developer.contains(q, ignoreCase = true) ||
                g.genre.contains(q, ignoreCase = true) ||
                g.genreAr.contains(q, ignoreCase = true)
        }
    }

    AnimatedContent(
        targetState = isSearchExpanded,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "home_search_mode"
    ) { searchMode ->
        if (searchMode) {
            AppleGamesSearchScreen(
                games = games,
                installedGameIds = installedGameIds,
                isDeveloper = isDeveloper,
                searchQuery = searchQuery,
                searchResults = searchMatchedGames,
                onQueryChange = { searchQuery = it },
                onCloseSearch = {
                    isSearchExpanded = false
                    searchQuery = ""
                },
                onSelectTile = { tile ->
                    isSearchExpanded = false
                    searchQuery = ""
                    if (tile.openStore) {
                        onOpenStoreSupport()
                    } else {
                        selectedSection = tile.targetSection
                        activeSearchFilter = tile.searchCategory
                    }
                },
                onOpenGameDetail = onOpenGameDetail,
                onOpenAiSearch = { queryToResearch ->
                    isSearchExpanded = false
                    searchQuery = ""
                    onOpenAiSearch(queryToResearch)
                },
                onOpenSettings = onOpenSettings
            )
        } else {
            val density = LocalDensity.current
            var stickyHeaderHeightPx by remember { mutableIntStateOf(0) }
            val topFeedPadding = if (stickyHeaderHeightPx > 0) {
                with(density) { stickyHeaderHeightPx.toDp() } + 8.dp
            } else {
                88.dp
            }

            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = topFeedPadding, bottom = 114.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item(key = "home_top_section_tabs") {
                        val sectionTabs = listOf(
                            TapTapTopSection.DISCOVER to strings.discoverTab,
                            TapTapTopSection.CHARTS to strings.tabCharts,
                            TapTapTopSection.ON_DEVICE to strings.filterOnDevice,
                            TapTapTopSection.IN_DEV to strings.calendarTab,
                            TapTapTopSection.GAMELIST to strings.gamelistTab
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(22.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp, bottom = 4.dp)
                                .cascadeReveal(index = 0)
                        ) {
                            items(sectionTabs, key = { it.first.name }) { (section, label) ->
                                val isSelected = selectedSection == section
                                Column(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            selectedSection = section
                                            activeSearchFilter = null
                                        }
                                        .padding(vertical = 2.dp)
                                        .testTag("home_section_${section.name.lowercase()}"),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        if (section == TapTapTopSection.ON_DEVICE) {
                                            Icon(
                                                imageVector = Icons.Rounded.PhoneAndroid,
                                                contentDescription = null,
                                                tint = if (isSelected) EmeraldPulse else palette.textSecondary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isSelected) palette.textPrimary else palette.textSecondary
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(if (isSelected) 34.dp else 0.dp)
                                            .height(3.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) EmeraldPulse else Color.Transparent)
                                    )
                                }
                            }
                        }
                    }

                val currentFilter = activeSearchFilter
                if (currentFilter != null) {
                    item(key = "active_search_category_banner") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = EmeraldPulse.copy(alpha = 0.16f),
                                border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { activeSearchFilter = null }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (strings.isArabic) currentFilter.labelAr else currentFilter.labelEn,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = strings.resetFilterBtn,
                                        tint = EmeraldPulse,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (selectedSection == TapTapTopSection.DISCOVER && activeSearchFilter == null && interleavedDiscoverFeed.isNotEmpty()) {
                    itemsIndexed(interleavedDiscoverFeed, key = { _, entry -> entry.stableKey }) { idx, feedEntry ->
                        Box(modifier = Modifier.cascadeReveal(index = idx + 1, replayKey = selectedSection)) {
                            when (feedEntry) {
                                is DiscoverFeedItem.GameCard -> {
                                    val g = feedEntry.game
                                    val isInstalled = g.id in installedGameIds
                                    TapTapFeedGameCard(
                                        game = g,
                                        isArabic = strings.isArabic,
                                        isGameOfTheDay = feedEntry.isSpotlight,
                                        badgeLabel = if (g.releaseStatus == ReleaseStatus.IN_DEVELOPMENT) {
                                            strings.filterInDevelopment
                                        } else {
                                            strings.gameOfDayBadge
                                        },
                                        ctaLabel = when {
                                            isInstalled -> strings.openBtn
                                            g.androidPackage.isNotBlank() || g.playStoreUrl.isNotBlank() -> strings.downloadBtn
                                            else -> strings.viewBtn
                                        },
                                        isInstalled = isInstalled,
                                        installedLabel = strings.installedBadge,
                                        onCtaClick = {
                                            if (isInstalled) {
                                                if (!DeviceAnalyzer.launchInstalledApp(context, g.androidPackage)) {
                                                    onOpenGameDetail(g.id)
                                                }
                                            } else {
                                                onOpenGameDetail(g.id)
                                            }
                                        },
                                        onClick = { onOpenGameDetail(g.id) }
                                    )
                                }

                                is DiscoverFeedItem.CategoryShelf -> {
                                    CuratedIconShelfRow(
                                        shelf = feedEntry.shelf,
                                        isArabic = strings.isArabic,
                                        installedIds = installedGameIds,
                                        onOpenGameDetail = onOpenGameDetail
                                    )
                                }
                            }
                        }
                    }

                    item(key = "infinite_loader_footer") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ZavioTypingDotsWave(dotColor = ElectricCyan)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = strings.infiniteLoadingMore,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                } else if (sectionGames.isEmpty()) {
                    item(key = "empty_filter_state") {
                        GlassCard(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth()
                                .cascadeReveal(index = 1, replayKey = selectedSection to activeSearchFilter)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ZavioMoodMascot(
                                    mood = if (selectedSection == TapTapTopSection.ON_DEVICE) ZavioMood.ANCHOR else ZavioMood.STARGAZER,
                                    size = 62.dp
                                )
                                Text(
                                    text = if (selectedSection == TapTapTopSection.ON_DEVICE) {
                                        if (strings.isArabic) "لا توجد ألعاب مثبتة مطابقة على هذا الجهاز" else "No Installed Catalog Games Detected"
                                    } else {
                                        strings.emptyFilterTitle
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (selectedSection == TapTapTopSection.ON_DEVICE) {
                                        if (strings.isArabic) {
                                            "الألعاب المثبتة على هاتفك من القائمة تظهر هنا تلقائياً عند توفرها."
                                        } else {
                                            "Installed games on your device from our registry appear automatically right here."
                                        }
                                    } else {
                                        strings.emptyFilterSubtitle
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    GlassPrimaryButton(
                                        text = strings.resetFilterBtn,
                                        accentGradient = listOf(EmeraldPulse, EmeraldPulse),
                                        onClick = {
                                            selectedSection = TapTapTopSection.DISCOVER
                                            activeSearchFilter = null
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    GlassPill(
                                        text = strings.tabAiDiscovery,
                                        icon = Icons.Rounded.AutoAwesome,
                                        accentColor = CyberViolet,
                                        selected = true,
                                        onClick = { onOpenAiSearch("") }
                                    )
                                }
                            }
                        }
                    }
                } else if (selectedSection == TapTapTopSection.CHARTS) {
                    itemsIndexed(sectionGames, key = { _, g -> "home_chart_${g.id}" }) { index, game ->
                        val isInstalled = game.id in installedGameIds
                        val rankColor = when (index) {
                            0 -> SunsetAmber
                            1 -> ElectricCyan
                            2 -> CyberViolet
                            else -> palette.textSecondary
                        }
                        val title = game.title.ifBlank { game.titleAr }
                        val subMetric = if (strings.isArabic) game.activePlayersAr else game.activePlayersText
                        val ctaText = when {
                            isInstalled -> strings.openBtn
                            game.androidPackage.isNotBlank() || game.playStoreUrl.isNotBlank() -> strings.downloadBtn
                            else -> strings.viewBtn
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .cascadeReveal(index = index + 1, replayKey = selectedSection to activeSearchFilter)
                                .clickable { onOpenGameDetail(game.id) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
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
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                    CompactGenreBadge(genre = game.genre)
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
                    }
                } else {
                    itemsIndexed(sectionGames, key = { _, g -> "feed_${selectedSection.name}_${g.id}" }) { index, game ->
                        val isInstalled = game.id in installedGameIds
                        Box(modifier = Modifier.cascadeReveal(index = index + 1, replayKey = selectedSection to activeSearchFilter)) {
                            TapTapFeedGameCard(
                                game = game,
                                isArabic = strings.isArabic,
                                isGameOfTheDay = index == 0,
                                badgeLabel = when {
                                    game.releaseStatus == ReleaseStatus.IN_DEVELOPMENT -> strings.filterInDevelopment
                                    isInstalled -> strings.installedBadge
                                    else -> strings.gameOfDayBadge
                                },
                                ctaLabel = when {
                                    isInstalled -> strings.openBtn
                                    game.androidPackage.isNotBlank() || game.playStoreUrl.isNotBlank() -> strings.downloadBtn
                                    else -> strings.viewBtn
                                },
                                isInstalled = isInstalled,
                                installedLabel = strings.installedBadge,
                                onCtaClick = {
                                    if (isInstalled) {
                                        if (!DeviceAnalyzer.launchInstalledApp(context, game.androidPackage)) {
                                            onOpenGameDetail(game.id)
                                        }
                                    } else {
                                        onOpenGameDetail(game.id)
                                    }
                                },
                                onClick = { onOpenGameDetail(game.id) }
                            )
                        }
                    }
                }
            }

                // Sticky Frosted Glass Header extending seamlessly behind system status bar icons
                FrostedStickyHeader(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .onSizeChanged { stickyHeaderHeightPx = it.height }
                ) {
                    val homeMood = when (selectedSection) {
                        TapTapTopSection.DISCOVER -> ZavioMood.WANDERER
                        TapTapTopSection.CHARTS -> ZavioMood.SUNBEAM
                        TapTapTopSection.ON_DEVICE -> ZavioMood.ANCHOR
                        TapTapTopSection.IN_DEV -> ZavioMood.STORYWEAVER
                        TapTapTopSection.GAMELIST -> ZavioMood.WILDCARD
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ZavioMoodMascot(mood = homeMood, size = 36.dp)
                            Text(
                                text = strings.homeTitle,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isDeveloper) {
                                Surface(
                                    shape = CircleShape,
                                    color = SunsetAmber.copy(alpha = 0.16f),
                                    border = BorderStroke(0.75.dp, SunsetAmber.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = "DEV",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SunsetAmber,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = palette.glassFill,
                                border = BorderStroke(0.75.dp, palette.glassBorder),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("home_top_search_button")
                            ) {
                                IconButton(onClick = { isSearchExpanded = true }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = strings.searchPlaceholder,
                                        tint = palette.textPrimary
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = if (isDeveloper) SunsetAmber.copy(alpha = 0.16f) else palette.glassFill,
                                border = BorderStroke(
                                    0.75.dp,
                                    if (isDeveloper) SunsetAmber.copy(alpha = 0.45f) else palette.glassBorder
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("open_settings_button")
                            ) {
                                IconButton(onClick = onOpenSettings) {
                                    Icon(
                                        imageVector = if (isDeveloper) Icons.Rounded.Verified else Icons.Rounded.Person,
                                        contentDescription = strings.settingsTitle,
                                        tint = if (isDeveloper) SunsetAmber else palette.textPrimary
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

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun HomeScreenPreview() {
    GamePulseTheme(isArabic = true, isDarkTheme = true) {
        CompositionLocalProvider(
            LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
            LocalAppLanguage provides AppLanguage.ARABIC
        ) {
            HomeScreen(
                games = GlobalGamesCatalog.games.take(6),
                developerConfig = null,
                isDeveloper = false,
                onOpenSettings = {},
                onOpenGameDetail = {},
                onOpenAiSearch = {},
                onOpenStoreSupport = {}
            )
        }
    }
}
