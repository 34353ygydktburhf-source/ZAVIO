package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.GameDossier
import com.example.data.repository.ResolvedGameIcon
import com.example.i18n.LocalAppStrings
import com.example.ui.components.GameIconUrlAvatar
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.ZavioResolvedImage
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonRose
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.ZavioTheme
import com.example.ui.viewmodel.DevGameDraftUiState
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperGameEditorSheet(
    draftState: DevGameDraftUiState,
    onResolveGameIcon: (rawGameName: String, onResult: (ResolvedGameIcon) -> Unit) -> Unit,
    onGenerateWithAi: (rawGameName: String) -> Unit,
    onRegenerateArtwork: (gameTitle: String, genre: String) -> Unit,
    onSaveGame: (dossier: GameDossier, onDone: () -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = ZavioTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var gameNameQuery by remember { mutableStateOf("") }
    var matchedPreview by remember { mutableStateOf<ResolvedGameIcon?>(null) }
    var isSavingGame by remember { mutableStateOf(false) }

    LaunchedEffect(gameNameQuery) {
        val clean = gameNameQuery.trim()
        if (clean.length < 3) {
            matchedPreview = null
            return@LaunchedEffect
        }
        delay(450L)
        onResolveGameIcon(clean) { resolved ->
            matchedPreview = resolved
        }
    }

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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CyberViolet.copy(alpha = 0.16f),
                    border = BorderStroke(0.75.dp, CyberViolet.copy(alpha = 0.45f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = CyberViolet,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.addNewGameTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                    Text(
                        text = strings.addNewGameSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }

            OutlinedTextField(
                value = gameNameQuery,
                onValueChange = { gameNameQuery = it },
                label = { Text(strings.gameTitleFieldLabel) },
                placeholder = { Text(strings.gameTitleFieldHint, color = palette.textSecondary) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dev_new_game_name_input")
            )

            val preview = matchedPreview
            if (preview != null && preview.iconUrl.isNotBlank() && draftState is DevGameDraftUiState.Idle) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldPulse.copy(alpha = 0.1f),
                    border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GameIconUrlAvatar(
                            gameTitle = preview.canonicalTitle,
                            iconUrl = preview.iconUrl,
                            size = 44.dp,
                            shape = RoundedCornerShape(12.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preview.canonicalTitle,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary
                            )
                            Text(
                                text = strings.autoIconMatchedLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPulse
                            )
                        }
                    }
                }
            }

            GlassPrimaryButton(
                text = strings.generateWithAiAndArtBtn,
                icon = Icons.Rounded.AutoAwesome,
                accentGradient = listOf(CyberViolet, ElectricCyan),
                enabled = gameNameQuery.trim().length >= 2 && draftState !is DevGameDraftUiState.Generating,
                onClick = { onGenerateWithAi(gameNameQuery) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dev_generate_game_ai_btn")
            )

            when (draftState) {
                is DevGameDraftUiState.Idle -> Unit

                is DevGameDraftUiState.Generating -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CyberViolet.copy(alpha = 0.12f),
                        border = BorderStroke(0.75.dp, CyberViolet.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(
                                color = ElectricCyan,
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = strings.generatingGameAndArtProgress,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary
                            )
                        }
                    }
                }

                is DevGameDraftUiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = NeonRose.copy(alpha = 0.12f),
                        border = BorderStroke(0.75.dp, NeonRose.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = NeonRose)
                                Text(
                                    text = draftState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeonRose
                                )
                            }
                        }
                    }
                }

                is DevGameDraftUiState.Ready -> {
                    val baseDossier = draftState.dossier
                    var titleEn by remember(baseDossier.id, baseDossier.title) { mutableStateOf(baseDossier.title) }
                    var titleAr by remember(baseDossier.id, baseDossier.titleAr) { mutableStateOf(baseDossier.titleAr) }
                    var genreText by remember(baseDossier.id, baseDossier.genre) { mutableStateOf(baseDossier.genre) }
                    var devStudio by remember(baseDossier.id, baseDossier.developer) { mutableStateOf(baseDossier.developer) }
                    var summaryText by remember(baseDossier.id, baseDossier.summaryAr, baseDossier.summary) {
                        mutableStateOf(if (strings.isArabic) baseDossier.summaryAr else baseDossier.summary)
                    }

                    // Artwork Showcase Card (Real AI Generated or Store Artwork)
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = palette.surfaceCard,
                        border = BorderStroke(0.75.dp, palette.borderDim),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .border(1.5.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                                        .background(palette.surfaceElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (draftState.isRegeneratingArt) {
                                        CircularProgressIndicator(
                                            color = CyberViolet,
                                            modifier = Modifier.size(28.dp),
                                            strokeWidth = 2.5.dp
                                        )
                                    } else {
                                        ZavioResolvedImage(
                                            url = baseDossier.iconUrl,
                                            contentDescription = titleEn,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.linearGradient(
                                                            listOf(CyberViolet.copy(0.25f), ElectricCyan.copy(0.2f))
                                                        )
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.SportsEsports,
                                                    contentDescription = null,
                                                    tint = ElectricCyan,
                                                    modifier = Modifier.size(34.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (strings.isArabic && titleAr.isNotBlank()) titleAr else titleEn,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$genreText • $devStudio",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (draftState.artGeneratedByAi && baseDossier.iconUrl.isNotBlank()) {
                                        Surface(
                                            shape = CircleShape,
                                            color = EmeraldPulse.copy(alpha = 0.16f),
                                            border = BorderStroke(0.75.dp, EmeraldPulse.copy(alpha = 0.4f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = EmeraldPulse,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = strings.aiArtworkGeneratedBadge,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = EmeraldPulse,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (!draftState.artworkError.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SunsetAmber.copy(alpha = 0.12f),
                                    border = BorderStroke(0.75.dp, SunsetAmber.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = draftState.artworkError,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SunsetAmber
                                        )
                                        OutlinedButton(
                                            onClick = { onRegenerateArtwork(titleEn, genreText) },
                                            enabled = !draftState.isRegeneratingArt,
                                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = null,
                                                tint = ElectricCyan,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.size(6.dp))
                                            Text(strings.aiArtworkErrorRetry, color = ElectricCyan)
                                        }
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onRegenerateArtwork(titleEn, genreText) },
                                    enabled = !draftState.isRegeneratingArt,
                                    border = BorderStroke(0.75.dp, CyberViolet.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = CyberViolet,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.size(6.dp))
                                    Text(strings.aiArtworkErrorRetry, color = CyberViolet)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = titleEn,
                        onValueChange = { titleEn = it },
                        label = { Text(if (strings.isArabic) "اسم اللعبة (بالإنجليزية)" else "Game Title (English)") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = titleAr,
                        onValueChange = { titleAr = it },
                        label = { Text(if (strings.isArabic) "اسم اللعبة (بالعربية)" else "Game Title (Arabic)") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = genreText,
                        onValueChange = { genreText = it },
                        label = { Text(if (strings.isArabic) "التصنيف (Genre)" else "Genre") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = devStudio,
                        onValueChange = { devStudio = it },
                        label = { Text(if (strings.isArabic) "الاستوديو المطور" else "Developer Studio") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = summaryText,
                        onValueChange = { summaryText = it },
                        label = { Text(if (strings.isArabic) "وصف اللعبة" else "Game Summary") },
                        minLines = 2,
                        maxLines = 4,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    GlassPrimaryButton(
                        text = strings.saveGameToCatalogBtn,
                        icon = Icons.Rounded.Verified,
                        accentGradient = listOf(EmeraldPulse, ElectricCyan),
                        enabled = titleEn.isNotBlank() && !isSavingGame && !draftState.isRegeneratingArt,
                        onClick = {
                            isSavingGame = true
                            val finalDossier = baseDossier.copy(
                                title = titleEn.trim(),
                                titleAr = titleAr.trim().ifBlank { titleEn.trim() },
                                genre = genreText.trim().ifBlank { "Action" },
                                developer = devStudio.trim().ifBlank { "Studio" },
                                summary = if (strings.isArabic) baseDossier.summary.ifBlank { summaryText.trim() } else summaryText.trim(),
                                summaryAr = if (strings.isArabic) summaryText.trim() else baseDossier.summaryAr.ifBlank { summaryText.trim() }
                            )
                            onSaveGame(finalDossier) {
                                isSavingGame = false
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dev_save_catalog_game_btn")
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
