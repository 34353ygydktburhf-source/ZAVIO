package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Loyalty
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.GlobalGamesCatalog
import com.example.data.model.DeveloperConfig
import com.example.data.model.GameDossier
import com.example.data.model.StoreCategorySpec
import com.example.data.model.StoreItem
import com.example.data.model.defaultStoreCategorySpecs
import com.example.data.model.resolvedDeveloperName
import com.example.data.model.resolvedFacebookUrl
import com.example.data.model.resolvedInstagramUrl
import com.example.data.model.resolvedInstapayUrl
import com.example.data.model.resolvedStoreCategories
import com.example.data.model.resolvedStoreSubtitle
import com.example.data.model.resolvedStoreTitle
import com.example.data.model.resolvedStoreUrl
import com.example.data.model.resolvedTiktokUrl
import com.example.data.model.resolvedTwitterUrl
import com.example.data.model.resolvedWhatsappNumber
import com.example.data.repository.ResolvedGameIcon
import com.example.i18n.LocalAppStrings
import com.example.ui.components.FrostedStickyHeader
import com.example.ui.components.GameBannerImage
import com.example.ui.components.GameIconImage
import com.example.ui.components.GameIconUrlAvatar
import com.example.ui.components.GlassPageHeader
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassPrimaryButton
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
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StoreAndSupportScreen(
    developerConfig: DeveloperConfig?,
    storeItemsState: DataState<List<StoreItem>>,
    allGames: List<GameDossier> = GlobalGamesCatalog.games,
    isDeveloper: Boolean,
    unreadInboxCount: Int,
    onSaveStoreItem: (
        itemId: String?,
        title: String,
        gameTitle: String,
        gameIconUrl: String,
        category: String,
        priceText: String,
        description: String,
        accountProvider: String,
        inStock: Boolean,
        onDone: () -> Unit
    ) -> Unit,
    onSaveStoreCategories: (List<StoreCategorySpec>, () -> Unit) -> Unit = { _, done -> done() },
    onToggleStoreItemStock: (StoreItem) -> Unit = {},
    onDeleteStoreItem: (String) -> Unit,
    onPlaceOrder: (StoreItem, String) -> Unit,
    onGetSavedRechargeData: (String) -> String = { "" },
    onResolveGameIcon: (String, (ResolvedGameIcon) -> Unit) -> Unit = { _, cb ->
        cb(ResolvedGameIcon("", "", ""))
    },
    onOpenAddDeveloperGame: () -> Unit = {},
    onOpenMySupportChats: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onOpenNewTicket: () -> Unit,
    onOpenDeveloperInbox: () -> Unit,
    onOpenDeveloperSettings: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors

    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedGameTitle by remember { mutableStateOf<String?>(null) }
    var editingOffer by remember { mutableStateOf<StoreItem?>(null) }
    var showAddOfferSheet by remember { mutableStateOf(false) }
    var showManageSectionsSheet by remember { mutableStateOf(false) }
    var orderingItem by remember { mutableStateOf<StoreItem?>(null) }

    BackHandler(enabled = selectedGameTitle != null) {
        selectedGameTitle = null
        selectedCategory = null
    }

    val storeItems = (storeItemsState as? DataState.Success)?.data.orEmpty()
    val categorySpecs = remember(developerConfig) { developerConfig.resolvedStoreCategories() }
    val storeBrandTitle = developerConfig.resolvedStoreTitle()
    val storeBannerBase64 = developerConfig?.storeBannerBase64.orEmpty()
    val storeBannerVisible = developerConfig?.storeBannerVisible ?: true
    val storeBannerScaleMode = developerConfig?.storeBannerScaleMode?.ifBlank { "CROP" } ?: "CROP"
    val showPackageBadges = developerConfig?.storeShowPackageBadges ?: true

    val rechargeGameEntries = remember(storeItems, allGames, developerConfig) {
        buildStoreGameEntries(
            storeItems = storeItems,
            allGames = allGames,
            developerConfig = developerConfig,
            includeHidden = false
        )
    }

    val activeGameTitle = selectedGameTitle

    Box(modifier = Modifier.fillMaxSize()) {
        if (activeGameTitle == null) {
            // STORE LANDING: Compact Mascot Header + Horizontal 2-Row Popular Grids + Spotlight Game Banners
            val density = LocalDensity.current
            var landingHeaderHeightPx by remember { mutableIntStateOf(0) }
            val landingTopPadding = if (landingHeaderHeightPx > 0) {
                with(density) { landingHeaderHeightPx.toDp() }
            } else {
                86.dp
            }

            val popularSectionGames = remember(rechargeGameEntries) { rechargeGameEntries.take(8) }
            val remainingSectionGames = remember(rechargeGameEntries) { rechargeGameEntries.drop(8) }
            val secondarySectionGames = remember(remainingSectionGames) { remainingSectionGames.take(8) }
            val trailingSectionGames = remember(remainingSectionGames) { remainingSectionGames.drop(8) }
            val spotlightBannerOne = remember(rechargeGameEntries) {
                rechargeGameEntries.firstOrNull { it.matchedGame != null } ?: rechargeGameEntries.firstOrNull()
            }
            val spotlightBannerTwo = remember(rechargeGameEntries, spotlightBannerOne) {
                rechargeGameEntries.firstOrNull { it != spotlightBannerOne && it.matchedGame != null }
                    ?: rechargeGameEntries.firstOrNull { it != spotlightBannerOne }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = landingTopPadding + 12.dp, bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                if (storeBannerVisible) {
                    item(key = "store_hero_banner") {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFF0E081C),
                            border = BorderStroke(0.9.dp, CyberViolet.copy(alpha = 0.45f)),
                            shadowElevation = if (palette.isDark) 6.dp else 4.dp,
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth()
                                .aspectRatio(1774f / 603f)
                                .cascadeReveal(index = 0)
                                .testTag("store_hero_banner_card")
                        ) {
                            StoreBannerArtwork(
                                bannerBase64 = storeBannerBase64,
                                scaleMode = storeBannerScaleMode,
                                contentDescription = storeBrandTitle,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("store_hero_banner_image")
                            )
                        }
                    }
                }

                if (storeItemsState is DataState.Loading && storeItems.isEmpty()) {
                    item(key = "store_loading_indicator") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = EmeraldPulse)
                        }
                    }
                }

                // Section 1: 2-Row Horizontal Scrollable Popular Games (PUBG Mobile, Free Fire, Genshin Impact, Call of Duty, Clash of Clans...)
                if (popularSectionGames.isNotEmpty()) {
                    item(key = "store_popular_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .cascadeReveal(index = 1),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (strings.isArabic) "الأكثر طلباً في المتجر" else "Popular Store Games",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = strings.storeSelectGameSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }

                    item(key = "store_popular_two_row_strip") {
                        Box(modifier = Modifier.cascadeReveal(index = 2)) {
                            StoreHorizontalGamesSection(
                                entries = popularSectionGames,
                                storeItems = storeItems,
                                showPackageBadges = showPackageBadges,
                                twoRows = popularSectionGames.size >= 4,
                                onSelectGame = { entry ->
                                    selectedCategory = null
                                    selectedGameTitle = entry.title
                                }
                            )
                        }
                    }
                }

                // Spotlight Banner 1 (Featured Top Game Showcase)
                if (spotlightBannerOne != null) {
                    item(key = "store_spotlight_banner_1") {
                        Box(modifier = Modifier.cascadeReveal(index = 3)) {
                            StoreGameSpotlightBanner(
                                entry = spotlightBannerOne,
                                badgeText = if (strings.isArabic) "الأكثر شحناً" else "Featured Top-Up",
                                subtitleText = if (strings.isArabic) {
                                    "اشحن مباشرة واكتشف أحدث الحزم والعروض"
                                } else {
                                    "Instant recharge packages & verified offers"
                                },
                                ctaText = if (strings.isArabic) "تصفح الحزم" else "View Offers",
                                onClick = {
                                    selectedCategory = null
                                    selectedGameTitle = spotlightBannerOne.title
                                }
                            )
                        }
                    }
                }

                // Section 2: Second 2-Row Horizontal Scrollable Store Strip
                if (secondarySectionGames.isNotEmpty()) {
                    item(key = "store_more_header") {
                        Text(
                            text = if (strings.isArabic) "ألعاب متاحة للشحن" else "More Store Games",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.textPrimary,
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .cascadeReveal(index = 4)
                        )
                    }

                    item(key = "store_secondary_horizontal_strip") {
                        Box(modifier = Modifier.cascadeReveal(index = 5)) {
                            StoreHorizontalGamesSection(
                                entries = secondarySectionGames,
                                storeItems = storeItems,
                                showPackageBadges = showPackageBadges,
                                twoRows = secondarySectionGames.size >= 4,
                                onSelectGame = { entry ->
                                    selectedCategory = null
                                    selectedGameTitle = entry.title
                                }
                            )
                        }
                    }
                }

                // Spotlight Banner 2
                if (spotlightBannerTwo != null) {
                    item(key = "store_spotlight_banner_2") {
                        Box(modifier = Modifier.cascadeReveal(index = 6)) {
                            StoreGameSpotlightBanner(
                                entry = spotlightBannerTwo,
                                badgeText = if (strings.isArabic) "عروض مميزة" else "Spotlight Deals",
                                subtitleText = if (strings.isArabic) {
                                    "بطاقات واشتراكات شهرية وحسابات موثوقة"
                                } else {
                                    "Monthly passes, gift cards & verified packs"
                                },
                                ctaText = if (strings.isArabic) "دخول المتجر" else "Open Store",
                                onClick = {
                                    selectedCategory = null
                                    selectedGameTitle = spotlightBannerTwo.title
                                }
                            )
                        }
                    }
                }

                // Section 3: 1-Row Horizontal Strip of Remaining Games
                if (trailingSectionGames.isNotEmpty()) {
                    item(key = "store_trailing_header") {
                        Text(
                            text = if (strings.isArabic) "استكشف المزيد" else "Discover More",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.textPrimary,
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .cascadeReveal(index = 6)
                        )
                    }

                    item(key = "store_trailing_single_row_strip") {
                        Box(modifier = Modifier.cascadeReveal(index = 6)) {
                            StoreHorizontalGamesSection(
                                entries = trailingSectionGames,
                                storeItems = storeItems,
                                showPackageBadges = showPackageBadges,
                                twoRows = false,
                                onSelectGame = { entry ->
                                    selectedCategory = null
                                    selectedGameTitle = entry.title
                                }
                            )
                        }
                    }
                }

                // Standalone Store Control Entry
                if (isDeveloper) {
                    item(key = "store_dev_control_entry") {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = palette.surfaceCard,
                            border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth()
                                .cascadeReveal(index = 6)
                        ) {
                            StoreGroupedActionRow(
                                icon = Icons.Rounded.Tune,
                                iconTint = EmeraldPulse,
                                title = if (strings.isArabic) "إعدادات التحكم بالمتجر" else "Store Control Settings",
                                onClick = onOpenDeveloperSettings,
                                modifier = Modifier.testTag("store_edit_developer_store_row")
                            )
                        }
                    }
                }
            }

            // Compact, thicker Store Top Header Bar with ZAVIO Mascot + "ستور"/"Store" only (no subtitle)
            FrostedStickyHeader(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .onSizeChanged { landingHeaderHeightPx = it.height },
                bevelThickness = 2.25.dp,
                extraRichFrost = true
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        ZavioMoodMascot(
                            mood = ZavioMood.SUNBEAM,
                            size = 30.dp
                        )
                        Text(
                            text = "Store",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (isDeveloper) {
                        Surface(
                            shape = CircleShape,
                            color = EmeraldPulse.copy(alpha = 0.16f),
                            border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("store_header_edit_store_button")
                        ) {
                            IconButton(onClick = onOpenDeveloperSettings) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = if (strings.isArabic) "إعدادات التحكم بالمتجر" else "Store Control Settings",
                                    tint = EmeraldPulse
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // DEDICATED GAME STORE SUB-PAGE: Banner + Icon + English Title ONLY + Store Sections + Game Packages
            val activeEntry = remember(activeGameTitle, rechargeGameEntries) {
                rechargeGameEntries.firstOrNull { it.title.equals(activeGameTitle, ignoreCase = true) }
            }
            val matchedGame = activeEntry?.matchedGame ?: remember(activeGameTitle, allGames) {
                matchGameForStoreItem(activeGameTitle, allGames)
            }
            val fallbackIconUrl = activeEntry?.iconUrl.orEmpty()
            val displayGameTitle = matchedGame?.title?.ifBlank { activeGameTitle } ?: activeGameTitle
            val gameItems = remember(storeItems, activeGameTitle, matchedGame) {
                storeItems.filter { item -> matchesStoreGameTitle(item, activeGameTitle, matchedGame) }
            }
            val filteredItems = remember(gameItems, selectedCategory) {
                if (selectedCategory == null) gameItems else gameItems.filter { it.category == selectedCategory }
            }
            val gameStoreListState = rememberLazyListState()
            val showGameStoreStickyHeader by remember {
                derivedStateOf {
                    gameStoreListState.firstVisibleItemIndex > 0 || gameStoreListState.firstVisibleItemScrollOffset > 130
                }
            }

            LazyColumn(
                state = gameStoreListState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("dedicated_game_store_page"),
                contentPadding = PaddingValues(bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Minimalist Game Banner Header (Banner + Icon + Name ONLY — NO Game Dossier Specs!)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(palette.surfaceElevated)
                    ) {
                        if (matchedGame != null) {
                            GameBannerImage(
                                game = matchedGame,
                                modifier = Modifier.fillMaxSize(),
                                contentDescription = displayGameTitle
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                CyberViolet.copy(alpha = 0.45f),
                                                ElectricCyan.copy(alpha = 0.25f),
                                                palette.background
                                            )
                                        )
                                    )
                            )
                        }

                        // Top & Bottom Scrims
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent)
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                    )
                                )
                        )

                        // Top Bar: Back Button + Developer Quick Add Package
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .align(Alignment.TopCenter),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.55f),
                                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("store_game_back_btn")
                            ) {
                                IconButton(
                                    onClick = {
                                        selectedGameTitle = null
                                        selectedCategory = null
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = strings.backLabel,
                                        tint = Color.White
                                    )
                                }
                            }

                            if (isDeveloper) {
                                Surface(
                                    shape = CircleShape,
                                    color = EmeraldPulse.copy(alpha = 0.9f),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("store_game_add_package_btn")
                                ) {
                                    IconButton(
                                        onClick = {
                                            editingOffer = null
                                            showAddOfferSheet = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = strings.storeAddPackageForGameBtn,
                                            tint = Color.Black
                                        )
                                    }
                                }
                            }
                        }

                        // Bottom Overlaid Game Icon + Game Name ONLY
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            when {
                                matchedGame != null -> {
                                    GameIconImage(
                                        game = matchedGame,
                                        size = 54.dp,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                                fallbackIconUrl.isNotBlank() -> {
                                    GameIconUrlAvatar(
                                        gameTitle = displayGameTitle,
                                        iconUrl = fallbackIconUrl,
                                        size = 54.dp,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                                else -> {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = palette.surfaceCard,
                                        modifier = Modifier.size(54.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.SportsEsports,
                                                contentDescription = displayGameTitle,
                                                tint = ElectricCyan,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayGameTitle,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.storePackagesCountLabel(gameItems.size),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = EmeraldPulse
                                )
                            }
                        }
                    }
                }

                // 2. Dynamic Category Filter Strip (Includes Monthly & Memberships + Custom Developer Sections)
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "ALL") {
                            StoreFilterChip(
                                label = strings.filterAll,
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null }
                            )
                        }
                        items(categorySpecs, key = { it.id }) { spec ->
                            val label = resolveCategoryLabel(spec, strings.isArabic)
                            StoreFilterChip(
                                label = label,
                                selected = selectedCategory == spec.id,
                                onClick = { selectedCategory = spec.id }
                            )
                        }
                        if (isDeveloper) {
                            item(key = "MANAGE_SECTIONS") {
                                GlassPill(
                                    text = strings.storeManageSectionsBtn,
                                    icon = Icons.Rounded.Category,
                                    accentColor = CyberViolet,
                                    selected = false,
                                    onClick = { showManageSectionsSheet = true }
                                )
                            }
                        }
                    }
                }

                // 3. Game Packages Stream
                when (storeItemsState) {
                    is DataState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = EmeraldPulse)
                            }
                        }
                    }

                    is DataState.Error -> {
                        item {
                            Text(
                                text = storeItemsState.message,
                                color = NeonRose,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    is DataState.Success -> {
                        if (filteredItems.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp)
                                        .fillMaxWidth(),
                                    shape = RoundedCornerShape(22.dp),
                                    color = palette.surfaceCard,
                                    border = BorderStroke(0.75.dp, palette.borderDim)
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp)
                                    ) {
                                        ZavioMoodMascot(
                                            mood = ZavioMood.QUIET_FLAME,
                                            size = 56.dp
                                        )
                                        Text(
                                            text = if (selectedCategory != null) {
                                                strings.emptyFilterTitle
                                            } else {
                                                strings.storeNoPackagesForGameTitle
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.textSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                        if (selectedCategory != null) {
                                            GlassPrimaryButton(
                                                text = strings.resetFilterBtn,
                                                accentGradient = listOf(ElectricCyan, ElectricCyan),
                                                onClick = { selectedCategory = null },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        if (isDeveloper) {
                                            GlassPrimaryButton(
                                                text = strings.storeAddPackageForGameBtn,
                                                icon = Icons.Rounded.Add,
                                                accentGradient = listOf(EmeraldPulse, EmeraldPulse),
                                                onClick = {
                                                    editingOffer = null
                                                    showAddOfferSheet = true
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(filteredItems, key = { _, item -> item.id }) { idx, item ->
                                StoreOfferCard(
                                    item = item,
                                    matchedGame = matchedGame,
                                    categorySpecs = categorySpecs,
                                    isDeveloper = isDeveloper,
                                    onOrderClick = { orderingItem = item },
                                    onToggleStockClick = { onToggleStoreItemStock(item) },
                                    onEditClick = {
                                        editingOffer = item
                                        showAddOfferSheet = true
                                    },
                                    onDeleteClick = { onDeleteStoreItem(item.id) },
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp)
                                        .cascadeReveal(index = idx, replayKey = activeGameTitle to selectedCategory)
                                        .animateItem()
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showGameStoreStickyHeader,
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
                            modifier = Modifier.size(44.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    selectedGameTitle = null
                                    selectedCategory = null
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = strings.backLabel,
                                    tint = palette.textPrimary
                                )
                            }
                        }

                        when {
                            matchedGame != null -> {
                                GameIconImage(
                                    game = matchedGame,
                                    size = 36.dp,
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                            fallbackIconUrl.isNotBlank() -> {
                                GameIconUrlAvatar(
                                    gameTitle = displayGameTitle,
                                    iconUrl = fallbackIconUrl,
                                    size = 36.dp,
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }

                        Text(
                            text = displayGameTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        if (isDeveloper) {
                            Surface(
                                shape = CircleShape,
                                color = EmeraldPulse.copy(alpha = 0.2f),
                                border = BorderStroke(0.75.dp, EmeraldPulse),
                                modifier = Modifier.size(44.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        editingOffer = null
                                        showAddOfferSheet = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = strings.storeAddPackageForGameBtn,
                                        tint = EmeraldPulse
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Compact Floating Side Pill for Owner Chat (Players ONLY — hidden for Developer so no self-chat!)
        if (!isDeveloper) {
            Surface(
                shape = CircleShape,
                color = palette.surfaceFrosted,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 104.dp)
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onOpenMySupportChats)
                    .testTag("store_owner_chat_floating_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Forum,
                        contentDescription = strings.ownerChatChip,
                        tint = ElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.ownerChatChip,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 1
                    )
                }
            }
        }
    }

    if (showAddOfferSheet) {
        StoreOfferEditorSheet(
            initial = editingOffer,
            categories = categorySpecs,
            defaultGameTitle = activeGameTitle.orEmpty(),
            defaultCategory = selectedCategory,
            onResolveGameIcon = onResolveGameIcon,
            onDismiss = { showAddOfferSheet = false },
            onSave = { title, game, gameIconUrl, cat, price, desc, provider, stock ->
                onSaveStoreItem(editingOffer?.id, title, game, gameIconUrl, cat, price, desc, provider, stock) {
                    showAddOfferSheet = false
                }
            }
        )
    }

    if (showManageSectionsSheet && isDeveloper) {
        ManageStoreSectionsSheet(
            initialCategories = categorySpecs,
            onDismiss = { showManageSectionsSheet = false },
            onSave = { updated ->
                onSaveStoreCategories(updated) {
                    showManageSectionsSheet = false
                }
            }
        )
    }

    val itemToOrder = orderingItem
    if (itemToOrder != null) {
        val savedRecharge = remember(itemToOrder.id, itemToOrder.gameTitle) {
            onGetSavedRechargeData(itemToOrder.gameTitle)
        }
        StoreOrderConfirmSheet(
            item = itemToOrder,
            savedRechargeData = savedRecharge,
            onDismiss = { orderingItem = null },
            onConfirm = { playerIdOrNote ->
                val target = itemToOrder
                orderingItem = null
                onPlaceOrder(target, playerIdOrNote)
            }
        )
    }
}

internal fun matchesStoreGameTitle(
    item: StoreItem,
    targetTitle: String,
    matchedGame: GameDossier?
): Boolean {
    val itemGame = item.gameTitle.trim()
    if (itemGame.isBlank()) return false
    if (itemGame.equals(targetTitle, ignoreCase = true) ||
        itemGame.contains(targetTitle, ignoreCase = true) ||
        targetTitle.contains(itemGame, ignoreCase = true)
    ) {
        return true
    }
    val arTitle = matchedGame?.titleAr?.trim().orEmpty()
    if (arTitle.isNotBlank() &&
        (itemGame.equals(arTitle, ignoreCase = true) ||
            itemGame.contains(arTitle, ignoreCase = true) ||
            arTitle.contains(itemGame, ignoreCase = true))
    ) {
        return true
    }
    return false
}

private fun resolveCategoryLabel(spec: StoreCategorySpec, isArabic: Boolean): String =
    if (isArabic) spec.labelAr.ifBlank { spec.labelEn } else spec.labelEn.ifBlank { spec.labelAr }

@Composable
private fun StoreHorizontalGamesSection(
    entries: List<StoreGameEntry>,
    storeItems: List<StoreItem>,
    showPackageBadges: Boolean,
    twoRows: Boolean,
    onSelectGame: (StoreGameEntry) -> Unit
) {
    if (entries.isEmpty()) return
    if (twoRows) {
        val columns = remember(entries) { entries.chunked(2) }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = columns,
                key = { col -> col.joinToString("|") { it.title } }
            ) { colEntries ->
                Column(
                    modifier = Modifier.width(104.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    colEntries.forEach { entry ->
                        val title = entry.title
                        val matched = entry.matchedGame
                        val displayName = matched?.title?.ifBlank { title } ?: title
                        val packageCount = remember(storeItems, title, matched) {
                            storeItems.count { item -> matchesStoreGameTitle(item, title, matched) }
                        }
                        val tagSuffix = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                        StoreGameGridTile(
                            label = displayName,
                            game = matched,
                            fallbackIconUrl = entry.iconUrl,
                            packageCount = packageCount,
                            showPackageBadge = showPackageBadges,
                            isFeatured = entry.isFeatured,
                            onClick = { onSelectGame(entry) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("store_game_tile_$tagSuffix")
                        )
                    }
                }
            }
        }
    } else {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(entries, key = { "store_row_${it.title}" }) { entry ->
                val title = entry.title
                val matched = entry.matchedGame
                val displayName = matched?.title?.ifBlank { title } ?: title
                val packageCount = remember(storeItems, title, matched) {
                    storeItems.count { item -> matchesStoreGameTitle(item, title, matched) }
                }
                val tagSuffix = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                StoreGameGridTile(
                    label = displayName,
                    game = matched,
                    fallbackIconUrl = entry.iconUrl,
                    packageCount = packageCount,
                    showPackageBadge = showPackageBadges,
                    isFeatured = entry.isFeatured,
                    onClick = { onSelectGame(entry) },
                    modifier = Modifier
                        .width(96.dp)
                        .testTag("store_game_tile_$tagSuffix")
                )
            }
        }
    }
}

@Composable
private fun StoreGameSpotlightBanner(
    entry: StoreGameEntry,
    badgeText: String,
    subtitleText: String,
    ctaText: String,
    onClick: () -> Unit
) {
    val palette = ZavioTheme.colors
    val matched = entry.matchedGame
    val englishTitle = matched?.title?.ifBlank { entry.title } ?: entry.title
    val tagSuffix = englishTitle.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.85.dp, palette.glassBorder),
        shadowElevation = if (palette.isDark) 6.dp else 4.dp,
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .aspectRatio(16f / 7.4f)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("store_spotlight_banner_$tagSuffix")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (matched != null) {
                GameBannerImage(
                    game = matched,
                    contentDescription = englishTitle,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    CyberViolet.copy(alpha = 0.45f),
                                    ElectricCyan.copy(alpha = 0.28f),
                                    Color(0xFF0A0F1F)
                                )
                            )
                        )
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.16f),
                                Color.Black.copy(alpha = 0.42f),
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            Surface(
                shape = CircleShape,
                color = EmeraldPulse.copy(alpha = 0.90f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.Black,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when {
                    matched != null -> {
                        GameIconImage(
                            game = matched,
                            size = 44.dp,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    entry.iconUrl.isNotBlank() -> {
                        GameIconUrlAvatar(
                            gameTitle = englishTitle,
                            iconUrl = entry.iconUrl,
                            size = 44.dp,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.surfaceCard),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SportsEsports,
                                contentDescription = englishTitle,
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = englishTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.84f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = EmeraldPulse
                ) {
                    Text(
                        text = ctaText,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.Black,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreGameGridTile(
    label: String,
    game: GameDossier?,
    fallbackIconUrl: String,
    @Suppress("UNUSED_PARAMETER") packageCount: Int,
    @Suppress("UNUSED_PARAMETER") showPackageBadge: Boolean = true,
    @Suppress("UNUSED_PARAMETER") isFeatured: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ZavioTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            when {
                game != null -> {
                    GameIconImage(
                        game = game,
                        size = 62.dp,
                        shape = RoundedCornerShape(16.dp)
                    )
                }
                fallbackIconUrl.isNotBlank() -> {
                    GameIconUrlAvatar(
                        gameTitle = label,
                        iconUrl = fallbackIconUrl,
                        size = 62.dp,
                        shape = RoundedCornerShape(16.dp)
                    )
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(palette.surfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = label,
                            tint = ElectricCyan,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                lineHeight = 15.sp
            ),
            color = palette.textPrimary,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StoreFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = ZavioTheme.colors
    val bg by animateColorAsState(
        targetValue = if (selected) palette.selectedChipBg else palette.surfaceElevated,
        label = "store_filter_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) palette.onSelectedChip else palette.textSecondary,
        label = "store_filter_fg"
    )
    Surface(
        shape = CircleShape,
        color = bg,
        border = if (selected) null else BorderStroke(0.75.dp, palette.borderDim),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = fg,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun StoreOfferCard(
    item: StoreItem,
    matchedGame: GameDossier?,
    categorySpecs: List<StoreCategorySpec>,
    isDeveloper: Boolean,
    onOrderClick: () -> Unit,
    onToggleStockClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val specLabel = remember(item.category, categorySpecs, strings.isArabic) {
        categorySpecs.firstOrNull { it.id == item.category }?.let { resolveCategoryLabel(it, strings.isArabic) }
    }
    val (catLabel, catIcon, catColor) = when (item.category) {
        "MEMBERSHIP" -> Triple(specLabel ?: strings.storeCatMembership, Icons.Rounded.Loyalty, CyberViolet)
        "CLUB" -> Triple(specLabel ?: strings.storeCatClub, Icons.Rounded.WorkspacePremium, SunsetAmber)
        "GAME_ACCOUNT" -> Triple(specLabel ?: strings.storeCatAccount, Icons.Rounded.Key, CyberViolet)
        "GIFT_CARD" -> Triple(specLabel ?: strings.storeCatGiftCard, Icons.Rounded.CardGiftcard, SunsetAmber)
        "SERVICE" -> Triple(specLabel ?: strings.storeCatService, Icons.Rounded.Bolt, ElectricCyan)
        "TOP_UP" -> Triple(specLabel ?: strings.storeCatTopUp, Icons.Rounded.ShoppingBag, EmeraldPulse)
        else -> Triple(specLabel ?: item.category, Icons.Rounded.Category, ElectricCyan)
    }
    val resolvedIconUrl = matchedGame?.iconUrl?.ifBlank { item.gameIconUrl } ?: item.gameIconUrl

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = palette.surfaceCard,
        border = BorderStroke(
            0.75.dp,
            if (item.inStock) palette.borderDim else NeonRose.copy(alpha = 0.25f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when {
                    matchedGame != null -> {
                        GameIconImage(
                            game = matchedGame,
                            size = 60.dp,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                    resolvedIconUrl.isNotBlank() -> {
                        GameIconUrlAvatar(
                            gameTitle = item.gameTitle,
                            iconUrl = resolvedIconUrl,
                            size = 60.dp,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(catColor.copy(alpha = 0.14f))
                                .border(0.75.dp, catColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = catIcon,
                                contentDescription = catLabel,
                                tint = catColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.gameTitle,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = ElectricCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (item.accountProvider.isNotBlank()) {
                            Text("•", color = palette.textSecondary, style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = item.accountProvider,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldPulse.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = item.priceText,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = EmeraldPulse,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            if (item.description.isNotBlank()) {
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(thickness = 0.5.dp, color = palette.borderDim)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = catColor.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = catIcon,
                            contentDescription = null,
                            tint = catColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = catLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textPrimary
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                if (isDeveloper) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = strings.editDeveloperStore,
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = strings.removeFromFavorites,
                            tint = NeonRose,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // For Developer: show Stock Toggle pill instead of illogical "Order Now"
                    val stockColor = if (item.inStock) EmeraldPulse else NeonRose
                    Surface(
                        shape = CircleShape,
                        color = stockColor.copy(alpha = 0.16f),
                        border = BorderStroke(0.75.dp, stockColor.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onToggleStockClick)
                            .testTag("toggle_store_stock_${item.id}")
                    ) {
                        Text(
                            text = if (item.inStock) strings.inStockBadge else strings.outOfStockBadge,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = stockColor,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                } else {
                    Surface(
                        shape = CircleShape,
                        color = if (item.inStock) EmeraldPulse else palette.disabledBg,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(enabled = item.inStock, onClick = onOrderClick)
                            .testTag("order_store_item_${item.id}")
                    ) {
                        Text(
                            text = if (item.inStock) strings.orderNowBtn else strings.outOfStockBadge,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (item.inStock) Color.White else palette.textSecondary,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreGroupedActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    badgeText: String? = null,
    badgeColor: Color = EmeraldPulse,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ZavioTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!badgeText.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = badgeColor.copy(alpha = 0.22f)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

internal fun matchGameForStoreItem(
    gameTitle: String,
    games: List<GameDossier>
): GameDossier? {
    val q = gameTitle.trim().lowercase()
    if (q.isBlank()) return null
    return games.firstOrNull { g ->
        g.title.equals(q, ignoreCase = true) ||
            g.title.lowercase().contains(q) ||
            q.contains(g.title.lowercase())
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun StoreOfferEditorSheet(
    initial: StoreItem?,
    categories: List<StoreCategorySpec>,
    defaultGameTitle: String = "",
    defaultCategory: String? = null,
    onResolveGameIcon: (String, (ResolvedGameIcon) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        gameTitle: String,
        gameIconUrl: String,
        category: String,
        priceText: String,
        description: String,
        accountProvider: String,
        inStock: Boolean
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var gameTitle by remember {
        mutableStateOf(initial?.gameTitle?.ifBlank { defaultGameTitle } ?: defaultGameTitle)
    }
    var resolvedIcon by remember {
        mutableStateOf(
            if (initial != null && initial.gameIconUrl.isNotBlank()) {
                ResolvedGameIcon(
                    gameId = "",
                    canonicalTitle = initial.gameTitle,
                    iconUrl = initial.gameIconUrl
                )
            } else {
                null
            }
        )
    }
    var isResolvingIcon by remember { mutableStateOf(false) }
    var category by remember {
        mutableStateOf(initial?.category ?: defaultCategory ?: categories.firstOrNull()?.id ?: "TOP_UP")
    }
    var priceText by remember { mutableStateOf(initial?.priceText.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var accountProvider by remember { mutableStateOf(initial?.accountProvider.orEmpty()) }
    var inStock by remember { mutableStateOf(initial?.inStock ?: true) }

    LaunchedEffect(gameTitle) {
        val clean = gameTitle.trim()
        if (clean.length < 3) {
            resolvedIcon = null
            isResolvingIcon = false
            return@LaunchedEffect
        }
        delay(450L)
        isResolvingIcon = true
        onResolveGameIcon(clean) { result ->
            resolvedIcon = result
            isResolvingIcon = false
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EmeraldPulse,
        unfocusedBorderColor = palette.borderDim,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        focusedLabelColor = EmeraldPulse,
        unfocusedLabelColor = palette.textSecondary,
        focusedContainerColor = palette.surfaceElevated,
        unfocusedContainerColor = palette.surfaceElevated
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.surface,
        contentColor = palette.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.addStoreOffer,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary
            )

            Text(
                text = strings.storePackagePresetLabel,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { spec ->
                    GlassPill(
                        text = resolveCategoryLabel(spec, strings.isArabic),
                        selected = category == spec.id,
                        accentColor = EmeraldPulse,
                        onClick = { category = spec.id }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(strings.storeOfferTitleHint) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = gameTitle,
                onValueChange = { gameTitle = it },
                label = { Text(strings.ticketGameHint) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (isResolvingIcon || resolvedIcon != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CyberViolet.copy(alpha = 0.12f),
                    border = BorderStroke(0.75.dp, CyberViolet.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isResolvingIcon) {
                            CircularProgressIndicator(
                                color = CyberViolet,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = strings.resolvingGameIcon,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        } else if (resolvedIcon != null) {
                            GameIconUrlAvatar(
                                gameTitle = resolvedIcon?.canonicalTitle ?: gameTitle,
                                iconUrl = resolvedIcon?.iconUrl.orEmpty(),
                                size = 40.dp,
                                shape = RoundedCornerShape(11.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = resolvedIcon?.canonicalTitle ?: gameTitle,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = strings.autoIconMatchedLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberViolet
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text(strings.storeOfferPriceHint) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = accountProvider,
                onValueChange = { accountProvider = it },
                label = { Text(strings.storeOfferProviderHint) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(strings.storeOfferDescHint) },
                minLines = 2,
                maxLines = 4,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (strings.isArabic) "متوفر حالياً" else "Available in Stock",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Switch(checked = inStock, onCheckedChange = { inStock = it })
            }

            GlassPrimaryButton(
                text = if (initial != null) strings.saveChangesBtn else strings.addStoreOffer,
                icon = Icons.Rounded.Verified,
                accentGradient = listOf(EmeraldPulse, EmeraldPulse),
                enabled = title.isNotBlank() && gameTitle.isNotBlank() && priceText.isNotBlank(),
                onClick = {
                    val canonicalGame = resolvedIcon?.canonicalTitle?.ifBlank { gameTitle } ?: gameTitle
                    val iconUrl = resolvedIcon?.iconUrl.orEmpty()
                    onSave(title, canonicalGame, iconUrl, category, priceText, description, accountProvider, inStock)
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ManageStoreSectionsSheet(
    initialCategories: List<StoreCategorySpec>,
    onDismiss: () -> Unit,
    onSave: (List<StoreCategorySpec>) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val draftList = remember(initialCategories) {
        mutableStateListOf<StoreCategorySpec>().apply { addAll(initialCategories) }
    }
    var newLabelAr by remember { mutableStateOf("") }
    var newLabelEn by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyberViolet,
        unfocusedBorderColor = palette.borderDim,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        focusedLabelColor = CyberViolet,
        unfocusedLabelColor = palette.textSecondary,
        focusedContainerColor = palette.surfaceElevated,
        unfocusedContainerColor = palette.surfaceElevated
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.surface,
        contentColor = palette.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.storeManageSectionsTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = {
                        draftList.clear()
                        draftList.addAll(defaultStoreCategorySpecs())
                    }
                ) {
                    Text(strings.resetFilterBtn, color = ElectricCyan)
                }
            }

            draftList.forEachIndexed { idx, spec ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceElevated,
                    border = BorderStroke(0.75.dp, palette.borderDim),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Category,
                            contentDescription = null,
                            tint = CyberViolet,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = resolveCategoryLabel(spec, strings.isArabic),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = "${spec.labelEn.ifBlank { spec.id }} • ${spec.id}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                        if (draftList.size > 1) {
                            IconButton(
                                onClick = { draftList.removeAt(idx) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = strings.confirmDeleteBtn,
                                    tint = NeonRose
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = palette.borderDim.copy(alpha = 0.6f))

            OutlinedTextField(
                value = newLabelAr,
                onValueChange = { newLabelAr = it },
                label = { Text(strings.sectionNameArHint) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_section_ar_input")
            )
            OutlinedTextField(
                value = newLabelEn,
                onValueChange = { newLabelEn = it },
                label = { Text(strings.sectionNameEnHint) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            GlassPill(
                text = strings.addCustomSectionBtn,
                icon = Icons.Rounded.Add,
                accentColor = CyberViolet,
                selected = newLabelAr.isNotBlank() || newLabelEn.isNotBlank(),
                onClick = {
                    val ar = newLabelAr.trim()
                    val en = newLabelEn.trim()
                    if (ar.isNotBlank() || en.isNotBlank()) {
                        val slugSource = en.ifBlank { "SEC_${System.currentTimeMillis() % 100000}" }
                        var candidateId = slugSource.uppercase()
                            .replace(Regex("[^A-Z0-9]+"), "_")
                            .trim('_')
                            .ifBlank { "SEC_${System.currentTimeMillis() % 100000}" }
                            .take(40)
                        if (draftList.any { it.id == candidateId }) {
                            candidateId = "${candidateId.take(30)}_${draftList.size + 1}"
                        }
                        draftList.add(
                            StoreCategorySpec(
                                id = candidateId,
                                labelAr = ar.ifBlank { en },
                                labelEn = en.ifBlank { ar }
                            )
                        )
                        newLabelAr = ""
                        newLabelEn = ""
                    }
                }
            )

            GlassPrimaryButton(
                text = strings.saveChangesBtn,
                icon = Icons.Rounded.Verified,
                accentGradient = listOf(CyberViolet, ElectricCyan),
                enabled = draftList.isNotEmpty() && !isSaving,
                onClick = {
                    isSaving = true
                    onSave(draftList.toList())
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_store_sections_btn")
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StoreOrderConfirmSheet(
    item: StoreItem,
    savedRechargeData: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    var playerIdNote by remember { mutableStateOf("") }
    val trimmedSaved = savedRechargeData.trim()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.surface,
        contentColor = palette.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary
            )
            Text(
                text = "${item.gameTitle} • ${item.priceText}",
                style = MaterialTheme.typography.titleMedium,
                color = EmeraldPulse
            )
            if (trimmedSaved.isNotEmpty() && playerIdNote != trimmedSaved) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ElectricCyan.copy(alpha = 0.12f),
                    border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = strings.useSavedRechargePrompt,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = trimmedSaved,
                                style = MaterialTheme.typography.bodySmall,
                                color = ElectricCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = ElectricCyan,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { playerIdNote = trimmedSaved }
                                .testTag("use_saved_recharge_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = strings.useSavedBtn,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
            OutlinedTextField(
                value = playerIdNote,
                onValueChange = { playerIdNote = it },
                label = { Text(strings.enterPlayerIdHint) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPulse,
                    unfocusedBorderColor = palette.borderDim,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedContainerColor = palette.surfaceElevated,
                    unfocusedContainerColor = palette.surfaceElevated
                ),
                modifier = Modifier.fillMaxWidth()
            )
            GlassPrimaryButton(
                text = strings.submitOrderBtn,
                icon = Icons.AutoMirrored.Rounded.Chat,
                accentGradient = listOf(EmeraldPulse, EmeraldPulse),
                onClick = { onConfirm(playerIdNote) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

/**
 * Developer & Official Accounts Settings — strictly isolated from Store settings.
 * Edits ONLY Developer name, WhatsApp, official social links, and developer support (InstaPay).
 */
@Composable
fun DeveloperStoreSettingsScreen(
    developerConfig: DeveloperConfig?,
    isSaving: Boolean = false,
    onSaveDeveloperOnly: (
        devName: String,
        whatsapp: String,
        facebookUrl: String,
        instagramUrl: String,
        tiktokUrl: String,
        twitterUrl: String,
        instapayUrl: String
    ) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val isAr = strings.isArabic

    var devName by remember(developerConfig, isAr) {
        mutableStateOf(developerConfig.resolvedDeveloperName(isAr))
    }
    var whatsapp by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedWhatsappNumber())
    }
    var facebookUrl by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedFacebookUrl())
    }
    var instagramUrl by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedInstagramUrl())
    }
    var tiktokUrl by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedTiktokUrl())
    }
    var twitterUrl by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedTwitterUrl())
    }
    var instapayUrl by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedInstapayUrl())
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ElectricCyan,
        unfocusedBorderColor = palette.borderDim,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        focusedLabelColor = ElectricCyan,
        unfocusedLabelColor = palette.textSecondary,
        focusedContainerColor = palette.surfaceElevated,
        unfocusedContainerColor = palette.surfaceElevated
    )

    Column(modifier = Modifier.fillMaxSize()) {
        GlassPageHeader(
            title = if (isAr) "إعدادات المطور والحسابات الرسمية" else "Developer & Official Accounts",
            subtitle = if (isAr) "بيانات المطور وروابط التواصل والدعم فقط" else "Developer identity & official links only",
            onBack = onBack,
            backContentDescription = strings.backLabel
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .border(
                            1.5.dp,
                            Brush.linearGradient(listOf(SunsetAmber, NeonRose, CyberViolet)),
                            CircleShape
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_developer_avatar),
                        contentDescription = devName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(1.08f)
                    )
                }
                Column {
                    Text(
                        text = devName,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = strings.accountRoleDeveloper,
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = palette.surfaceCard,
                border = BorderStroke(0.75.dp, palette.borderDim)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = devName,
                        onValueChange = { devName = it; validationError = null },
                        label = { Text(strings.accountRoleDeveloper) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = whatsapp,
                        onValueChange = { whatsapp = it; validationError = null },
                        label = { Text(strings.devWhatsappLabel) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = facebookUrl,
                        onValueChange = { facebookUrl = it },
                        label = { Text(strings.devFacebookLabel) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = instagramUrl,
                        onValueChange = { instagramUrl = it },
                        label = { Text(strings.devInstagramLabel) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tiktokUrl,
                        onValueChange = { tiktokUrl = it },
                        label = { Text(if (isAr) "رابط حساب تيك توك (TikTok)" else "TikTok URL") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = twitterUrl,
                        onValueChange = { twitterUrl = it },
                        label = { Text(if (isAr) "رابط حساب إكس / تويتر (X)" else "X (Twitter) URL") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = instapayUrl,
                        onValueChange = { instapayUrl = it },
                        label = { Text(strings.devInstapayLabel) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (!validationError.isNullOrBlank()) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonRose,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            GlassPrimaryButton(
                text = if (isSaving) {
                    if (isAr) "جارٍ حفظ بيانات المطور..." else "Saving developer settings..."
                } else {
                    if (isAr) "حفظ إعدادات المطور" else "Save Developer Settings"
                },
                icon = Icons.Rounded.Verified,
                enabled = !isSaving,
                onClick = {
                    when {
                        devName.trim().isEmpty() -> validationError = strings.devNameValidationError
                        whatsapp.trim().length < 4 -> validationError = strings.devWhatsappValidationError
                        else -> {
                            validationError = null
                            onSaveDeveloperOnly(
                                devName,
                                whatsapp,
                                facebookUrl,
                                instagramUrl,
                                tiktokUrl,
                                twitterUrl,
                                instapayUrl
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_dev_store_settings_btn")
            )
        }
    }
}
