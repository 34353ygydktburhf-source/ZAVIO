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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.DeveloperDefaults
import com.example.data.model.GameDossier
import com.example.data.model.SupportMessage
import com.example.data.model.SupportThread
import com.example.i18n.LocalAppStrings
import com.example.ui.components.FrostedStickyHeader
import com.example.ui.components.GameIconImage
import com.example.ui.components.GlassPageHeader
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.components.ZavioTypingDotsWave
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.ui.viewmodel.DataState
import com.example.util.AccountVaultCrypto
import com.example.util.DecryptedAccountPacket
import com.example.util.DeviceAnalyzer
import com.example.util.ImageUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun SupportTicketsScreen(
    threadsState: DataState<List<SupportThread>>,
    isDeveloperInbox: Boolean,
    onOpenThread: (String) -> Unit,
    onOpenNewTicket: (() -> Unit)?,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    var statusFilter by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassPageHeader(
            title = if (isDeveloperInbox) strings.developerInboxTitle else strings.supportTicketsTitle,
            subtitle = if (isDeveloperInbox) strings.developerInboxSubtitle else null,
            onBack = onBack,
            backContentDescription = strings.backLabel,
            trailingContent = if (onOpenNewTicket != null) {
                {
                    Surface(
                        shape = CircleShape,
                        color = ElectricCyan.copy(alpha = 0.16f),
                        border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.45f)),
                        modifier = Modifier.size(46.dp)
                    ) {
                        IconButton(onClick = onOpenNewTicket) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = strings.newTicketTitle,
                                tint = ElectricCyan
                            )
                        }
                    }
                }
            } else null
        )

        if (isDeveloperInbox) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassPill(
                    text = strings.filterAll,
                    selected = statusFilter == null,
                    accentColor = ElectricCyan,
                    onClick = { statusFilter = null }
                )
                GlassPill(
                    text = strings.statusOpen,
                    selected = statusFilter == "OPEN",
                    accentColor = ElectricCyan,
                    onClick = { statusFilter = "OPEN" }
                )
                GlassPill(
                    text = strings.statusResolved,
                    selected = statusFilter == "RESOLVED",
                    accentColor = EmeraldPulse,
                    onClick = { statusFilter = "RESOLVED" }
                )
            }
        }

        HorizontalDivider(color = palette.borderDim.copy(alpha = 0.55f))

        when (threadsState) {
            is DataState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ElectricCyan)
                }
            }

            is DataState.Error -> {
                Text(
                    text = threadsState.message,
                    color = NeonRose,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }

            is DataState.Success -> {
                val filtered = if (statusFilter == null) {
                    threadsState.data
                } else {
                    threadsState.data.filter { it.status == statusFilter }
                }
                if (filtered.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        ZavioMoodMascot(mood = ZavioMood.STARGAZER, size = 68.dp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = strings.noTicketsYet,
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.textSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { thread ->
                            val statusColor = when (thread.status) {
                                "RESOLVED" -> EmeraldPulse
                                "IN_PROGRESS" -> SunsetAmber
                                else -> ElectricCyan
                            }
                            val statusText = when (thread.status) {
                                "RESOLVED" -> strings.statusResolved
                                "IN_PROGRESS" -> strings.statusInProgress
                                else -> strings.statusOpen
                            }
                            val highlightUnread = isDeveloperInbox && thread.unreadByDeveloper
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = palette.surfaceCard,
                                border = BorderStroke(
                                    width = if (highlightUnread) 1.dp else 0.75.dp,
                                    color = if (highlightUnread) EmeraldPulse.copy(alpha = 0.55f) else palette.borderDim
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onOpenThread(thread.id) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(modifier = Modifier.size(50.dp)) {
                                        if (!isDeveloperInbox) {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_developer_avatar),
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                                    .scale(1.08f)
                                            )
                                        } else {
                                            Surface(
                                                shape = CircleShape,
                                                color = ElectricCyan.copy(alpha = 0.16f),
                                                border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.35f)),
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = thread.userName.take(1).uppercase().ifBlank { "P" },
                                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = ElectricCyan
                                                    )
                                                }
                                            }
                                        }
                                        if (highlightUnread) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(EmeraldPulse)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = thread.subject,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Surface(
                                                shape = CircleShape,
                                                color = statusColor.copy(alpha = 0.15f),
                                                border = BorderStroke(0.6.dp, statusColor.copy(alpha = 0.4f))
                                            ) {
                                                Text(
                                                    text = statusText,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = statusColor,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${thread.userName} • ${thread.category}" +
                                                if (thread.gameTitle.isNotBlank()) " • ${thread.gameTitle}" else "",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ElectricCyan,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val parsedPreview = remember(thread.lastMessage) {
                                            parseStoreOrderMessage(thread.lastMessage)
                                        }
                                        val displayPreview = if (parsedPreview != null) {
                                            "${parsedPreview.gameTitle} • ${parsedPreview.paymentMethod} • ${parsedPreview.totalPrice}"
                                        } else {
                                            thread.lastMessage
                                        }
                                        Text(
                                            text = displayPreview,
                                            style = MaterialTheme.typography.bodySmall,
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
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewSupportTicketScreen(
    whatsappNumber: String,
    onCreateTicket: (category: String, subject: String, gameTitle: String, message: String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val resolvedWhatsapp = whatsappNumber.takeIf { it.isNotBlank() && it != "201000000000" }
        ?: DeveloperDefaults.WHATSAPP_NUMBER
    var selectedCategory by remember { mutableStateOf("BUG_REPORT") }
    var subject by remember { mutableStateOf("") }
    var gameTitle by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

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
            title = strings.newTicketTitle,
            onBack = onBack,
            backContentDescription = strings.backLabel
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val cats = listOf(
                    "BUG_REPORT" to strings.ticketCategoryBug,
                    "GAME_ISSUE" to strings.ticketCategoryGame,
                    "STORE_INQUIRY" to strings.ticketCategoryStore,
                    "GENERAL" to strings.ticketCategoryGeneral
                )
                cats.forEach { (code, label) ->
                    GlassPill(
                        text = label,
                        selected = selectedCategory == code,
                        accentColor = ElectricCyan,
                        onClick = { selectedCategory = code }
                    )
                }
            }

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text(strings.ticketSubjectHint) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ticket_subject_input")
            )

            OutlinedTextField(
                value = gameTitle,
                onValueChange = { gameTitle = it },
                label = { Text(strings.ticketGameHint) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text(strings.ticketMessageHint) },
                minLines = 4,
                maxLines = 8,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ticket_body_input")
            )

            GlassPrimaryButton(
                text = strings.sendTicketBtn,
                icon = Icons.AutoMirrored.Rounded.Send,
                enabled = subject.isNotBlank() && body.isNotBlank(),
                onClick = { onCreateTicket(selectedCategory, subject, gameTitle, body) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_ticket_button")
            )

            GlassPrimaryButton(
                text = strings.sendViaWhatsappToo,
                icon = Icons.AutoMirrored.Rounded.Chat,
                accentGradient = listOf(EmeraldPulse, EmeraldPulse),
                onClick = {
                    val text = buildString {
                        append("[$selectedCategory] ")
                        if (subject.isNotBlank()) append(subject).append("\n")
                        if (gameTitle.isNotBlank()) append("Game: ").append(gameTitle).append("\n")
                        append(body)
                    }
                    DeviceAnalyzer.openWhatsAppChat(context, resolvedWhatsapp, text)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportThreadChatScreen(
    thread: SupportThread?,
    messagesState: DataState<List<SupportMessage>>,
    allGames: List<GameDossier>,
    isDeveloper: Boolean,
    onSendText: (SupportThread, String, () -> Unit) -> Unit,
    onSendImage: (thread: SupportThread, caption: String, imageBase64: String, () -> Unit) -> Unit,
    onSendAppShare: (
        thread: SupportThread,
        appName: String,
        appPackage: String,
        appUrl: String,
        () -> Unit
    ) -> Unit,
    onSendAccountVault: (
        thread: SupportThread,
        provider: String,
        ciphertext: String,
        salt: String,
        iv: String,
        hint: String,
        () -> Unit
    ) -> Unit,
    onOpenGameDetail: (String) -> Unit,
    onToggleStatus: (SupportThread) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val scope = rememberCoroutineScope()
    var replyText by remember { mutableStateOf("") }
    var isProcessingAttachment by remember { mutableStateOf(false) }
    var attachmentError by remember { mutableStateOf<String?>(null) }

    var showAttachmentMenu by remember { mutableStateOf(false) }
    var showAppShareSheet by remember { mutableStateOf(false) }
    var showAccountVaultSheet by remember { mutableStateOf(false) }
    var previewBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    val listState = rememberLazyListState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val currentThread = thread ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            isProcessingAttachment = true
            attachmentError = null
            scope.launch {
                val res = ImageUtils.encodeUriToJpegBase64(context, uri)
                res.fold(
                    onSuccess = { b64 ->
                        onSendImage(currentThread, replyText.trim(), b64) {
                            replyText = ""
                            isProcessingAttachment = false
                        }
                    },
                    onFailure = { err ->
                        isProcessingAttachment = false
                        attachmentError = err.localizedMessage ?: "Failed to attach photo"
                    }
                )
            }
        }
    }

    val messages = (messagesState as? DataState.Success)?.data.orEmpty()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    val chatMood = when {
        isProcessingAttachment -> ZavioMood.WILDCARD
        thread?.status == "RESOLVED" -> ZavioMood.SUNBEAM
        thread?.status == "IN_PROGRESS" -> ZavioMood.STORYWEAVER
        thread?.category == "STORE_INQUIRY" -> ZavioMood.QUIET_FLAME
        thread?.category == "BUG_REPORT" -> ZavioMood.CHALLENGER
        else -> ZavioMood.ANCHOR
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Modern Conversational Header
        FrostedStickyHeader {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.surfaceElevated,
                    border = BorderStroke(0.75.dp, palette.borderDim),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("back_button")
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.backLabel,
                            tint = palette.textPrimary
                        )
                    }
                }
                Image(
                    painter = painterResource(id = R.drawable.img_developer_avatar),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .scale(1.08f)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = thread?.subject ?: strings.supportTicketsTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (thread?.status == "RESOLVED") EmeraldPulse else ElectricCyan)
                        )
                        Text(
                            text = thread?.let { "${it.userName} • ${it.category}" }.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                ZavioMoodMascot(mood = chatMood, size = 30.dp)
                if (isDeveloper && thread != null) {
                    GlassPill(
                        text = if (thread.status == "RESOLVED") strings.reopenTicket else strings.markResolved,
                        icon = Icons.Rounded.CheckCircle,
                        accentColor = if (thread.status == "RESOLVED") SunsetAmber else EmeraldPulse,
                        selected = true,
                        onClick = { onToggleStatus(thread) }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (messagesState) {
                is DataState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ElectricCyan)
                    }
                }

                is DataState.Error -> {
                    Text(
                        text = messagesState.message,
                        color = NeonRose,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                is DataState.Success -> {
                    val reversed = remember(messagesState.data) { messagesState.data.asReversed() }
                    LazyColumn(
                        state = listState,
                        reverseLayout = true,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom)
                    ) {
                        if (isProcessingAttachment) {
                            item(key = "uploading_attachment_indicator") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = ElectricCyan.copy(alpha = 0.16f),
                                        border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.35f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            ZavioTypingDotsWave(dotColor = ElectricCyan)
                                            Text(
                                                text = if (strings.isArabic) "جارٍ تجهيز وإرسال المرفق..." else "Encrypting & uploading...",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = palette.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        items(reversed, key = { it.id }) { msg ->
                            Box(modifier = Modifier.animateItem()) {
                                RichSupportMessageBubble(
                                    msg = msg,
                                    isCurrentViewerDeveloper = isDeveloper,
                                    allGames = allGames,
                                    onPreviewImage = { previewBitmap = it },
                                    onOpenGame = onOpenGameDetail
                                )
                            }
                        }
                    }
                }
            }
        }

        if (attachmentError != null) {
            Text(
                text = attachmentError.orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                color = NeonRose,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        if (thread != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.background.copy(alpha = 0.95f))
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(
                        1.dp,
                        if (replyText.isNotBlank()) ElectricCyan.copy(alpha = 0.45f) else palette.borderDim
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ElectricCyan.copy(alpha = 0.14f),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                        ) {
                            IconButton(
                                enabled = !isProcessingAttachment,
                                onClick = { showAttachmentMenu = true },
                                modifier = Modifier.testTag("chat_attach_button")
                            ) {
                                if (isProcessingAttachment) {
                                    CircularProgressIndicator(
                                        color = ElectricCyan,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = strings.attachImage,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (replyText.isEmpty()) {
                                Text(
                                    text = strings.replyHint,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = replyText,
                                onValueChange = { replyText = it },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textPrimary),
                                cursorBrush = SolidColor(ElectricCyan),
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("chat_reply_input")
                            )
                        }

                        val canSend = replyText.isNotBlank()
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (canSend) {
                                        Brush.linearGradient(listOf(ElectricCyan, Color(0xFF1D6CE0)))
                                    } else {
                                        Brush.linearGradient(listOf(palette.surfaceElevated, palette.surfaceElevated))
                                    }
                                )
                                .clickable(enabled = canSend) {
                                    val toSend = replyText
                                    replyText = ""
                                    onSendText(thread, toSend) {}
                                }
                                .testTag("chat_send_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = strings.sendReply,
                                tint = if (canSend) Color.White else palette.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // 1. Attachment Picker Bottom Sheet
    if (showAttachmentMenu && thread != null) {
        ModalBottomSheet(
            onDismissRequest = { showAttachmentMenu = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface,
            contentColor = palette.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AttachmentOptionRow(
                    icon = Icons.Rounded.PhotoLibrary,
                    label = strings.attachImage,
                    accent = ElectricCyan,
                    onClick = {
                        showAttachmentMenu = false
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )
                AttachmentOptionRow(
                    icon = Icons.Rounded.Apps,
                    label = strings.shareGameApp,
                    accent = EmeraldPulse,
                    onClick = {
                        showAttachmentMenu = false
                        showAppShareSheet = true
                    }
                )
                AttachmentOptionRow(
                    icon = Icons.Rounded.Lock,
                    label = strings.addEncryptedAccount,
                    accent = CyberViolet,
                    onClick = {
                        showAttachmentMenu = false
                        showAccountVaultSheet = true
                    }
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // 2. Game / Installed App Share Sheet
    if (showAppShareSheet && thread != null) {
        val installedApps = remember { DeviceAnalyzer.findInstalledShareableApps(context) }
        ModalBottomSheet(
            onDismissRequest = { showAppShareSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.surface,
            contentColor = palette.textPrimary
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = strings.shareGameApp,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary
                    )
                }
                if (installedApps.isNotEmpty()) {
                    item {
                        Text(
                            text = strings.installedOnDeviceHeader,
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldPulse
                        )
                    }
                    items(installedApps, key = { "share_inst_${it.packageName}" }) { app ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.75.dp, palette.borderDim),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    showAppShareSheet = false
                                    onSendAppShare(
                                        thread,
                                        app.appName,
                                        app.packageName,
                                        "https://play.google.com/store/apps/details?id=${app.packageName}"
                                    ) {}
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = null,
                                    tint = EmeraldPulse
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(app.appName, color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
                                    Text(app.packageName, color = palette.textSecondary, style = MaterialTheme.typography.labelSmall)
                                }
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = EmeraldPulse)
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = strings.exploreCatalogTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                }
                items(allGames, key = { "share_cat_${it.id}" }) { game ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surfaceElevated,
                        border = BorderStroke(0.75.dp, palette.borderDim),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                showAppShareSheet = false
                                val url = game.playStoreUrl.ifBlank {
                                    game.officialWebUrl.ifBlank { game.altStoreUrl }
                                }
                                onSendAppShare(
                                    thread,
                                    game.title.ifBlank { game.titleAr },
                                    game.androidPackage,
                                    url
                                ) {}
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GameIconImage(game = game, size = 42.dp, shape = RoundedCornerShape(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = game.title.ifBlank { game.titleAr },
                                    color = palette.textPrimary,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(game.developer, color = palette.textSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = ElectricCyan)
                        }
                    }
                }
            }
        }
    }

    // 3. Encrypted Account Vault Creator Sheet
    if (showAccountVaultSheet && thread != null) {
        EncryptedAccountVaultSheet(
            onDismiss = { showAccountVaultSheet = false },
            onEncryptAndSend = { provider, ciphertext, salt, iv, hint ->
                showAccountVaultSheet = false
                onSendAccountVault(thread, provider, ciphertext, salt, iv, hint) {}
            }
        )
    }

    // 4. Fullscreen Natural-Aspect Photo Preview Dialog
    val fullBmp = previewBitmap
    if (fullBmp != null) {
        Dialog(
            onDismissRequest = { previewBitmap = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.96f))
                    .clickable { previewBitmap = null }
            ) {
                Image(
                    bitmap = fullBmp,
                    contentDescription = strings.viewFullPhotoDesc,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 56.dp)
                )
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp)
                        .size(48.dp)
                ) {
                    IconButton(onClick = { previewBitmap = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.closeLabel, tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun AttachmentOptionRow(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    val palette = ZavioTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.75.dp, palette.borderDim),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.16f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent)
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EncryptedAccountVaultSheet(
    onDismiss: () -> Unit,
    onEncryptAndSend: (
        provider: String,
        ciphertext: String,
        salt: String,
        iv: String,
        hint: String
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val clipboard = LocalClipboardManager.current
    val providers = listOf("Google", "Facebook", "Email", "Phone", "Riot / Steam")
    var selectedProvider by remember { mutableStateOf("Google") }
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var unlockCode by remember { mutableStateOf(AccountVaultCrypto.generateUnlockCode()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyberViolet,
        unfocusedBorderColor = palette.borderDim,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        focusedLabelColor = CyberViolet,
        unfocusedLabelColor = palette.textSecondary,
        focusedContainerColor = palette.surfaceElevated,
        unfocusedContainerColor = palette.surfaceElevated
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.surface,
        contentColor = palette.textPrimary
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = CyberViolet)
                Text(
                    text = strings.addEncryptedAccount,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
            }

            Text(
                text = strings.accountProviderLabel,
                style = MaterialTheme.typography.labelLarge,
                color = palette.textSecondary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                providers.forEach { p ->
                    GlassPill(
                        text = p,
                        selected = selectedProvider == p,
                        accentColor = CyberViolet,
                        onClick = { selectedProvider = p }
                    )
                }
            }

            OutlinedTextField(
                value = identifier,
                onValueChange = { identifier = it },
                label = { Text(strings.accountEmailOrPhone) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(strings.accountPassword) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(strings.accountNotesHint) },
                maxLines = 3,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = unlockCode,
                    onValueChange = { unlockCode = it },
                    label = { Text(strings.unlockCodeLabel) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                GlassPill(
                    text = strings.generateCode,
                    icon = Icons.Rounded.Key,
                    accentColor = SunsetAmber,
                    selected = true,
                    onClick = { unlockCode = AccountVaultCrypto.generateUnlockCode() }
                )
                IconButton(onClick = { clipboard.setText(AnnotatedString(unlockCode)) }) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = ElectricCyan)
                }
            }

            if (errorMsg != null) {
                Text(errorMsg.orEmpty(), color = NeonRose, style = MaterialTheme.typography.labelMedium)
            }

            GlassPrimaryButton(
                text = strings.sendEncryptedAccountBtn,
                icon = Icons.Rounded.Lock,
                accentGradient = listOf(CyberViolet, ElectricCyan),
                enabled = identifier.isNotBlank() && password.isNotBlank() && unlockCode.isNotBlank(),
                onClick = {
                    val res = AccountVaultCrypto.encrypt(
                        provider = selectedProvider,
                        identifier = identifier,
                        password = password,
                        notes = notes,
                        unlockCode = unlockCode
                    )
                    res.fold(
                        onSuccess = { packet ->
                            onEncryptAndSend(
                                packet.provider,
                                packet.ciphertextBase64,
                                packet.saltBase64,
                                packet.ivBase64,
                                packet.hint
                            )
                        },
                        onFailure = { err -> errorMsg = err.localizedMessage }
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun RichSupportMessageBubble(
    msg: SupportMessage,
    isCurrentViewerDeveloper: Boolean,
    allGames: List<GameDossier>,
    onPreviewImage: (ImageBitmap) -> Unit,
    onOpenGame: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val clipboard = LocalClipboardManager.current

    val isDevMsg = msg.senderRole == "DEVELOPER"
    val isMine = (isCurrentViewerDeveloper && isDevMsg) || (!isCurrentViewerDeveloper && !isDevMsg)
    val bubbleShape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (isMine) 20.dp else 5.dp,
        bottomEnd = if (isMine) 5.dp else 20.dp
    )
    val timeLabel = remember(msg.createdAt) {
        msg.createdAt?.toDate()?.let { date ->
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
        }.orEmpty()
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isMine && isDevMsg) {
            Image(
                painter = painterResource(id = R.drawable.img_developer_avatar),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .scale(1.08f)
            )
            Spacer(Modifier.width(8.dp))
        }

        val bubbleBg = if (isMine) {
            Brush.linearGradient(listOf(Color(0xFF176EE5), Color(0xFF0EA5E9)))
        } else {
            Brush.linearGradient(listOf(palette.surfaceCard, palette.surfaceCard))
        }

        Surface(
            shape = bubbleShape,
            color = Color.Transparent,
            border = if (isMine) null else BorderStroke(0.75.dp, palette.borderDim),
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clip(bubbleShape)
                .background(bubbleBg)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (isDevMsg) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = if (isMine) Color.White else ElectricCyan,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = msg.senderName,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isMine) Color.White.copy(alpha = 0.9f) else ElectricCyan
                    )
                    if (timeLabel.isNotBlank()) {
                        Text(
                            text = "• $timeLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isMine) Color.White.copy(alpha = 0.72f) else palette.textSecondary
                        )
                    }
                }

                when (msg.messageType) {
                    "IMAGE" -> {
                        val bmp = remember(msg.imageBase64) {
                            ImageUtils.decodeBase64ToImageBitmap(msg.imageBase64)
                        }
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = msg.body,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onPreviewImage(bmp) }
                            )
                        }
                        if (msg.body.isNotBlank() && msg.body != "[Photo]") {
                            Text(
                                text = msg.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isMine) Color.White else palette.textPrimary
                            )
                        }
                    }

                    "APP_SHARE" -> {
                        val matchedGame = remember(msg.sharedAppName, msg.sharedAppPackage, allGames) {
                            allGames.firstOrNull { g ->
                                (msg.sharedAppPackage.isNotBlank() && g.androidPackage == msg.sharedAppPackage) ||
                                    g.title.equals(msg.sharedAppName, ignoreCase = true) ||
                                    g.titleAr.equals(msg.sharedAppName, ignoreCase = true)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (matchedGame != null) {
                                    GameIconImage(game = matchedGame, size = 44.dp, shape = RoundedCornerShape(10.dp))
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = EmeraldPulse.copy(alpha = 0.16f),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = EmeraldPulse)
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = msg.sharedAppName.ifBlank { msg.body },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (msg.sharedAppPackage.isNotBlank()) {
                                        Text(
                                            text = msg.sharedAppPackage,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        if (matchedGame != null) {
                                            onOpenGame(matchedGame.id)
                                        } else if (msg.sharedAppUrl.isNotBlank()) {
                                            DeviceAnalyzer.openExternalUrl(context, msg.sharedAppUrl)
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = strings.openSharedGameBtn,
                                        tint = EmeraldPulse
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val shareTxt = "${msg.sharedAppName}\n${msg.sharedAppUrl}"
                                        ImageUtils.shareTextExternally(context, msg.sharedAppName, shareTxt)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = strings.shareGameLabel,
                                        tint = ElectricCyan
                                    )
                                }
                            }
                        }
                    }

                    "ACCOUNT_VAULT" -> {
                        var unlockCodeInput by remember(msg.id) { mutableStateOf("") }
                        var decrypted by remember(msg.id) { mutableStateOf<DecryptedAccountPacket?>(null) }
                        var unlockError by remember(msg.id) { mutableStateOf(false) }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(
                                0.85.dp,
                                if (decrypted != null) EmeraldPulse.copy(alpha = 0.55f) else CyberViolet.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ZavioMoodMascot(
                                        mood = if (decrypted != null) ZavioMood.SUNBEAM else ZavioMood.QUIET_FLAME,
                                        size = 28.dp
                                    )
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_zavio_vault_shield),
                                        contentDescription = null,
                                        tint = if (decrypted != null) EmeraldPulse else CyberViolet,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${strings.accountVaultTitle} • ${msg.vaultProvider}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                }
                                if (msg.vaultHint.isNotBlank()) {
                                    Text(
                                        text = msg.vaultHint,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textSecondary
                                    )
                                }

                                val unlocked = decrypted
                                if (unlocked == null) {
                                    OutlinedTextField(
                                        value = unlockCodeInput,
                                        onValueChange = {
                                            unlockCodeInput = it
                                            unlockError = false
                                        },
                                        placeholder = { Text(strings.enterUnlockCodeHint, color = palette.textSecondary) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CyberViolet,
                                            unfocusedBorderColor = palette.borderDim,
                                            focusedTextColor = palette.textPrimary,
                                            unfocusedTextColor = palette.textPrimary,
                                            focusedContainerColor = palette.surfaceCard,
                                            unfocusedContainerColor = palette.surfaceCard
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (unlockError) {
                                        Text(
                                            text = strings.invalidUnlockCode,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonRose
                                        )
                                    }
                                    GlassPrimaryButton(
                                        text = strings.unlockAccountBtn,
                                        icon = Icons.Rounded.Key,
                                        accentGradient = listOf(CyberViolet, ElectricCyan),
                                        enabled = unlockCodeInput.isNotBlank(),
                                        onClick = {
                                            val dec = AccountVaultCrypto.decrypt(
                                                provider = msg.vaultProvider,
                                                ciphertextBase64 = msg.vaultCiphertext,
                                                saltBase64 = msg.vaultSalt,
                                                ivBase64 = msg.vaultIv,
                                                unlockCode = unlockCodeInput
                                            )
                                            dec.fold(
                                                onSuccess = {
                                                    decrypted = it
                                                    unlockError = false
                                                },
                                                onFailure = { unlockError = true }
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    VaultCredentialRow(
                                        label = strings.accountEmailOrPhone,
                                        value = unlocked.identifier,
                                        onCopy = { clipboard.setText(AnnotatedString(unlocked.identifier)) }
                                    )
                                    VaultCredentialRow(
                                        label = strings.accountPassword,
                                        value = unlocked.password,
                                        onCopy = { clipboard.setText(AnnotatedString(unlocked.password)) }
                                    )
                                    if (unlocked.notes.isNotBlank()) {
                                        Text(
                                            text = unlocked.notes,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        val parsedOrder = remember(msg.body) { parseStoreOrderMessage(msg.body) }
                        if (parsedOrder != null) {
                            StoreOrderChatCard(
                                order = parsedOrder,
                                allGames = allGames,
                                isMine = isMine,
                                onCopyTarget = { text ->
                                    clipboard.setText(AnnotatedString(text))
                                }
                            )
                        } else {
                            Text(
                                text = msg.body,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                                color = if (isMine) Color.White else palette.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreOrderChatCard(
    order: ParsedStoreOrderPayload,
    allGames: List<GameDossier>,
    @Suppress("UNUSED_PARAMETER") isMine: Boolean,
    onCopyTarget: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val isAr = strings.isArabic
    val matchedGame = remember(order.gameTitle, allGames) {
        matchGameForStoreItem(order.gameTitle, allGames)
    }
    val paymentEnum = remember(order.paymentMethod) {
        StorePaymentMethod.fromNameOrId(order.paymentMethod)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(1.dp, CyberViolet.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("store_order_chat_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card Header Badge + Game
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (matchedGame != null) {
                    GameIconImage(
                        game = matchedGame,
                        size = 42.dp,
                        shape = RoundedCornerShape(11.dp)
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = CyberViolet.copy(alpha = 0.18f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ShoppingBag,
                                contentDescription = null,
                                tint = CyberViolet,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) "طلب شحن متجر موثق" else "Verified Store Order",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberViolet
                    )
                    Text(
                        text = order.gameTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (order.totalPrice.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldPulse.copy(alpha = 0.18f),
                        border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = order.totalPrice,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = EmeraldPulse,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Itemized Packages
            if (order.packages.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.5.dp, palette.borderDim),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isAr) "الحزم المطلوبة" else "Selected Packages",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                        order.packages.forEach { pkg ->
                            Text(
                                text = "• $pkg",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }

            // Recharge Target Box (Player ID or Account) with Copy Action
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.surfaceCard,
                border = BorderStroke(0.5.dp, ElectricCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (order.rechargeMode == StoreRechargeMode.PLAYER_ID) {
                            Icons.Rounded.Badge
                        } else {
                            Icons.Rounded.AccountCircle
                        },
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (order.rechargeMode == StoreRechargeMode.PLAYER_ID) {
                                if (isAr) "معرّف اللاعب (Player ID)" else "Player ID"
                            } else {
                                if (isAr) "الشحن عبر الحساب" else "Charge via Account"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                        Text(
                            text = order.targetValue.ifBlank { "—" },
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldPulse
                        )
                    }
                    if (order.targetValue.isNotBlank()) {
                        IconButton(
                            onClick = { onCopyTarget(order.targetValue) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }

            // Payment Method Pill with Branded Badge
            if (order.paymentMethod.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(0.5.dp, palette.borderDim),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (paymentEnum != null) {
                            PaymentBrandBadge(method = paymentEnum)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) "طريقة الدفع المختارة" else "Payment Method",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                            Text(
                                text = order.paymentMethod,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }

            if (order.note.isNotBlank()) {
                Text(
                    text = "${if (isAr) "ملاحظة: " else "Note: "}${order.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
private fun VaultCredentialRow(
    label: String,
    value: String,
    onCopy: () -> Unit
) {
    val palette = ZavioTheme.colors
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = palette.surfaceCard,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = EmeraldPulse
                )
            }
            IconButton(onClick = onCopy) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
            }
        }
    }
}
