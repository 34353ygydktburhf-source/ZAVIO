package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.model.CommunityComment
import com.example.data.model.CommunityPost
import com.example.data.model.SellerContactPrivate
import com.example.data.model.resolvedImagesBase64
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
import com.example.ui.viewmodel.DataState
import com.example.util.ChatModerationHelper
import com.example.util.DeviceAnalyzer
import com.example.util.ImageUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountListingDetailSheet(
    post: CommunityPost,
    likeCount: Int,
    isLikedByMe: Boolean,
    isOwner: Boolean,
    isDeveloper: Boolean,
    timeText: String,
    privateContact: SellerContactPrivate?,
    commentsState: DataState<List<CommunityComment>>,
    onLoadPrivateContact: () -> Unit,
    onToggleLike: () -> Unit,
    onAddComment: (body: String, onDone: () -> Unit) -> Unit,
    onStartTradeChat: () -> Unit,
    onUpdateStatus: (String) -> Unit,
    onRequestDelete: () -> Unit,
    onOpenGameDetail: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val canSeePrivateContact = isDeveloper || isOwner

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
    var fullscreenPhotoIndex by remember { mutableStateOf<Int?>(null) }
    var commentDraft by remember { mutableStateOf("") }

    val (statusLabel, statusColor) = when (post.listingStatus) {
        "IN_ESCROW" -> strings.listingStatusInEscrow to SunsetAmber
        "SOLD" -> strings.listingStatusSold to NeonRose
        else -> strings.listingStatusAvailable to EmeraldPulse
    }

    val comments = (commentsState as? DataState.Success)?.data.orEmpty()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceCard,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Sticky Social Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ListingAuthorAvatar(
                    authorName = post.authorName,
                    isDeveloperAuthor = post.authorRole == "DEVELOPER",
                    size = 44.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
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
                        if (timeText.isNotBlank()) {
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = statusColor.copy(alpha = 0.14f),
                            border = BorderStroke(0.75.dp, statusColor.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(statusColor)
                                )
                                Text(
                                    text = statusLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = statusColor,
                                    softWrap = false,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (isOwner || isDeveloper) {
                    IconButton(
                        onClick = onRequestDelete,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("pda_delete_listing_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = strings.deletePostLabel,
                            tint = NeonRose
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("pda_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.closeLabel,
                        tint = palette.textSecondary
                    )
                }
            }

            HorizontalDivider(color = palette.glassBorder.copy(alpha = 0.45f))

            // Scrollable Account Inspection Content + Live Comments
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Swipeable Gallery + Thumbnail Strip
                if (decodedBitmaps.isNotEmpty()) {
                    val pagerState = rememberPagerState(pageCount = { decodedBitmaps.size })

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .clip(RoundedCornerShape(18.dp))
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
                                    .clickable { fullscreenPhotoIndex = page }
                            )
                        }

                        if (post.listingStatus == "SOLD") {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = NeonRose.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = strings.listingStatusSold,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.62f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .clip(CircleShape)
                                .clickable { fullscreenPhotoIndex = pagerState.currentPage }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fullscreen,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${pagerState.currentPage + 1} / ${decodedBitmaps.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    if (decodedBitmaps.size > 1) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(decodedBitmaps, key = { idx, _ -> "${post.id}_thumb_$idx" }) { idx, bmp ->
                                val isSelected = pagerState.currentPage == idx
                                Image(
                                    bitmap = bmp,
                                    contentDescription = "${post.gameTitle} ${idx + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 76.dp, height = 56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = if (isSelected) 2.dp else 0.75.dp,
                                            color = if (isSelected) ElectricCyan else palette.glassBorder,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            scope.launch { pagerState.animateScrollToPage(idx) }
                                        }
                                )
                            }
                        }
                    }
                }

                // Price + Escrow Protection Highlight
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceElevated,
                    border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (post.priceText.isNotBlank()) {
                                Text(
                                    text = post.priceText,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ElectricCyan
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = EmeraldPulse.copy(alpha = 0.14f),
                                border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = EmeraldPulse,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = strings.escrowVerifiedTag,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = EmeraldPulse
                                    )
                                }
                            }
                        }
                        Text(
                            text = strings.escrowSafetyNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }

                // Linked Game Row
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceElevated,
                    border = BorderStroke(0.75.dp, palette.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GameIconUrlAvatar(
                            gameTitle = post.gameTitle,
                            iconUrl = post.gameIconUrl,
                            size = 46.dp,
                            shape = RoundedCornerShape(13.dp)
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = post.gameTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (post.gameId.isNotBlank()) {
                            GlassPill(
                                text = strings.openGamePageBtn,
                                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                accentColor = ElectricCyan,
                                selected = false,
                                onClick = {
                                    onDismiss()
                                    onOpenGameDetail(post.gameId)
                                }
                            )
                        }
                    }
                }

                // Full Account Specs
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.accountSpecsHeader,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceElevated,
                        border = BorderStroke(0.75.dp, palette.glassBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = post.body,
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.textPrimary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                // Owner / Developer Status Controls + Private Seller Contact
                if (isOwner || isDeveloper) {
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

                if (canSeePrivateContact && privateContact != null && privateContact.whatsappNumber.isNotBlank()) {
                    val waUrl = remember(privateContact.whatsappNumber) {
                        ChatModerationHelper.formatWhatsappUrl(privateContact.whatsappNumber)
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SunsetAmber.copy(alpha = 0.12f),
                        border = BorderStroke(0.75.dp, SunsetAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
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
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = SunsetAmber
                                )
                            }
                            Text(
                                text = "WhatsApp: ${privateContact.whatsappNumber}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary
                            )
                            if (privateContact.facebookUrl.isNotBlank()) {
                                Text(
                                    text = "Facebook: ${privateContact.facebookUrl}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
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
                                Spacer(Modifier.height(2.dp))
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

                // Live Social Comments Stream
                HorizontalDivider(color = palette.glassBorder.copy(alpha = 0.45f))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.commentsTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                    if (comments.isNotEmpty()) {
                        Surface(
                            shape = CircleShape,
                            color = ElectricCyan.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${comments.size}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                when (commentsState) {
                    is DataState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ElectricCyan, modifier = Modifier.size(28.dp))
                        }
                    }
                    is DataState.Error -> {
                        Text(
                            text = commentsState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonRose
                        )
                    }
                    is DataState.Success -> {
                        if (comments.isEmpty()) {
                            Text(
                                text = strings.noCommentsYet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            comments.forEach { comment ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.surfaceElevated,
                                    border = BorderStroke(0.75.dp, palette.glassBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        ListingAuthorAvatar(
                                            authorName = comment.authorName,
                                            isDeveloperAuthor = comment.authorRole == "DEVELOPER",
                                            size = 32.dp
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = comment.authorName,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = if (comment.authorRole == "DEVELOPER") SunsetAmber else ElectricCyan
                                                )
                                                if (comment.authorRole == "DEVELOPER") {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Verified,
                                                        contentDescription = null,
                                                        tint = SunsetAmber,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = comment.body,
                                                style = MaterialTheme.typography.bodyMedium,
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

            // Sticky Bottom Comment Composer + Trade Chat CTA
            Surface(
                color = palette.surfaceCard,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = palette.glassBorder.copy(alpha = 0.45f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isLikedByMe) NeonRose.copy(alpha = 0.16f) else palette.surfaceElevated,
                            border = BorderStroke(
                                0.75.dp,
                                if (isLikedByMe) NeonRose.copy(alpha = 0.5f) else palette.glassBorder
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onToggleLike)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isLikedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (isLikedByMe) NeonRose else palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "$likeCount",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isLikedByMe) NeonRose else palette.textSecondary
                                )
                            }
                        }

                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it },
                            placeholder = { Text(strings.commentHint, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = palette.glassBorder,
                                focusedTextColor = palette.textPrimary,
                                unfocusedTextColor = palette.textPrimary,
                                focusedContainerColor = palette.surfaceElevated,
                                unfocusedContainerColor = palette.surfaceElevated
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pda_comment_input")
                        )

                        Surface(
                            shape = CircleShape,
                            color = if (commentDraft.isNotBlank()) EmeraldPulse else palette.surfaceElevated,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(enabled = commentDraft.isNotBlank()) {
                                    onAddComment(commentDraft) {
                                        commentDraft = ""
                                    }
                                }
                                .testTag("pda_comment_send")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = strings.sendReply,
                                    tint = if (commentDraft.isNotBlank()) Color.Black else palette.textSecondary
                                )
                            }
                        }
                    }

                    if (!isOwner && post.listingStatus != "SOLD") {
                        GlassPrimaryButton(
                            text = strings.startTradeChatBtn,
                            icon = Icons.Rounded.Forum,
                            accentGradient = listOf(EmeraldPulse, ElectricCyan),
                            onClick = {
                                onDismiss()
                                onStartTradeChat()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pda_start_trade_chat_${post.id}")
                        )
                    }
                }
            }
        }
    }

    val startPage = fullscreenPhotoIndex
    if (startPage != null && decodedBitmaps.isNotEmpty()) {
        FullscreenPhotoGalleryDialog(
            bitmaps = decodedBitmaps,
            initialPage = startPage.coerceIn(0, decodedBitmaps.lastIndex),
            title = post.gameTitle,
            onDismiss = { fullscreenPhotoIndex = null }
        )
    }
}

@Composable
internal fun FullscreenPhotoGalleryDialog(
    bitmaps: List<ImageBitmap>,
    initialPage: Int,
    title: String,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { bitmaps.size })

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.96f))
                .testTag("fullscreen_photo_gallery")
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = bitmaps[page],
                        contentDescription = "$title ${page + 1}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .smoothBlurSwipePage(pagerState, page)
                            .padding(horizontal = 8.dp, vertical = 56.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${bitmaps.size}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_fullscreen_photo_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeLabel,
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}
