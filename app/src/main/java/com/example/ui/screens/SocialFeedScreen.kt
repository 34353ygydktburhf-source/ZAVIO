package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.CommunityPreviewCatalog
import com.example.data.model.CommunityComment
import com.example.data.model.CommunityLike
import com.example.data.model.CommunityPost
import com.example.data.model.GameDossier
import com.example.data.model.SellerContactPrivate
import com.example.data.repository.ResolvedGameIcon
import com.example.i18n.LocalAppStrings
import com.example.ui.components.FrostedStickyHeader
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.components.cascadeReveal
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.ui.viewmodel.DataState
import java.text.SimpleDateFormat
import java.util.Locale

private enum class CommunitySectionTab {
    PLAYER_POST, ADMIN_POST, ACCOUNT_LISTING
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialFeedScreen(
    postsState: DataState<List<CommunityPost>>,
    likesState: DataState<List<CommunityLike>>,
    commentsState: DataState<List<CommunityComment>>,
    sellerContactsByPostId: Map<String, SellerContactPrivate?>,
    catalogGames: List<GameDossier>,
    currentUserId: String,
    currentUserPhotoBase64: String = "",
    isDeveloper: Boolean,
    tradeBadgeCount: Int,
    onOpenTradeChatsInbox: () -> Unit,
    onCreatePlayerPost: (
        gameId: String,
        gameTitle: String,
        title: String,
        topic: String,
        body: String,
        imagesBase64: List<String>,
        onResult: (Boolean) -> Unit
    ) -> Unit,
    onCreateAdminPost: (
        gameId: String,
        gameTitle: String,
        title: String,
        topic: String,
        body: String,
        imagesBase64: List<String>,
        onResult: (Boolean) -> Unit
    ) -> Unit,
    onCreateAccountListing: (
        rawGameName: String,
        priceText: String,
        details: String,
        imagesBase64: List<String>,
        whatsapp: String,
        facebook: String,
        otherContact: String,
        onResult: (Boolean) -> Unit
    ) -> Unit,
    onQuickEditPost: (
        postId: String,
        title: String,
        body: String,
        topic: String?,
        priceText: String?,
        imagesBase64: List<String>,
        onResult: (Boolean) -> Unit
    ) -> Unit = { _, _, _, _, _, _, cb -> cb(true) },
    onOpenAuthorProfile: (
        authorUid: String,
        authorName: String,
        isDevAuthor: Boolean,
        photoBase64: String
    ) -> Unit = { _, _, _, _ -> },
    onResolveGameIcon: (rawGameName: String, onResult: (ResolvedGameIcon) -> Unit) -> Unit,
    onLoadSellerContact: (postId: String) -> Unit,
    onStartTradeChat: (CommunityPost) -> Unit,
    onUpdateListingStatus: (postId: String, newStatus: String) -> Unit,
    onToggleLike: (postId: String, currentlyLiked: Boolean) -> Unit,
    onTogglePinPost: (postId: String, currentlyPinned: Boolean) -> Unit = { _, _ -> },
    onDeletePost: (postId: String) -> Unit,
    onSelectPostForComments: (String?) -> Unit,
    onAddComment: (postId: String, body: String, onDone: () -> Unit) -> Unit,
    onOpenGameDetail: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors

    var activeSection by remember { mutableStateOf(CommunitySectionTab.PLAYER_POST) }
    var showCreatePlayerSheet by remember { mutableStateOf(false) }
    var showCreateAdminSheet by remember { mutableStateOf(false) }
    var showCreateAccountSheet by remember { mutableStateOf(false) }
    var activeCommentPostId by remember { mutableStateOf<String?>(null) }
    var activeDetailPostId by remember { mutableStateOf<String?>(null) }
    var pendingDeletePostId by remember { mutableStateOf<String?>(null) }
    var quickEditTargetPost by remember { mutableStateOf<CommunityPost?>(null) }

    var showTestSamples by remember { mutableStateOf(true) }
    var dismissedPreviewIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var previewLikedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var previewPinnedOverrides by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var previewStatusOverrides by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var previewExtraComments by remember { mutableStateOf<Map<String, List<CommunityComment>>>(emptyMap()) }

    val listState = rememberLazyListState()
    LaunchedEffect(activeSection) {
        listState.scrollToItem(0)
    }

    val livePosts = (postsState as? DataState.Success)?.data.orEmpty()
    val basePreviewPosts = remember(catalogGames, strings.isArabic) {
        CommunityPreviewCatalog.buildPreviewPosts(catalogGames, strings.isArabic)
    }
    val activePreviewPosts = remember(
        basePreviewPosts,
        showTestSamples,
        dismissedPreviewIds,
        previewPinnedOverrides,
        previewStatusOverrides
    ) {
        if (!showTestSamples) {
            emptyList()
        } else {
            basePreviewPosts
                .filterNot { it.id in dismissedPreviewIds }
                .map { sample ->
                    sample.copy(
                        pinned = previewPinnedOverrides[sample.id] ?: sample.pinned,
                        listingStatus = previewStatusOverrides[sample.id] ?: sample.listingStatus
                    )
                }
        }
    }
    val posts = remember(livePosts, activePreviewPosts) {
        livePosts + activePreviewPosts
    }
    val likes = (likesState as? DataState.Success)?.data.orEmpty()
    val likesByPost = remember(likes) { likes.groupBy { it.postId } }

    // Engagement + Pinning Ranking Algorithm:
    // 0. Real Firestore posts always stay ahead of in-memory test samples.
    // 1. Pinned posts stay pinned at the top within their group.
    // 2. Remaining posts rank by engagement score (comments weighted 3x + likes weighted 2x),
    //    then newest timestamp for ties.
    val sectionPosts = remember(posts, likesByPost, activeSection) {
        val filtered = when (activeSection) {
            CommunitySectionTab.PLAYER_POST -> posts.filter {
                it.postSection == "PLAYER_POST" || (it.postSection.isBlank() && it.authorRole != "DEVELOPER")
            }
            CommunitySectionTab.ADMIN_POST -> posts.filter {
                it.postSection == "ADMIN_POST" || (it.postSection.isBlank() && it.authorRole == "DEVELOPER")
            }
            CommunitySectionTab.ACCOUNT_LISTING -> posts.filter {
                it.postSection == "ACCOUNT_LISTING"
            }
        }
        filtered.sortedWith(
            compareBy<CommunityPost> { CommunityPreviewCatalog.isPreviewId(it.id) }
                .thenByDescending { it.pinned }
                .thenByDescending { post ->
                    val liveLikes = (likesByPost[post.id]?.size ?: 0).toLong().coerceAtLeast(post.likesCount)
                    (post.commentsCount * 3L) + (liveLikes * 2L)
                }
                .thenByDescending { it.createdAt?.seconds ?: 0L }
        )
    }

    val hasVisiblePreviewPosts = remember(sectionPosts) {
        sectionPosts.any { CommunityPreviewCatalog.isPreviewId(it.id) }
    }

    val topDiscussedPostId = remember(sectionPosts, likesByPost) {
        sectionPosts.firstOrNull { post ->
            !post.pinned && (
                post.commentsCount >= 1L ||
                    ((likesByPost[post.id]?.size ?: 0) >= 2)
                )
        }?.id
    }

    val dateFmt = remember { SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault()) }

    val density = LocalDensity.current
    var stickyHeaderHeightPx by remember { mutableIntStateOf(0) }
    val topListPadding = if (stickyHeaderHeightPx > 0) {
        with(density) { stickyHeaderHeightPx.toDp() }
    } else {
        152.dp
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Zero divider lines — generous 26.dp organic spacing creates clean visual depth between posts
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = topListPadding + 14.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(26.dp)
        ) {
            when (postsState) {
                is DataState.Loading -> {
                    item(key = "community_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ElectricCyan)
                        }
                    }
                }

                is DataState.Error -> {
                    item(key = "community_error") {
                        GlassCard(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = postsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeonRose
                            )
                        }
                    }
                }

                is DataState.Success -> {
                    if (sectionPosts.isEmpty()) {
                        item(key = "community_empty_${activeSection.name}") {
                            GlassCard(
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .fillMaxWidth()
                                    .cascadeReveal(index = 0, replayKey = activeSection)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ZavioMoodMascot(mood = ZavioMood.STARGAZER, size = 60.dp)
                                    Text(
                                        text = when (activeSection) {
                                            CommunitySectionTab.PLAYER_POST -> strings.playerPostsEmptyTitle
                                            CommunitySectionTab.ADMIN_POST -> strings.adminPostsEmptyTitle
                                            CommunitySectionTab.ACCOUNT_LISTING -> strings.accountListingsEmptyTitle
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = when (activeSection) {
                                            CommunitySectionTab.PLAYER_POST -> strings.playerPostsEmptySubtitle
                                            CommunitySectionTab.ADMIN_POST -> strings.adminPostsEmptySubtitle
                                            CommunitySectionTab.ACCOUNT_LISTING -> strings.accountListingsEmptySubtitle
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    when (activeSection) {
                                        CommunitySectionTab.PLAYER_POST -> {
                                            GlassPrimaryButton(
                                                text = strings.publishPlayerPostBtn,
                                                icon = Icons.Rounded.Add,
                                                accentGradient = listOf(ElectricCyan, CyberViolet),
                                                onClick = { showCreatePlayerSheet = true }
                                            )
                                        }
                                        CommunitySectionTab.ADMIN_POST -> {
                                            if (isDeveloper) {
                                                GlassPrimaryButton(
                                                    text = strings.publishAdminPostBtn,
                                                    icon = Icons.Rounded.Add,
                                                    accentGradient = listOf(SunsetAmber, ElectricCyan),
                                                    onClick = { showCreateAdminSheet = true }
                                                )
                                            }
                                        }
                                        CommunitySectionTab.ACCOUNT_LISTING -> {
                                            GlassPrimaryButton(
                                                text = strings.sellAccountBtn,
                                                icon = Icons.Rounded.Add,
                                                accentGradient = listOf(EmeraldPulse, ElectricCyan),
                                                onClick = { showCreateAccountSheet = true }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else if (activeSection == CommunitySectionTab.ACCOUNT_LISTING) {
                        itemsIndexed(sectionPosts, key = { _, post -> post.id }) { index, post ->
                            val isPreview = CommunityPreviewCatalog.isPreviewId(post.id)
                            val postLikes = likesByPost[post.id].orEmpty()
                            val isLikedByMe = if (isPreview) {
                                post.id in previewLikedIds
                            } else {
                                postLikes.any { it.userId == currentUserId }
                            }
                            val resolvedLikeCount = if (isPreview) {
                                post.likesCount.toInt() + if (isLikedByMe) 1 else 0
                            } else {
                                postLikes.size
                            }
                            val isOwner = post.userId == currentUserId
                            val timeText = post.createdAt?.toDate()?.let { dateFmt.format(it) }.orEmpty()
                            val authorPhoto = post.authorPhotoBase64.ifBlank {
                                if (isOwner) currentUserPhotoBase64 else ""
                            }

                            Box(modifier = Modifier.cascadeReveal(index = index, replayKey = activeSection)) {
                                NotchedAccountListingCard(
                                    post = post,
                                    likeCount = resolvedLikeCount,
                                    isLikedByMe = isLikedByMe,
                                    isOwner = isOwner,
                                    isDeveloper = isDeveloper,
                                    isTopDiscussed = post.id == topDiscussedPostId,
                                    authorPhotoBase64 = authorPhoto,
                                    timeText = timeText,
                                    privateContact = if (isPreview) {
                                        CommunityPreviewCatalog.samplePrivateContact(post)
                                    } else {
                                        sellerContactsByPostId[post.id]
                                    },
                                    onAuthorClick = {
                                        onOpenAuthorProfile(
                                            post.userId,
                                            post.authorName,
                                            post.authorRole == "DEVELOPER",
                                            authorPhoto
                                        )
                                    },
                                    onQuickEdit = { quickEditTargetPost = post },
                                    onLoadPrivateContact = {
                                        if (!isPreview) onLoadSellerContact(post.id)
                                    },
                                    onToggleLike = {
                                        if (isPreview) {
                                            previewLikedIds = if (isLikedByMe) {
                                                previewLikedIds - post.id
                                            } else {
                                                previewLikedIds + post.id
                                            }
                                        } else {
                                            onToggleLike(post.id, isLikedByMe)
                                        }
                                    },
                                    onTogglePin = {
                                        if (isPreview) {
                                            previewPinnedOverrides = previewPinnedOverrides + (post.id to !post.pinned)
                                        } else {
                                            onTogglePinPost(post.id, post.pinned)
                                        }
                                    },
                                    onOpenDetail = {
                                        if (!isPreview) {
                                            onSelectPostForComments(post.id)
                                            if (isDeveloper || isOwner) {
                                                onLoadSellerContact(post.id)
                                            }
                                        }
                                        activeDetailPostId = post.id
                                    },
                                    onStartTradeChat = {
                                        if (isPreview) {
                                            activeDetailPostId = post.id
                                        } else {
                                            onStartTradeChat(post)
                                        }
                                    },
                                    onUpdateStatus = { newStatus ->
                                        if (isPreview) {
                                            previewStatusOverrides = previewStatusOverrides + (post.id to newStatus)
                                        } else {
                                            onUpdateListingStatus(post.id, newStatus)
                                        }
                                    },
                                    onDelete = { pendingDeletePostId = post.id },
                                    onOpenGameDetail = onOpenGameDetail
                                )
                            }
                        }
                    } else {
                        itemsIndexed(sectionPosts, key = { _, post -> post.id }) { index, post ->
                            val isPreview = CommunityPreviewCatalog.isPreviewId(post.id)
                            val postLikes = likesByPost[post.id].orEmpty()
                            val isLikedByMe = if (isPreview) {
                                post.id in previewLikedIds
                            } else {
                                postLikes.any { it.userId == currentUserId }
                            }
                            val resolvedLikeCount = if (isPreview) {
                                post.likesCount.toInt() + if (isLikedByMe) 1 else 0
                            } else {
                                postLikes.size
                            }
                            val isOwner = post.userId == currentUserId
                            val canDelete = isDeveloper || isOwner || isPreview
                            val timeText = post.createdAt?.toDate()?.let { dateFmt.format(it) }.orEmpty()
                            val authorPhoto = post.authorPhotoBase64.ifBlank {
                                if (isOwner) currentUserPhotoBase64 else ""
                            }
                            val matchedGame = remember(post.gameId, post.gameTitle, catalogGames) {
                                catalogGames.firstOrNull { g ->
                                    (post.gameId.isNotBlank() && g.id == post.gameId) ||
                                        (post.gameTitle.isNotBlank() &&
                                            (g.title.equals(post.gameTitle, ignoreCase = true) ||
                                                g.titleAr.equals(post.gameTitle, ignoreCase = true)))
                                }
                            }

                            Box(modifier = Modifier.cascadeReveal(index = index, replayKey = activeSection)) {
                                EditorialCommunityPostCard(
                                    post = post,
                                    matchedGame = matchedGame,
                                    likeCount = resolvedLikeCount,
                                    isLikedByMe = isLikedByMe,
                                    isOwner = isOwner,
                                    isDeveloper = isDeveloper,
                                    canDelete = canDelete,
                                    isTopDiscussed = post.id == topDiscussedPostId,
                                    authorPhotoBase64 = authorPhoto,
                                    timeText = timeText,
                                    onAuthorClick = {
                                        onOpenAuthorProfile(
                                            post.userId,
                                            post.authorName,
                                            post.authorRole == "DEVELOPER",
                                            authorPhoto
                                        )
                                    },
                                    onQuickEdit = { quickEditTargetPost = post },
                                    onToggleLike = {
                                        if (isPreview) {
                                            previewLikedIds = if (isLikedByMe) {
                                                previewLikedIds - post.id
                                            } else {
                                                previewLikedIds + post.id
                                            }
                                        } else {
                                            onToggleLike(post.id, isLikedByMe)
                                        }
                                    },
                                    onTogglePin = {
                                        if (isPreview) {
                                            previewPinnedOverrides = previewPinnedOverrides + (post.id to !post.pinned)
                                        } else {
                                            onTogglePinPost(post.id, post.pinned)
                                        }
                                    },
                                    onOpenComments = {
                                        if (!isPreview) {
                                            onSelectPostForComments(post.id)
                                        }
                                        activeCommentPostId = post.id
                                    },
                                    onDelete = { pendingDeletePostId = post.id },
                                    onOpenGameDetail = onOpenGameDetail
                                )
                            }
                        }
                    }

                    if (hasVisiblePreviewPosts) {
                        item(key = "preview_samples_footer") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = palette.surfaceElevated,
                                    border = BorderStroke(0.75.dp, palette.borderDim),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { showTestSamples = false }
                                        .testTag("hide_preview_samples_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (strings.isArabic) {
                                                "نماذج معاينة للاختبار • إخفاء"
                                            } else {
                                                "Test Preview Samples • Hide"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = palette.textSecondary
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = null,
                                            tint = palette.textSecondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Frosted Glass Header extending seamlessly behind system status bar icons
        FrostedStickyHeader(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onSizeChanged { stickyHeaderHeightPx = it.height }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.communityTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.tradeChatsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.glassFill,
                        border = BorderStroke(0.75.dp, palette.glassBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("open_trade_chats_btn")
                    ) {
                        IconButton(onClick = onOpenTradeChatsInbox) {
                            BadgedBox(
                                badge = {
                                    if (tradeBadgeCount > 0) {
                                        Badge(containerColor = SunsetAmber, contentColor = Color.Black) {
                                            Text("$tradeBadgeCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Forum,
                                    contentDescription = strings.tradeChatsTitle,
                                    tint = ElectricCyan
                                )
                            }
                        }
                    }
                    ZavioMoodMascot(mood = ZavioMood.WILDCARD, size = 36.dp)
                }
            }

            // Matte Bottom-Bar-Style Section Switcher (capsule + spring sliding pill, ZERO glass effect)
            CommunityMatteSlidingSectionBar(
                activeSection = activeSection,
                playersLabel = strings.communitySectionPlayers,
                adminLabel = strings.communitySectionAdmin,
                accountsLabel = strings.communitySectionAccounts,
                onSectionSelected = { activeSection = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
            )
        }

        // FAB rules: Players & Accounts FAB visible to everyone; Admin Posts FAB visible ONLY to Developer
        val showFab = activeSection == CommunitySectionTab.PLAYER_POST ||
            activeSection == CommunitySectionTab.ACCOUNT_LISTING ||
            (activeSection == CommunitySectionTab.ADMIN_POST && isDeveloper)
        if (showFab) {
            FloatingActionButton(
                onClick = {
                    when (activeSection) {
                        CommunitySectionTab.PLAYER_POST -> showCreatePlayerSheet = true
                        CommunitySectionTab.ADMIN_POST -> showCreateAdminSheet = true
                        CommunitySectionTab.ACCOUNT_LISTING -> showCreateAccountSheet = true
                    }
                },
                containerColor = when (activeSection) {
                    CommunitySectionTab.PLAYER_POST -> ElectricCyan
                    CommunitySectionTab.ADMIN_POST -> SunsetAmber
                    CommunitySectionTab.ACCOUNT_LISTING -> EmeraldPulse
                },
                contentColor = Color.Black,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 104.dp)
                    .testTag("create_community_post_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = when (activeSection) {
                        CommunitySectionTab.PLAYER_POST -> strings.publishPlayerPostBtn
                        CommunitySectionTab.ADMIN_POST -> strings.publishAdminPostBtn
                        CommunitySectionTab.ACCOUNT_LISTING -> strings.sellAccountBtn
                    }
                )
            }
        }
    }

    if (showCreatePlayerSheet) {
        CreatePlayerPostSheet(
            catalogGames = catalogGames,
            onResolveGameIcon = onResolveGameIcon,
            onDismiss = { showCreatePlayerSheet = false },
            onPublish = onCreatePlayerPost
        )
    }

    if (showCreateAdminSheet && isDeveloper) {
        CreateAdminPostSheet(
            catalogGames = catalogGames,
            onResolveGameIcon = onResolveGameIcon,
            onDismiss = { showCreateAdminSheet = false },
            onPublish = onCreateAdminPost
        )
    }

    if (showCreateAccountSheet) {
        CreateAccountListingSheet(
            onResolveGameIcon = onResolveGameIcon,
            onDismiss = { showCreateAccountSheet = false },
            onPublish = onCreateAccountListing
        )
    }

    val currentCommentPost = activeCommentPostId?.let { targetId -> posts.find { it.id == targetId } }
    if (currentCommentPost != null) {
        val isPreviewCommentPost = CommunityPreviewCatalog.isPreviewId(currentCommentPost.id)
        val commentSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var commentText by remember(currentCommentPost.id) { mutableStateOf("") }
        val comments = remember(currentCommentPost.id, commentsState, previewExtraComments, strings.isArabic) {
            if (isPreviewCommentPost) {
                CommunityPreviewCatalog.buildPreviewComments(currentCommentPost.id, strings.isArabic) +
                    previewExtraComments[currentCommentPost.id].orEmpty()
            } else {
                (commentsState as? DataState.Success)?.data.orEmpty()
            }
        }

        ModalBottomSheet(
            onDismissRequest = {
                activeCommentPostId = null
                onSelectPostForComments(null)
            },
            sheetState = commentSheetState,
            containerColor = palette.surfaceCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.commentsTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                    if (comments.isNotEmpty()) {
                        Surface(
                            shape = CircleShape,
                            color = ElectricCyan.copy(alpha = 0.16f)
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

                if (!isPreviewCommentPost && commentsState is DataState.Loading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ElectricCyan)
                    }
                } else if (comments.isEmpty()) {
                    Text(
                        text = strings.noCommentsYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp, max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(comments, key = { it.id }) { comment ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.surfaceElevated,
                                border = BorderStroke(0.75.dp, palette.glassBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                                modifier = Modifier.size(14.dp)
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text(strings.commentHint, color = palette.textSecondary) },
                        singleLine = true,
                        shape = RoundedCornerShape(22.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = palette.glassBorder,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            focusedContainerColor = palette.surfaceElevated,
                            unfocusedContainerColor = palette.surfaceElevated
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (commentText.isNotBlank()) EmeraldPulse else palette.surfaceElevated,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(enabled = commentText.isNotBlank()) {
                                val body = commentText.trim()
                                if (isPreviewCommentPost) {
                                    val newComment = CommunityComment(
                                        id = "preview_c_${System.currentTimeMillis()}",
                                        userId = currentUserId,
                                        authorName = if (strings.isArabic) "أنت" else "You",
                                        authorRole = if (isDeveloper) "DEVELOPER" else "USER",
                                        body = body
                                    )
                                    val existing = previewExtraComments[currentCommentPost.id].orEmpty()
                                    previewExtraComments = previewExtraComments +
                                        (currentCommentPost.id to (existing + newComment))
                                    commentText = ""
                                } else {
                                    onAddComment(currentCommentPost.id, body) {
                                        commentText = ""
                                    }
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = strings.sendReply,
                                tint = if (commentText.isNotBlank()) Color.Black else palette.textSecondary
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }

    val liveDetailPost = activeDetailPostId?.let { targetId -> posts.find { it.id == targetId } }
    if (liveDetailPost != null) {
        val isPreviewDetail = CommunityPreviewCatalog.isPreviewId(liveDetailPost.id)
        val detailLikes = likesByPost[liveDetailPost.id].orEmpty()
        val isLikedByMe = if (isPreviewDetail) {
            liveDetailPost.id in previewLikedIds
        } else {
            detailLikes.any { it.userId == currentUserId }
        }
        val resolvedDetailLikes = if (isPreviewDetail) {
            liveDetailPost.likesCount.toInt() + if (isLikedByMe) 1 else 0
        } else {
            detailLikes.size
        }
        val isOwner = liveDetailPost.userId == currentUserId
        val timeText = liveDetailPost.createdAt?.toDate()?.let { dateFmt.format(it) }.orEmpty()
        val detailCommentsState = if (isPreviewDetail) {
            DataState.Success(
                CommunityPreviewCatalog.buildPreviewComments(liveDetailPost.id, strings.isArabic) +
                    previewExtraComments[liveDetailPost.id].orEmpty()
            )
        } else {
            commentsState
        }

        AccountListingDetailSheet(
            post = liveDetailPost,
            likeCount = resolvedDetailLikes,
            isLikedByMe = isLikedByMe,
            isOwner = isOwner,
            isDeveloper = isDeveloper,
            timeText = timeText,
            privateContact = if (isPreviewDetail) {
                CommunityPreviewCatalog.samplePrivateContact(liveDetailPost)
            } else {
                sellerContactsByPostId[liveDetailPost.id]
            },
            commentsState = detailCommentsState,
            onLoadPrivateContact = {
                if (!isPreviewDetail) onLoadSellerContact(liveDetailPost.id)
            },
            onToggleLike = {
                if (isPreviewDetail) {
                    previewLikedIds = if (isLikedByMe) {
                        previewLikedIds - liveDetailPost.id
                    } else {
                        previewLikedIds + liveDetailPost.id
                    }
                } else {
                    onToggleLike(liveDetailPost.id, isLikedByMe)
                }
            },
            onAddComment = { body, onDone ->
                if (isPreviewDetail) {
                    val newComment = CommunityComment(
                        id = "preview_c_${System.currentTimeMillis()}",
                        userId = currentUserId,
                        authorName = if (strings.isArabic) "أنت" else "You",
                        authorRole = if (isDeveloper) "DEVELOPER" else "USER",
                        body = body.trim()
                    )
                    val existing = previewExtraComments[liveDetailPost.id].orEmpty()
                    previewExtraComments = previewExtraComments +
                        (liveDetailPost.id to (existing + newComment))
                    onDone()
                } else {
                    onAddComment(liveDetailPost.id, body, onDone)
                }
            },
            onStartTradeChat = {
                if (!isPreviewDetail) onStartTradeChat(liveDetailPost)
            },
            onUpdateStatus = { newStatus ->
                if (isPreviewDetail) {
                    previewStatusOverrides = previewStatusOverrides + (liveDetailPost.id to newStatus)
                } else {
                    onUpdateListingStatus(liveDetailPost.id, newStatus)
                }
            },
            onRequestDelete = { pendingDeletePostId = liveDetailPost.id },
            onOpenGameDetail = onOpenGameDetail,
            onDismiss = {
                activeDetailPostId = null
                onSelectPostForComments(null)
            }
        )
    }

    val editPost = quickEditTargetPost
    if (editPost != null) {
        QuickEditPostSheet(
            post = editPost,
            onDismiss = { quickEditTargetPost = null },
            onSave = { title, body, topic, priceText, imagesBase64, onResult ->
                onQuickEditPost(editPost.id, title, body, topic, priceText, imagesBase64, onResult)
            }
        )
    }

    val deleteTargetId = pendingDeletePostId
    if (deleteTargetId != null) {
        DeletePostConfirmDialog(
            onConfirm = {
                pendingDeletePostId = null
                if (CommunityPreviewCatalog.isPreviewId(deleteTargetId)) {
                    dismissedPreviewIds = dismissedPreviewIds + deleteTargetId
                } else {
                    onDeletePost(deleteTargetId)
                }
                if (activeDetailPostId == deleteTargetId) {
                    activeDetailPostId = null
                    onSelectPostForComments(null)
                }
                if (activeCommentPostId == deleteTargetId) {
                    activeCommentPostId = null
                    onSelectPostForComments(null)
                }
            },
            onDismiss = { pendingDeletePostId = null }
        )
    }
}

/**
 * Matte 3-section community switcher matching the bottom navigation bar's capsule + spring-sliding
 * active pill + icon-scale motion language, strictly without glass translucency or specular sheen.
 */
@Composable
private fun CommunityMatteSlidingSectionBar(
    activeSection: CommunitySectionTab,
    playersLabel: String,
    adminLabel: String,
    accountsLabel: String,
    onSectionSelected: (CommunitySectionTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ZavioTheme.colors
    val items = listOf(
        Triple(CommunitySectionTab.PLAYER_POST, playersLabel, Icons.Rounded.Groups),
        Triple(CommunitySectionTab.ADMIN_POST, adminLabel, Icons.Rounded.AdminPanelSettings),
        Triple(CommunitySectionTab.ACCOUNT_LISTING, accountsLabel, Icons.Rounded.Storefront)
    )
    val accents = mapOf(
        CommunitySectionTab.PLAYER_POST to palette.accentBlue,
        CommunitySectionTab.ADMIN_POST to palette.accentAmber,
        CommunitySectionTab.ACCOUNT_LISTING to palette.accentEmerald
    )
    val testTags = mapOf(
        CommunitySectionTab.PLAYER_POST to "community_section_players",
        CommunitySectionTab.ADMIN_POST to "community_section_admin",
        CommunitySectionTab.ACCOUNT_LISTING to "community_section_accounts"
    )
    val selectedIndex = items.indexOfFirst { it.first == activeSection }.coerceAtLeast(0)

    val trackColor = if (palette.isDark) Color(0xFF171A24) else Color(0xFFE7ECF5)
    val activePillColor = if (palette.isDark) Color(0xFF252A3A) else Color(0xFFFFFFFF)
    val trackBorder = if (palette.isDark) Color(0xFF272C3D) else Color(0xFFD6DFEE)

    val isRtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    val density = androidx.compose.ui.platform.LocalDensity.current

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
                label = "community_section_slide"
            )

            // GPU-accelerated matte sliding capsule (zero relayouts, zero ghosting in Light & Dark modes)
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
                    val selected = tab == activeSection
                    val accentColor = accents[tab] ?: palette.accentBlue
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) accentColor else palette.textSecondary,
                        animationSpec = spring(stiffness = 440f),
                        label = "section_icon_tint"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) palette.textPrimary else palette.textSecondary,
                        animationSpec = spring(stiffness = 440f),
                        label = "section_label_tint"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.07f else 0.95f,
                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 460f),
                        label = "section_icon_scale"
                    )
                    val tabInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(
                                interactionSource = tabInteraction,
                                indication = null
                            ) { onSectionSelected(tab) }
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
