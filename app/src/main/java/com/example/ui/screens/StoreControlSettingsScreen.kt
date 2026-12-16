package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.catalog.GlobalGamesCatalog
import com.example.data.model.DeveloperConfig
import com.example.data.model.GameDossier
import com.example.data.model.StoreCategorySpec
import com.example.data.model.StoreCustomGameSpec
import com.example.data.model.StoreItem
import com.example.data.model.resolvedStoreCategories
import com.example.data.model.resolvedStoreSubtitle
import com.example.data.model.resolvedStoreTitle
import com.example.data.model.resolvedStoreUrl
import com.example.data.repository.ResolvedGameIcon
import com.example.i18n.LocalAppStrings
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
import com.example.util.ImageUtils
import kotlinx.coroutines.launch

private enum class StoreControlTab {
    BANNER,
    GAMES,
    PACKAGES
}

/**
 * Full Developer Store Control Center — completely isolated from App & Developer settings.
 * Gives the developer complete control over:
 * 1) Store Banner (upload custom photo, restore default, toggle visibility, fit/crop, grid layout, identity)
 * 2) Store Games (show/hide games, pin featured games to top, add/remove custom store games, quick add package)
 * 3) Packages & Sections (sections manager, filter/search, bulk stock toggle, duplicate/edit/delete packages)
 */
@Composable
fun StoreControlSettingsScreen(
    developerConfig: DeveloperConfig?,
    storeItemsState: DataState<List<StoreItem>>,
    allGames: List<GameDossier> = GlobalGamesCatalog.games,
    isSaving: Boolean = false,
    onSaveStoreIdentity: (
        storeTitle: String,
        storeSubtitle: String,
        storeUrl: String,
        onDone: () -> Unit
    ) -> Unit,
    onSaveStoreDisplaySettings: (
        storeBannerBase64: String?,
        storeBannerVisible: Boolean?,
        storeBannerScaleMode: String?,
        storeGridColumns: Int?,
        storeShowPackageBadges: Boolean?,
        onDone: () -> Unit
    ) -> Unit = { _, _, _, _, _, done -> done() },
    onSaveStoreGamesSettings: (
        hiddenGames: List<String>,
        featuredGames: List<String>,
        customGames: List<StoreCustomGameSpec>,
        onDone: () -> Unit
    ) -> Unit = { _, _, _, done -> done() },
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
    onDuplicateStoreItem: (StoreItem) -> Unit = {},
    onSetStoreItemsStockBulk: (List<StoreItem>, Boolean) -> Unit = { _, _ -> },
    onDeleteStoreItem: (String) -> Unit,
    onResolveGameIcon: (String, (ResolvedGameIcon) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isAr = strings.isArabic

    val storeItems = (storeItemsState as? DataState.Success)?.data.orEmpty()
    val categorySpecs = remember(developerConfig) { developerConfig.resolvedStoreCategories() }
    val inStockCount = remember(storeItems) { storeItems.count { it.inStock } }
    val allStoreGames = remember(storeItems, allGames, developerConfig) {
        buildStoreGameEntries(
            storeItems = storeItems,
            allGames = allGames,
            developerConfig = developerConfig,
            includeHidden = true
        )
    }
    val visibleGamesCount = remember(allStoreGames) { allStoreGames.count { !it.isHidden } }

    var activeTab by remember { mutableStateOf(StoreControlTab.BANNER) }

    // --- Banner & Layout State ---
    var bannerBase64 by remember(developerConfig?.storeBannerBase64) {
        mutableStateOf(developerConfig?.storeBannerBase64.orEmpty())
    }
    var bannerVisible by remember(developerConfig?.storeBannerVisible) {
        mutableStateOf(developerConfig?.storeBannerVisible ?: true)
    }
    var bannerScaleMode by remember(developerConfig?.storeBannerScaleMode) {
        mutableStateOf(developerConfig?.storeBannerScaleMode?.ifBlank { "CROP" } ?: "CROP")
    }
    var gridColumns by remember(developerConfig?.storeGridColumns) {
        mutableIntStateOf((developerConfig?.storeGridColumns?.toInt() ?: 3).coerceIn(2, 3))
    }
    var showPackageBadges by remember(developerConfig?.storeShowPackageBadges) {
        mutableStateOf(developerConfig?.storeShowPackageBadges ?: true)
    }
    var isEncodingBanner by remember { mutableStateOf(false) }

    // --- Store Identity State ---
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

    // --- Store Games State ---
    var gamesSearchQuery by remember { mutableStateOf("") }
    var showAddCustomGameDialog by remember { mutableStateOf(false) }

    // --- Packages & Sections State ---
    var packagesSearchQuery by remember { mutableStateOf("") }
    var selectedFilterCategory by remember { mutableStateOf<String?>(null) }
    var selectedFilterGame by remember { mutableStateOf<String?>(null) }
    var editingOffer by remember { mutableStateOf<StoreItem?>(null) }
    var prefillGameForNewOffer by remember { mutableStateOf("") }
    var deletingOffer by remember { mutableStateOf<StoreItem?>(null) }
    var showOfferEditorSheet by remember { mutableStateOf(false) }
    var showManageSectionsSheet by remember { mutableStateOf(false) }

    val bannerPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isEncodingBanner = true
            scope.launch {
                val res = ImageUtils.encodeUriToJpegBase64(
                    context = context,
                    uri = uri,
                    maxDimPx = 960,
                    maxBase64Chars = 320_000
                )
                res.onSuccess { encoded ->
                    bannerBase64 = encoded
                    onSaveStoreDisplaySettings(encoded, bannerVisible, bannerScaleMode, gridColumns, showPackageBadges) {}
                }
                isEncodingBanner = false
            }
        }
    }

    val filteredGames = remember(allStoreGames, gamesSearchQuery) {
        val q = gamesSearchQuery.trim()
        if (q.isEmpty()) allStoreGames else allStoreGames.filter { entry ->
            entry.title.contains(q, ignoreCase = true) ||
                entry.matchedGame?.titleAr?.contains(q, ignoreCase = true) == true
        }
    }

    val packageGamesList = remember(storeItems) {
        storeItems.map { it.gameTitle.trim() }.filter { it.isNotBlank() }.distinct()
    }

    val filteredItems = remember(storeItems, selectedFilterCategory, selectedFilterGame, packagesSearchQuery) {
        val q = packagesSearchQuery.trim()
        storeItems.filter { item ->
            val matchesCat = selectedFilterCategory == null ||
                item.category.equals(selectedFilterCategory, ignoreCase = true)
            val matchesGame = selectedFilterGame == null ||
                item.gameTitle.equals(selectedFilterGame, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.gameTitle.contains(q, ignoreCase = true) ||
                item.priceText.contains(q, ignoreCase = true)
            matchesCat && matchesGame && matchesQuery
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

    fun mutateStoreGames(
        transform: (
            hidden: MutableList<String>,
            featured: MutableList<String>,
            custom: MutableList<StoreCustomGameSpec>
        ) -> Unit
    ) {
        val hidden = developerConfig?.storeHiddenGames.orEmpty().map { it.trim().lowercase() }.toMutableList()
        val featured = developerConfig?.storeFeaturedGames.orEmpty().map { it.trim().lowercase() }.toMutableList()
        val custom = developerConfig?.storeCustomGames.orEmpty().toMutableList()
        transform(hidden, featured, custom)
        onSaveStoreGamesSettings(hidden.distinct(), featured.distinct(), custom) {}
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassPageHeader(
            title = if (isAr) "إعدادات التحكم بالمتجر" else "Store Control Center",
            subtitle = if (isAr) "البنر، الألعاب، الحزم، والأقسام في مكان واحد" else "Banner, games, packages & sections",
            onBack = onBack,
            backContentDescription = strings.backLabel
        )

        // Compact Live Store KPIs + 3-Tab Control Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StoreKpiPill(
                    icon = Icons.Rounded.Inventory2,
                    value = storeItems.size.toString(),
                    label = if (isAr) "الحزم" else "Packages",
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
                StoreKpiPill(
                    icon = Icons.Rounded.CheckCircle,
                    value = inStockCount.toString(),
                    label = if (isAr) "متاح" else "In Stock",
                    accent = EmeraldPulse,
                    modifier = Modifier.weight(1f)
                )
                StoreKpiPill(
                    icon = Icons.Rounded.SportsEsports,
                    value = visibleGamesCount.toString(),
                    label = if (isAr) "الألعاب" else "Games",
                    accent = SunsetAmber,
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

            StoreControlSlidingSectionBar(
                activeTab = activeTab,
                bannerLabel = if (isAr) "البنر والمظهر" else "Banner",
                gamesLabel = if (isAr) "الألعاب" else "Games",
                packagesLabel = if (isAr) "الحزم" else "Packages",
                onTabSelected = { activeTab = it },
                modifier = Modifier.fillMaxWidth()
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (activeTab) {
                StoreControlTab.BANNER -> {
                    // 1. Live Banner Preview & Photo Upload Controls
                    item(key = "store_control_banner_card") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StoreControlSectionHeader(
                                icon = Icons.Rounded.Image,
                                title = if (isAr) "إعدادات بنر المتجر" else "Store Banner Settings",
                                accent = CyberViolet
                            )
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = palette.surfaceCard,
                                border = BorderStroke(0.9.dp, CyberViolet.copy(alpha = 0.42f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("store_control_hero_card")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1774f / 603f)
                                            .background(Color(0xFF0E081C))
                                    ) {
                                        StoreBannerArtwork(
                                            bannerBase64 = bannerBase64,
                                            scaleMode = bannerScaleMode,
                                            contentDescription = storeTitle,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .alpha(if (bannerVisible) 1f else 0.35f)
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.Black.copy(alpha = 0.68f),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(10.dp)
                                        ) {
                                            Text(
                                                text = when {
                                                    !bannerVisible -> if (isAr) "مخفي" else "Hidden"
                                                    bannerBase64.isNotBlank() -> if (isAr) "بنر مخصص" else "Custom Banner"
                                                    else -> if (isAr) "البنر الافتراضي" else "Default Banner"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (!bannerVisible) NeonRose else EmeraldPulse,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        if (isEncodingBanner) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = 0.45f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(color = EmeraldPulse)
                                            }
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                onClick = {
                                                    bannerPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                },
                                                enabled = !isEncodingBanner && !isSaving,
                                                shape = RoundedCornerShape(14.dp),
                                                color = EmeraldPulse.copy(alpha = 0.16f),
                                                border = BorderStroke(0.85.dp, EmeraldPulse.copy(alpha = 0.45f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("store_control_upload_banner_btn")
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxSize(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.PhotoLibrary,
                                                        contentDescription = null,
                                                        tint = EmeraldPulse,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(Modifier.size(6.dp))
                                                    Text(
                                                        text = if (isAr) "تغيير البنر" else "Change Banner",
                                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                        color = EmeraldPulse,
                                                        maxLines = 1
                                                    )
                                                }
                                            }

                                            Surface(
                                                onClick = {
                                                    bannerBase64 = ""
                                                    onSaveStoreDisplaySettings(
                                                        "",
                                                        bannerVisible,
                                                        bannerScaleMode,
                                                        gridColumns,
                                                        showPackageBadges
                                                    ) {}
                                                },
                                                enabled = bannerBase64.isNotBlank() && !isSaving,
                                                shape = RoundedCornerShape(14.dp),
                                                color = palette.surfaceElevated,
                                                border = BorderStroke(0.75.dp, palette.borderDim),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("store_control_reset_banner_btn")
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxSize(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.RestartAlt,
                                                        contentDescription = null,
                                                        tint = if (bannerBase64.isNotBlank()) SunsetAmber else palette.textSecondary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(Modifier.size(6.dp))
                                                    Text(
                                                        text = if (isAr) "الافتراضي" else "Reset Default",
                                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                        color = if (bannerBase64.isNotBlank()) SunsetAmber else palette.textSecondary,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }

                                        HorizontalDivider(thickness = 0.5.dp, color = palette.borderDim)

                                        // Show/Hide Banner Switch
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = if (bannerVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                                    contentDescription = null,
                                                    tint = if (bannerVisible) EmeraldPulse else NeonRose,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Column {
                                                    Text(
                                                        text = if (isAr) "إظهار البنر في المتجر" else "Show Banner on Storefront",
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                        color = palette.textPrimary
                                                    )
                                                    Text(
                                                        text = if (isAr) "إظهار أو إخفاء البنر العلوي لللاعبين" else "Toggle top storefront hero banner",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = palette.textSecondary
                                                    )
                                                }
                                            }
                                            Switch(
                                                checked = bannerVisible,
                                                onCheckedChange = { checked ->
                                                    bannerVisible = checked
                                                    onSaveStoreDisplaySettings(null, checked, null, null, null) {}
                                                },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = EmeraldPulse
                                                ),
                                                modifier = Modifier.testTag("store_control_banner_visible_switch")
                                            )
                                        }

                                        // Banner Scale Mode Pills (Crop vs Fit)
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = if (isAr) "مقاس عرض البنر" else "Banner Display Fit",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = palette.textSecondary
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                GlassPill(
                                                    text = if (isAr) "ملء الإطار (Crop)" else "Fill Frame (Crop)",
                                                    accentColor = CyberViolet,
                                                    selected = bannerScaleMode != "FIT",
                                                    onClick = {
                                                        bannerScaleMode = "CROP"
                                                        onSaveStoreDisplaySettings(null, null, "CROP", null, null) {}
                                                    }
                                                )
                                                GlassPill(
                                                    text = if (isAr) "كامل الصورة (Fit)" else "Full Image (Fit)",
                                                    accentColor = ElectricCyan,
                                                    selected = bannerScaleMode == "FIT",
                                                    onClick = {
                                                        bannerScaleMode = "FIT"
                                                        onSaveStoreDisplaySettings(null, null, "FIT", null, null) {}
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Storefront Grid Layout Controls
                    item(key = "store_control_layout_card") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StoreControlSectionHeader(
                                icon = Icons.Rounded.GridView,
                                title = if (isAr) "تنسيق واجهة المتجر" else "Storefront Layout",
                                accent = ElectricCyan
                            )
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = palette.surfaceCard,
                                border = BorderStroke(0.75.dp, palette.borderDim),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isAr) "عدد أعمدة الألعاب" else "Games Grid Columns",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = palette.textPrimary
                                            )
                                            Text(
                                                text = if (isAr) "اختر عرض الألعاب في صفين أو 3 أعمدة" else "Choose 2 or 3 columns per row",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            GlassPill(
                                                text = "2",
                                                accentColor = ElectricCyan,
                                                selected = gridColumns == 2,
                                                onClick = {
                                                    gridColumns = 2
                                                    onSaveStoreDisplaySettings(null, null, null, 2, null) {}
                                                }
                                            )
                                            GlassPill(
                                                text = "3",
                                                accentColor = EmeraldPulse,
                                                selected = gridColumns == 3,
                                                onClick = {
                                                    gridColumns = 3
                                                    onSaveStoreDisplaySettings(null, null, null, 3, null) {}
                                                }
                                            )
                                        }
                                    }

                                    HorizontalDivider(thickness = 0.5.dp, color = palette.borderDim)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isAr) "إظهار عدد الحزم على الألعاب" else "Show Package Count Badges",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = palette.textPrimary
                                            )
                                            Text(
                                                text = if (isAr) "عرض شارة عدد الحزم المتاحة أسفل كل لعبة" else "Show package count pill under each game",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary
                                            )
                                        }
                                        Switch(
                                            checked = showPackageBadges,
                                            onCheckedChange = { checked ->
                                                showPackageBadges = checked
                                                onSaveStoreDisplaySettings(null, null, null, null, checked) {}
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color.White,
                                                checkedTrackColor = EmeraldPulse
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Store Identity Card (Strictly Store-Only Fields)
                    item(key = "store_control_identity") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StoreControlSectionHeader(
                                icon = Icons.Rounded.Storefront,
                                title = if (isAr) "هوية المتجر" else "Store Identity",
                                accent = EmeraldPulse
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
                                            if (isAr) "جارٍ حفظ بيانات المتجر..." else "Saving store identity..."
                                        } else {
                                            if (isAr) "حفظ هوية المتجر" else "Save Store Identity"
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
                }

                StoreControlTab.GAMES -> {
                    // Games Management Header + Add Custom Store Game + Search
                    item(key = "store_control_games_header") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StoreControlSectionHeader(
                                icon = Icons.Rounded.SportsEsports,
                                title = if (isAr) "التحكم بألعاب المتجر (${allStoreGames.size})" else "Store Games Control (${allStoreGames.size})",
                                accent = SunsetAmber
                            )
                            Text(
                                text = if (isAr) {
                                    "تحكم في إظهار أو إخفاء الألعاب من المتجر، ثبّت الألعاب المهمة في الأعلى، أو أضف لعبة مخصصة للمتجر وحزمها مباشرة."
                                } else {
                                    "Show or hide games in the store grid, pin featured games to the top, or add custom store-only games."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            GlassPrimaryButton(
                                text = if (isAr) "إضافة لعبة مخصصة للمتجر" else "Add Custom Store Game",
                                icon = Icons.Rounded.Add,
                                accentGradient = listOf(SunsetAmber, CyberViolet),
                                onClick = { showAddCustomGameDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("store_control_add_custom_game_btn")
                            )

                            OutlinedTextField(
                                value = gamesSearchQuery,
                                onValueChange = { gamesSearchQuery = it },
                                placeholder = {
                                    Text(if (isAr) "ابحث عن لعبة في المتجر..." else "Search store games...")
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = palette.textSecondary
                                    )
                                },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    items(filteredGames, key = { "game_${it.title.lowercase()}" }) { entry ->
                        val pkgCount = remember(storeItems, entry) {
                            storeItems.count { item -> matchesStoreGameTitle(item, entry.title, entry.matchedGame) }
                        }
                        val keyLower = entry.title.trim().lowercase()
                        StoreControlGameRow(
                            entry = entry,
                            packageCount = pkgCount,
                            isArabic = isAr,
                            onToggleVisibility = {
                                mutateStoreGames { hidden, _, _ ->
                                    if (keyLower in hidden) hidden.removeAll { it == keyLower } else hidden.add(keyLower)
                                }
                            },
                            onToggleFeatured = {
                                mutateStoreGames { _, featured, _ ->
                                    if (keyLower in featured) featured.removeAll { it == keyLower } else featured.add(0, keyLower)
                                }
                            },
                            onAddPackageForGame = {
                                editingOffer = null
                                prefillGameForNewOffer = entry.title
                                showOfferEditorSheet = true
                            },
                            onRemoveCustomGame = if (entry.isCustomStoreGame) {
                                {
                                    mutateStoreGames { hidden, featured, custom ->
                                        custom.removeAll { it.title.equals(entry.title, ignoreCase = true) }
                                        hidden.removeAll { it == keyLower }
                                        featured.removeAll { it == keyLower }
                                    }
                                }
                            } else {
                                null
                            }
                        )
                    }
                }

                StoreControlTab.PACKAGES -> {
                    // Quick Actions: Add Package + Manage Sections
                    item(key = "store_control_packages_actions") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StoreControlSectionHeader(
                                icon = Icons.Rounded.Inventory2,
                                title = if (isAr) "إدارة الحزم والأقسام" else "Packages & Sections",
                                accent = EmeraldPulse
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StoreQuickActionCard(
                                    icon = Icons.Rounded.Add,
                                    title = strings.addStoreOffer,
                                    subtitle = if (isAr) "إضافة حزمة شحن أو منتج" else "New top-up or bundle",
                                    accent = EmeraldPulse,
                                    onClick = {
                                        editingOffer = null
                                        prefillGameForNewOffer = selectedFilterGame.orEmpty()
                                        showOfferEditorSheet = true
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("store_control_add_offer_btn")
                                )
                                StoreQuickActionCard(
                                    icon = Icons.Rounded.Category,
                                    title = strings.storeManageSectionsTitle,
                                    subtitle = if (isAr) "إضافة أو تعديل الأقسام" else "Customize store tabs",
                                    accent = CyberViolet,
                                    onClick = { showManageSectionsSheet = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("store_control_manage_sections_btn")
                                )
                            }

                            OutlinedTextField(
                                value = packagesSearchQuery,
                                onValueChange = { packagesSearchQuery = it },
                                placeholder = {
                                    Text(if (isAr) "ابحث في الحزم بالاسم أو السعر أو اللعبة..." else "Search packages by name, price or game...")
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = palette.textSecondary
                                    )
                                },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Section Filter Chips
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    GlassPill(
                                        text = if (isAr) "كل الأقسام (${storeItems.size})" else "All Sections (${storeItems.size})",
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

                            // Game Filter Chips (if packages exist for multiple games)
                            if (packageGamesList.size > 1) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        GlassPill(
                                            text = if (isAr) "كل الألعاب" else "All Games",
                                            accentColor = SunsetAmber,
                                            selected = selectedFilterGame == null,
                                            onClick = { selectedFilterGame = null }
                                        )
                                    }
                                    items(packageGamesList, key = { it }) { gTitle ->
                                        GlassPill(
                                            text = gTitle,
                                            accentColor = EmeraldPulse,
                                            selected = selectedFilterGame == gTitle,
                                            onClick = {
                                                selectedFilterGame = if (selectedFilterGame == gTitle) null else gTitle
                                            }
                                        )
                                    }
                                }
                            }

                            // Bulk Stock Toggle Bar
                            if (filteredItems.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        onClick = { onSetStoreItemsStockBulk(filteredItems, true) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = EmeraldPulse.copy(alpha = 0.14f),
                                        border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.35f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = if (isAr) "تفعيل الكل (${filteredItems.size})" else "Enable All (${filteredItems.size})",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = EmeraldPulse
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = { onSetStoreItemsStockBulk(filteredItems, false) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = SunsetAmber.copy(alpha = 0.14f),
                                        border = BorderStroke(0.75.dp, SunsetAmber.copy(alpha = 0.35f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = if (isAr) "إيقاف الكل" else "Pause All",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = SunsetAmber
                                            )
                                        }
                                    }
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
                                                text = if (isAr) "لا توجد حزم مطابقة حالياً" else "No matching packages yet",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = palette.textSecondary
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(filteredItems, key = { it.id }) { item ->
                                    val catSpec = categorySpecs.firstOrNull { it.id.equals(item.category, ignoreCase = true) }
                                    val catLabel = catSpec?.let { if (isAr) it.labelAr else it.labelEn }.orEmpty()
                                    StoreControlPackageRow(
                                        item = item,
                                        categoryLabel = catLabel,
                                        isArabic = isAr,
                                        onToggleStock = { onToggleStoreItemStock(item) },
                                        onDuplicate = { onDuplicateStoreItem(item) },
                                        onEdit = {
                                            editingOffer = item
                                            prefillGameForNewOffer = item.gameTitle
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
        }
    }

    deletingOffer?.let { pending ->
        AlertDialog(
            onDismissRequest = { deletingOffer = null },
            containerColor = palette.surfaceCard,
            title = {
                Text(
                    text = if (isAr) "حذف الحزمة" else "Delete Package",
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

    if (showAddCustomGameDialog) {
        AddCustomStoreGameDialog(
            isArabic = isAr,
            onResolveGameIcon = onResolveGameIcon,
            onDismiss = { showAddCustomGameDialog = false },
            onConfirm = { newSpec ->
                mutateStoreGames { hidden, _, custom ->
                    val key = newSpec.title.trim().lowercase()
                    hidden.removeAll { it == key }
                    if (custom.none { it.title.equals(newSpec.title, ignoreCase = true) }) {
                        custom.add(0, newSpec)
                    }
                }
                showAddCustomGameDialog = false
            }
        )
    }

    if (showOfferEditorSheet) {
        StoreOfferEditorSheet(
            initial = editingOffer,
            categories = categorySpecs,
            defaultGameTitle = editingOffer?.gameTitle?.ifBlank { prefillGameForNewOffer } ?: prefillGameForNewOffer,
            defaultCategory = editingOffer?.category ?: selectedFilterCategory,
            onResolveGameIcon = onResolveGameIcon,
            onDismiss = {
                showOfferEditorSheet = false
                editingOffer = null
                prefillGameForNewOffer = ""
            },
            onSave = { title, game, gameIconUrl, cat, price, desc, provider, stock ->
                onSaveStoreItem(editingOffer?.id, title, game, gameIconUrl, cat, price, desc, provider, stock) {
                    showOfferEditorSheet = false
                    editingOffer = null
                    prefillGameForNewOffer = ""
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
private fun StoreControlSlidingSectionBar(
    activeTab: StoreControlTab,
    bannerLabel: String,
    gamesLabel: String,
    packagesLabel: String,
    onTabSelected: (StoreControlTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ZavioTheme.colors
    val items = listOf(
        Triple(StoreControlTab.BANNER, bannerLabel, Icons.Rounded.Image),
        Triple(StoreControlTab.GAMES, gamesLabel, Icons.Rounded.SportsEsports),
        Triple(StoreControlTab.PACKAGES, packagesLabel, Icons.Rounded.Inventory2)
    )
    val accents = mapOf(
        StoreControlTab.BANNER to CyberViolet,
        StoreControlTab.GAMES to SunsetAmber,
        StoreControlTab.PACKAGES to EmeraldPulse
    )
    val testTags = mapOf(
        StoreControlTab.BANNER to "store_control_tab_banner",
        StoreControlTab.GAMES to "store_control_tab_games",
        StoreControlTab.PACKAGES to "store_control_tab_packages"
    )
    val selectedIndex = items.indexOfFirst { it.first == activeTab }.coerceAtLeast(0)

    val trackColor = if (palette.isDark) Color(0xFF171A24) else Color(0xFFE7ECF5)
    val activePillColor = if (palette.isDark) Color(0xFF252A3A) else Color(0xFFFFFFFF)
    val trackBorder = if (palette.isDark) Color(0xFF272C3D) else Color(0xFFD6DFEE)

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = trackColor,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, trackBorder)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            val slotWidth = maxWidth / items.size
            val slotWidthPx = with(density) { slotWidth.toPx() }
            val animatedIndex by animateFloatAsState(
                targetValue = selectedIndex.toFloat(),
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 440f),
                label = "store_control_section_slide"
            )

            Surface(
                modifier = Modifier
                    .width(slotWidth)
                    .height(48.dp)
                    .graphicsLayer {
                        val dir = if (isRtl) -1f else 1f
                        translationX = dir * animatedIndex * slotWidthPx
                    },
                shape = RoundedCornerShape(24.dp),
                color = activePillColor,
                tonalElevation = 0.dp,
                shadowElevation = if (palette.isDark) 0.dp else 1.5.dp
            ) {}

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { (tab, label, icon) ->
                    val selected = tab == activeTab
                    val accentColor = accents[tab] ?: palette.accentBlue
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) accentColor else palette.textSecondary,
                        animationSpec = spring(stiffness = 440f),
                        label = "store_tab_icon_tint"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) palette.textPrimary else palette.textSecondary,
                        animationSpec = spring(stiffness = 440f),
                        label = "store_tab_label_tint"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.07f else 0.95f,
                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 460f),
                        label = "store_tab_icon_scale"
                    )
                    val tabInteraction = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(
                                interactionSource = tabInteraction,
                                indication = null
                            ) { onTabSelected(tab) }
                            .testTag(testTags[tab].orEmpty()),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = iconTint,
                                modifier = Modifier
                                    .size(18.dp)
                                    .scale(iconScale)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = labelColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false
                            )
                        }
                    }
                }
            }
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
