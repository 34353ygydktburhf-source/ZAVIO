package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CommunityComment
import com.example.data.model.CommunityLike
import com.example.data.model.CommunityPost
import com.example.data.model.GameDossier
import com.example.data.model.SellerContactPrivate
import com.example.data.repository.ResolvedGameIcon
import com.example.i18n.LocalAppStrings
import com.example.ui.components.GameBannerImage
import com.example.ui.components.GameIconImage
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.ui.viewmodel.DataState
import java.text.SimpleDateFormat
import java.util.Locale

private enum class CommunitySectionTab {
    ADMIN_POST, ACCOUNT_LISTING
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
    onCreateAdminPost: (gameId: String, gameTitle: String, title: String, topic: String, body: String, onDone: () -> Unit) -> Unit,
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

    var activeSection by remember { mutableStateOf(CommunitySectionTab.ADMIN_POST) }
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
            CommunitySectionTab.ADMIN_POST -> posts.filter {
                it.postSection == "ADMIN_POST" || (it.postSection.isBlank() && it.authorRole == "DEVELOPER")
            }
            CommunitySectionTab.ACCOUNT_LISTING -> posts.filter {
                it.postSection == "ACCOUNT_LISTING"
            }
        }
    }
    val dateFmt = remember { SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault()) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(top = 10.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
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
            }

            // Strictly 2 Sections Only: 1) Admin Posts, 2) Player Accounts
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                    HorizontalDivider(color = palette.borderDim.copy(alpha = 0.5f))
                }
            }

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
                                        .padding(vertical = 22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ZavioMoodMascot(mood = ZavioMood.STARGAZER, size = 60.dp)
                                    Text(
                                        text = if (activeSection == CommunitySectionTab.ADMIN_POST) {
                                            strings.adminPostsEmptyTitle
                                        } else {
                                            strings.accountListingsEmptyTitle
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = if (activeSection == CommunitySectionTab.ADMIN_POST) {
                                            strings.adminPostsEmptySubtitle
                                        } else {
                                            strings.accountListingsEmptySubtitle
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textSecondary
                                    )
                                    if (activeSection == CommunitySectionTab.ADMIN_POST && isDeveloper) {
                                        GlassPrimaryButton(
                                            text = strings.publishAdminPostBtn,
                                            icon = Icons.Rounded.Add,
                                            accentGradient = listOf(SunsetAmber, ElectricCyan),
                                            onClick = { showCreateAdminSheet = true }
                                        )
                                    } else if (activeSection == CommunitySectionTab.ACCOUNT_LISTING) {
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
                    } else if (activeSection == CommunitySectionTab.ADMIN_POST) {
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

                            AdminPostCard(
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
                    } else {
                        items(sectionPosts, key = { it.id }) { post ->
                            val isOwner = post.userId == currentUserId
                            val timeText = post.createdAt?.toDate()?.let { dateFmt.format(it) }.orEmpty()

                            AccountListingCard(
                                post = post,
                                isOwner = isOwner,
                                isDeveloper = isDeveloper,
                                timeText = timeText,
                                privateContact = sellerContactsByPostId[post.id],
                                onLoadPrivateContact = { onLoadSellerContact(post.id) },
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
                    }
                }
            }
        }

        // FAB rules: Admin Posts FAB visible ONLY to Developer; Player Accounts FAB visible to everyone
        val showFab = (activeSection == CommunitySectionTab.ADMIN_POST && isDeveloper) ||
            (activeSection == CommunitySectionTab.ACCOUNT_LISTING)
        if (showFab) {
            FloatingActionButton(
                onClick = {
                    if (activeSection == CommunitySectionTab.ADMIN_POST) {
                        showCreateAdminSheet = true
                    } else {
                        showCreateAccountSheet = true
                    }
                },
                containerColor = if (activeSection == CommunitySectionTab.ADMIN_POST) SunsetAmber else EmeraldPulse,
                contentColor = Color.Black,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 104.dp)
                    .testTag("create_community_post_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = if (activeSection == CommunitySectionTab.ADMIN_POST) {
                        strings.publishAdminPostBtn
                    } else {
                        strings.sellAccountBtn
                    }
                )
            }
        }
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

@Composable
private fun AdminPostCard(
    post: CommunityPost,
    matchedGame: GameDossier?,
    likeCount: Int,
    isLikedByMe: Boolean,
    canDelete: Boolean,
    timeText: String,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onDelete: () -> Unit,
    onOpenGameDetail: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_post_${post.id}")
    ) {
        // Editorial Social Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                ListingAuthorAvatar(
                    authorName = post.authorName,
                    isDeveloperAuthor = true,
                    size = 42.dp
                )
                Column(modifier = Modifier.weight(1f)) {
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
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = strings.accountRoleDeveloper,
                            tint = SunsetAmber,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = post.topic.ifBlank { strings.accountRoleDeveloper },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = SunsetAmber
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
            }

            if (canDelete) {
                IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = strings.deletePostLabel,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Headline & Body Copy
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (post.title.isNotBlank()) {
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.textPrimary
                )
            }
            Text(
                text = post.body,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textPrimary.copy(alpha = 0.94f)
            )
        }

        // Optional Edge-to-Edge Linked Game Banner or Compact Pill
        if (matchedGame != null) {
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = post.gameId.isNotBlank()) {
                        if (post.gameId.isNotBlank()) onOpenGameDetail(post.gameId)
                    }
            ) {
                GameBannerImage(
                    game = matchedGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.56f))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameIconImage(
                        game = matchedGame,
                        size = 32.dp,
                        shape = RoundedCornerShape(8.dp)
                    )
                    Text(
                        text = if (strings.isArabic) matchedGame.titleAr else matchedGame.title,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = strings.openGamePageBtn,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ElectricCyan
                    )
                }
            }
        } else if (post.gameTitle.isNotBlank() && post.gameTitle != "ZAVIO") {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.surfaceElevated,
                border = BorderStroke(0.75.dp, palette.glassBorder),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = post.gameId.isNotBlank()) {
                        if (post.gameId.isNotBlank()) onOpenGameDetail(post.gameId)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = post.gameTitle,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = ElectricCyan
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            SocialPostActionBar(
                postId = post.id,
                likeCount = likeCount,
                isLikedByMe = isLikedByMe,
                onToggleLike = onToggleLike,
                onOpenComments = onOpenComments
            )
        }

        HorizontalDivider(
            thickness = 0.75.dp,
            color = palette.borderDim.copy(alpha = 0.55f)
        )
    }
}
