package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CommunityPost
import com.example.data.model.resolvedImagesBase64
import com.example.i18n.LocalAppStrings
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.theme.ZavioTheme
import com.example.util.ImageUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickEditPostSheet(
    post: CommunityPost,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        body: String,
        topic: String?,
        priceText: String?,
        imagesBase64: List<String>,
        onResult: (Boolean) -> Unit
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isAccountListing = post.postSection == "ACCOUNT_LISTING"
    val isAdminPost = post.postSection == "ADMIN_POST"

    val initialCurrency = remember(post.priceText) {
        if (post.priceText.contains("$") || post.priceText.contains("USD", ignoreCase = true)) "USD" else "EGP"
    }
    val initialNumericPrice = remember(post.priceText) {
        post.priceText.replace(Regex("[^0-9.,]"), "").trim()
    }

    var headline by remember(post.id) { mutableStateOf(post.title) }
    var bodyText by remember(post.id) { mutableStateOf(post.body) }
    var selectedTopic by remember(post.id) { mutableStateOf(post.topic) }
    var priceNumber by remember(post.id) { mutableStateOf(initialNumericPrice) }
    var selectedCurrency by remember(post.id) { mutableStateOf(initialCurrency) }
    val selectedImagesBase64 = remember(post.id) {
        mutableStateListOf<String>().apply { addAll(post.resolvedImagesBase64()) }
    }
    var isEncodingImages by remember { mutableStateOf(false) }
    var photoErrorMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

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

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.accentBlue,
        unfocusedBorderColor = palette.borderDim,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        focusedContainerColor = palette.surfaceElevated,
        unfocusedContainerColor = palette.surfaceElevated
    )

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
                text = strings.quickEditTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )

            if (!isAccountListing) {
                val topics = if (isAdminPost) {
                    listOf("ANNOUNCEMENT", "GUIDE", "REVIEW", "TIPS", "DISCUSSION")
                } else {
                    listOf("DISCUSSION", "HIGHLIGHT", "TIPS", "REVIEW", "SQUAD")
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(topics, key = { it }) { t ->
                        GlassPill(
                            text = localizedCommunityTopic(t, strings.isArabic),
                            accentColor = if (isAdminPost) palette.accentAmber else palette.accentBlue,
                            selected = selectedTopic == t,
                            onClick = { selectedTopic = t }
                        )
                    }
                }

                OutlinedTextField(
                    value = headline,
                    onValueChange = { headline = it },
                    placeholder = { Text(strings.postTitleHint, color = palette.textSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_edit_title_input")
                )
            } else {
                Text(
                    text = strings.accountPriceLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = priceNumber,
                        onValueChange = { priceNumber = it.take(24) },
                        placeholder = { Text(strings.accountPriceHint, color = palette.textSecondary) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_edit_price_input")
                    )
                    GlassPill(
                        text = strings.currencyEgpLabel,
                        accentColor = palette.accentEmerald,
                        selected = selectedCurrency == "EGP",
                        onClick = { selectedCurrency = "EGP" }
                    )
                    GlassPill(
                        text = strings.currencyUsdLabel,
                        accentColor = palette.accentBlue,
                        selected = selectedCurrency == "USD",
                        onClick = { selectedCurrency = "USD" }
                    )
                }
            }

            OutlinedTextField(
                value = bodyText,
                onValueChange = { bodyText = it },
                placeholder = {
                    Text(
                        if (isAccountListing) strings.accountDetailsHint else strings.postHint,
                        color = palette.textSecondary
                    )
                },
                minLines = 3,
                maxLines = 8,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_edit_body_input")
            )

            if (decodedPreviews.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(decodedPreviews, key = { idx, _ -> "edit_photo_$idx" }) { idx, bmp ->
                        Box(
                            modifier = Modifier
                                .size(width = 136.dp, height = 90.dp)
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
                                        contentDescription = strings.removePhotoBtn,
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
                    color = palette.accentRose
                )
            }

            if (selectedImagesBase64.size < 3) {
                GlassPill(
                    text = if (isEncodingImages) {
                        if (strings.isArabic) "جارٍ تجهيز الصور..." else "Processing photos..."
                    } else {
                        val label = if (strings.isArabic) "تحديث الصور" else "Update Photos"
                        "$label (${selectedImagesBase64.size}/3)"
                    },
                    icon = Icons.Rounded.AddPhotoAlternate,
                    accentColor = palette.accentBlue,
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

            val formattedPrice = remember(priceNumber, selectedCurrency, strings.isArabic) {
                val clean = priceNumber.trim()
                if (clean.isBlank()) {
                    post.priceText
                } else if (selectedCurrency == "USD") {
                    "$$clean"
                } else {
                    if (strings.isArabic) "$clean ج.م" else "$clean EGP"
                }
            }

            GlassPrimaryButton(
                text = strings.saveChangesBtn,
                icon = Icons.Rounded.Check,
                accentGradient = listOf(palette.accentBlue, palette.accentViolet),
                enabled = bodyText.isNotBlank() && !isEncodingImages && !isSaving,
                onClick = {
                    isSaving = true
                    val finalTitle = if (isAccountListing) {
                        "${post.gameTitle} • $formattedPrice".take(150)
                    } else {
                        headline.trim()
                    }
                    onSave(
                        finalTitle,
                        bodyText.trim(),
                        if (isAccountListing) null else selectedTopic,
                        if (isAccountListing) formattedPrice else null,
                        selectedImagesBase64.toList()
                    ) { success ->
                        isSaving = false
                        if (success) onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_edit_save_btn")
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
