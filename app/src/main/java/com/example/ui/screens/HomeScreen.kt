package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import com.example.data.model.DeveloperDefaults
import com.example.data.model.GameDossier
import com.example.data.model.GameNewsItem
import com.example.data.model.GamePlatform
import com.example.data.model.ReleaseStatus
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.components.GameBannerImage
import com.example.ui.components.GameIconImage
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.components.ZavioTypingDotsWave
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GamePulseTheme
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.util.DeviceAnalyzer
import kotlinx.coroutines.delay
import java.util.Locale

private enum class TapTapTopSection {
    DISCOVER, CHARTS, IN_DEV, GAMELIST
}

private enum class HomeCategoryChip {
    FOR_YOU, ON_DEVICE, EDITORS_CHOICE, STRATEGY, ACTION, ANDROID, PC_CONSOLE
}

private data class CuratedShelfSpec(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val curatorName: String,
    val curatorBadgeColor: Color,
    val games: List<GameDossier>
)

private data class SearchCategoryTile(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val colors: List<Color>,
    val previewGameId: String,
    val targetSection: TapTapTopSection = TapTapTopSection.DISCOVER,
    val targetChip: HomeCategoryChip = HomeCategoryChip.FOR_YOU,
    val openStore: Boolean = false
)

@Composable
fun HomeScreen(
    games: List<GameDossier>,
    developerConfig: DeveloperConfig?,
    isDeveloper: Boolean,
    onOpenSettings: () -> Unit,
    onOpenGameDetail: (String) -> Unit,
    onOpenAiSearch: () -> Unit,
    onOpenStoreSupport: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors

    var selectedSection by remember { mutableStateOf(TapTapTopSection.DISCOVER) }
    var selectedChip by remember { mutableStateOf(HomeCategoryChip.FOR_YOU) }
    var isSearchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var infiniteBatchCount by remember { mutableIntStateOf(2) }
    var isGeneratingMore by remember { mutableStateOf(false) }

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
    val installedGames = remember(games, installedGameIds) {
        games.filter { it.id in installedGameIds }
    }

    fun applyChipFilter(
        base: List<GameDossier>,
        chip: HomeCategoryChip
    ): List<GameDossier> = when (chip) {
        HomeCategoryChip.FOR_YOU -> base
        HomeCategoryChip.ON_DEVICE -> base.filter { it.id in installedGameIds }
        HomeCategoryChip.EDITORS_CHOICE -> base.filter { it.rating >= 4.7 }
        HomeCategoryChip.STRATEGY -> base.filter {
            it.genre.contains("Strategy", ignoreCase = true) ||
                it.genre.contains("MOBA", ignoreCase = true) ||
                it.genre.contains("Tactical", ignoreCase = true) ||
                it.genreAr.contains("استراتيجية") ||
                it.genreAr.contains("موبا") ||
                it.genreAr.contains("تكتيك")
        }
        HomeCategoryChip.ACTION -> base.filter {
            it.genre.contains("Action", ignoreCase = true) ||
                it.genre.contains("Shooter", ignoreCase = true) ||
                it.genre.contains("Battle", ignoreCase = true) ||
                it.genre.contains("Open World", ignoreCase = true) ||
                it.genre.contains("Metroidvania", ignoreCase = true) ||
                it.genreAr.contains("أكشن") ||
                it.genreAr.contains("تصويب") ||
                it.genreAr.contains("باتل")
        }
        HomeCategoryChip.ANDROID -> base.filter { GamePlatform.ANDROID in it.platforms }
        HomeCategoryChip.PC_CONSOLE -> base.filter {
            GamePlatform.PC in it.platforms || GamePlatform.CONSOLE in it.platforms
        }
    }

    val filteredGames = remember(games, selectedSection, selectedChip, installedGameIds) {
        val sectionList = when (selectedSection) {
            TapTapTopSection.DISCOVER -> games
            TapTapTopSection.CHARTS -> games.sortedByDescending { it.rating }
            TapTapTopSection.IN_DEV -> games.filter { it.releaseStatus == ReleaseStatus.IN_DEVELOPMENT }
            TapTapTopSection.GAMELIST -> games.filter {
                it.releaseStatus == ReleaseStatus.NEW_RELEASE || it.rating >= 4.7
            }
        }
        applyChipFilter(sectionList, selectedChip)
    }

    // Dynamic infinite category shelves (each batch adds 3 fresh curated icon+title shelves)
    val dynamicShelves = remember(games, infiniteBatchCount, selectedSection, selectedChip) {
        if (games.isEmpty() || selectedSection != TapTapTopSection.DISCOVER || selectedChip != HomeCategoryChip.FOR_YOU) {
            emptyList()
        } else {
            buildInfiniteCategoryShelves(games = games, batchCount = infiniteBatchCount)
        }
    }

    // Infinite scroll trigger when scrolling near the end of DISCOVER feed
    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val total = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 4 && lastVisible >= total - 2
        }
    }

    LaunchedEffect(shouldLoadMore, selectedSection, selectedChip) {
        if (shouldLoadMore &&
            selectedSection == TapTapTopSection.DISCOVER &&
            selectedChip == HomeCategoryChip.FOR_YOU &&
            !isGeneratingMore
        ) {
            isGeneratingMore = true
            delay(280)
            infiniteBatchCount += 1
            isGeneratingMore = false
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
                        selectedChip = tile.targetChip
                    }
                },
                onOpenGameDetail = onOpenGameDetail,
                onOpenAiSearch = {
                    isSearchExpanded = false
                    onOpenAiSearch()
                },
                onOpenSettings = onOpenSettings
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Clean Top Bar (NO installed apps dock above logo, NO language toggle here)
                item(key = "home_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val homeMood = when (selectedSection) {
                            TapTapTopSection.DISCOVER -> ZavioMood.WANDERER
                            TapTapTopSection.CHARTS -> ZavioMood.SUNBEAM
                            TapTapTopSection.IN_DEV -> ZavioMood.STORYWEAVER
                            TapTapTopSection.GAMELIST -> ZavioMood.WILDCARD
                        }
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ZavioMoodMascot(mood = homeMood, size = 38.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.homeTitle,
                                    style = MaterialTheme.typography.displayLarge,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = strings.tagline,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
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

                // 2. TapTap-Style Top Underline Section Tabs (Discover, Categories/Charts, In Dev, Gamelist)
                item(key = "home_section_tabs") {
                    val sectionTabs = listOf(
                        TapTapTopSection.DISCOVER to strings.discoverTab,
                        TapTapTopSection.CHARTS to strings.tabCharts,
                        TapTapTopSection.IN_DEV to strings.calendarTab,
                        TapTapTopSection.GAMELIST to strings.gamelistTab
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(22.dp)
                    ) {
                        items(sectionTabs, key = { it.first.name }) { (section, label) ->
                            val isSelected = selectedSection == section
                            Column(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { selectedSection = section }
                                    .padding(vertical = 4.dp)
                                    .testTag("home_section_${section.name.lowercase()}"),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) palette.textPrimary else palette.textSecondary
                                )
                                Spacer(Modifier.height(5.dp))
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

                // 3. Working Category & Platform Filter Chips
                item(key = "home_filter_chips") {
                    val chips = listOf(
                        HomeCategoryChip.FOR_YOU to strings.filterAll,
                        HomeCategoryChip.ON_DEVICE to strings.filterOnDevice,
                        HomeCategoryChip.EDITORS_CHOICE to strings.editorPickChip,
                        HomeCategoryChip.STRATEGY to (if (strings.isArabic) "استراتيجية" else "Strategy"),
                        HomeCategoryChip.ACTION to (if (strings.isArabic) "أكشن وتصويب" else "Action & Shooter"),
                        HomeCategoryChip.ANDROID to strings.filterAndroid,
                        HomeCategoryChip.PC_CONSOLE to "${strings.filterPc} & ${strings.filterConsole}"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(chips, key = { it.first.name }) { (chip, label) ->
                            val selected = selectedChip == chip
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) palette.textPrimary else palette.surfaceElevated,
                                border = if (selected) null else BorderStroke(0.75.dp, palette.glassBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedChip = chip
                                        val currentSectionPool = when (selectedSection) {
                                            TapTapTopSection.DISCOVER -> games
                                            TapTapTopSection.CHARTS -> games
                                            TapTapTopSection.IN_DEV -> games.filter { it.releaseStatus == ReleaseStatus.IN_DEVELOPMENT }
                                            TapTapTopSection.GAMELIST -> games.filter { it.releaseStatus == ReleaseStatus.NEW_RELEASE || it.rating >= 4.7 }
                                        }
                                        if (selectedSection != TapTapTopSection.DISCOVER &&
                                            applyChipFilter(currentSectionPool, chip).isEmpty() &&
                                            applyChipFilter(games, chip).isNotEmpty()
                                        ) {
                                            selectedSection = TapTapTopSection.DISCOVER
                                        }
                                    }
                                    .testTag("home_chip_${chip.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (chip == HomeCategoryChip.ON_DEVICE) {
                                        Icon(
                                            imageVector = Icons.Rounded.PhoneAndroid,
                                            contentDescription = null,
                                            tint = if (selected) palette.background else EmeraldPulse,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) palette.background else palette.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Installed on Your Device — Standalone Horizontal Strip BELOW Categories & BEFORE Games for You!
                if (installedGames.isNotEmpty() && selectedChip != HomeCategoryChip.ON_DEVICE) {
                    item(key = "installed_device_strip") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhoneAndroid,
                                        contentDescription = null,
                                        tint = EmeraldPulse,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = strings.installedOnDeviceHeader,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = palette.textSecondary
                                )
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(installedGames, key = { "inst_strip_${it.id}" }) { app ->
                                    IconTitleStripCard(
                                        game = app,
                                        isArabic = strings.isArabic,
                                        isInstalled = true,
                                        onClick = { onOpenGameDetail(app.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Section Feed Content
                if (filteredGames.isEmpty()) {
                    item(key = "empty_filter_state") {
                        GlassCard(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ZavioMoodMascot(
                                    mood = if (selectedChip == HomeCategoryChip.ON_DEVICE) ZavioMood.ANCHOR else ZavioMood.STARGAZER,
                                    size = 58.dp
                                )
                                Text(
                                    text = if (selectedChip == HomeCategoryChip.ON_DEVICE) {
                                        if (strings.isArabic) "لا توجد ألعاب مثبتة مطابقة على هذا الجهاز" else "No Installed Catalog Games Detected"
                                    } else {
                                        strings.emptyFilterTitle
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (selectedChip == HomeCategoryChip.ON_DEVICE) {
                                        if (strings.isArabic) {
                                            "عند تثبيت ألعاب على هاتفك ستظهر في الشريط العلوي وبداخل هذا الفلتر فوراً."
                                        } else {
                                            "Installed games from our registry appear in the strip above and in this filter."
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
                                            selectedChip = HomeCategoryChip.FOR_YOU
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    GlassPill(
                                        text = strings.tabAiDiscovery,
                                        icon = Icons.Rounded.AutoAwesome,
                                        accentColor = CyberViolet,
                                        selected = true,
                                        onClick = onOpenAiSearch
                                    )
                                }
                            }
                        }
                    }
                } else if (selectedSection == TapTapTopSection.CHARTS) {
                    // Clean TapTap Ranked Categories / Top Charts view directly inside "التصنيفات"
                    itemsIndexed(filteredGames, key = { _, g -> "home_chart_${g.id}" }) { index, game ->
                        val isInstalled = game.id in installedGameIds
                        val rankColor = when (index) {
                            0 -> SunsetAmber
                            1 -> ElectricCyan
                            2 -> CyberViolet
                            else -> palette.textSecondary
                        }
                        val title = if (strings.isArabic) game.titleAr else game.title
                        val genre = if (strings.isArabic) game.genreAr else game.genre
                        val subMetric = if (strings.isArabic) game.activePlayersAr else game.activePlayersText
                        val ctaText = when {
                            isInstalled -> strings.openBtn
                            game.androidPackage.isNotBlank() || game.playStoreUrl.isNotBlank() -> strings.downloadBtn
                            else -> strings.viewBtn
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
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
                            color = palette.glassBorder.copy(alpha = 0.45f),
                            modifier = Modifier.padding(start = 56.dp, end = 16.dp)
                        )
                    }
                } else {
                    val useShowcase =
                        selectedSection == TapTapTopSection.DISCOVER &&
                            selectedChip == HomeCategoryChip.FOR_YOU &&
                            filteredGames.size >= 3

                    if (useShowcase) {
                        val heroGame = filteredGames.first()
                        val duoLeft = filteredGames[1]
                        val duoRight = filteredGames[2]

                        item(key = "arcade_showcase_section") {
                            AppleArcadeShowcaseBlock(
                                sectionTitle = strings.gamesForYouTitle,
                                heroGame = heroGame,
                                duoLeft = duoLeft,
                                duoRight = duoRight,
                                isArabic = strings.isArabic,
                                viewLabel = strings.viewBtn,
                                onOpenGameDetail = onOpenGameDetail
                            )
                        }
                    } else {
                        itemsIndexed(filteredGames, key = { _, g -> "feed_${g.id}" }) { index, game ->
                            TapTapFeedGameCard(
                                game = game,
                                isArabic = strings.isArabic,
                                isGameOfTheDay = index == 0 && selectedSection == TapTapTopSection.DISCOVER,
                                badgeLabel = if (game.releaseStatus == ReleaseStatus.IN_DEVELOPMENT) {
                                    strings.filterInDevelopment
                                } else {
                                    strings.gameOfDayBadge
                                },
                                ctaLabel = when {
                                    game.id in installedGameIds -> strings.openBtn
                                    game.androidPackage.isNotBlank() || game.playStoreUrl.isNotBlank() -> strings.downloadBtn
                                    else -> strings.viewBtn
                                },
                                isInstalled = game.id in installedGameIds,
                                installedLabel = strings.installedBadge,
                                onCtaClick = {
                                    if (game.id in installedGameIds) {
                                        if (!DeviceAnalyzer.launchInstalledApp(context, game.androidPackage)) {
                                            onOpenGameDetail(game.id)
                                        }
                                    } else {
                                        onOpenGameDetail(game.id)
                                    }
                                },
                                onClick = { onOpenGameDetail(game.id) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                // 6. Global Gaming News Carousel
                item(key = "world_news_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalDivider(
                            color = palette.glassBorder,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Newspaper,
                                contentDescription = null,
                                tint = ElectricCyan
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.worldNewsTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.textPrimary
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(GlobalGamesCatalog.worldNews, key = { it.id }) { news ->
                                NewsGlassCard(
                                    news = news,
                                    isArabic = strings.isArabic,
                                    onClick = { onOpenGameDetail(news.linkedGameId) }
                                )
                            }
                        }
                    }
                }

                // 7. Sleek In-App Store Showcase Card
                item(key = "store_promo_section") {
                    val resolvedTitle = developerConfig?.storeTitle
                        ?.takeIf { it.isNotBlank() && it != "GamePulse Official Store" }
                        ?: DeveloperDefaults.STORE_TITLE

                    GlassCard(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth(),
                        onClick = onOpenStoreSupport,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_store_promo),
                                contentDescription = resolvedTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Storefront,
                                        contentDescription = null,
                                        tint = EmeraldPulse,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = resolvedTitle,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = strings.inAppStoreSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = strings.openStoreAndChat,
                                tint = EmeraldPulse
                            )
                        }
                    }
                }

                // 8. Infinite Curated Icon + Title Shelves (matching TapTap visual reference!)
                if (dynamicShelves.isNotEmpty()) {
                    items(dynamicShelves, key = { it.id }) { shelf ->
                        CuratedIconShelfRow(
                            shelf = shelf,
                            isArabic = strings.isArabic,
                            installedIds = installedGameIds,
                            onOpenGameDetail = onOpenGameDetail
                        )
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
                }
            }
        }
    }
}

@Composable
private fun IconTitleStripCard(
    game: GameDossier,
    isArabic: Boolean,
    isInstalled: Boolean,
    onClick: () -> Unit
) {
    val palette = ZavioTheme.colors
    val title = if (isArabic) game.titleAr else game.title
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
private fun CuratedIconShelfRow(
    shelf: CuratedShelfSpec,
    isArabic: Boolean,
    installedIds: Set<String>,
    onOpenGameDetail: (String) -> Unit
) {
    val palette = ZavioTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth(),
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

private fun buildInfiniteCategoryShelves(
    games: List<GameDossier>,
    batchCount: Int
): List<CuratedShelfSpec> {
    val templates = listOf(
        Triple("hidden_gems", "Best hidden games loved by gamers", "جواهر خفية يعشقها اللاعبون") to
            ("T-CY" to ElectricCyan),
        Triple("strategy_legends", "Deep Strategy & Clan Wars", "ألعاب الاستراتيجية وبناء الإمبراطوريات") to
            ("ZAVIO Tactical" to EmeraldPulse),
        Triple("esports_arena", "Competitive Esports & Shooters", "ساحات المنافسة والبطولات الحية") to
            ("Arab Pro Hub" to SunsetAmber),
        Triple("open_worlds", "Massive Open-World Journeys", "عوامل مفتوحة ومغامرات ملحمية") to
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

    val result = mutableListOf<CuratedShelfSpec>()
    val totalShelves = batchCount * 3
    for (idx in 0 until totalShelves) {
        val tmpl = templates[idx % templates.size]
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

        // Deterministic rotation per infinite cycle so every new batch displays fresh combinations
        val shift = (idx * 2) % matched.size
        val rotated = (matched.drop(shift) + matched.take(shift)).take(8)
        val suffixEn = if (idx >= templates.size) " • Vol. ${(idx / templates.size) + 1}" else ""
        val suffixAr = if (idx >= templates.size) " • مجموعة ${(idx / templates.size) + 1}" else ""

        result.add(
            CuratedShelfSpec(
                id = "inf_shelf_${idx}_${baseId}",
                titleEn = "$titleEn$suffixEn",
                titleAr = "$titleAr$suffixAr",
                curatorName = curator,
                curatorBadgeColor = color,
                games = rotated
            )
        )
    }
    return result
}

@Composable
private fun AppleArcadeShowcaseBlock(
    sectionTitle: String,
    heroGame: GameDossier,
    duoLeft: GameDossier,
    duoRight: GameDossier,
    isArabic: Boolean,
    viewLabel: String,
    onOpenGameDetail: (String) -> Unit
) {
    val palette = ZavioTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = sectionTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(22.dp)
            )
        }

        // Featured Hero Banner Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.glassFill,
            border = BorderStroke(0.75.dp, palette.glassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10.5f)
                .clip(RoundedCornerShape(22.dp))
                .clickable { onOpenGameDetail(heroGame.id) }
                .testTag("game_card_${heroGame.id}")
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                GameBannerImage(
                    game = heroGame,
                    contentDescription = if (isArabic) heroGame.titleAr else heroGame.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Black.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameIconImage(
                        game = heroGame,
                        size = 46.dp,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) heroGame.titleAr else heroGame.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isArabic) heroGame.subtitleAr else heroGame.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = viewLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // 2 Side-by-Side Square Showcase Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf(duoLeft, duoRight).forEach { itemGame ->
                val title = if (isArabic) itemGame.titleAr else itemGame.title
                val subtitle = if (isArabic) itemGame.subtitleAr else itemGame.subtitle
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.glassFill,
                    border = BorderStroke(0.75.dp, palette.glassBorder),
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(0.84f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenGameDetail(itemGame.id) }
                        .testTag("game_card_${itemGame.id}")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        GameBannerImage(
                            game = itemGame,
                            contentDescription = title,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.35f),
                                            Color.Black.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = itemGame.developer,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = viewLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                    )
                                }
                                GameIconImage(
                                    game = itemGame,
                                    size = 26.dp,
                                    shape = RoundedCornerShape(7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleGamesSearchScreen(
    games: List<GameDossier>,
    installedGameIds: Set<String>,
    isDeveloper: Boolean,
    searchQuery: String,
    searchResults: List<GameDossier>,
    onQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    onSelectTile: (SearchCategoryTile) -> Unit,
    onOpenGameDetail: (String) -> Unit,
    onOpenAiSearch: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val categoryTiles = remember {
        listOf(
            SearchCategoryTile(
                id = "top_charts",
                titleEn = "Top Charts",
                titleAr = "أعلى التقييمات",
                colors = listOf(Color(0xFF3B4CCA), Color(0xFF232C82)),
                previewGameId = "elden_ring",
                targetSection = TapTapTopSection.CHARTS,
                targetChip = HomeCategoryChip.FOR_YOU
            ),
            SearchCategoryTile(
                id = "new_games",
                titleEn = "New & Popular",
                titleAr = "إصدارات حديثة",
                colors = listOf(Color(0xFFFF6D3B), Color(0xFFE83151)),
                previewGameId = "brawl_stars",
                targetSection = TapTapTopSection.GAMELIST,
                targetChip = HomeCategoryChip.FOR_YOU
            ),
            SearchCategoryTile(
                id = "action_shooter",
                titleEn = "Action & Shooter",
                titleAr = "أكشن وتصويب",
                colors = listOf(Color(0xFFD64527), Color(0xFF8C2412)),
                previewGameId = "pubg_mobile",
                targetChip = HomeCategoryChip.ACTION
            ),
            SearchCategoryTile(
                id = "strategy_moba",
                titleEn = "Strategy & MOBA",
                titleAr = "استراتيجية وموبا",
                colors = listOf(Color(0xFF1F2B38), Color(0xFF121820)),
                previewGameId = "clash_of_clans",
                targetChip = HomeCategoryChip.STRATEGY
            ),
            SearchCategoryTile(
                id = "editors_choice",
                titleEn = "Editors' Choice",
                titleAr = "اختيار المحررين",
                colors = listOf(Color(0xFFD92128), Color(0xFF8B1317)),
                previewGameId = "genshin_impact",
                targetChip = HomeCategoryChip.EDITORS_CHOICE
            ),
            SearchCategoryTile(
                id = "in_dev",
                titleEn = "In Development",
                titleAr = "قيد التطوير",
                colors = listOf(Color(0xFF6B7785), Color(0xFF434C57)),
                previewGameId = "gta_vi",
                targetSection = TapTapTopSection.IN_DEV,
                targetChip = HomeCategoryChip.FOR_YOU
            ),
            SearchCategoryTile(
                id = "android",
                titleEn = "Android Games",
                titleAr = "ألعاب أندرويد",
                colors = listOf(Color(0xFF009BE0), Color(0xFF006CA3)),
                previewGameId = "brawl_stars",
                targetChip = HomeCategoryChip.ANDROID
            ),
            SearchCategoryTile(
                id = "pc_console",
                titleEn = "PC & Console",
                titleAr = "كمبيوتر وكونسول",
                colors = listOf(Color(0xFFC23082), Color(0xFF7D1B54)),
                previewGameId = "valorant_mobile",
                targetChip = HomeCategoryChip.PC_CONSOLE
            ),
            SearchCategoryTile(
                id = "on_device",
                titleEn = "On My Device",
                titleAr = "مثبتة على جهازي",
                colors = listOf(Color(0xFF0D7C5F), Color(0xFF074938)),
                previewGameId = "clash_of_clans",
                targetChip = HomeCategoryChip.ON_DEVICE
            ),
            SearchCategoryTile(
                id = "store",
                titleEn = "Alord Store",
                titleAr = "متجر الشحن",
                colors = listOf(Color(0xFFCC8B14), Color(0xFF825505)),
                previewGameId = "pubg_mobile",
                openStore = true
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (strings.isArabic) "بحث" else "Search",
                    style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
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
                        modifier = Modifier.size(44.dp)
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
                            .size(44.dp)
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
                                onClick = onOpenAiSearch,
                                modifier = Modifier.fillMaxWidth()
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
}

@Composable
private fun TapTapFeedGameCard(
    game: GameDossier,
    isArabic: Boolean,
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
    val displayTitle = if (isArabic) game.titleAr else game.title
    val displaySubtitle = if (isArabic) game.subtitleAr else game.subtitle
    val displayGenre = if (isArabic) game.genreAr else game.genre

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("game_card_${game.id}"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.glassFill,
            border = BorderStroke(0.75.dp, palette.glassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onClick)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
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
                                        Color.Black.copy(alpha = 0.2f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.48f)
                                    )
                                )
                            )
                    )
                    if (isGameOfTheDay || game.releaseStatus == ReleaseStatus.IN_DEVELOPMENT) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.65f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    if (isInstalled) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldPulse.copy(alpha = 0.92f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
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

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "ZAVIO",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPulse
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f", game.rating),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = EmeraldPulse
                            )
                        }
                    }
                    Text(
                        text = displaySubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GameIconImage(
                game = game,
                size = 48.dp,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_zavio_star),
                        contentDescription = null,
                        tint = SunsetAmber,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.1f", game.rating)} • $displayGenre • ${if (isArabic) game.activePlayersAr else game.activePlayersText}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.25.dp, EmeraldPulse),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onCtaClick)
            ) {
                Text(
                    text = ctaLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = EmeraldPulse,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun NewsGlassCard(
    news: GameNewsItem,
    isArabic: Boolean,
    onClick: () -> Unit
) {
    val palette = ZavioTheme.colors
    GlassCard(
        modifier = Modifier.width(280.dp),
        onClick = onClick
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassPill(
                    text = if (isArabic) news.tagAr else news.tag,
                    accentColor = ElectricCyan,
                    selected = true
                )
                Text(
                    text = if (isArabic) news.timeAgoAr else news.timeAgo,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
            }
            Text(
                text = if (isArabic) news.titleAr else news.title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isArabic) news.summaryAr else news.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GameCatalogCard(
    game: GameDossier,
    isArabic: Boolean,
    isInstalled: Boolean,
    installedBadgeText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ZavioTheme.colors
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
                        text = if (isArabic) game.titleAr else game.title,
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
                Text(
                    text = "${game.developer} • ${if (isArabic) game.genreAr else game.genre} • ${game.releaseYear}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
