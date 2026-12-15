package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.CommunityPost
import com.example.data.model.GameDossier
import com.example.data.model.SellerContactPrivate
import com.example.data.model.resolvedImagesBase64
import com.example.data.repository.ResolvedGameIcon
import com.example.i18n.LocalAppStrings
import com.example.ui.components.GameIconUrlAvatar
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.smoothBlurSwipePage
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
fun ListingAuthorAvatar(
    authorName: String,
    isDeveloperAuthor: Boolean,
    size: Dp = 42.dp,
    authorPhotoBase64: String = ""
) {
    val palette = ZavioTheme.colors
    val initial = remember(authorName) {
        authorName.trim().firstOrNull()?.uppercase() ?: "Z"
    }
    val decodedPhoto = remember(authorPhotoBase64) {
        if (authorPhotoBase64.isNotBlank()) ImageUtils.decodeBase64ToImageBitmap(authorPhotoBase64) else null
    }
    val ringBrush = if (isDeveloperAuthor) {
        Brush.linearGradient(listOf(palette.accentAmber, palette.accentViolet))
    } else {
        Brush.linearGradient(listOf(palette.accentViolet, palette.accentBlue))
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(ringBrush)
            .padding(2.dp)
            .clip(CircleShape)
            .background(palette.surfaceElevated),
        contentAlignment = Alignment.Center
    ) {
        when {
            decodedPhoto != null -> {
                Image(
                    bitmap = decodedPhoto,
                    contentDescription = authorName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            isDeveloperAuthor -> {
                Image(
                    painter = painterResource(id = R.drawable.img_developer_avatar),
                    contentDescription = authorName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.accentBlue
                )
            }
        }
    }
}

@Composable
fun SocialPostActionBar(
    postId: String,
    likeCount: Int,
    isLikedByMe: Boolean,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    trailingAction: (@Composable RowScope.() -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isLikedByMe) NeonRose.copy(alpha = 0.14f) else palette.surfaceElevated.copy(alpha = 0.65f),
                border = BorderStroke(
                    0.75.dp,
                    if (isLikedByMe) NeonRose.copy(alpha = 0.45f) else palette.glassBorder.copy(alpha = 0.6f)
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onToggleLike)
                    .testTag("like_post_$postId")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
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
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isLikedByMe) NeonRose else palette.textSecondary
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = palette.surfaceElevated.copy(alpha = 0.65f),
                border = BorderStroke(0.75.dp, palette.glassBorder.copy(alpha = 0.6f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onOpenComments)
                    .testTag("comment_post_$postId")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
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

        if (trailingAction != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                content = trailingAction
            )
        }
    }
}

@Composable
fun DeletePostConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceCard,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textSecondary,
        title = {
            Text(
                text = strings.deleteConfirmTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Text(
                text = strings.deleteConfirmBody,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = NeonRose),
                modifier = Modifier.testTag("confirm_delete_post_btn")
            ) {
                Text(
                    text = strings.confirmDeleteBtn,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = palette.textSecondary)
            ) {
                Text(text = strings.cancelBtn)
            }
        }
    )
}

@Composable
fun AccountListingCard(
    post: CommunityPost,
    isOwner: Boolean,
    isDeveloper: Boolean,
    timeText: String,
    privateContact: SellerContactPrivate?,
    onLoadPrivateContact: () -> Unit,
    onOpenDetail: () -> Unit,
    onStartTradeChat: () -> Unit,
    onUpdateStatus: (String) -> Unit,
    onDelete: () -> Unit,
    onOpenGameDetail: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val context = LocalContext.current
    val canSeePrivateContact = isDeveloper || isOwner
    var showOverflowMenu by remember { mutableStateOf(false) }
    var fullscreenPhotoPage by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(post.id, canSeePrivateContact) {
        if (canSeePrivateContact && privateContact == null) {
            onLoadPrivateContact()
        }
    }

    val rawImages = remember(post.id, post.imageBase64, post.imagesBase64) {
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

    @Composable
    fun ListingOverflowMenuButton(iconTint: Color) {
        Box {
            IconButton(
                onClick = { showOverflowMenu = true },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("listing_more_btn_${post.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = strings.inspectAccountBtn,
                    tint = iconTint
                )
            }

            DropdownMenu(
                expanded = showOverflowMenu,
                onDismissRequest = { showOverflowMenu = false },
                containerColor = palette.surfaceCard
            ) {
                DropdownMenuItem(
                    text = { Text(strings.inspectAccountBtn, color = palette.textPrimary) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, tint = ElectricCyan)
                    },
                    onClick = {
                        showOverflowMenu = false
                        onOpenDetail()
                    }
                )
                if (post.gameId.isNotBlank()) {
                    DropdownMenuItem(
                        text = { Text(strings.openGamePageBtn, color = palette.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = CyberViolet)
                        },
                        onClick = {
                            showOverflowMenu = false
                            onOpenGameDetail(post.gameId)
                        }
                    )
                }
                if (isOwner || isDeveloper) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (post.listingStatus != "SOLD") strings.markAsSoldBtn else strings.markAsAvailableBtn,
                                color = palette.textPrimary
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (post.listingStatus != "SOLD") NeonRose else EmeraldPulse
                            )
                        },
                        onClick = {
                            showOverflowMenu = false
                            onUpdateStatus(if (post.listingStatus != "SOLD") "SOLD" else "AVAILABLE")
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(strings.deletePostLabel, color = NeonRose) },
                        leadingIcon = {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = NeonRose)
                        },
                        onClick = {
                            showOverflowMenu = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("account_listing_card_${post.id}")
    ) {
        if (decodedBitmaps.isNotEmpty()) {
            // 1. Frameless Edge-to-Edge Media Showcase with Top Inner Dark Gradient + Avatar + Name + Dots
            val pagerState = rememberPagerState(pageCount = { decodedBitmaps.size })

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(palette.surfaceElevated)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    Image(
                        bitmap = decodedBitmaps[page],
                        contentDescription = "${post.gameTitle} ${page + 1}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .smoothBlurSwipePage(pagerState, page)
                            .clickable { fullscreenPhotoPage = page }
                    )
                }

                // Top dark gradient scrim so avatar, username, and overflow dots stay legible over any photo
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.78f),
                                    Color.Black.copy(alpha = 0.36f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Subtle bottom scrim for pager indicators & full-photo expand icon
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.56f))
                            )
                        )
                )

                // Overlaid Author Row (Avatar + Name + Status/Time + Dots)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(start = 14.dp, end = 4.dp, top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ListingAuthorAvatar(
                        authorName = post.authorName,
                        isDeveloperAuthor = post.authorRole == "DEVELOPER",
                        size = 40.dp
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = post.authorName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (post.authorRole == "DEVELOPER") {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = strings.accountRoleDeveloper,
                                    tint = SunsetAmber,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                            if (timeText.isNotEmpty()) {
                                Text(
                                    text = "• $timeText",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.82f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    ListingOverflowMenuButton(iconTint = Color.White)
                }

                // Bottom-end expand indicator & multi-photo counter
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.56f))
                        .clickable { fullscreenPhotoPage = pagerState.currentPage }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fullscreen,
                        contentDescription = strings.viewFullPhotoDesc,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    if (decodedBitmaps.size > 1) {
                        Text(
                            text = "${pagerState.currentPage + 1}/${decodedBitmaps.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }

                if (decodedBitmaps.size > 1) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(decodedBitmaps.size) { index ->
                            val isCurrent = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .height(5.dp)
                                    .width(if (isCurrent) 16.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(if (isCurrent) ElectricCyan else Color.White.copy(alpha = 0.5f))
                            )
                        }
                    }
                }
            }
        } else {
            // Fallback clean non-overlaid author header when listing has no photo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 6.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ListingAuthorAvatar(
                    authorName = post.authorName,
                    isDeveloperAuthor = post.authorRole == "DEVELOPER",
                    size = 42.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (post.authorRole == "DEVELOPER") {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = strings.accountRoleDeveloper,
                                tint = SunsetAmber,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = statusColor
                        )
                        if (timeText.isNotEmpty()) {
                            Text(
                                text = "• $timeText",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                ListingOverflowMenuButton(iconTint = palette.textSecondary)
            }
        }

        // 2. Social Marketplace Details & Inquire Footer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenDetail)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Game Icon + Title + Verified Escrow + Price Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = post.gameId.isNotBlank()) {
                            if (post.gameId.isNotBlank()) onOpenGameDetail(post.gameId)
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameIconUrlAvatar(
                        gameTitle = post.gameTitle,
                        iconUrl = post.gameIconUrl,
                        size = 40.dp,
                        shape = RoundedCornerShape(11.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = post.gameTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = EmeraldPulse,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = strings.escrowVerifiedTag,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = EmeraldPulse,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (post.priceText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ElectricCyan.copy(alpha = 0.14f),
                        border = BorderStroke(0.85.dp, ElectricCyan.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = post.priceText,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = ElectricCyan,
                            softWrap = false,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Caption + Read More
            if (post.body.isNotBlank()) {
                var hasOverflow by remember(post.id, post.body) { mutableStateOf(false) }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = post.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { result ->
                            if (result.hasVisualOverflow) {
                                hasOverflow = true
                            }
                        }
                    )
                    if (hasOverflow) {
                        Text(
                            text = strings.readMoreLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan,
                            modifier = Modifier.clickable(onClick = onOpenDetail)
                        )
                    }
                }
            }

            // Private Contact Lock Strip (Owner / Developer only)
            if (canSeePrivateContact && privateContact != null && privateContact.whatsappNumber.isNotBlank()) {
                val waUrl = remember(privateContact.whatsappNumber) {
                    ChatModerationHelper.formatWhatsappUrl(privateContact.whatsappNumber)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SunsetAmber.copy(alpha = 0.10f),
                    border = BorderStroke(0.75.dp, SunsetAmber.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenDetail)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = SunsetAmber,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${strings.privateContactHint} • ${privateContact.whatsappNumber}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SunsetAmber,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isDeveloper && waUrl != null) {
                            Surface(
                                shape = CircleShape,
                                color = EmeraldPulse.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { DeviceAnalyzer.openExternalUrl(context, waUrl) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = strings.openWhatsappChatBtn,
                                        tint = EmeraldPulse,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "WhatsApp",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = EmeraldPulse
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Footer Action Bar: Inspect Details + Owner Status Toggle + Primary "Inquire" -> Chat CTA (No Like/Comment clutter)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.surfaceElevated.copy(alpha = 0.7f),
                        border = BorderStroke(0.75.dp, palette.glassBorder.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onOpenDetail)
                            .testTag("inspect_listing_${post.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = strings.inspectAccountBtn,
                                tint = ElectricCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.inspectAccountBtn,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textPrimary,
                                softWrap = false
                            )
                        }
                    }

                    if (isOwner || isDeveloper) {
                        GlassPill(
                            text = if (post.listingStatus != "SOLD") strings.markAsSoldBtn else strings.markAsAvailableBtn,
                            icon = Icons.Rounded.CheckCircle,
                            accentColor = if (post.listingStatus != "SOLD") NeonRose else EmeraldPulse,
                            selected = false,
                            onClick = {
                                onUpdateStatus(if (post.listingStatus != "SOLD") "SOLD" else "AVAILABLE")
                            }
                        )
                    }
                }

                if (!isOwner && post.listingStatus != "SOLD") {
                    Surface(
                        shape = CircleShape,
                        color = Color.Transparent,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(listOf(EmeraldPulse, ElectricCyan))
                            )
                            .clickable(onClick = onStartTradeChat)
                            .testTag("start_trade_chat_${post.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forum,
                                contentDescription = strings.listingInquireBtn,
                                tint = Color.Black,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = strings.listingInquireBtn,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.Black,
                                softWrap = false
                            )
                        }
                    }
                } else if (post.listingStatus == "SOLD") {
                    Surface(
                        shape = CircleShape,
                        color = NeonRose.copy(alpha = 0.14f),
                        border = BorderStroke(0.75.dp, NeonRose.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = strings.listingStatusSold,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = NeonRose,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            thickness = 0.75.dp,
            color = palette.borderDim.copy(alpha = 0.55f)
        )
    }

    val previewPage = fullscreenPhotoPage
    if (previewPage != null && decodedBitmaps.isNotEmpty()) {
        FullscreenPhotoGalleryDialog(
            bitmaps = decodedBitmaps,
            initialPage = previewPage.coerceIn(0, decodedBitmaps.lastIndex),
            title = post.gameTitle,
            onDismiss = { fullscreenPhotoPage = null }
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAdminPostSheet(
    catalogGames: List<GameDossier>,
    onResolveGameIcon: (rawGameName: String, onResult: (ResolvedGameIcon) -> Unit) -> Unit = { _, _ -> },
    onDismiss: () -> Unit,
    onPublish: (
        gameId: String,
        gameTitle: String,
        title: String,
        topic: String,
        body: String,
        imagesBase64: List<String>,
        onResult: (Boolean) -> Unit
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var chosenTopic by remember { mutableStateOf("ANNOUNCEMENT") }
    var chosenGame by remember { mutableStateOf<GameDossier?>(null) }
    var customGameName by remember { mutableStateOf("") }
    var resolvedCustomIcon by remember { mutableStateOf<ResolvedGameIcon?>(null) }
    var isResolvingCustomIcon by remember { mutableStateOf(false) }
    var headline by remember { mutableStateOf("") }
    var postBody by remember { mutableStateOf("") }
    val selectedImagesBase64 = remember { mutableStateListOf<String>() }
    var isEncodingImages by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    LaunchedEffect(customGameName, chosenGame) {
        val clean = customGameName.trim()
        if (chosenGame != null || clean.length < 3) {
            resolvedCustomIcon = null
            isResolvingCustomIcon = false
            return@LaunchedEffect
        }
        delay(550L)
        isResolvingCustomIcon = true
        onResolveGameIcon(clean) { result ->
            resolvedCustomIcon = result
            isResolvingCustomIcon = false
        }
    }

    suspend fun appendEncodedUris(uris: List<android.net.Uri>) {
        if (uris.isEmpty()) return
        isEncodingImages = true
        for (uri in uris) {
            if (selectedImagesBase64.size >= 3) break
            ImageUtils.encodeUriToJpegBase64(
                context = context,
                uri = uri,
                maxDimPx = 640,
                maxBase64Chars = 140_000
            ).onSuccess { encoded ->
                if (selectedImagesBase64.size < 3) selectedImagesBase64.add(encoded)
            }
        }
        isEncodingImages = false
    }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(3)
    ) { uris ->
        if (uris.isNotEmpty()) scope.launch { appendEncodedUris(uris) }
    }
    val singlePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) scope.launch { appendEncodedUris(listOf(uri)) }
    }
    val decodedPreviews = remember(selectedImagesBase64.size, selectedImagesBase64.toList()) {
        selectedImagesBase64.mapNotNull { ImageUtils.decodeBase64ToImageBitmap(it) }
    }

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
                        text = localizedCommunityTopic(t, strings.isArabic),
                        accentColor = SunsetAmber,
                        selected = chosenTopic == t,
                        onClick = { chosenTopic = t }
                    )
                }
            }

            Text(
                text = if (strings.isArabic) {
                    "ربط بلعبة (اختياري — اكتب اسم أي لعبة حتى لو غير موجودة)"
                } else {
                    "Link a game (Optional — type any game even if unlisted)"
                },
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary
            )
            OutlinedTextField(
                value = customGameName,
                onValueChange = { typed ->
                    customGameName = typed
                    val matched = catalogGames.firstOrNull {
                        it.title.equals(typed.trim(), ignoreCase = true) ||
                            it.titleAr.equals(typed.trim(), ignoreCase = true)
                    }
                    chosenGame = matched
                },
                placeholder = {
                    Text(
                        if (strings.isArabic) "مثال: PUBG أو أي لعبة أخرى..." else "e.g. PUBG or any other game...",
                        color = palette.textSecondary
                    )
                },
                singleLine = true,
                trailingIcon = {
                    if (customGameName.isNotBlank()) {
                        IconButton(onClick = {
                            customGameName = ""
                            chosenGame = null
                            resolvedCustomIcon = null
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = if (strings.isArabic) "مسح" else "Clear",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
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
                    .testTag("admin_post_game_input")
            )
            if (isResolvingCustomIcon || resolvedCustomIcon != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ElectricCyan.copy(alpha = 0.12f),
                    border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isResolvingCustomIcon) {
                            CircularProgressIndicator(
                                color = ElectricCyan,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = strings.resolvingGameIcon,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        } else if (resolvedCustomIcon != null) {
                            GameIconUrlAvatar(
                                gameTitle = resolvedCustomIcon?.canonicalTitle ?: customGameName,
                                iconUrl = resolvedCustomIcon?.iconUrl.orEmpty(),
                                size = 36.dp,
                                shape = RoundedCornerShape(10.dp)
                            )
                            Text(
                                text = resolvedCustomIcon?.canonicalTitle?.ifBlank { customGameName } ?: customGameName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(catalogGames.take(12), key = { it.id }) { g ->
                    val label = if (strings.isArabic) g.titleAr else g.title
                    GlassPill(
                        text = label,
                        accentColor = ElectricCyan,
                        selected = chosenGame?.id == g.id,
                        onClick = {
                            if (chosenGame?.id == g.id) {
                                chosenGame = null
                                customGameName = ""
                            } else {
                                chosenGame = g
                                customGameName = label
                                resolvedCustomIcon = null
                            }
                        }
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

            if (decodedPreviews.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(decodedPreviews, key = { idx, _ -> "admin_photo_$idx" }) { idx, bmp ->
                        Box(
                            modifier = Modifier
                                .size(width = 148.dp, height = 98.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            Image(
                                bitmap = bmp,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(26.dp)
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
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (selectedImagesBase64.size < 3) {
                GlassPill(
                    text = if (isEncodingImages) {
                        if (strings.isArabic) "جارٍ تجهيز الصور..." else "Processing photos..."
                    } else {
                        val label = if (strings.isArabic) "إرفاق صور (اختياري)" else "Add Photos (Optional)"
                        "$label (${selectedImagesBase64.size}/3)"
                    },
                    icon = Icons.Rounded.AddPhotoAlternate,
                    accentColor = SunsetAmber,
                    selected = selectedImagesBase64.isNotEmpty(),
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

            GlassPrimaryButton(
                text = strings.publishAdminPostBtn,
                icon = Icons.AutoMirrored.Rounded.Send,
                accentGradient = listOf(SunsetAmber, ElectricCyan),
                enabled = postBody.isNotBlank() && !isEncodingImages && !isSubmitting,
                onClick = {
                    isSubmitting = true
                    val gId = chosenGame?.id ?: resolvedCustomIcon?.gameId.orEmpty()
                    val gTitle = chosenGame?.let { if (strings.isArabic) it.titleAr else it.title }
                        ?: resolvedCustomIcon?.canonicalTitle?.ifBlank { customGameName.trim() }
                        ?: customGameName.trim()
                    onPublish(gId, gTitle, headline, chosenTopic, postBody, selectedImagesBase64.toList()) { success ->
                        isSubmitting = false
                        if (success) onDismiss()
                    }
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
        onResult: (Boolean) -> Unit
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
    var selectedCurrency by remember { mutableStateOf("EGP") } // "EGP" or "USD"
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
                            GameIconUrlAvatar(
                                gameTitle = resolvedIcon?.canonicalTitle ?: gameName,
                                iconUrl = iconUrl,
                                size = 40.dp,
                                shape = RoundedCornerShape(11.dp)
                            )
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

            // Price Input + Currency Selector (EGP / USD)
            val formattedPricePreview = remember(priceText, selectedCurrency, strings.isArabic) {
                val clean = priceText.trim()
                if (clean.isBlank()) "" else when (selectedCurrency) {
                    "USD" -> if (clean.contains("$") || clean.contains("USD", ignoreCase = true)) clean else "$$clean"
                    else -> if (clean.contains("ج.م") || clean.contains("جنيه") || clean.contains("EGP", ignoreCase = true)) {
                        clean
                    } else {
                        if (strings.isArabic) "$clean ج.م" else "$clean EGP"
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text(strings.accountPriceLabel) },
                    placeholder = {
                        Text(
                            text = if (selectedCurrency == "USD") "25" else "1500",
                            color = palette.textSecondary
                        )
                    },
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
                    trailingIcon = {
                        if (formattedPricePreview.isNotBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = ElectricCyan.copy(alpha = 0.16f),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text(
                                    text = formattedPricePreview,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ElectricCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("listing_price_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassPill(
                        text = strings.currencyEgpLabel,
                        accentColor = EmeraldPulse,
                        selected = selectedCurrency == "EGP",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("listing_currency_egp"),
                        onClick = { selectedCurrency = "EGP" }
                    )
                    GlassPill(
                        text = strings.currencyUsdLabel,
                        accentColor = ElectricCyan,
                        selected = selectedCurrency == "USD",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("listing_currency_usd"),
                        onClick = { selectedCurrency = "USD" }
                    )
                }
            }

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
                    val finalPrice = formattedPricePreview.ifBlank { priceText.trim() }
                    onPublish(
                        gameName,
                        finalPrice,
                        details,
                        selectedImagesBase64.toList(),
                        whatsapp,
                        facebook,
                        otherContact
                    ) { success ->
                        isSubmitting = false
                        if (success) onDismiss()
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
