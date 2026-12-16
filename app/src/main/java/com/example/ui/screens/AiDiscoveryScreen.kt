package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.example.R
import com.example.data.model.GameDossier
import com.example.data.repository.AiChatMessage
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.components.FrostedStickyHeader
import com.example.ui.components.GameIconImage
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.components.ZavioShimmerThinkingLines
import com.example.ui.components.ZavioStatusCompanionPill
import com.example.ui.components.ZavioTypingDotsWave
import com.example.ui.components.cascadeReveal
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
    var activePlanMessageId by remember { mutableStateOf<String?>(null) }
    var activePlanTitle by remember { mutableStateOf("") }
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
        FrostedStickyHeader {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
            itemsIndexed(reversed, key = { _, msg -> msg.id }) { idx, msg ->
                Box(
                    modifier = Modifier
                        .cascadeReveal(index = idx.coerceAtMost(4), durationMillis = 180)
                        .animateItem()
                ) {
                    ModernAiChatBubble(
                        message = msg,
                        isArabic = strings.isArabic,
                        isBuildingCard = buildingCardMessageId == msg.id,
                        knownCatalogGame = msg.suggestedGameTitle?.let { resolveKnownGame(it) },
                        buildCardLabel = strings.aiBuildCardBtn,
                        openCardLabel = strings.aiViewCardBtn,
                        onRetry = { prompt -> onRetryMessage(msg.id, prompt) },
                        onOpenPlanPopup = { title ->
                            activePlanMessageId = msg.id
                            activePlanTitle = title
                            if (msg.attachedDossier == null && buildingCardMessageId != msg.id) {
                                onBuildInlineDossier(msg.id, title)
                            }
                        }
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
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .cascadeReveal(index = 0, durationMillis = 200)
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

    val activePlanMessage = activePlanMessageId?.let { targetId ->
        messages.firstOrNull { it.id == targetId }
    }
    if (activePlanMessageId != null && activePlanMessage != null) {
        AiTailoredPlanDialog(
            message = activePlanMessage,
            fallbackTitle = activePlanTitle,
            isBuilding = buildingCardMessageId == activePlanMessage.id,
            isArabic = strings.isArabic,
            openCardLabel = strings.aiViewCardBtn,
            onDismiss = { activePlanMessageId = null },
            onOpenGameDetail = { gameId ->
                activePlanMessageId = null
                onOpenGameDetail(gameId)
            }
        )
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
    onOpenPlanPopup: (String) -> Unit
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
                    val suggestedTitle = message.suggestedGameTitle?.takeIf { it.isNotBlank() }
                    if (attached != null || suggestedTitle != null) {
                        val displayName = when {
                            attached != null -> attached.title.ifBlank { attached.titleAr }
                            knownCatalogGame != null -> knownCatalogGame.title.ifBlank { knownCatalogGame.titleAr }
                            else -> suggestedTitle.orEmpty()
                        }
                        val triggerTitle = suggestedTitle ?: attached?.title.orEmpty()
                        val isReady = attached != null && !message.deviceStrategyNote.isNullOrBlank()
                        val pillAccent = when {
                            isReady -> EmeraldPulse
                            knownCatalogGame != null || attached != null -> ElectricCyan
                            else -> CyberViolet
                        }
                        val ctaText = when {
                            isReady -> if (isArabic) "عرض خطة $displayName التفاعلية" else "View Interactive Plan: $displayName"
                            attached != null || knownCatalogGame != null ->
                                if (isArabic) "افتح خطة جهازك لـ $displayName" else "Open Phone Plan: $displayName"
                            else -> "$buildCardLabel: $displayName"
                        }

                        // Compact interactive trigger in chat — full plan opens in an animated illustrated popup!
                        Surface(
                            shape = RoundedCornerShape(15.dp),
                            color = pillAccent.copy(alpha = 0.13f),
                            border = BorderStroke(0.85.dp, pillAccent.copy(alpha = 0.44f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(15.dp))
                                .clickable { onOpenPlanPopup(triggerTitle) }
                                .testTag(if (attached != null) "ai_attached_dossier_card" else "ai_build_card_cta")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (attached != null) {
                                    GameIconImage(
                                        game = attached,
                                        size = 34.dp,
                                        shape = RoundedCornerShape(9.dp)
                                    )
                                } else if (isBuildingCard) {
                                    CircularProgressIndicator(
                                        color = pillAccent,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(pillAccent.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (knownCatalogGame != null) Icons.Rounded.Devices else Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = pillAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = ctaText,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isArabic) {
                                            "اضغط لفتح النافذة التفاعلية بالرسومات والخطوات"
                                        } else {
                                            "Tap to open animated visual plan popup"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = openCardLabel,
                                    tint = pillAccent,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiTailoredPlanDialog(
    message: AiChatMessage,
    fallbackTitle: String,
    isBuilding: Boolean,
    isArabic: Boolean,
    openCardLabel: String,
    onDismiss: () -> Unit,
    onOpenGameDetail: (String) -> Unit
) {
    val palette = ZavioTheme.colors
    val attached = message.attachedDossier
    val displayTitle = when {
        attached != null -> attached.title.ifBlank { attached.titleAr }
        fallbackTitle.isNotBlank() -> fallbackTitle
        else -> message.suggestedGameTitle.orEmpty()
    }
    val displayGenre = attached?.genre?.let { com.example.data.model.compactGenreLabel(it) }.orEmpty()

    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val dialogScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.90f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
        label = "ai_plan_dialog_scale"
    )
    val dialogAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "ai_plan_dialog_alpha"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "ai_plan_visual_motion")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "plan_orbit_angle"
    )
    val pulseFactor by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "plan_pulse"
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "plan_wave_phase"
    )

    val parsedSteps = remember(message.deviceStrategyNote, attached, isArabic) {
        val raw = message.deviceStrategyNote.orEmpty().trim()
        val lines = raw
            .split("\n")
            .map { it.trim().trimStart('•', '-', '*', '1', '2', '3', '4', '5', '6', '.', ')', ' ') }
            .filter { it.length >= 4 }
        when {
            lines.size >= 2 -> lines.take(6)
            raw.isNotBlank() -> listOf(raw)
            attached != null -> (if (isArabic) attached.strategiesAr else attached.strategies).take(4)
            else -> emptyList()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = palette.surfaceCard,
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        ElectricCyan.copy(alpha = 0.65f),
                        CyberViolet.copy(alpha = 0.45f),
                        EmeraldPulse.copy(alpha = 0.55f)
                    )
                )
            ),
            shadowElevation = 18.dp,
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = dialogScale
                    scaleY = dialogScale
                    alpha = dialogAlpha
                }
                .testTag("ai_plan_popup_dialog")
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // 1. Animated Tactical Radar & Waveform Graphic Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = if (palette.isDark) {
                                    listOf(Color(0xFF0E1B30), Color(0xFF131A2C), palette.surfaceCard)
                                } else {
                                    listOf(Color(0xFFE7F2FF), Color(0xFFF1F5FF), palette.surfaceCard)
                                }
                            )
                        )
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.50f
                        val baseRadius = size.minDimension * 0.30f

                        // Pulsing concentric tactical rings
                        for (i in 1..3) {
                            val r = baseRadius * (0.68f + i * 0.34f) * (if (i == 3) pulseFactor else 1f)
                            drawCircle(
                                color = ElectricCyan.copy(alpha = (0.24f - i * 0.055f).coerceAtLeast(0.05f)),
                                radius = r,
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                        }

                        // Orbiting tactical nodes
                        val rad1 = (orbitAngle * PI / 180.0).toFloat()
                        val orbitR1 = baseRadius * 1.36f
                        drawCircle(
                            color = ElectricCyan,
                            radius = 4.dp.toPx(),
                            center = Offset(cx + cos(rad1) * orbitR1, cy + sin(rad1) * orbitR1)
                        )
                        val rad2 = ((orbitAngle + 180f) * PI / 180.0).toFloat()
                        val orbitR2 = baseRadius * 1.04f
                        drawCircle(
                            color = EmeraldPulse,
                            radius = 3.5.dp.toPx(),
                            center = Offset(cx + cos(rad2) * orbitR2, cy + sin(rad2) * orbitR2)
                        )

                        // Smooth live performance wave across the bottom of the header
                        val wavePath = Path()
                        val steps = 36
                        val waveBaseY = size.height * 0.84f
                        for (i in 0..steps) {
                            val t = i.toFloat() / steps
                            val x = t * size.width
                            val y = waveBaseY + sin(t * 2.5f * PI.toFloat() + wavePhase) * 8.dp.toPx()
                            if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                        }
                        drawPath(
                            path = wavePath,
                            brush = Brush.horizontalGradient(
                                listOf(
                                    ElectricCyan.copy(alpha = 0.25f),
                                    CyberViolet.copy(alpha = 0.55f),
                                    EmeraldPulse.copy(alpha = 0.45f)
                                )
                            ),
                            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // Close Button Top-End
                    Surface(
                        shape = CircleShape,
                        color = palette.surfaceCard.copy(alpha = 0.85f),
                        border = BorderStroke(0.75.dp, palette.borderDim),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss)
                            .testTag("ai_plan_popup_close_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = if (isArabic) "إغلاق" else "Close",
                                tint = palette.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Rating pill Top-Start if available
                    if (attached != null) {
                        Surface(
                            shape = CircleShape,
                            color = EmeraldPulse.copy(alpha = 0.16f),
                            border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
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

                    // Centered Game Icon / Mascot inside the animated radar
                    Box(
                        modifier = Modifier.align(Alignment.Center),
                        contentAlignment = Alignment.Center
                    ) {
                        if (attached != null) {
                            GameIconImage(
                                game = attached,
                                size = 66.dp,
                                shape = RoundedCornerShape(18.dp)
                            )
                        } else {
                            ZavioMoodMascot(
                                mood = ZavioMood.STORYWEAVER,
                                size = 64.dp
                            )
                        }
                    }
                }

                // 2. Plan Title, Device Telemetry & Animated Visual Steps
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = displayTitle.ifBlank { if (isArabic) "خطة اللعب الذكية" else "Smart Game Plan" },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (attached != null && displayGenre.isNotBlank()) {
                            Text(
                                text = "${attached.developer} • $displayGenre",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Hardware & Mode Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ElectricCyan.copy(alpha = 0.13f),
                            border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Devices,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = message.hardwareBadge?.takeIf { it.isNotBlank() }
                                        ?: (if (isArabic) "مخصصة لجهازك" else "Tailored to Device"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ElectricCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = CyberViolet.copy(alpha = 0.13f),
                            border = BorderStroke(0.75.dp, CyberViolet.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = null,
                                    tint = CyberViolet,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isArabic) "تحسين الأداء واللعب" else "Pro Optimization",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = CyberViolet
                                )
                            }
                        }
                    }

                    // Strategy Body (Loading Animation OR Illustrated Strategy Steps)
                    if (isBuilding || (attached == null && parsedSteps.isEmpty()) || (attached != null && message.deviceStrategyNote.isNullOrBlank())) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.75.dp, palette.borderDim),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ZavioTypingDotsWave(dotColor = ElectricCyan)
                                Text(
                                    text = if (isArabic) {
                                        "جارٍ تصميم خطة تفاعلية مخصصة لمواصفات هاتفك..."
                                    } else {
                                        "Crafting a visual plan tailored to your device..."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = palette.textSecondary
                                )
                                ZavioShimmerThinkingLines(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    accent = ElectricCyan
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 260.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            parsedSteps.forEachIndexed { idx, stepText ->
                                val stepAccent = when (idx % 3) {
                                    0 -> ElectricCyan
                                    1 -> EmeraldPulse
                                    else -> CyberViolet
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = palette.surfaceElevated,
                                    border = BorderStroke(0.75.dp, stepAccent.copy(alpha = 0.28f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(stepAccent.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (parsedSteps.size == 1) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Lightbulb,
                                                    contentDescription = null,
                                                    tint = stepAccent,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = "${idx + 1}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = stepAccent
                                                )
                                            }
                                        }
                                        Text(
                                            text = stepText,
                                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                            color = palette.textPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.75.dp, palette.borderDim),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onDismiss)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isArabic) "إغلاق" else "Close",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.textPrimary
                                )
                            }
                        }

                        if (attached != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = EmeraldPulse,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenGameDetail(attached.id) }
                                    .testTag("ai_open_game_dossier_button")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = openCardLabel,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.Black,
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
