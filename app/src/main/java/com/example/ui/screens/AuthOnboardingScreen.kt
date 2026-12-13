package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.firebase.onGoogleSignInClicked
import com.example.i18n.AppLanguage
import com.example.i18n.CreatorRegion
import com.example.i18n.stringsFor
import com.example.ui.components.AmbientLiquidGlassBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassPrimaryButton
import com.example.ui.components.ZavioMood
import com.example.ui.components.ZavioMoodMascot
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedGlassBg
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassBorderDim
import com.example.ui.theme.GlassFillLight
import com.example.ui.theme.NeonRose
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthOnboardingScreen(
    selectedLanguage: AppLanguage,
    selectedRegion: CreatorRegion,
    onLanguageChange: (AppLanguage) -> Unit,
    onRegionChange: (CreatorRegion) -> Unit,
    onPlatformsGenresConfirmed: (List<String>, List<String>) -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentStep by remember { mutableIntStateOf(0) } // 0: Lang/Region, 1: Platforms/Genres, 2: Google Sign-In
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val selectedPlatforms = remember { mutableStateListOf("ANDROID", "PC") }
    val selectedGenres = remember { mutableStateListOf("Strategy", "Action RPG", "Battle Royale") }

    val strings = stringsFor(selectedLanguage)
    val layoutDir = if (selectedLanguage == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    BackHandler(enabled = currentStep > 0) {
        currentStep -= 1
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        AmbientLiquidGlassBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                // Top step header + calm progress bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (currentStep > 0) {
                        Surface(
                            shape = CircleShape,
                            color = ElevatedGlassBg,
                            border = BorderStroke(0.75.dp, GlassBorderDim),
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(onClick = { currentStep -= 1 }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = strings.backLabel,
                                    tint = TextPrimary
                                )
                            }
                        }
                    } else {
                        Spacer(Modifier.size(48.dp))
                    }

                    Text(
                        text = strings.stepOf(currentStep + 1, 3),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )

                    Spacer(Modifier.size(48.dp))
                }

                Spacer(Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { (currentStep + 1) / 3f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = ElectricCyan,
                    trackColor = GlassFillLight
                )

                Spacer(Modifier.height(24.dp))

                // Multi-step Animated Content on open breathable canvas
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        (fadeIn() + slideInHorizontally { it / 4 }) togetherWith
                            (fadeOut() + slideOutHorizontally { -it / 4 })
                    },
                    modifier = Modifier.weight(1f),
                    label = "onboarding_steps"
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        when (step) {
                            0 -> {
                                // Step 1: Open Editorial Header + Language & Region
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_pulse_foreground),
                                        contentDescription = strings.appName,
                                        modifier = Modifier
                                            .size(62.dp)
                                            .clip(RoundedCornerShape(16.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = strings.chooseLanguageTitle,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = strings.chooseLanguageSubtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    ZavioMoodMascot(mood = ZavioMood.WANDERER, size = 46.dp)
                                }

                                HorizontalDivider(color = GlassBorderDim)

                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Language,
                                            contentDescription = null,
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = strings.languageSection,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        GlassPill(
                                            text = strings.arabicLabel,
                                            selected = selectedLanguage == AppLanguage.ARABIC,
                                            accentColor = ElectricCyan,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("lang_ar_pill"),
                                            onClick = { onLanguageChange(AppLanguage.ARABIC) }
                                        )
                                        GlassPill(
                                            text = strings.englishLabel,
                                            selected = selectedLanguage == AppLanguage.ENGLISH,
                                            accentColor = ElectricCyan,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("lang_en_pill"),
                                            onClick = { onLanguageChange(AppLanguage.ENGLISH) }
                                        )
                                    }
                                }

                                HorizontalDivider(color = GlassBorderDim)

                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Public,
                                            contentDescription = null,
                                            tint = CyberViolet,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = strings.chooseCreatorRegion,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary
                                        )
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        GlassPill(
                                            text = strings.regionArab,
                                            selected = selectedRegion == CreatorRegion.ARAB,
                                            accentColor = CyberViolet,
                                            onClick = { onRegionChange(CreatorRegion.ARAB) }
                                        )
                                        GlassPill(
                                            text = strings.regionGlobal,
                                            selected = selectedRegion == CreatorRegion.GLOBAL,
                                            accentColor = CyberViolet,
                                            onClick = { onRegionChange(CreatorRegion.GLOBAL) }
                                        )
                                        GlassPill(
                                            text = strings.regionBoth,
                                            selected = selectedRegion == CreatorRegion.BOTH,
                                            accentColor = CyberViolet,
                                            onClick = { onRegionChange(CreatorRegion.BOTH) }
                                        )
                                    }
                                }
                            }

                            1 -> {
                                // Step 2: Platforms & Genres (no outer wrappers)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = strings.chooseInterestsTitle,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = strings.chooseInterestsSubtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    ZavioMoodMascot(mood = ZavioMood.STORYWEAVER, size = 48.dp)
                                }

                                HorizontalDivider(color = GlassBorderDim)

                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.SportsEsports,
                                            contentDescription = null,
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (strings.isArabic) "المنصات المفضلة" else "Platforms",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary
                                        )
                                    }
                                    val platforms = listOf(
                                        "ANDROID" to strings.filterAndroid,
                                        "IOS" to strings.filterIos,
                                        "PC" to strings.filterPc,
                                        "CONSOLE" to strings.filterConsole
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        platforms.forEach { (code, label) ->
                                            val isSel = code in selectedPlatforms
                                            GlassPill(
                                                text = label,
                                                selected = isSel,
                                                accentColor = ElectricCyan,
                                                onClick = {
                                                    if (isSel && selectedPlatforms.size > 1) {
                                                        selectedPlatforms.remove(code)
                                                    } else if (!isSel) {
                                                        selectedPlatforms.add(code)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = GlassBorderDim)

                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = if (strings.isArabic) "أنواع الألعاب" else "Game Genres",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    val genres = listOf(
                                        "Strategy", "Battle Royale", "Action RPG",
                                        "Tactical Shooter", "MOBA / Arena", "Open World", "Metroidvania"
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        genres.forEach { genre ->
                                            val isSel = genre in selectedGenres
                                            GlassPill(
                                                text = genre,
                                                selected = isSel,
                                                accentColor = EmeraldPulse,
                                                onClick = {
                                                    if (isSel && selectedGenres.size > 1) {
                                                        selectedGenres.remove(genre)
                                                    } else if (!isSel) {
                                                        selectedGenres.add(genre)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            2 -> {
                                // Step 3: Clean iOS Sign-In Gate
                                Spacer(Modifier.height(12.dp))
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    ZavioMoodMascot(mood = ZavioMood.ANCHOR, size = 76.dp)
                                    Text(
                                        text = strings.signInTitle,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = TextPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = strings.signInSubtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center
                                    )

                                    if (authError != null) {
                                        Text(
                                            text = authError.orEmpty(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = NeonRose,
                                            textAlign = TextAlign.Center
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            authError = null
                                            isSigningIn = true
                                            onPlatformsGenresConfirmed(
                                                selectedPlatforms.toList(),
                                                selectedGenres.toList()
                                            )
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = {
                                                    isSigningIn = false
                                                    onAuthSuccess()
                                                },
                                                onAuthError = { msg ->
                                                    isSigningIn = false
                                                    authError = msg
                                                },
                                                scope = scope,
                                                onAuthCancelled = {
                                                    isSigningIn = false
                                                }
                                            )
                                        },
                                        enabled = !isSigningIn,
                                        shape = RoundedCornerShape(26.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = ObsidianBg
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                            .testTag("google_sign_in_button")
                                    ) {
                                        if (isSigningIn) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(22.dp),
                                                strokeWidth = 2.dp,
                                                color = ObsidianBg
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = strings.signingIn,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            )
                                        } else {
                                            Text(
                                                text = strings.signInWithGoogle,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (currentStep < 2) {
                    Spacer(Modifier.height(12.dp))
                    GlassPrimaryButton(
                        text = strings.nextStep,
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = {
                            if (currentStep == 1) {
                                onPlatformsGenresConfirmed(
                                    selectedPlatforms.toList(),
                                    selectedGenres.toList()
                                )
                            }
                            currentStep += 1
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_next_button")
                    )
                }
            }
        }
    }
}
