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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
    onOpenEditAccount: () -> Unit,
    onOpenGameDetail: (String) -> Unit,
    onRefreshDeveloperAccess: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors

    val resolvedName = displayName.ifBlank { if (isDeveloper) "Abdullah Mustafa" else "Player" }
    val bio = userProfile?.bio.orEmpty().trim()
    val photoBase64 = userProfile?.photoBase64.orEmpty()
    val favoritePlatforms = userProfile?.favoritePlatforms.orEmpty().ifEmpty { listOf("ANDROID", "PC") }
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
            title = strings.myProfileTitle,
            onBack = onBack,
            backContentDescription = strings.backLabel,
            trailingContent = {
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
        )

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
                                    .clickable(onClick = onRefreshDeveloperAccess)
                                    .testTag("verify_developer_access_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = if (isDeveloper) SunsetAmber else ElectricCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isDeveloper) strings.accountRoleDeveloper else strings.accountRoleGamer,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = palette.textPrimary
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = strings.verifyDevAccessBtn,
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(12.dp)
                                    )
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
                                Text(
                                    text = bio.ifBlank { strings.bioHint },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (bio.isNotBlank()) palette.textSecondary else palette.textSecondary.copy(alpha = 0.65f),
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Meta details row (Region + Email)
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
                                if (email.isNotBlank()) {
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

                            // 3-Column Stats + Edit CTA pill (matching reference footer bar)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    ProfileStatColumn(
                                        value = savedGameIds.size.toString(),
                                        label = strings.savedGamesStatLabel
                                    )
                                    VerticalDivider(
                                        modifier = Modifier.height(28.dp),
                                        thickness = 0.75.dp,
                                        color = palette.borderDim
                                    )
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
                                }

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

                // Detailed Currently Playing / Favorite Games Showcase Section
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
                                    .clickable(onClick = onOpenEditAccount)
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

                // Platforms & Genres Tags Card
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (strings.isArabic) "المنصات والاهتمامات" else "Platforms & Interests",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            favoritePlatforms.forEach { platform ->
                                val label = when (platform.uppercase()) {
                                    "ANDROID" -> strings.filterAndroid
                                    "IOS" -> strings.filterIos
                                    "PC" -> strings.filterPc
                                    "CONSOLE" -> strings.filterConsole
                                    else -> platform
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = ElectricCyan.copy(alpha = 0.14f),
                                    border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = palette.textPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            favoriteGenres.forEach { genre ->
                                Surface(
                                    shape = CircleShape,
                                    color = palette.surfaceElevated,
                                    border = BorderStroke(0.75.dp, palette.borderDim)
                                ) {
                                    Text(
                                        text = genre,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textSecondary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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

                // Preferred Platforms
                Text(
                    text = if (strings.isArabic) "المنصات المفضلة" else "Preferred Platforms",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )

                val platforms = listOf(
                    "ANDROID" to strings.filterAndroid,
                    "IOS" to strings.filterIos,
                    "PC" to strings.filterPc,
                    "CONSOLE" to strings.filterConsole
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    platforms.forEach { (code, label) ->
                        val isSel = code in editedPlatforms
                        CompactSegmentChip(
                            label = label,
                            selected = isSel,
                            onClick = {
                                if (isSel && editedPlatforms.size > 1) {
                                    editedPlatforms.remove(code)
                                } else if (!isSel) {
                                    editedPlatforms.add(code)
                                }
                            }
                        )
                    }
                }

                // Preferred Genres
                Text(
                    text = strings.chooseInterestsTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )

                val genres = listOf(
                    "Strategy" to (if (strings.isArabic) "استراتيجية" else "Strategy"),
                    "Battle Royale" to (if (strings.isArabic) "باتل رويال" else "Battle Royale"),
                    "Action RPG" to (if (strings.isArabic) "أكشن RPG" else "Action RPG"),
                    "Tactical Shooter" to (if (strings.isArabic) "تصويب تكتيكي" else "Tactical Shooter"),
                    "MOBA / Arena" to (if (strings.isArabic) "موبا وساحات" else "MOBA / Arena"),
                    "Open World" to (if (strings.isArabic) "عالم مفتوح" else "Open World"),
                    "Metroidvania" to (if (strings.isArabic) "مغامرات وميترويدفينيا" else "Metroidvania")
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    genres.forEach { (code, label) ->
                        val isSel = code in editedGenres
                        CompactSegmentChip(
                            label = label,
                            selected = isSel,
                            onClick = {
                                if (isSel && editedGenres.size > 1) {
                                    editedGenres.remove(code)
                                } else if (!isSel) {
                                    editedGenres.add(code)
                                }
                            }
                        )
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
