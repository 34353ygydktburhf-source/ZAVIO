package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CommunityPost
import com.example.data.model.GameDossier
import com.example.data.model.SellerContactPrivate
import com.example.data.model.resolvedImagesBase64
import com.example.data.repository.ResolvedGameIcon
import com.example.i18n.LocalAppStrings
import com.example.ui.components.GameBannerImage
import com.example.ui.components.GameIconImage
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

/**
 * Editorial social post layout matching the sculptural notched-avatar + carved bottom-end action dock
 * reference aesthetic. Zero harsh divider lines — posts breathe through organic vertical spacing.
 */
@Composable
fun NotchedEditorialPostFrame(
    authorName: String,
    authorPhotoBase64: String = "",
    isDeveloperAuthor: Boolean,
    isPinned: Boolean = false,
    isTopDiscussed: Boolean = false,
    onAuthorClick: (() -> Unit)? = null,
    authorClickTestTag: String? = null,
    modifier: Modifier = Modifier,
    headerTrailing: @Composable RowScope.() -> Unit = {},
    mediaContent: @Composable BoxScope.() -> Unit,
    notchActions: @Composable RowScope.() -> Unit,
    belowMediaContent: @Composable () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val mediaShape = RoundedCornerShape(26.dp)
    val dockShape = RoundedCornerShape(topStart = 22.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // 1. Large Rounded Media Container offset down so the circular avatar carves into its top-start corner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 34.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(mediaShape)
                        .background(palette.surfaceCard),
                    content = mediaContent
                )

                // 2. Signature Bottom-End Carved Action Dock blending seamlessly into page canvas
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .clip(dockShape)
                        .background(palette.background)
                        .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    content = notchActions
                )
            }

            // 3. Top Author Row with Canvas-Haloed Circular Avatar Overlapping the Media Top-Start Edge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp, end = 2.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val authorModifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .then(if (onAuthorClick != null) Modifier.clickable(onClick = onAuthorClick) else Modifier)
                    .then(if (authorClickTestTag != null) Modifier.testTag(authorClickTestTag) else Modifier)

                Row(
                    modifier = authorModifier,
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Canvas-colored cutout halo ring around avatar
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(palette.background)
                            .padding(3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ListingAuthorAvatar(
                            authorName = authorName,
                            isDeveloperAuthor = isDeveloperAuthor,
                            size = 44.dp,
                            authorPhotoBase64 = authorPhotoBase64
                        )
                    }

                    // Username + developer badge + pinned/trending highlight cleanly aligned in the 34.dp header band
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = authorName.ifBlank { "Player" },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isDeveloperAuthor) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = strings.accountRoleDeveloper,
                                tint = palette.accentAmber,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        if (isPinned) {
                            Surface(
                                shape = CircleShape,
                                color = SunsetAmber.copy(alpha = 0.16f),
                                border = BorderStroke(0.75.dp, SunsetAmber.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = strings.pinnedBadge,
                                        tint = SunsetAmber,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = strings.pinnedBadge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SunsetAmber,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        } else if (isTopDiscussed) {
                            Surface(
                                shape = CircleShape,
                                color = ElectricCyan.copy(alpha = 0.14f),
                                border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.42f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = strings.topDiscussedBadge,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = strings.topDiscussedBadge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ElectricCyan,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                // Trailing compact actions (Developer Pin / Delete / More) inside an unclipped 34.dp header band
                Row(
                    modifier = Modifier.height(34.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    content = headerTrailing
                )
            }
        }

        // 4. Clean Editorial Metadata + Caption directly beneath the media (no borders or divider lines)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp, top = 9.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            belowMediaContent()
        }
    }
}

@Composable
fun EditorialCommunityPostCard(
    post: CommunityPost,
    matchedGame: GameDossier?,
    likeCount: Int,
    isLikedByMe: Boolean,
    isOwner: Boolean = false,
    isDeveloper: Boolean,
    canDelete: Boolean,
    isTopDiscussed: Boolean = false,
    authorPhotoBase64: String = post.authorPhotoBase64,
    timeText: String,
    onAuthorClick: () -> Unit = {},
    onQuickEdit: () -> Unit = {},
    onToggleLike: () -> Unit,
    onTogglePin: () -> Unit,
    onOpenComments: () -> Unit,
    onDelete: () -> Unit,
    onOpenGameDetail: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val isAdminPost = post.postSection == "ADMIN_POST" || (post.postSection.isBlank() && post.authorRole == "DEVELOPER")
    val accent = if (isAdminPost) palette.accentAmber else palette.accentBlue

    val rawImages = remember(post.id, post.imageBase64, post.imagesBase64) {
        post.resolvedImagesBase64()
    }
    val decodedBitmaps = remember(rawImages) {
        rawImages.mapNotNull { ImageUtils.decodeBase64ToImageBitmap(it) }
    }
    var fullscreenPhotoPage by remember { mutableStateOf<Int?>(null) }
    var isBodyExpanded by remember(post.id) { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }

    val topicLabel = remember(post.topic, strings.isArabic) {
        localizedCommunityTopic(post.topic, strings.isArabic)
    }

    NotchedEditorialPostFrame(
        authorName = post.authorName,
        authorPhotoBase64 = authorPhotoBase64,
        isDeveloperAuthor = post.authorRole == "DEVELOPER",
        isPinned = post.pinned,
        isTopDiscussed = isTopDiscussed,
        onAuthorClick = onAuthorClick,
        authorClickTestTag = "post_author_${post.id}",
        modifier = Modifier.testTag(if (isAdminPost) "admin_post_${post.id}" else "player_post_${post.id}"),
        headerTrailing = {
            if (isOwner || isDeveloper || canDelete) {
                Box {
                    IconButton(
                        onClick = { showOverflowMenu = true },
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("post_more_btn_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = strings.quickEditPostLabel,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { showOverflowMenu = false },
                        containerColor = palette.surfaceCard
                    ) {
                        if (isOwner) {
                            DropdownMenuItem(
                                text = { Text(strings.quickEditPostLabel, color = palette.textPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = palette.accentBlue)
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    onQuickEdit()
                                },
                                modifier = Modifier.testTag("quick_edit_post_${post.id}")
                            )
                        }
                        if (isDeveloper) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (post.pinned) strings.unpinPostLabel else strings.pinPostLabel,
                                        color = palette.textPrimary
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.PushPin, contentDescription = null, tint = palette.accentAmber)
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    onTogglePin()
                                },
                                modifier = Modifier.testTag("pin_post_${post.id}")
                            )
                        }
                        if (canDelete) {
                            DropdownMenuItem(
                                text = { Text(strings.deletePostLabel, color = palette.accentRose) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = palette.accentRose)
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    onDelete()
                                },
                                modifier = Modifier.testTag("delete_post_${post.id}")
                            )
                        }
                    }
                }
            }
        },
        mediaContent = {
            when {
                decodedBitmaps.isNotEmpty() -> {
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
                            val bmp = decodedBitmaps.getOrNull(page)
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = post.title.ifBlank { post.gameTitle },
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .smoothBlurSwipePage(pagerState, page)
                                        .clickable { fullscreenPhotoPage = page }
                                )
                            }
                        }

                        if (topicLabel.isNotBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.56f),
                                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.2f)),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = topicLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (decodedBitmaps.size > 1) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.54f))
                                    .clickable { fullscreenPhotoPage = pagerState.currentPage }
                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fullscreen,
                                    contentDescription = strings.viewFullPhotoDesc,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${pagerState.currentPage + 1}/${decodedBitmaps.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                matchedGame != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .clickable(enabled = post.gameId.isNotBlank()) {
                                if (post.gameId.isNotBlank()) onOpenGameDetail(post.gameId)
                            }
                    ) {
                        GameBannerImage(
                            game = matchedGame,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.25f),
                                            Color.Black.copy(alpha = 0.72f)
                                        )
                                    )
                                )
                        )
                        if (topicLabel.isNotBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.56f),
                                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.2f)),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = topicLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 12.dp, bottom = 12.dp, end = 112.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GameIconImage(
                                game = matchedGame,
                                size = 26.dp,
                                shape = RoundedCornerShape(7.dp)
                            )
                            Text(
                                text = if (strings.isArabic) matchedGame.titleAr else matchedGame.title,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                else -> {
                    // Sculptural Editorial Text Canvas when post has no photo or linked game banner
                    val canvasGradient = if (isAdminPost) {
                        Brush.linearGradient(
                            colors = listOf(
                                SunsetAmber.copy(alpha = if (palette.isDark) 0.24f else 0.16f),
                                CyberViolet.copy(alpha = if (palette.isDark) 0.22f else 0.12f),
                                palette.surfaceElevated
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(
                                ElectricCyan.copy(alpha = if (palette.isDark) 0.22f else 0.14f),
                                CyberViolet.copy(alpha = if (palette.isDark) 0.20f else 0.12f),
                                palette.surfaceElevated
                            )
                        )
                    }
                    var hasTextCardOverflow by remember(post.id, post.body) { mutableStateOf(false) }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 166.dp)
                            .animateContentSize()
                            .background(canvasGradient)
                            .border(0.75.dp, palette.glassBorder.copy(alpha = 0.5f), RoundedCornerShape(26.dp))
                            .clickable {
                                if (hasTextCardOverflow || isBodyExpanded) {
                                    isBodyExpanded = !isBodyExpanded
                                }
                            }
                            .padding(start = 18.dp, end = 18.dp, top = 30.dp, bottom = 58.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (topicLabel.isNotBlank()) {
                                Surface(
                                    shape = CircleShape,
                                    color = accent.copy(alpha = 0.18f),
                                    border = BorderStroke(0.75.dp, accent.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = topicLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (post.title.isNotBlank()) {
                                Text(
                                    text = post.title,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        lineHeight = 26.sp
                                    ),
                                    color = palette.textPrimary,
                                    maxLines = if (isBodyExpanded) Int.MAX_VALUE else 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = post.body,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
                                color = palette.textPrimary.copy(alpha = 0.9f),
                                maxLines = if (isBodyExpanded) Int.MAX_VALUE else 4,
                                overflow = TextOverflow.Ellipsis,
                                onTextLayout = { layoutResult ->
                                    if (!isBodyExpanded) {
                                        hasTextCardOverflow = layoutResult.hasVisualOverflow
                                    }
                                }
                            )
                            if (hasTextCardOverflow || isBodyExpanded) {
                                Text(
                                    text = if (isBodyExpanded) strings.readLessLabel else strings.readMoreLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                    modifier = Modifier
                                        .clickable { isBodyExpanded = !isBodyExpanded }
                                        .padding(top = 2.dp)
                                        .testTag("read_more_post_${post.id}")
                                )
                            }
                        }
                    }
                }
            }
        },
        notchActions = {
            IconButton(
                onClick = onOpenComments,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("comment_post_${post.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubbleOutline,
                    contentDescription = strings.commentsTitle,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(21.dp)
                )
            }
            IconButton(
                onClick = onToggleLike,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("like_post_${post.id}")
            ) {
                Icon(
                    imageVector = if (isLikedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (isLikedByMe) NeonRose else palette.textPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        belowMediaContent = {
            val hasMediaOrBanner = decodedBitmaps.isNotEmpty() || matchedGame != null
            val displayGameName = if (post.gameTitle.isNotBlank() && post.gameTitle != "ZAVIO") {
                post.gameTitle
            } else {
                topicLabel.ifBlank { "ZAVIO" }
            }
            val commentsLabel = if (strings.isArabic) {
                if (post.commentsCount > 0) "${post.commentsCount} تعليق" else strings.commentsTitle
            } else {
                if (post.commentsCount > 0) "${post.commentsCount} comments" else strings.commentsTitle
            }
            val likeLabel = if (strings.isArabic) "$likeCount إعجاب" else "$likeCount likes"

            // Primary Meta Row: Game Name (or Topic) + Publish Date right next to it
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (matchedGame != null) {
                    GameIconImage(
                        game = matchedGame,
                        size = 22.dp,
                        shape = RoundedCornerShape(6.dp)
                    )
                }
                Text(
                    text = displayGameName,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = ElectricCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clickable(enabled = post.gameId.isNotBlank()) {
                            if (post.gameId.isNotBlank()) onOpenGameDetail(post.gameId)
                        }
                )
                if (timeText.isNotBlank()) {
                    Text(
                        text = "• $timeText",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Secondary Engagement Row: Likes & Comments count
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = likeLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )
                Text(
                    text = "•",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
                Text(
                    text = commentsLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (post.commentsCount > 0) ElectricCyan else palette.textSecondary,
                    modifier = Modifier.clickable(onClick = onOpenComments)
                )
            }

            if (hasMediaOrBanner) {
                if (post.title.isNotBlank()) {
                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary
                    )
                }
                if (post.body.isNotBlank()) {
                    var hasOverflow by remember(post.id, post.body) { mutableStateOf(false) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = post.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary.copy(alpha = 0.88f),
                            maxLines = if (isBodyExpanded) Int.MAX_VALUE else 3,
                            overflow = TextOverflow.Ellipsis,
                            onTextLayout = { layoutResult ->
                                if (!isBodyExpanded) {
                                    hasOverflow = layoutResult.hasVisualOverflow
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (hasOverflow || isBodyExpanded) {
                                        isBodyExpanded = !isBodyExpanded
                                    }
                                }
                        )
                        if (hasOverflow || isBodyExpanded) {
                            Text(
                                text = if (isBodyExpanded) strings.readLessLabel else strings.readMoreLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.accentBlue,
                                modifier = Modifier
                                    .clickable { isBodyExpanded = !isBodyExpanded }
                                    .padding(vertical = 2.dp)
                                    .testTag("read_more_post_${post.id}")
                            )
                        }
                    }
                }
            }
        }
    )

    val previewPage = fullscreenPhotoPage
    if (previewPage != null && decodedBitmaps.isNotEmpty()) {
        FullscreenPhotoGalleryDialog(
            bitmaps = decodedBitmaps,
            initialPage = previewPage.coerceIn(0, decodedBitmaps.lastIndex),
            title = post.title.ifBlank { post.authorName },
            onDismiss = { fullscreenPhotoPage = null }
        )
    }
}

@Composable
fun NotchedAccountListingCard(
    post: CommunityPost,
    likeCount: Int,
    isLikedByMe: Boolean,
    isOwner: Boolean,
    isDeveloper: Boolean,
    isTopDiscussed: Boolean = false,
    authorPhotoBase64: String = post.authorPhotoBase64,
    timeText: String,
    privateContact: SellerContactPrivate?,
    onAuthorClick: () -> Unit = {},
    onQuickEdit: () -> Unit = {},
    onLoadPrivateContact: () -> Unit,
    onToggleLike: () -> Unit,
    onTogglePin: () -> Unit,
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
    var isBodyExpanded by remember(post.id) { mutableStateOf(false) }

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
        "IN_ESCROW" -> strings.listingStatusInEscrow to palette.accentAmber
        "SOLD" -> strings.listingStatusSold to palette.accentRose
        else -> strings.listingStatusAvailable to palette.accentEmerald
    }

    NotchedEditorialPostFrame(
        authorName = post.authorName,
        authorPhotoBase64 = authorPhotoBase64,
        isDeveloperAuthor = post.authorRole == "DEVELOPER",
        isPinned = post.pinned,
        isTopDiscussed = isTopDiscussed,
        onAuthorClick = onAuthorClick,
        authorClickTestTag = "post_author_${post.id}",
        modifier = Modifier.testTag("account_listing_card_${post.id}"),
        headerTrailing = {
            Box {
                IconButton(
                    onClick = { showOverflowMenu = true },
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("listing_more_btn_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = strings.inspectAccountBtn,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = showOverflowMenu,
                    onDismissRequest = { showOverflowMenu = false },
                    containerColor = palette.surfaceCard
                ) {
                    if (isOwner) {
                        DropdownMenuItem(
                            text = { Text(strings.quickEditPostLabel, color = palette.textPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Edit, contentDescription = null, tint = palette.accentBlue)
                            },
                            onClick = {
                                showOverflowMenu = false
                                onQuickEdit()
                            },
                            modifier = Modifier.testTag("quick_edit_post_${post.id}")
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(strings.inspectAccountBtn, color = palette.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, tint = palette.accentBlue)
                        },
                        onClick = {
                            showOverflowMenu = false
                            onOpenDetail()
                        }
                    )
                    if (isDeveloper) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (post.pinned) strings.unpinPostLabel else strings.pinPostLabel,
                                    color = palette.textPrimary
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.PushPin, contentDescription = null, tint = palette.accentAmber)
                            },
                            onClick = {
                                showOverflowMenu = false
                                onTogglePin()
                            },
                            modifier = Modifier.testTag("pin_post_${post.id}")
                        )
                    }
                    if (post.gameId.isNotBlank()) {
                        DropdownMenuItem(
                            text = { Text(strings.openGamePageBtn, color = palette.textPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = palette.accentViolet)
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
                                    tint = if (post.listingStatus != "SOLD") palette.accentRose else palette.accentEmerald
                                )
                            },
                            onClick = {
                                showOverflowMenu = false
                                onUpdateStatus(if (post.listingStatus != "SOLD") "SOLD" else "AVAILABLE")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.deletePostLabel, color = palette.accentRose) },
                            leadingIcon = {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = palette.accentRose)
                            },
                            onClick = {
                                showOverflowMenu = false
                                onDelete()
                            },
                            modifier = Modifier.testTag("delete_post_${post.id}")
                        )
                    }
                }
            }
        },
        mediaContent = {
            if (decodedBitmaps.isNotEmpty()) {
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
                        val bmp = decodedBitmaps.getOrNull(page)
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = "${post.gameTitle} ${page + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .smoothBlurSwipePage(pagerState, page)
                                    .clickable { fullscreenPhotoPage = page }
                            )
                        }
                    }

                    // Status pill at top-end (price appears cleanly once below the photo)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.62f),
                            border = BorderStroke(0.75.dp, statusColor.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Bottom-start compact photo counter + expand trigger
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.58f))
                            .clickable { fullscreenPhotoPage = pagerState.currentPage }
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fullscreen,
                            contentDescription = strings.viewFullPhotoDesc,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        if (decodedBitmaps.size > 1) {
                            Text(
                                text = "${pagerState.currentPage + 1}/${decodedBitmaps.size}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            } else {
                // Clean visual fallback when listing has no screenshot
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    EmeraldPulse.copy(alpha = if (palette.isDark) 0.22f else 0.14f),
                                    ElectricCyan.copy(alpha = if (palette.isDark) 0.18f else 0.10f),
                                    palette.surfaceElevated
                                )
                            )
                        )
                        .clickable(onClick = onOpenDetail)
                        .padding(horizontal = 18.dp, vertical = 28.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GameIconUrlAvatar(
                            gameTitle = post.gameTitle,
                            iconUrl = post.gameIconUrl,
                            size = 54.dp,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = post.gameTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = palette.textPrimary
                            )
                            if (post.priceText.isNotBlank()) {
                                Text(
                                    text = post.priceText,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = EmeraldPulse
                                )
                            }
                        }
                    }
                }
            }
        },
        notchActions = {
            if (!isOwner && post.listingStatus != "SOLD") {
                IconButton(
                    onClick = onStartTradeChat,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("start_trade_chat_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = strings.listingInquireBtn,
                        tint = EmeraldPulse,
                        modifier = Modifier.size(21.dp)
                    )
                }
            } else {
                IconButton(
                    onClick = onToggleLike,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("like_post_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isLikedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLikedByMe) NeonRose else palette.textPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            IconButton(
                onClick = onOpenDetail,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("inspect_listing_${post.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = strings.inspectAccountBtn,
                    tint = palette.textPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
        },
        belowMediaContent = {
            // Game Icon + Game Name + Publish Date + Price (with currency) inline meta row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenDetail),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GameIconUrlAvatar(
                    gameTitle = post.gameTitle,
                    iconUrl = post.gameIconUrl,
                    size = 24.dp,
                    shape = RoundedCornerShape(7.dp)
                )
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = post.gameTitle,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = strings.escrowVerifiedTag,
                        tint = EmeraldPulse,
                        modifier = Modifier.size(14.dp)
                    )
                    if (timeText.isNotBlank()) {
                        Text(
                            text = "• $timeText",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                if (post.priceText.isNotBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = ElectricCyan.copy(alpha = 0.14f),
                        border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = post.priceText,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = ElectricCyan,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Compact Comments / Likes engagement line when active
            if (post.commentsCount > 0 || likeCount > 0) {
                Row(
                    modifier = Modifier.clickable(onClick = onOpenDetail),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (post.commentsCount > 0) {
                        Text(
                            text = if (strings.isArabic) "${post.commentsCount} تعليق" else "${post.commentsCount} comments",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ElectricCyan
                        )
                    }
                    if (post.commentsCount > 0 && likeCount > 0) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                    if (likeCount > 0) {
                        Text(
                            text = if (strings.isArabic) "$likeCount إعجاب" else "$likeCount likes",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                }
            }

            // Account Details Caption — expands smoothly in-place without overlapping below content
            if (post.body.isNotBlank()) {
                var hasOverflow by remember(post.id, post.body) { mutableStateOf(false) }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = post.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary.copy(alpha = 0.88f),
                        maxLines = if (isBodyExpanded) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { layoutResult ->
                            if (!isBodyExpanded) {
                                hasOverflow = layoutResult.hasVisualOverflow
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (hasOverflow || isBodyExpanded) {
                                    isBodyExpanded = !isBodyExpanded
                                }
                            }
                    )
                    if (hasOverflow || isBodyExpanded) {
                        Text(
                            text = if (isBodyExpanded) strings.readLessLabel else strings.readMoreLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.accentBlue,
                            modifier = Modifier
                                .clickable { isBodyExpanded = !isBodyExpanded }
                                .padding(vertical = 2.dp)
                                .testTag("read_more_post_${post.id}")
                        )
                    }
                }
            }

            // Private Contact Strip (Owner / Developer only)
            if (canSeePrivateContact && privateContact != null && privateContact.whatsappNumber.isNotBlank()) {
                val waUrl = remember(privateContact.whatsappNumber) {
                    ChatModerationHelper.formatWhatsappUrl(privateContact.whatsappNumber)
                }
                Spacer(Modifier.height(2.dp))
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
        }
    )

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
fun CreatePlayerPostSheet(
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

    var chosenTopic by remember { mutableStateOf("DISCUSSION") }
    var chosenGame by remember { mutableStateOf<GameDossier?>(null) }
    var customGameName by remember { mutableStateOf("") }
    var resolvedCustomIcon by remember { mutableStateOf<ResolvedGameIcon?>(null) }
    var isResolvingCustomIcon by remember { mutableStateOf(false) }
    var headline by remember { mutableStateOf("") }
    var postBody by remember { mutableStateOf("") }
    val selectedImagesBase64 = remember { mutableStateListOf<String>() }
    var isEncodingImages by remember { mutableStateOf(false) }
    var photoErrorMessage by remember { mutableStateOf<String?>(null) }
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
            }.onFailure { failedCount++ }
        }
        isEncodingImages = false
        if (failedCount > 0) {
            photoErrorMessage = if (strings.isArabic) {
                "تعذر تحميل بعض الصور. جرب اختيار صور أصغر."
            } else {
                "Could not load selected photo. Try another JPG/PNG image."
            }
        }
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
                text = strings.publishPlayerPostBtn,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val topics = listOf("DISCUSSION", "HIGHLIGHT", "TIPS", "REVIEW", "SQUAD")
                items(topics, key = { it }) { t ->
                    GlassPill(
                        text = localizedCommunityTopic(t, strings.isArabic),
                        accentColor = ElectricCyan,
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
                        if (strings.isArabic) "مثال: Valorant أو أي لعبة أخرى..." else "e.g. Valorant or any other game...",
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
                    focusedBorderColor = CyberViolet,
                    unfocusedBorderColor = palette.glassBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedContainerColor = palette.surfaceElevated,
                    unfocusedContainerColor = palette.surfaceElevated
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("player_post_game_input")
            )
            if (isResolvingCustomIcon || resolvedCustomIcon != null) {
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
                        if (isResolvingCustomIcon) {
                            CircularProgressIndicator(
                                color = CyberViolet,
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
                        accentColor = CyberViolet,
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
                    .testTag("player_post_body_input")
            )

            if (decodedPreviews.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(decodedPreviews, key = { idx, _ -> "player_photo_$idx" }) { idx, bmp ->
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
                        val label = if (strings.isArabic) "إرفاق صور (اختياري)" else "Add Photos (Optional)"
                        "$label (${selectedImagesBase64.size}/3)"
                    },
                    icon = Icons.Rounded.AddPhotoAlternate,
                    accentColor = ElectricCyan,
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
                text = strings.publishPlayerPostBtn,
                icon = Icons.AutoMirrored.Rounded.Send,
                accentGradient = listOf(ElectricCyan, CyberViolet),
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
                    .testTag("publish_player_post_btn")
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

internal fun localizedCommunityTopic(topic: String, isArabic: Boolean): String = when (topic.uppercase()) {
    "ANNOUNCEMENT" -> if (isArabic) "إعلان رسمي" else "Announcement"
    "GUIDE" -> if (isArabic) "دليل وشرح" else "Guide"
    "REVIEW" -> if (isArabic) "مراجعة" else "Review"
    "TIPS" -> if (isArabic) "نصائح" else "Tips"
    "SQUAD" -> if (isArabic) "فريق لعب" else "Squad"
    "HIGHLIGHT" -> if (isArabic) "لقطة مميزة" else "Highlight"
    "DISCUSSION" -> if (isArabic) "مناقشة" else "Discussion"
    "ACCOUNT_SALE" -> if (isArabic) "عرض حساب" else "Account"
    else -> topic
}
