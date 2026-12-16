package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.model.GameDossier
import com.example.data.model.StoreCustomGameSpec
import com.example.data.model.StoreItem
import com.example.data.repository.ResolvedGameIcon
import com.example.ui.components.GameIconImage
import com.example.ui.components.GameIconUrlAvatar
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.util.ImageUtils
import kotlinx.coroutines.delay

internal data class StoreGameEntry(
    val title: String,
    val matchedGame: GameDossier?,
    val iconUrl: String,
    val isCustomStoreGame: Boolean,
    val isFeatured: Boolean,
    val isHidden: Boolean
)

/**
 * Shared single source of truth for resolving Store games across both the Storefront
 * and the Developer Store Control Center. Applies custom store games, featured/pinned ordering,
 * and hidden-game filtering.
 */
internal fun buildStoreGameEntries(
    storeItems: List<StoreItem>,
    allGames: List<GameDossier>,
    developerConfig: DeveloperConfig?,
    includeHidden: Boolean
): List<StoreGameEntry> {
    val defaultTopUpTitles = listOf(
        "PUBG Mobile",
        "Free Fire",
        "Genshin Impact",
        "Call of Duty: Mobile",
        "Clash of Clans",
        "Valorant",
        "Mobile Legends: Bang Bang",
        "EA Sports FC Mobile",
        "Roblox"
    )
    val hiddenSet = developerConfig?.storeHiddenGames
        ?.map { it.trim().lowercase() }
        ?.filter { it.isNotBlank() }
        ?.toSet()
        .orEmpty()
    val featuredList = developerConfig?.storeFeaturedGames
        ?.map { it.trim().lowercase() }
        ?.filter { it.isNotBlank() }
        .orEmpty()
    val featuredOrder = featuredList.withIndex().associate { it.value to it.index }
    val customGames = developerConfig?.storeCustomGames.orEmpty()

    val seenNorm = mutableSetOf<String>()
    val entries = mutableListOf<StoreGameEntry>()

    fun addEntry(title: String, matched: GameDossier?, iconUrl: String, isCustom: Boolean) {
        val clean = title.trim()
        if (clean.isBlank()) return
        val key = clean.lowercase()
        val alreadyCovered = seenNorm.any { it == key || it.contains(key) || key.contains(it) }
        if (!alreadyCovered && seenNorm.add(key)) {
            val isHidden = key in hiddenSet
            val isFeatured = key in featuredOrder
            if (includeHidden || !isHidden) {
                entries += StoreGameEntry(
                    title = matched?.title?.ifBlank { clean } ?: clean,
                    matchedGame = matched,
                    iconUrl = iconUrl,
                    isCustomStoreGame = isCustom,
                    isFeatured = isFeatured,
                    isHidden = isHidden
                )
            }
        }
    }

    // 1. Custom store-only games added by the developer
    customGames.forEach { spec ->
        val matched = matchGameForStoreItem(spec.title, allGames)
        val icon = spec.iconUrl.ifBlank { matched?.iconUrl.orEmpty() }
        addEntry(spec.title, matched, icon, isCustom = true)
    }

    // 2. Games referenced in active store packages
    storeItems.filter { it.gameTitle.isNotBlank() }.forEach { item ->
        val matched = matchGameForStoreItem(item.gameTitle, allGames)
        val icon = matched?.iconUrl?.ifBlank { item.gameIconUrl } ?: item.gameIconUrl
        addEntry(item.gameTitle, matched, icon, isCustom = false)
    }

    // 3. Built-in popular top-up titles prioritized first
    defaultTopUpTitles.forEach { title ->
        val matched = matchGameForStoreItem(title, allGames)
        addEntry(title, matched, matched?.iconUrl.orEmpty(), isCustom = false)
    }

    // 4. Remaining catalog games
    allGames.take(20).forEach { game ->
        if (game.iconUrl.isNotBlank()) {
            addEntry(game.title, game, game.iconUrl, isCustom = false)
        }
    }

    fun popularityRank(title: String): Int {
        val lower = title.lowercase()
        return when {
            "pubg" in lower -> 0
            "free fire" in lower -> 1
            "genshin" in lower -> 2
            "call of duty" in lower || "cod" == lower -> 3
            "clash of clans" in lower -> 4
            "valorant" in lower -> 5
            "brawl stars" in lower -> 6
            "mobile legends" in lower -> 7
            "fc mobile" in lower || "fifa" in lower -> 8
            "roblox" in lower -> 9
            else -> 100
        }
    }

    // Sort developer-featured games first, then popularity priority, then catalog order
    return entries.sortedWith(
        compareBy<StoreGameEntry>(
            { entry -> featuredOrder[entry.title.lowercase()] ?: Int.MAX_VALUE },
            { entry -> popularityRank(entry.title) }
        )
    )
}

/**
 * Renders the storefront banner using either the developer's custom Base64 banner
 * or the bundled default banner drawable, honoring CROP vs FIT scale mode.
 */
@Composable
internal fun StoreBannerArtwork(
    bannerBase64: String,
    scaleMode: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val customBitmap = remember(bannerBase64) {
        if (bannerBase64.isNotBlank()) ImageUtils.decodeBase64ToImageBitmap(bannerBase64) else null
    }
    val contentScale = if (scaleMode.equals("FIT", ignoreCase = true)) {
        ContentScale.Fit
    } else {
        ContentScale.Crop
    }

    if (customBitmap != null) {
        Image(
            bitmap = customBitmap,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.img_store_banner),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
internal fun StoreControlSectionHeader(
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
internal fun StoreKpiPill(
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
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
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
internal fun StoreControlGameRow(
    entry: StoreGameEntry,
    packageCount: Int,
    isArabic: Boolean,
    onToggleVisibility: () -> Unit,
    onToggleFeatured: () -> Unit,
    onAddPackageForGame: () -> Unit,
    onRemoveCustomGame: (() -> Unit)?
) {
    val palette = ZavioTheme.colors
    val displayName = entry.matchedGame?.title?.ifBlank { entry.title } ?: entry.title
    val borderColor = when {
        entry.isHidden -> palette.borderDim
        entry.isFeatured -> SunsetAmber.copy(alpha = 0.45f)
        else -> EmeraldPulse.copy(alpha = 0.26f)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceCard,
        border = BorderStroke(0.8.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("store_control_game_row_${entry.title.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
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
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(palette.surfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        entry.matchedGame != null -> {
                            GameIconImage(
                                game = entry.matchedGame,
                                size = 46.dp,
                                shape = RoundedCornerShape(13.dp)
                            )
                        }
                        entry.iconUrl.isNotBlank() -> {
                            GameIconUrlAvatar(
                                iconUrl = entry.iconUrl,
                                gameTitle = displayName,
                                size = 46.dp,
                                shape = RoundedCornerShape(13.dp)
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Rounded.SportsEsports,
                                contentDescription = displayName,
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (entry.isHidden) palette.textSecondary else palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (entry.isFeatured) {
                            Surface(
                                shape = CircleShape,
                                color = SunsetAmber.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = if (isArabic) "مثبتة" else "Pinned",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SunsetAmber,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (entry.isCustomStoreGame) {
                            Surface(
                                shape = CircleShape,
                                color = CyberViolet.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = if (isArabic) "مخصصة" else "Custom",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CyberViolet,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = if (isArabic) {
                            "$packageCount حزمة • " + if (entry.isHidden) "مخفية عن المتجر" else "ظاهرة في المتجر"
                        } else {
                            "$packageCount packages • " + if (entry.isHidden) "Hidden" else "Visible"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (entry.isHidden) NeonRose else EmeraldPulse
                    )
                }

                Switch(
                    checked = !entry.isHidden,
                    onCheckedChange = { onToggleVisibility() },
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
                Surface(
                    onClick = onAddPackageForGame,
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldPulse.copy(alpha = 0.14f),
                    border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = EmeraldPulse,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isArabic) "إضافة حزمة" else "Add Package",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldPulse
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onToggleFeatured,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (entry.isFeatured) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = if (isArabic) "تثبيت اللعبة في الأعلى" else "Pin game to top",
                            tint = if (entry.isFeatured) SunsetAmber else palette.textSecondary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    if (onRemoveCustomGame != null) {
                        IconButton(
                            onClick = onRemoveCustomGame,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = if (isArabic) "إزالة اللعبة المخصصة" else "Remove custom game",
                                tint = NeonRose,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun StoreControlPackageRow(
    item: StoreItem,
    categoryLabel: String,
    isArabic: Boolean,
    onToggleStock: () -> Unit,
    onDuplicate: () -> Unit,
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
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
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
                    if (categoryLabel.isNotBlank()) {
                        Text(
                            text = categoryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberViolet,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onDuplicate,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = if (isArabic) "نسخ الحزمة" else "Duplicate package",
                            tint = CyberViolet,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = if (isArabic) "تعديل الحزمة" else "Edit package",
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
                            contentDescription = if (isArabic) "حذف الحزمة" else "Delete package",
                            tint = NeonRose,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AddCustomStoreGameDialog(
    isArabic: Boolean,
    onResolveGameIcon: (String, (ResolvedGameIcon) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (StoreCustomGameSpec) -> Unit
) {
    val palette = ZavioTheme.colors
    var gameName by remember { mutableStateOf("") }
    var resolvedIconUrl by remember { mutableStateOf("") }
    var isSearchingIcon by remember { mutableStateOf(false) }

    LaunchedEffect(gameName) {
        val q = gameName.trim()
        if (q.length < 2) {
            resolvedIconUrl = ""
            isSearchingIcon = false
            return@LaunchedEffect
        }
        isSearchingIcon = true
        delay(350)
        onResolveGameIcon(q) { resolved ->
            resolvedIconUrl = resolved.iconUrl
            isSearchingIcon = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceCard,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isArabic) "إضافة لعبة للمتجر" else "Add Store Game",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isArabic) "إغلاق" else "Close",
                        tint = palette.textSecondary
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (isArabic) {
                        "أضف أي لعبة جديدة لعرضها داخل المتجر وتخصيص حزم شحن لها."
                    } else {
                        "Add any new game to display in the store grid and attach packages to it."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                OutlinedTextField(
                    value = gameName,
                    onValueChange = { gameName = it },
                    label = { Text(if (isArabic) "اسم اللعبة" else "Game title") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPulse,
                        unfocusedBorderColor = palette.borderDim,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary,
                        focusedLabelColor = EmeraldPulse,
                        unfocusedLabelColor = palette.textSecondary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_custom_store_game_input")
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isSearchingIcon) {
                        CircularProgressIndicator(
                            color = EmeraldPulse,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(28.dp)
                        )
                    } else if (resolvedIconUrl.isNotBlank()) {
                        GameIconUrlAvatar(
                            iconUrl = resolvedIconUrl,
                            gameTitle = gameName,
                            size = 40.dp,
                            shape = RoundedCornerShape(10.dp)
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.surfaceElevated,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = when {
                            isSearchingIcon -> if (isArabic) "جارٍ جلب أيقونة اللعبة..." else "Resolving game icon..."
                            resolvedIconUrl.isNotBlank() -> if (isArabic) "تم العثور على الأيقونة تلقائياً" else "Game icon resolved automatically"
                            else -> if (isArabic) "سيتم جلب الأيقونة تلقائياً عند الكتابة" else "Icon will be resolved automatically"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = gameName.trim().length >= 2,
                onClick = {
                    onConfirm(
                        StoreCustomGameSpec(
                            title = gameName.trim(),
                            iconUrl = resolvedIconUrl
                        )
                    )
                }
            ) {
                Text(
                    text = if (isArabic) "إضافة للمتجر" else "Add to Store",
                    color = if (gameName.trim().length >= 2) EmeraldPulse else palette.textSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (isArabic) "إلغاء" else "Cancel",
                    color = palette.textSecondary
                )
            }
        }
    )
}
