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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.model.HeldPiiRecord
import com.example.data.model.TradeChat
import com.example.data.model.TradeMessage
import com.example.i18n.LocalAppStrings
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

@Composable
fun TradeChatsInboxScreen(
    chatsState: DataState<List<TradeChat>>,
    isDeveloper: Boolean,
    currentUserId: String,
    onOpenTradeChat: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val context = LocalContext.current
    val dateFmt = remember { SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.glassFill,
                    border = BorderStroke(0.75.dp, palette.glassBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("trade_inbox_back_btn")
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.backLabel,
                            tint = palette.textPrimary
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.tradeChatsTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                    Text(
                        text = strings.tradeChatsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        when (chatsState) {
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
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = chatsState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonRose
                        )
                    }
                }
            }
            is DataState.Success -> {
                val sortedChats = chatsState.data.sortedWith(
                    compareByDescending<TradeChat> {
                        if (isDeveloper) {
                            when (it.mediatorStatus) {
                                "REQUESTED" -> 3
                                "JOINED" -> 2
                                "NONE" -> 1
                                else -> 0
                            }
                        } else 0
                    }.thenByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                )

                if (sortedChats.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ZavioMoodMascot(mood = ZavioMood.ANCHOR, size = 64.dp)
                                Text(
                                    text = strings.noTradeChatsTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = strings.noTradeChatsSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(sortedChats, key = { it.id }) { chat ->
                        val statusBadge = when (chat.mediatorStatus) {
                            "REQUESTED" -> strings.mediatorRequestedBadge to SunsetAmber
                            "JOINED" -> strings.mediatorJoinedBadge to EmeraldPulse
                            "CLOSED" -> strings.mediatorClosedBadge to palette.textSecondary
                            else -> "" to ElectricCyan
                        }
                        val partnerLabel = when {
                            isDeveloper && currentUserId != chat.buyerUid && currentUserId != chat.sellerUid ->
                                "${chat.buyerName} <-> ${chat.sellerName}"
                            currentUserId == chat.sellerUid -> "${strings.tradeRoleBuyer}: ${chat.buyerName}"
                            else -> "${strings.tradeRoleSeller}: ${chat.sellerName}"
                        }
                        val timeText = (chat.updatedAt ?: chat.createdAt)?.toDate()?.let { dateFmt.format(it) }.orEmpty()

                        GlassCard(
                            onClick = { onOpenTradeChat(chat.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("trade_chat_item_${chat.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(palette.surfaceElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (chat.gameIconUrl.isNotBlank()) {
                                        SubcomposeAsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(chat.gameIconUrl)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = chat.gameTitle,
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

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${chat.gameTitle} • ${chat.priceText}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (timeText.isNotEmpty()) {
                                            Text(
                                                text = timeText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary
                                            )
                                        }
                                    }

                                    Text(
                                        text = partnerLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectricCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    if (chat.lastMessage.isNotBlank()) {
                                        Text(
                                            text = chat.lastMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (statusBadge.first.isNotBlank()) {
                                        Surface(
                                            shape = CircleShape,
                                            color = statusBadge.second.copy(alpha = 0.14f),
                                            border = BorderStroke(0.75.dp, statusBadge.second.copy(alpha = 0.45f))
                                        ) {
                                            Text(
                                                text = statusBadge.first,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = statusBadge.second,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
fun TradeChatRoomScreen(
    chat: TradeChat?,
    messagesState: DataState<List<TradeMessage>>,
    heldPiiByMessageId: Map<String, HeldPiiRecord>,
    currentUserId: String,
    isDeveloper: Boolean,
    onRequestMediator: (TradeChat) -> Unit,
    onJoinAsMediator: (TradeChat) -> Unit,
    onApproveHeldPii: (chatId: String, messageId: String, rawText: String) -> Unit,
    onCloseMediation: (TradeChat, markListingSold: Boolean) -> Unit,
    onSendMessage: (TradeChat, rawBody: String, onSent: () -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    var draftText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val messages = (messagesState as? DataState.Success)?.data.orEmpty()
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Top Header
        Surface(
            color = palette.surfaceCard,
            border = BorderStroke(0.75.dp, palette.glassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("trade_chat_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.backLabel,
                            tint = palette.textPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = chat?.let { "${it.gameTitle} • ${it.priceText}" } ?: strings.tradeChatsTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (chat != null) {
                            Text(
                                text = "${chat.buyerName} <-> ${chat.sellerName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (chat != null) {
                        val badgeInfo = when (chat.mediatorStatus) {
                            "REQUESTED" -> strings.mediatorRequestedBadge to SunsetAmber
                            "JOINED" -> strings.mediatorJoinedBadge to EmeraldPulse
                            "CLOSED" -> strings.mediatorClosedBadge to palette.textSecondary
                            else -> null
                        }
                        if (badgeInfo != null) {
                            Surface(
                                shape = CircleShape,
                                color = badgeInfo.second.copy(alpha = 0.14f),
                                border = BorderStroke(0.75.dp, badgeInfo.second.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = badgeInfo.first,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = badgeInfo.second,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Mediator Controls Row
                if (chat != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isDeveloper && chat.mediatorStatus == "NONE") {
                            GlassPill(
                                text = strings.requestMediatorBtn,
                                icon = Icons.Rounded.Gavel,
                                accentColor = SunsetAmber,
                                selected = true,
                                modifier = Modifier.testTag("request_mediator_btn"),
                                onClick = { onRequestMediator(chat) }
                            )
                        }
                        if (isDeveloper && (chat.mediatorStatus == "NONE" || chat.mediatorStatus == "REQUESTED")) {
                            GlassPill(
                                text = strings.joinAsMediatorBtn,
                                icon = Icons.Rounded.VerifiedUser,
                                accentColor = EmeraldPulse,
                                selected = true,
                                modifier = Modifier.testTag("join_as_mediator_btn"),
                                onClick = { onJoinAsMediator(chat) }
                            )
                        }
                        if (isDeveloper && chat.mediatorStatus == "JOINED") {
                            GlassPill(
                                text = strings.closeMediationSoldBtn,
                                icon = Icons.Rounded.CheckCircle,
                                accentColor = EmeraldPulse,
                                selected = true,
                                modifier = Modifier.testTag("close_mediation_sold_btn"),
                                onClick = { onCloseMediation(chat, true) }
                            )
                            GlassPill(
                                text = strings.closeMediationCancelBtn,
                                icon = Icons.Rounded.Close,
                                accentColor = NeonRose,
                                selected = false,
                                modifier = Modifier.testTag("close_mediation_cancel_btn"),
                                onClick = { onCloseMediation(chat, false) }
                            )
                        }
                    }
                }
            }
        }

        // Anti-bypass safety notice
        Surface(
            color = CyberViolet.copy(alpha = 0.12f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = CyberViolet,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = strings.escrowSafetyNotice,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }
        }

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messagesState is DataState.Loading && messages.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ElectricCyan)
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isMine = msg.senderUid == currentUserId
                val isMediatorMsg = msg.senderRole == "MEDIATOR" || msg.messageType == "SYSTEM"
                val heldRecord = heldPiiByMessageId[msg.id]
                val isHeld = msg.piiStatus == "HELD_FOR_MEDIATOR"
                val isApproved = msg.piiStatus == "APPROVED_BY_MEDIATOR"

                val roleLabel = when (msg.senderRole) {
                    "MEDIATOR" -> strings.tradeRoleMediator
                    "SELLER" -> strings.tradeRoleSeller
                    else -> strings.tradeRoleBuyer
                }
                val accent = when (msg.senderRole) {
                    "MEDIATOR" -> SunsetAmber
                    "SELLER" -> EmeraldPulse
                    else -> ElectricCyan
                }
                val timeText = msg.createdAt?.toDate()?.let { timeFormat.format(it) }.orEmpty()

                if (msg.messageType == "SYSTEM") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SunsetAmber.copy(alpha = 0.14f),
                        border = BorderStroke(0.75.dp, SunsetAmber.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = SunsetAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = msg.body,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textPrimary
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isMine) 16.dp else 4.dp,
                                bottomEnd = if (isMine) 4.dp else 16.dp
                            ),
                            color = when {
                                isMediatorMsg -> SunsetAmber.copy(alpha = 0.16f)
                                isMine -> accent.copy(alpha = 0.16f)
                                else -> palette.surfaceElevated
                            },
                            border = BorderStroke(
                                0.75.dp,
                                if (isHeld) SunsetAmber.copy(alpha = 0.55f) else palette.glassBorder
                            ),
                            modifier = Modifier.fillMaxWidth(0.84f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${msg.senderName} • $roleLabel",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = accent
                                    )
                                    if (timeText.isNotEmpty()) {
                                        Text(
                                            text = timeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                }

                                when {
                                    isHeld -> {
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
                                                text = strings.heldPiiMaskedNotice,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = SunsetAmber
                                            )
                                        }
                                        if (isDeveloper && heldRecord != null && chat != null) {
                                            HorizontalDivider(color = palette.glassBorder.copy(alpha = 0.5f))
                                            Text(
                                                text = "${strings.heldPiiDevInspectTitle} ${heldRecord.rawText}",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = palette.textPrimary
                                            )
                                            GlassPrimaryButton(
                                                text = strings.approveHeldPiiBtn,
                                                icon = Icons.Rounded.CheckCircle,
                                                accentGradient = listOf(EmeraldPulse, EmeraldPulse),
                                                onClick = {
                                                    onApproveHeldPii(chat.id, msg.id, heldRecord.rawText)
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("approve_pii_${msg.id}")
                                            )
                                        }
                                    }
                                    isApproved && msg.approvedText.isNotBlank() -> {
                                        Text(
                                            text = msg.approvedText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.textPrimary
                                        )
                                    }
                                    else -> {
                                        Text(
                                            text = msg.body,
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

        // Composer
        if (chat != null) {
            Surface(
                color = palette.surfaceCard,
                border = BorderStroke(0.75.dp, palette.glassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        placeholder = { Text(strings.tradeChatInputHint, color = palette.textSecondary) },
                        maxLines = 4,
                        shape = RoundedCornerShape(22.dp),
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
                            .testTag("trade_chat_input")
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (draftText.isNotBlank()) EmeraldPulse else palette.surfaceElevated,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(enabled = draftText.isNotBlank()) {
                                val messageToSend = draftText
                                onSendMessage(chat, messageToSend) {
                                    draftText = ""
                                }
                            }
                            .testTag("trade_chat_send_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = strings.sendReply,
                                tint = if (draftText.isNotBlank()) Color.Black else palette.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
