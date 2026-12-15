package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GameDossier
import com.example.data.repository.AiChatMessage
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.components.GameIconImage
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.components.ZavioShimmerThinkingLines
import com.example.ui.components.ZavioStatusCompanionPill
import com.example.ui.components.ZavioTypingDotsWave
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GamePulseTheme
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiDiscoveryScreen(
    messages: List<AiChatMessage>,
    isReplying: Boolean,
    buildingCardMessageId: String?,
    userName: String = "",
    resolveKnownGame: (String) -> GameDossier? = { null },
    onSendMessage: (String) -> Unit,
    onRetryMessage: (messageId: String, prompt: String) -> Unit = { _, prompt -> onSendMessage(prompt) },
    onBuildInlineDossier: (messageId: String, gameTitle: String) -> Unit,
    onOpenGameDetail: (String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val isImeOpen = WindowInsets.ime.getBottom(density) > 0

    val quickPrompts = remember(strings.isArabic) {
        if (strings.isArabic) {
            listOf(
                "أفضل استراتيجية لـ Clash of Clans؟",
                "كم أرباح ولاعبين PUBG Mobile؟",
                "مقارنة موثقة بين Elden Ring و Silksong",
                "أفضل ألعاب أندرويد 2026 بمواصفات متوسطة"
            )
        } else {
            listOf(
                "Best Clash of Clans Town Hall strategy?",
                "Verified PUBG Mobile players & revenue?",
                "Compare Genshin Impact vs Wuthering Waves",
                "Confirmed 2026 upcoming PC & Console releases"
            )
        }
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.scrollToItem(0)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        val (aiMood, aiMoodLabel) = when {
            isReplying -> ZavioMood.WILDCARD to (if (strings.isArabic) "يتحقق ويكتب..." else "Fact-Checking...")
            buildingCardMessageId != null -> ZavioMood.STORYWEAVER to (if (strings.isArabic) "يجهز الملف" else "Building Card")
            messages.lastOrNull()?.isError == true -> ZavioMood.ANCHOR to (if (strings.isArabic) "تعذر الاتصال" else "Offline / Retry")
            messages.lastOrNull()?.attachedDossier != null -> ZavioMood.SUNBEAM to (if (strings.isArabic) "تم التجهيز" else "Ready")
            else -> ZavioMood.STARGAZER to (if (strings.isArabic) "بحث موثق" else "Verified AI")
        }

        // Modern Pinned Conversational Header (unified ZAVIO / زافيو branding)
        Surface(
            color = palette.surfaceFrosted,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (onBack != null) {
                    Surface(
                        shape = CircleShape,
                        color = palette.surfaceElevated,
                        border = BorderStroke(0.75.dp, palette.borderDim),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.backLabel,
                                tint = palette.textPrimary
                            )
                        }
                    }
                }
                ZavioMoodMascot(mood = aiMood, size = 38.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(EmeraldPulse)
                        )
                        Text(
                            text = if (strings.isArabic) "مدعوم بالبحث المباشر لتجنب المعلومات الوهمية" else "Live Search Grounded • Zero Hallucinations",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                ZavioStatusCompanionPill(
                    mood = aiMood,
                    label = aiMoodLabel
                )
            }
        }

        HorizontalDivider(color = palette.borderDim.copy(alpha = 0.6f))

        // Conversational Stream
        val reversed = remember(messages) { messages.asReversed() }
        LazyColumn(
            state = listState,
            reverseLayout = true,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.Bottom)
        ) {
            items(reversed, key = { it.id }) { msg ->
                Box(modifier = Modifier.animateItem()) {
                    ModernAiChatBubble(
                        message = msg,
                        isArabic = strings.isArabic,
                        isBuildingCard = buildingCardMessageId == msg.id,
                        knownCatalogGame = msg.suggestedGameTitle?.let { resolveKnownGame(it) },
                        buildCardLabel = strings.aiBuildCardBtn,
                        openCardLabel = strings.aiViewCardBtn,
                        onRetry = { prompt -> onRetryMessage(msg.id, prompt) },
                        onBuildCard = { title -> onBuildInlineDossier(msg.id, title) },
                        onOpenGame = onOpenGameDetail
                    )
                }
            }

            item(key = "ai_welcome_header") {
                val personalizedWelcome = remember(strings.aiChatWelcome, userName, strings.isArabic) {
                    val clean = userName.trim()
                    if (clean.isBlank()) {
                        strings.aiChatWelcome
                    } else if (strings.isArabic) {
                        "أهلاً يا $clean! اسألني عن أي لعبة وسأرد عليك بإجابات سريعة ومختصرة."
                    } else {
                        "Hey $clean! Ask me about any game worldwide for quick, concise answers."
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = palette.surfaceCard,
                        border = BorderStroke(0.75.dp, palette.borderDim),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ZavioMoodMascot(mood = ZavioMood.STARGAZER, size = 40.dp)
                                Column {
                                    Text(
                                        text = strings.aiDiscoveryTitle,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = strings.verifiedFactBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldPulse
                                    )
                                }
                            }
                            Text(
                                text = personalizedWelcome,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                                color = palette.textSecondary
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = messages.isEmpty(),
                        enter = fadeIn() + slideInVertically { it / 4 }
                    ) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(quickPrompts) { prompt ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ElectricCyan.copy(alpha = 0.12f),
                                    border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { if (!isReplying) onSendMessage(prompt) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = prompt,
                                            style = MaterialTheme.typography.labelLarge,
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

        // Modern Floating Pill Composer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, palette.background.copy(alpha = 0.94f), palette.background)
                    )
                )
                .navigationBarsPadding()
                .imePadding()
                .padding(
                    start = 14.dp,
                    end = 14.dp,
                    top = 6.dp,
                    bottom = if (isImeOpen) 10.dp else 84.dp
                )
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = palette.surfaceCard,
                border = BorderStroke(
                    1.dp,
                    if (inputText.isNotBlank()) ElectricCyan.copy(alpha = 0.50f) else palette.borderDim
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (inputText.isEmpty()) {
                            Text(
                                text = strings.aiChatHint,
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textPrimary),
                            cursorBrush = SolidColor(ElectricCyan),
                            maxLines = 4,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (inputText.isNotBlank() && !isReplying) {
                                        val textToSend = inputText
                                        inputText = ""
                                        onSendMessage(textToSend)
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_chat_input")
                        )
                    }

                    val canSend = inputText.isNotBlank() && !isReplying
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
                                val textToSend = inputText
                                inputText = ""
                                onSendMessage(textToSend)
                            }
                            .testTag("ai_chat_send_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isReplying) {
                            CircularProgressIndicator(
                                color = ElectricCyan,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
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
}

@Composable
private fun ModernAiChatBubble(
    message: AiChatMessage,
    isArabic: Boolean,
    isBuildingCard: Boolean,
    knownCatalogGame: GameDossier?,
    buildCardLabel: String,
    openCardLabel: String,
    onRetry: (String) -> Unit,
    onBuildCard: (String) -> Unit,
    onOpenGame: (String) -> Unit
) {
    val palette = ZavioTheme.colors
    if (message.isUser) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = 20.dp,
                            bottomEnd = 5.dp
                        )
                    )
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1672E8), Color(0xFF0EA5E9))
                        )
                    )
                    .padding(horizontal = 15.dp, vertical = 11.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                    color = Color.White
                )
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top
        ) {
            ZavioMoodMascot(
                mood = when {
                    message.isError -> ZavioMood.ANCHOR
                    message.text.isBlank() -> ZavioMood.WILDCARD
                    else -> ZavioMood.STARGAZER
                },
                size = 30.dp,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = 5.dp,
                    bottomEnd = 20.dp
                ),
                color = if (message.isError) NeonRose.copy(alpha = 0.08f) else palette.surfaceCard,
                border = BorderStroke(
                    0.75.dp,
                    if (message.isError) NeonRose.copy(alpha = 0.45f) else palette.borderDim
                ),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (message.text.isBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ZavioTypingDotsWave(dotColor = ElectricCyan)
                            Text(
                                text = if (isArabic) "يتحقق ويكتب رداً مختصراً..." else "Preparing concise reply...",
                                style = MaterialTheme.typography.labelLarge,
                                color = ElectricCyan
                            )
                        }
                        ZavioShimmerThinkingLines(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp),
                            accent = ElectricCyan
                        )
                    } else {
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
                            color = if (message.isError) NeonRose else palette.textPrimary
                        )

                        if (message.isError && !message.retryPrompt.isNullOrBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = ElectricCyan.copy(alpha = 0.14f),
                                border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onRetry(message.retryPrompt) }
                                    .testTag("ai_retry_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isArabic) "إعادة المحاولة" else "Retry",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                }
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_zavio_vault_shield),
                                    contentDescription = null,
                                    tint = EmeraldPulse,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (isArabic) "زافيو • بحث موثق" else "ZAVIO • Grounded Search",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPulse.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    val attached = message.attachedDossier
                    if (attached != null) {
                        val cardTitle = if (isArabic) attached.titleAr else attached.title
                        val cardGenre = if (isArabic) attached.genreAr else attached.genre
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.75.dp, palette.borderDim),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenGame(attached.id) }
                                .testTag("ai_attached_dossier_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Top Header Row: Crisp Icon + Full Bilingual Title + Rating Pill
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    GameIconImage(
                                        game = attached,
                                        size = 54.dp,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = cardTitle,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${attached.developer} • $cardGenre",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = EmeraldPulse.copy(alpha = 0.14f),
                                        border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.35f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_zavio_star),
                                                contentDescription = null,
                                                tint = SunsetAmber,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = String.format(Locale.US, "%.1f", attached.rating),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = EmeraldPulse
                                            )
                                        }
                                    }
                                }

                                // Phone-Tailored Strategy Box
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ElectricCyan.copy(alpha = 0.08f),
                                    border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.24f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Devices,
                                                contentDescription = null,
                                                tint = ElectricCyan,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (isArabic) "خطة مخصصة لجهازك" else "Tailored for Your Phone",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = ElectricCyan,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (!message.hardwareBadge.isNullOrBlank()) {
                                                Text(
                                                    text = message.hardwareBadge,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.textSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        val strategyText = message.deviceStrategyNote
                                        if (strategyText.isNullOrBlank()) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.padding(vertical = 2.dp)
                                            ) {
                                                CircularProgressIndicator(
                                                    color = ElectricCyan,
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = if (isArabic) {
                                                        "جارٍ إعداد خطة مناسبة لمواصفات هاتفك..."
                                                    } else {
                                                        "Tailoring settings & strategy for your phone..."
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.textSecondary
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = strategyText,
                                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                                color = palette.textPrimary
                                            )
                                        }
                                    }
                                }

                                // Full-Width Clean Action Button
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmeraldPulse.copy(alpha = 0.16f),
                                    border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onOpenGame(attached.id) }
                                        .testTag("ai_open_game_dossier_button")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = openCardLabel,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = EmeraldPulse
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = EmeraldPulse,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else if (!message.suggestedGameTitle.isNullOrBlank()) {
                        val gameTitle = message.suggestedGameTitle
                        val knownName = if (knownCatalogGame != null) {
                            if (isArabic) knownCatalogGame.titleAr else knownCatalogGame.title
                        } else gameTitle
                        val pillAccent = if (knownCatalogGame != null) ElectricCyan else CyberViolet
                        val ctaText = if (knownCatalogGame != null) {
                            if (isArabic) "خطة لجهازك وملف $knownName" else "Phone Plan & Profile: $knownName"
                        } else {
                            "$buildCardLabel: $gameTitle"
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = pillAccent.copy(alpha = 0.12f),
                            border = BorderStroke(0.75.dp, pillAccent.copy(alpha = 0.42f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !isBuildingCard) { onBuildCard(gameTitle) }
                                .testTag("ai_build_card_cta")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isBuildingCard) {
                                    CircularProgressIndicator(
                                        color = pillAccent,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (knownCatalogGame != null) Icons.Rounded.Devices else Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = pillAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = ctaText,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = pillAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun AiDiscoveryPreview() {
    GamePulseTheme(isArabic = true, isDarkTheme = true) {
        CompositionLocalProvider(
            LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
            LocalAppLanguage provides AppLanguage.ARABIC
        ) {
            AiDiscoveryScreen(
                messages = emptyList(),
                isReplying = false,
                buildingCardMessageId = null,
                userName = "لاعب",
                onSendMessage = {},
                onBuildInlineDossier = { _, _ -> },
                onOpenGameDetail = {}
            )
        }
    }
}
