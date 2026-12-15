package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Key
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.StoreItem
import com.example.data.model.resolvedDeveloperName
import com.example.data.model.resolvedFacebookUrl
import com.example.data.model.resolvedInstagramUrl
import com.example.data.model.resolvedInstapayUrl
import com.example.data.model.resolvedStoreSubtitle
import com.example.data.model.resolvedStoreTitle
import com.example.data.model.resolvedStoreUrl
import com.example.data.model.resolvedWhatsappNumber
import com.example.i18n.LocalAppStrings
import com.example.ui.components.GameIconImage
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreAndSupportScreen(
    @Suppress("UNUSED_PARAMETER") developerConfig: DeveloperConfig?,
    storeItemsState: DataState<List<StoreItem>>,
    allGames: List<GameDossier> = GlobalGamesCatalog.games,
    isDeveloper: Boolean,
    unreadInboxCount: Int,
    onSaveStoreItem: (
        itemId: String?,
        title: String,
        gameTitle: String,
        category: String,
        priceText: String,
        description: String,
        accountProvider: String,
        inStock: Boolean,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteStoreItem: (String) -> Unit,
    onPlaceOrder: (StoreItem, String) -> Unit,
    onGetSavedRechargeData: (String) -> String = { "" },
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
    var orderingItem by remember { mutableStateOf<StoreItem?>(null) }

    val storeItems = (storeItemsState as? DataState.Success)?.data.orEmpty()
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
        val entries = mutableListOf<Pair<String, GameDossier?>>()
        storeItems.map { it.gameTitle.trim() }.filter { it.isNotBlank() }.forEach { title ->
            val key = title.lowercase()
            if (seenNorm.add(key)) {
                entries += title to matchGameForStoreItem(title, allGames)
            }
        }
        defaultTopUpTitles.forEach { title ->
            val key = title.lowercase()
            val alreadyCovered = seenNorm.any { it.contains(key) || key.contains(it) }
            if (!alreadyCovered && seenNorm.add(key)) {
                entries += title to matchGameForStoreItem(title, allGames)
            }
        }
        entries
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Clean Store Header ("المتجر" / "Store" only — no Alord Store banner)
            item {
                GlassPageHeader(
                    title = strings.inAppStoreTitle,
                    subtitle = strings.inAppStoreSubtitle,
                    trailingContent = {
                        if (isDeveloper) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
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
            }

            // 2. Scrollable Recharge Game Icons Strip (fills freed top space cleanly)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.rechargeGamesHeader,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "recharge_all") {
                            RechargeGameIconTile(
                                label = strings.filterAll,
                                game = null,
                                selected = selectedGameTitle == null,
                                onClick = { selectedGameTitle = null }
                            )
                        }
                        items(rechargeGameEntries, key = { it.first.lowercase() }) { (title, matched) ->
                            val isSelected = selectedGameTitle?.equals(title, ignoreCase = true) == true
                            val displayName = if (strings.isArabic && matched != null) {
                                matched.titleAr
                            } else {
                                matched?.title ?: title
                            }
                            RechargeGameIconTile(
                                label = displayName,
                                game = matched,
                                selected = isSelected,
                                onClick = {
                                    selectedGameTitle = if (isSelected) null else title
                                }
                            )
                        }
                    }
                }
            }

            // 3. Category Filter Strip (includes Clubs & Passes)
            item {
                val categories = listOf(
                    null to strings.filterAll,
                    "TOP_UP" to strings.storeCatTopUp,
                    "CLUB" to strings.storeCatClub,
                    "GAME_ACCOUNT" to strings.storeCatAccount,
                    "GIFT_CARD" to strings.storeCatGiftCard,
                    "SERVICE" to strings.storeCatService
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories, key = { it.first ?: "ALL" }) { (code, label) ->
                        StoreFilterChip(
                            label = label,
                            selected = selectedCategory == code,
                            onClick = { selectedCategory = code }
                        )
                    }
                }
            }

            // 4. Offers Feed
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
                    val filtered = storeItemsState.data.filter { item ->
                        val catMatch = selectedCategory == null || item.category == selectedCategory
                        val gameFilter = selectedGameTitle
                        val gameMatch = gameFilter == null ||
                            item.gameTitle.equals(gameFilter, ignoreCase = true) ||
                            item.gameTitle.contains(gameFilter, ignoreCase = true) ||
                            gameFilter.contains(item.gameTitle, ignoreCase = true)
                        catMatch && gameMatch
                    }

                    if (filtered.isEmpty()) {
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
                                        text = if (selectedCategory != null || selectedGameTitle != null) {
                                            strings.emptyFilterTitle
                                        } else {
                                            strings.noStoreOffersYet
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    if (selectedCategory != null || selectedGameTitle != null) {
                                        GlassPrimaryButton(
                                            text = strings.resetFilterBtn,
                                            accentGradient = listOf(ElectricCyan, ElectricCyan),
                                            onClick = {
                                                selectedCategory = null
                                                selectedGameTitle = null
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    if (isDeveloper) {
                                        GlassPrimaryButton(
                                            text = strings.addStoreOffer,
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
                        items(filtered, key = { it.id }) { item ->
                            val matchedGame = remember(item.gameTitle, allGames) {
                                matchGameForStoreItem(item.gameTitle, allGames)
                            }
                            StoreOfferCard(
                                item = item,
                                matchedGame = matchedGame,
                                isDeveloper = isDeveloper,
                                onOrderClick = { orderingItem = item },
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

            // 5. Developer Admin Console (Developer Only — NOT shown to regular players)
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

        // Compact Floating Side Pill for Owner Chat ("محادثات مع المالك")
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

    if (showAddOfferSheet) {
        StoreOfferEditorSheet(
            initial = editingOffer,
            onDismiss = { showAddOfferSheet = false },
            onSave = { title, game, cat, price, desc, provider, stock ->
                onSaveStoreItem(editingOffer?.id, title, game, cat, price, desc, provider, stock) {
                    showAddOfferSheet = false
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

@Composable
private fun RechargeGameIconTile(
    label: String,
    game: GameDossier?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = ZavioTheme.colors
    val borderColor by animateColorAsState(
        targetValue = if (selected) EmeraldPulse else palette.borderDim,
        label = "recharge_tile_border"
    )
    Column(
        modifier = Modifier
            .width(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (selected) EmeraldPulse.copy(alpha = 0.16f) else palette.surfaceCard,
            border = BorderStroke(if (selected) 1.6.dp else 0.75.dp, borderColor),
            modifier = Modifier.size(52.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (game != null) {
                    GameIconImage(
                        game = game,
                        size = 48.dp,
                        shape = RoundedCornerShape(14.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (selected) Icons.Rounded.Apps else Icons.Rounded.SportsEsports,
                        contentDescription = label,
                        tint = if (selected) EmeraldPulse else ElectricCyan,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) EmeraldPulse else palette.textSecondary,
            maxLines = 1,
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
    isDeveloper: Boolean,
    onOrderClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val (catLabel, catIcon, catColor) = when (item.category) {
        "CLUB" -> Triple(strings.storeCatClub, Icons.Rounded.WorkspacePremium, SunsetAmber)
        "GAME_ACCOUNT" -> Triple(strings.storeCatAccount, Icons.Rounded.Key, CyberViolet)
        "GIFT_CARD" -> Triple(strings.storeCatGiftCard, Icons.Rounded.CardGiftcard, SunsetAmber)
        "SERVICE" -> Triple(strings.storeCatService, Icons.Rounded.Bolt, ElectricCyan)
        else -> Triple(strings.storeCatTopUp, Icons.Rounded.ShoppingBag, EmeraldPulse)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = palette.surfaceCard,
        border = BorderStroke(0.75.dp, palette.borderDim)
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
                if (matchedGame != null) {
                    GameIconImage(
                        game = matchedGame,
                        size = 58.dp,
                        shape = RoundedCornerShape(16.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(catColor.copy(alpha = 0.14f))
                            .border(0.75.dp, catColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = catIcon,
                            contentDescription = catLabel,
                            tint = catColor,
                            modifier = Modifier.size(26.dp)
                        )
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
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldPulse.copy(alpha = 0.14f),
                    border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = item.priceText,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = EmeraldPulse,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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
                }

                Surface(
                    shape = CircleShape,
                    color = if (item.inStock) EmeraldPulse else palette.disabledBg,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(enabled = item.inStock, onClick = onOrderClick)
                ) {
                    Text(
                        text = strings.orderNowBtn,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (item.inStock) Color.White else palette.textSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                    )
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
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        gameTitle: String,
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
    var gameTitle by remember { mutableStateOf(initial?.gameTitle.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category ?: "TOP_UP") }
    var priceText by remember { mutableStateOf(initial?.priceText.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var accountProvider by remember { mutableStateOf(initial?.accountProvider.orEmpty()) }
    var inStock by remember { mutableStateOf(initial?.inStock ?: true) }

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

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "TOP_UP" to strings.storeCatTopUp,
                    "CLUB" to strings.storeCatClub,
                    "GAME_ACCOUNT" to strings.storeCatAccount,
                    "GIFT_CARD" to strings.storeCatGiftCard,
                    "SERVICE" to strings.storeCatService
                ).forEach { (code, label) ->
                    GlassPill(
                        text = label,
                        selected = category == code,
                        accentColor = EmeraldPulse,
                        onClick = { category = code }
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
                text = strings.saveAndEnterConsole,
                icon = Icons.Rounded.Verified,
                accentGradient = listOf(EmeraldPulse, EmeraldPulse),
                enabled = title.isNotBlank() && gameTitle.isNotBlank() && priceText.isNotBlank(),
                onClick = { onSave(title, gameTitle, category, priceText, description, accountProvider, inStock) },
                modifier = Modifier.fillMaxWidth()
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
                        onValueChange = { devName = it },
                        label = { Text(strings.accountRoleDeveloper) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = storeTitle,
                        onValueChange = { storeTitle = it },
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
                        onValueChange = { whatsapp = it },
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

            GlassPrimaryButton(
                text = strings.saveAndEnterConsole,
                icon = Icons.Rounded.Verified,
                onClick = {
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
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
