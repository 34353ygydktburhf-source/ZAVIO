package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CommunityComment
import com.example.data.model.CommunityLike
import com.example.data.model.CommunityPost
import com.example.data.model.GameDossier
import com.example.data.model.SellerContactPrivate
import com.example.data.repository.ResolvedGameIcon
import com.example.i18n.LocalAppStrings
import com.example.ui.components.FrostedStickyHeader
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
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
        onDone: () -> Unit
    ) -> Unit,
    onCreateAdminPost: (
        gameId: String,
        gameTitle: String,
        title: String,
        topic: String,
        body: String,
        imagesBase64: List<String>,
        onDone: () -> Unit
    ) -> Unit,
    onCreateAccountListing: (
        rawGameName: String,
        priceText: String,
        details: String,
        imagesBase64: List<String>,
        whatsapp: String,
        facebook: String,
        otherContact: String,
        onDone: () -> Unit
    ) -> Unit,
    onResolveGameIcon: (rawGameName: String, onResult: (ResolvedGameIcon) -> Unit) -> Unit,
    onLoadSellerContact: (postId: String) -> Unit,
    onStartTradeChat: (CommunityPost) -> Unit,
    onUpdateListingStatus: (postId: String, newStatus: String) -> Unit,
    onToggleLike: (postId: String, currentlyLiked: Boolean) -> Unit,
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
    var activeCommentPost by remember { mutableStateOf<CommunityPost?>(null) }
    var activeDetailPost by remember { mutableStateOf<CommunityPost?>(null) }
    var pendingDeletePostId by remember { mutableStateOf<String?>(null) }

    val posts = (postsState as? DataState.Success)?.data.orEmpty()
    val likes = (likesState as? DataState.Success)?.data.orEmpty()
    val likesByPost = remember(likes) { likes.groupBy { it.postId } }

    val sectionPosts = remember(posts, activeSection) {
        when (activeSection) {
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
    }
    val dateFmt = remember { SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault()) }

    val density = LocalDensity.current
    var stickyHeaderHeightPx by remember { mutableIntStateOf(0) }
    val topListPadding = if (stickyHeaderHeightPx > 0) {
        with(density) { stickyHeaderHeightPx.toDp() }
    } else {
        154.dp
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Zero divider lines — generous 26.dp organic spacing creates clean visual depth between posts
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = topListPadding + 16.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(26.dp)
        ) {
            when (postsState) {
                is DataState.Loading -> {
                    item {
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
                    item {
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
                        item {
                            GlassCard(
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .fillMaxWidth()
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
                        items(sectionPosts, key = { it.id }) { post ->
                            val postLikes = likesByPost[post.id].orEmpty()
                            val isLikedByMe = postLikes.any { it.userId == currentUserId }
                            val isOwner = post.userId == currentUserId
                            val timeText = post.createdAt?.toDate()?.let { dateFmt.format(it) }.orEmpty()

                            NotchedAccountListingCard(
                                post = post,
                                likeCount = postLikes.size,
                                isLikedByMe = isLikedByMe,
                                isOwner = isOwner,
                                isDeveloper = isDeveloper,
                                timeText = timeText,
                                privateContact = sellerContactsByPostId[post.id],
                                onLoadPrivateContact = { onLoadSellerContact(post.id) },
                                onToggleLike = { onToggleLike(post.id, isLikedByMe) },
                                onOpenDetail = {
                                    onSelectPostForComments(post.id)
                                    if (isDeveloper || isOwner) {
                                        onLoadSellerContact(post.id)
                                    }
                                    activeDetailPost = post
                                },
                                onStartTradeChat = { onStartTradeChat(post) },
                                onUpdateStatus = { newStatus -> onUpdateListingStatus(post.id, newStatus) },
                                onDelete = { pendingDeletePostId = post.id },
                                onOpenGameDetail = onOpenGameDetail
                            )
                        }
                    } else {
                        items(sectionPosts, key = { it.id }) { post ->
                            val postLikes = likesByPost[post.id].orEmpty()
                            val isLikedByMe = postLikes.any { it.userId == currentUserId }
                            val canDelete = isDeveloper || post.userId == currentUserId
                            val timeText = post.createdAt?.toDate()?.let { dateFmt.format(it) }.orEmpty()
                            val matchedGame = remember(post.gameId, post.gameTitle, catalogGames) {
                                catalogGames.firstOrNull { g ->
                                    (post.gameId.isNotBlank() && g.id == post.gameId) ||
                                        (post.gameTitle.isNotBlank() &&
                                            (g.title.equals(post.gameTitle, ignoreCase = true) ||
                                                g.titleAr.equals(post.gameTitle, ignoreCase = true)))
                                }
                            }

                            EditorialCommunityPostCard(
                                post = post,
                                matchedGame = matchedGame,
                                likeCount = postLikes.size,
                                isLikedByMe = isLikedByMe,
                                canDelete = canDelete,
                                timeText = timeText,
                                onToggleLike = { onToggleLike(post.id, isLikedByMe) },
                                onOpenComments = {
                                    onSelectPostForComments(post.id)
                                    activeCommentPost = post
                                },
                                onDelete = { pendingDeletePostId = post.id },
                                onOpenGameDetail = onOpenGameDetail
                            )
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
                        color = palette.textPrimary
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

            // 3 Sections: 1) Players (Regular Posts), 2) Admin Posts, 3) Player Accounts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassPill(
                    text = strings.communitySectionPlayers,
                    icon = Icons.Rounded.Groups,
                    accentColor = ElectricCyan,
                    selected = activeSection == CommunitySectionTab.PLAYER_POST,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("community_section_players"),
                    onClick = { activeSection = CommunitySectionTab.PLAYER_POST }
                )
                GlassPill(
                    text = strings.communitySectionAdmin,
                    icon = Icons.Rounded.AdminPanelSettings,
                    accentColor = SunsetAmber,
                    selected = activeSection == CommunitySectionTab.ADMIN_POST,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("community_section_admin"),
                    onClick = { activeSection = CommunitySectionTab.ADMIN_POST }
                )
                GlassPill(
                    text = strings.communitySectionAccounts,
                    icon = Icons.Rounded.Storefront,
                    accentColor = EmeraldPulse,
                    selected = activeSection == CommunitySectionTab.ACCOUNT_LISTING,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("community_section_accounts"),
                    onClick = { activeSection = CommunitySectionTab.ACCOUNT_LISTING }
                )
            }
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
            onDismiss = { showCreatePlayerSheet = false },
            onPublish = onCreatePlayerPost
        )
    }

    if (showCreateAdminSheet && isDeveloper) {
        CreateAdminPostSheet(
            catalogGames = catalogGames,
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

    val currentPost = activeCommentPost
    if (currentPost != null) {
        val commentSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var commentText by remember { mutableStateOf("") }
        val comments = (commentsState as? DataState.Success)?.data.orEmpty()

        ModalBottomSheet(
            onDismissRequest = {
                activeCommentPost = null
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
                Text(
                    text = strings.commentsTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary
                )

                if (commentsState is DataState.Loading) {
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
                            .height(220.dp),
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
                                            color = ElectricCyan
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
                                onAddComment(currentPost.id, commentText) {
                                    commentText = ""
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

    val selectedDetailTarget = activeDetailPost
    if (selectedDetailTarget != null) {
        val livePost = posts.find { it.id == selectedDetailTarget.id } ?: selectedDetailTarget
        val detailLikes = likesByPost[livePost.id].orEmpty()
        val isLikedByMe = detailLikes.any { it.userId == currentUserId }
        val isOwner = livePost.userId == currentUserId
        val timeText = livePost.createdAt?.toDate()?.let { dateFmt.format(it) }.orEmpty()

        AccountListingDetailSheet(
            post = livePost,
            likeCount = detailLikes.size,
            isLikedByMe = isLikedByMe,
            isOwner = isOwner,
            isDeveloper = isDeveloper,
            timeText = timeText,
            privateContact = sellerContactsByPostId[livePost.id],
            commentsState = commentsState,
            onLoadPrivateContact = { onLoadSellerContact(livePost.id) },
            onToggleLike = { onToggleLike(livePost.id, isLikedByMe) },
            onAddComment = { body, onDone -> onAddComment(livePost.id, body, onDone) },
            onStartTradeChat = { onStartTradeChat(livePost) },
            onUpdateStatus = { newStatus -> onUpdateListingStatus(livePost.id, newStatus) },
            onRequestDelete = { pendingDeletePostId = livePost.id },
            onOpenGameDetail = onOpenGameDetail,
            onDismiss = {
                activeDetailPost = null
                onSelectPostForComments(null)
            }
        )
    }

    val deleteTargetId = pendingDeletePostId
    if (deleteTargetId != null) {
        DeletePostConfirmDialog(
            onConfirm = {
                pendingDeletePostId = null
                onDeletePost(deleteTargetId)
                if (activeDetailPost?.id == deleteTargetId) {
                    activeDetailPost = null
                    onSelectPostForComments(null)
                }
            },
            onDismiss = { pendingDeletePostId = null }
        )
    }
}
