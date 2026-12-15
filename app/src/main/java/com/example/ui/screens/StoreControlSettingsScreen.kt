package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DeveloperConfig
import com.example.data.model.StoreCategorySpec
import com.example.data.model.StoreItem
import com.example.data.model.resolvedStoreCategories
import com.example.data.model.resolvedStoreSubtitle
import com.example.data.model.resolvedStoreTitle
import com.example.data.model.resolvedStoreUrl
import com.example.data.repository.ResolvedGameIcon
import com.example.i18n.LocalAppStrings
import com.example.ui.components.GameIconUrlAvatar
import com.example.ui.components.GlassPageHeader
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.ui.viewmodel.DataState

/**
 * Dedicated Store Control Center — completely isolated from App & Developer settings.
 * Manages ONLY store identity (name/subtitle/link), store sections/categories, and store offers/stock.
 */
@Composable
fun StoreControlSettingsScreen(
    developerConfig: DeveloperConfig?,
    storeItemsState: DataState<List<StoreItem>>,
    isSaving: Boolean = false,
    onSaveStoreIdentity: (
        storeTitle: String,
        storeSubtitle: String,
        storeUrl: String,
        onDone: () -> Unit
    ) -> Unit,
    onSaveStoreCategories: (List<StoreCategorySpec>, () -> Unit) -> Unit,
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
    onToggleStoreItemStock: (StoreItem) -> Unit,
    onDeleteStoreItem: (String) -> Unit,
    onResolveGameIcon: (String, (ResolvedGameIcon) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val isAr = strings.isArabic

    val storeItems = (storeItemsState as? DataState.Success)?.data.orEmpty()
    val categorySpecs = remember(developerConfig) { developerConfig.resolvedStoreCategories() }
    val inStockCount = remember(storeItems) { storeItems.count { it.inStock } }

    var storeTitle by remember(developerConfig?.storeTitle) {
        mutableStateOf(developerConfig.resolvedStoreTitle())
    }
    var storeSubtitle by remember(developerConfig?.storeSubtitle) {
        mutableStateOf(developerConfig.resolvedStoreSubtitle())
    }
    var storeUrl by remember(developerConfig?.storeUrl) {
        mutableStateOf(developerConfig.resolvedStoreUrl())
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    var selectedFilterCategory by remember { mutableStateOf<String?>(null) }
    var editingOffer by remember { mutableStateOf<StoreItem?>(null) }
    var deletingOffer by remember { mutableStateOf<StoreItem?>(null) }
    var showOfferEditorSheet by remember { mutableStateOf(false) }
    var showManageSectionsSheet by remember { mutableStateOf(false) }

    val filteredItems = remember(storeItems, selectedFilterCategory) {
        val cat = selectedFilterCategory
        if (cat == null) storeItems else storeItems.filter { it.category.equals(cat, ignoreCase = true) }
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

    Column(modifier = Modifier.fillMaxSize()) {
        GlassPageHeader(
            title = if (isAr) "إعدادات التحكم بالمتجر" else "Store Control Center",
            subtitle = if (isAr) "إدارة المتجر منفصلة تماماً عن التطبيق والمطور" else "Standalone store inventory & identity",
            onBack = onBack,
            backContentDescription = strings.backLabel
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Store Banner & Live Store KPI Overview
            item(key = "store_control_hero") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.9.dp, CyberViolet.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("store_control_hero_card")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1774f / 603f)
                                .background(Color(0xFF0E081C))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_store_banner),
                                contentDescription = storeTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            CyberViolet.copy(alpha = 0.12f),
                                            EmeraldPulse.copy(alpha = 0.10f)
                                        )
                                    )
                                )
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StoreKpiPill(
                                icon = Icons.Rounded.Inventory2,
                                value = storeItems.size.toString(),
                                label = if (isAr) "إجمالي العروض" else "Offers",
                                accent = ElectricCyan,
                                modifier = Modifier.weight(1f)
                            )
                            StoreKpiPill(
                                icon = Icons.Rounded.CheckCircle,
                                value = inStockCount.toString(),
                                label = if (isAr) "متاح الآن" else "In Stock",
                                accent = EmeraldPulse,
                                modifier = Modifier.weight(1f)
                            )
                            StoreKpiPill(
                                icon = Icons.Rounded.Category,
                                value = categorySpecs.size.toString(),
                                label = if (isAr) "الأقسام" else "Sections",
                                accent = CyberViolet,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 2. Quick Store Actions (Add Offer + Manage Sections)
            item(key = "store_control_quick_actions") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StoreControlSectionHeader(
                        icon = Icons.Rounded.Tune,
                        title = if (isAr) "أدوات إدارة المتجر" else "Store Operations",
                        accent = EmeraldPulse
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StoreQuickActionCard(
                            icon = Icons.Rounded.Add,
                            title = strings.addStoreOffer,
                            subtitle = if (isAr) "باقة شحن أو منتج" else "Top-up or item",
                            accent = EmeraldPulse,
                            onClick = {
                                editingOffer = null
                                showOfferEditorSheet = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("store_control_add_offer_btn")
                        )
                        StoreQuickActionCard(
                            icon = Icons.Rounded.Category,
                            title = strings.storeManageSectionsTitle,
                            subtitle = if (isAr) "تخصيص أقسام المتجر" else "Customize tabs",
                            accent = CyberViolet,
                            onClick = { showManageSectionsSheet = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("store_control_manage_sections_btn")
                        )
                    }
                }
            }

            // 3. Store Identity Card (Strictly Store-Only Fields: Name, Description, External Store Link)
            item(key = "store_control_identity") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StoreControlSectionHeader(
                        icon = Icons.Rounded.Storefront,
                        title = if (isAr) "هوية المتجر" else "Store Identity",
                        accent = CyberViolet
                    )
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
                                value = storeTitle,
                                onValueChange = { storeTitle = it; validationError = null },
                                label = { Text(strings.devStoreTitleLabel) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Storefront,
                                        contentDescription = null,
                                        tint = EmeraldPulse,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("store_control_title_input")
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
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Link,
                                        contentDescription = null,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (!validationError.isNullOrBlank()) {
                                Text(
                                    text = validationError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeonRose
                                )
                            }

                            GlassPrimaryButton(
                                text = if (isSaving) {
                                    if (isAr) "جارٍ حفظ إعدادات المتجر..." else "Saving store settings..."
                                } else {
                                    if (isAr) "حفظ إعدادات المتجر" else "Save Store Settings"
                                },
                                icon = Icons.Rounded.CheckCircle,
                                accentGradient = listOf(EmeraldPulse, ElectricCyan),
                                enabled = !isSaving,
                                onClick = {
                                    if (storeTitle.trim().isEmpty()) {
                                        validationError = strings.storeTitleValidationError
                                    } else {
                                        validationError = null
                                        onSaveStoreIdentity(storeTitle, storeSubtitle, storeUrl) {}
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("store_control_save_identity_btn")
                            )
                        }
                    }
                }
            }

            // 4. Live Store Inventory & Offer Stock Management
            item(key = "store_control_inventory_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StoreControlSectionHeader(
                        icon = Icons.Rounded.Inventory2,
                        title = if (isAr) "إدارة العروض والمخزون (${filteredItems.size})" else "Offers & Stock (${filteredItems.size})",
                        accent = ElectricCyan
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            GlassPill(
                                text = if (isAr) "الكل (${storeItems.size})" else "All (${storeItems.size})",
                                accentColor = ElectricCyan,
                                selected = selectedFilterCategory == null,
                                onClick = { selectedFilterCategory = null }
                            )
                        }
                        items(categorySpecs, key = { it.id }) { spec ->
                            val label = if (isAr) spec.labelAr else spec.labelEn
                            GlassPill(
                                text = label,
                                accentColor = CyberViolet,
                                selected = selectedFilterCategory == spec.id,
                                onClick = {
                                    selectedFilterCategory = if (selectedFilterCategory == spec.id) null else spec.id
                                }
                            )
                        }
                    }
                }
            }

            when (storeItemsState) {
                is DataState.Loading -> {
                    item(key = "store_control_loading_inventory") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = EmeraldPulse)
                        }
                    }
                }

                is DataState.Error -> {
                    item(key = "store_control_error_inventory") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = palette.surfaceCard,
                            border = BorderStroke(0.75.dp, NeonRose.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = storeItemsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeonRose,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                is DataState.Success -> {
                    if (filteredItems.isEmpty()) {
                        item(key = "store_control_empty_inventory") {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = palette.surfaceCard,
                                border = BorderStroke(0.75.dp, palette.borderDim),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Inventory2,
                                        contentDescription = null,
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = if (isAr) "لا توجد عروض في هذا القسم بعد" else "No offers in this section yet",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredItems, key = { it.id }) { item ->
                            StoreControlInventoryRow(
                                item = item,
                                isArabic = isAr,
                                onToggleStock = { onToggleStoreItemStock(item) },
                                onEdit = {
                                    editingOffer = item
                                    showOfferEditorSheet = true
                                },
                                onDelete = { deletingOffer = item }
                            )
                        }
                    }
                }
            }
        }
    }

    deletingOffer?.let { pending ->
        AlertDialog(
            onDismissRequest = { deletingOffer = null },
            containerColor = palette.surfaceCard,
            title = {
                Text(
                    text = if (isAr) "حذف العرض" else "Delete Offer",
                    color = palette.textPrimary
                )
            },
            text = {
                Text(
                    text = if (isAr) {
                        "هل أنت متأكد من حذف «${pending.title}» من المتجر؟"
                    } else {
                        "Are you sure you want to delete \"${pending.title}\" from the store?"
                    },
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteStoreItem(pending.id)
                        deletingOffer = null
                    }
                ) {
                    Text(
                        text = if (isAr) "حذف" else "Delete",
                        color = NeonRose,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingOffer = null }) {
                    Text(
                        text = if (isAr) "إلغاء" else "Cancel",
                        color = palette.textSecondary
                    )
                }
            }
        )
    }

    if (showOfferEditorSheet) {
        StoreOfferEditorSheet(
            initial = editingOffer,
            categories = categorySpecs,
            defaultGameTitle = editingOffer?.gameTitle.orEmpty(),
            defaultCategory = editingOffer?.category ?: selectedFilterCategory,
            onResolveGameIcon = onResolveGameIcon,
            onDismiss = {
                showOfferEditorSheet = false
                editingOffer = null
            },
            onSave = { title, game, gameIconUrl, cat, price, desc, provider, stock ->
                onSaveStoreItem(editingOffer?.id, title, game, gameIconUrl, cat, price, desc, provider, stock) {
                    showOfferEditorSheet = false
                    editingOffer = null
                }
            }
        )
    }

    if (showManageSectionsSheet) {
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
}

@Composable
private fun StoreControlSectionHeader(
    icon: ImageVector,
    title: String,
    accent: Color
) {
    val palette = ZavioTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = accent.copy(alpha = 0.16f),
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary
        )
    }
}

@Composable
private fun StoreKpiPill(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = ZavioTheme.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceElevated.copy(alpha = 0.92f),
        border = BorderStroke(0.7.dp, accent.copy(alpha = 0.30f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.textPrimary,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StoreQuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ZavioTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceCard,
        border = BorderStroke(0.85.dp, accent.copy(alpha = 0.36f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.16f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StoreControlInventoryRow(
    item: StoreItem,
    isArabic: Boolean,
    onToggleStock: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = ZavioTheme.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceCard,
        border = BorderStroke(
            0.75.dp,
            if (item.inStock) EmeraldPulse.copy(alpha = 0.28f) else palette.borderDim
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GameIconUrlAvatar(
                    iconUrl = item.gameIconUrl,
                    gameTitle = item.gameTitle.ifBlank { item.title },
                    size = 44.dp
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.gameTitle} • ${item.priceText}",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldPulse,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Switch(
                    checked = item.inStock,
                    onCheckedChange = { onToggleStock() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = EmeraldPulse
                    )
                )
            }

            HorizontalDivider(thickness = 0.5.dp, color = palette.borderDim)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (item.inStock) {
                        if (isArabic) "متوفر للطلب" else "Available"
                    } else {
                        if (isArabic) "غير متوفر حالياً" else "Out of stock"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (item.inStock) EmeraldPulse else SunsetAmber
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = if (isArabic) "تعديل العرض" else "Edit offer",
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = if (isArabic) "حذف العرض" else "Delete offer",
                            tint = NeonRose,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
