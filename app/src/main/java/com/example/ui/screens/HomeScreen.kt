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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Language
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.example.ui.components.GameBannerImage
import com.example.ui.components.GameIconImage
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedGlassBg
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassBorderDim
import com.example.ui.theme.GlassFillLight
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.DeviceAnalyzer

private enum class TapTapTopSection {
    DISCOVER, CHARTS, IN_DEV, GAMELIST
}

private enum class HomeCategoryChip {
    FOR_YOU, ON_DEVICE, EDITORS_CHOICE, STRATEGY, ACTION, ANDROID, PC_CONSOLE
}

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
    onToggleLanguage: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenGameDetail: (String) -> Unit,
    onOpenAiSearch: () -> Unit,
    onOpenStoreSupport: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current

    var selectedSection by remember { mutableStateOf(TapTapTopSection.DISCOVER) }
    var selectedChip by remember { mutableStateOf(HomeCategoryChip.FOR_YOU) }
    var isSearchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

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
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Clean Top Bar + Installed Device Apps Icon Dock (icons ONLY at very top)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Top Compact Device-Installed Apps Dock (matching Apple Arcade top strip)
                        if (installedGames.isNotEmpty()) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(installedGames, key = { "top_dock_${it.id}" }) { app ->
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { onOpenGameDetail(app.id) }
                                            .testTag("installed_top_dock_${app.id}")
                                    ) {
                                        GameIconImage(
                                            game = app,
                                            size = 52.dp,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldPulse)
                                                .border(1.5.dp, ObsidianBg, CircleShape)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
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
                                ZavioMoodMascot(mood = homeMood, size = 36.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.homeTitle,
                                        style = MaterialTheme.typography.displayLarge,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = strings.tagline,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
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
                                    color = GlassFillLight,
                                    border = BorderStroke(0.75.dp, GlassBorderDim),
                                    modifier = Modifier
                                        .size(46.dp)
                                        .testTag("home_top_search_button")
                                ) {
                                    IconButton(onClick = { isSearchExpanded = true }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = strings.searchPlaceholder,
                                            tint = TextPrimary
                                        )
                                    }
                                }

                                GlassPill(
                                    text = if (language == AppLanguage.ARABIC) "EN" else "عربي",
                                    icon = Icons.Rounded.Language,
                                    accentColor = ElectricCyan,
                                    selected = true,
                                    modifier = Modifier.testTag("home_lang_toggle"),
                                    onClick = onToggleLanguage
                                )

                                Surface(
                                    shape = CircleShape,
                                    color = if (isDeveloper) SunsetAmber.copy(alpha = 0.16f) else GlassFillLight,
                                    border = BorderStroke(
                                        0.75.dp,
                                        if (isDeveloper) SunsetAmber.copy(alpha = 0.45f) else GlassBorderDim
                                    ),
                                    modifier = Modifier
                                        .size(46.dp)
                                        .testTag("open_settings_button")
                                ) {
                                    IconButton(onClick = onOpenSettings) {
                                        Icon(
                                            imageVector = if (isDeveloper) Icons.Rounded.Verified else Icons.Rounded.Person,
                                            contentDescription = strings.settingsTitle,
                                            tint = if (isDeveloper) SunsetAmber else TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. TapTap-Style Top Underline Section Tabs
                item {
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
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) TextPrimary else TextSecondary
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

                // 3. Working Filter Pills (including explicit "On My Device" filter!)
                item {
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
                                color = if (selected) TextPrimary else ElevatedGlassBg,
                                border = if (selected) null else BorderStroke(0.75.dp, GlassBorderDim),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedChip = chip
                                        // Prevent silent empty results when jumping from a narrow tab (e.g. In Dev) to a platform/genre chip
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
                                            tint = if (selected) ObsidianBg else EmeraldPulse,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) ObsidianBg else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Discovery Feed: Apple Arcade Hero + Duo on Discover/All, or Clean Filtered Feed / Explicit Empty State
                if (filteredGames.isEmpty()) {
                    item {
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
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (selectedChip == HomeCategoryChip.ON_DEVICE) {
                                        if (strings.isArabic) {
                                            "عند تثبيت ألعاب على هاتفك وتحديد فلتر «على جهازي» ستظهر توصياتها واستراتيجياتها هنا فقط."
                                        } else {
                                            "Installed games and tailored recommendations appear here only when you select the On My Device filter."
                                        }
                                    } else {
                                        strings.emptyFilterSubtitle
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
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
                } else {
                    val useAppleArcadeShowcase =
                        selectedSection == TapTapTopSection.DISCOVER &&
                            selectedChip == HomeCategoryChip.FOR_YOU &&
                            filteredGames.size >= 3

                    val feedGames = if (useAppleArcadeShowcase) {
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
                        filteredGames.drop(3)
                    } else {
                        filteredGames
                    }

                    itemsIndexed(feedGames, key = { _, g -> "feed_${g.id}" }) { index, game ->
                        TapTapFeedGameCard(
                            game = game,
                            isArabic = strings.isArabic,
                            isGameOfTheDay = !useAppleArcadeShowcase && index == 0 && selectedSection == TapTapTopSection.DISCOVER,
                            badgeLabel = if (game.releaseStatus == ReleaseStatus.IN_DEVELOPMENT) {
                                strings.filterInDevelopment
                            } else {
                                strings.gameOfDayBadge
                            },
                            ctaLabel = when {
                                game.id in installedGameIds -> strings.playBtn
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

                // 5. Global Gaming News Carousel
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalDivider(
                            color = GlassBorderDim,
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
                                color = TextPrimary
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

                // 6. Sleek In-App Store Showcase Card
                item {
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
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = strings.inAppStoreSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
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
            }
        }
    }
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
                color = TextPrimary
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }

        // Featured Hero Banner Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = GlassFillLight,
            border = BorderStroke(0.75.dp, GlassBorderDim),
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

        // 2 Side-by-Side Square Showcase Cards (matching Apple Arcade Home)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf(duoLeft, duoRight).forEach { itemGame ->
                val title = if (isArabic) itemGame.titleAr else itemGame.title
                val subtitle = if (isArabic) itemGame.subtitleAr else itemGame.subtitle
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GlassFillLight,
                    border = BorderStroke(0.75.dp, GlassBorderDim),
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
        // Bold "Search" Header matching Apple Games screenshot
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (strings.isArabic) "بحث" else "Search",
                    style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ElevatedGlassBg,
                        border = BorderStroke(0.75.dp, GlassBorderDim),
                        modifier = Modifier.size(42.dp)
                    ) {
                        IconButton(onClick = onOpenSettings) {
                            Icon(
                                imageVector = if (isDeveloper) Icons.Rounded.Verified else Icons.Rounded.Person,
                                contentDescription = strings.settingsTitle,
                                tint = if (isDeveloper) SunsetAmber else TextPrimary
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = ElevatedGlassBg,
                        border = BorderStroke(0.75.dp, GlassBorderDim),
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("close_search_button")
                    ) {
                        IconButton(onClick = onCloseSearch) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.backLabel,
                                tint = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Sleek Search Pill Input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                placeholder = { Text(strings.searchPlaceholder, color = TextSecondary) },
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
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = GlassBorderDim,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = ElevatedGlassBg,
                    unfocusedContainerColor = ElevatedGlassBg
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
                    color = TextSecondary
                )
            }

            // 2-Column Colorful Rounded Category Discovery Grid (Apple Games right screenshot style)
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
                                color = TextPrimary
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
            color = GlassFillLight,
            border = BorderStroke(0.75.dp, GlassBorderDim),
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
                                        ObsidianBg.copy(alpha = 0.2f),
                                        Color.Transparent,
                                        ObsidianBg.copy(alpha = 0.48f)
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
                            color = TextPrimary,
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
                                text = String.format("%.1f", game.rating),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = EmeraldPulse
                            )
                        }
                    }
                    Text(
                        text = displaySubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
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
                    color = TextPrimary,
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
                        text = "${String.format("%.1f", game.rating)} • $displayGenre • ${if (isArabic) game.activePlayersAr else game.activePlayersText}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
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
                    color = TextSecondary
                )
            }
            Text(
                text = if (isArabic) news.titleAr else news.title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isArabic) news.summaryAr else news.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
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
                        color = TextPrimary,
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
                    color = TextSecondary,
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
                        text = String.format("%.1f", game.rating),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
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
