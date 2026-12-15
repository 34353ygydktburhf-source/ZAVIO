package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SportsEsports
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
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.model.CommunityPost
import com.example.data.model.GameDossier
import com.example.data.model.SellerContactPrivate
import com.example.data.model.resolvedImagesBase64
import com.example.data.repository.ResolvedGameIcon
import com.example.i18n.LocalAppStrings
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.util.ChatModerationHelper
import com.example.util.DeviceAnalyzer
import com.example.util.ImageUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AccountListingCard(
    post: CommunityPost,
    likeCount: Int,
    isLikedByMe: Boolean,
    isOwner: Boolean,
    isDeveloper: Boolean,
    timeText: String,
    privateContact: SellerContactPrivate?,
    onLoadPrivateContact: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onStartTradeChat: () -> Unit,
    onUpdateStatus: (String) -> Unit,
    onDelete: () -> Unit,
    onOpenGameDetail: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val context = LocalContext.current
    val canSeePrivateContact = isDeveloper || isOwner

    LaunchedEffect(post.id, canSeePrivateContact) {
        if (canSeePrivateContact && privateContact == null) {
            onLoadPrivateContact()
        }
    }

    val rawImages = remember(post.imageBase64, post.imagesBase64) {
        post.resolvedImagesBase64()
    }
    val decodedBitmaps = remember(rawImages) {
        rawImages.mapNotNull { ImageUtils.decodeBase64ToImageBitmap(it) }
    }

    val (statusLabel, statusColor) = when (post.listingStatus) {
        "IN_ESCROW" -> strings.listingStatusInEscrow to SunsetAmber
        "SOLD" -> strings.listingStatusSold to NeonRose
        else -> strings.listingStatusAvailable to EmeraldPulse
    }

    GlassCard(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .testTag("account_listing_card_${post.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Game Icon (AI matched) + Game Name + Price + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surfaceElevated)
                        .clickable(enabled = post.gameId.isNotBlank()) {
                            if (post.gameId.isNotBlank()) onOpenGameDetail(post.gameId)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (post.gameIconUrl.isNotBlank()) {
                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(post.gameIconUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = post.gameTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            error = {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = null,
                                    tint = ElectricCyan
                                )
                            }
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = ElectricCyan
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = post.gameTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (post.authorRole == "DEVELOPER") {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = SunsetAmber,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        if (timeText.isNotEmpty()) {
                            Text(
                                text = "• $timeText",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (post.priceText.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ElectricCyan.copy(alpha = 0.16f),
                            border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = post.priceText,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = statusColor.copy(alpha = 0.14f),
                        border = BorderStroke(0.75.dp, statusColor.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                if (isOwner || isDeveloper) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = strings.removeFromFavorites,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (decodedBitmaps.size == 1) {
                Image(
                    bitmap = decodedBitmaps.first(),
                    contentDescription = post.gameTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp))
                )
            } else if (decodedBitmaps.size > 1) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(decodedBitmaps, key = { idx, _ -> "${post.id}_img_$idx" }) { _, bmp ->
                        Image(
                            bitmap = bmp,
                            contentDescription = post.gameTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(240.dp)
                                .aspectRatio(16f / 10f)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                }
            }

            Text(
                text = post.body,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary
            )

            // Developer-only / Owner private contact panel (WhatsApp clickable link auto-built)
            if (canSeePrivateContact && privateContact != null && privateContact.whatsappNumber.isNotBlank()) {
                val waUrl = remember(privateContact.whatsappNumber) {
                    ChatModerationHelper.formatWhatsappUrl(privateContact.whatsappNumber)
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SunsetAmber.copy(alpha = 0.12f),
                    border = BorderStroke(0.75.dp, SunsetAmber.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = SunsetAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.devOnlyPrivateContactHeader,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = SunsetAmber
                            )
                        }
                        Text(
                            text = "WhatsApp: ${privateContact.whatsappNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textPrimary
                        )
                        if (privateContact.facebookUrl.isNotBlank()) {
                            Text(
                                text = "Facebook: ${privateContact.facebookUrl}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (privateContact.otherContact.isNotBlank()) {
                            Text(
                                text = privateContact.otherContact,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        if (waUrl != null && isDeveloper) {
                            GlassPrimaryButton(
                                text = strings.openWhatsappChatBtn,
                                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                accentGradient = listOf(EmeraldPulse, EmeraldPulse),
                                onClick = { DeviceAnalyzer.openExternalUrl(context, waUrl) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Primary Trade Chat button for buyers
            if (!isOwner && post.listingStatus != "SOLD") {
                GlassPrimaryButton(
                    text = strings.startTradeChatBtn,
                    icon = Icons.Rounded.Forum,
                    accentGradient = listOf(EmeraldPulse, ElectricCyan),
                    onClick = onStartTradeChat,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_trade_chat_${post.id}")
                )
            } else if (isOwner || isDeveloper) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (post.listingStatus != "SOLD") {
                        GlassPill(
                            text = strings.markAsSoldBtn,
                            icon = Icons.Rounded.CheckCircle,
                            accentColor = NeonRose,
                            selected = false,
                            onClick = { onUpdateStatus("SOLD") }
                        )
                    } else {
                        GlassPill(
                            text = strings.markAsAvailableBtn,
                            icon = Icons.Rounded.CheckCircle,
                            accentColor = EmeraldPulse,
                            selected = false,
                            onClick = { onUpdateStatus("AVAILABLE") }
                        )
                    }
                }
            }

            HorizontalDivider(color = palette.glassBorder.copy(alpha = 0.45f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isLikedByMe) NeonRose.copy(alpha = 0.14f) else Color.Transparent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onToggleLike)
                        .testTag("like_post_${post.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isLikedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (isLikedByMe) NeonRose else palette.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$likeCount",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isLikedByMe) NeonRose else palette.textSecondary
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onOpenComments)
                        .testTag("comment_post_${post.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubbleOutline,
                            contentDescription = strings.commentsTitle,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.commentsTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAdminPostSheet(
    catalogGames: List<GameDossier>,
    onDismiss: () -> Unit,
    onPublish: (gameId: String, gameTitle: String, title: String, topic: String, body: String, onDone: () -> Unit) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var chosenTopic by remember { mutableStateOf("ANNOUNCEMENT") }
    var chosenGame by remember { mutableStateOf<GameDossier?>(null) }
    var headline by remember { mutableStateOf("") }
    var postBody by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceCard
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
                text = strings.publishAdminPostBtn,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val adminTopics = listOf("ANNOUNCEMENT", "GUIDE", "REVIEW")
                items(adminTopics, key = { it }) { t ->
                    GlassPill(
                        text = t,
                        accentColor = SunsetAmber,
                        selected = chosenTopic == t,
                        onClick = { chosenTopic = t }
                    )
                }
            }

            Text(
                text = strings.pickGameOptional,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(catalogGames.take(12), key = { it.id }) { g ->
                    val label = if (strings.isArabic) g.titleAr else g.title
                    GlassPill(
                        text = label,
                        accentColor = ElectricCyan,
                        selected = chosenGame?.id == g.id,
                        onClick = { chosenGame = if (chosenGame?.id == g.id) null else g }
                    )
                }
            }

            OutlinedTextField(
                value = headline,
                onValueChange = { headline = it },
                placeholder = { Text(strings.postTitleHint, color = palette.textSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = palette.glassBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedContainerColor = palette.surfaceElevated,
                    unfocusedContainerColor = palette.surfaceElevated
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = postBody,
                onValueChange = { postBody = it },
                placeholder = { Text(strings.postHint, color = palette.textSecondary) },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = palette.glassBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedContainerColor = palette.surfaceElevated,
                    unfocusedContainerColor = palette.surfaceElevated
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_post_body_input")
            )

            GlassPrimaryButton(
                text = strings.publishAdminPostBtn,
                icon = Icons.AutoMirrored.Rounded.Send,
                accentGradient = listOf(SunsetAmber, ElectricCyan),
                enabled = postBody.isNotBlank(),
                onClick = {
                    val gId = chosenGame?.id.orEmpty()
                    val gTitle = chosenGame?.let { if (strings.isArabic) it.titleAr else it.title }.orEmpty()
                    onPublish(gId, gTitle, headline, chosenTopic, postBody) { onDismiss() }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("publish_admin_post_btn")
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAccountListingSheet(
    onResolveGameIcon: (rawGameName: String, onResult: (ResolvedGameIcon) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onPublish: (
        rawGameName: String,
        priceText: String,
        details: String,
        imagesBase64: List<String>,
        whatsapp: String,
        facebook: String,
        otherContact: String,
        onDone: () -> Unit
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var gameName by remember { mutableStateOf("") }
    var resolvedIcon by remember { mutableStateOf<ResolvedGameIcon?>(null) }
    var isResolvingIcon by remember { mutableStateOf(false) }
    var priceText by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var facebook by remember { mutableStateOf("") }
    var otherContact by remember { mutableStateOf("") }
    val selectedImagesBase64 = remember { mutableStateListOf<String>() }
    var isEncodingImages by remember { mutableStateOf(false) }
    var photoErrorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    suspend fun appendEncodedUris(uris: List<android.net.Uri>) {
        if (uris.isEmpty()) return
        isEncodingImages = true
        photoErrorMessage = null
        var failedCount = 0
        for (uri in uris) {
            if (selectedImagesBase64.size >= 3) break
            val res = ImageUtils.encodeUriToJpegBase64(
                context = context,
                uri = uri,
                maxDimPx = 640,
                maxBase64Chars = 140_000
            )
            res.onSuccess { encoded ->
                if (selectedImagesBase64.size < 3) {
                    selectedImagesBase64.add(encoded)
                }
            }.onFailure {
                failedCount++
            }
        }
        isEncodingImages = false
        if (failedCount > 0) {
            photoErrorMessage = if (strings.isArabic) {
                "تعذر تحميل بعض الصور. جرب اختيار صور JPG/PNG أصغر."
            } else {
                "Could not load selected photo. Please try another JPG/PNG image."
            }
        }
    }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(3)
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch { appendEncodedUris(uris) }
        }
    }

    val singlePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch { appendEncodedUris(listOf(uri)) }
        }
    }

    // Debounced AI game icon auto-matching when user types game name
    LaunchedEffect(gameName) {
        val clean = gameName.trim()
        if (clean.length < 3) {
            resolvedIcon = null
            isResolvingIcon = false
            return@LaunchedEffect
        }
        delay(550L)
        isResolvingIcon = true
        onResolveGameIcon(clean) { result ->
            resolvedIcon = result
            isResolvingIcon = false
        }
    }

    val decodedPreviews = remember(selectedImagesBase64.size, selectedImagesBase64.toList()) {
        selectedImagesBase64.mapNotNull { ImageUtils.decodeBase64ToImageBitmap(it) }
    }
    val canSubmit = gameName.isNotBlank() &&
        priceText.isNotBlank() &&
        details.isNotBlank() &&
        whatsapp.isNotBlank() &&
        selectedImagesBase64.isNotEmpty() &&
        !isEncodingImages &&
        !isSubmitting

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceCard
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
                text = strings.sellAccountBtn,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )

            // Game Name Input + Live AI Icon Preview
            OutlinedTextField(
                value = gameName,
                onValueChange = { gameName = it },
                label = { Text(strings.accountGameNameLabel) },
                placeholder = { Text(strings.accountGameNameHint, color = palette.textSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = palette.glassBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedContainerColor = palette.surfaceElevated,
                    unfocusedContainerColor = palette.surfaceElevated
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("listing_game_name_input")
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
                            val iconUrl = resolvedIcon?.iconUrl.orEmpty()
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.surfaceElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                if (iconUrl.isNotBlank()) {
                                    SubcomposeAsyncImage(
                                        model = ImageRequest.Builder(context).data(iconUrl).crossfade(true).build(),
                                        contentDescription = resolvedIcon?.canonicalTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CyberViolet)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = resolvedIcon?.canonicalTitle.orEmpty(),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = strings.resolvedGameIconBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberViolet
                                )
                            }
                        }
                    }
                }
            }

            // Photo Picker (Zero-permission PickMultipleVisualMedia / PickVisualMedia up to 3 photos)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.accountPhotoLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
                Text(
                    text = "${selectedImagesBase64.size} / 3",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (selectedImagesBase64.isNotEmpty()) EmeraldPulse else palette.textSecondary
                )
            }
            if (decodedPreviews.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(decodedPreviews, key = { idx, _ -> "preview_$idx" }) { idx, bmp ->
                        Box(
                            modifier = Modifier
                                .size(width = 160.dp, height = 104.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            Image(
                                bitmap = bmp,
                                contentDescription = "${strings.accountPhotoLabel} ${idx + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        if (idx in selectedImagesBase64.indices) {
                                            selectedImagesBase64.removeAt(idx)
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = strings.removeFromFavorites,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (!photoErrorMessage.isNullOrBlank()) {
                Text(
                    text = photoErrorMessage.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonRose
                )
            }
            if (selectedImagesBase64.size < 3) {
                GlassPill(
                    text = if (isEncodingImages) {
                        if (strings.isArabic) "جارٍ تجهيز الصور..." else "Processing photos..."
                    } else {
                        "${strings.pickAccountPhotoBtn} (${selectedImagesBase64.size}/3)"
                    },
                    icon = Icons.Rounded.AddPhotoAlternate,
                    accentColor = ElectricCyan,
                    selected = selectedImagesBase64.isNotEmpty(),
                    modifier = Modifier.testTag("pick_account_photo_btn"),
                    onClick = {
                        if (!isEncodingImages) {
                            if (selectedImagesBase64.size <= 1) {
                                multiPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            } else {
                                singlePhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        }
                    }
                )
            }

            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text(strings.accountPriceLabel) },
                placeholder = { Text(strings.accountPriceHint, color = palette.textSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = palette.glassBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedContainerColor = palette.surfaceElevated,
                    unfocusedContainerColor = palette.surfaceElevated
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("listing_price_input")
            )

            OutlinedTextField(
                value = details,
                onValueChange = { details = it },
                label = { Text(strings.accountDetailsLabel) },
                placeholder = { Text(strings.accountDetailsHint, color = palette.textSecondary) },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = palette.glassBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedContainerColor = palette.surfaceElevated,
                    unfocusedContainerColor = palette.surfaceElevated
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("listing_details_input")
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SunsetAmber.copy(alpha = 0.12f),
                border = BorderStroke(0.75.dp, SunsetAmber.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = SunsetAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.sellerPrivatePrivacyNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }

            OutlinedTextField(
                value = whatsapp,
                onValueChange = { whatsapp = it },
                label = { Text(strings.sellerWhatsappPrivateLabel) },
                placeholder = { Text(strings.sellerWhatsappPrivateHint, color = palette.textSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SunsetAmber,
                    unfocusedBorderColor = palette.glassBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedContainerColor = palette.surfaceElevated,
                    unfocusedContainerColor = palette.surfaceElevated
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("listing_whatsapp_input")
            )

            OutlinedTextField(
                value = facebook,
                onValueChange = { facebook = it },
                placeholder = { Text(strings.sellerFacebookPrivateHint, color = palette.textSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SunsetAmber,
                    unfocusedBorderColor = palette.glassBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedContainerColor = palette.surfaceElevated,
                    unfocusedContainerColor = palette.surfaceElevated
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = otherContact,
                onValueChange = { otherContact = it },
                placeholder = { Text(strings.sellerOtherContactHint, color = palette.textSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SunsetAmber,
                    unfocusedBorderColor = palette.glassBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedContainerColor = palette.surfaceElevated,
                    unfocusedContainerColor = palette.surfaceElevated
                ),
                modifier = Modifier.fillMaxWidth()
            )

            GlassPrimaryButton(
                text = strings.sellAccountBtn,
                icon = Icons.AutoMirrored.Rounded.Send,
                accentGradient = listOf(EmeraldPulse, ElectricCyan),
                enabled = canSubmit,
                onClick = {
                    isSubmitting = true
                    onPublish(
                        gameName,
                        priceText,
                        details,
                        selectedImagesBase64.toList(),
                        whatsapp,
                        facebook,
                        otherContact
                    ) {
                        isSubmitting = false
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("publish_account_listing_btn")
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
