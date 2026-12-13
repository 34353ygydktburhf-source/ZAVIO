package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.util.DeviceAnalyzer

@OptIn(ExperimentalMaterial3Api::class)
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
        category: String,
        priceText: String,
        description: String,
        accountProvider: String,
        inStock: Boolean,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteStoreItem: (String) -> Unit,
    onPlaceOrder: (StoreItem, String) -> Unit,
    onOpenMySupportChats: () -> Unit,
    onOpenNewTicket: () -> Unit,
    onOpenDeveloperInbox: () -> Unit,
    onOpenDeveloperSettings: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val devName = developerConfig.resolvedDeveloperName(strings.isArabic)
    val storeTitle = developerConfig.resolvedStoreTitle()
    val storeSubtitle = developerConfig.resolvedStoreSubtitle()
    val whatsapp = developerConfig.resolvedWhatsappNumber()
    val facebookUrl = developerConfig.resolvedFacebookUrl()
    val instagramUrl = developerConfig.resolvedInstagramUrl()
    val instapayUrl = developerConfig.resolvedInstapayUrl()

    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var editingOffer by remember { mutableStateOf<StoreItem?>(null) }
    var showAddOfferSheet by remember { mutableStateOf(false) }
    var orderingItem by remember { mutableStateOf<StoreItem?>(null) }
    var devCardExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 118.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Clean Store Header
        item {
            GlassPageHeader(
                title = storeTitle,
                subtitle = strings.inAppStoreSubtitle,
                trailingContent = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.75.dp, palette.borderDim),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("my_support_chats_button")
                        ) {
                            IconButton(onClick = onOpenMySupportChats) {
                                Icon(
                                    imageVector = Icons.Rounded.Forum,
                                    contentDescription = strings.supportTicketsTitle,
                                    tint = ElectricCyan
                                )
                            }
                        }
                        if (isDeveloper) {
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

        // 2. Editorial Storefront Hero Banner (keeps crisp light overlay text over dark promo art)
        item {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(0.75.dp, palette.borderDim, RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_store_promo),
                    contentDescription = storeTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x4D09090C),
                                    Color(0xD909090C),
                                    Color(0xF50E1018)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .border(
                                    1.2.dp,
                                    Brush.linearGradient(listOf(EmeraldPulse, ElectricCyan)),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = devName,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = strings.accountRoleDeveloper,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = strings.developerProfileTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD1D5DB)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = EmeraldPulse.copy(alpha = 0.24f),
                            border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storefront,
                                    contentDescription = null,
                                    tint = EmeraldPulse,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = strings.tabStoreSupport,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = storeTitle,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = storeSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD1D5DB),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            shape = CircleShape,
                            color = ElectricCyan,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onOpenNewTicket)
                                .testTag("new_support_ticket_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Chat,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (strings.isArabic) "تواصل" else "Support",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Category Filter Strip
        item {
            val categories = listOf(
                null to strings.filterAll,
                "TOP_UP" to strings.storeCatTopUp,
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
                val filtered = if (selectedCategory == null) {
                    storeItemsState.data
                } else {
                    storeItemsState.data.filter { it.category == selectedCategory }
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
                                    text = strings.noStoreOffersYet,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary
                                )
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

        // 5. Developer Console (Developer Only)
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

        // 6. Collapsible Official Developer Card (Banner + Avatar + Name ONLY until clicked)
        item {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.75.dp, palette.borderDim)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(98.dp)
                                .clickable { devCardExpanded = !devCardExpanded }
                                .testTag("store_dev_collapsible_header")
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_dev_banner),
                                contentDescription = devName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xDA0A0C14),
                                                Color(0x9E0A0C14),
                                                Color(0xCC0A0C14)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .border(
                                            1.8.dp,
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

                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = devName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = strings.accountRoleDeveloper,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Icon(
                                    imageVector = if (devCardExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = devCardExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(thickness = 0.5.dp, color = palette.borderDim)
                                StoreGroupedActionRow(
                                    icon = Icons.Rounded.BugReport,
                                    iconTint = ElectricCyan,
                                    title = strings.messageDeveloperInApp,
                                    onClick = onOpenNewTicket
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 54.dp),
                                    thickness = 0.5.dp,
                                    color = palette.borderDim
                                )
                                StoreGroupedActionRow(
                                    icon = Icons.Rounded.Forum,
                                    iconTint = ElectricCyan,
                                    title = strings.supportTicketsTitle,
                                    onClick = onOpenMySupportChats
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 54.dp),
                                    thickness = 0.5.dp,
                                    color = palette.borderDim
                                )
                                StoreGroupedActionRow(
                                    icon = Icons.Rounded.Chat,
                                    iconTint = EmeraldPulse,
                                    title = strings.chatOnWhatsapp,
                                    onClick = {
                                        val prefill = if (strings.isArabic) {
                                            "مرحباً، أتواصل معك من تطبيق زافيو (ZAVIO) بخصوص:"
                                        } else {
                                            "Hello! Reaching out from ZAVIO regarding:"
                                        }
                                        DeviceAnalyzer.openWhatsAppChat(context, whatsapp, prefill)
                                    },
                                    modifier = Modifier.testTag("whatsapp_chat_button")
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 54.dp),
                                    thickness = 0.5.dp,
                                    color = palette.borderDim
                                )
                                StoreGroupedActionRow(
                                    icon = Icons.Rounded.Public,
                                    iconTint = Color(0xFF4C8DFF),
                                    title = strings.facebookLabel,
                                    onClick = { DeviceAnalyzer.openExternalUrl(context, facebookUrl) },
                                    modifier = Modifier.testTag("facebook_link_button")
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 54.dp),
                                    thickness = 0.5.dp,
                                    color = palette.borderDim
                                )
                                StoreGroupedActionRow(
                                    icon = Icons.Rounded.CameraAlt,
                                    iconTint = NeonRose,
                                    title = strings.instagramLabel,
                                    onClick = { DeviceAnalyzer.openExternalUrl(context, instagramUrl) },
                                    modifier = Modifier.testTag("instagram_link_button")
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 54.dp),
                                    thickness = 0.5.dp,
                                    color = palette.borderDim
                                )
                                StoreGroupedActionRow(
                                    icon = Icons.Rounded.Favorite,
                                    iconTint = CyberViolet,
                                    title = strings.supportViaInstapay,
                                    badgeText = "InstaPay",
                                    badgeColor = CyberViolet,
                                    onClick = { DeviceAnalyzer.openExternalUrl(context, instapayUrl) },
                                    modifier = Modifier.testTag("instapay_support_button")
                                )
                            }
                        }
                    }
                }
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
        StoreOrderConfirmSheet(
            item = itemToOrder,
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
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    var playerIdNote by remember { mutableStateOf("") }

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
