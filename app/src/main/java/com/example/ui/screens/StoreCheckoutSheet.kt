package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ShoppingBag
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StoreItem
import com.example.i18n.LocalAppStrings
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.ZavioTheme
import java.util.Locale

enum class StoreRechargeMode(val code: String) {
    PLAYER_ID("PLAYER_ID"),
    ACCOUNT("ACCOUNT")
}

enum class StorePaymentMethod(
    val id: String,
    val displayName: String,
    val brandAccent: Color
) {
    VODAFONE_CASH("vodafone_cash", "Vodafone Cash", Color(0xFFE60000)),
    FAWRY("fawry", "Pay At Fawry", Color(0xFFFFD100)),
    ORANGE_CASH("orange_cash", "Orange Cash", Color(0xFFFF6B00)),
    WE_PAY("wepay", "WePay", Color(0xFF6B21A8)),
    ETISALAT_MONEY("etisalat_money", "etisalat money", Color(0xFFD90429)),
    AMAN("aman", "Pay with Aman", Color(0xFF00A5B5)),
    MASARY("masary", "Pay with Masary", Color(0xFF1D4ED8));

    companion object {
        fun fromNameOrId(raw: String): StorePaymentMethod? {
            val clean = raw.trim().lowercase()
            return entries.firstOrNull { it.id == clean || it.displayName.lowercase() == clean }
        }
    }
}

data class ParsedStoreOrderPayload(
    val gameTitle: String,
    val packages: List<String>,
    val totalPrice: String,
    val rechargeMode: StoreRechargeMode,
    val targetValue: String,
    val paymentMethod: String,
    val note: String
)

private const val STORE_ORDER_MARKER = "[ZAVIO_STORE_ORDER]"

fun encodeStoreOrderMessage(
    gameTitle: String,
    items: List<StoreItem>,
    totalPrice: String,
    rechargeMode: StoreRechargeMode,
    targetValue: String,
    paymentMethod: StorePaymentMethod,
    extraNote: String
): String {
    fun sanitize(v: String, maxLen: Int): String =
        v.replace("\r", " ")
            .replace("\n", " ")
            .replace("|", "/")
            .trim()
            .take(maxLen)

    val pkgs = items.joinToString(" | ") { item ->
        val t = sanitize(item.title, 70)
        val p = sanitize(item.priceText, 30)
        if (p.isNotBlank()) "$t ($p)" else t
    }.take(800)

    return buildString {
        appendLine(STORE_ORDER_MARKER)
        appendLine("game=${sanitize(gameTitle, 110)}")
        appendLine("packages=$pkgs")
        appendLine("total=${sanitize(totalPrice, 50)}")
        appendLine("mode=${rechargeMode.code}")
        appendLine("target=${sanitize(targetValue, 180)}")
        appendLine("payment=${paymentMethod.displayName}")
        val cleanNote = sanitize(extraNote, 240)
        if (cleanNote.isNotBlank()) {
            append("note=$cleanNote")
        }
    }.trim().take(1950)
}

fun parseStoreOrderMessage(body: String): ParsedStoreOrderPayload? {
    if (!body.startsWith(STORE_ORDER_MARKER)) return null
    val map = LinkedHashMap<String, String>()
    body.lineSequence().drop(1).forEach { line ->
        val idx = line.indexOf('=')
        if (idx > 0) {
            val k = line.substring(0, idx).trim().lowercase()
            val v = line.substring(idx + 1).trim()
            map[k] = v
        }
    }
    val game = map["game"].orEmpty()
    if (game.isBlank()) return null
    val packages = map["packages"]
        ?.split(" | ")
        ?.map { it.trim() }
        ?.filter { it.isNotBlank() }
        .orEmpty()
    val mode = if (map["mode"] == StoreRechargeMode.ACCOUNT.code) {
        StoreRechargeMode.ACCOUNT
    } else {
        StoreRechargeMode.PLAYER_ID
    }
    return ParsedStoreOrderPayload(
        gameTitle = game,
        packages = packages,
        totalPrice = map["total"].orEmpty(),
        rechargeMode = mode,
        targetValue = map["target"].orEmpty(),
        paymentMethod = map["payment"].orEmpty(),
        note = map["note"].orEmpty()
    )
}

fun formatSelectedStoreTotal(items: List<StoreItem>, isArabic: Boolean): String {
    if (items.isEmpty()) return if (isArabic) "0.00" else "0.00"
    if (items.size == 1) return items.first().priceText.ifBlank { "—" }

    val numericRegex = Regex("""([0-9]+(?:,[0-9]{3})*(?:\.[0-9]+)?)""")
    var sum = 0.0
    var parsedAll = true
    val currencies = linkedSetOf<String>()

    items.forEach { item ->
        val raw = item.priceText.trim()
        val match = numericRegex.find(raw)
        val num = match?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
        if (num == null) {
            parsedAll = false
        } else {
            sum += num
            val leftover = raw.removeRange(match.range).trim()
            if (leftover.isNotBlank()) currencies.add(leftover)
        }
    }

    if (!parsedAll || currencies.size > 1) {
        return items.joinToString(" + ") { it.priceText }
    }

    val formattedNum = if (sum % 1.0 == 0.0) {
        String.format(Locale.US, "%.0f", sum)
    } else {
        String.format(Locale.US, "%.2f", sum)
    }
    val currency = currencies.firstOrNull().orEmpty()
    return when {
        currency.isBlank() -> formattedNum
        currency == "$" -> "$$formattedNum"
        else -> "$formattedNum $currency"
    }
}

@Composable
fun PaymentBrandBadge(
    method: StorePaymentMethod,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(8.dp)
    when (method) {
        StorePaymentMethod.VODAFONE_CASH -> {
            Surface(
                shape = shape,
                color = Color.White,
                border = BorderStroke(0.5.dp, Color(0xFFE5E7EB)),
                modifier = modifier.size(width = 58.dp, height = 34.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE60000)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "V",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Cash",
                        color = Color(0xFFE60000),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }

        StorePaymentMethod.FAWRY -> {
            Surface(
                shape = shape,
                color = Color(0xFFFFD100),
                modifier = modifier.size(width = 58.dp, height = 34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "fawry",
                        color = Color(0xFF00529B),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
            }
        }

        StorePaymentMethod.ORANGE_CASH -> {
            Surface(
                shape = shape,
                color = Color.White,
                border = BorderStroke(0.5.dp, Color(0xFFE5E7EB)),
                modifier = modifier.size(width = 58.dp, height = 34.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(
                            modifier = Modifier
                                .size(width = 10.dp, height = 4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFF111827))
                        )
                        Box(
                            modifier = Modifier
                                .size(width = 10.dp, height = 4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFFFF6B00))
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Orange",
                        color = Color(0xFF111827),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }

        StorePaymentMethod.WE_PAY -> {
            Surface(
                shape = shape,
                color = Color(0xFF5C1682),
                modifier = modifier.size(width = 58.dp, height = 34.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "we",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 10.sp
                    )
                    Text(
                        text = "Pay",
                        color = Color(0xFFF3E8FF),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 9.sp
                    )
                }
            }
        }

        StorePaymentMethod.ETISALAT_MONEY -> {
            Surface(
                shape = shape,
                color = Color.White,
                border = BorderStroke(0.5.dp, Color(0xFFE5E7EB)),
                modifier = modifier.size(width = 58.dp, height = 34.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "e&",
                        color = Color(0xFFD90429),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 12.sp
                    )
                    Text(
                        text = "money",
                        color = Color(0xFF374151),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 8.sp
                    )
                }
            }
        }

        StorePaymentMethod.AMAN -> {
            Surface(
                shape = shape,
                color = Color(0xFF00A5B5),
                modifier = modifier.size(width = 58.dp, height = 34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "أمان",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }

        StorePaymentMethod.MASARY -> {
            Surface(
                shape = shape,
                color = Color.White,
                border = BorderStroke(0.5.dp, Color(0xFFE5E7EB)),
                modifier = modifier.size(width = 58.dp, height = 34.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEAB308)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "M",
                            color = Color(0xFF1E3A8A),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Text(
                        text = "Masary",
                        color = Color(0xFF1E3A8A),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreGuidedCheckoutSheet(
    gameTitle: String,
    selectedItems: List<StoreItem>,
    savedRechargeData: String,
    onDismiss: () -> Unit,
    onConfirmOrder: (
        rechargeMode: StoreRechargeMode,
        targetValue: String,
        paymentMethod: StorePaymentMethod,
        extraNote: String
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val isAr = strings.isArabic

    val trimmedSaved = remember(savedRechargeData) { savedRechargeData.trim() }
    val totalPrice = remember(selectedItems, isAr) { formatSelectedStoreTotal(selectedItems, isAr) }

    var step by remember { mutableIntStateOf(0) } // 0 = Target Info (Player ID / Account), 1 = Payment Method
    var rechargeMode by remember { mutableStateOf(StoreRechargeMode.PLAYER_ID) }
    var playerIdInput by remember { mutableStateOf(trimmedSaved) }
    var accountInfoInput by remember { mutableStateOf("") }
    var extraNoteInput by remember { mutableStateOf("") }
    var selectedPayment by remember { mutableStateOf<StorePaymentMethod?>(StorePaymentMethod.VODAFONE_CASH) }
    var validationError by remember { mutableStateOf<String?>(null) }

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
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header row with Step indicator + Back navigation on Step 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step == 1) {
                    Surface(
                        shape = CircleShape,
                        color = palette.surfaceElevated,
                        border = BorderStroke(0.75.dp, palette.borderDim),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("checkout_step2_back_btn")
                    ) {
                        IconButton(onClick = { step = 0; validationError = null }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.backLabel,
                                tint = palette.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = gameTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (step == 0) {
                            if (isAr) "الخطوة 1 من 2 • تحديد حساب الشحن" else "Step 1 of 2 • Recharge Account"
                        } else {
                            if (isAr) "الخطوة 2 من 2 • اختيار طريقة الدفع" else "Step 2 of 2 • Choose Payment Method"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan
                    )
                }

                // Compact Selected Price Chip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldPulse.copy(alpha = 0.16f),
                    border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = totalPrice,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = EmeraldPulse,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Summary strip of chosen packages
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surfaceElevated,
                border = BorderStroke(0.75.dp, palette.borderDim),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingBag,
                        contentDescription = null,
                        tint = CyberViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = selectedItems.joinToString(" • ") { it.title },
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally { if (forward) it / 3 else -it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { if (forward) -it / 3 else it / 3 } + fadeOut())
                },
                label = "guided_checkout_step"
            ) { activeStep ->
                if (activeStep == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = if (isAr) "كيف تفضّل إتمام الشحن؟" else "How would you like to recharge?",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )

                        // Option A: Player ID / UID
                        val isIdSelected = rechargeMode == StoreRechargeMode.PLAYER_ID
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isIdSelected) CyberViolet.copy(alpha = 0.12f) else palette.surfaceElevated,
                            border = BorderStroke(
                                width = if (isIdSelected) 1.3.dp else 0.75.dp,
                                color = if (isIdSelected) CyberViolet else palette.borderDim
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    rechargeMode = StoreRechargeMode.PLAYER_ID
                                    validationError = null
                                }
                                .testTag("recharge_mode_player_id")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(CyberViolet.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Badge,
                                            contentDescription = null,
                                            tint = CyberViolet,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isAr) "الشحن عبر معرّف اللاعب (Player ID)" else "Charge via Player ID",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = if (isAr) "اكتب الـ ID الخاص بحسابك داخل اللعبة" else "Enter your in-game UID / Player ID",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                    CheckoutRadioCircle(selected = isIdSelected, accent = CyberViolet)
                                }

                                if (isIdSelected) {
                                    if (trimmedSaved.isNotEmpty() && playerIdInput != trimmedSaved) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = ElectricCyan.copy(alpha = 0.12f),
                                            border = BorderStroke(0.75.dp, ElectricCyan.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    playerIdInput = trimmedSaved
                                                    validationError = null
                                                }
                                                .testTag("use_saved_recharge_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.History,
                                                    contentDescription = null,
                                                    tint = ElectricCyan,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "${strings.useSavedRechargePrompt}: $trimmedSaved",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = palette.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = ElectricCyan,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = playerIdInput,
                                        onValueChange = {
                                            playerIdInput = it
                                            validationError = null
                                        },
                                        label = {
                                            Text(if (isAr) "معرّف اللاعب (Player ID)" else "Player ID / UID")
                                        },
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
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("checkout_player_id_input")
                                    )
                                }
                            }
                        }

                        // Option B: Charge via Account (Coordinated inside encrypted Vault/Chat)
                        val isAccSelected = rechargeMode == StoreRechargeMode.ACCOUNT
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isAccSelected) ElectricCyan.copy(alpha = 0.12f) else palette.surfaceElevated,
                            border = BorderStroke(
                                width = if (isAccSelected) 1.3.dp else 0.75.dp,
                                color = if (isAccSelected) ElectricCyan else palette.borderDim
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    rechargeMode = StoreRechargeMode.ACCOUNT
                                    validationError = null
                                }
                                .testTag("recharge_mode_account")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(ElectricCyan.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AccountCircle,
                                            contentDescription = null,
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isAr) "الشحن عبر الحساب" else "Charge via Account",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = if (isAr) {
                                                "سنتسلم تفاصيل الدخول بأمان في المحادثة مع مالك المتجر"
                                            } else {
                                                "Coordinate login securely inside Store Owner chat"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                    CheckoutRadioCircle(selected = isAccSelected, accent = ElectricCyan)
                                }

                                if (isAccSelected) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = palette.surfaceCard,
                                        border = BorderStroke(0.5.dp, ElectricCyan.copy(alpha = 0.35f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = EmeraldPulse,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (isAr) {
                                                    "لا تكتب كلمة السر هنا؛ يمكنك إرسال الحساب بالخزنة المشفرة داخل الشات."
                                                } else {
                                                    "Do not enter passwords here; share credentials via Encrypted Vault in chat."
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = accountInfoInput,
                                        onValueChange = { accountInfoInput = it },
                                        label = {
                                            Text(
                                                if (isAr) "نوع الربط أو اسم الحساب (اختياري)" else "Link Type / Account Label (Optional)"
                                            )
                                        },
                                        placeholder = { Text("Google / Facebook / Riot ID") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = ElectricCyan,
                                            unfocusedBorderColor = palette.borderDim,
                                            focusedTextColor = palette.textPrimary,
                                            unfocusedTextColor = palette.textPrimary,
                                            focusedContainerColor = palette.surfaceCard,
                                            unfocusedContainerColor = palette.surfaceCard
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("checkout_account_label_input")
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = extraNoteInput,
                            onValueChange = { extraNoteInput = it },
                            label = {
                                Text(if (isAr) "ملاحظة إضافية للمتجر (اختياري)" else "Extra Note (Optional)")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberViolet,
                                unfocusedBorderColor = palette.borderDim,
                                focusedTextColor = palette.textPrimary,
                                unfocusedTextColor = palette.textPrimary,
                                focusedContainerColor = palette.surfaceElevated,
                                unfocusedContainerColor = palette.surfaceElevated
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (!validationError.isNullOrBlank()) {
                            Text(
                                text = validationError.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonRose
                            )
                        }

                        GlassPrimaryButton(
                            text = if (isAr) "التالي • اختيار طريقة الدفع" else "Next • Payment Method",
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            accentGradient = listOf(CyberViolet, Color(0xFF3B82F6)),
                            onClick = {
                                if (rechargeMode == StoreRechargeMode.PLAYER_ID && playerIdInput.trim().isEmpty()) {
                                    validationError = if (isAr) {
                                        "يرجى كتابة معرّف اللاعب (Player ID) أو اختيار الشحن عبر الحساب"
                                    } else {
                                        "Please enter your Player ID or select Charge via Account"
                                    }
                                } else {
                                    validationError = null
                                    step = 1
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_step1_next_btn")
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isAr) "تجربة دفع جديدة • اختر طريقة الدفع" else "Choose Payment Method",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )

                        StorePaymentMethod.entries.forEach { method ->
                            val isSelected = selectedPayment == method
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) method.brandAccent.copy(alpha = 0.12f) else palette.surfaceElevated,
                                border = BorderStroke(
                                    width = if (isSelected) 1.35.dp else 0.75.dp,
                                    color = if (isSelected) CyberViolet else palette.borderDim
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedPayment = method }
                                    .testTag("payment_method_${method.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    PaymentBrandBadge(method = method)
                                    Text(
                                        text = method.displayName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = palette.textPrimary,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    CheckoutRadioCircle(selected = isSelected, accent = CyberViolet)
                                }
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(top = 4.dp),
                            thickness = 0.6.dp,
                            color = palette.borderDim
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) "الإجمالي" else "Total",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textSecondary
                                )
                                Text(
                                    text = totalPrice,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = EmeraldPulse,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            GlassPrimaryButton(
                                text = if (isAr) "التالي • بدء الشحن" else "Next • Continue",
                                icon = Icons.AutoMirrored.Rounded.Chat,
                                accentGradient = listOf(Color(0xFF2563EB), CyberViolet),
                                enabled = selectedPayment != null,
                                onClick = {
                                    val chosen = selectedPayment ?: return@GlassPrimaryButton
                                    val resolvedTarget = if (rechargeMode == StoreRechargeMode.PLAYER_ID) {
                                        playerIdInput.trim()
                                    } else {
                                        accountInfoInput.trim().ifBlank {
                                            if (isAr) "الشحن عبر الحساب (سيتم التنسيق داخل الشات)" else "Charge via Account (coordinating in chat)"
                                        }
                                    }
                                    onConfirmOrder(
                                        rechargeMode,
                                        resolvedTarget,
                                        chosen,
                                        extraNoteInput.trim()
                                    )
                                },
                                modifier = Modifier
                                    .weight(1.4f)
                                    .testTag("checkout_confirm_chat_btn")
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CheckoutRadioCircle(
    selected: Boolean,
    accent: Color
) {
    val palette = ZavioTheme.colors
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (selected) accent else Color.Transparent)
            .border(
                width = 1.6.dp,
                color = if (selected) accent else palette.textSecondary.copy(alpha = 0.55f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
