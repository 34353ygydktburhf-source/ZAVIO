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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Loyalty
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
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

    val context = LocalContext.current
    val storeItems = (storeItemsState as? DataState.Success)?.data.orEmpty()
    val categorySpecs = remember(developerConfig) { developerConfig.resolvedStoreCategories() }
    val storeBrandTitle = developerConfig.resolvedStoreTitle()
    val storeBrandSubtitle = developerConfig.resolvedStoreSubtitle()
    val storeUrl = developerConfig.resolvedStoreUrl()
    val whatsappNumber = developerConfig.resolvedWhatsappNumber()

    val rechargeGameEntries = remember(storeItems, allGames) {
        val defaultTopUpTitles = listOf(
            "PUBG Mobile",
            "Free Fire",
            "Valorant",
            "Call of Duty: Mobile",
            "Genshin Impact",
            "Mobile Legends: Bang Bang",
            "EA Sports FC Mobile",
            "Roblox"
        )
        val seenNorm = mutableSetOf<String>()
        val entries = mutableListOf<Triple<String, GameDossier?, String>>()
        // First add games referenced in active store offers
        storeItems.filter { it.gameTitle.isNotBlank() }.forEach { item ->
            val title = item.gameTitle.trim()
            val key = title.lowercase()
            if (seenNorm.add(key)) {
                val matched = matchGameForStoreItem(title, allGames)
                val iconUrl = matched?.iconUrl?.ifBlank { item.gameIconUrl } ?: item.gameIconUrl
                entries += Triple(title, matched, iconUrl)
            }
        }
        // Then add developer-added custom games & catalog icons
        allGames.take(18).forEach { game ->
            val key = game.title.trim().lowercase()
            val alreadyCovered = seenNorm.any { it.contains(key) || key.contains(it) }
            if (game.iconUrl.isNotBlank() && !alreadyCovered && seenNorm.add(key)) {
                entries += Triple(game.title, game, game.iconUrl)
            }
        }
        defaultTopUpTitles.forEach { title ->
            val key = title.lowercase()
            val alreadyCovered = seenNorm.any { it.contains(key) || key.contains(it) }
            if (!alreadyCovered && seenNorm.add(key)) {
                val matched = matchGameForStoreItem(title, allGames)
                entries += Triple(title, matched, matched?.iconUrl.orEmpty())
            }
        }
        entries
    }

    val activeGameTitle = selectedGameTitle

    Box(modifier = Modifier.fillMaxSize()) {
        if (activeGameTitle == null) {
            // STORE LANDING: Brand Trust Card + Clean 3-Column Game Icons Grid + Developer Console
            val density = LocalDensity.current
            var landingHeaderHeightPx by remember { mutableIntStateOf(0) }
            val landingTopPadding = if (landingHeaderHeightPx > 0) {
                with(density) { landingHeaderHeightPx.toDp() }
            } else {
                104.dp
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = landingTopPadding + 14.dp, bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Storefront Trust & Direct Links Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = palette.surfaceCard,
                        border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            EmeraldPulse.copy(alpha = 0.12f),
                                            ElectricCyan.copy(alpha = 0.06f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = EmeraldPulse.copy(alpha = 0.16f),
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Verified,
                                                contentDescription = null,
                                                tint = EmeraldPulse,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = storeBrandTitle,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = storeBrandSubtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (!isDeveloper) {
                                        GlassPill(
                                            text = strings.chatOnWhatsapp,
                                            icon = Icons.Rounded.Chat,
                                            accentColor = EmeraldPulse,
                                            selected = false,
                                            onClick = { DeviceAnalyzer.openWhatsAppChat(context, whatsappNumber, "") }
                                        )
                                    }
                                    if (storeUrl.isNotBlank()) {
                                        GlassPill(
                                            text = strings.visitOfficialStore,
                                            icon = Icons.Rounded.ShoppingBag,
                                            accentColor = ElectricCyan,
                                            selected = false,
                                            onClick = { DeviceAnalyzer.openExternalUrl(context, storeUrl) }
                                        )
                                    }
                                    if (isDeveloper) {
                                        GlassPill(
                                            text = strings.storeManageSectionsBtn,
                                            icon = Icons.Rounded.Category,
                                            accentColor = CyberViolet,
                                            selected = false,
                                            modifier = Modifier.testTag("store_manage_sections_btn"),
                                            onClick = { showManageSectionsSheet = true }
                                        )
                                        GlassPill(
                                            text = strings.editDeveloperStore,
                                            icon = Icons.Rounded.Edit,
                                            accentColor = SunsetAmber,
                                            selected = false,
                                            onClick = onOpenDeveloperSettings
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Game Icons Grid Header
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = strings.storeAllGamesSectionTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.textPrimary
                        )
                        Text(
                            text = strings.storeSelectGameSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }

                if (storeItemsState is DataState.Loading && storeItems.isEmpty()) {
                    item {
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

                // Clean 3-Column Game Icons Grid (chunked rows inside root LazyColumn)
                val gridRows = rechargeGameEntries.chunked(3)
                items(
                    items = gridRows,
                    key = { row -> row.joinToString("|") { it.first } }
                ) { rowEntries ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowEntries.forEach { (title, matched, iconUrl) ->
                            val displayName = if (strings.isArabic && matched != null) {
                                matched.titleAr
                            } else {
                                matched?.title ?: title
                            }
                            val packageCount = remember(storeItems, title, matched) {
                                storeItems.count { item -> matchesStoreGameTitle(item, title, matched) }
                            }
                            val tagSuffix = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                            StoreGameGridTile(
                                label = displayName,
                                game = matched,
                                fallbackIconUrl = iconUrl,
                                packageCount = packageCount,
                                onClick = {
                                    selectedCategory = null
                                    selectedGameTitle = title
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("store_game_tile_$tagSuffix")
                            )
                        }
                        repeat(3 - rowEntries.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                // Developer Admin Console (Developer Only — NOT shown to regular players)
                if (isDeveloper) {
                    item {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.welcomeDevBadge,
                                style = MaterialTheme.typography.labelLarge,
                                color = SunsetAmber,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = palette.surfaceCard,
                                border = BorderStroke(0.75.dp, palette.borderDim)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    StoreGroupedActionRow(
                                        icon = Icons.Rounded.Inbox,
                                        iconTint = SunsetAmber,
                                        title = strings.openDeveloperInbox,
                                        badgeText = if (unreadInboxCount > 0) unreadInboxCount.toString() else null,
                                        badgeColor = SunsetAmber,
                                        onClick = onOpenDeveloperInbox,
                                        modifier = Modifier.testTag("open_developer_inbox_button")
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 54.dp),
                                        thickness = 0.5.dp,
                                        color = palette.borderDim
                                    )
                                    StoreGroupedActionRow(
                                        icon = Icons.Rounded.AddCircleOutline,
                                        iconTint = CyberViolet,
                                        title = strings.addGameBtn,
                                        badgeText = "AI",
                                        badgeColor = CyberViolet,
                                        onClick = onOpenAddDeveloperGame
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 54.dp),
                                        thickness = 0.5.dp,
                                        color = palette.borderDim
                                    )
                                    StoreGroupedActionRow(
                                        icon = Icons.Rounded.Add,
                                        iconTint = EmeraldPulse,
                                        title = strings.addStoreOffer,
                                        badgeText = "+",
                                        badgeColor = EmeraldPulse,
                                        onClick = {
                                            editingOffer = null
                                            showAddOfferSheet = true
                                        }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 54.dp),
                                        thickness = 0.5.dp,
                                        color = palette.borderDim
                                    )
                                    StoreGroupedActionRow(
                                        icon = Icons.Rounded.Category,
                                        iconTint = CyberViolet,
                                        title = strings.storeManageSectionsTitle,
                                        onClick = { showManageSectionsSheet = true }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 54.dp),
                                        thickness = 0.5.dp,
                                        color = palette.borderDim
                                    )
                                    StoreGroupedActionRow(
                                        icon = Icons.Rounded.Edit,
                                        iconTint = ElectricCyan,
                                        title = strings.editDeveloperStore,
                                        onClick = onOpenDeveloperSettings
                                    )
                                }
                            }
                        }
                    }
                }
            }

            GlassPageHeader(
                title = strings.inAppStoreTitle,
                subtitle = storeBrandTitle.ifBlank { strings.inAppStoreSubtitle },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .onSizeChanged { landingHeaderHeightPx = it.height },
                trailingContent = {
                    if (isDeveloper) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = CyberViolet.copy(alpha = 0.16f),
                                border = BorderStroke(0.75.dp, CyberViolet.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("store_header_add_game_button")
                            ) {
                                IconButton(onClick = onOpenAddDeveloperGame) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddCircleOutline,
                                        contentDescription = strings.addGameBtn,
                                        tint = CyberViolet
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = SunsetAmber.copy(alpha = 0.14f),
                                border = BorderStroke(0.75.dp, SunsetAmber.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("store_header_dev_inbox_button")
                            ) {
                                IconButton(onClick = onOpenDeveloperInbox) {
                                    Icon(
                                        imageVector = Icons.Rounded.Inbox,
                                        contentDescription = strings.openDeveloperInbox,
                                        tint = SunsetAmber
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = EmeraldPulse.copy(alpha = 0.16f),
                                border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("add_store_offer_button")
                            ) {
                                IconButton(
                                    onClick = {
                                        editingOffer = null
                                        showAddOfferSheet = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = strings.addStoreOffer,
                                        tint = EmeraldPulse
                                    )
                                }
                            }
                        }
                    }
                }
            )
        } else {
            // DEDICATED GAME STORE SUB-PAGE: Banner + Icon + Title ONLY + Store Sections + Game Packages
            val activeEntry = remember(activeGameTitle, rechargeGameEntries) {
                rechargeGameEntries.firstOrNull { it.first.equals(activeGameTitle, ignoreCase = true) }
            }
            val matchedGame = activeEntry?.second ?: remember(activeGameTitle, allGames) {
                matchGameForStoreItem(activeGameTitle, allGames)
            }
            val fallbackIconUrl = activeEntry?.third.orEmpty()
            val displayGameTitle = if (strings.isArabic && matchedGame != null) {
                matchedGame.titleAr
            } else {
                matchedGame?.title ?: activeGameTitle
            }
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
                            items(filteredItems, key = { it.id }) { item ->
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

private fun matchesStoreGameTitle(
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
private fun StoreGameGridTile(
    label: String,
    game: GameDossier?,
    fallbackIconUrl: String,
    packageCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.surfaceCard,
        border = BorderStroke(
            0.75.dp,
            if (packageCount > 0) EmeraldPulse.copy(alpha = 0.35f) else palette.borderDim
        ),
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.surfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                when {
                    game != null -> {
                        GameIconImage(
                            game = game,
                            size = 64.dp,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                    fallbackIconUrl.isNotBlank() -> {
                        GameIconUrlAvatar(
                            gameTitle = label,
                            iconUrl = fallbackIconUrl,
                            size = 64.dp,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = label,
                            tint = ElectricCyan,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = CircleShape,
                color = if (packageCount > 0) EmeraldPulse.copy(alpha = 0.14f) else palette.surfaceElevated
            ) {
                Text(
                    text = strings.storePackagesCountLabel(packageCount),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (packageCount > 0) EmeraldPulse else palette.textSecondary,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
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

private fun matchGameForStoreItem(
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
private fun StoreOfferEditorSheet(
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
            if (!initial?.gameIconUrl.isNullOrBlank()) {
                ResolvedGameIcon(
                    gameId = "",
                    canonicalTitle = initial?.gameTitle.orEmpty(),
                    iconUrl = initial?.gameIconUrl.orEmpty()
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
private fun ManageStoreSectionsSheet(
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
                icon = Icons.Rounded.Chat,
                accentGradient = listOf(EmeraldPulse, EmeraldPulse),
                onClick = { onConfirm(playerIdNote) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
fun DeveloperStoreSettingsScreen(
    developerConfig: DeveloperConfig?,
    isSaving: Boolean = false,
    onSave: (
        devName: String,
        storeTitle: String,
        storeSubtitle: String,
        storeUrl: String,
        whatsapp: String,
        facebookUrl: String,
        instagramUrl: String,
        instapayUrl: String
    ) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    var devName by remember(developerConfig, strings.isArabic) {
        mutableStateOf(developerConfig.resolvedDeveloperName(strings.isArabic))
    }
    var storeTitle by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedStoreTitle())
    }
    var storeSubtitle by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedStoreSubtitle())
    }
    var storeUrl by remember(developerConfig) {
        mutableStateOf(developerConfig.resolvedStoreUrl())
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
            title = strings.editDeveloperStore,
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
                        value = storeTitle,
                        onValueChange = { storeTitle = it; validationError = null },
                        label = { Text(strings.devStoreTitleLabel) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = storeSubtitle,
                        onValueChange = { storeSubtitle = it },
                        label = { Text(strings.devStoreSubtitleLabel) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = storeUrl,
                        onValueChange = { storeUrl = it },
                        label = { Text(strings.devStoreUrlLabel) },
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
                    if (strings.isArabic) "جارٍ حفظ التعديلات..." else "Saving changes..."
                } else {
                    strings.saveChangesBtn
                },
                icon = Icons.Rounded.Verified,
                enabled = !isSaving,
                onClick = {
                    when {
                        devName.trim().isEmpty() -> validationError = strings.devNameValidationError
                        storeTitle.trim().isEmpty() -> validationError = strings.storeTitleValidationError
                        whatsapp.trim().length < 4 -> validationError = strings.devWhatsappValidationError
                        else -> {
                            validationError = null
                            onSave(
                                devName,
                                storeTitle,
                                storeSubtitle,
                                storeUrl,
                                whatsapp,
                                facebookUrl,
                                instagramUrl,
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
