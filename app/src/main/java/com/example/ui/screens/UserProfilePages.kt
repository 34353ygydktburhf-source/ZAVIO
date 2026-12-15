package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Interests
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GameDossier
import com.example.data.model.UserProfile
import com.example.i18n.AppStrings
import com.example.i18n.CreatorRegion
import com.example.i18n.LocalAppStrings
import com.example.ui.components.GameBannerImage
import com.example.ui.components.GameIconImage
import com.example.ui.components.GlassPageHeader
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.util.ImageUtils
import kotlinx.coroutines.launch

@Composable
internal fun UserAvatarCircle(
    photoBase64: String,
    isDeveloper: Boolean,
    contentDescription: String,
    size: Dp,
    modifier: Modifier = Modifier,
    ringBorder: Boolean = true
) {
    val palette = ZavioTheme.colors
    val decodedPhoto = remember(photoBase64) {
        if (photoBase64.isNotBlank()) ImageUtils.decodeBase64ToImageBitmap(photoBase64) else null
    }
    val ringModifier = if (ringBorder) {
        Modifier.border(
            width = 2.dp,
            brush = Brush.linearGradient(
                if (isDeveloper) listOf(SunsetAmber, EmeraldPulse, ElectricCyan)
                else listOf(ElectricCyan, CyberViolet)
            ),
            shape = CircleShape
        )
    } else {
        Modifier.border(2.5.dp, palette.surfaceCard, CircleShape)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .then(ringModifier)
            .background(palette.surfaceElevated),
        contentAlignment = Alignment.Center
    ) {
        when {
            decodedPhoto != null -> {
                Image(
                    bitmap = decodedPhoto,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            isDeveloper -> {
                Image(
                    painter = painterResource(id = R.drawable.img_developer_avatar),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(1.08f)
                )
            }
            else -> {
                ZavioMoodMascot(
                    mood = ZavioMood.STARGAZER,
                    size = size * 0.7f
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MyProfileShowcasePage(
    displayName: String,
    email: String,
    isDeveloper: Boolean,
    creatorRegion: CreatorRegion,
    userProfile: UserProfile?,
    allGames: List<GameDossier>,
    savedGameIds: Set<String>,
    isOwnProfile: Boolean = true,
    isLoadingProfile: Boolean = false,
    fallbackDisplayName: String = "",
    fallbackPhotoBase64: String = "",
    onOpenEditAccount: () -> Unit,
    onOpenGameDetail: (String) -> Unit,
    onRefreshDeveloperAccess: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors

    val resolvedName = userProfile?.displayName?.trim()?.takeIf { it.isNotBlank() }
        ?: displayName.trim().ifBlank { fallbackDisplayName.trim() }
            .ifBlank { if (isDeveloper) "Abdullah Mustafa" else if (strings.isArabic) "لاعب" else "Player" }
    val bio = userProfile?.bio.orEmpty().trim()
    val photoBase64 = userProfile?.photoBase64?.takeIf { it.isNotBlank() } ?: fallbackPhotoBase64
    val favoritePlatforms = userProfile?.favoritePlatforms.orEmpty()
        .ifEmpty { if (isOwnProfile) listOf("ANDROID", "PC") else emptyList() }
    val favoriteGenres = userProfile?.favoriteGenres.orEmpty()

    val gamesById = remember(allGames) { allGames.associateBy { it.id } }
    val playingGames = remember(userProfile?.currentlyPlayingGameIds, gamesById) {
        userProfile?.currentlyPlayingGameIds.orEmpty().mapNotNull { gamesById[it] }
    }
    val favoriteGames = remember(savedGameIds, gamesById) {
        savedGameIds.mapNotNull { gamesById[it] }
    }
    val showcaseGames = remember(playingGames, favoriteGames) {
        if (playingGames.isNotEmpty()) playingGames else favoriteGames.take(6)
    }
    val coverGame = remember(showcaseGames) { showcaseGames.firstOrNull() }

    val regionLabel = when (creatorRegion) {
        CreatorRegion.ARAB -> strings.regionArab
        CreatorRegion.GLOBAL -> strings.regionGlobal
        CreatorRegion.BOTH -> strings.regionBoth
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassPageHeader(
            title = if (isOwnProfile) strings.myProfileTitle else strings.playerProfileTitle,
            onBack = onBack,
            backContentDescription = strings.backLabel,
            trailingContent = if (isOwnProfile) {
                {
                    Surface(
                        shape = CircleShape,
                        color = palette.surfaceElevated,
                        border = BorderStroke(0.75.dp, palette.borderDim),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("open_edit_account_button")
                    ) {
                        IconButton(onClick = onOpenEditAccount) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = strings.editAccountTitle,
                                tint = palette.textPrimary
                            )
                        }
                    }
                }
            } else {
                null
            }
        )
        if (isLoadingProfile) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = palette.accentBlue,
                trackColor = palette.surfaceElevated
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Editorial Profile Showcase Card (atmospheric fading cover + avatar + bio + stats + games strip)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.75.dp, palette.borderDim)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Top atmospheric cover fading smoothly into card surface
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(186.dp)
                        ) {
                            if (coverGame != null) {
                                GameBannerImage(
                                    game = coverGame,
                                    contentDescription = coverGame.title,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.linearGradient(
                                                if (palette.isDark) {
                                                    listOf(
                                                        Color(0xFF152936),
                                                        Color(0xFF1B1F3A),
                                                        Color(0xFF0E2A26)
                                                    )
                                                } else {
                                                    listOf(
                                                        Color(0xFFCDE6E2),
                                                        Color(0xFFD6E2F5),
                                                        Color(0xFFE3DDF7)
                                                    )
                                                }
                                            )
                                        )
                                )
                            }

                            // Soft seamless fade into surfaceCard
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Color.Transparent,
                                            0.45f to palette.surfaceCard.copy(alpha = 0.25f),
                                            0.78f to palette.surfaceCard.copy(alpha = 0.85f),
                                            1.0f to palette.surfaceCard
                                        )
                                    )
                            )

                            // Top-end Role & Developer Refresh Badge
                            Surface(
                                shape = CircleShape,
                                color = palette.surfaceCard.copy(alpha = 0.88f),
                                border = BorderStroke(
                                    0.75.dp,
                                    if (isDeveloper) SunsetAmber.copy(alpha = 0.55f) else palette.borderDim
                                ),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(14.dp)
                                    .clip(CircleShape)
                                    .then(
                                        if (isOwnProfile) {
                                            Modifier
                                                .clickable(onClick = onRefreshDeveloperAccess)
                                                .testTag("verify_developer_access_chip")
                                        } else {
                                            Modifier.testTag("public_profile_role_chip")
                                        }
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = if (isDeveloper) SunsetAmber else palette.accentBlue,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isDeveloper) strings.accountRoleDeveloper else strings.accountRoleGamer,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = palette.textPrimary
                                    )
                                    if (isOwnProfile) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = strings.verifyDevAccessBtn,
                                            tint = palette.textSecondary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }

                            // Overlapping Circular Avatar anchored bottom-start
                            UserAvatarCircle(
                                photoBase64 = photoBase64,
                                isDeveloper = isDeveloper,
                                contentDescription = resolvedName,
                                size = 78.dp,
                                ringBorder = false,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 18.dp, bottom = 4.dp)
                            )
                        }

                        // Identity, Bio, Meta & Tools-Style Games Row
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                                .padding(top = 6.dp, bottom = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = resolvedName,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (isDeveloper) SunsetAmber else palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (bio.isNotBlank() || isOwnProfile) {
                                    Text(
                                        text = bio.ifBlank { strings.bioHint },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (bio.isNotBlank()) palette.textSecondary else palette.textSecondary.copy(alpha = 0.65f),
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Meta details row (Region + own Email only)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = regionLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isOwnProfile && email.isNotBlank()) {
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textSecondary.copy(alpha = 0.55f)
                                    )
                                    Text(
                                        text = email,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Currently Playing / Favorite Games Compact Icon Strip (matching "Tools" strip in reference)
                            if (showcaseGames.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        showcaseGames.take(5).forEach { game ->
                                            GameIconImage(
                                                game = game,
                                                size = 34.dp,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { onOpenGameDetail(game.id) }
                                            )
                                        }
                                    }
                                    Text(
                                        text = strings.currentlyPlayingTitle,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            HorizontalDivider(thickness = 0.5.dp, color = palette.borderDim)

                            // 3-Column Stats + optional Edit CTA pill
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    if (isOwnProfile) {
                                        ProfileStatColumn(
                                            value = savedGameIds.size.toString(),
                                            label = strings.savedGamesStatLabel
                                        )
                                        VerticalDivider(
                                            modifier = Modifier.height(28.dp),
                                            thickness = 0.75.dp,
                                            color = palette.borderDim
                                        )
                                    }
                                    ProfileStatColumn(
                                        value = playingGames.size.toString(),
                                        label = strings.playingGamesStatLabel
                                    )
                                    VerticalDivider(
                                        modifier = Modifier.height(28.dp),
                                        thickness = 0.75.dp,
                                        color = palette.borderDim
                                    )
                                    ProfileStatColumn(
                                        value = favoritePlatforms.size.toString(),
                                        label = strings.platformsStatLabel
                                    )
                                    if (!isOwnProfile) {
                                        VerticalDivider(
                                            modifier = Modifier.height(28.dp),
                                            thickness = 0.75.dp,
                                            color = palette.borderDim
                                        )
                                        ProfileStatColumn(
                                            value = favoriteGenres.size.toString(),
                                            label = if (strings.isArabic) "اهتمامات" else "Genres"
                                        )
                                    }
                                }

                                if (isOwnProfile) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (palette.isDark) Color.White else Color(0xFF141824),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(CircleShape)
                                            .clickable(onClick = onOpenEditAccount)
                                            .testTag("profile_card_edit_pill")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = strings.editAccountTitle,
                                                tint = if (palette.isDark) Color(0xFF141824) else Color.White,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = if (strings.isArabic) "تعديل" else "Edit",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = if (palette.isDark) Color(0xFF141824) else Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Detailed Currently Playing / Favorite Games Showcase Section
                if (showcaseGames.isNotEmpty() || isOwnProfile) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = palette.surfaceCard,
                        border = BorderStroke(0.75.dp, palette.borderDim)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SportsEsports,
                                        contentDescription = null,
                                        tint = EmeraldPulse,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = strings.currentlyPlayingTitle,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                }
                                Text(
                                    text = "${showcaseGames.size}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldPulse
                                )
                            }

                            if (showcaseGames.isEmpty()) {
                                Text(
                                    text = strings.currentlyPlayingEmpty,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (isOwnProfile) Modifier.clickable(onClick = onOpenEditAccount)
                                            else Modifier
                                        )
                                        .padding(vertical = 8.dp)
                                )
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(showcaseGames, key = { it.id }) { game ->
                                        Column(
                                            modifier = Modifier
                                                .width(76.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onOpenGameDetail(game.id) }
                                                .padding(vertical = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            GameIconImage(
                                                game = game,
                                                size = 56.dp,
                                                shape = RoundedCornerShape(15.dp)
                                            )
                                            Text(
                                                text = if (strings.isArabic) game.titleAr else game.title,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                                color = palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Redesigned Platforms & Interests Showcase Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_platforms_interests_card"),
                    shape = RoundedCornerShape(24.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.75.dp, palette.borderDim)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Gaming Platforms subsection with structured platform mini-cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Devices,
                                    contentDescription = null,
                                    tint = palette.accentBlue,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = strings.platformsSectionLabel,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary
                                )
                            }
                            if (favoritePlatforms.isNotEmpty()) {
                                Surface(
                                    shape = CircleShape,
                                    color = palette.accentBlue.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = favoritePlatforms.size.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.accentBlue,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        if (favoritePlatforms.isEmpty()) {
                            Text(
                                text = strings.noPlatformsSelected,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                maxItemsInEachRow = 2
                            ) {
                                favoritePlatforms.forEach { platformCode ->
                                    val spec = resolvePlatformSpec(platformCode, strings)
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = spec.accent.copy(alpha = if (palette.isDark) 0.13f else 0.10f),
                                        border = BorderStroke(
                                            0.85.dp,
                                            spec.accent.copy(alpha = if (palette.isDark) 0.34f else 0.28f)
                                        ),
                                        modifier = Modifier.weight(1f, fill = false)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(spec.accent.copy(alpha = if (palette.isDark) 0.22f else 0.16f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = spec.iconRes),
                                                    contentDescription = spec.label,
                                                    tint = spec.accent,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                                Text(
                                                    text = spec.label,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = palette.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = spec.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.textSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = palette.borderDim)

                        // Gaming Interests subsection with genre-specific icon pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Interests,
                                    contentDescription = null,
                                    tint = CyberViolet,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = strings.interestsSectionLabel,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary
                                )
                            }
                            if (favoriteGenres.isNotEmpty()) {
                                Surface(
                                    shape = CircleShape,
                                    color = CyberViolet.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = favoriteGenres.size.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CyberViolet,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        if (favoriteGenres.isEmpty()) {
                            Text(
                                text = strings.noInterestsSelected,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                favoriteGenres.forEach { genreCode ->
                                    val gSpec = resolveGenreSpec(genreCode, strings.isArabic)
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = palette.surfaceElevated,
                                        border = BorderStroke(
                                            0.75.dp,
                                            gSpec.accent.copy(alpha = if (palette.isDark) 0.34f else 0.28f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = gSpec.icon,
                                                contentDescription = null,
                                                tint = gSpec.accent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = gSpec.label,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = palette.textPrimary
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
    }
}

@Composable
private fun ProfileStatColumn(
    value: String,
    label: String
) {
    val palette = ZavioTheme.colors
    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = palette.textPrimary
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EditAccountSubPage(
    initialName: String,
    initialBio: String,
    initialPhotoBase64: String,
    initialRegion: CreatorRegion,
    initialPlatforms: List<String>,
    initialGenres: List<String>,
    initialPlayingGameIds: List<String>,
    allGames: List<GameDossier>,
    isDeveloper: Boolean,
    onSave: (
        name: String,
        region: CreatorRegion,
        platforms: List<String>,
        genres: List<String>,
        bio: String,
        photoBase64: String,
        currentlyPlayingGameIds: List<String>
    ) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val scope = rememberCoroutineScope()

    var editedName by remember(initialName) { mutableStateOf(initialName) }
    var editedBio by remember(initialBio) { mutableStateOf(initialBio) }
    var editedPhotoBase64 by remember(initialPhotoBase64) { mutableStateOf(initialPhotoBase64) }
    var isEncodingPhoto by remember { mutableStateOf(false) }
    var editedRegion by remember(initialRegion) { mutableStateOf(initialRegion) }
    var gameFilterQuery by remember { mutableStateOf("") }

    val editedPlatforms = remember(initialPlatforms) {
        mutableStateListOf<String>().apply { addAll(initialPlatforms) }
    }
    val editedGenres = remember(initialGenres) {
        mutableStateListOf<String>().apply { addAll(initialGenres) }
    }
    val editedPlayingIds = remember(initialPlayingGameIds) {
        mutableStateListOf<String>().apply { addAll(initialPlayingGameIds) }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isEncodingPhoto = true
            scope.launch {
                val res = ImageUtils.encodeUriToJpegBase64(
                    context = context,
                    uri = uri,
                    maxDimPx = 360,
                    maxBase64Chars = 140_000
                )
                res.onSuccess { b64 ->
                    editedPhotoBase64 = b64
                }
                isEncodingPhoto = false
            }
        }
    }

    val filteredGames = remember(allGames, gameFilterQuery) {
        val q = gameFilterQuery.trim()
        if (q.isEmpty()) allGames.take(18)
        else allGames.filter {
            it.title.contains(q, ignoreCase = true) || it.titleAr.contains(q, ignoreCase = true)
        }.take(18)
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
            title = strings.editAccountTitle,
            onBack = onBack,
            backContentDescription = strings.backLabel
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Profile Photo Picker Section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.75.dp, palette.borderDim)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            UserAvatarCircle(
                                photoBase64 = editedPhotoBase64,
                                isDeveloper = isDeveloper,
                                contentDescription = editedName,
                                size = 72.dp
                            )
                            if (isEncodingPhoto) {
                                CircularProgressIndicator(
                                    color = ElectricCyan,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ElectricCyan.copy(alpha = 0.16f),
                                border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable(enabled = !isEncodingPhoto) {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .testTag("pick_profile_photo_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = strings.pickProfilePhotoBtn,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = strings.pickProfilePhotoBtn,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = palette.textPrimary
                                    )
                                }
                            }

                            if (editedPhotoBase64.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { editedPhotoBase64 = "" }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                        .testTag("remove_profile_photo_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = strings.removePhotoBtn,
                                        tint = NeonRose,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = strings.removePhotoBtn,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonRose
                                    )
                                }
                            }
                        }
                    }
                }

                // Display Name
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { if (it.length <= 60) editedName = it },
                    label = { Text(strings.displayNameLabel) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_account_name_input")
                )

                // Bio / Description
                OutlinedTextField(
                    value = editedBio,
                    onValueChange = { if (it.length <= 240) editedBio = it },
                    label = { Text(strings.bioLabel) },
                    placeholder = { Text(strings.bioHint) },
                    minLines = 2,
                    maxLines = 4,
                    supportingText = {
                        Text(
                            text = "${editedBio.length}/240",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    },
                    colors = fieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_account_bio_input")
                )

                // Currently Playing Games Selector
                if (allGames.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.currentlyPlayingTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = "${editedPlayingIds.size}/8",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldPulse
                            )
                        }
                        Text(
                            text = strings.selectPlayingGamesHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                        OutlinedTextField(
                            value = gameFilterQuery,
                            onValueChange = { gameFilterQuery = it },
                            placeholder = { Text(strings.searchPlaceholder) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = palette.textSecondary
                                )
                            },
                            trailingIcon = if (gameFilterQuery.isNotBlank()) {
                                {
                                    IconButton(onClick = { gameFilterQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = strings.closeLabel,
                                            tint = palette.textSecondary
                                        )
                                    }
                                }
                            } else null,
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(filteredGames, key = { it.id }) { game ->
                                val isSelected = game.id in editedPlayingIds
                                val borderColor by animateColorAsState(
                                    targetValue = if (isSelected) EmeraldPulse else palette.borderDim,
                                    label = "playing_game_border"
                                )
                                val bgColor by animateColorAsState(
                                    targetValue = if (isSelected) EmeraldPulse.copy(alpha = 0.14f) else palette.surfaceCard,
                                    label = "playing_game_bg"
                                )
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = bgColor,
                                    border = BorderStroke(if (isSelected) 1.5.dp else 0.75.dp, borderColor),
                                    modifier = Modifier
                                        .width(96.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            if (isSelected) {
                                                editedPlayingIds.remove(game.id)
                                            } else if (editedPlayingIds.size < 8) {
                                                editedPlayingIds.add(game.id)
                                            }
                                        }
                                        .testTag("playing_game_chip_${game.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box {
                                            GameIconImage(
                                                game = game,
                                                size = 48.dp,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = EmeraldPulse,
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .size(18.dp)
                                                        .clip(CircleShape)
                                                        .background(palette.surfaceCard)
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (strings.isArabic) game.titleAr else game.title,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Creator Region
                Text(
                    text = strings.creatorRegionSection,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CreatorRegionOptionCard(
                        region = CreatorRegion.ARAB,
                        title = strings.regionArab,
                        subtitle = if (strings.isArabic) "تغطية عربية وخليجية لأشهر صناع المحتوى" else "Top Arab & MENA gaming creators",
                        selected = editedRegion == CreatorRegion.ARAB,
                        onClick = { editedRegion = CreatorRegion.ARAB }
                    )
                    CreatorRegionOptionCard(
                        region = CreatorRegion.GLOBAL,
                        title = strings.regionGlobal,
                        subtitle = if (strings.isArabic) "أكبر قنوات التحليل والبث العالمية" else "Worldwide esports & global channels",
                        selected = editedRegion == CreatorRegion.GLOBAL,
                        onClick = { editedRegion = CreatorRegion.GLOBAL }
                    )
                    CreatorRegionOptionCard(
                        region = CreatorRegion.BOTH,
                        title = strings.regionBoth,
                        subtitle = if (strings.isArabic) "مزيج متوازن بين صناع المحتوى العرب والعالميين" else "Best of both Arab & global streams",
                        selected = editedRegion == CreatorRegion.BOTH,
                        onClick = { editedRegion = CreatorRegion.BOTH }
                    )
                }

                // Redesigned Preferred Platforms (2x2 structured icon tile grid)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.75.dp, palette.borderDim)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Devices,
                                contentDescription = null,
                                tint = palette.accentBlue,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = strings.platformsSectionLabel,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                        }

                        val platformCodes = listOf("ANDROID", "IOS", "PC", "CONSOLE")
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            platformCodes.chunked(2).forEach { rowCodes ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowCodes.forEach { code ->
                                        val spec = resolvePlatformSpec(code, strings)
                                        val isSel = code in editedPlatforms
                                        val tileBg by animateColorAsState(
                                            targetValue = if (isSel) {
                                                spec.accent.copy(alpha = if (palette.isDark) 0.18f else 0.12f)
                                            } else {
                                                palette.surfaceElevated
                                            },
                                            label = "edit_platform_bg"
                                        )
                                        val tileBorder by animateColorAsState(
                                            targetValue = if (isSel) spec.accent else palette.borderDim,
                                            label = "edit_platform_border"
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = tileBg,
                                            border = BorderStroke(if (isSel) 1.4.dp else 0.75.dp, tileBorder),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable {
                                                    if (isSel && editedPlatforms.size > 1) {
                                                        editedPlatforms.remove(code)
                                                    } else if (!isSel) {
                                                        editedPlatforms.add(code)
                                                    }
                                                }
                                                .testTag("edit_platform_${code.lowercase()}")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(
                                                            if (isSel) spec.accent.copy(alpha = 0.22f)
                                                            else palette.surfaceCard
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        painter = painterResource(id = spec.iconRes),
                                                        contentDescription = spec.label,
                                                        tint = if (isSel) spec.accent else palette.textSecondary,
                                                        modifier = Modifier.size(19.dp)
                                                    )
                                                }
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                                ) {
                                                    Text(
                                                        text = spec.label,
                                                        style = MaterialTheme.typography.labelLarge.copy(
                                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                                        ),
                                                        color = palette.textPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = spec.subtitle,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = palette.textSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                if (isSel) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = null,
                                                        tint = spec.accent,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(thickness = 0.5.dp, color = palette.borderDim)

                        // Redesigned Preferred Genres / Interests with genre icons
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Interests,
                                contentDescription = null,
                                tint = CyberViolet,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = strings.interestsSectionLabel,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                        }

                        val genreCodes = listOf(
                            "Strategy",
                            "Battle Royale",
                            "Action RPG",
                            "Tactical Shooter",
                            "MOBA / Arena",
                            "Open World",
                            "Metroidvania"
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            genreCodes.forEach { code ->
                                val gSpec = resolveGenreSpec(code, strings.isArabic)
                                val isSel = code in editedGenres
                                val chipBg by animateColorAsState(
                                    targetValue = if (isSel) {
                                        gSpec.accent.copy(alpha = if (palette.isDark) 0.20f else 0.13f)
                                    } else {
                                        palette.surfaceElevated
                                    },
                                    label = "edit_genre_bg"
                                )
                                val chipBorder by animateColorAsState(
                                    targetValue = if (isSel) gSpec.accent else palette.borderDim,
                                    label = "edit_genre_border"
                                )
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = chipBg,
                                    border = BorderStroke(if (isSel) 1.25.dp else 0.75.dp, chipBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            if (isSel && editedGenres.size > 1) {
                                                editedGenres.remove(code)
                                            } else if (!isSel) {
                                                editedGenres.add(code)
                                            }
                                        }
                                        .testTag("edit_genre_${code.lowercase().replace(" ", "_")}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = gSpec.icon,
                                            contentDescription = null,
                                            tint = if (isSel) gSpec.accent else palette.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = gSpec.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isSel) palette.textPrimary else palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                GlassPrimaryButton(
                    text = strings.saveChangesBtn,
                    icon = Icons.Rounded.CheckCircle,
                    enabled = !isEncodingPhoto,
                    onClick = {
                        onSave(
                            editedName,
                            editedRegion,
                            editedPlatforms.toList(),
                            editedGenres.toList(),
                            editedBio,
                            editedPhotoBase64,
                            editedPlayingIds.toList()
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_account_changes_button")
                )
            }
        }
    }
}

@Composable
internal fun CompactSegmentChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = ZavioTheme.colors
    val bg by animateColorAsState(
        targetValue = if (selected) palette.selectedChipBg else palette.surfaceElevated,
        label = "segment_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) palette.onSelectedChip else palette.textSecondary,
        label = "segment_fg"
    )
    Surface(
        shape = CircleShape,
        color = bg,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = fg,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

private data class PlatformVisualSpec(
    val label: String,
    val subtitle: String,
    val iconRes: Int,
    val accent: Color
)

private data class GenreVisualSpec(
    val label: String,
    val icon: ImageVector,
    val accent: Color
)

private fun resolvePlatformSpec(code: String, strings: AppStrings): PlatformVisualSpec {
    return when (code.trim().uppercase()) {
        "ANDROID" -> PlatformVisualSpec(
            label = strings.filterAndroid,
            subtitle = if (strings.isArabic) "موبايل" else "Mobile",
            iconRes = R.drawable.ic_zavio_platform_android,
            accent = EmeraldPulse
        )
        "IOS" -> PlatformVisualSpec(
            label = strings.filterIos,
            subtitle = if (strings.isArabic) "آيفون / آيباد" else "iPhone / iPad",
            iconRes = R.drawable.ic_zavio_platform_ios,
            accent = Color(0xFF3B82F6)
        )
        "PC" -> PlatformVisualSpec(
            label = strings.filterPc,
            subtitle = if (strings.isArabic) "كمبيوتر" else "Desktop",
            iconRes = R.drawable.ic_zavio_platform_pc,
            accent = CyberViolet
        )
        "CONSOLE" -> PlatformVisualSpec(
            label = strings.filterConsole,
            subtitle = if (strings.isArabic) "كونسول" else "PS / Xbox",
            iconRes = R.drawable.ic_zavio_platform_console,
            accent = SunsetAmber
        )
        else -> PlatformVisualSpec(
            label = code,
            subtitle = if (strings.isArabic) "منصة" else "Platform",
            iconRes = R.drawable.ic_zavio_platform_android,
            accent = ElectricCyan
        )
    }
}

private fun resolveGenreSpec(code: String, isArabic: Boolean): GenreVisualSpec {
    return when (code.trim().lowercase()) {
        "strategy" -> GenreVisualSpec(
            label = if (isArabic) "استراتيجية" else "Strategy",
            icon = Icons.Rounded.Psychology,
            accent = CyberViolet
        )
        "battle royale" -> GenreVisualSpec(
            label = if (isArabic) "باتل رويال" else "Battle Royale",
            icon = Icons.Rounded.Whatshot,
            accent = SunsetAmber
        )
        "action rpg" -> GenreVisualSpec(
            label = if (isArabic) "أكشن RPG" else "Action RPG",
            icon = Icons.Rounded.AutoAwesome,
            accent = ElectricCyan
        )
        "tactical shooter" -> GenreVisualSpec(
            label = if (isArabic) "تصويب تكتيكي" else "Tactical Shooter",
            icon = Icons.Rounded.GpsFixed,
            accent = NeonRose
        )
        "moba / arena" -> GenreVisualSpec(
            label = if (isArabic) "موبا وساحات" else "MOBA / Arena",
            icon = Icons.Rounded.Groups,
            accent = EmeraldPulse
        )
        "open world" -> GenreVisualSpec(
            label = if (isArabic) "عالم مفتوح" else "Open World",
            icon = Icons.Rounded.Explore,
            accent = Color(0xFF3B82F6)
        )
        "metroidvania" -> GenreVisualSpec(
            label = if (isArabic) "مغامرات وميترويدفينيا" else "Metroidvania",
            icon = Icons.Rounded.Terrain,
            accent = Color(0xFFF59E0B)
        )
        else -> GenreVisualSpec(
            label = code,
            icon = Icons.Rounded.SportsEsports,
            accent = ElectricCyan
        )
    }
}

